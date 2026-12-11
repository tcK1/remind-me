package com.remindme.spell;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The spellbooks, with the value the game's SPELLBOOK varbit uses for each.
 */
@RequiredArgsConstructor
public enum Spellbook
{
	STANDARD(0, "Standard spellbook"),
	ANCIENT(1, "Ancient spellbook"),
	LUNAR(2, "Lunar spellbook"),
	ARCEUUS(3, "Arceuus spellbook");

	@Getter
	private final int varbitValue;
	@Getter
	private final String displayName;
}
