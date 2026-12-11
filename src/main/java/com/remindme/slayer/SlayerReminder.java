package com.remindme.slayer;

import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderGroup;
import com.remindme.ReminderMark;
import com.remindme.ReminderServices;
import com.remindme.SlayerTrigger;
import com.remindme.SlayerTriggerOverride;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Actor;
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
import net.runelite.client.eventbus.Subscribe;

/**
 * Reminds the player of the Slayer equipment a monster needs, while they fight it or one is close by, or
 * while it's their Slayer task, depending on the Show when setting. When it isn't worn (or carried, for items
 * that finish a monster off): with one in the inventory, an orange "!" says to equip it; with none at all, a
 * red "!" says it's missing. One reminder per item.
 */
@Singleton
public class SlayerReminder extends ReminderGroup<SlayerItem>
{
	// How close a monster has to be, in tiles, to count as being in its area.
	private static final int NEARBY_TILES = 15;
	// SLAYER_TARGET's value for a boss task, whose boss is in SLAYER_TARGET_BOSSID.
	private static final int BOSS_TASK = 98;
	// The Slayer Tower roof, where the Grotesque Guardians are fought.
	private static final int GROTESQUE_GUARDIANS_REGION = 6727;
	private static final String GROTESQUE_GUARDIANS = "the Grotesque Guardians";

	private static final Set<String> SLAYER_HELMET_JOBS = Set.of("facemask", "earmuffs", "nose peg",
		"spiny helmet", "reinforced goggles");
	private static final String SHAYZIEN_HELM = "shayzien helm (5)";
	private static final List<String> SHAYZIEN_PIECES = List.of(SHAYZIEN_HELM, "shayzien body (5)",
		"shayzien greaves (5)", "shayzien gloves (5)", "shayzien boots (5)");
	private static final Set<String> BROAD_AMMO = Set.of("broad arrows", "broad bolts", "amethyst broad bolts");

	// Every monster that needs some Slayer item, in lower case.
	private final Set<String> monsterNames = new HashSet<>();
	// NPCs in the scene that need some Slayer item, kept up to date from spawn events.
	private final Set<NPC> monsters = new HashSet<>();

	// Worked out once per tick, for every reminder to use.
	// Lower-case name -> name as shown, of the monsters needing an item that are being fought or are nearby,
	// the one being fought first.
	private final Map<String, String> nearby = new LinkedHashMap<>();
	private boolean atGrotesqueGuardians;
	private String task;
	private List<String> worn = List.of();
	private List<String> inventory = List.of();

	// The task's name, kept until the task changes, as looking it up reads the game's database.
	private int taskId = -1;
	private int taskBossId = -1;
	private String taskName;

	@Inject
	SlayerReminder(ReminderServices services)
	{
		super(services, SlayerItem.class);
		for (SlayerItem item : SlayerItem.values())
		{
			monsterNames.addAll(item.getMonsters());
		}
	}

	@Override
	protected String settingsKey(SlayerItem item)
	{
		return item.getConfigKey() + "Slayer";
	}

	@Override
	protected int defaultIconItemId(SlayerItem item)
	{
		return item.getItemId();
	}

	@Override
	protected ReminderMark editModeMark()
	{
		return ReminderMark.EQUIP;
	}

	@Override
	protected String editModeName(SlayerItem item)
	{
		return item.getDisplayName() + " Slayer reminder";
	}

	@Override
	protected void reset()
	{
		monsters.clear();
		nearby.clear();
		taskId = -1;
		taskBossId = -1;
		taskName = null;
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

	@Override
	protected void beforeCheck()
	{
		task = currentTask();
		worn = names(InventoryID.WORN);
		inventory = names(InventoryID.INV);
		nearby.clear();
		atGrotesqueGuardians = false;
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}
		Actor target = player.getInteracting();
		if (target instanceof NPC && target.getName() != null)
		{
			nearby.put(target.getName().toLowerCase(), target.getName());
		}
		WorldPoint here = player.getWorldLocation();
		for (NPC npc : monsters)
		{
			if (!npc.isDead() && npc.getName() != null && npc.getWorldLocation().distanceTo(here) <= NEARBY_TILES)
			{
				nearby.putIfAbsent(npc.getName().toLowerCase(), npc.getName());
			}
		}
		atGrotesqueGuardians = WorldPoint.fromLocalInstance(client, player.getLocalLocation()).getRegionID()
			== GROTESQUE_GUARDIANS_REGION;
	}

	@Override
	protected Shown check(SlayerItem item)
	{
		SlayerTrigger trigger = setting(item, "TriggerOverride", SlayerTriggerOverride.class,
			SlayerTriggerOverride.DEFAULT).resolve(config.slayerTrigger());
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
		return monster == null || hasItem(item) ? null : reminder(item, monster);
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
		String name = item.getDisplayName().toLowerCase();
		return new Shown(ReminderMark.MISSING, "No " + name + "</br>Needed for " + monster, flash(item),
			List.of("You have no " + name + " for " + monster + "!"));
	}

	/**
	 * The name of a monster being fought, or close by, that needs the item, or null if there's none.
	 */
	private String monsterNeeding(SlayerItem item)
	{
		for (Map.Entry<String, String> monster : nearby.entrySet())
		{
			if (item.getMonsters().contains(monster.getKey()))
			{
				return monster.getValue();
			}
		}
		return item == SlayerItem.ROCK_HAMMER && atGrotesqueGuardians ? GROTESQUE_GUARDIANS : null;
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
		int id = client.getVarpValue(VarPlayerID.SLAYER_TARGET);
		int bossId = id == BOSS_TASK ? client.getVarbitValue(VarbitID.SLAYER_TARGET_BOSSID) : -1;
		if (id != taskId || bossId != taskBossId)
		{
			taskId = id;
			taskBossId = bossId;
			taskName = lookUpTask(id, bossId);
		}
		return taskName;
	}

	private String lookUpTask(int id, int bossId)
	{
		Integer row;
		if (id == BOSS_TASK)
		{
			// Boss tasks are listed separately, each pointing at its row in the task list.
			List<Integer> rows = client.getDBRowsByValue(DBTableID.SlayerTaskSublist.ID,
				DBTableID.SlayerTaskSublist.COL_TASK_SUBTABLE_ID, 0, bossId);
			if (rows.isEmpty())
			{
				return null;
			}
			Object[] task = client.getDBTableField(rows.get(0), DBTableID.SlayerTaskSublist.COL_TASK, 0);
			row = task.length == 0 ? null : (Integer) task[0];
		}
		else
		{
			List<Integer> rows = client.getDBRowsByValue(DBTableID.SlayerTask.ID, DBTableID.SlayerTask.COL_ID, 0, id);
			row = rows.isEmpty() ? null : rows.get(0);
		}
		if (row == null)
		{
			return null;
		}
		Object[] name = client.getDBTableField(row, DBTableID.SlayerTask.COL_NAME_LOWERCASE, 0);
		return name.length == 0 ? null : ((String) name[0]).toLowerCase();
	}

	/**
	 * Whether the player has the item where it's needed: worn, or for items carried to finish a monster off,
	 * worn or in the inventory.
	 */
	private boolean hasItem(SlayerItem item)
	{
		switch (item)
		{
			case SHAYZIEN_ARMOUR:
				return missingShayzienPieces().isEmpty();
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
		return item.getUse() == SlayerItem.Use.CARRY && inventory.stream().anyMatch(name -> doesJob(item, name));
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
		if (item == SlayerItem.SHAYZIEN_ARMOUR)
		{
			return inventory.containsAll(missingShayzienPieces()) ? item.getDisplayName() : null;
		}
		for (String name : inventory)
		{
			if (doesJob(item, name))
			{
				return Character.toUpperCase(name.charAt(0)) + name.substring(1);
			}
		}
		return null;
	}

	private static boolean doesJob(SlayerItem item, String name)
	{
		switch (item)
		{
			case FUNGICIDE_SPRAY:
				return name.startsWith("fungicide spray") && !name.equals("fungicide spray 0");
			case LEAF_BLADED_WEAPON:
				return name.startsWith("leaf-bladed") || name.startsWith("slayer's staff") || BROAD_AMMO.contains(name);
			default:
				return item.getItemNames().contains(name)
					|| (name.contains("slayer helmet") && SLAYER_HELMET_JOBS.contains(item.getDisplayName().toLowerCase()));
		}
	}

	private List<String> missingShayzienPieces()
	{
		List<String> missing = new ArrayList<>();
		for (String piece : SHAYZIEN_PIECES)
		{
			if (worn.contains(piece))
			{
				continue;
			}
			// With the hard Kourend & Kebos diary, a Slayer helmet can stand in for the helm.
			if (piece.equals(SHAYZIEN_HELM) && client.getVarbitValue(VarbitID.KOUREND_DIARY_HARD_COMPLETE) == 1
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
			if (each.getId() > 0)
			{
				names.add(lowerCaseName(each.getId()));
			}
		}
		return names;
	}
}
