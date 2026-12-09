package com.remindme.spell;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import com.remindme.Fakes;
import com.remindme.ReminderMark;
import com.remindme.Rune;
import com.remindme.RunecraftAltar;
import com.remindme.status.StatusTracker;
import java.util.List;
import java.util.Map;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.MenuAction;
import net.runelite.api.Skill;
import net.runelite.api.WorldType;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Before;
import org.junit.Test;

/**
 * Each spell's own conditions for its reminder.
 */
public class SpellsTest
{
	private SpellFixture fixture;

	@Before
	public void setUp()
	{
		fixture = new SpellFixture();
	}

	private <T extends SpellReminder> T start(T reminder)
	{
		reminder.startUp(fixture.plugin);
		return reminder;
	}

	// --- Charge ---

	private static final int GOD_CAPE = 100;

	@Test
	public void chargeNeedsGodSpellCapeAndNoCharge()
	{
		ChargeReminder charge = start(new ChargeReminder(fixture.spellServices));
		fixture.spellbook(Spellbook.STANDARD);
		fixture.inCombat(true);
		when(fixture.spellCastTracker.isUsing(any())).thenReturn(true);
		Fakes.name(null, fixture.client, GOD_CAPE, "Imbued saradomin cape");
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.container(GOD_CAPE));
		charge.update();
		assertEquals("Cast Charge", fixture.tooltip("remindMeCharge"));

		charge.onChatMessage(Fakes.gameMessage("You feel charged with magic power."));
		charge.update();
		assertNull(fixture.tooltip("remindMeCharge"));

		charge.onChatMessage(Fakes.gameMessage("<col=ef1020>Your magical charge fades away.</col>"));
		charge.update();
		assertEquals("Cast Charge", fixture.tooltip("remindMeCharge"));
	}

	@Test
	public void chargeAssumedOverAfterSevenMinutes()
	{
		ChargeReminder charge = start(new ChargeReminder(fixture.spellServices));
		fixture.inCombat(true);
		when(fixture.spellCastTracker.isUsing(any())).thenReturn(true);
		Fakes.name(null, fixture.client, GOD_CAPE, "Zamorak max cape");
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(GOD_CAPE));
		charge.onChatMessage(Fakes.gameMessage("You feel charged with magic power."));
		fixture.ticks.advance(699);
		charge.update();
		assertNull(fixture.tooltip("remindMeCharge"));
		fixture.ticks.advance(1);
		charge.update();
		assertEquals("Cast Charge", fixture.tooltip("remindMeCharge"));
	}

	@Test
	public void chargeNeedsGodCapeAndGodSpell()
	{
		ChargeReminder charge = start(new ChargeReminder(fixture.spellServices));
		fixture.inCombat(true);
		when(fixture.spellCastTracker.isUsing(any())).thenReturn(true);
		Fakes.name(null, fixture.client, GOD_CAPE, "Fire cape");
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.container(GOD_CAPE));
		charge.update();
		assertNull(fixture.tooltip("remindMeCharge"));

		Fakes.name(null, fixture.client, GOD_CAPE, "Guthix cape");
		when(fixture.spellCastTracker.isUsing(any())).thenReturn(false);
		charge.update();
		assertNull(fixture.tooltip("remindMeCharge"));
	}

	// --- Vengeance ---

	private VengeanceReminder vengeance()
	{
		fixture.spellbook(Spellbook.LUNAR);
		fixture.inCombat(true);
		when(fixture.client.getRealSkillLevel(Skill.HITPOINTS)).thenReturn(99);
		when(fixture.client.getBoostedSkillLevel(Skill.HITPOINTS)).thenReturn(99);
		when(fixture.client.getWorldType()).thenReturn(java.util.EnumSet.noneOf(WorldType.class));
		return start(new VengeanceReminder(fixture.spellServices));
	}

	@Test
	public void vengeanceOnlyInPvpByDefault()
	{
		VengeanceReminder vengeance = vengeance();
		vengeance.update();
		assertNull(fixture.tooltip("remindMeVengeance"));

		fixture.set(VarbitID.INSIDE_WILDERNESS, 1);
		when(fixture.combatTracker.isFightingPlayer()).thenReturn(true);
		vengeance.update();
		assertEquals("Cast Vengeance", fixture.tooltip("remindMeVengeance"));
	}

	@Test
	public void vengeanceOnPvpWorld()
	{
		VengeanceReminder vengeance = vengeance();
		when(fixture.client.getWorldType()).thenReturn(java.util.EnumSet.of(WorldType.PVP));
		when(fixture.combatTracker.isFightingPlayer()).thenReturn(true);
		vengeance.update();
		assertEquals("Cast Vengeance", fixture.tooltip("remindMeVengeance"));
	}

	@Test
	public void vengeanceNotAtLowHealth()
	{
		VengeanceReminder vengeance = vengeance();
		fixture.set(VarbitID.INSIDE_WILDERNESS, 1);
		when(fixture.combatTracker.isFightingPlayer()).thenReturn(true);
		when(fixture.client.getBoostedSkillLevel(Skill.HITPOINTS)).thenReturn(49);
		vengeance.update();
		assertNull(fixture.tooltip("remindMeVengeance"));
	}

	@Test
	public void vengeanceAnyCombatWhenNotPvpOnly()
	{
		VengeanceReminder vengeance = vengeance();
		doReturn(false).when(fixture.config).vengeancePvpOnly();
		vengeance.update();
		assertEquals("Cast Vengeance", fixture.tooltip("remindMeVengeance"));
	}

	@Test
	public void vengeanceNotWhileActiveOrOnCooldown()
	{
		VengeanceReminder vengeance = vengeance();
		doReturn(false).when(fixture.config).vengeancePvpOnly();
		fixture.set(VarbitID.VENGEANCE_REBOUND, 1);
		vengeance.update();
		assertNull(fixture.tooltip("remindMeVengeance"));
		fixture.set(VarbitID.VENGEANCE_REBOUND, 0);
		fixture.set(VarbitID.VENGEANCE_TIMELIMIT, 1);
		vengeance.update();
		assertNull(fixture.tooltip("remindMeVengeance"));
	}

	// --- Death Charge ---

	@Test
	public void deathChargeAtOrBelowSpecialAttackThreshold()
	{
		DeathChargeReminder deathCharge = start(new DeathChargeReminder(fixture.spellServices));
		fixture.spellbook(Spellbook.ARCEUUS);
		fixture.inCombat(true);
		when(fixture.client.getVarpValue(VarPlayerID.SA_ENERGY)).thenReturn(860);
		deathCharge.update();
		assertNull(fixture.tooltip("remindMeDeathCharge"));
		when(fixture.client.getVarpValue(VarPlayerID.SA_ENERGY)).thenReturn(850);
		deathCharge.update();
		assertEquals("Cast Death Charge</br>Special attack: 85%", fixture.tooltip("remindMeDeathCharge"));
		fixture.set(VarbitID.ARCEUUS_DEATH_CHARGE_COOLDOWN, 1);
		deathCharge.update();
		assertNull(fixture.tooltip("remindMeDeathCharge"));
	}

	// --- Shadow Veil ---

	@Test
	public void shadowVeilWhilePickpocketing()
	{
		ShadowVeilReminder veil = start(new ShadowVeilReminder(fixture.spellServices));
		fixture.spellbook(Spellbook.ARCEUUS);
		veil.update();
		assertNull(fixture.tooltip("remindMeShadowVeil"));
		veil.onMenuOptionClicked(Fakes.menuClick("Pickpocket", "Master Farmer", MenuAction.NPC_THIRD_OPTION));
		veil.update();
		assertEquals("Cast Shadow Veil", fixture.tooltip("remindMeShadowVeil"));
		fixture.ticks.advance(11);
		veil.update();
		assertNull(fixture.tooltip("remindMeShadowVeil"));
	}

	@Test
	public void shadowVeilNotWhileActive()
	{
		ShadowVeilReminder veil = start(new ShadowVeilReminder(fixture.spellServices));
		fixture.spellbook(Spellbook.ARCEUUS);
		veil.onMenuOptionClicked(Fakes.menuClick("Pickpocket", "Man", MenuAction.NPC_THIRD_OPTION));
		fixture.set(VarbitID.ARCEUUS_SHADOW_VEIL_ACTIVE, 1);
		veil.update();
		assertNull(fixture.tooltip("remindMeShadowVeil"));
		veil.hide();
		fixture.set(VarbitID.ARCEUUS_SHADOW_VEIL_ACTIVE, 0);
		veil.update();
		assertNull(fixture.tooltip("remindMeShadowVeil"));
	}

	// --- Mark of Darkness ---

	@Test
	public void markOfDarknessWithDemonbaneSpells()
	{
		MarkOfDarknessReminder mark = start(new MarkOfDarknessReminder(fixture.spellServices));
		fixture.spellbook(Spellbook.ARCEUUS);
		fixture.inCombat(true);
		mark.update();
		assertNull(fixture.tooltip("remindMeMarkOfDarkness"));
		when(fixture.spellCastTracker.isUsing(DemonbaneGear.SPELLS)).thenReturn(true);
		mark.update();
		assertEquals("Cast Mark of Darkness", fixture.tooltip("remindMeMarkOfDarkness"));

		mark.onChatMessage(Fakes.gameMessage("You have placed a Mark of Darkness upon yourself."));
		mark.update();
		assertNull(fixture.tooltip("remindMeMarkOfDarkness"));
		fixture.ticks.advance(99 * 15);
		mark.update();
		assertEquals("Cast Mark of Darkness", fixture.tooltip("remindMeMarkOfDarkness"));

		mark.onChatMessage(Fakes.gameMessage("You have placed a Mark of Darkness upon yourself."));
		mark.onChatMessage(Fakes.gameMessage("Your Mark of Darkness has faded away."));
		mark.update();
		assertEquals("Cast Mark of Darkness", fixture.tooltip("remindMeMarkOfDarkness"));
	}

	// --- Ward of Arceuus and corruption ---

	private static final int ARCLIGHT = 200;

	@Test
	public void wardWithDemonbaneWeapon()
	{
		WardOfArceuusReminder ward = start(new WardOfArceuusReminder(fixture.spellServices));
		fixture.spellbook(Spellbook.ARCEUUS);
		fixture.inCombat(true);
		ward.update();
		assertNull(fixture.tooltip("remindMeWardOfArceuus"));

		Fakes.name(null, fixture.client, ARCLIGHT, "Arclight");
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.worn(Map.of(EquipmentInventorySlot.WEAPON, ARCLIGHT)));
		assertTrue(DemonbaneGear.isWeaponEquipped(fixture.client));
		ward.update();
		assertEquals("Cast Ward of Arceuus", fixture.tooltip("remindMeWardOfArceuus"));
	}

	@Test
	public void wardLastsOneTickPerMagicLevelAfterCooldownStarts()
	{
		WardOfArceuusReminder ward = start(new WardOfArceuusReminder(fixture.spellServices));
		fixture.set(VarbitID.ARCEUUS_WARD_COOLDOWN, 1);
		ward.update();
		assertTrue(ward.isUpOrOnCooldown());
		fixture.set(VarbitID.ARCEUUS_WARD_COOLDOWN, 0);
		fixture.ticks.advance(98);
		ward.update();
		assertTrue(ward.isUpOrOnCooldown());
		fixture.ticks.advance(1);
		ward.update();
		assertFalse(ward.isUpOrOnCooldown());
	}

	@Test
	public void wardTrackingRunsEvenWhenItsReminderIsOff()
	{
		doReturn(false).when(fixture.config).wardOfArceuusCastEnabled();
		WardOfArceuusReminder ward = start(new WardOfArceuusReminder(fixture.spellServices));
		fixture.set(VarbitID.ARCEUUS_WARD_COOLDOWN, 1);
		ward.update();
		assertTrue(ward.isUpOrOnCooldown());
	}

	@Test
	public void demonbaneWeaponNeedsToBeWielded()
	{
		assertFalse(DemonbaneGear.isWeaponEquipped(fixture.client));
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.worn(Map.of()));
		assertFalse(DemonbaneGear.isWeaponEquipped(fixture.client));
	}

	@Test
	public void corruptionCuredWithWard()
	{
		StatusTracker statusTracker = org.mockito.Mockito.mock(StatusTracker.class);
		WardOfArceuusReminder ward = start(new WardOfArceuusReminder(fixture.spellServices));
		CorruptionReminder corruption = start(new CorruptionReminder(fixture.spellServices, statusTracker, ward));
		fixture.spellbook(Spellbook.ARCEUUS);
		corruption.update();
		assertNull(fixture.shown("remindMeStatusCorruption"));

		when(statusTracker.isCorrupted()).thenReturn(true);
		corruption.update();
		assertEquals(ReminderMark.CURE, fixture.shown("remindMeStatusCorruption").getMark());
		assertEquals("Corrupted: cast Ward of Arceuus", fixture.tooltip("remindMeStatusCorruption"));
		assertEquals(List.of("Corrupted! Cast Ward of Arceuus."), fixture.notifications);

		fixture.set(VarbitID.ARCEUUS_WARD_COOLDOWN, 1);
		ward.update();
		corruption.update();
		assertNull(fixture.shown("remindMeStatusCorruption"));
	}

	// --- Magic Imbue ---

	@Test
	public void magicImbueAtAltarWithOtherRunesAndNoTalisman()
	{
		MagicImbueReminder imbue = start(new MagicImbueReminder(fixture.spellServices));
		fixture.spellbook(Spellbook.LUNAR);
		Fakes.standIn(fixture.client, fixture.player, RunecraftAltar.FIRE.getRegionId());
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ItemID.BLANKRUNE_HIGH, ItemID.WATERRUNE));
		imbue.update();
		assertEquals("Cast Magic Imbue", fixture.tooltip("remindMeMagicImbue"));

		Fakes.put(fixture.client, InventoryID.INV,
			Fakes.container(ItemID.BLANKRUNE_HIGH, ItemID.WATERRUNE, ItemID.WATER_TALISMAN));
		imbue.update();
		assertNull(fixture.tooltip("remindMeMagicImbue"));

		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ItemID.BLANKRUNE_HIGH, ItemID.WATERRUNE));
		fixture.set(VarbitID.MAGIC_IMBUE_ACTIVE, 1);
		imbue.update();
		assertNull(fixture.tooltip("remindMeMagicImbue"));
	}

	@Test
	public void magicImbueRequirementsNearBank()
	{
		MagicImbueReminder imbue = start(new MagicImbueReminder(fixture.spellServices));
		when(fixture.bankTracker.isNearBank()).thenReturn(true);
		fixture.spellbook(Spellbook.LUNAR);
		Fakes.put(fixture.client, InventoryID.INV, Fakes.empty());
		fixture.runes(Rune.ASTRAL, 1);
		imbue.update();
		// Only the spellbook is ready: not enough to warn.
		assertNull(fixture.shown("remindMeMagicImbue"));

		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ItemID.BLANKRUNE_HIGH));
		imbue.update();
		assertEquals(ReminderMark.MISSING, fixture.shown("remindMeMagicImbue").getMark());
		assertEquals("Can't cast Magic Imbue, missing:</br>Astral rune (1/2)", fixture.tooltip("remindMeMagicImbue"));
		assertEquals(List.of("Can't cast Magic Imbue, missing: Astral rune (1/2)"), fixture.notifications);
	}

	@Test
	public void requirementsNotInCombatOrAwayFromBank()
	{
		MagicImbueReminder imbue = start(new MagicImbueReminder(fixture.spellServices));
		fixture.spellbook(Spellbook.STANDARD);
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ItemID.BLANKRUNE_HIGH));
		imbue.update();
		assertNull(fixture.shown("remindMeMagicImbue"));
		when(fixture.bankTracker.isNearBank()).thenReturn(true);
		fixture.inCombat(true);
		imbue.update();
		assertNull(fixture.shown("remindMeMagicImbue"));
	}

	@Test
	public void editModeShowsRequirementsWhenCastIsOff()
	{
		doReturn(false).when(fixture.config).magicImbueCastEnabled();
		doReturn(true).when(fixture.config).editMode();
		start(new MagicImbueReminder(fixture.spellServices)).update();
		assertEquals("Magic Imbue requirements reminder (edit mode)", fixture.tooltip("remindMeMagicImbue"));
		assertEquals(ReminderMark.MISSING, fixture.shown("remindMeMagicImbue").getMark());
	}
}
