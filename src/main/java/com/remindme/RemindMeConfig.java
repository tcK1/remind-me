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

	// Section hover text: RuneLite shows "<name>:<br><description>" as HTML, so <br> makes lines.
	// BoostItemsTest checks these lists match what's detected.
	String MELEE_BOOSTS_DESCRIPTION = "Reminder to boost Attack, Strength and Defence when fighting with melee<br><br>Detected boosts:<br>"
		+ "Attack mix<br>"
		+ "Attack potion<br>"
		+ "Black warlock mix<br>"
		+ "Combat mix<br>"
		+ "Combat potion<br>"
		+ "Defence mix<br>"
		+ "Defence potion<br>"
		+ "Divine super attack potion<br>"
		+ "Divine super combat potion<br>"
		+ "Divine super defence potion<br>"
		+ "Divine super strength potion<br>"
		+ "Elder (+)<br>"
		+ "Elder (-)<br>"
		+ "Elder potion<br>"
		+ "Moonlight potion<br>"
		+ "Overload<br>"
		+ "Overload (+)<br>"
		+ "Overload (-)<br>"
		+ "Ruby harvest mix<br>"
		+ "Sapphire glacialis mix<br>"
		+ "Smelling salts<br>"
		+ "Strength mix<br>"
		+ "Strength potion<br>"
		+ "Super attack<br>"
		+ "Super combat potion<br>"
		+ "Super def. mix<br>"
		+ "Super defence<br>"
		+ "Super str. mix<br>"
		+ "Super strength<br>"
		+ "Superattack mix<br>"
		+ "Zamorak brew<br>"
		+ "Zamorak mix";
	String RANGED_BOOSTS_DESCRIPTION = "Reminder to boost Ranged when fighting with ranged<br><br>Detected boosts:<br>"
		+ "Armadyl brew<br>"
		+ "Bastion potion<br>"
		+ "Divine bastion potion<br>"
		+ "Divine ranging potion<br>"
		+ "Overload<br>"
		+ "Overload (+)<br>"
		+ "Overload (-)<br>"
		+ "Potion of power<br>"
		+ "Ranging mix<br>"
		+ "Ranging potion<br>"
		+ "Smelling salts<br>"
		+ "Super ranging<br>"
		+ "Twisted (+)<br>"
		+ "Twisted (-)<br>"
		+ "Twisted potion";
	String MAGIC_BOOSTS_DESCRIPTION = "Reminder to boost Magic when fighting with magic<br><br>Detected boosts:<br>"
		+ "Ancient brew<br>"
		+ "Ancient mix<br>"
		+ "Battlemage potion<br>"
		+ "Divine battlemage potion<br>"
		+ "Divine magic potion<br>"
		+ "Forgotten brew<br>"
		+ "Imbued heart<br>"
		+ "Kodai (+)<br>"
		+ "Kodai (-)<br>"
		+ "Kodai potion<br>"
		+ "Magic essence<br>"
		+ "Magic essence mix<br>"
		+ "Magic mix<br>"
		+ "Magic potion<br>"
		+ "Overload<br>"
		+ "Overload (+)<br>"
		+ "Overload (-)<br>"
		+ "Potion of power<br>"
		+ "Saturated heart<br>"
		+ "Smelling salts<br>"
		+ "Super magic potion";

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
	// A smaller heading inside a header's list, e.g. "Combat" under BOOSTS.
	String SUBHEADER_START = "<html><div style='text-align:center;width:" + HEADER_WIDTH * 10 / 13 + "px'>";
	// A short note under a header, in smaller grey text, wrapping to the row's width.
	String NOTE_START = "<html><div style='text-align:center;color:#a5a5a5;font-size:90%;width:" + HEADER_WIDTH * 10 / 13 + "px'>";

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

	@ConfigItem(
		keyName = "boostsHeader",
		name = HEADER_START + "BOOSTS" + HEADER_END,
		description = "",
		position = 17
	)
	default void boostsHeader()
	{
	}

	@ConfigItem(
		keyName = "combatBoostsSubheader",
		name = SUBHEADER_START + "Combat" + HEADER_END,
		description = "",
		position = 18
	)
	default void combatBoostsSubheader()
	{
	}

	@ConfigSection(
		name = "Melee",
		description = MELEE_BOOSTS_DESCRIPTION,
		position = 19,
		closedByDefault = true
	)
	String meleeSection = "melee";

	@ConfigItem(
		keyName = "meleeBoostEnabled",
		name = "Boost reminder",
		description = "In combat with melee, show a green ^ when a boost has run out and you have a potion for it",
		section = meleeSection,
		position = 0
	)
	default boolean meleeBoostEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "meleeBoostFlashOverride",
		name = "Flash boost reminder",
		description = "Default follows the global Flash reminders setting",
		section = meleeSection,
		position = 1
	)
	default ReminderOverride meleeBoostFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "meleeBoostNotify",
		name = "Notify boost reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = meleeSection,
		position = 2
	)
	default ReminderOverride meleeBoostNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "meleeBoostThreshold",
		name = "Remind at boost",
		description = "Remind when the boost is this many levels or fewer. 0 means once the boost has run out",
		section = meleeSection,
		position = 3
	)
	@Range(max = 30)
	default int meleeBoostThreshold()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "meleeBoostAttack",
		name = "Attack",
		description = "Remind about Attack boosts",
		section = meleeSection,
		position = 4
	)
	default boolean meleeBoostAttack()
	{
		return true;
	}

	@ConfigItem(
		keyName = "meleeBoostStrength",
		name = "Strength",
		description = "Remind about Strength boosts",
		section = meleeSection,
		position = 5
	)
	default boolean meleeBoostStrength()
	{
		return true;
	}

	@ConfigItem(
		keyName = "meleeBoostDefence",
		name = "Defence",
		description = "Remind about Defence boosts",
		section = meleeSection,
		position = 6
	)
	default boolean meleeBoostDefence()
	{
		return false;
	}

	@ConfigSection(
		name = "Ranged",
		description = RANGED_BOOSTS_DESCRIPTION,
		position = 20,
		closedByDefault = true
	)
	String rangedSection = "ranged";

	@ConfigItem(
		keyName = "rangedBoostEnabled",
		name = "Boost reminder",
		description = "In combat with ranged, show a green ^ when a boost has run out and you have a potion for it",
		section = rangedSection,
		position = 0
	)
	default boolean rangedBoostEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rangedBoostFlashOverride",
		name = "Flash boost reminder",
		description = "Default follows the global Flash reminders setting",
		section = rangedSection,
		position = 1
	)
	default ReminderOverride rangedBoostFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "rangedBoostNotify",
		name = "Notify boost reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = rangedSection,
		position = 2
	)
	default ReminderOverride rangedBoostNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "rangedBoostThreshold",
		name = "Remind at boost",
		description = "Remind when the boost is this many levels or fewer. 0 means once the boost has run out",
		section = rangedSection,
		position = 3
	)
	@Range(max = 30)
	default int rangedBoostThreshold()
	{
		return 0;
	}

	@ConfigSection(
		name = "Magic",
		description = MAGIC_BOOSTS_DESCRIPTION,
		position = 21,
		closedByDefault = true
	)
	String magicSection = "magic";

	@ConfigItem(
		keyName = "magicBoostEnabled",
		name = "Boost reminder",
		description = "In combat with magic, show a green ^ when a boost has run out and you have a potion for it",
		section = magicSection,
		position = 0
	)
	default boolean magicBoostEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "magicBoostFlashOverride",
		name = "Flash boost reminder",
		description = "Default follows the global Flash reminders setting",
		section = magicSection,
		position = 1
	)
	default ReminderOverride magicBoostFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "magicBoostNotify",
		name = "Notify boost reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = magicSection,
		position = 2
	)
	default ReminderOverride magicBoostNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "magicBoostThreshold",
		name = "Remind at boost",
		description = "Remind when the boost is this many levels or fewer. 0 means once the boost has run out",
		section = magicSection,
		position = 3
	)
	@Range(max = 30)
	default int magicBoostThreshold()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "skillingBoostsSubheader",
		name = SUBHEADER_START + "Skilling" + HEADER_END,
		description = "",
		position = 22
	)
	default void skillingBoostsSubheader()
	{
	}

	@ConfigSection(
		name = "Mining",
		description = "Reminder to boost Mining with Rock Knocker, the tool's special attack (+3)<br><br>Training Mining,<br>with full special attack energy<br>and a dragon, infernal, crystal or 3rd Age pickaxe worn, or in the inventory with the levels to wield it",
		position = 23,
		closedByDefault = true
	)
	String miningSection = "mining";

	@ConfigItem(
		keyName = "miningBoostEnabled",
		name = "Boost reminder",
		description = "Training Mining, with full special attack energy and a dragon, infernal, crystal or 3rd Age pickaxe worn, or in the inventory with the levels to wield it, show a green ^ when the boost has run out",
		section = miningSection,
		position = 0
	)
	default boolean miningBoostEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "miningBoostFlashOverride",
		name = "Flash boost reminder",
		description = "Default follows the global Flash reminders setting",
		section = miningSection,
		position = 1
	)
	default ReminderOverride miningBoostFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "miningBoostNotify",
		name = "Notify boost reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = miningSection,
		position = 2
	)
	default ReminderOverride miningBoostNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "miningBoostThreshold",
		name = "Remind at boost",
		description = "Remind when the boost is this many levels or fewer. 0 means once the boost has run out",
		section = miningSection,
		position = 3
	)
	@Range(max = 2)
	default int miningBoostThreshold()
	{
		return 0;
	}

	@ConfigSection(
		name = "Woodcutting",
		description = "Reminder to boost Woodcutting with Lumber Up, the tool's special attack (+3)<br><br>Training Woodcutting,<br>with full special attack energy<br>and a dragon, infernal, crystal or 3rd Age axe or felling axe worn, or in the inventory with the levels to wield it",
		position = 24,
		closedByDefault = true
	)
	String woodcuttingSection = "woodcutting";

	@ConfigItem(
		keyName = "woodcuttingBoostEnabled",
		name = "Boost reminder",
		description = "Training Woodcutting, with full special attack energy and a dragon, infernal, crystal or 3rd Age axe or felling axe worn, or in the inventory with the levels to wield it, show a green ^ when the boost has run out",
		section = woodcuttingSection,
		position = 0
	)
	default boolean woodcuttingBoostEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "woodcuttingBoostFlashOverride",
		name = "Flash boost reminder",
		description = "Default follows the global Flash reminders setting",
		section = woodcuttingSection,
		position = 1
	)
	default ReminderOverride woodcuttingBoostFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "woodcuttingBoostNotify",
		name = "Notify boost reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = woodcuttingSection,
		position = 2
	)
	default ReminderOverride woodcuttingBoostNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "woodcuttingBoostThreshold",
		name = "Remind at boost",
		description = "Remind when the boost is this many levels or fewer. 0 means once the boost has run out",
		section = woodcuttingSection,
		position = 3
	)
	@Range(max = 2)
	default int woodcuttingBoostThreshold()
	{
		return 0;
	}

	@ConfigSection(
		name = "Fishing",
		description = "Reminder to boost Fishing with Fishstabber, the tool's special attack (+3)<br><br>Training Fishing,<br>with full special attack energy<br>and a dragon, infernal or crystal harpoon worn, or in the inventory with the levels to wield it",
		position = 25,
		closedByDefault = true
	)
	String fishingSection = "fishing";

	@ConfigItem(
		keyName = "fishingBoostEnabled",
		name = "Boost reminder",
		description = "Training Fishing, with full special attack energy and a dragon, infernal or crystal harpoon worn, or in the inventory with the levels to wield it, show a green ^ when the boost has run out",
		section = fishingSection,
		position = 0
	)
	default boolean fishingBoostEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fishingBoostFlashOverride",
		name = "Flash boost reminder",
		description = "Default follows the global Flash reminders setting",
		section = fishingSection,
		position = 1
	)
	default ReminderOverride fishingBoostFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "fishingBoostNotify",
		name = "Notify boost reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = fishingSection,
		position = 2
	)
	default ReminderOverride fishingBoostNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "fishingBoostThreshold",
		name = "Remind at boost",
		description = "Remind when the boost is this many levels or fewer. 0 means once the boost has run out",
		section = fishingSection,
		position = 3
	)
	@Range(max = 2)
	default int fishingBoostThreshold()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "statusesHeader",
		name = HEADER_START + "STATUSES" + HEADER_END,
		description = "",
		position = 26
	)
	default void statusesHeader()
	{
	}

	@ConfigSection(
		name = "Poison",
		description = "Reminder to cure poison<br><br>While poisoned, when you have an antipoison or anti-venom",
		position = 27,
		closedByDefault = true
	)
	String poisonSection = "poison";

	@ConfigItem(
		keyName = "poisonCureEnabled",
		name = "Cure reminder",
		description = "While poisoned, show the cure with a light blue ! when you have an antipoison or anti-venom",
		section = poisonSection,
		position = 0
	)
	default boolean poisonCureEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "poisonCureFlashOverride",
		name = "Flash cure reminder",
		description = "Default follows the global Flash reminders setting",
		section = poisonSection,
		position = 1
	)
	default ReminderOverride poisonCureFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "poisonCureNotify",
		name = "Notify cure reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = poisonSection,
		position = 2
	)
	default ReminderOverride poisonCureNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Venom",
		description = "Reminder to cure venom<br><br>While envenomed, when you have an anti-venom or strange fruit.<br>Otherwise an antipoison, which turns venom into poison",
		position = 28,
		closedByDefault = true
	)
	String venomSection = "venom";

	@ConfigItem(
		keyName = "venomCureEnabled",
		name = "Cure reminder",
		description = "While envenomed, show the cure with a light blue ! when you have an anti-venom, strange fruit or antipoison",
		section = venomSection,
		position = 0
	)
	default boolean venomCureEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "venomCureFlashOverride",
		name = "Flash cure reminder",
		description = "Default follows the global Flash reminders setting",
		section = venomSection,
		position = 1
	)
	default ReminderOverride venomCureFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "venomCureNotify",
		name = "Notify cure reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = venomSection,
		position = 2
	)
	default ReminderOverride venomCureNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Disease",
		description = "Reminder to cure disease<br><br>While diseased, when you have a Sanfew serum or Relicym's balm",
		position = 29,
		closedByDefault = true
	)
	String diseaseSection = "disease";

	@ConfigItem(
		keyName = "diseaseCureEnabled",
		name = "Cure reminder",
		description = "While diseased, show the cure with a light blue ! when you have a Sanfew serum or Relicym's balm",
		section = diseaseSection,
		position = 0
	)
	default boolean diseaseCureEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "diseaseCureFlashOverride",
		name = "Flash cure reminder",
		description = "Default follows the global Flash reminders setting",
		section = diseaseSection,
		position = 1
	)
	default ReminderOverride diseaseCureFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "diseaseCureNotify",
		name = "Notify cure reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = diseaseSection,
		position = 2
	)
	default ReminderOverride diseaseCureNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Bleed",
		description = "Reminder to cure bleeding<br><br>While bleeding, when you have a haemostatic dressing",
		position = 30,
		closedByDefault = true
	)
	String bleedSection = "bleed";

	@ConfigItem(
		keyName = "bleedCureEnabled",
		name = "Cure reminder",
		description = "While bleeding, show the cure with a light blue ! when you have a haemostatic dressing",
		section = bleedSection,
		position = 0
	)
	default boolean bleedCureEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bleedCureFlashOverride",
		name = "Flash cure reminder",
		description = "Default follows the global Flash reminders setting",
		section = bleedSection,
		position = 1
	)
	default ReminderOverride bleedCureFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "bleedCureNotify",
		name = "Notify cure reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = bleedSection,
		position = 2
	)
	default ReminderOverride bleedCureNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Corruption",
		description = "Reminder to cast Ward of Arceuus when corrupted<br><br>While corrupted, when you can cast the Ward now:<br>Arceuus spellbook, runes, and the Ward not on cooldown",
		position = 31,
		closedByDefault = true
	)
	String corruptionSection = "corruption";

	@ConfigItem(
		keyName = "corruptionCureEnabled",
		name = "Cure reminder",
		description = "While corrupted, show a light blue ! when you can cast Ward of Arceuus",
		section = corruptionSection,
		position = 0
	)
	default boolean corruptionCureEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "corruptionCureFlashOverride",
		name = "Flash cure reminder",
		description = "Default follows the global Flash reminders setting",
		section = corruptionSection,
		position = 1
	)
	default ReminderOverride corruptionCureFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "corruptionCureNotify",
		name = "Notify cure reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = corruptionSection,
		position = 2
	)
	default ReminderOverride corruptionCureNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "equipmentHeader",
		name = HEADER_START + "EQUIPMENT" + HEADER_END,
		description = "",
		position = 32
	)
	default void equipmentHeader()
	{
	}

	@ConfigSection(
		name = "Ring of recoil",
		description = "Reminder to put on ring of recoil<br><br>In combat, without a ring of recoil or recoil-charged ring of suffering on,<br>with one in the inventory",
		position = 36,
		closedByDefault = true
	)
	String ringOfRecoilSection = "ringOfRecoil";

	@ConfigItem(
		keyName = "ringOfRecoilEquipEnabled",
		name = "Equip reminder",
		description = "In combat, without a ring of recoil or recoil-charged ring of suffering on, show an orange ! when one is in the inventory",
		section = ringOfRecoilSection,
		position = 0
	)
	default boolean ringOfRecoilEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "ringOfRecoilEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = ringOfRecoilSection,
		position = 1
	)
	default ReminderOverride ringOfRecoilEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "ringOfRecoilEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = ringOfRecoilSection,
		position = 2
	)
	default ReminderOverride ringOfRecoilEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Phoenix necklace",
		description = "Reminder to put on phoenix necklace<br><br>In combat, without a phoenix necklace on,<br>with one in the inventory",
		position = 37,
		closedByDefault = true
	)
	String phoenixNecklaceSection = "phoenixNecklace";

	@ConfigItem(
		keyName = "phoenixNecklaceEquipEnabled",
		name = "Equip reminder",
		description = "In combat, without a phoenix necklace on, show an orange ! when one is in the inventory",
		section = phoenixNecklaceSection,
		position = 0
	)
	default boolean phoenixNecklaceEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "phoenixNecklaceEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = phoenixNecklaceSection,
		position = 1
	)
	default ReminderOverride phoenixNecklaceEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "phoenixNecklaceEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = phoenixNecklaceSection,
		position = 2
	)
	default ReminderOverride phoenixNecklaceEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Necklace of faith",
		description = "Reminder to put on necklace of faith<br><br>In combat, without a necklace of faith on,<br>with one in the inventory",
		position = 38,
		closedByDefault = true
	)
	String necklaceOfFaithSection = "necklaceOfFaith";

	@ConfigItem(
		keyName = "necklaceOfFaithEquipEnabled",
		name = "Equip reminder",
		description = "In combat, without a necklace of faith on, show an orange ! when one is in the inventory",
		section = necklaceOfFaithSection,
		position = 0
	)
	default boolean necklaceOfFaithEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "necklaceOfFaithEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = necklaceOfFaithSection,
		position = 1
	)
	default ReminderOverride necklaceOfFaithEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "necklaceOfFaithEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = necklaceOfFaithSection,
		position = 2
	)
	default ReminderOverride necklaceOfFaithEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Ring of life",
		description = "Reminder to put on ring of life<br><br>In combat, without a ring of life on,<br>with one in the inventory",
		position = 39,
		closedByDefault = true
	)
	String ringOfLifeSection = "ringOfLife";

	@ConfigItem(
		keyName = "ringOfLifeEquipEnabled",
		name = "Equip reminder",
		description = "In combat, without a ring of life on, show an orange ! when one is in the inventory",
		section = ringOfLifeSection,
		position = 0
	)
	default boolean ringOfLifeEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "ringOfLifeEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = ringOfLifeSection,
		position = 1
	)
	default ReminderOverride ringOfLifeEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "ringOfLifeEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = ringOfLifeSection,
		position = 2
	)
	default ReminderOverride ringOfLifeEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Efaritay's aid",
		description = "Reminder to put on Efaritay's aid<br><br>In combat with a vampyre, without Efaritay's aid on,<br>with one in the inventory",
		position = 40,
		closedByDefault = true
	)
	String efaritaysAidSection = "efaritaysAid";

	@ConfigItem(
		keyName = "efaritaysAidEquipEnabled",
		name = "Equip reminder",
		description = "In combat with a vampyre, without Efaritay's aid on, show an orange ! when one is in the inventory",
		section = efaritaysAidSection,
		position = 0
	)
	default boolean efaritaysAidEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "efaritaysAidEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = efaritaysAidSection,
		position = 1
	)
	default ReminderOverride efaritaysAidEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "efaritaysAidEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = efaritaysAidSection,
		position = 2
	)
	default ReminderOverride efaritaysAidEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Bracelet of slaughter",
		description = "Reminder to put on bracelet of slaughter<br><br>In combat while on a Slayer task,<br>without a bracelet of slaughter or expeditious bracelet on,<br>with one in the inventory",
		position = 41,
		closedByDefault = true
	)
	String braceletOfSlaughterSection = "braceletOfSlaughter";

	@ConfigItem(
		keyName = "braceletOfSlaughterEquipEnabled",
		name = "Equip reminder",
		description = "In combat while on a Slayer task, without a bracelet of slaughter or expeditious bracelet on, show an orange ! when one is in the inventory",
		section = braceletOfSlaughterSection,
		position = 0
	)
	default boolean braceletOfSlaughterEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "braceletOfSlaughterEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = braceletOfSlaughterSection,
		position = 1
	)
	default ReminderOverride braceletOfSlaughterEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "braceletOfSlaughterEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = braceletOfSlaughterSection,
		position = 2
	)
	default ReminderOverride braceletOfSlaughterEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Expeditious bracelet",
		description = "Reminder to put on expeditious bracelet<br><br>In combat while on a Slayer task,<br>without an expeditious bracelet or bracelet of slaughter on,<br>with one in the inventory",
		position = 42,
		closedByDefault = true
	)
	String expeditiousBraceletSection = "expeditiousBracelet";

	@ConfigItem(
		keyName = "expeditiousBraceletEquipEnabled",
		name = "Equip reminder",
		description = "In combat while on a Slayer task, without an expeditious bracelet or bracelet of slaughter on, show an orange ! when one is in the inventory",
		section = expeditiousBraceletSection,
		position = 0
	)
	default boolean expeditiousBraceletEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "expeditiousBraceletEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = expeditiousBraceletSection,
		position = 1
	)
	default ReminderOverride expeditiousBraceletEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "expeditiousBraceletEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = expeditiousBraceletSection,
		position = 2
	)
	default ReminderOverride expeditiousBraceletEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Inoculation bracelet",
		description = "Reminder to put on inoculation bracelet<br><br>In combat with a monster that inflicts disease,<br>without an inoculation bracelet on,<br>with one in the inventory",
		position = 43,
		closedByDefault = true
	)
	String inoculationBraceletSection = "inoculationBracelet";

	@ConfigItem(
		keyName = "inoculationBraceletEquipEnabled",
		name = "Equip reminder",
		description = "In combat with a monster that inflicts disease, without an inoculation bracelet on, show an orange ! when one is in the inventory",
		section = inoculationBraceletSection,
		position = 0
	)
	default boolean inoculationBraceletEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "inoculationBraceletEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = inoculationBraceletSection,
		position = 1
	)
	default ReminderOverride inoculationBraceletEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "inoculationBraceletEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = inoculationBraceletSection,
		position = 2
	)
	default ReminderOverride inoculationBraceletEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Dodgy necklace",
		description = "Reminder to put on dodgy necklace<br><br>While pickpocketing, without a dodgy necklace on,<br>with one in the inventory",
		position = 44,
		closedByDefault = true
	)
	String dodgyNecklaceSection = "dodgyNecklace";

	@ConfigItem(
		keyName = "dodgyNecklaceEquipEnabled",
		name = "Equip reminder",
		description = "While pickpocketing, without a dodgy necklace on, show an orange ! when one is in the inventory",
		section = dodgyNecklaceSection,
		position = 0
	)
	default boolean dodgyNecklaceEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "dodgyNecklaceEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = dodgyNecklaceSection,
		position = 1
	)
	default ReminderOverride dodgyNecklaceEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "dodgyNecklaceEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = dodgyNecklaceSection,
		position = 2
	)
	default ReminderOverride dodgyNecklaceEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Bracelet of clay",
		description = "Reminder to put on bracelet of clay<br><br>While mining clay, without a bracelet of clay on,<br>with one in the inventory",
		position = 45,
		closedByDefault = true
	)
	String braceletOfClaySection = "braceletOfClay";

	@ConfigItem(
		keyName = "braceletOfClayEquipEnabled",
		name = "Equip reminder",
		description = "While mining clay, without a bracelet of clay on, show an orange ! when one is in the inventory",
		section = braceletOfClaySection,
		position = 0
	)
	default boolean braceletOfClayEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "braceletOfClayEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = braceletOfClaySection,
		position = 1
	)
	default ReminderOverride braceletOfClayEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "braceletOfClayEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = braceletOfClaySection,
		position = 2
	)
	default ReminderOverride braceletOfClayEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Binding necklace",
		description = "Reminder to put on binding necklace<br><br>At an elemental altar with essence and runes to combine,<br>without a binding necklace on,<br>with one in the inventory",
		position = 46,
		closedByDefault = true
	)
	String bindingNecklaceSection = "bindingNecklace";

	@ConfigItem(
		keyName = "bindingNecklaceEquipEnabled",
		name = "Equip reminder",
		description = "At an elemental altar with essence and runes to combine, without a binding necklace on, show an orange ! when one is in the inventory",
		section = bindingNecklaceSection,
		position = 0
	)
	default boolean bindingNecklaceEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bindingNecklaceEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = bindingNecklaceSection,
		position = 1
	)
	default ReminderOverride bindingNecklaceEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "bindingNecklaceEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = bindingNecklaceSection,
		position = 2
	)
	default ReminderOverride bindingNecklaceEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Ring of forging",
		description = "Reminder to put on ring of forging<br><br>While smelting with iron ore, without a ring of forging on,<br>with one in the inventory",
		position = 47,
		closedByDefault = true
	)
	String ringOfForgingSection = "ringOfForging";

	@ConfigItem(
		keyName = "ringOfForgingEquipEnabled",
		name = "Equip reminder",
		description = "While smelting with iron ore, without a ring of forging on, show an orange ! when one is in the inventory",
		section = ringOfForgingSection,
		position = 0
	)
	default boolean ringOfForgingEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "ringOfForgingEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = ringOfForgingSection,
		position = 1
	)
	default ReminderOverride ringOfForgingEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "ringOfForgingEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = ringOfForgingSection,
		position = 2
	)
	default ReminderOverride ringOfForgingEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Prescription goggles",
		description = "Reminder to put on prescription goggles<br><br>While making potions, without prescription goggles on,<br>with a pair in the inventory or the bank",
		position = 48,
		closedByDefault = true
	)
	String prescriptionGogglesSection = "prescriptionGoggles";

	@ConfigItem(
		keyName = "prescriptionGogglesEquipEnabled",
		name = "Equip reminder",
		description = "While making potions without prescription goggles on, show an orange ! when a pair is in the inventory or the bank",
		section = prescriptionGogglesSection,
		position = 0
	)
	default boolean prescriptionGogglesEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "prescriptionGogglesEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = prescriptionGogglesSection,
		position = 1
	)
	default ReminderOverride prescriptionGogglesEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "prescriptionGogglesEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = prescriptionGogglesSection,
		position = 2
	)
	default ReminderOverride prescriptionGogglesEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Amulet of chemistry",
		description = "Reminder to put on amulet of chemistry<br><br>While making potions, without an amulet of chemistry on,<br>with one in the inventory",
		position = 49,
		closedByDefault = true
	)
	String amuletOfChemistrySection = "amuletOfChemistry";

	@ConfigItem(
		keyName = "amuletOfChemistryEquipEnabled",
		name = "Equip reminder",
		description = "While making potions, without an amulet of chemistry on, show an orange ! when one is in the inventory",
		section = amuletOfChemistrySection,
		position = 0
	)
	default boolean amuletOfChemistryEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "amuletOfChemistryEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = amuletOfChemistrySection,
		position = 1
	)
	default ReminderOverride amuletOfChemistryEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "amuletOfChemistryEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = amuletOfChemistrySection,
		position = 2
	)
	default ReminderOverride amuletOfChemistryEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Amulet of bounty",
		description = "Reminder to put on amulet of bounty<br><br>While farming an allotment, without an amulet of bounty on,<br>with one in the inventory",
		position = 50,
		closedByDefault = true
	)
	String amuletOfBountySection = "amuletOfBounty";

	@ConfigItem(
		keyName = "amuletOfBountyEquipEnabled",
		name = "Equip reminder",
		description = "While farming an allotment, without an amulet of bounty on, show an orange ! when one is in the inventory",
		section = amuletOfBountySection,
		position = 0
	)
	default boolean amuletOfBountyEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "amuletOfBountyEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = amuletOfBountySection,
		position = 1
	)
	default ReminderOverride amuletOfBountyEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "amuletOfBountyEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = amuletOfBountySection,
		position = 2
	)
	default ReminderOverride amuletOfBountyEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Ring of pursuit",
		description = "Reminder to put on ring of pursuit<br><br>Carrying a noose wand, without a ring of pursuit on,<br>with one in the inventory",
		position = 51,
		closedByDefault = true
	)
	String ringOfPursuitSection = "ringOfPursuit";

	@ConfigItem(
		keyName = "ringOfPursuitEquipEnabled",
		name = "Equip reminder",
		description = "Carrying a noose wand, without a ring of pursuit on, show an orange ! when one is in the inventory",
		section = ringOfPursuitSection,
		position = 0
	)
	default boolean ringOfPursuitEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "ringOfPursuitEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = ringOfPursuitSection,
		position = 1
	)
	default ReminderOverride ringOfPursuitEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "ringOfPursuitEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = ringOfPursuitSection,
		position = 2
	)
	default ReminderOverride ringOfPursuitEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Flamtaer bracelet",
		description = "Reminder to put on Flamtaer bracelet<br><br>While repairing the Shades of Mort'ton temple,<br>without a Flamtaer bracelet on,<br>with one in the inventory",
		position = 52,
		closedByDefault = true
	)
	String flamtaerBraceletSection = "flamtaerBracelet";

	@ConfigItem(
		keyName = "flamtaerBraceletEquipEnabled",
		name = "Equip reminder",
		description = "While repairing the Shades of Mort'ton temple, without a Flamtaer bracelet on, show an orange ! when one is in the inventory",
		section = flamtaerBraceletSection,
		position = 0
	)
	default boolean flamtaerBraceletEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "flamtaerBraceletEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = flamtaerBraceletSection,
		position = 1
	)
	default ReminderOverride flamtaerBraceletEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "flamtaerBraceletEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = flamtaerBraceletSection,
		position = 2
	)
	default ReminderOverride flamtaerBraceletEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Salve amulet",
		description = "Reminder to put on a salve amulet<br><br>Fighting an undead monster without a salve amulet on that works<br>with your combat style (only imbued ones work with ranged and magic),<br>with one in the inventory",
		position = 33,
		closedByDefault = true
	)
	String salveAmuletSection = "salveAmulet";

	@ConfigItem(
		keyName = "salveAmuletEquipEnabled",
		name = "Equip reminder",
		description = "Fighting an undead monster without a salve amulet on that works with your combat style, show an orange ! when one is in the inventory",
		section = salveAmuletSection,
		position = 0
	)
	default boolean salveAmuletEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "salveAmuletEquipFlashOverride",
		name = "Flash equip reminder",
		description = "Default follows the global Flash reminders setting",
		section = salveAmuletSection,
		position = 1
	)
	default ReminderOverride salveAmuletEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "salveAmuletEquipNotify",
		name = "Notify equip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = salveAmuletSection,
		position = 2
	)
	default ReminderOverride salveAmuletEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Amulet of blood fury",
		description = "Reminder to take off the amulet of blood fury<br><br>Fighting with melee wearing it, with health at or above the threshold:<br>its charges are spent on every successful hit, and healing is wasted at full health",
		position = 34,
		closedByDefault = true
	)
	String amuletOfBloodFurySection = "amuletOfBloodFury";

	@ConfigItem(
		keyName = "amuletOfBloodFuryEquipEnabled",
		name = "Unequip reminder",
		description = "Fighting with melee wearing the amulet of blood fury, with health at or above the threshold, show an orange ! to take it off (or swap to another amulet in the inventory)",
		section = amuletOfBloodFurySection,
		position = 0
	)
	default boolean amuletOfBloodFuryEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "amuletOfBloodFuryEquipFlashOverride",
		name = "Flash unequip reminder",
		description = "Default follows the global Flash reminders setting",
		section = amuletOfBloodFurySection,
		position = 1
	)
	default ReminderOverride amuletOfBloodFuryEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "amuletOfBloodFuryEquipNotify",
		name = "Notify unequip reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = amuletOfBloodFurySection,
		position = 2
	)
	default ReminderOverride amuletOfBloodFuryEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "amuletOfBloodFuryHealthThreshold",
		name = "Remind at health",
		description = "Remind when your Hitpoints are at or above this % of your Hitpoints level",
		section = amuletOfBloodFurySection,
		position = 3
	)
	@Range(min = 1, max = 100)
	@Units(Units.PERCENT)
	default int amuletOfBloodFuryHealthThreshold()
	{
		return 95;
	}

	@ConfigSection(
		name = "Ruby/Diamond bolts",
		description = "Reminder to switch between ruby and diamond bolts (e)<br><br>Fighting an NPC with ranged and a crossbow, with one kind<br>equipped and the other in the inventory, when the other<br>deals more damage per shot. Ruby is best while the target<br>has a lot of HP left, diamond once it's low",
		position = 35,
		closedByDefault = true
	)
	String rubyDiamondBoltsSection = "rubyDiamondBolts";

	@ConfigItem(
		keyName = "rubyDiamondBoltsEquipEnabled",
		name = "Switch reminder",
		description = "Show the bolts to switch to with orange swap arrows, when they'd deal more damage per shot",
		section = rubyDiamondBoltsSection,
		position = 0
	)
	default boolean rubyDiamondBoltsEquipEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rubyDiamondBoltsEquipFlashOverride",
		name = "Flash switch reminder",
		description = "Default follows the global Flash reminders setting",
		section = rubyDiamondBoltsSection,
		position = 1
	)
	default ReminderOverride rubyDiamondBoltsEquipFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "rubyDiamondBoltsEquipNotify",
		name = "Notify switch reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = rubyDiamondBoltsSection,
		position = 2
	)
	default ReminderOverride rubyDiamondBoltsEquipNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "slayerHeader",
		name = HEADER_START + "SLAYER" + HEADER_END,
		description = "",
		position = 53
	)
	default void slayerHeader()
	{
	}

	@ConfigItem(
		keyName = "slayerTrigger",
		name = "Show when",
		description = "Nearby: fighting a monster that needs the item, or one within 15 tiles<br>Nearby and task: the same, but only for monsters of your current Slayer task<br>Nearby or task: also whenever your current Slayer task needs it, wherever you are<br>Task: only for your current Slayer task, wherever you are",
		position = 54
	)
	default SlayerTrigger slayerTrigger()
	{
		return SlayerTrigger.NEARBY_AND_TASK;
	}

	@ConfigSection(
		name = "Spiny helmet",
		description = "Slayer reminder for spiny helmet<br><br>Near or fighting a wall beast, without a spiny helmet or Slayer helmet on",
		position = 55,
		closedByDefault = true
	)
	String spinyHelmetSlayerSection = "spinyHelmetSlayer";

	@ConfigItem(
		keyName = "spinyHelmetSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting a wall beast, without a spiny helmet or Slayer helmet on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = spinyHelmetSlayerSection,
		position = 0
	)
	default boolean spinyHelmetSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "spinyHelmetSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = spinyHelmetSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride spinyHelmetSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "spinyHelmetSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = spinyHelmetSlayerSection,
		position = 2
	)
	default ReminderOverride spinyHelmetSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "spinyHelmetSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = spinyHelmetSlayerSection,
		position = 3
	)
	default ReminderOverride spinyHelmetSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Reinforced goggles",
		description = "Slayer reminder for reinforced goggles<br><br>Near or fighting a sourhog, without reinforced goggles or a Slayer helmet on",
		position = 56,
		closedByDefault = true
	)
	String reinforcedGogglesSlayerSection = "reinforcedGogglesSlayer";

	@ConfigItem(
		keyName = "reinforcedGogglesSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting a sourhog, without reinforced goggles or a Slayer helmet on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = reinforcedGogglesSlayerSection,
		position = 0
	)
	default boolean reinforcedGogglesSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "reinforcedGogglesSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = reinforcedGogglesSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride reinforcedGogglesSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "reinforcedGogglesSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = reinforcedGogglesSlayerSection,
		position = 2
	)
	default ReminderOverride reinforcedGogglesSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "reinforcedGogglesSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = reinforcedGogglesSlayerSection,
		position = 3
	)
	default ReminderOverride reinforcedGogglesSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Shayzien armour (5)",
		description = "Slayer reminder for shayzien armour (5)<br><br>Near or fighting a lizardman shaman, without the full tier 5 Shayzien armour (a Slayer helmet can replace the helm<br>after the hard Kourend & Kebos diary) on",
		position = 57,
		closedByDefault = true
	)
	String shayzienArmourSlayerSection = "shayzienArmourSlayer";

	@ConfigItem(
		keyName = "shayzienArmourSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting a lizardman shaman, without the full tier 5 Shayzien armour (a Slayer helmet can replace the helm after the hard Kourend & Kebos diary) on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = shayzienArmourSlayerSection,
		position = 0
	)
	default boolean shayzienArmourSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "shayzienArmourSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = shayzienArmourSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride shayzienArmourSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "shayzienArmourSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = shayzienArmourSlayerSection,
		position = 2
	)
	default ReminderOverride shayzienArmourSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "shayzienArmourSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = shayzienArmourSlayerSection,
		position = 3
	)
	default ReminderOverride shayzienArmourSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Facemask",
		description = "Slayer reminder for facemask<br><br>Near or fighting dust devils or smoke devils, without a facemask or Slayer helmet on",
		position = 58,
		closedByDefault = true
	)
	String facemaskSlayerSection = "facemaskSlayer";

	@ConfigItem(
		keyName = "facemaskSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting dust devils or smoke devils, without a facemask or Slayer helmet on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = facemaskSlayerSection,
		position = 0
	)
	default boolean facemaskSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "facemaskSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = facemaskSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride facemaskSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "facemaskSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = facemaskSlayerSection,
		position = 2
	)
	default ReminderOverride facemaskSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "facemaskSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = facemaskSlayerSection,
		position = 3
	)
	default ReminderOverride facemaskSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Earmuffs",
		description = "Slayer reminder for earmuffs<br><br>Near or fighting banshees, without earmuffs or a Slayer helmet on",
		position = 59,
		closedByDefault = true
	)
	String earmuffsSlayerSection = "earmuffsSlayer";

	@ConfigItem(
		keyName = "earmuffsSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting banshees, without earmuffs or a Slayer helmet on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = earmuffsSlayerSection,
		position = 0
	)
	default boolean earmuffsSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "earmuffsSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = earmuffsSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride earmuffsSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "earmuffsSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = earmuffsSlayerSection,
		position = 2
	)
	default ReminderOverride earmuffsSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "earmuffsSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = earmuffsSlayerSection,
		position = 3
	)
	default ReminderOverride earmuffsSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Bag of salt",
		description = "Slayer reminder for bag of salt<br><br>Near or fighting rockslugs, without a bag of salt",
		position = 60,
		closedByDefault = true
	)
	String bagOfSaltSlayerSection = "bagOfSaltSlayer";

	@ConfigItem(
		keyName = "bagOfSaltSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting rockslugs, without a bag of salt, show a red ! when it's missing",
		section = bagOfSaltSlayerSection,
		position = 0
	)
	default boolean bagOfSaltSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bagOfSaltSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = bagOfSaltSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride bagOfSaltSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "bagOfSaltSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = bagOfSaltSlayerSection,
		position = 2
	)
	default ReminderOverride bagOfSaltSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "bagOfSaltSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = bagOfSaltSlayerSection,
		position = 3
	)
	default ReminderOverride bagOfSaltSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Ice cooler",
		description = "Slayer reminder for ice cooler<br><br>Near or fighting desert lizards, without an ice cooler",
		position = 61,
		closedByDefault = true
	)
	String iceCoolerSlayerSection = "iceCoolerSlayer";

	@ConfigItem(
		keyName = "iceCoolerSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting desert lizards, without an ice cooler, show a red ! when it's missing",
		section = iceCoolerSlayerSection,
		position = 0
	)
	default boolean iceCoolerSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "iceCoolerSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = iceCoolerSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride iceCoolerSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "iceCoolerSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = iceCoolerSlayerSection,
		position = 2
	)
	default ReminderOverride iceCoolerSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "iceCoolerSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = iceCoolerSlayerSection,
		position = 3
	)
	default ReminderOverride iceCoolerSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Mirror shield",
		description = "Slayer reminder for mirror shield<br><br>Near or fighting basilisks or cockatrice, without a mirror shield or V's shield on",
		position = 62,
		closedByDefault = true
	)
	String mirrorShieldSlayerSection = "mirrorShieldSlayer";

	@ConfigItem(
		keyName = "mirrorShieldSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting basilisks or cockatrice, without a mirror shield or V's shield on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = mirrorShieldSlayerSection,
		position = 0
	)
	default boolean mirrorShieldSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "mirrorShieldSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = mirrorShieldSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride mirrorShieldSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "mirrorShieldSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = mirrorShieldSlayerSection,
		position = 2
	)
	default ReminderOverride mirrorShieldSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "mirrorShieldSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = mirrorShieldSlayerSection,
		position = 3
	)
	default ReminderOverride mirrorShieldSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Lit bug lantern",
		description = "Slayer reminder for lit bug lantern<br><br>Near or fighting harpie bug swarms, without a lit bug lantern on",
		position = 63,
		closedByDefault = true
	)
	String litBugLanternSlayerSection = "litBugLanternSlayer";

	@ConfigItem(
		keyName = "litBugLanternSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting harpie bug swarms, without a lit bug lantern on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = litBugLanternSlayerSection,
		position = 0
	)
	default boolean litBugLanternSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "litBugLanternSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = litBugLanternSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride litBugLanternSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "litBugLanternSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = litBugLanternSlayerSection,
		position = 2
	)
	default ReminderOverride litBugLanternSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "litBugLanternSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = litBugLanternSlayerSection,
		position = 3
	)
	default ReminderOverride litBugLanternSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Witchwood icon",
		description = "Slayer reminder for witchwood icon<br><br>Near or fighting cave horrors, without a witchwood icon or Protect from Melee on",
		position = 64,
		closedByDefault = true
	)
	String witchwoodIconSlayerSection = "witchwoodIconSlayer";

	@ConfigItem(
		keyName = "witchwoodIconSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting cave horrors, without a witchwood icon or Protect from Melee on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = witchwoodIconSlayerSection,
		position = 0
	)
	default boolean witchwoodIconSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "witchwoodIconSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = witchwoodIconSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride witchwoodIconSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "witchwoodIconSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = witchwoodIconSlayerSection,
		position = 2
	)
	default ReminderOverride witchwoodIconSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "witchwoodIconSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = witchwoodIconSlayerSection,
		position = 3
	)
	default ReminderOverride witchwoodIconSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Insulated boots",
		description = "Slayer reminder for insulated boots<br><br>Near or fighting killerwatts, without insulated boots on",
		position = 65,
		closedByDefault = true
	)
	String insulatedBootsSlayerSection = "insulatedBootsSlayer";

	@ConfigItem(
		keyName = "insulatedBootsSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting killerwatts, without insulated boots on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = insulatedBootsSlayerSection,
		position = 0
	)
	default boolean insulatedBootsSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "insulatedBootsSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = insulatedBootsSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride insulatedBootsSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "insulatedBootsSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = insulatedBootsSlayerSection,
		position = 2
	)
	default ReminderOverride insulatedBootsSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "insulatedBootsSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = insulatedBootsSlayerSection,
		position = 3
	)
	default ReminderOverride insulatedBootsSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Slayer gloves",
		description = "Slayer reminder for slayer gloves<br><br>Near or fighting fever spiders, without slayer gloves on",
		position = 66,
		closedByDefault = true
	)
	String slayerGlovesSlayerSection = "slayerGlovesSlayer";

	@ConfigItem(
		keyName = "slayerGlovesSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting fever spiders, without slayer gloves on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = slayerGlovesSlayerSection,
		position = 0
	)
	default boolean slayerGlovesSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "slayerGlovesSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = slayerGlovesSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride slayerGlovesSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "slayerGlovesSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = slayerGlovesSlayerSection,
		position = 2
	)
	default ReminderOverride slayerGlovesSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "slayerGlovesSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = slayerGlovesSlayerSection,
		position = 3
	)
	default ReminderOverride slayerGlovesSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Tortugan shield",
		description = "Slayer reminder for tortugan shield<br><br>Near or fighting dire or shellbane gryphons, without a tortugan shield on",
		position = 67,
		closedByDefault = true
	)
	String tortuganShieldSlayerSection = "tortuganShieldSlayer";

	@ConfigItem(
		keyName = "tortuganShieldSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting dire or shellbane gryphons, without a tortugan shield on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = tortuganShieldSlayerSection,
		position = 0
	)
	default boolean tortuganShieldSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "tortuganShieldSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = tortuganShieldSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride tortuganShieldSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "tortuganShieldSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = tortuganShieldSlayerSection,
		position = 2
	)
	default ReminderOverride tortuganShieldSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "tortuganShieldSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = tortuganShieldSlayerSection,
		position = 3
	)
	default ReminderOverride tortuganShieldSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Leaf-bladed weapon",
		description = "Slayer reminder for leaf-bladed weapon<br><br>Near or fighting turoth or kurask, without a leaf-bladed weapon, broad ammunition or a Slayer's staff on",
		position = 68,
		closedByDefault = true
	)
	String leafBladedWeaponSlayerSection = "leafBladedWeaponSlayer";

	@ConfigItem(
		keyName = "leafBladedWeaponSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting turoth or kurask, without a leaf-bladed weapon, broad ammunition or a Slayer's staff on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = leafBladedWeaponSlayerSection,
		position = 0
	)
	default boolean leafBladedWeaponSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "leafBladedWeaponSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = leafBladedWeaponSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride leafBladedWeaponSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "leafBladedWeaponSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = leafBladedWeaponSlayerSection,
		position = 2
	)
	default ReminderOverride leafBladedWeaponSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "leafBladedWeaponSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = leafBladedWeaponSlayerSection,
		position = 3
	)
	default ReminderOverride leafBladedWeaponSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Crystal chime",
		description = "Slayer reminder for crystal chime<br><br>Near or fighting warped terrorbirds or tortoises, without a crystal chime",
		position = 69,
		closedByDefault = true
	)
	String crystalChimeSlayerSection = "crystalChimeSlayer";

	@ConfigItem(
		keyName = "crystalChimeSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting warped terrorbirds or tortoises, without a crystal chime, show a red ! when it's missing",
		section = crystalChimeSlayerSection,
		position = 0
	)
	default boolean crystalChimeSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "crystalChimeSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = crystalChimeSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride crystalChimeSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "crystalChimeSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = crystalChimeSlayerSection,
		position = 2
	)
	default ReminderOverride crystalChimeSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "crystalChimeSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = crystalChimeSlayerSection,
		position = 3
	)
	default ReminderOverride crystalChimeSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Fungicide spray",
		description = "Slayer reminder for fungicide spray<br><br>Near or fighting zygomites, without a fungicide spray with charges left",
		position = 70,
		closedByDefault = true
	)
	String fungicideSpraySlayerSection = "fungicideSpraySlayer";

	@ConfigItem(
		keyName = "fungicideSpraySlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting zygomites, without a fungicide spray with charges left, show a red ! when it's missing",
		section = fungicideSpraySlayerSection,
		position = 0
	)
	default boolean fungicideSpraySlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fungicideSpraySlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = fungicideSpraySlayerSection,
		position = 1
	)
	default SlayerTriggerOverride fungicideSpraySlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "fungicideSpraySlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = fungicideSpraySlayerSection,
		position = 2
	)
	default ReminderOverride fungicideSpraySlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "fungicideSpraySlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = fungicideSpraySlayerSection,
		position = 3
	)
	default ReminderOverride fungicideSpraySlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Nose peg",
		description = "Slayer reminder for nose peg<br><br>Near or fighting aberrant spectres, without a nose peg or Slayer helmet on",
		position = 71,
		closedByDefault = true
	)
	String nosePegSlayerSection = "nosePegSlayer";

	@ConfigItem(
		keyName = "nosePegSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting aberrant spectres, without a nose peg or Slayer helmet on, show an orange ! when one is in the inventory to equip, red ! when there's none",
		section = nosePegSlayerSection,
		position = 0
	)
	default boolean nosePegSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "nosePegSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = nosePegSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride nosePegSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "nosePegSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = nosePegSlayerSection,
		position = 2
	)
	default ReminderOverride nosePegSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "nosePegSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = nosePegSlayerSection,
		position = 3
	)
	default ReminderOverride nosePegSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Rock hammer",
		description = "Slayer reminder for rock hammer<br><br>Near or fighting gargoyles or on the Grotesque Guardians' roof, without a rock hammer, rock thrownhammer or granite hammer",
		position = 72,
		closedByDefault = true
	)
	String rockHammerSlayerSection = "rockHammerSlayer";

	@ConfigItem(
		keyName = "rockHammerSlayerEnabled",
		name = "Slayer reminder",
		description = "Near or fighting gargoyles or on the Grotesque Guardians' roof, without a rock hammer, rock thrownhammer or granite hammer, show a red ! when it's missing",
		section = rockHammerSlayerSection,
		position = 0
	)
	default boolean rockHammerSlayerEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rockHammerSlayerTriggerOverride",
		name = "Show when",
		description = "Default follows the global Show when setting at the top of the Slayer list",
		section = rockHammerSlayerSection,
		position = 1
	)
	default SlayerTriggerOverride rockHammerSlayerTrigger()
	{
		return SlayerTriggerOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "rockHammerSlayerFlashOverride",
		name = "Flash Slayer reminder",
		description = "Default follows the global Flash reminders setting",
		section = rockHammerSlayerSection,
		position = 2
	)
	default ReminderOverride rockHammerSlayerFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "rockHammerSlayerNotify",
		name = "Notify Slayer reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = rockHammerSlayerSection,
		position = 3
	)
	default ReminderOverride rockHammerSlayerNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "timeTrackingHeader",
		name = HEADER_START + "TIME TRACKING" + HEADER_END,
		description = "",
		position = 73
	)
	default void timeTrackingHeader()
	{
	}

	// A note under the header. Hover text can't carry it: the name is HTML, which breaks RuneLite's tooltip.
	@ConfigItem(
		keyName = "timeTrackingNote",
		name = NOTE_START + "Needs RuneLite's Time Tracking plugin on." + HEADER_END,
		description = "",
		position = 74
	)
	default void timeTrackingNote()
	{
	}

	@ConfigItem(
		keyName = "timeTrackingBankOnly",
		name = "Bank interface only",
		description = "Show these reminders only while the bank is open, in a column on its right, instead of as the Style setting says. Notifications still come when something's ready",
		position = 75
	)
	default boolean timeTrackingBankOnly()
	{
		return true;
	}

	@ConfigSection(
		name = "Bird houses",
		description = "Reminder to collect bird houses<br><br>When Time Tracking says your bird houses are ready to collect. With its Prefer soonest completion setting on, when the first one is",
		position = 76,
		closedByDefault = true
	)
	String birdHouseReadySection = "birdHouseReady";

	@ConfigItem(
		keyName = "birdHouseReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your bird houses are ready to collect, show them with a yellow !",
		section = birdHouseReadySection,
		position = 0
	)
	default boolean birdHouseReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "birdHouseReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = birdHouseReadySection,
		position = 1
	)
	default ReminderOverride birdHouseReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "birdHouseReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = birdHouseReadySection,
		position = 2
	)
	default ReminderOverride birdHouseReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Herb patches",
		description = "Reminder to harvest herb patches<br><br>When Time Tracking says your herb patches are ready to harvest. With its Prefer soonest completion setting on, when the first one is",
		position = 77,
		closedByDefault = true
	)
	String herbReadySection = "herbReady";

	@ConfigItem(
		keyName = "herbReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your herb patches are ready to harvest, show them with a yellow !",
		section = herbReadySection,
		position = 0
	)
	default boolean herbReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "herbReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = herbReadySection,
		position = 1
	)
	default ReminderOverride herbReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "herbReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = herbReadySection,
		position = 2
	)
	default ReminderOverride herbReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Allotments",
		description = "Reminder to harvest allotments<br><br>When Time Tracking says your allotments are ready to harvest. With its Prefer soonest completion setting on, when the first one is",
		position = 78,
		closedByDefault = true
	)
	String allotmentReadySection = "allotmentReady";

	@ConfigItem(
		keyName = "allotmentReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your allotments are ready to harvest, show them with a yellow !",
		section = allotmentReadySection,
		position = 0
	)
	default boolean allotmentReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "allotmentReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = allotmentReadySection,
		position = 1
	)
	default ReminderOverride allotmentReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "allotmentReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = allotmentReadySection,
		position = 2
	)
	default ReminderOverride allotmentReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Flower patches",
		description = "Reminder to harvest flower patches<br><br>When Time Tracking says your flower patches are ready to harvest. With its Prefer soonest completion setting on, when the first one is",
		position = 79,
		closedByDefault = true
	)
	String flowerReadySection = "flowerReady";

	@ConfigItem(
		keyName = "flowerReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your flower patches are ready to harvest, show them with a yellow !",
		section = flowerReadySection,
		position = 0
	)
	default boolean flowerReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "flowerReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = flowerReadySection,
		position = 1
	)
	default ReminderOverride flowerReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "flowerReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = flowerReadySection,
		position = 2
	)
	default ReminderOverride flowerReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Tree patches",
		description = "Reminder to check tree patches<br><br>When Time Tracking says your tree patches are ready to check. With its Prefer soonest completion setting on, when the first one is",
		position = 80,
		closedByDefault = true
	)
	String treeReadySection = "treeReady";

	@ConfigItem(
		keyName = "treeReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your tree patches are ready to check, show them with a yellow !",
		section = treeReadySection,
		position = 0
	)
	default boolean treeReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "treeReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = treeReadySection,
		position = 1
	)
	default ReminderOverride treeReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "treeReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = treeReadySection,
		position = 2
	)
	default ReminderOverride treeReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Fruit tree patches",
		description = "Reminder to check fruit tree patches<br><br>When Time Tracking says your fruit tree patches are ready to check. With its Prefer soonest completion setting on, when the first one is",
		position = 81,
		closedByDefault = true
	)
	String fruitTreeReadySection = "fruitTreeReady";

	@ConfigItem(
		keyName = "fruitTreeReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your fruit tree patches are ready to check, show them with a yellow !",
		section = fruitTreeReadySection,
		position = 0
	)
	default boolean fruitTreeReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fruitTreeReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = fruitTreeReadySection,
		position = 1
	)
	default ReminderOverride fruitTreeReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "fruitTreeReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = fruitTreeReadySection,
		position = 2
	)
	default ReminderOverride fruitTreeReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Hops patches",
		description = "Reminder to harvest hops patches<br><br>When Time Tracking says your hops patches are ready to harvest. With its Prefer soonest completion setting on, when the first one is",
		position = 82,
		closedByDefault = true
	)
	String hopsReadySection = "hopsReady";

	@ConfigItem(
		keyName = "hopsReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your hops patches are ready to harvest, show them with a yellow !",
		section = hopsReadySection,
		position = 0
	)
	default boolean hopsReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hopsReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = hopsReadySection,
		position = 1
	)
	default ReminderOverride hopsReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "hopsReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = hopsReadySection,
		position = 2
	)
	default ReminderOverride hopsReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Bush patches",
		description = "Reminder to check bush patches<br><br>When Time Tracking says your bush patches are ready to check. With its Prefer soonest completion setting on, when the first one is",
		position = 83,
		closedByDefault = true
	)
	String bushReadySection = "bushReady";

	@ConfigItem(
		keyName = "bushReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your bush patches are ready to check, show them with a yellow !",
		section = bushReadySection,
		position = 0
	)
	default boolean bushReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bushReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = bushReadySection,
		position = 1
	)
	default ReminderOverride bushReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "bushReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = bushReadySection,
		position = 2
	)
	default ReminderOverride bushReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Grape vines",
		description = "Reminder to harvest grape vines<br><br>When Time Tracking says your grape vines are ready to harvest. With its Prefer soonest completion setting on, when the first one is",
		position = 84,
		closedByDefault = true
	)
	String grapeReadySection = "grapeReady";

	@ConfigItem(
		keyName = "grapeReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your grape vines are ready to harvest, show them with a yellow !",
		section = grapeReadySection,
		position = 0
	)
	default boolean grapeReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "grapeReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = grapeReadySection,
		position = 1
	)
	default ReminderOverride grapeReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "grapeReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = grapeReadySection,
		position = 2
	)
	default ReminderOverride grapeReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigSection(
		name = "Special patches",
		description = "Reminder to check special patches<br><br>When Time Tracking says your special patches (e.g. seaweed, cactus, hespori) are ready to check. With its Prefer soonest completion setting on, when the first one is",
		position = 85,
		closedByDefault = true
	)
	String specialReadySection = "specialReady";

	@ConfigItem(
		keyName = "specialReadyEnabled",
		name = "Ready reminder",
		description = "When Time Tracking says your special patches (e.g. seaweed, cactus, hespori) are ready to check, show them with a yellow !",
		section = specialReadySection,
		position = 0
	)
	default boolean specialReadyEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "specialReadyFlashOverride",
		name = "Flash ready reminder",
		description = "Default follows the global Flash reminders setting",
		section = specialReadySection,
		position = 1
	)
	default ReminderOverride specialReadyFlash()
	{
		return ReminderOverride.DEFAULT;
	}

	@ConfigItem(
		keyName = "specialReadyNotify",
		name = "Notify ready reminder",
		description = "Default follows the global Notify setting. On uses the global notification's sound and other settings",
		section = specialReadySection,
		position = 2
	)
	default ReminderOverride specialReadyNotify()
	{
		return ReminderOverride.DEFAULT;
	}
}
