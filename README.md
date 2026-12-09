<p align="center">
  <img src="docs/header.png" width="840" alt="Remind Me: reminders for the things you keep forgetting. A thrall spell, a divine super combat potion, an antipoison, a ring of recoil and a rock hammer, each marked the way the plugin shows them.">
</p>

Shows hints to remind you to do things you keep forgetting, like casting
thralls or Vengeance, or drinking boost potions.

## Spells

Each spell's reminder only runs if your Magic level is high enough and you've
done the quest that unlocks it (A Kingdom Divided, Lunar Diplomacy or Mage
Arena I). A yellow ! with the spell's icon means: cast it now. It needs the
right spellbook and the runes (inventory, rune pouch, combination runes, or a
staff/tome), and the spell neither up nor on cooldown.

**Standard**

- **Charge** — in combat, casting a god spell (autocast or by hand) with a god
  cape worn or in your inventory.

**Lunar**

- **Vengeance** — in combat. By default (**PvP only**) only in the Wilderness or
  on a PvP world, fighting a player, with HP above a threshold.
- **Magic Imbue** — at an elemental altar, carrying essence and runes of
  another element but not that element's talisman. Also a red ! near a bank:
  out of combat, with 2 of Lunar spellbook, imbue runes and essence, and
  something missing.

**Arceuus**

- **Shadow Veil** — while pickpocketing.
- **Mark of Darkness** — in combat, casting a Demonbane spell.
- **Ward of Arceuus** — in combat with a demonbane weapon (Silverlight,
  Darklight, Arclight, Emberlight, Burning claws, Scorching bow) or casting a
  Demonbane spell.
- **Thralls** — pick the tier you cast. In combat with no thrall up. Also a
  red ! near a bank: out of combat, with 2 of Arceuus spellbook, Book of the
  Dead and runes, and something missing.
- **Death Charge** — in combat, with special attack at or below a threshold
  (85% by default), so the 15% it restores isn't wasted.

Hover a red ! to see what's missing.

## Boosts

### Combat

One reminder each for **Melee**, **Ranged** and **Magic**. It shows a green ^
with the boost item's icon when:

- you're in combat, fighting with that style (from your weapon's attack style;
  casting a spell on an NPC by hand counts as magic),
- a watched skill's boost is at or below the threshold (0 = boost run out;
  melee lets you pick Attack, Strength and/or Defence), and
- you have an item that boosts it in your inventory: potions, barbarian mixes,
  brews, raid and minigame boosts, and the imbued/saturated heart when it's off
  cooldown.

### Skilling

One reminder each for **Mining**, **Woodcutting** and **Fishing**, for the tools
whose special attack boosts the skill by 3: Rock Knocker, Lumber Up and
Fishstabber. It shows a green ^ with the tool's icon when:

- you're training the skill (you've gained its experience in the last 30
  seconds),
- its boost is at or below the threshold (0 = boost run out),
- your special attack energy is full, and
- the tool is worn, or in your inventory to wield first, with the levels to
  wield it (60 Attack for dragon and infernal, 65 for 3rd Age, 70 Attack and
  50 Agility for crystal; boosts count):
  - **Mining**: dragon, infernal, crystal or 3rd Age pickaxe.
  - **Woodcutting**: dragon, infernal, crystal or 3rd Age axe, or the dragon,
    crystal or 3rd Age felling axe.
  - **Fishing**: dragon, infernal or crystal harpoon.

Ornament (or) versions, uncharged infernal tools and inactive crystal tools
count too.

## Statuses

Reminders to cure a status effect: while you have it and its cure is in your
inventory, the cure's icon shows with a light blue !.

- **Poison**: any antipoison or anti-venom, Sanfew serum, araxyte venom sac.
- **Venom**: anti-venoms and strange fruit cure it outright. Failing those, an
  antipoison, which turns venom into poison.
- **Disease**: Sanfew serum or Relicym's balm.
- **Bleed**: haemostatic dressing.
- **Corruption**: cured by casting Ward of Arceuus, so it shows when you can
  cast the Ward now (Arceuus spellbook, runes, not on cooldown).

Burn has no cure, so it has no reminder.

## Equipment

**Salve amulet** shows an orange ! while you fight an undead monster without a
salve amulet on that works with your combat style, and one that does is in your
inventory. Any salve amulet works with melee; only the imbued ones, salve
amulet(i) and (ei), work with ranged and magic. It suggests the best one you
have that works: (ei), then (e) for melee, then (i), then plain. Undead monsters are those with the undead attribute on
the wiki.

**Amulet of blood fury** works the other way round: while you fight with melee
wearing it, and your Hitpoints are at or above **Remind at health** (95% of your
level by default), an orange ! reminds you to take it off. Every successful hit
spends a charge, and its healing does nothing at full health. If there's another
amulet in your inventory, it suggests swapping to that one.

**Ruby/Diamond bolts** suggests switching between ruby and diamond bolts (e)
(regular or dragon) while you fight an NPC with ranged and a crossbow, with one
kind equipped and the other in your inventory. The ascension crossbows are left
out: they only fire ascension bolts, which have no ruby variant. It compares the
average damage per shot of each:

- Ruby's effect deals 20% of the target's current HP (at most 100), so it's best
  while the target has a lot of HP left. It can't activate below 10 HP.
- Diamond's effect always hits, up to 115% of your max hit, so it wins once the
  target is low.
- Your max hit comes from your visible Ranged level, ranged prayer, Accurate
  style and gear. The hard Kandarin diary makes both effects more likely.
- The target's defence isn't available, so accuracy is how often your shots have
  hit that target so far.

Reminders to put on jewellery whose charges an activity uses up: while you're
doing the activity without it on, and one is in your inventory, it shows with an
orange !.

- **Combat**: ring of recoil (a recoil-charged ring of suffering also counts),
  phoenix necklace, necklace of faith, ring of life.
- **Efaritay's aid**: fighting a vampyre.
- **Bracelet of slaughter / expeditious bracelet**: fighting while on a Slayer
  task. Wearing either one counts for both.
- **Inoculation bracelet**: fighting a monster that inflicts disease.
- **Dodgy necklace**: pickpocketing.
- **Bracelet of clay**: mining clay.
- **Binding necklace**: at an elemental altar with essence and runes to combine.
- **Ring of forging**: smelting, with iron ore.
- **Prescription goggles** (focused or unfocused): making potions. A pair in
  your bank counts too: the reminder then says they're in the bank. The bank's
  contents are remembered from the last time you opened it.
- **Amulet of chemistry**: making potions.
- **Amulet of bounty**: farming an allotment.
- **Ring of pursuit**: carrying a noose wand.
- **Flamtaer bracelet**: repairing the Shades of Mort'ton temple.

## Slayer

Reminders for the Slayer equipment a monster needs. **Show when** picks what
makes them show:

- **Nearby**: fighting a monster that needs the item, or one within 15 tiles.
- **Nearby and task** (default): the same, but only for monsters of your
  current Slayer task.
- **Nearby or task**: also whenever your current Slayer task needs
  it, wherever you are, e.g. while getting ready in the bank.
- **Task**: only for your current Slayer task, wherever you are.

Each reminder has its own **Show when** too, which follows this one by default.

Without the item on, it shows an orange ! when one is in your
inventory to equip, or a red ! when you have none. Items that finish a monster
off only need to be carried, so they only show the red !.

- **Spiny helmet**: wall beasts.
- **Reinforced goggles**: sourhogs.
- **Shayzien armour (5)**: lizardman shamans; the full set. A Slayer helmet can
  replace the helm after the hard Kourend & Kebos diary.
- **Facemask**: dust devils and smoke devils.
- **Earmuffs**: banshees.
- **Bag of salt**: rockslugs.
- **Ice cooler**: desert lizards.
- **Mirror shield** (or V's shield): basilisks, basilisk knights and cockatrice.
- **Lit bug lantern**: harpie bug swarms.
- **Witchwood icon**: cave horrors. Protect from Melee counts instead.
- **Insulated boots**: killerwatts.
- **Slayer gloves**: fever spiders.
- **Tortugan shield**: dire and shellbane gryphons.
- **Leaf-bladed weapon**: turoth and kurask. Broad arrows or bolts, or a
  Slayer's staff for Magic Dart, count too.
- **Crystal chime**: warped terrorbirds and tortoises.
- **Fungicide spray** (not empty): zygomites, including unprovoked fungi.
- **Nose peg**: aberrant spectres.
- **Rock hammer** (or rock thrownhammer, granite hammer): gargoyles, and the
  Grotesque Guardians, from the moment you're on the Slayer Tower roof.

A Slayer helmet counts for the facemask, earmuffs, nose peg, spiny helmet and
reinforced goggles. Superior and bloodthirsty variants of each monster count.

## Display

**Style** picks how every reminder is shown:

- **Infobox** — in RuneLite's infobox bar. Right-click a reminder's infobox and
  pick **Detach** to move it on its own.
- **Overlay (grouped)** — one overlay holding every reminder showing right now,
  in rows or columns (**Group orientation**, **Group gap**), starting a new
  one after **Group wrap** reminders (5 by default). Move it once.
- **Overlay (separate)** — one overlay per reminder, each placed on its own.

Overlays have their own icon size (in the **Overlay** section), independent of
RuneLite's infobox size.

## Positioning

Turn on **Edit mode** in the plugin config to show every enabled reminder all
the time, so you can move them where you want. Turn it off when you're done.
The two thrall reminders share one spot, so edit mode shows the cast one (or the
requirements one if cast is off).

## Flash and notifications

**Flash reminders** (in the **Flash animation** section) makes reminders fade out
and back in, so they're easier to notice. The same section sets how long one
cycle takes and how faint the reminder gets.

**Notify** sends a notification when a reminder appears. Its gear icon sets the
sound, tray message and so on.

Both are global, and every reminder can override them with its own **Flash** and
**Notify** dropdowns:

- **Default** — follow the global setting.
- **On** — always, even if the global setting is off. Notifications use the
  global notification's settings.
- **Off** — never, even if the global setting is on.
