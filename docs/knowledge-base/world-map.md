# The World Map

How the World Map behaves and what is known about its places. Read it before changing `teleport` or a place list.

## Found on the phone

How the World Map behaves on the phone, behind the basic macro `teleport` (`logic/Teleport.kt`),
which makes every trip of the other macros (the cat scratchbook's cats, the dungeon macros' way
to the Spacetime Rift). Places reached one by one: [cat-scratchbook.md](cat-scratchbook.md#reaching-places-on-the-world-map)
and [dungeons/README.md](dungeons/README.md).

### Eras and continents

- **An era tab can be greyed out** (the user, 2026-11-23): a continent need not exist in every
  era. Zerberiya is on the Antiquity tab only (as far as the user knows); with the view on
  Zerberiya in Antiquity, every other era's tab is greyed out and can't be picked. Then the
  continent comes first (Expand → a continent the other era has too), then the era. The reverse
  also happens: a continent only one era has is picked after that era's tab. The teleport takes
  a tab whose tap leaves the view unchanged as greyed out and switches to Migleina Continent
  first (an assumption, not yet seen on the phone: that Migleina is on every era's list).
- **A blocked tab happens on the Another Dungeon door's map too, and for any continent or era**
  (the user, 2026-12-13): after a dungeon in Antiquity > Zerberiya the Future tab ignored taps,
  because that continent has no other area with dungeons; go to another continent (e.g.
  Migleina) first, then the era. It can happen to any continent/era that has nothing else
  unlocked yet. The shared step `EraTabs.switch` (World Map and door map) tries Migleina first,
  then up to two other continents from Expand, and says each hop in the log.
- **The mark over the open era tab can be faked by the map behind the tabs** (seen 2026-12-25): with the Present
  tab open near Snake Bone Island, the bright land behind the Antiquity tab's mark read as a mark too, and the Present
  map was taken for Antiquity (Purgatory "not found"). A mark counts only when no other tab's spot is bright.
- **Expand** (seen 2026-11-23) shows the era's whole world with one label per continent
  ("Zerberiya Continent", "Migleina Continent", "Garulea Continent" on Antiquity); tapping a label
  opens that continent's map. The era tabs are Antiq., Pres., Fut., "???" and a fifth, "Hollow".
  On the phone's account (2026-11-23): Antiquity has Zerberiya, Migleina and Garulea; Present
  and Future have Migleina and Garulea; "???" has Illusion World and Underworld.
- Every place label of the account was mapped on 2026-11-23 with the teleport's `map_places` mode
  (`known_places.yaml`, about 120 places on 9 maps). Only unlocked places show, so the list grows
  as the story goes on: run `map_places` again, or let trips learn them (they search the map and
  remember the continent). OCR reads the Expand button's label in many garbled ways ("Dxpand",
  "Ppand"); region names ("Barbera Untrodden Region") and quest markers ("The Riftbreaker") are
  labels too but not travel points, so they were left out of the list.
- The "???" tab's Expand list has Illusion World (the Spacetime Rift) and Underworld (Nazrik,
  Zero Point), and opens on the continent of its last trip ([dungeons/README.md](dungeons/README.md)).

### The map itself


- Baruoki is the game's first map, so every account has it (other places, and even the Expand
  button, only show once the story unlocks them). It sits by the Present map's west edge: the
  Present tab opens with it at about (0.185, 0.509) and a drag doesn't move the map further
  (2026-11-03).
- Each era tab opens where that era's last trip went (2026-11-03). The tabs' lower edge
  (y ~0.18) sits over the map: a place label under it takes the tap and opens "Moving to ..."
  (seen with Moonlight Forest), so the tabs are tapped on their top half. "???" (Nazrik, Zero
  Point: the Underworld) is the fourth tab, right of Future (2026-11-16).
- A drag that starts on a place label doesn't move the map: a quest marker's "The Riftbreaker"
  label sat where a sweep row's drags started, the row stood still and Zarbo was missed
  (2026-11-17).
- Continent maps are big at the zoom a trip leaves them at: three corner drags left the view
  below Migleina's top edge and missed Zarbo (top right, 2026-11-16); an island's label sat below
  a three-row sweep (2026-11-12); Migleina is wider than 4 pans (Zarbo at its east end,
  2026-11-15).
- Islands (Snake Bone Island, Astra Island, Remulia) are one label on a continent's map that
  opens a panel of their places (the island list: anothereden.wiki/w/Map). Konium, on Snake Bone
  Island, is on Migleina Continent's map (2026-11-03).

### Panning the World Map (2026-11-28)

- The top bar (era tabs, title) takes about the top 150 px of the 461 px screen (y < 0.33). A
  drag that starts there doesn't pan, and the floating buttons sit at the right (x > 0.9), so
  map drags start inside x 0.04..0.9, y 0.33..0.9 and also end there.
- A fixed sweep of 6 pans x 5 rows doesn't reach far corners (the Snake Bone Island label at
  Migleina Continent's south-east corner was missed): the sweep goes to the top-left corner,
  pans along each row until the view stops moving, steps down, and ends when stepping down no
  longer moves the view.
- One stalled drag is not an edge: it can also have started on a label, also one the text reader
  missed. Two different starts clear of every known label (or three starts) must not move the view
  before it counts as at an edge.
- A search for one label reads the nearest parts first and never a part twice (2026-12-25); only
  `map_places` and the door survey read the whole map from its top-left corner.
- A drag moves the map wherever it starts, so moving a label to the middle doesn't need the drag
  to start on the label (the label itself never moves under the finger).
- Short labels read with a swapped letter: "Izana" is read "lzana" (similarity 0.8, below the
  0.85 match threshold). Letters l, 1 and i, and 0 and o, are treated as the same when matching.

### A label with no travel dialog (2026-11-30)

- Tapping a place's label gives no "travel here?" dialog when the party is already on that map (by hand
  2026-11-29: Specter Palace from Kunlun Mountains and from inside the palace, "Specter Palace - 1F
  Entrance"). A place that isn't a travel point gives none either.
- First app run (2026-11-30, a Specter Palace cat trip): from Kunlun Mountains the Specter Palace label
  gave no dialog (seen once); from elsewhere, from the 1F Entrance and from the palace's own arrival
  point it did give one. The hop went through Hidden Village Itoise (Kunlun Mountains and Miracle Water
  Room gave no dialog during the hop), and the whole trip took 1m 33s. Why Miracle Water Room gave no
  dialog is not confirmed.
- The area map's title can't tell whether the party is at the arrival point: from the palace's 1F
  Entrance the title still names the palace, but the party is not where a fixed route starts.
- So `teleport` always hops when there is no dialog: with the map still open it travels to another
  place (the labels in view, farthest from the target first, three tries, skipping names that match
  the target's map and the map the party is known to be on; else a place known on the same era and
  continent), then runs the trip again. The party's map is remembered from each arrival and each
  area map title read, never read just for this; a stale record only skips one label. One hop per
  trip; a second "no dialog" stops with "no travel dialog for X even after a hop to Y". Costs about
  20 s per hop try, only in this case.
- Phone test after #188 (2026-11-30), observed once, not confirmed: with the party starting in Kunlun
  Mountains after a game restart, `teleport` to Kunlun Mountains gave no dialog, and the hop's first try
  (Specter Palace) gave a dialog and arrived on the first try. A later trip back to Kunlun Mountains
  gave no dialog again and stopped with "no travel dialog for Kunlun Mountains even after a hop to
  Specter Palace" (the one-hop limit). So Kunlun Mountains is probably not a travel point.
  Not yet tested: Specter Palace from Kunlun Mountains with the party's-map skip; the next Specter
  Palace or Kunlun cat clue will test it.

### Field names on the map (2026-12-05)

- Place labels come in two looks: a boxed label (a dark plate with a border) and plain small text
  straight on the map. The plain ones seen with no travel dialog are fields between towns: Kuruchi
  Cove, Talgana Mountain Trail, Kunlun Mountains, Snake Spine Gabaraki, Zero Point. Others drawn
  the same way: Hokishi Forest, Valley of the Ancients, Route 99, Elzion Airport, Wasteland, Nuaru
  Uplands, Rucyana Sands, Charol Plains, Vasu Mountains, Zol Plains, Lake Tiilen, Vermilion Road,
  Karek Swampland, Serena Coast, Snake Neck Igoma, Keruri Highroad, Corinda Plains, Derismo
  Highroad, Inanari Plateau, Stairway to the Ark.
- Not every plain label lacks a dialog: the 2026-12-05 trip check reached Corinda Plains by its
  label. So `known_places.yaml` marks `travel: false` only where the missing dialog was seen.
- Doors and floor exits right by an arrival point often lead to the field next door (Moonlight
  Forest → Nuaru Uplands, Industrial Ruins → Route 99, Funeral Cavern → Talgana Mountain Trail,
  Snake Liver Damaku → Snake Spine Gabaraki).

- Seen 2026-12-06: with the party on Vasu Mountains, `teleport` to Vulga Mountain Road and to
  Ratle stopped with "couldn't find ... on the world map", although both labels were in view when
  the World Map was opened by hand right after (its log read sea region names: Dragon Palace,
  Atlantica, Siren's Village). Looked into 2026-12-06 without the phone: the log means the trip
  never found the continent's Expand entry and fell back to reading the list's other entries. Two
  causes were found in the code and fixed: the Expand tap could fold a list that was open already
  (now tapped again), and the list was never scrolled (now it is, up to twice). Also, a label at the
  top middle of the map counted as "near the buttons" (the era tabs only sit top left), so it was
  dragged down, which fails at the map's edge: only the top-left now counts. Needs a phone check.

### Fixed paths to place labels (2026-12-03)

- Searching a continent for a label (corner first, row by row, OCR at every view) took about 22 s for
  Hidden Village Itoise on Garulea. So each place now keeps a fixed path in `known_places.yaml` (and
  the app's own copy): the pans from the view that Expand → the continent opens on, to the view where
  the label sits, and the spot the label had there.
- Expand → a continent does **not** always open the same view (trails 2026-12-16 to 12-24). With the
  party elsewhere it opens the continent's usual view; with the party already on that era and
  continent the view sits around the party, so a path stored from the usual view misses (Unigan and
  Baruoki on 2026-12-24, 28-42 s of search each). A path is only replayed and learned when the labels
  in view show the usual view.
- So a trip first finds where the view is from the known labels in it (`MapLocate`), and pans
  straight to the place's map spot (`map:` in `known_places.yaml`: the label's position seen from the
  usual view). When the continent in view is already the right one, Expand is left out. After the
  pans it reads the screen again and taps the label. The stored path, then the search, are the
  reported fallbacks. The Another Dungeon door map draws the same places the same way, shifted by a
  constant, so the door finds its view by the same spots (trail 2026-12-24).
- A dungeon label with no World Map spot is learned on the door map: when it is found, the other
  labels in view tell where it sits, and the app keeps that spot for the next visit
  (`known_doors.json` on the phone). Seen working on the phone 2026-12-25. A label of symbols only ("???") is
  never learned and is tapped only where it is written, below the era tabs.
- A door map that shows door labels only (Antiquity Zerberiya, Garulea) is located by the doors' own stored
  spots. Those of Zerberiya and Present and Future Garulea are seeded from the 2026-12-25 `map_doors` run.
- A place label under an era tab can take the tap meant for the tab and offer a trip (Antiquity, "Tower of
  Stars", 2026-12-25). A tab that is open already is not tapped; else the answer is No, the map is moved off
  the tab and the tab is tapped again. On the door map no label has been seen to take a tab's tap.
- The labels of a sweep's edges put one screen of World Map movement at about 1.035 times the
  finger's drag (2026-12-24).
- The path is learned the first time a place is found by search (the pans that moved the view while
  searching), and by `teleport` mode `map_places` for every label it sees clear of the map's buttons.
  An island's places use the path to the island's own label, then the label in its panel.
- A trip with no path, or whose path doesn't reach the label, searches. It says so in the log and in
  the run outcome ("searched the World Map: no fixed path to X yet" / "the fixed path to X didn't reach
  its label"), and learns the path again, so the next trip is direct.
- The phone's learned paths from before 2026-12-24 are not read (they could start from a view around
  the party). Seen on the phone 2026-12-24: the locate-and-pan trips arrive with no
  search (Zarbo, Baruoki, Unigan, Konium, Ratle), and the marker over a selected era tab reads on the World
  Map as on the door map, also with only two known labels in view. Snake Bone Island's label stays by the map's
  right edge (x 0.866) however far the view is panned.

### Short fixed paths (2026-12-14)

- A learned path was the whole search replayed: Izana's was 12 pans (about 22 s) every trip. The
  search's pans overshoot, hit the map's edge and go back and forth.
- Each drag's real shift is now measured from the two screenshots (phase correlation over the map
  area), and the path stored is the fewest drags with the same net movement. A longer stored path is
  measured while it is followed and shortened after a trip that reached the label. The longer path
  stays beside the short one: if the short one misses, the longer one is tried, then the search;
  both are said in the log. A short path that missed once is not tried again for that place.
- Not yet confirmed on the phone: that the measured shift matches the real pan, and that Izana's
  path ends up at 2 to 3 pans.

### Mapping every place (2026-12-23)

- `teleport` mode `map_places` sweeps each era tab's maps (option `map_era` for one tab, `continent` for one
  Expand entry), then opens the entry again and replays the pans to each label. A way is stored only when the
  label shows again after it. An island's panel is opened for the places in it; no other place is tapped.
- Each map is saved on the phone as `known_places.yaml` lines, in the saved list "Map: <era> / <entry>".
- A place marked `unlocked: false` in `known_places.yaml` is not travelled to: the trip stops and says its way
  was never checked. A later `map_places` run that finds it clears the mark on the phone.
- A map with no Expand entry (Hollow on 2026-12-24) is mapped from its top-left corner: the view is dragged
  there first, and its fixed paths start there.
- First run (2026-12-24, about 28 minutes): 129 labels on 9 maps, each with its way replayed, except
  Temporal Surveillance Ship Kairos. Hollow was skipped because OCR reads its tab "OHollow" (the "new" mark
  in front). Snake Bone Island sat by the buttons and was read once only; such a place is now dragged clear.
- Second run the same day: Hollow mapped (14 labels, all checked). Only the Vaporia map shows there, with
  no Expand button. Snake Bone Island is at the south-east edge and can't be dragged clear, so it has no
  stored way. The stored ways are in `known_places.yaml`.
- Places the wiki marks as fast travel, listed on their own, that neither run saw are marked
  `unlocked: false`. They may be locked or missed. Places inside a town or an island are not marked,
  because no panel was checked for them.

## From the wiki: places

Source: anothereden.wiki, page "Map", revision 340562 (last edited 2026-08-12), saved by the user on
2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art. The page has no map positions.

All six tabs are listed: Migleina, "???", Garulea, Zerberiya, Hollow (Time Layer) and Edax Domain
(saved as six files). "Fast travel: yes" means the page marks the
place as reachable from the World Map. A group is a set the page lists together (an island, a town).
Whether a place is unlocked on this account is not on the page.

### Migleina Continent - Present Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Baruoki | - | Chapter 1 | yes | food |
| Nuaru Uplands | - | Chapter 2 | - | enemies |
| Moonlight Forest | - | Chapter 2 | yes | enemies, rest |
| Karek Swampland | - | Chapter 12 | - | enemies |
| Unigan | Unigan | Chapter 12 | yes | food |
| Miglance Labyrinth | Unigan | Two Knights and the Holy Sword Chapter 1 | - | enemies |
| Labyrinth Mirror Room | Unigan | Two Knights and the Holy Sword Chapter 1 | yes | - |
| Royal Theater | Unigan | The Cat Beyond Time and Space 26 | yes | - |
| Miglance Castle | Unigan | Chapter 13 | yes | rift records |
| Forest of Forgetfulness | Unigan | Little Princess' Little Big Adventure Chapter 1 | yes | enemies |
| Atratt Manor Grounds | Unigan | Some Small Power I | yes | - |
| Atratt Manor | Unigan | Some Small Power I | - | enemies, rest |
| Temple | Unigan | Not Accessible | not accessible | - |
| Serena Coast | - | Chapter 14 | - | enemies |
| Rinde | - | Chapter 14 | yes | food |
| Lucniva | - | Symphony Persona 5 Collaboration Chapter 1 | yes | food |
| Puppet Theater | - | Symphony Persona 5 Collaboration Chapter 2 | - | enemies, rift records |
| Mementos | - | Symphony Persona 5 Collaboration Chapter 3 | - | enemies, rift records |
| Mementos: Path of Flowers | - | Bound Wills and the Hollow Puppeteer: Promises, Vows, and Rings | - | enemies, rift records |
| Wulfpack Manor | - | Commander and Sheep | yes | enemies |
| Lonely Castle | - | Crystal of Wisdom and the Secret Castle Chapter 1 | yes | food, enemies, rest |
| Farmlands | - | Crystal of Wisdom and the Secret Castle Chapter 2 | - | enemies |
| Mining Site | - | Crystal of Wisdom and the Secret Castle Chapter 2 | - | enemies |
| Edge of Contradiction | - | Crystal of Wisdom and the Secret Castle Chapter 4 | - | enemies, rest, rift records |
| Zarbo | - | Chapter 21 | yes | food |
| Rucyana Sands | - | Chapter 21 | - | food, enemies |
| Mining Village / Horai | - | The Time Mine and the Dreamers Chapter 1 | yes | food |
| Macky Forest | - | The Time Mine and the Dreamers Chapter 1 | - | enemies |
| Mining Village - Mine 1 | - | The Time Mine and the Dreamers Chapter 1 | - | enemies |
| Mining Village - Mine 2 | - | The Time Mine and the Dreamers Chapter 2 | - | enemies |
| Mining Village - Mine 3 | - | The Time Mine and the Dreamers Chapter 3 | - | enemies |
| Dogma Tower | - | Episode Tower & Witch Chapter 2 | - | enemies, rift records |
| Beast King's Castle | - | Chapter 22 | yes | enemies |
| Beast King's Castle Hidden Road | - | Chapter 30 | - | enemies |
| Chronos' Umbra | - | Chapter 24 | - | enemies, rift records |
| Hero's Graveyard | - | Heroes of Bygone Days and the Engraved Oath | - | enemies, rift records |
| Ancient Battlefield | - | Chapter 27 | yes | enemies |
| Snake Tail Corabel | Snake Bone Island | Chapter 29 | yes | - |
| Snake Spine Gabaraki | Snake Bone Island | Chapter 29 | - | enemies |
| Konium | Snake Bone Island | Chapter 29 | yes | food |
| Konium Bridge | Snake Bone Island | An Ode to Origin: Act 1 Chapter 1 | - | - |
| Snake Liver Damaku | Snake Bone Island | Chapter 31 | yes | enemies |
| Snake Liver Damaku - Swamp | Snake Bone Island | Complex Dream - The Cursed Dragoon | - | enemies |
| Snake Neck Igoma | Snake Bone Island | Chapter 32 | - | enemies |
| Snake Dream | Snake Bone Island | Chapter 32 | yes | enemies |
| Snake Skull Mescita | Snake Bone Island | Chapter 32 | yes | - |
| Ogres Spike | - | Chapter 40 | - | food, enemies, rift records |
| Astra Pier | Astra Island | An Ode to Origin: Act 1 Chapter 1 | - | - |
| Astra Forest | Astra Island | An Ode to Origin: Act 1 Chapter 1 | - | enemies |
| Resttin | Astra Island | An Ode to Origin: Act 1 Chapter 1 | yes | food |
| Astra Mountains | Astra Island | An Ode to Origin: Act 1 Chapter 2 | - | enemies |
| Astral Ruins | Astra Island | An Ode to Origin: Act 1 Chapter 2 | yes | enemies |
| Astrarium | Astra Island | An Ode to Origin: Act 1 Chapter 2 | yes | - |
| The Garden of Despair | Astra Island | An Ode to Origin: Act 1 Post Story | - | - |
| Astra Woodlands | Astra Island | An Ode to Origin: Act 2 - Restore Future Resttin! | - | enemies |
| Dhaat (Present) | Astra Island | An Ode to Origin: Act 3 Chapter 2 | - | - |
| Floating City - Remulia | God Age Remulia | An Ode to Origin: Act 4 Chapter 3 | yes | - |
| Corridor of Time Water | God Age Remulia | An Ode to Origin: Act 4 Chapter 3 | - | enemies, rift records |
| The Planet's Dream | God Age Remulia | An Ode to Origin: Act 4 Chapter 3 | - | enemies, rift records |
| Ark Exterior | God Age Remulia | An Ode to Origin: Act 4 Ark | yes | - |
| Ark Interior | God Age Remulia | An Ode to Origin: Act 4 Ark | yes | enemies |
| Ark (Astrarium) | God Age Remulia | An Ode to Origin: Act 4 Fix the Ark Interior | yes | - |

### Migleina Continent - Another World 303 AD

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| New Beast King's Castle | - | Complex Dream Chapter 1 | yes | - |
| Unigalna | - | Complex Dream Chapter 1 | yes | food |
| Another Karek Swampland | - | Complex Dream Chapter 2 | - | enemies |
| Another Baruoki | - | Complex Dream Chapter 2 | yes | - |
| Another Nuaru Uplands | - | Complex Dream Chapter 2 | - | enemies |
| Another Moonlight Forest | - | Complex Dream Chapter 2 | yes | enemies, rest |
| Another Serena Coast | - | Complex Dream Chapter 2 | - | enemies |
| Another Rinde | - | Complex Dream Chapter 2 | yes | food |
| Underground Fortress | - | Complex Dream Chapter 2 | yes | enemies, rest |
| Dreamslip Tower of Time | - | Complex Dream Chapter 3 | yes | enemies |

### Migleina Continent - Parallel Time Layer Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Parallel Time Layer - Rippling Forest | - | Episode First Knight Chapter 1 | yes | rest |
| Parallel Time Layer - Parallel Unigan | - | Episode First Knight Chapter 1 | yes | food, enemies |
| Parallel Time Layer - Parallel Miglance Castle | - | Episode First Knight Chapter 1 | yes | - |
| Parallel Time Layer - Parallel Serena Coast | - | Episode First Knight Chapter 2 | - | enemies, rift records |
| Parallel Time Layer - The Port City of Rinde | - | Episode First Knight Chapter 2 | yes | - |
| Parallel Time Layer - Uruala | - | Episode First Knight Chapter 2 | yes | food |
| Parallel Time Layer - Burning Beast King's Castle | - | Episode First Knight Chapter 3 | yes | enemies, rift records |
| Deliverance Sword | - | Episode First Knight Chapter 3 | - | enemies, rift records |

### Migleina Continent - Antiquity Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Zol Plains | - | Chapter 6 | - | enemies |
| Ratle | - | Chapter 6 | yes | food |
| Vasu Mountains | - | Chapter 6 | - | enemies |
| Nadara Volcano | - | Chapter 6 | yes | enemies |
| Lake Tiilen | - | Chapter 7 | - | enemies |
| Acteul | - | Chapter 7 | yes | food |
| Derismo Highroad | - | Chapter 8 | - | enemies |
| Palsifal Palace | - | Chapter 8 | yes | food |
| Man-eating Marsh | - | Chapter 9 | yes | enemies |
| Man-eating Marsh - Mire | - | Memories of Another Sky Finale | - | enemies |
| Keruri Highroad | - | Chapter 10 | - | enemies |
| Tower of Time | - | Chapter 10 | yes | enemies |
| Kira Beach | - | Episode Ocean Palace Chapter 1 | yes | - |
| Dragon Palace | - | Episode Ocean Palace Chapter 1 | yes | food, enemies |
| Arcadia Base Camp | - | The Cliffs of Wyrmrest - Wryz Saga I Chapter 1 | yes | food |
| Flameclaw Valley | - | The Cliffs of Wyrmrest - Wryz Saga I Chapter 1 | - | enemies |
| Vanward Camp | - | The Cliffs of Wyrmrest - Wryz Saga I Chapter 1 | yes | rest |
| Windfang Plains | - | The Cliffs of Wyrmrest - Wryz Saga I Chapter 2 | - | enemies |
| Aquatail Wilds | - | The Cliffs of Wyrmrest - Wryz Saga I Chapter 2 | - | enemies |
| Terrawing Plateau | - | The Cliffs of Wyrmrest - Wryz Saga I Chapter 2 | - | enemies |
| The Godspike | - | The Cliffs of Wyrmrest - Wryz Saga I Chapter 2 | - | enemies |
| Primeval Forest | - | The Wings of Destiny - Wryz Saga II Chapter 1 | - | enemies |
| Memhelba | - | The Wings of Destiny - Wryz Saga II Chapter 1 | yes | food |
| Forbidden Cave | - | The Wings of Destiny - Wryz Saga II Chapter 1 | yes | enemies |
| Cea Reef Caves | - | Symphony Tails of Time and the Brave Four Chapter 3 | yes | enemies |
| Vulga Mountain Road | - | Symphony Tails of Time and the Brave Four Chapter 3 | yes | enemies |
| Citadel of Time | - | Symphony Tails of Time and the Brave Four Chapter 3 | - | enemies, rift records |
| Citadel of Time Ruin | - | Symphony Tails of Time and the Brave Four Chapter 3 | yes | enemies |
| Asclepia Temple | - | Crown of the Pale Dawn Chapter 1 | yes | enemies |
| Consuming Tree | - | Crown of the Pale Dawn Chapter 3 | yes | enemies, rift records |
| Paupers' Cave | - | The Sickness Wealth Brings I | yes | food |
| Saltore Mines | - | The Sickness Wealth Brings I | yes | enemies |
| Aperture | - | Crystal of Wisdom and the Secret Castle Chapter 3 | yes | - |
| Amatias Arena | - | The Ghosts of Hope Chapter 3 | yes | - |
| Amatias | - | The Ghosts of Hope Chapter 3 | yes | food |
| Palaestra | - | The Ghosts of Hope Chapter 3 | yes | enemies |
| Palaestra - Wilds | - | The Ghosts of Hope Chapter 3 | yes | rest |
| Palaestra - Restricted Area | - | The Scars Mark the Fighter | - | enemies |
| Mountain Cave | - | Aisha 's Character Quest 2 | - | enemies |
| Corinda Plains | - | Chapter 21 | - | enemies |
| Tower of Stars | - | Chapter 21 | yes | enemies |
| Sarupa | - | Chapter 21 | yes | food |
| Charol Plains | - | Chapter 21 | - | enemies |
| Vega Forest | - | Episode Tower & Witch Chapter 3 | yes | enemies |
| Dimensional Vortex | - | Chapter 23 | - | enemies, rest, rift records |
| Purgatory | - | Chapter 34 | yes | food |
| Lotus Pond of Nirvana | - | Scythe of Rebirth and the Crimson Flower | yes | enemies |
| Dragon's Spine | - | The Mists of Myth - Wryz Saga III Chapter 1 | - | enemies, rift records |
| Dragon's Spine Ruins | - | The Mists of Myth - Wryz Saga III Chapter 1 | yes | - |
| Dark Vortex | - | The Mists of Myth - Wryz Saga III Chapter 2 | yes | - |
| Darkrealm - Deadtree Path | - | The Mists of Myth - Wryz Saga III Chapter 2 | - | enemies |
| Darkrealm - Deadtree Cliffs | - | The Mists of Myth - Wryz Saga III Chapter 2 | - | enemies |
| Nopaew Village | - | The Mists of Myth - Wryz Saga III Chapter 2 | yes | enemies |
| Darkwing Village | - | The Mists of Myth - Wryz Saga III Chapter 2 | yes | food, enemies |
| Darkrealm - Dark Wings | - | The Mists of Myth - Wryz Saga III Chapter 3 | - | enemies |
| Nameless Gorge | - | The Mists of Myth - Wryz Saga III Chapter 3 | - | enemies |
| Darkrealm - Treeline | - | The Mists of Myth - Wryz Saga III Chapter 3 | - | enemies |
| Darkrealm - Triad Forest | - | The Mists of Myth - Wryz Saga III Chapter 3 | - | enemies |
| Darkrealm - Dragon's Way | - | The Mists of Myth - Wryz Saga III Chapter 3 | - | enemies |
| Wyrmking's Domain | - | The Mists of Myth - Wryz Saga III Chapter 3 | yes | rest, rift records |
| Dragon Summoner Village | - | The Saga of the Saga | - | - |
| Dragon Palace: Inner Sea | - | The 3000 Realm Ark and the Sea Abyss Chapter 1 | - | enemies |
| Siren's Village Inner Sea | - | The 3000 Realm Ark and the Sea Abyss Chapter 1 | - | enemies |
| Siren's Village | - | The 3000 Realm Ark and the Sea Abyss Chapter 1 | yes | food |
| Atlantica: Inner Sea | - | The 3000 Realm Ark and the Sea Abyss Chapter 1 | - | enemies |
| 1000 Year Ark | - | The 3000 Realm Ark and the Sea Abyss Chapter 1 & Levia's Character Quest 2 | yes | enemies |
| Deep-sea | - | The 3000 Realm Ark and the Sea Abyss Chapter 3 | yes | enemies |
| Stormy Sea | - | The 3000 Realm Ark and the Sea Abyss Chapter 4 | - | enemies, rift records |
| Astrarium (Antiquity) | Remulia Island | An Ode to Origin: Act 3 Chapter 1 | yes | - |
| The Golden City - Remulia | Remulia Island | An Ode to Origin: Act 3 Chapter 1 | yes | food |
| Treasury | Remulia Island | An Ode to Origin: Act 3 Chapter 1 | yes | - |
| Remulia Cavern | Remulia Island | An Ode to Origin: Act 3 Chapter 1 | yes | enemies |
| Garden of Longing for Eternal Stasis | Remulia Island | An Ode to Origin: Act 3 Chapter 1 | yes | enemies |
| Dhaat | Remulia Island | An Ode to Origin: Act 3 Chapter 2 | yes | enemies |
| Dhaat of the Past | Remulia Island | An Ode to Origin: Act 4 Chapter 1 | yes | enemies |

### Migleina Continent - Future Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Elzion Airport | - | Chapter 4 | - | enemies, rest |
| Elzion | Elzion | Chapter 4 | yes | food |
| Babel Space Elevator | Elzion | Chapter 15 | - | - |
| Brayk Town | Elzion | Where Light Does Not Fall | yes | food |
| Cargo Port | Elzion | Dressed in Fame I | - | - |
| Cargo Station | Elzion | IDA School Part 1 Chapter 1 | - | - |
| Darkest Noah / White Ark | Elzion | The King of Fighters Chapter 1 | yes | food |
| Darkest Noah (Past) | Elzion | The King of Fighters Chapter 2 | - | enemies, rest, rift records |
| Delta District | Elzion | Not Accessible | not accessible | - |
| Gamma District | Elzion | Chapter 4 | yes | food |
| Gamma District - Minette Belle Outlet | Elzion | Chapter 26 | - | - |
| Graveyard | Elzion | Jewel in Shade | - | - |
| Epsilon District | Elzion | Not Accessible | not accessible | - |
| KMS Headquarters | Elzion | Not Accessible | not accessible | - |
| Iota District | Elzion | Episode Lost Tome Chapter 1 | yes | food |
| Lambda District | Elzion | Not Accessible | not accessible | - |
| La Vie En Rose | Elzion | The Apex of Logic and Cardinal Scales Chapter 1 | - | food |
| Lost Sector | Elzion | Where Light Does Not Fall | yes | enemies |
| Sigma District | Elzion | Dressed in Fame I | yes | - |
| Sebastia's Lab | Elzion | Chapter 25 | yes | - |
| Sigma Tower | Elzion | Dressed in Fame I | - | enemies |
| Theta District | Elzion | Chapter 4 | - | - |
| The Administrator's Office | Elzion | Chapter 14 | - | - |
| Route 99 | - | Chapter 4 | - | enemies |
| Industrial Ruins | - | Chapter 4 | yes | enemies, rest |
| Industrial Ruins - Area Q | - | Episode Azure Rebel Chapter 2 | - | enemies |
| Fraxinus Labs | - | Crown of the Pale Dawn Chapter 2 | yes | enemies |
| Aenard's Hideout | - | Memories of Another Sky Chapter 2 | yes | - |
| Triglav Outpost | - | The Ghosts of Hope Chapter 2 | yes | food |
| Volos Research Institute | - | The Ghosts of Hope Chapter 2 | yes | enemies |
| Xeno-Domain | - | Chapter 15 | yes | enemies |
| Corridor of Time Layers | - | Chapter 17 | - | enemies, rift records |
| Last Island | - | Chapter 20 | yes | food, enemies |
| Last Island - Starview Shore | - | Complex Dream - The Planet Eater | - | - |
| Laula Dome | - | Chapter 20 | yes | food |
| Laula Dome - Airport | - | An Ode to Origin: Act 2 Chapter 1 | - | - |
| The Riftbreaker | - | Chapter 20 | yes | food, rift records |
| Garden Island | - | Foreign Skies and the Ship to Freedom Chapter 1 | yes | - |
| Hanging Garden | - | Foreign Skies and the Ship to Freedom Chapter 1 | - | enemies |
| Nilva | - | Chapter 21 | yes | food |
| Spurr-ace Colony | - | Dance the Paw-Rondo! | - | - |
| Macminal Museum | - | Chapter 37 | yes | enemies |
| Haunted Chateau | - | Chapter 38 | yes | enemies |
| Toto Dreamland | - | Chapter 38 | yes | enemies |
| Toto Dream Ocean | - | The Apex of Logic and Cardinal Scales Chapter 5 | - | enemies |
| Frontier Dome | - | Not Accessible | not accessible | - |
| KMS City | - | The Apex of Logic and Cardinal Scales Chapter 3 | yes | food |
| KMS City - Central Tower | - | The Apex of Logic and Cardinal Scales Chapter 3 | - | enemies |
| Former KMS HQ | - | Episode Azure Rebel Chapter 2 | yes | enemies |
| Tree of Eternity | - | Episode Azure Rebel Chapter 4 | yes | rest |
| Sapient Complex: Midnight | - | The Apex of Logic and Cardinal Scales Chapter 4 | - | enemies, rift records |
| Sapient Complex: Twilight | - | The Apex of Logic and Cardinal Scales Chapter 5 | - | enemies, rift records |
| Past Xeno-Domain | - | A Paradise of Imperfections Chapter 1 | - | enemies, rift records |
| Proto Eden | - | A Paradise of Imperfections Chapter 3 | - | enemies, rift records |
| Aura Resort | Aura Plate | An Ode to Origin: Act 2 Chapter 1 | yes | food |
| Aura Resort - Airport | Aura Plate | An Ode to Origin: Act 2 Chapter 1 | - | - |
| Aura Resort - Luminous Beach | Aura Plate | An Ode to Origin: Act 2 Chapter 1 | yes | food |
| Aura Resort - Astra Beach | Aura Plate | Fix up the Resort Interiors & Fix up the Café Space | - | - |
| Ruins Sector | Aura Plate | An Ode to Origin: Act 2 Chapter 1 | - | - |
| Remulia Ruins | Aura Plate | An Ode to Origin: Act 2 Chapter 1 | yes | enemies |
| Astrarium (Future) | Aura Plate | An Ode to Origin: Act 2 Chapter 1 | yes | - |
| Development Site | Aura Plate | An Ode to Origin: Act 2 Restore Future Resttin! | - | enemies |
| Resttin Ruins / Astra Monument / Astra Heritage Site | Aura Plate | An Ode to Origin: Act 2 Restore Future Resttin! | yes | food |
| Iscariot | - | The Apex of Logic and Cardinal Scales Chapter 7 | yes | enemies |

### Migleina Continent - Future (IDA School) Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Airtube Station | - | Episode IDA School 1 Chapter 1 | - | - |
| IDA School - H Block | - | Episode IDA School 1 Chapter 1 | yes | food |
| IDA School - H Block Sky Terrace | - | Episode IDA School 1 Chapter 2 | - | - |
| IDEA Operation Room | - | Episode IDA School 1 Chapter 3 | - | - |
| Saki's Dream World | - | Episode IDA School 1 Chapter 3 | - | enemies, dream record |
| IDA City | - | Episode IDA School 2 Chapter 1 | yes | - |
| IDA City - City Entrance | - | Episode IDA School 2 Chapter 1 | yes | - |
| IDA City - Garden of IDA | - | Episode IDA School 2 Chapter 1 | - | - |
| IDA City - Medical Realm | - | Episode IDA School 2 Chapter 1 | - | - |
| Clock Tower | - | Episode IDA School 2 Chapter 1 | - | - |
| Elzion Medical University Hospital | - | Episode IDA School 2 Chapter 2 | yes | food |
| Mayu's Dream World | - | Episode IDA School 2 Chapter 2 | - | food, enemies, dream record |
| Port Lezona | - | Episode IDA School 3 Chapter 1 | yes | - |
| Dormitory - Aldo's Room | - | Episode IDA School 3 Chapter 2 | yes | - |
| Hismena's Dream World | - | Episode IDA School 3 Chapter 4 | - | enemies, dream record |
| IDA School - L Block | - | The Apex of Logic and Cardinal Scales Chapter 2 | yes | rift records |
| IDA School - L Block Sky Park | - | The Apex of Logic and Cardinal Scales Chapter 2 | - | - |
| IDA School - M Block | - | Not Accessible | not accessible | - |
| City West | - | Not Accessible | not accessible | - |
| Aqua Hills | - | Not Accessible | not accessible | - |

### Gaia (FFIX) - Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Alexandria Castle Town | - | Memories of Another Sky Prologue | yes | rest |
| Prima Vista | - | Memories of Another Sky Prologue | yes | - |
| Misty Plains | - | Memories of Another Sky Chapter 1 | - | enemies, rest |
| Ice Cavern | - | Memories of Another Sky Chapter 1 | - | enemies, rest |
| Gaia | - | Memories of Another Sky Chapter 1 | - | - |
| Dali | - | Memories of Another Sky Chapter 1 | yes | rest |
| Dali Underground | - | Memories of Another Sky Chapter 1 | - | - |
| Cargo Ship | - | Memories of Another Sky Chapter 1 | not accessible | - |
| Lindblum Grand Castle | - | Memories of Another Sky Chapter 2 | yes | rest |
| Chocobo's Forest | - | Memories of Another Sky Chapter 2 | yes | - |
| Chocobo's Lagoon | - | Progression in Chocobo Hot & Cold | yes | - |
| Black Mage Village | - | Memories of Another Sky Chapter 3 | yes | rest |
| Path to the Great Tree | - | Memories of Another Sky Chapter 3 | - | - |
| Iifa Tree | - | Memories of Another Sky Chapter 3 | yes | enemies |
| Riftbreaker Ark | - | Memories of Another Sky Chapter 4 | yes | enemies |
| Hanging Garden (Gaia) | - | Progression in Chocobo Hot & Cold & 1 Dead Pepper | yes | - |

### Illusion World - ???

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Spacetime Rift | - | Chapter 11 | yes | food |
| Another Spacetime Rift | - | Complex Dream New Game+ Chapter 2 | - | - |
| Journey's Outset | - | Octolight Conductors: The Prisoner's Odyssey Chapter 1 | yes | - |
| Journey's End | - | Octolight Conductors: The Prisoner's Odyssey Chapter 3 | - | enemies |
| Myrical Manor | - | Myrical Manor Hero of the Hidden Blade | - | - |
| Temporal Surveillance Ship Kairos | - | The Ghosts of Hope Prologue | yes | - |
| Arat: Maze Village | - | Wanderer in the Vortex Prologue | yes | food |
| Cat's Saucer | - | Chapter 25 | - | - |
| Nopaew Emporium | - | Chapter 25 | yes | - |
| Manifestation Chamber | - | Chapter 25 | yes | - |
| Dhaat of the End | - | An Ode to Origin: Act 4 Chapter 2 | - | enemies, rift records |

### Kairos Only Access - ???

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Wall Exterior | Present Migleina (~0 AD) | The Ghosts of Hope Chapter 1 | - | enemies |
| Wall Exterior - Forest | Present Migleina (~0 AD) | The Ghosts of Hope Chapter 1 & Conquest Campaign | - | enemies |
| Wall Exterior - Cave | Present Migleina (~0 AD) | The Ghosts of Hope Chapter 1 & Conquest Campaign | - | enemies |
| Holy Order of Lancel Base | Present Migleina (~0 AD) | The Ghosts of Hope Chapter 1 | yes | food |
| Holy Order of Lancel Base - Abbey | Present Migleina (~0 AD) | The Ghosts of Hope Chapter 1 | yes | - |
| Holy Order of Lancel Base - Barracks | Present Migleina (~0 AD) | The Ghosts of Hope Chapter 1 | yes | - |
| Eastern Settlement | Present Migleina (~0 AD) | The Ghosts of Hope Chapter 1 & Conquest Campaign | yes | - |
| Beast Fortress | Present Migleina (~0 AD) | The Ghosts of Hope Chapter 1 & Conquest Campaign | yes | enemies |
| Triglav Outpost | Future Migleina (1100 AD) | The Ghosts of Hope Chapter 2 | yes | food |
| Volos Research Institute | Future Migleina (1100 AD) | The Ghosts of Hope Chapter 2 | yes | enemies |
| Amatias Arena | Antiquity Migleina (~20000 BC) | The Ghosts of Hope Chapter 3 | yes | - |
| Amatias | Antiquity Migleina (~20000 BC) | The Ghosts of Hope Chapter 3 | yes | food |
| Palaestra | Antiquity Migleina (~20000 BC) | The Ghosts of Hope Chapter 3 | yes | enemies |
| Palaestra - Wilds | Antiquity Migleina (~20000 BC) | The Ghosts of Hope Chapter 3 | yes | rest |
| Palaestra - Restricted Area | Antiquity Migleina (~20000 BC) | The Scars Mark the Fighter | - | enemies |

### White Night Time Layer & Connected Areas - Multiple Time Periods

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Arat: Maze Village | ??? | Wanderer in the Vortex Prologue | yes | food |
| Dimensional Vortex Depths | ??? | Wanderer in the Binding Night Chapter 1 | - | enemies, rift records |
| Warped Cochlea | ??? | Wanderer in the Binding Night Chapter 1 | - | enemies, rift records |
| Cochlea Castle Town | Antiquity Cochlea (~?? BC) | Wanderer in the Binding Night Chapter 1 | - | food |
| Cochlea Kingdom | Antiquity Cochlea (~?? BC) | Wanderer in the Binding Night Chapter 1 | yes | - |
| The Sanctuary | Antiquity Cochlea (~?? BC) | Wanderer in the Binding Night Chapter 2 | - | enemies, rift records |
| White Night Cocoon | Antiquity Cochlea (~?? BC) | Wanderer in the Binding Night Chapter 3 | - | enemies, rift records |
| The Tower Argentauri | Antiquity Migleina (~20020 BC) | Wanderer in the Vortex Chapter 2 | yes | food |
| Disposal Sector | Antiquity Migleina (~20020 BC) | Wanderer in the Vortex Chapter 2 | - | enemies |
| Thundering Fortress | Ogre Wars (~3000 BC) | Wanderer in the Vortex Chapter 1 | yes | food, enemies, rift records |
| Isle of Gospel - Forest of Whispers | Isle of Gospel (??) | Wanderer in the Vortex Chapter 5 | yes | enemies |
| Isle of Gospel - Clock Tower | Isle of Gospel (??) | Wanderer in the Vortex Chapter 5 | yes | rest |
| Cradle Tower | Present Garulea (297 AD) | Wanderer in the Vortex Chapter 4 | - | enemies |
| Ashihara | Present Garulea (297 AD) | Wanderer in the Vortex Chapter 4 | yes | food |
| Mercy Keep | Present Garulea (297 AD) | Wanderer in the Vortex Chapter 4 | - | enemies |
| Parallel Time Layer - Inanari Plateau | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 1 | - | enemies |
| Parallel Time Layer - Inanari Plateau Underground | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 1 | yes | enemies |
| Yaksha Temple | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 1 | yes | - |
| Parallel Time Layer - Cat Shrine | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 1 | yes | - |
| Parallel Time Layer - Cat Shrine Main Building | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 4 | - | food |
| Parallel Time Layer - Cat Shrine Underground | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 4 | - | enemies |
| Parallel Time Layer - Vermilion Road | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 2 | - | food, enemies |
| Kogane Village | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 2 | yes | food |
| Yagara Grove | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 2 | - | enemies |
| Parallel Time Layer - Nagsham | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 3 | yes | food |
| Parallel Time Layer - Kurosagi Castle | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 3 | - | enemies, rest, rift records |
| Parallel Time Layer - Izana | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 3 | yes | food |
| Garden of Petals | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 6 | yes | - |
| Garden of Petals - Inner Area | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 6 | - | enemies |
| Mt. Kamukura | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 4 | yes | enemies |
| Kamukura Peak | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 4 | yes | - |
| Parallel Time Layer - Kunlun Mountains | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 5 | yes | enemies |
| Parallel Time Layer - Specter Palace | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 5 | yes | enemies |
| Parallel Time Layer - Hidden Village Itoise | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 5 | yes | food |
| Glacial Wharf | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 6 | - | enemies |
| Specter Tower | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 6 | yes | enemies |
| Parallel Time Layer - Mahora Lake | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 7 | - | enemies, rift records |
| Meigoku | Present Garulea (302 AD) | Shadow of Sin and Steel Chapter 7 | - | enemies, rift records |
| Rebel Base | Present Garulea (302 AD) | Beneath the Twilight Blooms | - | - |
| Uya | Present Garulea (302 AD) | NA | not accessible | - |
| Yatogami Village | Present Garulea (302 AD) | NA | not accessible | - |
| Kelkale Palace | Future (1000 AD) | Wanderer in the Vortex Chapter 3 | yes | food |
| Unclean Lands | Future (1000 AD) | Wanderer in the Vortex Chapter 3 | - | enemies |
| Tower of Selection | Future (1000 AD) | Wanderer in the Vortex Chapter 3 | - | enemies |
| Dust City | Future (~1100 AD) | Wanderer in the Vortex Chapter 6 | yes | food, enemies |

### Looping Time Layer - ???

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Time Laboratory | - | Edge of the Vortex | - | rift records |

### Underworld - ???

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Zero Point | - | Chapter 78 | - | enemies |
| Nazrik, the City of Shadows | - | Chapter 78 | yes | food, enemies |
| Dimensional Cathedral | - | Chapter 79 | yes | enemies |
| Stairway to the Ark | - | Chapter 80 | - | enemies |
| Ark of the Underworld | - | Chapter 80 | yes | enemies |

### Garulea Continent - Present Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Izana | - | Chapter 48 | yes | food |
| Inanari Plateau | - | Chapter 48 | - | food, enemies |
| Cat Shrine | - | Chapter 48 | yes | - |
| Cat Shrine Main Building | - | Chapter 81 | - | food |
| Cat Shrine Underground | - | Chapter 81 | - | - |
| Temple Ruins | - | Chapter 49 | yes | enemies |
| Kurosagi Castle | - | Chapter 50 | yes | rest, rift records |
| Vermilion Road | - | Chapter 48 | - | food, enemies |
| Nagsham | - | Chapter 51 | yes | food |
| Kunlun Mountains | - | Chapter 52 | - | enemies |
| Kunlun Mountains (Hidden Path) | - | Chapter 69 | - | enemies |
| Specter Palace | - | Chapter 52 | yes | enemies |
| Wicked Meadow | - | Chapter 53 | - | enemies |
| Ikarga | - | Chapter 53 | yes | food |
| Mahora Lake | - | Chapter 54 | - | enemies |
| Amato Island | - | Not Accessible | not accessible | - |
| Chapel of the Goddess of Time | - | Chapter 54 | not accessible | - |
| Jiraiya Fortress | - | Chapter 55 | yes | enemies |
| Hidden Village Itoise | - | Chapter 70 | yes | food |
| Demon Sea Caverns | - | Chapter 71 | - | enemies |
| Specter Citadel | - | Chapter 71 | yes | enemies |
| Land of Ro: Dungeon Ruins | - | Chapter 72 | yes | enemies, rest |
| Light's Fading | - | Chapter 81 | yes | enemies, rest |
| Mark of Man's Tomb | - | Chapter 82 | - | enemies, rift records |
| Mark of Beast's Tomb | - | Chapter 82 | - | enemies, rift records |
| Mark of God's Tomb | - | Chapter 83 | - | enemies, rift records |

### Garulea Continent - Antiquity Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Hokishi Forest | - | Chapter 57 | - | enemies |
| Gadaro | - | Chapter 57 | yes | food |
| Talgana Mountain Trail | - | Chapter 57 | - | enemies |
| Dragon God's Swamp | - | Chapter 57 | yes | enemies |
| Iwato Island | - | Not Accessible | not accessible | - |
| Zami | - | Chapter 58 | yes | food |
| Sea Grotto | - | Chapter 58 | yes | enemies |
| Funeral Cavern | - | Chapter 58 | yes | enemies |
| Kuruchi Cove | - | Chapter 59 | - | enemies |
| Ship Graveyard | - | Chapter 59 | yes | enemies |
| Valley of the Ancients | - | Chapter 76 | - | enemies |
| Pador, Grove of the Ancients | - | Chapter 77 | yes | food |
| Demon Den | - | Chapter 77 | yes | enemies |

### Garulea Continent - Future Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Wasteland | - | Chapter 60 | - | enemies |
| Angal Settlement | - | Chapter 60 | yes | food |
| Cat Shrine Remnants | - | Chapter 60 | yes | - |
| Contaminated Pit | - | Chapter 60 | yes | enemies |
| Sky Fortress Eeza | - | Chapter 61 | yes | food |
| Prison Ship Gulfagin | - | Chapter 62 | yes | enemies |
| KMS Eastern Division | - | Chapter 64 | yes | enemies |
| KMS East - Underground | - | A Paradise of Imperfections Chapter 2 | yes | enemies |
| Satellite Stadium | - | Chapter 74 | yes | food, enemies, rift records |
| Satellite Stadium Staff Hallway | - | The Apex of Logic and Cardinal Scales Chapter 6 | - | enemies, rift records |
| Wasteland Channel | - | The Apex of Logic and Cardinal Scales Chapter 6 | - | enemies |

### Zerberiya Continent - Antiquity Locations

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Lightning Haven | - | Song of Sword and Wings of Lost Paradise Chapter 2 | yes | food |
| Barbera Untrodden Region | - | Song of Sword and Wings of Lost Paradise Chapter 2 | - | enemies |
| Davola Underground Caverns | - | Song of Sword and Wings of Lost Paradise Chapter 3 | yes | enemies |
| Winged People's Village | - | Song of Sword and Wings of Lost Paradise Chapter 3 | yes | food |
| Chasselas Crystal Region | - | Song of Sword and Wings of Lost Paradise Chapter 4 | - | food, enemies |
| Merlot Ward | - | Song of Sword and Wings of Lost Paradise Chapter 5 | yes | food |
| Future Merlot Ward | - | Sword In Heart | - | - |
| Gewuerz Church HQ | - | Song of Sword and Wings of Lost Paradise Chapter 6 | yes | food |
| Crystalline Tower | - | Song of Sword and Wings of Lost Paradise Chapter 6 | yes | enemies |
| Uncharted Region Verdot | - | Song of Sword and Wings of Lost Paradise Chapter 7 | - | enemies, rift records |
| Atlantica | - | Song of Sword and Wings of Lost Paradise Chapter 7 | yes | food |
| Spirit Sanctuary | - | Song of Sword and Wings of Lost Paradise Chapter 8 | yes | enemies |
| Lunar Ghost City | - | Song of Sword and Wings of Lost Paradise Chapter 9 | yes | food, enemies |
| Schnaud Castle | - | Song of Sword and Wings of Lost Paradise Chapter 10 | yes | enemies |
| Port Arinto | - | Song of Sword and Wings of Lost Paradise Chapter 10 | yes | - |

### Metallanica - Vaporia Continent - (Hollow Time Layer) 300 AD

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Moonsteel Forest | - | Chapter 86 | - | enemies |
| Bolton | - | Chapter 86 | yes | food |
| Lightspark Hollow | - | Chapter 86 | yes | enemies |
| Omegapolis Underbelly | - | Chapter 87 | yes | food |
| Mt. Weissel | - | Chapter 87 | - | enemies |
| Spark Forge | - | Chapter 87 | yes | enemies |
| Lashval | - | Chapter 88 | yes | food |
| Stone Shore | - | Chapter 89 | - | enemies |
| Aquatic Fantasia | - | Chapter 89 | yes | enemies |
| Vande Ocean | - | Chapter 89 | - | enemies |
| Dierkuul Island | - | Chapter 89 | yes | enemies |
| Dierkuul Island - Factory Tower | - | Chapter 89 & Defeat ViceChief Brigan | - | enemies |
| Blistering Isle Gazarak | - | Chapter 89 | yes | enemies |
| Flotsam Isle | - | Chapter 89 | yes | enemies |
| Hamoul Island | - | Chapter 89 | yes | - |
| Laranssa Plains | - | Chapter 89 | - | enemies |
| Lernica | - | Chapter 89 | yes | - |
| The Luffanna | - | Chapter 89 & Map to the Luffanna | yes | - |
| Seafloor Cave | - | Chapter 89 & Exploration of Vaporia | yes | enemies |
| Ghost Ship | - | Chapter 89 & Exploration of Vaporia | yes | enemies |
| Mineral Bay | - | Chapter 89 | yes | - |
| Rulezzo Peninsula | - | Chapter 89 & Exploration of Vaporia | - | - |
| Rulezzo Underground | - | Chapter 89 & Exploration of Vaporia | yes | enemies |
| Strissal Highlands | - | Chapter 89 & Exploration of Vaporia | - | enemies |
| Fileria | - | Chapter 89 & Exploration of Vaporia | yes | food |
| Barkhelm | - | Chapter 89 & Exploration of Vaporia | yes | enemies |
| Leval Ruins | - | Chapter 89 & Leval Ruins | yes | enemies |
| Waning Forest | - | Chapter 89 | yes | enemies |
| Shore Runner | - | Chapter 90 | - | enemies, rest, rift records |
| Omegapolis Midlayer | - | Chapter 91 | yes | food |
| Erythule | - | Iron Pride And Determination | yes | food |
| Omegapolis Topside | - | Chapter 92 | yes | - |
| Rust Town | - | Chapter 92 | - | enemies |
| Tree of Time | - | Chapter 92 | yes | enemies |

### Platonos - Miu World - (Hollow Time Layer) 20,000 BC

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Entrana | - | Chapter 96 | yes | food |
| Arkiris Plains | - | Chapter 97 | - | enemies |
| Sakoritas Ruins | - | Chapter 97 | yes | enemies |
| Pinovana Jungle | - | Chapter 98 | - | enemies |
| Torlutan | - | Chapter 98 | yes | food |
| Labyrinth of Thanatos | - | Chapter 99 | yes | - |
| Ipusian Ocean | - | Chapter 100 | - | enemies |
| Liriam Wastes | - | Chapter 100 | - | enemies |
| Yanatu | - | Chapter 100 | yes | food |
| Chronos Empire Excavation Site | - | Chapter 100 | yes | enemies |
| Padess Forest | - | Chapter 100 | yes | - |
| Nephila Island | - | Chapter 100 | yes | - |
| The Lovis Desert | - | Chapter 100 | yes | enemies |
| Egarim | - | Chapter 100 | yes | food |
| Akrena Rocklands | - | Chapter 100 | yes | enemies |
| Nelt Grotto | - | Chapter 100 | yes | food |
| Volkiah Tunnels | - | Chapter 100 & Own Handheld Dynamo | yes | enemies |
| Lake Aquantis | - | Chapter 100 | yes | enemies |
| Norce Wetlands | - | Chapter 100 | - | enemies |
| Gelado Ice Fields | - | Chapter 100 & Own Thermic Heat Coat | yes | enemies |
| Abominus | - | Chapter 100 | yes | enemies, rest |
| Turialba | - | Chapter 101 | yes | enemies |
| Gardens of Bliss | - | Chapter 102 | - | enemies |
| Izolpha | - | Chapter 102 | yes | food |
| The Blood Ring | - | Chapter 104 | yes | enemies |
| Shrine of the Sealed Blade | - | Chapter 100 & Treasure Hunting | yes | - |
| Crimson Crater γ | - | Chapter 104 & Red Meteors | yes | - |
| Crimson Crater α | - | Chapter 104 & Red Meteors | yes | - |
| Crimson Crater β | - | Chapter 104 & Red Meteors | yes | - |
| Crimson Crater ε | - | Chapter 104 & Red Meteors | yes | - |
| Crimson Crater δ | - | Chapter 104 & Red Meteors | yes | - |

### Refleque - Crystal Age - (Hollow Time Layer) 1100 AD

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Crystal Capital Jasmond | - | Chapter 105 | yes | food |
| Jasmond Alba District | - | Chapter 105 | - | - |
| Jasmond Sulata District | - | Chapter 105 | yes | food |
| Jasmond Chloris District | - | Chapter 105 & Tome of Illusia | - | - |
| Parmonia Meadows | - | Chapter 106 | - | enemies |
| The Glass Mausoleum | - | Chapter 107 | yes | enemies |
| Emur | - | Chapter 108 | yes | food |
| The Folkian Wildlands | - | Chapter 108 | - | enemies |
| Kirdis Forest | - | Chapter 108 | - | enemies |
| Planie Island | - | Chapter 108 | yes | - |
| Illusialand | - | Chapter 109 | yes | enemies |
| Deep Vande | - | Chapter 109 | - | - |
| Barkhelm Ruins | - | Chapter 109 | yes | enemies |
| Boiling Caves of Gazarak | - | Chapter 109 & Tome of Unseal Quest | yes | enemies |
| Dierkuul Depths | - | Chapter 109 | yes | enemies |
| Magifactory Tower | - | Chapter 112 & Tome of Omnikinesis Quest | - | enemies |
| Future Fileria | - | Chapter 109 | yes | food |
| Laranssa Seabed | - | Chapter 109 | yes | enemies |
| Lashval Ruins | - | Chapter 109 | yes | - |
| Subnautic Fantasia | - | Chapter 109 | yes | enemies |
| Wreckage Reef | - | Chapter 109 | yes | - |
| The Prison of Calamity | - | Chapter 109 | - | - |
| Shoal Runner | - | Chapter 111 | yes | enemies, rest |
| Omegapolis Ruins Midlayer | - | Chapter 111 | yes | - |
| Tower of Wisdom | - | Chapter 111 | yes | rest |
| Effusia | - | Chapter 112 | - | - |
| Hamoul Woodlands | - | Chapter 112 | yes | - |
| Ritnem | - | Chapter 112 | yes | - |
| Southern Krete | - | Chapter 112 | - | enemies |
| Eternook | - | Chapter 112 | yes | food |
| Northern Krete | - | Chapter 112 & Tome of Magikinesis | - | enemies |
| Future Erythule | - | Chapter 112 & Iron Pride And Determination | yes | - |
| Ferry Blossom | - | Chapter 112 | yes | - |
| Jevan | - | Chapter 112 | yes | food |
| Magic Ore Tunnels | - | Chapter 112 & Tome of Magikinesis Subquest | yes | enemies |
| The Witherfields | - | Chapter 112 | - | enemies |
| The Sword Hall | - | Chapter 112 | yes | enemies |
| The Emperor's Road | - | Chapter 112 & Emperor's Key & Tome of Magikinesis & Uncover | yes | enemies |
| Zevan Bridge | - | Chapter 112 & Tome of Allsight | - | - |
| Petalfall Village | - | Chapter 112 & Tome of Allsight | yes | food |
| Rulezzo Caverns | - | Chapter 112 & Tome of Allsight | - | - |
| Hollow Lake | - | Chapter 114 | - | enemies, rest, rift records |
| Hollow Vestige | - | Chapter 115 | yes | enemies |

### Edax Dimension (Dawn Time Layer & Hollow Time Layer)

| Place | Group | Unlocked by | Fast travel | Other marks |
|---|---|---|---|---|
| Edax Moonlight Forest | - | Chapter 115 | yes | rest |
| Edax Nuaru Uplands | - | Chapter 115 | yes | enemies |
| Edax Unigan | - | Chapter 115 | yes | food |
| Transforming Battleship | - | Chapter 116 | yes | enemies |
| Edax Synth Hydra | - | Chapter 116 | yes | rest |
| Edax Domain | - | Chapter 116 | yes | - |
| Edax Airport | - | Chapter 117 | - | enemies |
| Edax Industrial Ruins | - | Chapter 117 | yes | enemies |
| Edax Elzion | - | Chapter 117 | yes | food |
| Edax Gamma District | - | Chapter 117 | yes | food |
| Edax Theta District | - | Chapter 117 | - | - |
| Edax The Administrator's Office | - | Chapter 117 | - | - |
| Edax Arkiris Plains | - | Chapter 117 | - | enemies |
| Edax Dr. Coo Laboratory | - | Ogre Revival Sidequest | yes | - |
| Edax Beast King's Castle | - | Chapter 117 | yes | enemies |
| Edax Konium | - | Chapter 117 | yes | food |
| Edax Hokishi Forest | - | Chapter 117 | - | enemies |
| Edax Gadaro | - | Chapter 117 | yes | food |
| Edax Omegapolis | - | Chapter 117 | yes | food |
| Edax Omegapolis Midlayer | - | Chapter 117 | yes | food |
| Edax Omegapolis Topside | - | Chapter 117 | - | - |
| Edax Shore Runner | - | Chapter 117 | yes | enemies |
| Edax Satellite Stadium | - | Chapter 117 | yes | enemies |
| Edax Rinde | - | Chapter 117 & Ogre Revival Sidequest | yes | food |
| Edax Rucyana Sands | - | Chapter 117 & Ogre Revival Sidequest | - | enemies |
| Edax Ogres Spike - Upper | - | Chapter 117 & Ogre Revival Sidequest | yes | enemies |
| Edax Contaminated Pit | - | Chapter 117 & Ogre Revival Sidequest & Mysterious Amplifier & Unique Requirements | yes | enemies |
| Edax Tree of Time | - | Chapter 118 | yes | enemies |
| Edax Abyss | - | Chapter 119 | yes | - |
| Edax Xeno-Domain | - | Chapter 120 | yes | enemies |
| Edax Last Island | - | Chapter 120 | yes | food |
| Edax Dreamland | - | Chapter 120 | yes | enemies |
| Edax Torlutan | - | Chapter 120 | yes | food |
| Edax Turialba | - | Chapter 120 | - | enemies |
| Edax Parmonia Meadows | - | Chapter 120 | - | enemies |
| Edax Sword Hall | - | Chapter 120 | yes | enemies |
| Edax Corinda Plains | - | Chapter 120 | - | enemies |
| Edax Palsifal Palace | - | Chapter 120 | yes | food |
| Edax Haunted Chateau | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier & Unique Requirements | yes | enemies |
| River of Time | - | Chapter 121 | yes | enemies |
| Dimensional Fortress Chronos | - | Chapter 122 | yes | enemies |
| Eroded Capital | - | Chapter 122 | yes | enemies |
| Maze of Fate | - | Chapter 122 | yes | - |
| Edax Ancient Battlefield | - | Ogre Revival Sidequest | yes | enemies |
| Edax Vasu Mountains | - | Ogre Revival Sidequest | - | enemies |
| Edax Tower of Stars | - | Ogre Revival Sidequest | yes | enemies |
| Edax Cat Shrine | - | Ogre Revival Sidequest | yes | - |
| Edax Cat Shrine Main Building | - | Ogre Revival Sidequest | - | - |
| Edax Mahora Lake | - | Ogre Revival Sidequest | - | enemies |
| Edax Ogres Spike - Depths | - | Ogre Revival Sidequest | yes | enemies |
| Edax Itoise | - | Ogre Revival Sidequest | yes | food |
| Edax Dungeon Ruins | - | Ogre Revival Sidequest | yes | enemies |
| Edax Jasmond | - | Ogre Revival Sidequest | yes | food |
| Edax Jasmond Alba District | - | Ogre Revival Sidequest | - | - |
| Edax Jasmond Sulata District | - | Ogre Revival Sidequest | yes | food |
| Edax Eeza | - | Ogre Revival Sidequest & Mysterious Amplifier | yes | - |
| Edax Wasteland | - | Ogre Revival Sidequest & Mysterious Amplifier | yes | enemies |
| Edax Spark Forge | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier | yes | enemies |
| Edax Witherfields | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier | - | enemies |
| Edax Illusialand | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier | yes | enemies |
| Edax Ferry Blossoms | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier | - | - |
| Edax Jiraiya Fortress | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier | yes | enemies |
| Edax Zami | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier | yes | - |
| Edax Valley of the Ancients | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier | - | enemies |
| Edax Ship Graveyard | - | Chapter 120 & Ogre Revival Sidequest & Mysterious Amplifier | yes | enemies |
| Stranded Domain | - | Into the Hollow: Rhapsody | yes | - |
| Stranded Island - Omegapolis | - | Into the Hollow: Rhapsody | yes | food |
| Stranded Island - Moonsteel | - | Into the Hollow: Rhapsody | - | enemies |
| Stranded Islet - Planie | - | Into the Hollow: Rhapsody | yes | - |
| Stranded Islet - Ollsaesön | - | Into the Hollow: Rhapsody Bonus & Progress in Planie Island Subquest | yes | - |
| Stranded Island - Parmonia | - | Into the Hollow: Rhapsody | yes | enemies |
| Stranded Island - Kirdis | - | Into the Hollow: Rhapsody | yes | - |
| Stranded Island - Akrena | - | Into the Hollow: Rhapsody | - | enemies |
| Stranded Island - Weissel | - | Into the Hollow: Rhapsody | yes | enemies |
| Stranded Island - Arkiris | - | Into the Hollow: Rhapsody | yes | enemies |
| Stranded Islet - Ancient Battlefield | - | Into the Hollow: Rhapsody | - | enemies |
| Stranded Islet - Corinda | - | Into the Hollow: Rhapsody | - | enemies |
| Stranded Islet - Folkian | - | Into the Hollow: Rhapsody | - | enemies |
| Stranded Islet - Gabaraki | - | Into the Hollow: Rhapsody | - | enemies |
| Stranded Islet - Magic Ore Mountain | - | Into the Hollow: Rhapsody | - | enemies |
| Stranded Islet - Nuaru | - | Into the Hollow: Rhapsody | - | - |
| Stranded Islet - Stone Shore | - | Into the Hollow: Rhapsody | - | enemies |
| The Watcher's Tomb | - | Into the Hollow: Rhapsody | - | - |
| Stranded Islet - Wreckage | - | Complete Into the Hollow: Rhapsody | - | - |

## From the wiki: Keruri Highroad

Source: anothereden.wiki, page "Keruri Highroad" (saved 2026-11-22, revision 310040). Facts only;
no game art.

- Era: Antiquity; continent: Migleina; unlocked in chapter 7.
- It can't be fast traveled to from the world map; it is reached by walking from Derismo Highroad
  or from the Tower of Time (it is the path between the two).
- One of the Cat Scratchbook's places (clue: "The road is lined with candles. Something's creepy
  about them..."; see [cat-scratchbook.md](cat-scratchbook.md)).

What the user said (2026-11-22, not on the wiki page): from Tower of Time, the door below the
spawn point leads out to Keruri Highroad's north-west. See
[cat-scratchbook.md](cat-scratchbook.md).
