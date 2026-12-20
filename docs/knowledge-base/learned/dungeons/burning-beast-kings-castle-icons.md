# Burning Beast King's Castle: icons on the game's area maps (learned)

Source: three full-screen area-map screenshots (2160 x 1080) of the castle's maps 1 to 3 (Front Guard
Tower, Watchtower, King's Tower) that the user shared on 2026-12-14. Text only, no images. The
Throne Room and Deliverance Sword have no minimap. Mapping notes:
[burning-beast-kings-castle.md](burning-beast-kings-castle.md). Data:
`macros/dungeon/burning-beast-kings-castle.yaml`, `dungeon:` block.

## Conversion

The conversion already stored in the mapping notes holds: phone x = (px + 120) / 2400, phone y =
py / 1080 (px, py in the 2160 x 1080 picture). The three street rows land on y 0.365 / 0.500 / 0.634
(stored 0.363 / 0.497 / 0.631) and every stored street end and link lands within 0.01-0.02 of the
drawn one, so the layouts agree. Icons were read by eye: +-0.015. Not checked on the phone.
A chest icon is drawn on the street end or a little over it; an exit double arrow is drawn ~0.03
above its street, an entrance double arrow ~0.03 below its street.

## What the pictures show

- The eye (gold marker) is where the party stood when the user took the picture, not always the
  arrival: map 1 it is on the arrival, maps 2 and 3 it is near the exit (the user was at the end of the map).
- Only these icons appear: chests, double arrows, the eye, and one big down arrow. No enemies,
  sparkles, medals, stairs or door signs are drawn on the area maps.
- Chest count 2 + 1 + 3 = 6 on the maps, plus the Throne Room's 1 = 7.

## Map 1, Front Guard Tower

- streets: top row y 0.365 (x 0.405-0.513 and 0.55-0.64 right piece), middle row y 0.500 (x 0.35-0.61), bottom row y 0.634 in two pieces (x 0.35-0.46 and 0.54-0.64); links down from the top row at x 0.412, 0.476, 0.570 and from the middle row at x 0.380 and 0.540
- chests (2): (0.384, 0.365), (0.459, 0.632)
- arrival: the eye at (0.578, 0.633), on the bottom row's right piece
- exit: double arrow (0.444, 0.333), over the top row

## Map 2, Watchtower

- streets: top row y 0.365 (x 0.38-0.60), middle row y 0.500 (x 0.35-0.665), bottom row y 0.634 in two pieces (x 0.335-0.43 and 0.48-0.65); links at x 0.405, 0.500, 0.581 (top to middle) and 0.372, 0.532, 0.628 (middle to bottom)
- chest (1): (0.376, 0.365)
- arrival: double arrow (0.580, 0.664), under the bottom row's right piece
- exit: double arrow (0.419, 0.603), over the bottom row's left piece
- the eye at (0.381, 0.633): the user stood next to the exit

## Map 3, King's Tower

- streets: top row y 0.367 (x 0.34-0.41, 0.51-0.53 and 0.58-0.63 pieces), middle row y 0.500 (x 0.35-0.665), bottom row y 0.634 (x 0.34-0.65); links at x 0.340, 0.386, 0.468, 0.581 and 0.423, 0.516, 0.628
- chests (3): (0.338, 0.367), (0.513, 0.365), (0.485, 0.628)
- arrival: double arrow (0.388, 0.665), under the bottom row's left piece
- exit: double arrow (0.628, 0.333), over the top row's right end
- big down arrow in the background at (0.383, 0.815), right under the arrival: meaning unknown (not an area-map icon of the other dungeons' maps)
- the eye at (0.581, 0.367): the user stood next to the exit

## Against the stored data (2026-12-14)

- **Matches**: all 6 chests (within 0.01), all 3 exits (within 0.01), maps 2 and 3 arrivals, map 1 arrival (eye 0.578, stored 0.586), every street row and link.
- **Left as is**: chest icons of map 1 (0.384) and map 3 (0.338) sit ~0.02 left of where the street's bar starts. The stored street end follows the icon and the chests were taken in every run (7/7), so nothing changes.
- **Nothing the data misses**: the maps carry no extra spots (no sparkles, fish or medals).
- **Open**: what the big down arrow under map 3's arrival means (maybe a hint for the way back to map 2).

## Open questions

What is left open is named in the sections above and in the [mapping notes](burning-beast-kings-castle.md).
