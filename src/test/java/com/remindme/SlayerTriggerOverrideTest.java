package com.remindme;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SlayerTriggerOverrideTest
{
	@Test
	public void defaultFollowsGlobalTrigger()
	{
		for (SlayerTrigger global : SlayerTrigger.values())
		{
			assertEquals(global, SlayerTriggerOverride.DEFAULT.resolve(global));
		}
	}

	@Test
	public void eachOverrideForcesItsTrigger()
	{
		for (SlayerTriggerOverride override : SlayerTriggerOverride.values())
		{
			if (override == SlayerTriggerOverride.DEFAULT)
			{
				continue;
			}
			SlayerTrigger forced = override.resolve(SlayerTrigger.NEARBY);
			assertEquals(override.toString(), forced.toString());
			assertEquals(forced, override.resolve(SlayerTrigger.TASK));
		}
	}

	@Test
	public void triggersShowReadableNames()
	{
		assertEquals("Nearby and task", SlayerTrigger.NEARBY_AND_TASK.toString());
	}
}
