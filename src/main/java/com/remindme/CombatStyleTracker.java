package com.remindme;

import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.MenuAction;
import net.runelite.api.ParamID;
import net.runelite.api.StructComposition;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Works out the combat style from the equipped weapon's selected attack style, the same way the core
 * Attack Styles plugin does (game script 4525). Spells cast on an NPC by hand count as magic for a while,
 * so e.g. barraging with a staff that isn't autocasting is magic, not melee.
 */
@Singleton
public class CombatStyleTracker
{
	// Same as CombatTracker's timeout, so a manual cast keeps counting while the fight lasts.
	private static final int MANUAL_CAST_TIMEOUT_TICKS = 10;
	// Attack style index 4 is (defensive) casting on weapons that can autocast.
	private static final int CASTING_STYLE_INDEX = 4;
	private static final String CAST_OPTION = "Cast";

	private final Client client;
	// Weapon category -> style names, by attack style index. Read from the game's cache once per category.
	private final Map<Integer, String[]> stylesByCategory = new HashMap<>();
	private int lastManualCastTick = Integer.MIN_VALUE / 2;

	@Inject
	CombatStyleTracker(Client client)
	{
		this.client = client;
	}

	public void reset()
	{
		lastManualCastTick = Integer.MIN_VALUE / 2;
	}

	/**
	 * Must be called on the client thread.
	 */
	public CombatStyle current()
	{
		if (client.getTickCount() - lastManualCastTick <= MANUAL_CAST_TIMEOUT_TICKS)
		{
			return CombatStyle.MAGIC;
		}

		int category = client.getVarbitValue(VarbitID.COMBAT_WEAPON_CATEGORY);
		int index = client.getVarpValue(VarPlayerID.COM_MODE);
		String[] styles = stylesByCategory.computeIfAbsent(category, this::loadStyles);

		// Autocasting. Defensive casting is the next style, which the game names "Defensive".
		if (index == CASTING_STYLE_INDEX && styles.length > index && "casting".equals(styles[index]))
		{
			return CombatStyle.MAGIC;
		}
		if (index < 0 || index >= styles.length || styles[index] == null)
		{
			return CombatStyle.UNKNOWN;
		}
		switch (styles[index])
		{
			case "accurate":
			case "aggressive":
			case "defensive":
			case "controlled":
				return CombatStyle.MELEE;
			case "ranging":
			case "longrange":
				return CombatStyle.RANGED;
			case "casting":
				return CombatStyle.MAGIC;
			default:
				return CombatStyle.UNKNOWN;
		}
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (event.getMenuAction() == MenuAction.WIDGET_TARGET_ON_NPC && CAST_OPTION.equals(event.getMenuOption()))
		{
			lastManualCastTick = client.getTickCount();
		}
	}

	private String[] loadStyles(int category)
	{
		int stylesEnumId = client.getEnum(EnumID.WEAPON_STYLES).getIntValue(category);
		if (stylesEnumId == -1)
		{
			return new String[0];
		}
		EnumComposition stylesEnum = client.getEnum(stylesEnumId);
		int[] structIds = stylesEnum.getIntVals();
		String[] styles = new String[structIds.length];
		for (int i = 0; i < structIds.length; i++)
		{
			StructComposition struct = client.getStructComposition(structIds[i]);
			String name = struct.getStringValue(ParamID.ATTACK_STYLE_NAME);
			styles[i] = name == null ? null : name.toLowerCase();
		}
		return styles;
	}
}
