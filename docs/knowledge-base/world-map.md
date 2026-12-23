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
- One stalled drag is not an edge: it can also have started on a label. Three different
  starts are tried before the view counts as at an edge.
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
- A trip always goes through Expand → continent (never skipping it because the labels in view look
  right), so the path starts from the same view. After the pans it reads the screen once, finds the
  label by its text near the spot, and taps it.
- The path is learned the first time a place is found by search (the pans that moved the view while
  searching), and by `teleport` mode `map_places` for every label it sees clear of the map's buttons.
  An island's places use the path to the island's own label, then the label in its panel.
- A trip with no path, or whose path doesn't reach the label, searches. It says so in the log and in
  the run outcome ("searched the World Map: no fixed path to X yet" / "the fixed path to X didn't reach
  its label"), and learns the path again, so the next trip is direct. Not yet confirmed on the phone:
  that a continent opens on the same view every time.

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
