package com.remindme.equipment;

import com.remindme.RemindMeConfig;
import com.remindme.RemindMePlugin;
import com.remindme.CombatStyle;
import com.remindme.CombatStyleTracker;
import com.remindme.CombatTracker;
import com.remindme.ReminderDisplay;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderDisplayFactory;
import com.remindme.ReminderMark;
import com.remindme.ReminderOverride;
import com.remindme.RunecraftAltar;
import com.remindme.equipment.ActivityTracker.Activity;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Reminds the player to put on equipment for an activity: while doing the activity, when it isn't worn and
 * there's one in the inventory, shows it with an orange "!". For some items one in the bank counts too, then
 * the reminder says it's in the bank. One reminder per item.
 */
@Singleton
public class EquipmentReminder
{
	// Monsters that inflict disease, from https://oldschool.runescape.wiki/w/Disease, plus the Maggot King,
	// whose disease pools the inoculation bracelet protects from.
	private static final Set<String> DISEASE_SOURCES = Set.of(
		"zogre", "skogre", "slash bash", "fever spider", "dire bat", "maggot king");
	// Vampyres without "vampyre" or "vyre" in their name.
	private static final Set<String> NAMED_VAMPYRES = Set.of(
		"verzik vitur", "vanstrom klause", "ranis drakan", "vanescula drakan");
	// Undead monsters, which the salve amulet works against: those with the undead attribute in the wiki's
	// monster data, and in https://oldschool.runescape.wiki/w/Category:Undead.
	private static final Set<String> UNDEAD = Set.of(
		"aberrant spectre", "abhorrent spectre", "ankou", "anti-santa", "armoured zombie", "arrav", "asyn shade",
		"asyn shadow", "banshee", "bloodthirsty banshee", "bloodthirsty hand", "bloodthirsty repugnant spectre",
		"bloodthirsty spectre", "bloodthirsty twisted banshee", "broodoo victim", "calvar'ion", "corpse",
		"crawling hand", "crushing hand", "dark ankou", "deviant spectre", "fiyr shade", "fiyr shadow", "forgotten soul",
		"ghost", "giant skeleton", "greater skeleton hellhound", "headless beast", "klenter", "loar shade",
		"loar shadow", "monkey zombie", "mummy", "muncher", "nazastarool", "pestilent bloat", "phrin shade",
		"phrin shadow", "repugnant spectre", "revenant cyclops", "revenant dark beast", "revenant demon",
		"revenant dragon", "revenant goblin", "revenant hellhound", "revenant hobgoblin", "revenant imp",
		"revenant knight", "revenant maledictus", "revenant ork", "revenant pyrefiend", "riyl shade", "riyl shadow",
		"screaming banshee", "screaming twisted banshee", "shade", "skeletal miner", "skeletal mystic", "skeleton",
		"skeleton brute", "skeleton champion", "skeleton fremennik", "skeleton heavy", "skeleton hellhound",
		"skeleton hero", "skeleton mage", "skeleton thug", "skeleton warlord", "skogre", "slash bash", "sorebones",
		"summoned zombie", "tarn", "the draugen", "tormented soul", "tortured soul", "trapped soul", "tree spirit",
		"treus dayth", "twisted banshee", "ulfric", "undead binder", "undead chicken", "undead cow", "undead druid",
		"undead lumberjack", "undead one", "undead tree", "urium shade", "urium shadow", "vet'ion", "vorkath", "zogre",
		"zombie", "zombie pirate", "zombie rat", "zombie swab", "zombified spawn");
	// The salve amulets that work with ranged and magic too.
	private static final Set<Integer> IMBUED_SALVES = Set.of(
		ItemID.NZONE_SALVE_AMULET, ItemID.NZONE_SALVE_AMULET_E, ItemID.SW_SALVE_AMULET, ItemID.SW_SALVE_AMULET_E,
		ItemID.PVPA_SALVE_AMULET, ItemID.PVPA_SALVE_AMULET_E);
	// What the Shades of Mort'ton temple is repaired with.
	private static final int[] TEMPLE_MATERIALS = {ItemID.TIMBERBEAM, ItemID.LIMESTONEBRICK, ItemID.SWAMPPASTE};

	private final Client client;
	private final RemindMeConfig config;
	private final ConfigManager configManager;
	private final CombatTracker combatTracker;
	private final CombatStyleTracker combatStyleTracker;
	private final ActivityTracker activityTracker;
	private final ReminderDisplayFactory displayFactory;
	private final ItemManager itemManager;
	private final Notifier notifier;

	private final Map<ChargedItem, ReminderDisplay> displays = new EnumMap<>(ChargedItem.class);
	// Whether each reminder was showing last tick, to notify only when it appears.
	private final Map<ChargedItem, Boolean> active = new EnumMap<>(ChargedItem.class);

	@Inject
	EquipmentReminder(Client client, RemindMeConfig config, ConfigManager configManager,
		CombatTracker combatTracker, CombatStyleTracker combatStyleTracker, ActivityTracker activityTracker, ReminderDisplayFactory displayFactory,
		ItemManager itemManager, Notifier notifier)
	{
		this.client = client;
		this.config = config;
		this.configManager = configManager;
		this.combatTracker = combatTracker;
		this.combatStyleTracker = combatStyleTracker;
		this.activityTracker = activityTracker;
		this.displayFactory = displayFactory;
		this.itemManager = itemManager;
		this.notifier = notifier;
	}

	public void startUp(RemindMePlugin plugin)
	{
		for (ChargedItem item : ChargedItem.values())
		{
			ReminderDisplay display = displayFactory.create(plugin, "remindMeEquip" + item.getConfigKey());
			displays.put(item, display);
			// Each reminder always shows the same item.
			AsyncBufferedImage image = itemManager.getImage(item.getItemId());
			image.onLoaded(() -> display.setIcon(image));
		}
		active.clear();
	}

	public void shutDown()
	{
		displays.values().forEach(ReminderDisplay::shutDown);
		displays.clear();
	}

	/**
	 * Re-evaluates the reminders. Call on the client thread, once per tick.
	 */
	public void update()
	{
		if (displays.isEmpty())
		{
			return;
		}
		for (ChargedItem item : ChargedItem.values())
		{
			ReminderDisplay display = displays.get(item);
			if (!enabled(item))
			{
				display.hide();
				active.put(item, false);
				continue;
			}

			if (config.editMode())
			{
				display.show(new Shown(ReminderMark.EQUIP,
					item.getDisplayName() + " equip reminder (edit mode)", flash(item)));
				continue;
			}

			Shown shown = null;
			if (item == ChargedItem.AMULET_OF_BLOOD_FURY)
			{
				shown = bloodFuryReminder();
			}
			else if (!isWorn(item) && isDoingActivity(item))
			{
				Integer spare = spareInInventory(item);
				if (spare != null)
				{
					String name = item == ChargedItem.SALVE_AMULET
						? itemManager.getItemComposition(spare).getName() : item.getDisplayName();
					shown = new Shown(ReminderMark.EQUIP, "Equip " + name, flash(item),
						List.of("Equip " + name + "!"));
				}
				else if (item.isCheckBank() && inBank(item))
				{
					String inBank = "Your " + item.getDisplayName().toLowerCase() + " are in the bank";
					shown = new Shown(ReminderMark.EQUIP, inBank, flash(item), List.of(inBank + "."));
				}
			}
			boolean now = shown != null;
			if (now && !active.getOrDefault(item, false))
			{
				notifier.notify(notify(item).resolve(config.notification()), shown.details.get(0));
			}
			active.put(item, now);
			display.show(shown);
		}
	}

	/**
	 * While fighting with melee wearing the amulet of blood fury, with health at or above the threshold,
	 * reminds to take it off: each successful hit spends a charge, and healing does nothing at full health.
	 * Suggests another amulet from the inventory to wear instead, if there is one.
	 */
	private Shown bloodFuryReminder()
	{
		ChargedItem item = ChargedItem.AMULET_OF_BLOOD_FURY;
		int maxHp = client.getRealSkillLevel(Skill.HITPOINTS);
		int hp = client.getBoostedSkillLevel(Skill.HITPOINTS);
		if (!isWorn(item) || !combatTracker.isInCombat() || combatStyleTracker.current() != CombatStyle.MELEE
			|| maxHp <= 0 || hp * 100 < config.amuletOfBloodFuryHealthThreshold() * maxHp)
		{
			return null;
		}
		String other = otherAmuletInInventory();
		String action = other == null ? "Unequip " + item.getDisplayName() : "Swap to " + other;
		return new Shown(ReminderMark.EQUIP, action + "</br>Health is high: the amulet would only use up charges",
			flash(item), List.of(action + ": your health is high, the amulet would only use up charges."));
	}

	/**
	 * The name of an amulet in the inventory, other than the blood fury, or null.
	 */
	private String otherAmuletInInventory()
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			return null;
		}
		for (Item each : inventory.getItems())
		{
			if (each.getId() <= 0 || each.getId() == ChargedItem.AMULET_OF_BLOOD_FURY.getItemId())
			{
				continue;
			}
			ItemStats stats = itemManager.getItemStats(each.getId());
			if (stats != null && stats.getEquipment() != null
				&& stats.getEquipment().getSlot() == EquipmentInventorySlot.AMULET.getSlotIdx())
			{
				return itemManager.getItemComposition(each.getId()).getName();
			}
		}
		return null;
	}

	public void animate()
	{
		displays.values().forEach(ReminderDisplay::animate);
	}

	public void hide()
	{
		displays.values().forEach(ReminderDisplay::hide);
		active.clear();
	}

	/**
	 * Remembers which bank-checked items are in the bank whenever it's open, per account, so it's known
	 * after the bank is closed and across sessions.
	 */
	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.BANK)
		{
			return;
		}
		for (ChargedItem item : ChargedItem.values())
		{
			if (!item.isCheckBank())
			{
				continue;
			}
			boolean banked = false;
			for (Item each : event.getItemContainer().getItems())
			{
				if (item.isVariant(each.getId()))
				{
					banked = true;
					break;
				}
			}
			configManager.setRSProfileConfiguration(RemindMeConfig.GROUP, bankKey(item), banked);
		}
	}

	private boolean inBank(ChargedItem item)
	{
		Boolean banked = configManager.getRSProfileConfiguration(RemindMeConfig.GROUP, bankKey(item),
			Boolean.class);
		return banked != null && banked;
	}

	private static String bankKey(ChargedItem item)
	{
		return item.getConfigKey() + "InBank";
	}

	private boolean isDoingActivity(ChargedItem item)
	{
		switch (item)
		{
			case SALVE_AMULET:
				return combatTracker.isInCombat() && isUndead(targetName());
			case RING_OF_RECOIL:
			case PHOENIX_NECKLACE:
			case NECKLACE_OF_FAITH:
			case RING_OF_LIFE:
				return combatTracker.isInCombat();
			case EFARITAYS_AID:
				return combatTracker.isInCombat() && isVampyre(targetName());
			case BRACELET_OF_SLAUGHTER:
			case EXPEDITIOUS_BRACELET:
				return combatTracker.isInCombat() && client.getVarpValue(VarPlayerID.SLAYER_COUNT) > 0;
			case INOCULATION_BRACELET:
				return combatTracker.isInCombat() && isDiseaseSource(targetName());
			case DODGY_NECKLACE:
				return activityTracker.isDoing(Activity.PICKPOCKETING);
			case BRACELET_OF_CLAY:
				return activityTracker.isDoing(Activity.MINING_CLAY);
			case BINDING_NECKLACE:
			{
				RunecraftAltar altar = RunecraftAltar.current(client);
				return altar != null && RunecraftAltar.hasEssence(client) && altar.hasCombiningRunes(client);
			}
			case RING_OF_FORGING:
				return activityTracker.isDoing(Activity.SMELTING) && inInventory(ItemID.IRON_ORE);
			case PRESCRIPTION_GOGGLES:
			case AMULET_OF_CHEMISTRY:
				return activityTracker.isDoing(Activity.MAKING_POTIONS);
			case AMULET_OF_BOUNTY:
				return activityTracker.isDoing(Activity.FARMING_ALLOTMENT);
			case RING_OF_PURSUIT:
				// The noose wand is only used for tracking hunter creatures.
				return inInventory(ItemID.NOOSE_WAND) || isWearing(ItemID.NOOSE_WAND);
			case FLAMTAER_BRACELET:
				return activityTracker.isDoing(Activity.REPAIRING) && hasAny(TEMPLE_MATERIALS);
			default:
				return false;
		}
	}

	/**
	 * The name, in lower case, of the NPC the player is attacking, or null.
	 */
	private String targetName()
	{
		Player player = client.getLocalPlayer();
		Actor target = player == null ? null : player.getInteracting();
		if (!(target instanceof NPC) || target.getName() == null)
		{
			return null;
		}
		return target.getName().toLowerCase();
	}

	private static boolean isVampyre(String name)
	{
		return name != null && (name.contains("vampyre") || name.contains("vyre") || NAMED_VAMPYRES.contains(name));
	}

	private static boolean isUndead(String name)
	{
		return name != null && UNDEAD.contains(name);
	}

	/**
	 * Whether a salve amulet works with the current combat style: any of them for melee, only the imbued ones
	 * for ranged and magic.
	 */
	private boolean salveWorks(int itemId)
	{
		return combatStyleTracker.current() == CombatStyle.MELEE || IMBUED_SALVES.contains(itemId);
	}

	/**
	 * An item in the inventory that would do the job if equipped, or null. For the salve amulet, the best one
	 * that works with the current combat style, as its variants are listed best first.
	 */
	private Integer spareInInventory(ChargedItem item)
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			return null;
		}
		for (int variant : item.getVariants())
		{
			if (inventory.contains(variant) && (item != ChargedItem.SALVE_AMULET || salveWorks(variant)))
			{
				return variant;
			}
		}
		return null;
	}

	private static boolean isDiseaseSource(String name)
	{
		return name != null && DISEASE_SOURCES.contains(name);
	}

	private boolean isWorn(ChargedItem item)
	{
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		if (worn == null)
		{
			return false;
		}
		Item inSlot = worn.getItem(item.getSlot().getSlotIdx());
		if (inSlot != null && item == ChargedItem.SALVE_AMULET)
		{
			// A salve that doesn't work with this style, e.g. an unimbued one with ranged, isn't enough.
			return item.isSatisfiedBy(inSlot.getId()) && salveWorks(inSlot.getId());
		}
		return inSlot != null && item.isSatisfiedBy(inSlot.getId());
	}

	private boolean isWearing(int itemId)
	{
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		return worn != null && worn.contains(itemId);
	}

	private boolean inInventory(int itemId)
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		return inventory != null && inventory.contains(itemId);
	}

	private boolean hasAny(int[] itemIds)
	{
		for (int id : itemIds)
		{
			if (inInventory(id))
			{
				return true;
			}
		}
		return false;
	}

	// Each item's settings are keyed by its config key, e.g. "ringOfRecoilEquipEnabled". Reading them by key
	// saves a switch over every item for each setting. Unset values fall back to the defaults in the config.

	private boolean enabled(ChargedItem item)
	{
		Boolean value = configManager.getConfiguration(RemindMeConfig.GROUP,
			item.getConfigKey() + "EquipEnabled", Boolean.class);
		return value == null || value;
	}

	private boolean flash(ChargedItem item)
	{
		return override(item, "EquipFlashOverride").resolve(config.flash());
	}

	private ReminderOverride notify(ChargedItem item)
	{
		return override(item, "EquipNotify");
	}

	private ReminderOverride override(ChargedItem item, String suffix)
	{
		ReminderOverride value = configManager.getConfiguration(RemindMeConfig.GROUP,
			item.getConfigKey() + suffix, ReminderOverride.class);
		return value == null ? ReminderOverride.DEFAULT : value;
	}
}
