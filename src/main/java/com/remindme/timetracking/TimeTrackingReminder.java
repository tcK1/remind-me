package com.remindme.timetracking;

import com.remindme.ReminderDisplay;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderGroup;
import com.remindme.ReminderMark;
import com.remindme.ReminderServices;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Reminds the player when the Time Tracking plugin says their bird houses or a kind of farming patch is ready:
 * shows the tab's icon with a yellow "!". One reminder per Time Tracking tab. They can show only beside the bank
 * instead, while it's open; notifications still come when something's ready.
 */
@Singleton
public class TimeTrackingReminder extends ReminderGroup<Timeable>
{
	private final TimeTrackingData data;

	@Inject
	TimeTrackingReminder(ReminderServices services, TimeTrackingData data)
	{
		super(services, Timeable.class);
		this.data = data;
	}

	@Override
	protected String settingsKey(Timeable timeable)
	{
		return com.remindme.ConfigKeys.camelCase(timeable.name()) + "Ready";
	}

	@Override
	protected int defaultIconItemId(Timeable timeable)
	{
		return timeable.getTab().getItemID();
	}

	@Override
	protected ReminderMark editModeMark()
	{
		return ReminderMark.READY;
	}

	@Override
	protected String editModeName(Timeable timeable)
	{
		return timeable.getDisplayName() + " ready reminder";
	}

	@Override
	protected void beforeCheck()
	{
		data.tick();
	}

	@Override
	protected void reset()
	{
		data.reset();
	}

	/**
	 * Beside the bank with Bank interface only on, in edit mode too, so they can be seen there.
	 */
	@Override
	protected void show(Timeable timeable, ReminderDisplay display, Shown shown)
	{
		if (config.timeTrackingBankOnly())
		{
			display.showBesideBank(shown);
		}
		else
		{
			display.show(shown);
		}
	}

	@Override
	protected Shown check(Timeable timeable)
	{
		if (!data.isReady(timeable.getTab()))
		{
			return null;
		}
		String name = timeable.getDisplayName();
		return new Shown(ReminderMark.READY, name + ": ready to " + timeable.getAction(), flash(timeable),
			List.of(name + " are ready to " + timeable.getAction() + "."));
	}
}
