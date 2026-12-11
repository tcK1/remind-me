package com.remindme;

import com.remindme.boost.BoostReminder;
import com.remindme.boost.SkillingBoostReminder;
import com.remindme.equipment.ActivityTracker;
import com.remindme.equipment.BoltSwitchReminder;
import com.remindme.equipment.EquipmentReminder;
import com.remindme.slayer.SlayerReminder;
import com.remindme.spell.ChargeReminder;
import com.remindme.spell.CorruptionReminder;
import com.remindme.spell.DeathChargeReminder;
import com.remindme.spell.MagicImbueReminder;
import com.remindme.spell.MarkOfDarknessReminder;
import com.remindme.spell.ShadowVeilReminder;
import com.remindme.spell.VengeanceReminder;
import com.remindme.spell.WardOfArceuusReminder;
import com.remindme.status.StatusReminder;
import com.remindme.status.StatusTracker;
import com.remindme.thrall.ThrallReminder;
import com.remindme.timetracking.TimeTrackingData;
import com.remindme.timetracking.TimeTrackingReminder;
import com.google.inject.Provides;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.GameState;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.timetracking.TimeTrackingConfig;

@PluginDescriptor(
	name = "Remind Me",
	description = "Reminders for things you keep forgetting, like casting thralls or Vengeance, drinking boost potions, curing poison, wearing charged jewellery, bringing Slayer equipment, or harvesting crops and bird houses once Time Tracking says they're ready",
	tags = {"reminder", "hint", "thrall", "vengeance", "death charge", "spell", "potion", "boost", "special attack", "mining", "woodcutting", "fishing", "poison", "venom", "cure", "jewellery", "recoil", "bolts", "slayer", "farming", "herb run", "bird house", "time tracking", "remind me"}
)
public class RemindMePlugin extends Plugin
{
	@Inject
	private EventBus eventBus;

	@Inject
	private ClientThread clientThread;

	@Inject
	private CombatTracker combatTracker;

	@Inject
	private BankTracker bankTracker;

	@Inject
	private CombatStyleTracker combatStyleTracker;

	@Inject
	private ReminderDisplayFactory displayFactory;

	@Inject
	private SpellCastTracker spellCastTracker;

	@Inject
	private QuestTracker questTracker;

	@Inject
	private ChargeReminder chargeReminder;

	@Inject
	private VengeanceReminder vengeanceReminder;

	@Inject
	private MagicImbueReminder magicImbueReminder;

	@Inject
	private ShadowVeilReminder shadowVeilReminder;

	@Inject
	private MarkOfDarknessReminder markOfDarknessReminder;

	@Inject
	private WardOfArceuusReminder wardOfArceuusReminder;

	@Inject
	private ThrallReminder thrallReminder;

	@Inject
	private DeathChargeReminder deathChargeReminder;

	@Inject
	private BoostReminder boostReminder;

	@Inject
	private SkillingBoostReminder skillingBoostReminder;

	@Inject
	private StatusTracker statusTracker;

	@Inject
	private StatusReminder statusReminder;

	// Corruption's cure is a spell, so it's a spell reminder, but it's listed with the statuses.
	@Inject
	private CorruptionReminder corruptionReminder;

	@Inject
	private ActivityTracker activityTracker;

	@Inject
	private EquipmentReminder equipmentReminder;

	@Inject
	private BoltSwitchReminder boltSwitchReminder;

	@Inject
	private SlayerReminder slayerReminder;

	@Inject
	private TimeTrackingData timeTrackingData;

	@Inject
	private TimeTrackingReminder timeTrackingReminder;

	// What the reminders rely on, kept up to date from game events.
	private List<Object> trackers;

	// In the config panel's order, which is also their order in the grouped overlay. The Ward of Arceuus
	// reminder comes before the corruption one, which uses what the Ward's tracked this tick.
	private List<Reminder> reminders;

	@Override
	protected void startUp()
	{
		resetTrackers();
		trackers = List.of(combatTracker, bankTracker, combatStyleTracker, spellCastTracker, statusTracker,
			activityTracker, timeTrackingData);
		trackers.forEach(eventBus::register);
		clientThread.invoke(bankTracker::scanScene);

		displayFactory.startUp(this);
		reminders = List.of(chargeReminder, vengeanceReminder, magicImbueReminder, shadowVeilReminder,
			markOfDarknessReminder, wardOfArceuusReminder, thrallReminder, deathChargeReminder,
			boostReminder, skillingBoostReminder, statusReminder, corruptionReminder,
			equipmentReminder, boltSwitchReminder, slayerReminder, timeTrackingReminder);
		for (Reminder reminder : reminders)
		{
			reminder.startUp(this);
			// Some track game events, e.g. chat messages or monsters spawning.
			eventBus.register(reminder);
		}
		clientThread.invoke(slayerReminder::scanScene);
	}

	@Override
	protected void shutDown()
	{
		trackers.forEach(eventBus::unregister);
		clientThread.invoke(bankTracker::clear);
		for (Reminder reminder : reminders)
		{
			eventBus.unregister(reminder);
			reminder.shutDown();
		}
		displayFactory.shutDown();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		reminders.forEach(Reminder::update);
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		reminders.forEach(Reminder::animate);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN && event.getGameState() != GameState.LOADING)
		{
			resetTrackers();
			reminders.forEach(Reminder::hide);
		}
	}

	private void resetTrackers()
	{
		combatTracker.reset();
		combatStyleTracker.reset();
		spellCastTracker.reset();
		questTracker.reset();
		statusTracker.reset();
		activityTracker.reset();
	}

	@Provides
	RemindMeConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(RemindMeConfig.class);
	}

	// Time Tracking's trackers read its settings, e.g. whether to prefer the soonest completion.
	@Provides
	TimeTrackingConfig provideTimeTrackingConfig(ConfigManager configManager)
	{
		return configManager.getConfig(TimeTrackingConfig.class);
	}
}
