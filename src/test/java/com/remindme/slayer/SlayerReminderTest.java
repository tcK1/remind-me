package com.remindme.slayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.remindme.Fakes;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderFixture;
import com.remindme.ReminderMark;
import com.remindme.SlayerTrigger;
import com.remindme.SlayerTriggerOverride;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.Prayer;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Before;
import org.junit.Test;

public class SlayerReminderTest
{
	// The player stands at the south-west corner of Lumbridge's region.
	private static final int X = 3200;
	private static final int Y = 3200;

	private static final int ROCK_HAMMER = 1;
	private static final int EARMUFFS = 2;
	private static final int SLAYER_HELMET = 3;
	private static final int WITCHWOOD = 4;
	private static final int SPRAY_EMPTY = 5;
	private static final int SPRAY = 6;
	private static final int LEAF_SPEAR = 7;
	private static final int BROAD_BOLTS = 8;
	private static final int SHAYZIEN_HELM = 10;
	private static final int SHAYZIEN_BODY = 11;
	private static final int SHAYZIEN_GREAVES = 12;
	private static final int SHAYZIEN_GLOVES = 13;
	private static final int SHAYZIEN_BOOTS = 14;

	private static final int GARGOYLES = 46;
	private static final int GARGOYLES_ROW = 1046;
	private static final int GUARDIANS_BOSS = 3;
	private static final int GUARDIANS_SUBROW = 2003;
	private static final int GUARDIANS_ROW = 1098;

	private ReminderFixture fixture;
	private SlayerReminder reminder;
	private Map<EquipmentInventorySlot, Integer> worn;

	@Before
	public void setUp()
	{
		fixture = new ReminderFixture();
		Fakes.name(fixture.itemManager, null, ROCK_HAMMER, "Rock hammer", EARMUFFS, "Earmuffs",
			SLAYER_HELMET, "Slayer helmet (i)", WITCHWOOD, "Witchwood icon", SPRAY_EMPTY, "Fungicide spray 0",
			SPRAY, "Fungicide spray 6", LEAF_SPEAR, "Leaf-bladed spear", BROAD_BOLTS, "Broad bolts",
			SHAYZIEN_HELM, "Shayzien helm (5)", SHAYZIEN_BODY, "Shayzien body (5)",
			SHAYZIEN_GREAVES, "Shayzien greaves (5)", SHAYZIEN_GLOVES, "Shayzien gloves (5)",
			SHAYZIEN_BOOTS, "Shayzien boots (5)");
		task(GARGOYLES_ROW, "Gargoyles");
		when(fixture.client.getDBRowsByValue(DBTableID.SlayerTask.ID, DBTableID.SlayerTask.COL_ID, 0, GARGOYLES))
			.thenReturn(List.of(GARGOYLES_ROW));
		task(GUARDIANS_ROW, "The Grotesque Guardians");
		when(fixture.client.getDBRowsByValue(DBTableID.SlayerTaskSublist.ID,
			DBTableID.SlayerTaskSublist.COL_TASK_SUBTABLE_ID, 0, GUARDIANS_BOSS)).thenReturn(List.of(GUARDIANS_SUBROW));
		when(fixture.client.getDBTableField(GUARDIANS_SUBROW, DBTableID.SlayerTaskSublist.COL_TASK, 0))
			.thenReturn(new Object[]{GUARDIANS_ROW});
		when(fixture.client.getDBRowsByValue(anyInt(), anyInt(), anyInt(), org.mockito.ArgumentMatchers.eq(999)))
			.thenReturn(List.of());

		worn = new HashMap<>();
		wear();
		carry();
		reminder = new SlayerReminder(fixture.services);
		reminder.startUp(fixture.plugin);
	}

	private void task(int row, String name)
	{
		when(fixture.client.getDBTableField(row, DBTableID.SlayerTask.COL_NAME_LOWERCASE, 0))
			.thenReturn(new Object[]{name});
	}

	private void onTask(int taskId)
	{
		when(fixture.client.getVarpValue(VarPlayerID.SLAYER_COUNT)).thenReturn(30);
		when(fixture.client.getVarpValue(VarPlayerID.SLAYER_TARGET)).thenReturn(taskId);
	}

	private void trigger(SlayerTrigger trigger)
	{
		doReturn(trigger).when(fixture.config).slayerTrigger();
	}

	private NPC spawn(String name, int distance)
	{
		NPC npc = mock(NPC.class);
		when(npc.getName()).thenReturn(name);
		when(npc.getWorldLocation()).thenReturn(new WorldPoint(X + distance, Y, 0));
		reminder.onNpcSpawned(new NpcSpawned(npc));
		return npc;
	}

	private void carry(int... ids)
	{
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ids));
	}

	private void wear(Object... slotsAndIds)
	{
		worn.clear();
		for (int i = 0; i < slotsAndIds.length; i += 2)
		{
			worn.put((EquipmentInventorySlot) slotsAndIds[i], (Integer) slotsAndIds[i + 1]);
		}
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.worn(worn));
	}

	private Shown shown(SlayerItem item)
	{
		String key = item.getConfigKey();
		return fixture.shown("remindMe" + Character.toUpperCase(key.charAt(0)) + key.substring(1) + "Slayer");
	}

	@Test
	public void byDefaultNeedsTaskAndMonsterNearby()
	{
		spawn("Gargoyle", 5);
		reminder.update();
		assertNull(shown(SlayerItem.ROCK_HAMMER));

		onTask(GARGOYLES);
		reminder.update();
		Shown shown = shown(SlayerItem.ROCK_HAMMER);
		assertEquals(ReminderMark.MISSING, shown.getMark());
		assertEquals("No rock hammer</br>Needed for Gargoyle", shown.getTooltip());
		assertEquals(List.of("You have no rock hammer for Gargoyle!"), fixture.notifications);
	}

	@Test
	public void onTaskWithoutMonsterNearbyIsNotEnoughByDefault()
	{
		onTask(GARGOYLES);
		reminder.update();
		assertNull(shown(SlayerItem.ROCK_HAMMER));
	}

	@Test
	public void carriedItemInInventoryIsEnough()
	{
		onTask(GARGOYLES);
		spawn("Gargoyle", 5);
		carry(ROCK_HAMMER);
		reminder.update();
		assertNull(shown(SlayerItem.ROCK_HAMMER));
	}

	@Test
	public void nearbyTriggerIgnoresTask()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Banshee", 3);
		carry(EARMUFFS);
		reminder.update();
		Shown shown = shown(SlayerItem.EARMUFFS);
		assertEquals(ReminderMark.EQUIP, shown.getMark());
		assertEquals("Equip Earmuffs</br>Needed for Banshee", shown.getTooltip());
		assertEquals(List.of("Equip Earmuffs for Banshee!"), fixture.notifications);
	}

	@Test
	public void wornItemOrSlayerHelmetIsEnough()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Banshee", 3);
		wear(EquipmentInventorySlot.HEAD, EARMUFFS);
		reminder.update();
		assertNull(shown(SlayerItem.EARMUFFS));
		wear(EquipmentInventorySlot.HEAD, SLAYER_HELMET);
		reminder.update();
		assertNull(shown(SlayerItem.EARMUFFS));
	}

	@Test
	public void slayerHelmetInInventoryIsSuggested()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Banshee", 3);
		carry(SLAYER_HELMET);
		reminder.update();
		assertEquals("Equip Slayer helmet (i)</br>Needed for Banshee", shown(SlayerItem.EARMUFFS).getTooltip());
	}

	@Test
	public void wornItemMustBeWornNotCarried()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Cave horror", 3);
		carry(WITCHWOOD);
		reminder.update();
		assertEquals(ReminderMark.EQUIP, shown(SlayerItem.WITCHWOOD_ICON).getMark());
	}

	@Test
	public void protectFromMeleeStandsInForWitchwoodIcon()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Cave horror", 3);
		when(fixture.client.isPrayerActive(Prayer.PROTECT_FROM_MELEE)).thenReturn(true);
		reminder.update();
		assertNull(shown(SlayerItem.WITCHWOOD_ICON));
	}

	@Test
	public void farDeadAndDespawnedMonstersDoNotCount()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Banshee", 16);
		reminder.update();
		assertNull(shown(SlayerItem.EARMUFFS));

		NPC dead = spawn("Banshee", 2);
		when(dead.isDead()).thenReturn(true);
		reminder.update();
		assertNull(shown(SlayerItem.EARMUFFS));

		NPC gone = spawn("Twisted Banshee", 2);
		reminder.onNpcDespawned(new NpcDespawned(gone));
		reminder.update();
		assertNull(shown(SlayerItem.EARMUFFS));
	}

	@Test
	public void monsterBeingFoughtCountsWherever()
	{
		trigger(SlayerTrigger.NEARBY);
		NPC far = mock(NPC.class);
		when(far.getName()).thenReturn("Kurask");
		when(fixture.player.getInteracting()).thenReturn(far);
		reminder.update();
		assertEquals("No leaf-bladed weapon</br>Needed for Kurask", shown(SlayerItem.LEAF_BLADED_WEAPON).getTooltip());
	}

	@Test
	public void changedNpcIsTrackedUnderItsNewName()
	{
		trigger(SlayerTrigger.NEARBY);
		NPC npc = spawn("Goblin", 2);
		reminder.update();
		assertNull(shown(SlayerItem.FUNGICIDE_SPRAY));
		when(npc.getName()).thenReturn("Zygomite");
		reminder.onNpcChanged(new NpcChanged(npc, null));
		reminder.update();
		assertEquals("No fungicide spray</br>Needed for Zygomite", shown(SlayerItem.FUNGICIDE_SPRAY).getTooltip());
	}

	@Test
	public void emptySprayDoesNotCount()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Fungi", 2);
		carry(SPRAY_EMPTY);
		reminder.update();
		assertEquals(ReminderMark.MISSING, shown(SlayerItem.FUNGICIDE_SPRAY).getMark());
		carry(SPRAY_EMPTY, SPRAY);
		reminder.update();
		assertNull(shown(SlayerItem.FUNGICIDE_SPRAY));
	}

	@Test
	public void leafBladedWeaponsAndBroadAmmo()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Turoth", 2);
		carry(LEAF_SPEAR);
		reminder.update();
		assertEquals("Equip Leaf-bladed spear</br>Needed for Turoth", shown(SlayerItem.LEAF_BLADED_WEAPON).getTooltip());
		wear(EquipmentInventorySlot.AMMO, BROAD_BOLTS);
		reminder.update();
		assertNull(shown(SlayerItem.LEAF_BLADED_WEAPON));
	}

	@Test
	public void shayzienArmourNeedsEveryPiece()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Lizardman shaman", 2);
		wear(EquipmentInventorySlot.HEAD, SHAYZIEN_HELM, EquipmentInventorySlot.BODY, SHAYZIEN_BODY,
			EquipmentInventorySlot.LEGS, SHAYZIEN_GREAVES);
		carry(SHAYZIEN_GLOVES);
		reminder.update();
		assertEquals(ReminderMark.MISSING, shown(SlayerItem.SHAYZIEN_ARMOUR).getMark());

		carry(SHAYZIEN_GLOVES, SHAYZIEN_BOOTS);
		reminder.update();
		assertEquals("Equip Shayzien armour (5)</br>Needed for Lizardman shaman",
			shown(SlayerItem.SHAYZIEN_ARMOUR).getTooltip());

		wear(EquipmentInventorySlot.HEAD, SHAYZIEN_HELM, EquipmentInventorySlot.BODY, SHAYZIEN_BODY,
			EquipmentInventorySlot.LEGS, SHAYZIEN_GREAVES, EquipmentInventorySlot.GLOVES, SHAYZIEN_GLOVES,
			EquipmentInventorySlot.BOOTS, SHAYZIEN_BOOTS);
		reminder.update();
		assertNull(shown(SlayerItem.SHAYZIEN_ARMOUR));
	}

	@Test
	public void slayerHelmetReplacesShayzienHelmWithHardDiary()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Lizardman shaman", 2);
		wear(EquipmentInventorySlot.HEAD, SLAYER_HELMET, EquipmentInventorySlot.BODY, SHAYZIEN_BODY,
			EquipmentInventorySlot.LEGS, SHAYZIEN_GREAVES, EquipmentInventorySlot.GLOVES, SHAYZIEN_GLOVES,
			EquipmentInventorySlot.BOOTS, SHAYZIEN_BOOTS);
		reminder.update();
		assertEquals(ReminderMark.MISSING, shown(SlayerItem.SHAYZIEN_ARMOUR).getMark());
		when(fixture.client.getVarbitValue(VarbitID.KOUREND_DIARY_HARD_COMPLETE)).thenReturn(1);
		reminder.update();
		assertNull(shown(SlayerItem.SHAYZIEN_ARMOUR));
	}

	@Test
	public void nearbyOrTaskFallsBackToTask()
	{
		trigger(SlayerTrigger.NEARBY_OR_TASK);
		onTask(GARGOYLES);
		reminder.update();
		assertEquals("No rock hammer</br>Needed for your gargoyles task", shown(SlayerItem.ROCK_HAMMER).getTooltip());
		spawn("Gargoyle", 1);
		reminder.update();
		assertEquals("No rock hammer</br>Needed for Gargoyle", shown(SlayerItem.ROCK_HAMMER).getTooltip());
	}

	@Test
	public void taskTriggerIgnoresMonsters()
	{
		trigger(SlayerTrigger.TASK);
		spawn("Gargoyle", 1);
		reminder.update();
		assertNull(shown(SlayerItem.ROCK_HAMMER));
		onTask(GARGOYLES);
		reminder.update();
		assertEquals("No rock hammer</br>Needed for your gargoyles task", shown(SlayerItem.ROCK_HAMMER).getTooltip());
	}

	@Test
	public void bossTaskIsLookedUpThroughSublist()
	{
		trigger(SlayerTrigger.TASK);
		onTask(98);
		when(fixture.client.getVarbitValue(VarbitID.SLAYER_TARGET_BOSSID)).thenReturn(GUARDIANS_BOSS);
		reminder.update();
		assertEquals("No rock hammer</br>Needed for your grotesque guardians task",
			shown(SlayerItem.ROCK_HAMMER).getTooltip());
	}

	@Test
	public void unknownTaskMeansNoTask()
	{
		trigger(SlayerTrigger.TASK);
		onTask(999);
		reminder.update();
		assertNull(shown(SlayerItem.ROCK_HAMMER));
	}

	@Test
	public void taskIsLookedUpOnlyWhenItChanges()
	{
		trigger(SlayerTrigger.TASK);
		onTask(GARGOYLES);
		reminder.update();
		reminder.update();
		reminder.update();
		verify(fixture.client, times(1)).getDBRowsByValue(DBTableID.SlayerTask.ID, DBTableID.SlayerTask.COL_ID, 0,
			GARGOYLES);
		onTask(999);
		reminder.update();
		assertNull(shown(SlayerItem.ROCK_HAMMER));
	}

	@Test
	public void perItemTriggerOverride()
	{
		onTask(GARGOYLES);
		fixture.set("rockHammerSlayerTriggerOverride", SlayerTriggerOverride.TASK);
		reminder.update();
		assertEquals("No rock hammer</br>Needed for your gargoyles task", shown(SlayerItem.ROCK_HAMMER).getTooltip());
	}

	@Test
	public void grotesqueGuardiansRoofCountsAsNearby()
	{
		trigger(SlayerTrigger.NEARBY);
		Fakes.standIn(fixture.client, fixture.player, 6727);
		reminder.update();
		assertEquals("No rock hammer</br>Needed for the Grotesque Guardians", shown(SlayerItem.ROCK_HAMMER).getTooltip());
	}

	@Test
	public void scanPicksUpMonstersAlreadyAround()
	{
		trigger(SlayerTrigger.NEARBY);
		NPC banshee = mock(NPC.class);
		when(banshee.getName()).thenReturn("Banshee");
		when(banshee.getWorldLocation()).thenReturn(new WorldPoint(X + 1, Y, 0));
		WorldView worldView = fixture.client.getTopLevelWorldView();
		List<NPC> npcs = new ArrayList<>(List.of(banshee));
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> set = mock(IndexedObjectSet.class);
		when(set.iterator()).thenAnswer(call -> npcs.iterator());
		when(worldView.npcs()).thenAnswer(call -> set);
		reminder.scanScene();
		reminder.update();
		assertEquals(ReminderMark.MISSING, shown(SlayerItem.EARMUFFS).getMark());
	}

	@Test
	public void logoutForgetsMonsters()
	{
		trigger(SlayerTrigger.NEARBY);
		spawn("Banshee", 1);
		reminder.hide();
		reminder.update();
		assertNull(shown(SlayerItem.EARMUFFS));
	}
}
