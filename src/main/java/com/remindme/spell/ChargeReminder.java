package com.remindme.spell;

import com.remindme.ReminderOverride;
import com.remindme.Rune;
import java.util.Set;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Quest;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Charge: in combat while casting a god spell, with a god cape, when Charge isn't up. The game doesn't
 * expose whether Charge is up, so it's tracked from the chat messages when it's cast and when it fades.
 */
@Singleton
public class ChargeReminder extends SpellReminder
{
	private static final int LEVEL = 80;
	private static final SpellCost COST = SpellCost.of(Rune.AIR, 3, Rune.FIRE, 3, Rune.BLOOD, 3);
	private static final Set<String> GOD_SPELLS = Set.of("Saradomin Strike", "Claws of Guthix", "Flames of Zamorak");
	// God capes, imbued or not, and their max capes.
	private static final Pattern GOD_CAPE = Pattern.compile("(?i)(imbued )?(saradomin|guthix|zamorak) (max )?cape");
	private static final String CHARGED_MESSAGE = "You feel charged with magic power";
	private static final String FADED_MESSAGE = "Your magical charge fades away";
	// Charge lasts 7 minutes. If the fade message is somehow missed, stop assuming it's up after that.
	private static final int DURATION_TICKS = 700;

	private int activeUntilTick = Integer.MIN_VALUE / 2;

	@Inject
	ChargeReminder(SpellServices services)
	{
		super(services, "Charge", "remindMeCharge", SpriteID.Magicon2.CHARGE);
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		String message = Text.removeTags(event.getMessage());
		if (message.startsWith(CHARGED_MESSAGE))
		{
			activeUntilTick = client.getTickCount() + DURATION_TICKS;
		}
		else if (message.startsWith(FADED_MESSAGE))
		{
			activeUntilTick = Integer.MIN_VALUE / 2;
		}
	}

	@Override
	protected void reset()
	{
		activeUntilTick = Integer.MIN_VALUE / 2;
	}

	@Override
	protected boolean canEverCast()
	{
		return hasMagicLevel(LEVEL) && questFinished(Quest.MAGE_ARENA_I);
	}

	@Override
	protected String castTooltip()
	{
		boolean active = client.getTickCount() < activeUntilTick;
		if (inCombat() && !active && services.getSpellCastTracker().isUsing(GOD_SPELLS) && hasGodCape()
			&& canCastNow(Spellbook.STANDARD, COST))
		{
			return "Cast Charge";
		}
		return null;
	}

	private boolean hasGodCape()
	{
		return hasGodCape(InventoryID.WORN) || hasGodCape(InventoryID.INV);
	}

	private boolean hasGodCape(int containerId)
	{
		ItemContainer container = client.getItemContainer(containerId);
		if (container == null)
		{
			return false;
		}
		for (Item item : container.getItems())
		{
			if (item.getId() > 0 && GOD_CAPE.matcher(client.getItemDefinition(item.getId()).getName()).matches())
			{
				return true;
			}
		}
		return false;
	}

	@Override
	protected boolean castEnabled()
	{
		return config.chargeCastEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.chargeCastFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.chargeCastNotify();
	}
}
