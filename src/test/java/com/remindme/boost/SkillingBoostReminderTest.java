package com.remindme.boost;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;
import com.remindme.Fakes;
import com.remindme.ReminderFixture;
import java.util.List;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Skill;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import org.junit.Before;
import org.junit.Test;

public class SkillingBoostReminderTest
{
	private static final String MINING = "remindMeMiningBoost";
	private static final String FISHING = "remindMeFishingBoost";
	private static final int DRAGON_PICKAXE = 1;
	private static final int CRYSTAL_PICKAXE = 2;
	private static final int THIRD_AGE_PICKAXE = 3;
	private static final int RUNE_PICKAXE = 4;
	private static final int INFERNAL_HARPOON = 5;

	private ReminderFixture fixture;
	private SkillingBoostReminder reminder;

	@Before
	public void setUp()
	{
		fixture = new ReminderFixture();
		Fakes.name(fixture.itemManager, null, DRAGON_PICKAXE, "Dragon pickaxe", CRYSTAL_PICKAXE, "Crystal pickaxe",
			THIRD_AGE_PICKAXE, "3rd age pickaxe", RUNE_PICKAXE, "Rune pickaxe", INFERNAL_HARPOON,
			"Infernal harpoon (uncharged)");
		for (Skill skill : Skill.values())
		{
			level(skill, 99, 99);
		}
		when(fixture.client.getVarpValue(VarPlayerID.SA_ENERGY)).thenReturn(1000);
		reminder = new SkillingBoostReminder(fixture.services);
		reminder.startUp(fixture.plugin);
	}

	private void level(Skill skill, int real, int boosted)
	{
		when(fixture.client.getRealSkillLevel(skill)).thenReturn(real);
		when(fixture.client.getBoostedSkillLevel(skill)).thenReturn(boosted);
	}

	private void gainXp(Skill skill, int xp)
	{
		reminder.onStatChanged(new StatChanged(skill, xp, 99, 99));
	}

	private void train(Skill skill)
	{
		gainXp(skill, 1000);
		gainXp(skill, 1100);
	}

	private void carry(int... ids)
	{
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ids));
	}

	private void wield(int id)
	{
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.worn(java.util.Map.of(EquipmentInventorySlot.WEAPON, id)));
	}

	@Test
	public void wornToolRemindsToUseSpecialAttack()
	{
		wield(DRAGON_PICKAXE);
		train(Skill.MINING);
		reminder.update();
		assertEquals("Use the Dragon pickaxe's special attack</br>Mining: +0", fixture.shown(MINING).getTooltip());
		assertEquals(List.of("Use the Dragon pickaxe's special attack to boost Mining."), fixture.notifications);
	}

	@Test
	public void carriedToolRemindsToWieldIt()
	{
		carry(DRAGON_PICKAXE);
		train(Skill.MINING);
		reminder.update();
		assertEquals("Wield the Dragon pickaxe and use its special attack</br>Mining: +0",
			fixture.shown(MINING).getTooltip());
	}

	@Test
	public void firstExperienceReadingIsNotTraining()
	{
		carry(DRAGON_PICKAXE);
		gainXp(Skill.MINING, 1000);
		reminder.update();
		assertNull(fixture.shown(MINING));
	}

	@Test
	public void trainingLastsFiftyTicks()
	{
		carry(DRAGON_PICKAXE);
		train(Skill.MINING);
		fixture.ticks.advance(50);
		reminder.update();
		assertEquals(true, fixture.shown(MINING) != null);
		fixture.ticks.advance(1);
		reminder.update();
		assertNull(fixture.shown(MINING));
	}

	@Test
	public void needsFullSpecialAttackEnergy()
	{
		carry(DRAGON_PICKAXE);
		train(Skill.MINING);
		when(fixture.client.getVarpValue(VarPlayerID.SA_ENERGY)).thenReturn(990);
		reminder.update();
		assertNull(fixture.shown(MINING));
	}

	@Test
	public void alreadyBoostedNeedsNothing()
	{
		carry(DRAGON_PICKAXE);
		train(Skill.MINING);
		level(Skill.MINING, 99, 102);
		reminder.update();
		assertNull(fixture.shown(MINING));
	}

	@Test
	public void toolsWithoutSpecialAttackDoNotCount()
	{
		carry(RUNE_PICKAXE);
		train(Skill.MINING);
		reminder.update();
		assertNull(fixture.shown(MINING));
	}

	@Test
	public void carriedToolNeedsAttackToWield()
	{
		carry(DRAGON_PICKAXE);
		train(Skill.MINING);
		level(Skill.ATTACK, 59, 59);
		reminder.update();
		assertNull(fixture.shown(MINING));
		level(Skill.ATTACK, 59, 60);
		reminder.update();
		assertEquals(true, fixture.shown(MINING) != null);
	}

	@Test
	public void wornToolIgnoresLevels()
	{
		wield(DRAGON_PICKAXE);
		train(Skill.MINING);
		level(Skill.ATTACK, 1, 1);
		reminder.update();
		assertEquals(true, fixture.shown(MINING) != null);
	}

	@Test
	public void crystalNeedsAttackAndAgility()
	{
		carry(CRYSTAL_PICKAXE);
		train(Skill.MINING);
		level(Skill.ATTACK, 69, 69);
		reminder.update();
		assertNull(fixture.shown(MINING));
		level(Skill.ATTACK, 70, 70);
		level(Skill.AGILITY, 49, 49);
		reminder.update();
		assertNull(fixture.shown(MINING));
		level(Skill.AGILITY, 50, 50);
		reminder.update();
		assertEquals(true, fixture.shown(MINING) != null);
	}

	@Test
	public void thirdAgeNeedsSixtyFiveAttack()
	{
		carry(THIRD_AGE_PICKAXE);
		train(Skill.MINING);
		level(Skill.ATTACK, 64, 64);
		reminder.update();
		assertNull(fixture.shown(MINING));
		level(Skill.ATTACK, 65, 65);
		reminder.update();
		assertEquals(true, fixture.shown(MINING) != null);
	}

	@Test
	public void eachSkillUsesItsOwnTools()
	{
		carry(DRAGON_PICKAXE, INFERNAL_HARPOON);
		train(Skill.FISHING);
		reminder.update();
		assertNull(fixture.shown(MINING));
		assertEquals("Wield the Infernal harpoon (uncharged) and use its special attack</br>Fishing: +0",
			fixture.shown(FISHING).getTooltip());
	}

	@Test
	public void logoutForgetsTraining()
	{
		carry(DRAGON_PICKAXE);
		train(Skill.MINING);
		reminder.hide();
		reminder.update();
		assertNull(fixture.shown(MINING));
	}
}
