package com.remindme.timetracking;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.client.plugins.timetracking.Tab;

/**
 * What the Time Tracking plugin times and the reminder says is ready: bird houses and each kind of farming patch,
 * one per tab of its panel.
 */
@Getter
@RequiredArgsConstructor
enum Timeable
{
	BIRD_HOUSE(Tab.BIRD_HOUSE, "Bird houses", "collect"),
	HERB(Tab.HERB, "Herb patches", "harvest"),
	ALLOTMENT(Tab.ALLOTMENT, "Allotments", "harvest"),
	FLOWER(Tab.FLOWER, "Flower patches", "harvest"),
	TREE(Tab.TREE, "Tree patches", "check"),
	FRUIT_TREE(Tab.FRUIT_TREE, "Fruit tree patches", "check"),
	HOPS(Tab.HOPS, "Hops patches", "harvest"),
	BUSH(Tab.BUSH, "Bush patches", "check"),
	GRAPE(Tab.GRAPE, "Grape vines", "harvest"),
	SPECIAL(Tab.SPECIAL, "Special patches", "check");

	private final Tab tab;
	private final String displayName;
	// What to do once it's ready, e.g. "harvest".
	private final String action;
}
