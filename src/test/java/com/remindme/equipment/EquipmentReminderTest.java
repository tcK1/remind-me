package com.remindme.equipment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.remindme.CombatStyle;
import com.remindme.CombatStyleTracker;
import com.remindme.CombatTracker;
import com.remindme.Fakes;
import com.remindme.RemindMeConfig;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderFixture;
import com.remindme.ReminderMark;
import com.remindme.RunecraftAltar;
import com.remindme.equipment.ActivityTracker.Activity;
import java.util.List;
import java.util.Map;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.NPC;
import net.runelite.api.Skill;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.game.ItemEquipmentStats;
import net.runelite.client.game.ItemStats;
import org.junit.Before;
import org.junit.Test;

public class EquipmentReminderTest
{
	private ReminderFixture fixture;
	private CombatTracker combatTracker;
	private CombatStyleTracker combatStyleTracker;
	private ActivityTracker activityTracker;
	private EquipmentReminder reminder;

	@Before
	public void setUp()
	{
		fixture = new ReminderFixture();
		combatTracker = mock(CombatTracker.class);
		combatStyleTracker = mock(CombatStyleTracker.class);
		activityTracker = mock(ActivityTracker.class);
		when(combatStyleTracker.current()).thenReturn(CombatStyle.MELEE);
		Fakes.name(fixture.itemManager, null,
			ItemID.CRYSTALSHARD_NECKLACE, "Salve amulet",
			ItemID.LOTR_CRYSTALSHARD_NECKLACE_UPGRADE, "Salve amulet(e)",
			ItemID.NZONE_SALVE_AMULET, "Salve amulet(i)",
			ItemID.NZONE_SALVE_AMULET_E, "Salve amulet(ei)",
			ItemID.AMULET_OF_GLORY_4, "Amulet of glory(4)");
		when(fixture.client.getRealSkillLevel(Skill.HITPOINTS)).thenReturn(99);
		when(fixture.client.getBoostedSkillLevel(Skill.HITPOINTS)).thenReturn(99);
		reminder = new EquipmentReminder(fixture.services, combatTracker, combatStyleTracker, activityTracker);
		reminder.startUp(fixture.plugin);
		wear(Map.of());
	}

	private static String overlay(ChargedItem item)
	{
		return "remindMe" + Character.toUpperCase(item.getConfigKey().charAt(0)) + item.getConfigKey().substring(1)
			+ "Equip";
	}

	private Shown shown(ChargedItem item)
	{
		return fixture.shown(overlay(item));
	}

	private void carry(int... ids)
	{
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ids));
	}

	private void wear(Map<EquipmentInventorySlot, Integer> slots)
	{
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.worn(slots));
	}

	private void fight(String target)
	{
		when(combatTracker.isInCombat()).thenReturn(true);
		if (target != null)
		{
			NPC npc = mock(NPC.class);
			when(npc.getName()).thenReturn(target);
			when(combatTracker.target()).thenReturn(npc);
		}
	}

	private void amuletStats(int itemId)
	{
		ItemStats stats = new ItemStats(true, 0, 0,
			ItemEquipmentStats.builder().slot(EquipmentInventorySlot.AMULET.getSlotIdx()).build());
		when(fixture.itemManager.getItemStats(itemId)).thenReturn(stats);
	}

	@Test
	public void startsWithEachItemsIcon()
	{
		assertEquals(Integer.valueOf(ItemID.RING_OF_RECOIL), fixture.icons.get(overlay(ChargedItem.RING_OF_RECOIL)));
	}

	@Test
	public void combatJewelleryInInventoryDuringCombat()
	{
		fight(null);
		carry(ItemID.RING_OF_RECOIL, ItemID.JEWL_NECKLACE_OF_PHOENIX);
		reminder.update();
		assertEquals("Equip Ring of recoil", shown(ChargedItem.RING_OF_RECOIL).getTooltip());
		assertEquals(ReminderMark.EQUIP, shown(ChargedItem.RING_OF_RECOIL).getMark());
		assertEquals("Equip Phoenix necklace", shown(ChargedItem.PHOENIX_NECKLACE).getTooltip());
		assertEquals(List.of("Equip Ring of recoil!", "Equip Phoenix necklace!"), fixture.notifications);
	}

	@Test
	public void nothingOutOfCombat()
	{
		carry(ItemID.RING_OF_RECOIL);
		reminder.update();
		assertNull(shown(ChargedItem.RING_OF_RECOIL));
	}

	@Test
	public void nothingWhenAlreadyWornOrAlternativeWorn()
	{
		fight(null);
		carry(ItemID.RING_OF_RECOIL);
		wear(Map.of(EquipmentInventorySlot.RING, ItemID.RING_OF_RECOIL));
		reminder.update();
		assertNull(shown(ChargedItem.RING_OF_RECOIL));
		wear(Map.of(EquipmentInventorySlot.RING, ItemID.ZENYTE_RING_ENCHANTED_RECOIL));
		reminder.update();
		assertNull(shown(ChargedItem.RING_OF_RECOIL));
	}

	@Test
	public void nothingWithoutOneInInventory()
	{
		fight(null);
		carry(ItemID.RING_OF_LIFE);
		reminder.update();
		assertNull(shown(ChargedItem.RING_OF_RECOIL));
		assertEquals("Equip Ring of life", shown(ChargedItem.RING_OF_LIFE).getTooltip());
	}

	@Test
	public void disabledItemIsSkipped()
	{
		fixture.set("ringOfRecoilEquipEnabled", false);
		fight(null);
		carry(ItemID.RING_OF_RECOIL);
		reminder.update();
		assertNull(shown(ChargedItem.RING_OF_RECOIL));
	}

	@Test
	public void salveOnlyAgainstUndead()
	{
		carry(ItemID.CRYSTALSHARD_NECKLACE);
		fight("Goblin");
		reminder.update();
		assertNull(shown(ChargedItem.SALVE_AMULET));
		fight("Skeleton");
		reminder.update();
		assertEquals("Equip Salve amulet", shown(ChargedItem.SALVE_AMULET).getTooltip());
	}

	@Test
	public void salvePrefersBestVariant()
	{
		carry(ItemID.CRYSTALSHARD_NECKLACE, ItemID.NZONE_SALVE_AMULET, ItemID.LOTR_CRYSTALSHARD_NECKLACE_UPGRADE);
		fight("Zombie");
		reminder.update();
		assertEquals("Equip Salve amulet(e)", shown(ChargedItem.SALVE_AMULET).getTooltip());
	}

	@Test
	public void rangedAndMagicNeedImbuedSalve()
	{
		when(combatStyleTracker.current()).thenReturn(CombatStyle.RANGED);
		carry(ItemID.LOTR_CRYSTALSHARD_NECKLACE_UPGRADE);
		fight("Vorkath");
		reminder.update();
		assertNull(shown(ChargedItem.SALVE_AMULET));

		carry(ItemID.LOTR_CRYSTALSHARD_NECKLACE_UPGRADE, ItemID.NZONE_SALVE_AMULET);
		reminder.update();
		assertEquals("Equip Salve amulet(i)", shown(ChargedItem.SALVE_AMULET).getTooltip());
	}

	@Test
	public void unimbuedSalveWornForRangedIsNotEnough()
	{
		when(combatStyleTracker.current()).thenReturn(CombatStyle.MAGIC);
		wear(Map.of(EquipmentInventorySlot.AMULET, ItemID.CRYSTALSHARD_NECKLACE));
		carry(ItemID.NZONE_SALVE_AMULET_E);
		fight("Ghost");
		reminder.update();
		assertEquals("Equip Salve amulet(ei)", shown(ChargedItem.SALVE_AMULET).getTooltip());

		when(combatStyleTracker.current()).thenReturn(CombatStyle.MELEE);
		reminder.update();
		assertNull(shown(ChargedItem.SALVE_AMULET));
	}

	@Test
	public void efaritaysAidAgainstVampyres()
	{
		carry(ItemID.VAMPYRE_RING);
		fight("Feral Vampyre");
		reminder.update();
		assertEquals("Equip Efaritay's aid", shown(ChargedItem.EFARITAYS_AID).getTooltip());
		fight("Vyrewatch Sentinel");
		reminder.update();
		assertEquals("Equip Efaritay's aid", shown(ChargedItem.EFARITAYS_AID).getTooltip());
		fight("Verzik Vitur");
		reminder.update();
		assertEquals("Equip Efaritay's aid", shown(ChargedItem.EFARITAYS_AID).getTooltip());
		fight("Goblin");
		reminder.update();
		assertNull(shown(ChargedItem.EFARITAYS_AID));
	}

	@Test
	public void inoculationBraceletAgainstDiseaseSources()
	{
		carry(ItemID.JEWL_BRACELET_OF_INNOCULATION);
		fight("Zogre");
		reminder.update();
		assertEquals("Equip Inoculation bracelet", shown(ChargedItem.INOCULATION_BRACELET).getTooltip());
	}

	@Test
	public void slayerBraceletsOnlyOnTask()
	{
		carry(ItemID.BRACELET_OF_SLAUGHTER);
		fight("Goblin");
		reminder.update();
		assertNull(shown(ChargedItem.BRACELET_OF_SLAUGHTER));
		when(fixture.client.getVarpValue(VarPlayerID.SLAYER_COUNT)).thenReturn(20);
		reminder.update();
		assertEquals("Equip Bracelet of slaughter", shown(ChargedItem.BRACELET_OF_SLAUGHTER).getTooltip());
		wear(Map.of(EquipmentInventorySlot.GLOVES, ItemID.EXPEDITIOUS_BRACELET));
		reminder.update();
		assertNull(shown(ChargedItem.BRACELET_OF_SLAUGHTER));
	}

	@Test
	public void skillingJewelleryFollowsActivities()
	{
		carry(ItemID.DODGY_NECKLACE, ItemID.JEWL_BRACELET_OF_CLAY, ItemID.AMULET_OF_CHEMISTRY, ItemID.AMULET_OF_BOUNTY);
		reminder.update();
		assertNull(shown(ChargedItem.DODGY_NECKLACE));
		when(activityTracker.isDoing(Activity.PICKPOCKETING)).thenReturn(true);
		when(activityTracker.isDoing(Activity.MINING_CLAY)).thenReturn(true);
		when(activityTracker.isDoing(Activity.MAKING_POTIONS)).thenReturn(true);
		when(activityTracker.isDoing(Activity.FARMING_ALLOTMENT)).thenReturn(true);
		reminder.update();
		assertEquals("Equip Dodgy necklace", shown(ChargedItem.DODGY_NECKLACE).getTooltip());
		assertEquals("Equip Bracelet of clay", shown(ChargedItem.BRACELET_OF_CLAY).getTooltip());
		assertEquals("Equip Amulet of chemistry", shown(ChargedItem.AMULET_OF_CHEMISTRY).getTooltip());
		assertEquals("Equip Amulet of bounty", shown(ChargedItem.AMULET_OF_BOUNTY).getTooltip());
	}

	@Test
	public void ringOfForgingOnlyWhenSmeltingIron()
	{
		when(activityTracker.isDoing(Activity.SMELTING)).thenReturn(true);
		carry(ItemID.RING_OF_FORGING, ItemID.COPPER_ORE);
		reminder.update();
		assertNull(shown(ChargedItem.RING_OF_FORGING));
		carry(ItemID.RING_OF_FORGING, ItemID.IRON_ORE);
		reminder.update();
		assertEquals("Equip Ring of forging", shown(ChargedItem.RING_OF_FORGING).getTooltip());
	}

	@Test
	public void ringOfPursuitWithNooseWand()
	{
		carry(ItemID.RING_OF_PURSUIT);
		reminder.update();
		assertNull(shown(ChargedItem.RING_OF_PURSUIT));
		carry(ItemID.RING_OF_PURSUIT, ItemID.NOOSE_WAND);
		reminder.update();
		assertEquals("Equip Ring of pursuit", shown(ChargedItem.RING_OF_PURSUIT).getTooltip());
	}

	@Test
	public void flamtaerBraceletWhenRepairingWithMaterials()
	{
		when(activityTracker.isDoing(Activity.REPAIRING)).thenReturn(true);
		carry(ItemID.FLAMTAER_BRACELET);
		reminder.update();
		assertNull(shown(ChargedItem.FLAMTAER_BRACELET));
		carry(ItemID.FLAMTAER_BRACELET, ItemID.TIMBERBEAM);
		reminder.update();
		assertEquals("Equip Flamtaer bracelet", shown(ChargedItem.FLAMTAER_BRACELET).getTooltip());
	}

	@Test
	public void bindingNecklaceAtAltarWithCombiningRunes()
	{
		Fakes.standIn(fixture.client, fixture.player, RunecraftAltar.FIRE.getRegionId());
		carry(ItemID.MAGIC_EMERALD_NECKLACE, ItemID.BLANKRUNE_HIGH, ItemID.FIRERUNE);
		reminder.update();
		assertNull(shown(ChargedItem.BINDING_NECKLACE));
		carry(ItemID.MAGIC_EMERALD_NECKLACE, ItemID.BLANKRUNE_HIGH, ItemID.WATERRUNE);
		reminder.update();
		assertEquals("Equip Binding necklace", shown(ChargedItem.BINDING_NECKLACE).getTooltip());
	}

	@Test
	public void gogglesInBankAreRemembered()
	{
		when(activityTracker.isDoing(Activity.MAKING_POTIONS)).thenReturn(true);
		carry();
		reminder.update();
		assertNull(shown(ChargedItem.PRESCRIPTION_GOGGLES));

		reminder.onItemContainerChanged(new ItemContainerChanged(InventoryID.BANK,
			Fakes.container(ItemID.COINS, ItemID.MM_ALCHEMIST_HAT_ALT)));
		reminder.update();
		assertEquals("Your prescription goggles are in the bank", shown(ChargedItem.PRESCRIPTION_GOGGLES).getTooltip());

		reminder.onItemContainerChanged(new ItemContainerChanged(InventoryID.BANK, Fakes.container(ItemID.COINS)));
		reminder.update();
		assertNull(shown(ChargedItem.PRESCRIPTION_GOGGLES));
	}

	@Test
	public void bankStateIsSavedOnlyWhenItChanges()
	{
		for (int i = 0; i < 3; i++)
		{
			reminder.onItemContainerChanged(new ItemContainerChanged(InventoryID.BANK,
				Fakes.container(ItemID.MM_ALCHEMIST_HAT)));
		}
		verify(fixture.configManager, times(1))
			.setRSProfileConfiguration(eq(RemindMeConfig.GROUP), anyString(), any(Object.class));
	}

	@Test
	public void otherContainersDoNotTouchBankState()
	{
		reminder.onItemContainerChanged(new ItemContainerChanged(InventoryID.INV,
			Fakes.container(ItemID.MM_ALCHEMIST_HAT)));
		verify(fixture.configManager, times(0))
			.setRSProfileConfiguration(eq(RemindMeConfig.GROUP), anyString(), any(Object.class));
	}

	@Test
	public void bloodFuryAtHighHealthSaysUnequip()
	{
		wear(Map.of(EquipmentInventorySlot.AMULET, ItemID.BLOOD_AMULET));
		carry();
		fight("Goblin");
		reminder.update();
		assertEquals("Unequip Amulet of blood fury</br>Health is high: the amulet would only use up charges",
			shown(ChargedItem.AMULET_OF_BLOOD_FURY).getTooltip());
	}

	@Test
	public void bloodFurySuggestsAnotherAmulet()
	{
		amuletStats(ItemID.AMULET_OF_GLORY_4);
		wear(Map.of(EquipmentInventorySlot.AMULET, ItemID.BLOOD_AMULET));
		carry(ItemID.RING_OF_RECOIL, ItemID.AMULET_OF_GLORY_4);
		fight("Goblin");
		reminder.update();
		assertEquals("Swap to Amulet of glory(4)</br>Health is high: the amulet would only use up charges",
			shown(ChargedItem.AMULET_OF_BLOOD_FURY).getTooltip());
		org.junit.Assert.assertTrue(fixture.notifications.contains(
			"Swap to Amulet of glory(4): your health is high, the amulet would only use up charges."));
	}

	@Test
	public void bloodFuryBelowThresholdOrNotMeleeIsFine()
	{
		wear(Map.of(EquipmentInventorySlot.AMULET, ItemID.BLOOD_AMULET));
		carry();
		fight("Goblin");
		when(fixture.client.getBoostedSkillLevel(Skill.HITPOINTS)).thenReturn(94);
		reminder.update();
		assertNull(shown(ChargedItem.AMULET_OF_BLOOD_FURY));

		when(fixture.client.getBoostedSkillLevel(Skill.HITPOINTS)).thenReturn(99);
		when(combatStyleTracker.current()).thenReturn(CombatStyle.RANGED);
		reminder.update();
		assertNull(shown(ChargedItem.AMULET_OF_BLOOD_FURY));
	}

	@Test
	public void bloodFuryNotWornIsFine()
	{
		carry(ItemID.BLOOD_AMULET);
		fight("Goblin");
		reminder.update();
		assertNull(shown(ChargedItem.AMULET_OF_BLOOD_FURY));
	}
}
