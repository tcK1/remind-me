package com.remindme;

import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;

/**
 * Everything {@link ReminderGroup}s use, in one place so each group's constructor stays short.
 */
@Singleton
@Getter
public class ReminderServices
{
	@Inject
	private Client client;
	@Inject
	private RemindMeConfig config;
	@Inject
	private ConfigManager configManager;
	@Inject
	private ReminderDisplayFactory displayFactory;
	@Inject
	private ItemManager itemManager;
	@Inject
	private Notifier notifier;
}
