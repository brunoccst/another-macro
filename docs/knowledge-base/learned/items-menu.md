# The Items menu (seen on the phone)

What `list-items` runs on. Seen 2026-12-23.

## Category list

Menu → Items. 26 categories, in order: Key Item, Materials, Weapons, Armor, Badge, Fish Cooling Box,
Cooling Box (Harpoon Fishing), Fishing Goods, Fishing Gear, Memoirs, Enhancement Items, Coal Mining
Item, Construct Item, Alchemy Item, Sidekick Item, Grasta, Grasta Piece, Cat Equipment, Cat Materials,
Straw Dummy Items, Grasta Upgrade Item, Cooking Ingredients, Element, OOPArt, Charm, Spt Abl Gear.
Back from a category returns to this list, scrolled to the top.

Beside it are six totals shown with an icon and no name: a gold coin, a Chronos Stone, a blue fish,
a pink orb, a cat medal and a blue flame. The macro's names for the last four are by their icon.

## Rows

- Key Item, Materials and Enhancement Items: name and "Held: n", 7 whole rows a screen.
- A count the game caps shows as "999+" (the user about Key Item, and seen in Coal Mining Item); it is saved as "999 or more". The totals
  beside the category list are not capped: Gold shows in full, with "," between groups of three.
- No amounts: Badge (name and effect), Fish Cooling Box (name and size), Weapons and Grasta (side
  tabs of icons). Armor is likely like Weapons. These four and Weapons' kind are not read yet.
- Also no amounts: Alchemy Item (formulas), Element (ability cards), Cat Equipment, Spt Abl Gear,
  Cooling Box (Harpoon Fishing).
- An empty category (Cat Materials, Charm) shows "Not held." and no rows.
- In the menu, the word "Items" can be read as one line with its neighbour buttons; the macro reads
  the button's own area.

## Scrolling and reading

- A slow swipe (400 to 120 px of 461, 2.5 s) moves 6 rows exactly, so one row repeats. A quick one
  flings past a full screen.
- On-device text recognition misses single digits ("1", "9") of some rows and can merge a long name
  with "Held:". The macro reads the columns apart, looks again at a missed number enlarged and marks
  what it is not sure of.

## History

- 2026-12-23: the user says Key Item counts above 999 show as "999+"; a Coal Mining Item row showing
  "999+" was seen on the phone, and text recognition read it as written.
- 2026-12-23: first macro run: the reading took 16 minutes for 17 lists and 608 entries.
- 2026-12-23: first read on the phone.
