package com.remindme.boost;

import static org.junit.Assert.assertEquals;
import com.remindme.RemindMeConfig;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.Skill;
import org.junit.Test;

public class BoostItemsTest
{
	private static final String LIST_START = "Detected boosts:<br>";

	@Test
	public void sectionHoverListsMatchDetectedItems()
	{
		assertEquals(BoostItems.namesFor(Skill.ATTACK, Skill.STRENGTH, Skill.DEFENCE),
			listed(RemindMeConfig.MELEE_BOOSTS_DESCRIPTION));
		assertEquals(BoostItems.namesFor(Skill.RANGED), listed(RemindMeConfig.RANGED_BOOSTS_DESCRIPTION));
		assertEquals(BoostItems.namesFor(Skill.MAGIC), listed(RemindMeConfig.MAGIC_BOOSTS_DESCRIPTION));
	}

	@Test
	public void baseNameStripsDoseSuffix()
	{
		assertEquals("Super combat potion", BoostItems.baseName("Super combat potion(4)"));
		assertEquals("Overload (+)", BoostItems.baseName("Overload (+)(2)"));
		assertEquals("Smelling salts", BoostItems.baseName("Smelling salts (2)"));
		assertEquals("Imbued heart", BoostItems.baseName("Imbued heart"));
	}

	private static Set<String> listed(String description)
	{
		String list = description.substring(description.indexOf(LIST_START) + LIST_START.length());
		return new HashSet<>(Arrays.asList(list.split("<br>")));
	}

	@Test
	public void baseNameDropsDoseSuffix()
	{
		assertEquals("Super combat potion", BoostItems.baseName("Super combat potion(4)"));
		assertEquals("Overload (+)", BoostItems.baseName("Overload (+)(2)"));
		assertEquals("Smelling salts", BoostItems.baseName("Smelling salts (2)"));
		assertEquals("Imbued heart", BoostItems.baseName("Imbued heart"));
	}

	@Test
	public void boostsMatchSkills()
	{
		org.junit.Assert.assertTrue(BoostItems.boosts("Super combat potion", Skill.STRENGTH));
		org.junit.Assert.assertFalse(BoostItems.boosts("Super combat potion", Skill.RANGED));
		org.junit.Assert.assertTrue(BoostItems.boosts("Imbued heart", Skill.MAGIC));
		org.junit.Assert.assertFalse(BoostItems.boosts("Super combat potion", Skill.MINING));
	}
}
