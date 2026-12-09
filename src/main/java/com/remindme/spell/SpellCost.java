package com.remindme.spell;

import com.remindme.Rune;
import lombok.Getter;

/**
 * The runes a spell costs.
 */
@Getter
public final class SpellCost
{
	private final Rune[] runes;
	private final int[] amounts;

	private SpellCost(Rune[] runes, int[] amounts)
	{
		this.runes = runes;
		this.amounts = amounts;
	}

	/**
	 * @param runesAndAmounts pairs of a {@link Rune} and how many of it, e.g. {@code of(Rune.AIR, 3, Rune.FIRE, 3)}
	 */
	public static SpellCost of(Object... runesAndAmounts)
	{
		int count = runesAndAmounts.length / 2;
		Rune[] runes = new Rune[count];
		int[] amounts = new int[count];
		for (int i = 0; i < count; i++)
		{
			runes[i] = (Rune) runesAndAmounts[2 * i];
			amounts[i] = (Integer) runesAndAmounts[2 * i + 1];
		}
		return new SpellCost(runes, amounts);
	}
}
