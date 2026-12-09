package com.remindme.slayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class SlayerItemTest
{
	@Test
	public void namesAreLowerCaseAsTheyAreMatched()
	{
		for (SlayerItem item : SlayerItem.values())
		{
			for (Set<String> names : java.util.List.of(item.getItemNames(), item.getMonsters(), item.getTasks()))
			{
				for (String name : names)
				{
					assertEquals(item + ": " + name, name.toLowerCase(), name);
				}
			}
		}
	}

	@Test
	public void everyItemHasMonstersAndTasks()
	{
		for (SlayerItem item : SlayerItem.values())
		{
			assertFalse(item.name(), item.getMonsters().isEmpty());
			assertFalse(item.name(), item.getTasks().isEmpty());
		}
	}

	@Test
	public void configKeysAreUnique()
	{
		Set<String> keys = new HashSet<>();
		for (SlayerItem item : SlayerItem.values())
		{
			assertTrue(keys.add(item.getConfigKey()));
		}
		assertEquals("rockHammer", SlayerItem.ROCK_HAMMER.getConfigKey());
	}

	@Test
	public void finishingItemsAreCarried()
	{
		assertEquals(SlayerItem.Use.CARRY, SlayerItem.ROCK_HAMMER.getUse());
		assertEquals(SlayerItem.Use.CARRY, SlayerItem.BAG_OF_SALT.getUse());
		assertEquals(SlayerItem.Use.WEAR, SlayerItem.EARMUFFS.getUse());
	}
}
