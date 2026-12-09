package com.remindme.boost;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Skill;

/**
 * Items that boost each combat skill, by in-game name without the dose suffix, e.g. "Super combat potion"
 * for "Super combat potion(4)". From https://oldschool.runescape.wiki/w/Temporary_skill_boost, keeping
 * potions, barbarian mixes, brews and raid/minigame boosts, and leaving out food, drinks, capes and
 * special attacks. Matching by name covers every dose and variant without listing each item ID.
 */
final class BoostItems
{
	static final String IMBUED_HEART = "Imbued heart";
	static final String SATURATED_HEART = "Saturated heart";

	private static final Set<String> OVERLOADS = Set.of(
		"Overload", "Overload (-)", "Overload (+)", "Smelling salts");

	private static final Map<Skill, Set<String>> BY_SKILL = new EnumMap<>(Skill.class);

	static
	{
		BY_SKILL.put(Skill.ATTACK, union(OVERLOADS, Set.of(
			"Attack potion", "Attack mix", "Combat potion", "Combat mix",
			"Super attack", "Superattack mix", "Divine super attack potion",
			"Super combat potion", "Divine super combat potion",
			"Zamorak brew", "Zamorak mix", "Moonlight potion", "Ruby harvest mix",
			"Elder (-)", "Elder potion", "Elder (+)")));
		BY_SKILL.put(Skill.STRENGTH, union(OVERLOADS, Set.of(
			"Strength potion", "Strength mix", "Combat potion", "Combat mix",
			"Super strength", "Super str. mix", "Divine super strength potion",
			"Super combat potion", "Divine super combat potion",
			"Zamorak brew", "Zamorak mix", "Moonlight potion", "Black warlock mix",
			"Elder (-)", "Elder potion", "Elder (+)")));
		// Bastion and battlemage potions also boost Defence, but they're ranged and magic potions,
		// so they're left out of the melee reminder.
		BY_SKILL.put(Skill.DEFENCE, union(OVERLOADS, Set.of(
			"Defence potion", "Defence mix",
			"Super defence", "Super def. mix", "Divine super defence potion",
			"Super combat potion", "Divine super combat potion",
			"Moonlight potion", "Sapphire glacialis mix",
			"Elder (-)", "Elder potion", "Elder (+)")));
		BY_SKILL.put(Skill.RANGED, union(OVERLOADS, Set.of(
			"Ranging potion", "Ranging mix", "Divine ranging potion",
			"Bastion potion", "Divine bastion potion", "Super ranging", "Armadyl brew",
			"Twisted (-)", "Twisted potion", "Twisted (+)", "Potion of power")));
		BY_SKILL.put(Skill.MAGIC, union(OVERLOADS, Set.of(
			"Magic potion", "Magic mix", "Divine magic potion",
			"Battlemage potion", "Divine battlemage potion",
			"Magic essence", "Magic essence mix", "Ancient brew", "Ancient mix", "Forgotten brew",
			"Super magic potion", "Kodai (-)", "Kodai potion", "Kodai (+)", "Potion of power",
			IMBUED_HEART, SATURATED_HEART)));
	}

	private BoostItems()
	{
	}

	/**
	 * Every item name that boosts any of {@code skills}.
	 */
	static Set<String> namesFor(Skill... skills)
	{
		java.util.HashSet<String> names = new java.util.HashSet<>();
		for (Skill skill : skills)
		{
			names.addAll(BY_SKILL.get(skill));
		}
		return names;
	}

	static boolean boosts(String baseName, Skill skill)
	{
		Set<String> names = BY_SKILL.get(skill);
		return names != null && names.contains(baseName);
	}

	/**
	 * "Super combat potion(4)" -> "Super combat potion", "Overload (+)(2)" -> "Overload (+)",
	 * "Smelling salts (2)" -> "Smelling salts".
	 */
	static String baseName(String name)
	{
		return name.replaceFirst("\\s*\\(\\d\\)$", "");
	}

	private static Set<String> union(Set<String> a, Set<String> b)
	{
		java.util.HashSet<String> all = new java.util.HashSet<>(a);
		all.addAll(b);
		return Set.copyOf(all);
	}
}
