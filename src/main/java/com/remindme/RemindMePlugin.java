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
import com.remindme.spell.SpellReminder;
import com.remindme.spell.VengeanceReminder;
import com.remindme.spell.WardOfArceuusReminder;
import com.remindme.status.StatusReminder;
import com.remindme.status.StatusTracker;
import com.remindme.thrall.ThrallReminder;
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

@PluginDescriptor(
	name = "Remind Me",
	description = "Reminders for things you keep forgetting, like casting thralls or Vengeance, drinking boost potions, curing poison, wearing charged jewellery, or bringing Slayer equipment",
	tags = {"reminder", "hint", "thrall", "vengeance", "death charge", "spell", "potion", "boost", "special attack", "mining", "woodcutting", "fishing", "poison", "venom", "cure", "jewellery", "recoil", "bolts", "slayer", "remind me"}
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

	// In the config panel's order, which is also their order in the grouped overlay.
	private List<SpellReminder> spellReminders;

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

	@Override
	protected void startUp()
	{
		combatTracker.reset();
		eventBus.register(combatTracker);
		eventBus.register(bankTracker);
		combatStyleTracker.reset();
		eventBus.register(combatStyleTracker);
		spellCastTracker.reset();
		eventBus.register(spellCastTracker);
		questTracker.reset();
		statusTracker.reset();
		eventBus.register(statusTracker);
		activityTracker.reset();
		eventBus.register(activityTracker);
		clientThread.invoke(bankTracker::scanScene);
		displayFactory.startUp(this);
		spellReminders = List.of(chargeReminder, vengeanceReminder, magicImbueReminder, shadowVeilReminder,
			markOfDarknessReminder, wardOfArceuusReminder, thrallReminder, deathChargeReminder);
		for (SpellReminder reminder : spellReminders)
		{
			reminder.startUp(this);
			// Some track game events, e.g. chat messages.
			eventBus.register(reminder);
		}
		boostReminder.startUp(this);
		skillingBoostReminder.startUp(this);
		// Tracks experience drops.
		eventBus.register(skillingBoostReminder);
		statusReminder.startUp(this);
		corruptionReminder.startUp(this);
		equipmentReminder.startUp(this);
		// Remembers what's in the bank.
		eventBus.register(equipmentReminder);
		boltSwitchReminder.startUp(this);
		// Tracks the player's hits on their target.
		eventBus.register(boltSwitchReminder);
		slayerReminder.startUp(this);
		// Tracks the monsters around.
		eventBus.register(slayerReminder);
		clientThread.invoke(slayerReminder::scanScene);
	}

	@Override
	protected void shutDown()
	{
		eventBus.unregister(combatTracker);
		eventBus.unregister(bankTracker);
		eventBus.unregister(combatStyleTracker);
		eventBus.unregister(spellCastTracker);
		clientThread.invoke(bankTracker::clear);
		for (SpellReminder reminder : spellReminders)
		{
			eventBus.unregister(reminder);
			reminder.shutDown();
		}
		boostReminder.shutDown();
		eventBus.unregister(skillingBoostReminder);
		skillingBoostReminder.shutDown();
		eventBus.unregister(statusTracker);
		statusReminder.shutDown();
		corruptionReminder.shutDown();
		eventBus.unregister(activityTracker);
		eventBus.unregister(equipmentReminder);
		equipmentReminder.shutDown();
		eventBus.unregister(boltSwitchReminder);
		boltSwitchReminder.shutDown();
		eventBus.unregister(slayerReminder);
		slayerReminder.shutDown();
		displayFactory.shutDown();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		spellReminders.forEach(SpellReminder::update);
		boostReminder.update();
		skillingBoostReminder.update();
		statusReminder.update();
		corruptionReminder.update();
		equipmentReminder.update();
		boltSwitchReminder.update();
		slayerReminder.update();
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		spellReminders.forEach(SpellReminder::animate);
		boostReminder.animate();
		skillingBoostReminder.animate();
		statusReminder.animate();
		corruptionReminder.animate();
		equipmentReminder.animate();
		boltSwitchReminder.animate();
		slayerReminder.animate();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN && event.getGameState() != GameState.LOADING)
		{
			combatTracker.reset();
			combatStyleTracker.reset();
			spellCastTracker.reset();
			questTracker.reset();
			statusTracker.reset();
			activityTracker.reset();
			spellReminders.forEach(SpellReminder::hide);
			boostReminder.hide();
			skillingBoostReminder.hide();
			skillingBoostReminder.reset();
			statusReminder.hide();
			corruptionReminder.hide();
			equipmentReminder.hide();
			boltSwitchReminder.hide();
			slayerReminder.hide();
			slayerReminder.reset();
		}
	}

	@Provides
	RemindMeConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(RemindMeConfig.class);
	}
}
