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
import java.util.Locale;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.HitsplatID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.Skill;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.Notifier;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;
import net.runelite.client.game.NPCManager;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Reminds the player to switch between ruby and diamond bolts (e) when the other one would deal more damage.
 * Shows while fighting an NPC with ranged and a crossbow, with one kind of bolt equipped and the other in the
 * inventory.
 * <p>
 * Expected damage per shot, from https://oldschool.runescape.wiki/w/Ruby_bolts_(e) and
 * https://oldschool.runescape.wiki/w/Diamond_bolts_(e):
 * <ul>
 *     <li>Without the effect, a bolt hits with the player's accuracy for 0 to the max hit: accuracy * max / 2.</li>
 *     <li>Ruby (6% against NPCs) deals 20% of the target's current HP, at most 100, whatever the accuracy. It
 *     can't activate unless the player has at least 10 HP, as it costs 10% of their HP.</li>
 *     <li>Diamond (10% against NPCs) always hits, for 0 to 115% of the max hit.</li>
 *     <li>The hard Kandarin diary makes both effects 10% more likely.</li>
 * </ul>
 * Ruby is best against targets with a lot of HP left, diamond once the target is low. The game doesn't expose
 * the target's defence, so accuracy is how often the player's bolts have hit this target, starting from a guess.
 */
@Singleton
public class BoltSwitchReminder
{
	private static final Set<Integer> RUBY_BOLTS = Set.of(
		ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY_ENCHANTED, ItemID.DRAGON_BOLTS_ENCHANTED_RUBY);
	private static final Set<Integer> DIAMOND_BOLTS = Set.of(
		ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_DIAMOND_ENCHANTED, ItemID.DRAGON_BOLTS_ENCHANTED_DIAMOND);
	private static final Set<Integer> DRAGON_BOLTS = Set.of(
		ItemID.DRAGON_BOLTS_ENCHANTED_RUBY, ItemID.DRAGON_BOLTS_ENCHANTED_DIAMOND);
	// Crossbows that can fire dragon bolts.
	private static final Set<String> DRAGON_BOLT_CROSSBOWS = Set.of(
		"armadyl crossbow", "zaryte crossbow", "dragon crossbow", "dragon hunter crossbow");
	// The ascension crossbows only fire ascension bolts, which have no ruby variant.
	private static final String ASCENSION_CROSSBOWS = "ascension crossbows";

	private static final double RUBY_CHANCE = 0.06;
	private static final double DIAMOND_CHANCE = 0.10;
	private static final double KANDARIN_HARD_BONUS = 1.1;
	private static final double RUBY_HP_FRACTION = 0.2;
	private static final int RUBY_CAP = 100;
	private static final int RUBY_MIN_PLAYER_HP = 10;
	private static final double DIAMOND_MAX_HIT_MULTIPLIER = 1.15;

	// Accuracy guess before any shots, and how many shots it's worth.
	private static final double PRIOR_ACCURACY = 0.7;
	private static final double PRIOR_SHOTS = 5;
	// Only suggest a switch when the other bolt is this much better, so it doesn't flicker near the crossover.
	private static final double SWITCH_MARGIN = 1.03;
	// The ranged attack style index for Accurate, which adds 3 to effective Ranged.
	private static final int ACCURATE_STYLE = 0;
	private static final int ACCURATE_BONUS = 3;

	private final Client client;
	private final RemindMeConfig config;
	private final CombatTracker combatTracker;
	private final CombatStyleTracker combatStyleTracker;
	private final ReminderDisplayFactory displayFactory;
	private final ItemManager itemManager;
	private final NPCManager npcManager;
	private final Notifier notifier;

	private ReminderDisplay display;
	private int iconItemId = -1;
	private boolean showing;

	// The player's hits and misses on the current target.
	private NPC trackedTarget;
	private int hits;
	private int shots;

	@Inject
	BoltSwitchReminder(Client client, RemindMeConfig config, CombatTracker combatTracker,
		CombatStyleTracker combatStyleTracker, ReminderDisplayFactory displayFactory, ItemManager itemManager,
		NPCManager npcManager, Notifier notifier)
	{
		this.client = client;
		this.config = config;
		this.combatTracker = combatTracker;
		this.combatStyleTracker = combatStyleTracker;
		this.displayFactory = displayFactory;
		this.itemManager = itemManager;
		this.npcManager = npcManager;
		this.notifier = notifier;
	}

	public void startUp(RemindMePlugin plugin)
	{
		display = displayFactory.create(plugin, "remindMeEquipRubyDiamondBolts");
		iconItemId = -1;
		showing = false;
		resetAccuracy(null);
	}

	public void shutDown()
	{
		display.shutDown();
		display = null;
	}

	/**
	 * Re-evaluates the reminder. Call on the client thread, once per tick.
	 */
	public void update()
	{
		if (display == null)
		{
			return;
		}
		if (!config.rubyDiamondBoltsEquipEnabled())
		{
			display.hide();
			showing = false;
			return;
		}
		boolean flash = config.rubyDiamondBoltsEquipFlash().resolve(config.flash());
		if (config.editMode())
		{
			setIcon(ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY_ENCHANTED);
			display.show(new Shown(ReminderMark.EQUIP, "Ruby/Diamond bolts switch reminder (edit mode)", flash));
			return;
		}

		Shown shown = check(flash);
		if (shown != null && !showing)
		{
			notifier.notify(config.rubyDiamondBoltsEquipNotify().resolve(config.notification()),
				String.join(" ", shown.details));
		}
		showing = shown != null;
		display.show(shown);
	}

	public void animate()
	{
		if (display != null)
		{
			display.animate();
		}
	}

	public void hide()
	{
		if (display != null)
		{
			display.hide();
		}
		showing = false;
		resetAccuracy(null);
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (!event.getHitsplat().isMine() || !(event.getActor() instanceof NPC))
		{
			return;
		}
		NPC npc = (NPC) event.getActor();
		if (npc != trackedTarget)
		{
			resetAccuracy(npc);
		}
		shots++;
		if (event.getHitsplat().getHitsplatType() != HitsplatID.BLOCK_ME && event.getHitsplat().getAmount() > 0)
		{
			hits++;
		}
	}

	private Shown check(boolean flash)
	{
		if (!combatTracker.isInCombat() || combatStyleTracker.current() != CombatStyle.RANGED)
		{
			return null;
		}
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (worn == null || inventory == null)
		{
			return null;
		}
		String weapon = itemName(worn.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx()));
		if (weapon == null || !weapon.contains("crossbow") || weapon.startsWith(ASCENSION_CROSSBOWS))
		{
			return null;
		}
		Item ammo = worn.getItem(EquipmentInventorySlot.AMMO.getSlotIdx());
		if (ammo == null)
		{
			return null;
		}
		boolean rubyEquipped = RUBY_BOLTS.contains(ammo.getId());
		if (!rubyEquipped && !DIAMOND_BOLTS.contains(ammo.getId()))
		{
			return null;
		}
		int other = otherBolts(inventory, rubyEquipped ? DIAMOND_BOLTS : RUBY_BOLTS, weapon);
		if (other == -1)
		{
			return null;
		}

		NPC target = target();
		Integer maxHp = target == null ? null : npcManager.getHealth(target.getId());
		if (maxHp == null || maxHp <= 0)
		{
			return null;
		}
		if (target != trackedTarget)
		{
			resetAccuracy(target);
		}
		int targetHp = currentHp(target, maxHp);
		double accuracy = (hits + PRIOR_ACCURACY * PRIOR_SHOTS) / (shots + PRIOR_SHOTS);

		int ruby = rubyEquipped ? ammo.getId() : other;
		int diamond = rubyEquipped ? other : ammo.getId();
		double rubyDamage = rubyDamage(maxHit(worn, ammo.getId(), ruby), accuracy, targetHp);
		double diamondDamage = diamondDamage(maxHit(worn, ammo.getId(), diamond), accuracy);

		boolean switchToRuby = !rubyEquipped && rubyDamage > diamondDamage * SWITCH_MARGIN;
		boolean switchToDiamond = rubyEquipped && diamondDamage > rubyDamage * SWITCH_MARGIN;
		if (!switchToRuby && !switchToDiamond)
		{
			return null;
		}

		setIcon(other);
		String name = itemManager.getItemComposition(other).getName();
		String tooltip = "Switch to " + name
			+ "</br>Target HP: about " + targetHp
			+ "</br>Damage per shot: ruby " + format(rubyDamage) + ", diamond " + format(diamondDamage);
		return new Shown(ReminderMark.EQUIP, tooltip, flash, java.util.List.of("Switch to " + name + "."));
	}

	/**
	 * Average damage per ruby bolt (e) shot.
	 */
	private double rubyDamage(int maxHit, double accuracy, int targetHp)
	{
		double chance = effectChance(RUBY_CHANCE);
		if (client.getBoostedSkillLevel(Skill.HITPOINTS) < RUBY_MIN_PLAYER_HP)
		{
			chance = 0;
		}
		double effect = Math.min(RUBY_CAP, (int) (targetHp * RUBY_HP_FRACTION));
		return chance * effect + (1 - chance) * accuracy * maxHit / 2.0;
	}

	/**
	 * Average damage per diamond bolt (e) shot.
	 */
	private double diamondDamage(int maxHit, double accuracy)
	{
		double chance = effectChance(DIAMOND_CHANCE);
		int effectMax = (int) (maxHit * DIAMOND_MAX_HIT_MULTIPLIER);
		return chance * effectMax / 2.0 + (1 - chance) * accuracy * maxHit / 2.0;
	}

	private double effectChance(double base)
	{
		return client.getVarbitValue(VarbitID.KANDARIN_DIARY_HARD_COMPLETE) == 1 ? base * KANDARIN_HARD_BONUS : base;
	}

	/**
	 * Ranged max hit with {@code bolts} in place of the equipped {@code equippedAmmo}: visible Ranged, ranged
	 * prayers, the Accurate style bonus and the gear's ranged strength. Void and slayer helm bonuses are left out.
	 */
	private int maxHit(ItemContainer worn, int equippedAmmo, int bolts)
	{
		int rangedStrength = 0;
		for (Item item : worn.getItems())
		{
			if (item.getId() > 0 && item.getId() != equippedAmmo)
			{
				rangedStrength += rangedStrength(item.getId());
			}
		}
		rangedStrength += rangedStrength(bolts);

		int effective = (int) (client.getBoostedSkillLevel(Skill.RANGED) * prayerMultiplier()) + 8;
		if (client.getVarpValue(VarPlayerID.COM_MODE) == ACCURATE_STYLE)
		{
			effective += ACCURATE_BONUS;
		}
		return (int) (0.5 + effective * (rangedStrength + 64) / 640.0);
	}

	private int rangedStrength(int itemId)
	{
		ItemStats stats = itemManager.getItemStats(itemId);
		return stats == null || stats.getEquipment() == null ? 0 : stats.getEquipment().getRstr();
	}

	private double prayerMultiplier()
	{
		if (client.isPrayerActive(Prayer.RIGOUR))
		{
			return 1.23;
		}
		if (client.isPrayerActive(Prayer.DEADEYE) || client.isPrayerActive(Prayer.EAGLE_EYE))
		{
			return 1.15;
		}
		if (client.isPrayerActive(Prayer.HAWK_EYE))
		{
			return 1.10;
		}
		if (client.isPrayerActive(Prayer.SHARP_EYE))
		{
			return 1.05;
		}
		return 1;
	}

	/**
	 * The other kind of bolts in the inventory, preferring dragon bolts when the crossbow can fire them,
	 * or -1 if there are none it can fire.
	 */
	private int otherBolts(ItemContainer inventory, Set<Integer> kind, String weapon)
	{
		boolean dragonAllowed = DRAGON_BOLT_CROSSBOWS.stream().anyMatch(weapon::startsWith);
		int found = -1;
		for (Item item : inventory.getItems())
		{
			if (!kind.contains(item.getId()))
			{
				continue;
			}
			boolean dragon = DRAGON_BOLTS.contains(item.getId());
			if (dragon && !dragonAllowed)
			{
				continue;
			}
			if (found == -1 || dragon)
			{
				found = item.getId();
			}
		}
		return found;
	}

	private NPC target()
	{
		Player player = client.getLocalPlayer();
		Actor target = player == null ? null : player.getInteracting();
		return target instanceof NPC ? (NPC) target : null;
	}

	/**
	 * The target's HP from its health bar. Before its health bar has shown, it's at full health.
	 */
	private static int currentHp(NPC npc, int maxHp)
	{
		int ratio = npc.getHealthRatio();
		int scale = npc.getHealthScale();
		if (ratio < 0 || scale <= 0)
		{
			return maxHp;
		}
		return (int) Math.round(maxHp * ratio / (double) scale);
	}

	private String itemName(Item item)
	{
		return item == null || item.getId() <= 0 ? null
			: itemManager.getItemComposition(item.getId()).getName().toLowerCase(Locale.ROOT);
	}

	private void resetAccuracy(NPC target)
	{
		trackedTarget = target;
		hits = 0;
		shots = 0;
	}

	private void setIcon(int itemId)
	{
		if (iconItemId == itemId)
		{
			return;
		}
		iconItemId = itemId;
		AsyncBufferedImage image = itemManager.getImage(itemId);
		image.onLoaded(() ->
		{
			if (iconItemId == itemId && display != null)
			{
				display.setIcon(image);
			}
		});
	}

	private static String format(double damage)
	{
		return String.format(Locale.ROOT, "%.1f", damage);
	}
}
