package com.remindme.spell;

import com.remindme.RemindMeConfig;
import com.remindme.BankTracker;
import com.remindme.CombatTracker;
import com.remindme.QuestTracker;
import com.remindme.ReminderDisplayFactory;
import com.remindme.RuneSupply;
import com.remindme.SpellCastTracker;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.client.Notifier;
import net.runelite.client.game.SpriteManager;

/**
 * Everything spell reminders use, in one place so each reminder's constructor stays short.
 */
@Singleton
@Getter
public class SpellServices
{
	@Inject
	private Client client;
	@Inject
	private RemindMeConfig config;
	@Inject
	private CombatTracker combatTracker;
	@Inject
	private BankTracker bankTracker;
	@Inject
	private RuneSupply runeSupply;
	@Inject
	private QuestTracker questTracker;
	@Inject
	private SpellCastTracker spellCastTracker;
	@Inject
	private ReminderDisplayFactory displayFactory;
	@Inject
	private SpriteManager spriteManager;
	@Inject
	private Notifier notifier;
}
