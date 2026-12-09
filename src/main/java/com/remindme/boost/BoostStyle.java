package com.remindme.boost;

import com.remindme.CombatStyle;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

/**
 * The boost reminders, one per combat style.
 */
@Getter
@RequiredArgsConstructor
enum BoostStyle
{
	MELEE("Melee", CombatStyle.MELEE, ItemID._4DOSE2COMBAT),
	RANGED("Ranged", CombatStyle.RANGED, ItemID._4DOSERANGERSPOTION),
	MAGIC("Magic", CombatStyle.MAGIC, ItemID._4DOSE1MAGIC);

	private final String displayName;
	private final CombatStyle combatStyle;
	// Icon used in edit mode, when there may be no boost item in the inventory.
	private final int editModeItemId;
}
