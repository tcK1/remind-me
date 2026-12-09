package com.remindme;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.client.eventbus.Subscribe;

/**
 * Tracks whether the local player is in combat: attacking an NPC that can fight back, fighting a player,
 * or dealing or taking damage, within the last few ticks.
 */
@Singleton
public class CombatTracker
{
	// About 6 seconds, so short gaps between attacks don't count as leaving combat.
	private static final int COMBAT_TIMEOUT_TICKS = 10;

	private final Client client;

	private int lastCombatTick = Integer.MIN_VALUE / 2;
	private int lastPlayerFightTick = Integer.MIN_VALUE / 2;

	@Inject
	CombatTracker(Client client)
	{
		this.client = client;
	}

	public boolean isInCombat()
	{
		return client.getTickCount() - lastCombatTick <= COMBAT_TIMEOUT_TICKS;
	}

	/**
	 * Whether the local player is attacking another player, or another player is attacking them.
	 */
	public boolean isFightingPlayer()
	{
		return client.getTickCount() - lastPlayerFightTick <= COMBAT_TIMEOUT_TICKS;
	}

	/**
	 * The NPC the local player is interacting with, e.g. attacking, or null.
	 */
	public NPC target()
	{
		Player player = client.getLocalPlayer();
		Actor target = player == null ? null : player.getInteracting();
		return target instanceof NPC ? (NPC) target : null;
	}

	public void reset()
	{
		lastCombatTick = Integer.MIN_VALUE / 2;
		lastPlayerFightTick = Integer.MIN_VALUE / 2;
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}
		Actor target = player.getInteracting();
		if (target instanceof NPC && ((NPC) target).getCombatLevel() > 0)
		{
			markInCombat();
		}

		boolean fightingPlayer = target instanceof Player;
		if (!fightingPlayer)
		{
			for (Player other : client.getTopLevelWorldView().players())
			{
				if (other != player && other.getInteracting() == player)
				{
					fightingPlayer = true;
					break;
				}
			}
		}
		if (fightingPlayer)
		{
			markInCombat();
			lastPlayerFightTick = client.getTickCount();
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getActor() == client.getLocalPlayer() || event.getHitsplat().isMine())
		{
			markInCombat();
		}
	}

	private void markInCombat()
	{
		lastCombatTick = client.getTickCount();
	}
}
