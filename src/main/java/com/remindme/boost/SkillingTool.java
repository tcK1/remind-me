package com.remindme.boost;

import java.util.Set;
import lombok.Getter;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;

/**
 * The skilling boost reminders, one per skill: tools whose special attack boosts the skill by 3, from
 * https://oldschool.runescape.wiki/w/Temporary_skill_boost. Tool names are in lower case and were checked
 * against the game cache. Inactive crystal tools work as dragon ones, and uncharged infernal tools still do.
 */
@Getter
enum SkillingTool
{
	MINING("Mining", Skill.MINING, ItemID.DRAGON_PICKAXE, Set.of(
		"dragon pickaxe", "dragon pickaxe (or)", "infernal pickaxe", "infernal pickaxe (or)",
		"infernal pickaxe (uncharged)", "crystal pickaxe", "crystal pickaxe (inactive)", "3rd age pickaxe")),
	WOODCUTTING("Woodcutting", Skill.WOODCUTTING, ItemID.DRAGON_AXE, Set.of(
		"dragon axe", "dragon axe (or)", "infernal axe", "infernal axe (or)", "infernal axe (uncharged)",
		"crystal axe", "crystal axe (inactive)", "3rd age axe", "dragon felling axe", "crystal felling axe",
		"crystal felling axe (inactive)", "3rd age felling axe")),
	FISHING("Fishing", Skill.FISHING, ItemID.DRAGON_HARPOON, Set.of(
		"dragon harpoon", "dragon harpoon (or)", "infernal harpoon", "infernal harpoon (or)",
		"infernal harpoon (uncharged)", "crystal harpoon", "crystal harpoon (inactive)"));

	private final String displayName;
	private final Skill skill;
	// Icon used in edit mode, and when the tool's own icon isn't known.
	private final int editModeItemId;
	private final Set<String> toolNames;
	// Prefix of the skill's setting keys, e.g. "mining".
	private final String configKey;

	SkillingTool(String displayName, Skill skill, int editModeItemId, Set<String> toolNames)
	{
		this.displayName = displayName;
		this.skill = skill;
		this.editModeItemId = editModeItemId;
		this.toolNames = toolNames;
		this.configKey = displayName.toLowerCase();
	}
}
