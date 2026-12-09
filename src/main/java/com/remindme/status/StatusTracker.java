package com.remindme.status;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.HitsplatID;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Which status effects the local player has. Poison, venom and disease are stored by the game; bleed and
 * corruption aren't, so they count as active for a while after their last hitsplat on the player.
 */
@Singleton
public class StatusTracker
{
	// The poison varp holds a positive value while poisoned, one of a million or more while envenomed,
	// and a negative one while immune.
	private static final int VENOM_THRESHOLD = 1_000_000;
	// Bleed hits every 3 ticks while walking, every tick while running.
	private static final int BLEED_TIMEOUT_TICKS = 4;
	// Corruption hits every 10 ticks, every 5 when the caster has Mark of Darkness up.
	private static final int CORRUPTION_TIMEOUT_TICKS = 11;

	private final Client client;

	private int lastBleedTick = Integer.MIN_VALUE / 2;
	private int lastCorruptionTick = Integer.MIN_VALUE / 2;

	@Inject
	StatusTracker(Client client)
	{
		this.client = client;
	}

	boolean has(StatusEffect effect)
	{
		switch (effect)
		{
			case POISON:
			{
				int poison = client.getVarpValue(VarPlayerID.POISON);
				return poison > 0 && poison < VENOM_THRESHOLD;
			}
			case VENOM:
				return client.getVarpValue(VarPlayerID.POISON) >= VENOM_THRESHOLD;
			case DISEASE:
				return client.getVarpValue(VarPlayerID.DISEASE) > 0;
			default:
				return client.getTickCount() - lastBleedTick <= BLEED_TIMEOUT_TICKS;
		}
	}

	public boolean isCorrupted()
	{
		return client.getTickCount() - lastCorruptionTick <= CORRUPTION_TIMEOUT_TICKS;
	}

	public void reset()
	{
		lastBleedTick = Integer.MIN_VALUE / 2;
		lastCorruptionTick = Integer.MIN_VALUE / 2;
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getActor() != client.getLocalPlayer())
		{
			return;
		}
		int type = event.getHitsplat().getHitsplatType();
		if (type == HitsplatID.BLEED)
		{
			lastBleedTick = client.getTickCount();
		}
		else if (type == HitsplatID.CORRUPTION)
		{
			lastCorruptionTick = client.getTickCount();
		}
	}
}
