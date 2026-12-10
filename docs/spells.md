# Spells

[Back to the README](../README.md)

A **yellow !** over the spell's icon when it should be cast now. Some spells
also have a **red !** reminder: near a bank, when you're set up for the spell
but something it needs is missing. Hover the icon to see what.

Every reminder below has these settings:

- **Cast reminder** (and **Requirements reminder**, where there is one): on
  by default.
- **Flash** and **Notify**: *Default* follows the global setting under
  [Display](display.md); *On* or *Off* overrides it for this reminder.

| Spell | Shows when |
|---|---|
| [Charge](#charge) | In combat, casting a god spell with a god cape |
| [Vengeance](#vengeance) | In combat, by default only against another player |
| [Magic Imbue](#magic-imbue) | At an elemental altar, making combination runes without a talisman |
| [Shadow Veil](#shadow-veil) | While pickpocketing |
| [Mark of Darkness](#mark-of-darkness) | In combat, casting a Demonbane spell |
| [Ward of Arceuus](#ward-of-arceuus) | In combat with a demonbane weapon or Demonbane spell |
| [Thralls](#thralls) | In combat on the Arceuus spellbook |
| [Death Charge](#death-charge) | In combat, once your special attack has been spent |

## Charge

In combat, casting a god spell with a god cape, when Charge isn't up.

## Vengeance

In combat, when Vengeance is neither up nor on cooldown.

| Setting | Default | What it does |
|---|---|---|
| PvP only | On | Only remind in the Wilderness or on a PvP world, while fighting a player, with HP above the threshold |
| PvP HP above | 50 | With PvP only, remind only while your HP is above this |

## Magic Imbue

- **Cast reminder:** at an elemental altar with essence and runes to combine,
  but no talisman for them, when Imbue isn't up.
- **Requirements reminder:** out of combat near a bank, when you have 2 of
  the Lunar spellbook, the runes and essence, but something is missing.

## Shadow Veil

While pickpocketing, when Shadow Veil is neither up nor on cooldown.

## Mark of Darkness

In combat, casting a Demonbane spell, when the Mark isn't up.

## Ward of Arceuus

In combat with a demonbane weapon or Demonbane spell, when the Ward is neither
up nor on cooldown.

While you're corrupted, a separate reminder shows the Ward with a light blue !
instead. See [Statuses](statuses.md#corruption).

## Thralls

- **Cast reminder:** in combat on the Arceuus spellbook with the runes and the
  Book of the Dead, when no thrall is up or on cooldown.
- **Requirements reminder:** out of combat near a bank, when you have 2 of the
  spellbook, the Book of the Dead and the runes, but something is missing.

| Setting | Default | What it does |
|---|---|---|
| Tier | Greater | The thrall you cast, used for the Magic level and rune checks: Lesser (38, air and mind runes), Superior (57, earth and death runes) or Greater (76, fire and blood runes) |

## Death Charge

In combat with special attack energy at or below the threshold, when Death
Charge is neither up nor on cooldown.

| Setting | Default | What it does |
|---|---|---|
| Special attack at most | 85% | Remind only at or below this, so the 15% it restores isn't wasted |
