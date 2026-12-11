package com.remindme;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import org.junit.Test;

public class FlashAnimationTest
{
	@Test
	public void opacityStaysBetweenMinimumAndOpaque()
	{
		RemindMeConfig config = Fakes.config();
		doReturn(40).when(config).flashMinOpacity();
		doReturn(1000).when(config).flashCycle();
		FlashAnimation animation = new FlashAnimation(config);
		for (int i = 0; i < 50; i++)
		{
			float opacity = animation.currentOpacity();
			assertTrue(opacity >= 0.4f - 1e-6 && opacity <= 1f + 1e-6);
			int step = animation.currentFadeStep();
			assertTrue(step >= 0 && step <= ReminderInfoBox.OPAQUE);
		}
	}

	@Test
	public void zeroCycleDoesNotDivideByZero()
	{
		RemindMeConfig config = Fakes.config();
		doReturn(0).when(config).flashCycle();
		float opacity = new FlashAnimation(config).currentOpacity();
		assertTrue(opacity >= 0 && opacity <= 1);
	}

	@Test
	public void fullMinimumOpacityNeverFades()
	{
		RemindMeConfig config = Fakes.config();
		doReturn(100).when(config).flashMinOpacity();
		assertTrue(new FlashAnimation(config).currentOpacity() > 0.999f);
	}
}
