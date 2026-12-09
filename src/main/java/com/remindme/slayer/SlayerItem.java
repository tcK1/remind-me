package com.remindme.slayer;

import java.util.Set;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

/**
 * Slayer equipment a monster needs, from https://oldschool.runescape.wiki/w/Slayer_equipment: either worn
 * for protection (or to hurt it at all), or carried to finish it off. Monster, item and task names are in
 * lower case and were checked against the game cache. Superior and Bloodthirsty variants are included.
 */
@Getter
enum SlayerItem
{
	SPINY_HELMET("Spiny helmet", ItemID.WALLBEAST_SPIKE_HELMET, Use.WEAR,
		Set.of("spiny helmet"),
		Set.of("wall beast"),
		Set.of("wall beasts")),
	REINFORCED_GOGGLES("Reinforced goggles", ItemID.SLAYER_REINFORCED_GOGGLES, Use.WEAR,
		Set.of("reinforced goggles"),
		Set.of("sourhog"),
		Set.of("sourhogs")),
	// The full tier 5 set; checked piece by piece, see SlayerReminder.
	SHAYZIEN_ARMOUR("Shayzien armour (5)", ItemID.SHAYZIEN_HELM_5, Use.WEAR,
		Set.of(),
		Set.of("lizardman shaman"),
		Set.of("lizardmen")),
	FACEMASK("Facemask", ItemID.SLAYER_FACEMASK, Use.WEAR,
		Set.of("facemask"),
		Set.of("dust devil", "smoke devil", "nuclear smoke devil", "thermonuclear smoke devil",
			"bloodthirsty smoke devil"),
		Set.of("dust devils", "smoke devils", "the thermonuclear smoke devil")),
	EARMUFFS("Earmuffs", ItemID.SLAYER_EARMUFFS, Use.WEAR,
		Set.of("earmuffs"),
		Set.of("banshee", "twisted banshee", "screaming banshee", "screaming twisted banshee",
			"bloodthirsty banshee", "bloodthirsty twisted banshee"),
		Set.of("banshees")),
	BAG_OF_SALT("Bag of salt", ItemID.SLAYER_BAG_OF_SALT, Use.CARRY,
		Set.of("bag of salt"),
		Set.of("rockslug", "giant rockslug", "bloodthirst rockslug"),
		Set.of("rockslugs")),
	ICE_COOLER("Ice cooler", ItemID.SLAYER_ICY_WATER, Use.CARRY,
		Set.of("ice cooler"),
		Set.of("lizard", "small lizard", "desert lizard"),
		Set.of("lizards")),
	MIRROR_SHIELD("Mirror shield", ItemID.SLAYER_MIRROR_SHIELD, Use.WEAR,
		Set.of("mirror shield", "v's shield"),
		Set.of("basilisk", "monstrous basilisk", "bloodthirsty basilisk", "basilisk knight",
			"basilisk sentinel", "bloodthirsty basilisk sentinel", "cockatrice"),
		Set.of("basilisks", "cockatrice")),
	LIT_BUG_LANTERN("Lit bug lantern", ItemID.SLAYER_BUGLAN_ON, Use.WEAR,
		Set.of("lit bug lantern"),
		Set.of("harpie bug swarm"),
		Set.of("harpie bug swarms")),
	// Protect from Melee works too, see SlayerReminder.
	WITCHWOOD_ICON("Witchwood icon", ItemID.WITCHWOOD_ICON, Use.WEAR,
		Set.of("witchwood icon"),
		Set.of("cave horror", "cave abomination"),
		Set.of("cave horrors")),
	INSULATED_BOOTS("Insulated boots", ItemID.SLAYER_BOOTS, Use.WEAR,
		Set.of("insulated boots"),
		Set.of("killerwatt"),
		Set.of("killerwatts")),
	SLAYER_GLOVES("Slayer gloves", ItemID.DEAL_SLAYER_GLOVES, Use.WEAR,
		Set.of("slayer gloves"),
		Set.of("fever spider"),
		Set.of("fever spiders")),
	TORTUGAN_SHIELD("Tortugan shield", ItemID.TORTUGAN_SHIELD, Use.WEAR,
		Set.of("tortugan shield"),
		Set.of("dire gryphon", "shellbane gryphon"),
		Set.of("gryphons", "the shellbane gryphon")),
	// A leaf-bladed weapon, broad ammunition or a Slayer's staff for Magic Dart; see SlayerReminder.
	LEAF_BLADED_WEAPON("Leaf-bladed weapon", ItemID.SLAYER_LEAFBLADED_SPEAR, Use.WEAR,
		Set.of(),
		Set.of("turoth", "spiked turoth", "bloodthirsty turoth", "kurask", "king kurask", "bloodthirsty kurask"),
		Set.of("turoth", "kurask")),
	CRYSTAL_CHIME("Crystal chime", ItemID.CRYSTAL_CHIME, Use.CARRY,
		Set.of("crystal chime"),
		Set.of("warped terrorbird", "warped tortoise"),
		Set.of("warped creatures")),
	// "Fungi" are zygomites that haven't been provoked yet. An empty spray ("fungicide spray 0") doesn't count.
	FUNGICIDE_SPRAY("Fungicide spray", ItemID.SLAYER_SPRAY_PUMP_10, Use.CARRY,
		Set.of(),
		Set.of("zygomite", "ancient zygomite", "fungi"),
		Set.of("mutated zygomites")),
	NOSE_PEG("Nose peg", ItemID.SLAYER_NOSEPEG, Use.WEAR,
		Set.of("nose peg"),
		Set.of("aberrant spectre", "abhorrent spectre", "deviant spectre", "repugnant spectre",
			"bloodthirsty spectre", "bloodthirsty repugnant spectre"),
		Set.of("aberrant spectres")),
	// Dusk, of the Grotesque Guardians, is finished off the same way; the reminder also shows on their roof.
	ROCK_HAMMER("Rock hammer", ItemID.SLAYER_ROCK_HAMMER, Use.CARRY,
		Set.of("rock hammer", "rock thrownhammer", "granite hammer"),
		Set.of("gargoyle", "marble gargoyle", "bloodthirsty gargoyle", "dusk", "dawn"),
		Set.of("gargoyles", "the grotesque guardians"));

	enum Use
	{
		// Has to be worn.
		WEAR,
		// Has to be in the inventory (or worn, for items that can be).
		CARRY
	}

	private final String displayName;
	// The item shown in the reminder.
	private final int itemId;
	private final Use use;
	// Names of the items that do the job.
	private final Set<String> itemNames;
	// Names of the monsters that need it.
	private final Set<String> monsters;
	// Names of the Slayer tasks (as the game's task list has them, in lower case) for those monsters.
	private final Set<String> tasks;
	// Prefix of the item's setting keys, e.g. "rockHammer".
	private final String configKey;

	SlayerItem(String displayName, int itemId, Use use, Set<String> itemNames, Set<String> monsters,
		Set<String> tasks)
	{
		this.displayName = displayName;
		this.itemId = itemId;
		this.use = use;
		this.itemNames = itemNames;
		this.monsters = monsters;
		this.tasks = tasks;
		this.configKey = camelCase(name());
	}

	private static String camelCase(String constant)
	{
		StringBuilder key = new StringBuilder();
		for (String word : constant.toLowerCase().split("_"))
		{
			key.append(key.length() == 0 ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
		}
		return key.toString();
	}
}
