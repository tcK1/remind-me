package com.remindme.thrall;

import com.remindme.Rune;
import com.remindme.spell.SpellCost;
import lombok.Getter;

/**
 * Thrall tiers. Ghost, skeleton and zombie thralls of the same tier share the level and runes.
 */
@Getter
public enum ThrallTier
{
	LESSER("Lesser", 38, Rune.AIR, Rune.MIND),
	SUPERIOR("Superior", 57, Rune.EARTH, Rune.DEATH),
	GREATER("Greater", 76, Rune.FIRE, Rune.BLOOD);

	private final String displayName;
	private final int magicLevel;
	private final SpellCost cost;

	ThrallTier(String displayName, int magicLevel, Rune elemental, Rune catalytic)
	{
		this.displayName = displayName;
		this.magicLevel = magicLevel;
		this.cost = SpellCost.of(elemental, 10, catalytic, 5, Rune.COSMIC, 1);
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
