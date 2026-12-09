package com.remindme.slayer;

import com.remindme.RemindMeConfig;
import com.remindme.RemindMePlugin;
import com.remindme.ReminderDisplay;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderDisplayFactory;
import com.remindme.ReminderMark;
import com.remindme.ReminderOverride;
import com.remindme.SlayerTrigger;
import com.remindme.SlayerTriggerOverride;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Reminds the player of the Slayer equipment a monster needs, while they fight it or one is close by, or
 * while it's their Slayer task, depending on the Show when setting. When
 * it isn't worn (or carried, for items that finish a monster off): with one in the inventory, an orange "!"
 * says to equip it; with none at all, a red "!" says it's missing. One reminder per item.
 */
@Singleton
public class SlayerReminder
{
	// How close a monster has to be, in tiles, to count as being in its area.
	private static final int NEARBY_TILES = 15;
	// SLAYER_TARGET's value for a boss task, whose boss is in SLAYER_TARGET_BOSSID.
	private static final int BOSS_TASK = 98;
	// The Slayer Tower roof, where the Grotesque Guardians are fought.
	private static final int GROTESQUE_GUARDIANS_REGION = 6727;

	private static final Set<String> SLAYER_HELMET_JOBS = Set.of("facemask", "earmuffs", "nose peg",
		"spiny helmet", "reinforced goggles");
	private static final List<String> SHAYZIEN_PIECES = List.of("shayzien helm (5)", "shayzien body (5)",
		"shayzien greaves (5)", "shayzien gloves (5)", "shayzien boots (5)");
	private static final Set<String> BROAD_AMMO = Set.of("broad arrows", "broad bolts", "amethyst broad bolts");

	private final Client client;
	private final RemindMeConfig config;
	private final ConfigManager configManager;
	private final ReminderDisplayFactory displayFactory;
	private final ItemManager itemManager;
	private final Notifier notifier;

	private final Map<SlayerItem, ReminderDisplay> displays = new EnumMap<>(SlayerItem.class);
	// Whether each reminder was showing last tick, to notify only when it appears.
	private final Map<SlayerItem, Boolean> active = new EnumMap<>(SlayerItem.class);
	// NPCs nearby that need some Slayer item, kept up to date from spawn events.
	private final Set<NPC> monsters = new HashSet<>();
	private final Set<String> monsterNames = new HashSet<>();
	private final Map<Integer, String> itemNames = new HashMap<>();

	@Inject
	SlayerReminder(Client client, RemindMeConfig config, ConfigManager configManager,
		ReminderDisplayFactory displayFactory, ItemManager itemManager, Notifier notifier)
	{
		this.client = client;
		this.config = config;
		this.configManager = configManager;
		this.displayFactory = displayFactory;
		this.itemManager = itemManager;
		this.notifier = notifier;
		for (SlayerItem item : SlayerItem.values())
		{
			monsterNames.addAll(item.getMonsters());
		}
	}

	public void startUp(RemindMePlugin plugin)
	{
		for (SlayerItem item : SlayerItem.values())
		{
			ReminderDisplay display = displayFactory.create(plugin, "remindMeSlayer" + item.getConfigKey());
			displays.put(item, display);
			AsyncBufferedImage image = itemManager.getImage(item.getItemId());
			image.onLoaded(() -> display.setIcon(image));
		}
		active.clear();
		monsters.clear();
	}

	public void shutDown()
	{
		displays.values().forEach(ReminderDisplay::shutDown);
		displays.clear();
		monsters.clear();
	}

	/**
	 * Picks up the monsters already around, for when the plugin starts while logged in. Call on the client
	 * thread.
	 */
	public void scanScene()
	{
		monsters.clear();
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			track(npc);
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		track(event.getNpc());
	}

	@Subscribe
	public void onNpcChanged(NpcChanged event)
	{
		// E.g. fungi turning into zygomites.
		monsters.remove(event.getNpc());
		track(event.getNpc());
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		monsters.remove(event.getNpc());
	}

	private void track(NPC npc)
	{
		if (npc.getName() != null && monsterNames.contains(npc.getName().toLowerCase()))
		{
			monsters.add(npc);
		}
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
		SlayerTrigger global = config.slayerTrigger();
		String task = currentTask();
		for (SlayerItem item : SlayerItem.values())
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
					item.getDisplayName() + " Slayer reminder (edit mode)", flash(item)));
				continue;
			}

			SlayerTrigger trigger = trigger(item, global);
			boolean onTask = task != null && item.getTasks().contains(task);
			String monster = null;
			switch (trigger)
			{
				case NEARBY:
					monster = monsterNeeding(item);
					break;
				case NEARBY_AND_TASK:
					monster = onTask ? monsterNeeding(item) : null;
					break;
				case NEARBY_OR_TASK:
					monster = monsterNeeding(item);
					if (monster == null && onTask)
					{
						monster = taskLabel(task);
					}
					break;
				case TASK:
					monster = onTask ? taskLabel(task) : null;
					break;
			}
			Shown shown = monster == null || hasItem(item) ? null : reminder(item, monster);
			boolean now = shown != null;
			if (now && !active.getOrDefault(item, false))
			{
				notifier.notify(notify(item).resolve(config.notification()), shown.details.get(0));
			}
			active.put(item, now);
			display.show(shown);
		}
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

	public void reset()
	{
		monsters.clear();
	}

	private Shown reminder(SlayerItem item, String monster)
	{
		String spare = spareInInventory(item);
		if (spare != null)
		{
			String equip = "Equip " + spare;
			return new Shown(ReminderMark.EQUIP, equip + "</br>Needed for " + monster, flash(item),
				List.of(equip + " for " + monster + "!"));
		}
		String missing = "No " + item.getDisplayName().toLowerCase();
		return new Shown(ReminderMark.MISSING, missing + "</br>Needed for " + monster, flash(item),
			List.of("You have no " + item.getDisplayName().toLowerCase() + " for " + monster + "!"));
	}

	/**
	 * The name of a monster close by, or being fought, that needs the item, or null if there's none.
	 */
	private String monsterNeeding(SlayerItem item)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return null;
		}
		Actor target = player.getInteracting();
		if (target instanceof NPC && needs(item, target.getName()))
		{
			return target.getName();
		}
		WorldPoint here = player.getWorldLocation();
		for (NPC npc : monsters)
		{
			if (!npc.isDead() && needs(item, npc.getName())
				&& npc.getWorldLocation().distanceTo(here) <= NEARBY_TILES)
			{
				return npc.getName();
			}
		}
		if (item == SlayerItem.ROCK_HAMMER && WorldPoint.fromLocalInstance(client, player.getLocalLocation())
			.getRegionID() == GROTESQUE_GUARDIANS_REGION)
		{
			return "the Grotesque Guardians";
		}
		return null;
	}

	private static String taskLabel(String task)
	{
		return "your " + task.replaceFirst("^the ", "") + " task";
	}

	/**
	 * The current Slayer task's name, in lower case as the game's task list has it (e.g. "gargoyles" or "the
	 * grotesque guardians"), or null without a task.
	 */
	private String currentTask()
	{
		if (client.getVarpValue(VarPlayerID.SLAYER_COUNT) <= 0)
		{
			return null;
		}
		int taskId = client.getVarpValue(VarPlayerID.SLAYER_TARGET);
		Integer row;
		if (taskId == BOSS_TASK)
		{
			// Boss tasks are listed separately, each pointing at its row in the task list.
			List<Integer> rows = client.getDBRowsByValue(DBTableID.SlayerTaskSublist.ID,
				DBTableID.SlayerTaskSublist.COL_TASK_SUBTABLE_ID, 0,
				client.getVarbitValue(VarbitID.SLAYER_TARGET_BOSSID));
			if (rows.isEmpty())
			{
				return null;
			}
			Object[] task = client.getDBTableField(rows.get(0), DBTableID.SlayerTaskSublist.COL_TASK, 0);
			row = task.length == 0 ? null : (Integer) task[0];
		}
		else
		{
			List<Integer> rows = client.getDBRowsByValue(DBTableID.SlayerTask.ID, DBTableID.SlayerTask.COL_ID, 0,
				taskId);
			row = rows.isEmpty() ? null : rows.get(0);
		}
		if (row == null)
		{
			return null;
		}
		Object[] name = client.getDBTableField(row, DBTableID.SlayerTask.COL_NAME_LOWERCASE, 0);
		return name.length == 0 ? null : ((String) name[0]).toLowerCase();
	}

	private static boolean needs(SlayerItem item, String monsterName)
	{
		return monsterName != null && item.getMonsters().contains(monsterName.toLowerCase());
	}

	/**
	 * Whether the player has the item where it's needed: worn, or for items carried to finish a monster off,
	 * worn or in the inventory.
	 */
	private boolean hasItem(SlayerItem item)
	{
		List<String> worn = names(InventoryID.WORN);
		switch (item)
		{
			case SHAYZIEN_ARMOUR:
				return missingShayzienPieces(worn).isEmpty();
			case LEAF_BLADED_WEAPON:
				for (String name : worn)
				{
					if (isLeafBladedJob(name) || BROAD_AMMO.contains(name))
					{
						return true;
					}
				}
				return false;
			case WITCHWOOD_ICON:
				if (client.isPrayerActive(Prayer.PROTECT_FROM_MELEE))
				{
					return true;
				}
				break;
			default:
				break;
		}
		if (worn.stream().anyMatch(name -> doesJob(item, name)))
		{
			return true;
		}
		return item.getUse() == SlayerItem.Use.CARRY
			&& names(InventoryID.INV).stream().anyMatch(name -> doesJob(item, name));
	}

	/**
	 * The name of an item in the inventory that would do the job if equipped, or null. For the Shayzien
	 * armour, only when every missing piece is there.
	 */
	private String spareInInventory(SlayerItem item)
	{
		if (item.getUse() == SlayerItem.Use.CARRY)
		{
			return null;
		}
		List<String> inventory = names(InventoryID.INV);
		if (item == SlayerItem.SHAYZIEN_ARMOUR)
		{
			List<String> missing = missingShayzienPieces(names(InventoryID.WORN));
			return inventory.containsAll(missing) ? "Shayzien armour (5)" : null;
		}
		for (String name : inventory)
		{
			boolean job = item == SlayerItem.LEAF_BLADED_WEAPON
				? isLeafBladedJob(name) || BROAD_AMMO.contains(name)
				: doesJob(item, name);
			if (job)
			{
				return Character.toUpperCase(name.charAt(0)) + name.substring(1);
			}
		}
		return null;
	}

	private boolean doesJob(SlayerItem item, String name)
	{
		if (item == SlayerItem.FUNGICIDE_SPRAY)
		{
			return name.startsWith("fungicide spray") && !name.equals("fungicide spray 0");
		}
		if (item.getItemNames().contains(name))
		{
			return true;
		}
		return name.contains("slayer helmet")
			&& SLAYER_HELMET_JOBS.contains(item.getDisplayName().toLowerCase());
	}

	private static boolean isLeafBladedJob(String name)
	{
		return name.startsWith("leaf-bladed") || name.startsWith("slayer's staff");
	}

	private List<String> missingShayzienPieces(List<String> worn)
	{
		List<String> missing = new ArrayList<>();
		for (String piece : SHAYZIEN_PIECES)
		{
			if (worn.contains(piece))
			{
				continue;
			}
			// With the hard Kourend & Kebos diary, a Slayer helmet can stand in for the helm.
			if (piece.equals("shayzien helm (5)") && client.getVarbitValue(VarbitID.KOUREND_DIARY_HARD_COMPLETE) == 1
				&& worn.stream().anyMatch(name -> name.contains("slayer helmet")))
			{
				continue;
			}
			missing.add(piece);
		}
		return missing;
	}

	/**
	 * The lower-case names of the items in a container.
	 */
	private List<String> names(int containerId)
	{
		ItemContainer container = client.getItemContainer(containerId);
		if (container == null)
		{
			return List.of();
		}
		List<String> names = new ArrayList<>();
		for (Item each : container.getItems())
		{
			if (each.getId() <= 0)
			{
				continue;
			}
			names.add(itemNames.computeIfAbsent(each.getId(),
				id -> itemManager.getItemComposition(id).getName().toLowerCase()));
		}
		return names;
	}

	// Each item's settings are keyed by its config key, e.g. "rockHammerSlayerEnabled".

	private boolean enabled(SlayerItem item)
	{
		Boolean value = configManager.getConfiguration(RemindMeConfig.GROUP,
			item.getConfigKey() + "SlayerEnabled", Boolean.class);
		return value == null || value;
	}

	private boolean flash(SlayerItem item)
	{
		return override(item, "SlayerFlashOverride").resolve(config.flash());
	}

	private SlayerTrigger trigger(SlayerItem item, SlayerTrigger global)
	{
		SlayerTriggerOverride value = configManager.getConfiguration(RemindMeConfig.GROUP,
			item.getConfigKey() + "SlayerTriggerOverride", SlayerTriggerOverride.class);
		return (value == null ? SlayerTriggerOverride.DEFAULT : value).resolve(global);
	}

	private ReminderOverride notify(SlayerItem item)
	{
		return override(item, "SlayerNotify");
	}

	private ReminderOverride override(SlayerItem item, String suffix)
	{
		ReminderOverride value = configManager.getConfiguration(RemindMeConfig.GROUP,
			item.getConfigKey() + suffix, ReminderOverride.class);
		return value == null ? ReminderOverride.DEFAULT : value;
	}
}
