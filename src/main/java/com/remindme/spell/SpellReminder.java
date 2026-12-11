package com.remindme.spell;

import com.remindme.RemindMeConfig;
import com.remindme.Reminder;
import com.remindme.ReminderDisplay;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderMark;
import com.remindme.ReminderOverride;
import com.remindme.Rune;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.SpritePixels;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.plugins.Plugin;

/**
 * A reminder for one spell, shown with the spell's icon:
 * <ul>
 *     <li>Cast reminder, yellow "!": the spell is worth casting now and everything needed is there.</li>
 *     <li>Requirements reminder, red "!" (only some spells): the player is getting ready to use the spell
 *     but something is missing, listed in the tooltip.</li>
 * </ul>
 * Nothing runs unless the player can cast the spell at all ({@link #canEverCast()}): high enough Magic,
 * quest done.
 */
public abstract class SpellReminder implements Reminder
{
	// The size of a spell's slot in the spellbook, and of resource packs' spell icons.
	private static final int SPELL_SLOT_SIZE = 24;

	protected final SpellServices services;
	protected final Client client;
	protected final RemindMeConfig config;

	private final String name;
	private final String overlayName;
	private final int iconSpriteId;

	// Both reminders share one display. They never show at once outside edit mode.
	private ReminderDisplay display;
	// Whether each reminder was showing last tick, to notify only when it appears.
	private boolean castShowing;
	private boolean requirementsShowing;
	// The icon from the game cache, and the resource pack's replacement for it, if any.
	private volatile BufferedImage cacheIcon;
	private SpritePixels iconOverride;
	private volatile boolean iconDirty;

	/**
	 * @param name        the spell, as shown in tooltips and notifications
	 * @param overlayName unique per reminder, it's where RuneLite saves the overlay's position
	 */
	protected SpellReminder(SpellServices services, String name, String overlayName, int iconSpriteId)
	{
		this.services = services;
		this.client = services.getClient();
		this.config = services.getConfig();
		this.name = name;
		this.overlayName = overlayName;
		this.iconSpriteId = iconSpriteId;
	}

	// --- What each spell defines ---

	/** Hard gates, e.g. Magic level and quest: when false the reminder doesn't run at all. */
	protected abstract boolean canEverCast();

	/** The cast reminder's tooltip when it should show, otherwise null. Only called when enabled. */
	protected abstract String castTooltip();

	protected abstract boolean castEnabled();

	protected abstract ReminderOverride castFlash();

	protected abstract ReminderOverride castNotify();

	/** What's missing when the requirements reminder should show, otherwise null. Only called when enabled. */
	protected List<String> missingRequirements()
	{
		return null;
	}

	protected boolean requirementsEnabled()
	{
		return false;
	}

	protected ReminderOverride requirementsFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	protected ReminderOverride requirementsNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	/** Called every tick, even when the reminder is off, for spells that track state from game events. */
	protected void track()
	{
	}

	/** Forget tracked state, e.g. on logout. */
	protected void reset()
	{
	}

	/** How the spell is named after "Cast " and "Can't cast ". */
	protected String castSubject()
	{
		return name;
	}

	/** The cast reminder's mark: a yellow "!" unless the spell says otherwise. */
	protected ReminderMark castMark()
	{
		return ReminderMark.READY;
	}

	protected String castNotification()
	{
		return "Cast " + castSubject() + "!";
	}

	// --- Lifecycle ---

	@Override
	public void startUp(Plugin plugin)
	{
		display = services.getDisplayFactory().create(plugin, overlayName);
		cacheIcon = null;
		iconOverride = null;
		services.getSpriteManager().getSpriteAsync(iconSpriteId, 0, image ->
		{
			cacheIcon = padToSpellSlot(image);
			iconDirty = true;
		});
	}

	@Override
	public void shutDown()
	{
		display.shutDown();
		display = null;
	}

	@Override
	public void update()
	{
		if (display == null)
		{
			return;
		}
		updateIcon();
		track();

		boolean castOn = castEnabled();
		boolean requirementsOn = requirementsEnabled();
		Shown cast = null;
		Shown requirements = null;
		List<String> missing = null;

		if (config.editMode())
		{
			if (castOn)
			{
				cast = new Shown(castMark(), name + " cast reminder (edit mode)", castFlashResolved());
			}
			else if (requirementsOn)
			{
				requirements = new Shown(ReminderMark.MISSING, name + " requirements reminder (edit mode)",
					requirementsFlashResolved());
			}
		}
		else if ((castOn || requirementsOn) && canEverCast())
		{
			String tooltip = castOn ? castTooltip() : null;
			if (tooltip != null)
			{
				cast = new Shown(castMark(), tooltip, castFlashResolved());
			}
			missing = requirementsOn && cast == null ? missingRequirements() : null;
			if (missing != null && !missing.isEmpty())
			{
				requirements = new Shown(ReminderMark.MISSING, "Can't cast " + castSubject() + ", missing:</br>"
					+ String.join("</br>", missing), requirementsFlashResolved(), missing);
			}
		}

		if (config.editMode())
		{
			castShowing = false;
			requirementsShowing = false;
		}
		else
		{
			if (cast != null && !castShowing)
			{
				services.getNotifier().notify(castNotify().resolve(config.notification()), castNotification());
			}
			if (requirements != null && !requirementsShowing)
			{
				services.getNotifier().notify(requirementsNotify().resolve(config.notification()),
					"Can't cast " + castSubject() + ", missing: " + String.join(", ", requirements.details));
			}
			castShowing = cast != null;
			requirementsShowing = requirements != null;
		}

		display.show(cast != null ? cast : requirements);
	}

	@Override
	public void animate()
	{
		if (display != null)
		{
			display.animate();
		}
	}

	@Override
	public void hide()
	{
		castShowing = false;
		requirementsShowing = false;
		reset();
		if (display != null)
		{
			display.hide();
		}
	}

	// --- Helpers for spells ---

	protected boolean hasMagicLevel(int level)
	{
		return client.getBoostedSkillLevel(Skill.MAGIC) >= level;
	}

	protected boolean questFinished(Quest quest)
	{
		return services.getQuestTracker().isFinished(quest);
	}

	protected boolean onSpellbook(Spellbook spellbook)
	{
		return client.getVarbitValue(VarbitID.SPELLBOOK) == spellbook.getVarbitValue();
	}

	protected boolean inCombat()
	{
		return services.getCombatTracker().isInCombat();
	}

	protected boolean isSet(int varbit)
	{
		return client.getVarbitValue(varbit) != 0;
	}

	/**
	 * Runes short for one cast, as e.g. "Soul rune (0/1)". Empty when there's enough of everything.
	 */
	protected List<String> missingRunes(SpellCost cost)
	{
		List<String> missing = new ArrayList<>();
		Rune[] runes = cost.getRunes();
		int[] amounts = cost.getAmounts();
		for (int i = 0; i < runes.length; i++)
		{
			int have = services.getRuneSupply().count(runes[i]);
			if (have < amounts[i])
			{
				missing.add(runes[i].getDisplayName() + " (" + have + "/" + amounts[i] + ")");
			}
		}
		return missing;
	}

	/**
	 * On {@code spellbook} with the runes for one cast.
	 */
	protected boolean canCastNow(Spellbook spellbook, SpellCost cost)
	{
		return onSpellbook(spellbook) && missingRunes(cost).isEmpty();
	}

	protected boolean contains(int containerId, int itemId)
	{
		ItemContainer container = client.getItemContainer(containerId);
		return container != null && container.contains(itemId);
	}

	protected boolean hasItem(int itemId)
	{
		return contains(InventoryID.INV, itemId) || contains(InventoryID.WORN, itemId);
	}

	private boolean castFlashResolved()
	{
		return castFlash().resolve(config.flash());
	}

	private boolean requirementsFlashResolved()
	{
		return requirementsFlash().resolve(config.flash());
	}

	/**
	 * Uses the resource pack's version of the icon when the Resource Packs plugin replaces it,
	 * otherwise the game's. Packs can change at any time, so check each tick (a map lookup).
	 */
	private void updateIcon()
	{
		SpritePixels override = client.getSpriteOverrides().get(iconSpriteId);
		if (override == iconOverride && !iconDirty)
		{
			return;
		}
		iconOverride = override;
		iconDirty = false;

		BufferedImage icon = override != null ? override.toBufferedImage() : cacheIcon;
		if (icon != null)
		{
			display.setIcon(icon);
		}
	}

	/**
	 * The game's spell sprites are cropped tight, 16 to 20 pixels, while resource packs draw theirs on a full
	 * 24 pixel spellbook slot. Icons are scaled to the icon size as a whole, so the game's came out bigger.
	 * Centring the sprite, at its own size, on a slot-sized picture makes both come out the same size.
	 */
	static BufferedImage padToSpellSlot(BufferedImage sprite)
	{
		if (sprite == null)
		{
			return null;
		}
		int width = Math.max(SPELL_SLOT_SIZE, sprite.getWidth());
		int height = Math.max(SPELL_SLOT_SIZE, sprite.getHeight());
		BufferedImage padded = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = padded.createGraphics();
		graphics.drawImage(sprite, (width - sprite.getWidth()) / 2, (height - sprite.getHeight()) / 2, null);
		graphics.dispose();
		return padded;
	}
}
