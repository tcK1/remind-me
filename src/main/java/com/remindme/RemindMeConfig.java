package com.remindme;

import com.remindme.thrall.ThrallTier;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.overlay.components.ComponentOrientation;

@ConfigGroup(RemindMeConfig.GROUP)
public interface RemindMeConfig extends Config
{
	String GROUP = "remindme";

	@ConfigItem(
		keyName = "editMode",
		name = "Edit mode",
		description = "Show every enabled reminder all the time, so you can position them. Turn off when done",
		position = 0
	)
	default boolean editMode()
	{
		return false;
	}

	@ConfigItem(
		keyName = "displayMode",
		name = "Style",
		description = "Infoboxes (right-click one to detach it), or overlays, all in one or each on its own. Overlays are sized separately from infoboxes",
		position = 1
	)
	default DisplayMode displayMode()
	{
		return DisplayMode.INFOBOX;
	}

	@ConfigItem(
		keyName = "notification",
		name = "Notify",
		description = "Send a notification when a reminder appears. Each reminder can override this",
		position = 2
	)
	default Notification notification()
	{
		return Notification.OFF;
	}

	@ConfigSection(
		name = "Flash animation",
		description = "Make reminders fade out and back in, so they're easier to notice",
		position = 3
	)
	String flashSection = "flash";

	@ConfigItem(
		keyName = "flash",
		name = "Flash reminders",
		description = "Make reminders fade out and back in. Each reminder can override this",
		section = flashSection,
		position = 0
	)
	default boolean flash()
	{
		return false;
	}

	@ConfigItem(
		keyName = "flashCycle",
		name = "Cycle duration",
		description = "Time for one fade-out and fade-in",
		section = flashSection,
		position = 1
	)
	@Units(Units.MILLISECONDS)
	@Range(min = 200, max = 10000)
	default int flashCycle()
	{
		return 1500;
	}

	@ConfigItem(
		keyName = "flashMinOpacity",
		name = "Minimum opacity",
		description = "How visible a reminder stays at the faintest point of the fade",
		section = flashSection,
		position = 2
	)
	@Units(Units.PERCENT)
	@Range(max = 100)
	default int flashMinOpacity()
	{
		return 20;
	}

	@ConfigSection(
		name = "Overlay",
		description = "Reminders shown as an overlay instead of an infobox",
		position = 4
	)
	String overlaySection = "overlay";

	@ConfigItem(
		keyName = "overlayIconSize",
		name = "Icon size",
		description = "Size of the icon in reminders shown as an overlay. The ! scales with it",
		section = overlaySection,
		position = 0
	)
	@Units(Units.PIXELS)
	@Range(min = 16, max = 128)
	default int overlayIconSize()
	{
		return 32;
	}

	@ConfigItem(
		keyName = "overlayGroupOrientation",
		name = "Group orientation",
		description = "With Overlay (grouped), lay the reminders out in a row or a column",
		section = overlaySection,
		position = 1
	)
	default ComponentOrientation overlayGroupOrientation()
	{
		return ComponentOrientation.HORIZONTAL;
	}

	@ConfigItem(
		keyName = "overlayGroupGap",
		name = "Group gap",
		description = "With Overlay (grouped), the space between reminders",
		section = overlaySection,
		position = 2
	)
	@Units(Units.PIXELS)
	@Range(max = 32)
	default int overlayGroupGap()
	{
		return 4;
	}

	@ConfigItem(
		keyName = "overlayGroupWrap",
		name = "Group wrap",
		description = "With Overlay (grouped), how many reminders go in a row (or column, when vertical) before starting a new one",
		section = overlaySection,
		position = 3
	)
	@Range(min = 1, max = 30)
	default int overlayGroupWrap()
	{
		return 5;
	}

	// Category header. RuneLite has no label setting, but it draws a setting's name and then a control for
	// its type; void has no control, so the line shows as plain text and stores nothing. An empty description
	// turns its hover text off.
	// The name is a label that renders HTML, but it's only as wide as its text, so centring needs a block as
	// wide as the row. The settings view spans the side panel plus its scrollbar gutter, with 10px padding
	// on each side. Swing reads CSS px as 1.3 screen pixels, hence 10/13.
	int HEADER_WIDTH = PluginPanel.PANEL_WIDTH + PluginPanel.SCROLLBAR_WIDTH - 2 * 10;
	String HEADER_START = "<html><div style='text-align:center;font-weight:bold;width:"
		+ HEADER_WIDTH * 10 / 13 + "px'>";
	String HEADER_END = "</div></html>";

	@ConfigItem(
		keyName = "spellsHeader",
		name = HEADER_START + "SPELLS" + HEADER_END,
		description = "",
		position = 5
	)
	default void spellsHeader()
	{
	}

	@ConfigSection(
		name = "Charge",
		description = "Reminder to cast Charge<br><br>In combat, casting a god spell with a god cape, when Charge isn't up",
		position = 7,
		closedByDefault = true
	)
	String chargeSection = "charge";

	@ConfigItem(
		keyName = "chargeCastEnabled",
		name = "Cast reminder",
		description = "In combat, casting a god spell with a god cape, show a yellow ! when Charge isn't up",
		section = chargeSection,
		position = 0
	)
	default boolean chargeCastEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "chargeCastFlashOverride",
		name = "Flash cast reminder",
		description = "Default follows the global Flash reminders setting",
		section = chargeSection,
		position = 1
	)
	default ReminderOverride chargeCastFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "chargeCastNotify",
		name = "Notify cast reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = chargeSection,
		position = 2
	)
	default ReminderOverride chargeCastNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Vengeance",
		description = "Reminder to cast Vengeance<br><br>In combat, when Vengeance is neither up nor on cooldown.<br>By default only in PvP: in the Wilderness or on a PvP world,<br>fighting a player, with HP above the threshold",
		position = 9,
		closedByDefault = true
	)
	String vengeanceSection = "vengeance";

	@ConfigItem(
		keyName = "vengeanceCastEnabled",
		name = "Cast reminder",
		description = "In combat, show a yellow ! when Vengeance is neither up nor on cooldown",
		section = vengeanceSection,
		position = 0
	)
	default boolean vengeanceCastEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "vengeanceCastFlashOverride",
		name = "Flash cast reminder",
		description = "Default follows the global Flash reminders setting",
		section = vengeanceSection,
		position = 1
	)
	default ReminderOverride vengeanceCastFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "vengeanceCastNotify",
		name = "Notify cast reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = vengeanceSection,
		position = 2
	)
	default ReminderOverride vengeanceCastNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "vengeancePvpOnly",
		name = "PvP only",
		description = "Only remind in the Wilderness or on a PvP world, while fighting a player, with HP above the threshold",
		section = vengeanceSection,
		position = 3
	)
	default boolean vengeancePvpOnly()
	{
		return true;
	}

	@ConfigItem(
		keyName = "vengeanceHpThreshold",
		name = "PvP HP above",
		description = "With PvP only, remind only while your HP is above this",
		section = vengeanceSection,
		position = 4
	)
	@Units(Units.PERCENT)
	@Range(max = 100)
	default int vengeanceHpThreshold()
	{
		return 50;
	}

	@ConfigSection(
		name = "Magic Imbue",
		description = "Reminder to cast Magic Imbue<br><br>At an elemental altar with essence and runes to combine,<br>but no talisman for them, when Imbue isn't up.<br>Near a bank, when you have 2 of spellbook, runes and essence,<br>but something is missing",
		position = 10,
		closedByDefault = true
	)
	String magicImbueSection = "magicImbue";

	@ConfigItem(
		keyName = "magicImbueCastEnabled",
		name = "Cast reminder",
		description = "At an elemental altar with essence and runes to combine but no talisman for them, show a yellow ! when Imbue isn't up",
		section = magicImbueSection,
		position = 0
	)
	default boolean magicImbueCastEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "magicImbueCastFlashOverride",
		name = "Flash cast reminder",
		description = "Default follows the global Flash reminders setting",
		section = magicImbueSection,
		position = 1
	)
	default ReminderOverride magicImbueCastFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "magicImbueCastNotify",
		name = "Notify cast reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = magicImbueSection,
		position = 2
	)
	default ReminderOverride magicImbueCastNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "magicImbueRequirementsEnabled",
		name = "Requirements reminder",
		description = "Out of combat near a bank, with 2 of spellbook, runes and essence, show a red ! when something is missing",
		section = magicImbueSection,
		position = 3
	)
	default boolean magicImbueRequirementsEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "magicImbueRequirementsFlashOverride",
		name = "Flash requirements reminder",
		description = "Default follows the global Flash reminders setting",
		section = magicImbueSection,
		position = 4
	)
	default ReminderOverride magicImbueRequirementsFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "magicImbueRequirementsNotify",
		name = "Notify requirements reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = magicImbueSection,
		position = 5
	)
	default ReminderOverride magicImbueRequirementsNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Shadow Veil",
		description = "Reminder to cast Shadow Veil<br><br>While pickpocketing, when Shadow Veil is neither up nor on cooldown",
		position = 12,
		closedByDefault = true
	)
	String shadowVeilSection = "shadowVeil";

	@ConfigItem(
		keyName = "shadowVeilCastEnabled",
		name = "Cast reminder",
		description = "While pickpocketing, show a yellow ! when Shadow Veil is neither up nor on cooldown",
		section = shadowVeilSection,
		position = 0
	)
	default boolean shadowVeilCastEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "shadowVeilCastFlashOverride",
		name = "Flash cast reminder",
		description = "Default follows the global Flash reminders setting",
		section = shadowVeilSection,
		position = 1
	)
	default ReminderOverride shadowVeilCastFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "shadowVeilCastNotify",
		name = "Notify cast reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = shadowVeilSection,
		position = 2
	)
	default ReminderOverride shadowVeilCastNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Mark of Darkness",
		description = "Reminder to cast Mark of Darkness<br><br>In combat, casting a Demonbane spell, when the Mark isn't up",
		position = 13,
		closedByDefault = true
	)
	String markOfDarknessSection = "markOfDarkness";

	@ConfigItem(
		keyName = "markOfDarknessCastEnabled",
		name = "Cast reminder",
		description = "In combat, casting a Demonbane spell, show a yellow ! when the Mark isn't up",
		section = markOfDarknessSection,
		position = 0
	)
	default boolean markOfDarknessCastEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markOfDarknessCastFlashOverride",
		name = "Flash cast reminder",
		description = "Default follows the global Flash reminders setting",
		section = markOfDarknessSection,
		position = 1
	)
	default ReminderOverride markOfDarknessCastFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "markOfDarknessCastNotify",
		name = "Notify cast reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = markOfDarknessSection,
		position = 2
	)
	default ReminderOverride markOfDarknessCastNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Ward of Arceuus",
		description = "Reminder to cast Ward of Arceuus<br><br>In combat with a demonbane weapon or Demonbane spell,<br>when the Ward is neither up nor on cooldown",
		position = 14,
		closedByDefault = true
	)
	String wardOfArceuusSection = "wardOfArceuus";

	@ConfigItem(
		keyName = "wardOfArceuusCastEnabled",
		name = "Cast reminder",
		description = "In combat with a demonbane weapon or Demonbane spell, show a yellow ! when the Ward is neither up nor on cooldown",
		section = wardOfArceuusSection,
		position = 0
	)
	default boolean wardOfArceuusCastEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "wardOfArceuusCastFlashOverride",
		name = "Flash cast reminder",
		description = "Default follows the global Flash reminders setting",
		section = wardOfArceuusSection,
		position = 1
	)
	default ReminderOverride wardOfArceuusCastFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "wardOfArceuusCastNotify",
		name = "Notify cast reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = wardOfArceuusSection,
		position = 2
	)
	default ReminderOverride wardOfArceuusCastNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	// Every reminder gets its own section, collapsed by default so the panel stays short as reminders are added.
	@ConfigSection(
		name = "Thralls",
		description = "Reminder to cast a thrall<br><br>In combat on the Arceuus spellbook with the runes and Book of the Dead,<br>when no thrall is up or on cooldown.<br>Near a bank, when you have 2 of spellbook, Book of the Dead and runes,<br>but something is missing",
		position = 15,
		closedByDefault = true
	)
	String thrallSection = "thralls";

	@ConfigItem(
		keyName = "thrallCastEnabled",
		name = "Cast reminder",
		description = "In combat, show a yellow ! when you have no thrall up and can cast one",
		section = thrallSection,
		position = 0
	)
	default boolean thrallCastEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "thrallCastFlashOverride",
		name = "Flash cast reminder",
		description = "Default follows the global Flash reminders setting",
		section = thrallSection,
		position = 1
	)
	default ReminderOverride thrallCastFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "thrallCastNotify",
		name = "Notify cast reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = thrallSection,
		position = 2
	)
	default ReminderOverride thrallCastNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "thrallRequirementsEnabled",
		name = "Requirements reminder",
		description = "Out of combat near a bank, show a red ! when something needed to cast a thrall is missing",
		section = thrallSection,
		position = 3
	)
	default boolean thrallRequirementsEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "thrallRequirementsFlashOverride",
		name = "Flash requirements reminder",
		description = "Default follows the global Flash reminders setting",
		section = thrallSection,
		position = 4
	)
	default ReminderOverride thrallRequirementsFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "thrallRequirementsNotify",
		name = "Notify requirements reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = thrallSection,
		position = 5
	)
	default ReminderOverride thrallRequirementsNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "thrallTier",
		name = "Tier",
		description = "The thrall tier you cast, used for the magic level and rune checks",
		section = thrallSection,
		position = 6
	)
	default ThrallTier thrallTier()
	{
		return ThrallTier.GREATER;
	}

	@ConfigSection(
		name = "Death Charge",
		description = "Reminder to cast Death Charge<br><br>In combat with special attack at or below the threshold,<br>when Death Charge is neither up nor on cooldown",
		position = 16,
		closedByDefault = true
	)
	String deathChargeSection = "deathCharge";

	@ConfigItem(
		keyName = "deathChargeCastEnabled",
		name = "Cast reminder",
		description = "In combat, with special attack at or below the threshold, show a yellow ! when Death Charge is neither up nor on cooldown",
		section = deathChargeSection,
		position = 0
	)
	default boolean deathChargeCastEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "deathChargeCastFlashOverride",
		name = "Flash cast reminder",
		description = "Default follows the global Flash reminders setting",
		section = deathChargeSection,
		position = 1
	)
	default ReminderOverride deathChargeCastFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "deathChargeCastNotify",
		name = "Notify cast reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = deathChargeSection,
		position = 2
	)
	default ReminderOverride deathChargeCastNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "deathChargeSpecThreshold",
		name = "Special attack at most",
		description = "Remind only when special attack energy is at or below this, so the 15% it restores isn't wasted",
		section = deathChargeSection,
		position = 3
	)
	@Units(Units.PERCENT)
	@Range(max = 100)
	default int deathChargeSpecThreshold()
	{
		return 85;
	}
}
