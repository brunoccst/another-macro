# Macros

Every macro in the app's library, by group (the app's tabs; the README explains the groups),
then the plan for an Another Dungeon macro per dungeon, with
[the list of all dungeons](#all-dungeons) and which macro runs each. How the library is packed
and how macros reuse each other: [the macro library](writing-scenarios.md#the-macro-library).

## All macros

A test checks that this table names every macro in `macros/`.

| Group | Macro | What it does |
|---|---|---|
| Daily | [daily-routine](../macros/daily/daily-routine.yaml) | Starts the game, buys the weekly keys of the picked colours (before each round of keys), spends the dungeon keys in the dungeon picked per key colour, watches the 5 menu ad chests and the shop ad, spends the keys again, does the cat scratchbook, claims the inbox, then turns the game off. |
| Daily | [daily-ads](../macros/daily/daily-ads.yaml) | The 5 daily commercial chests (Menu → video icon, 1-3 ads each). |
| Daily | [buy-weekly-keys](../macros/daily/buy-weekly-keys.yaml) | Buys this week's green and red keys with Tsubura's Gems at the Nopaew Emporium, as many as can be held. Not tested on the phone. |
| Daily | [shop-ad](../macros/daily/shop-ad.yaml) | The shop's daily commercial for Chronos Stones. |
| Daily | [cat-scratchbook](../macros/daily/cat-scratchbook.yaml) | Reads today's cat clues, travels to each cat by a fixed route and finds it (`mode`: daily / read / hunt / trips; trips only checks every trip, no hunting). |
| Daily | [inbox](../macros/daily/inbox.yaml) | Claims every inbox item not opened yet. |
| Another Dungeon | [dogma-tower](../macros/dungeon/dogma-tower.yaml) | Dogma Tower runs. |
| Another Dungeon | [burning-beast-kings-castle](../macros/dungeon/burning-beast-kings-castle.yaml) | Burning Beast King's Castle runs. |
| Another Dungeon | [sea-of-ice](../macros/dungeon/sea-of-ice.yaml) | Sea of Ice runs (Very Hard). |
| Another Dungeon | [toto-theater-world](../macros/dungeon/toto-theater-world.yaml) | Toto Theater World runs (Very Hard, 1 red key): the Secret Factory's medal missions, the Souvenir Sams, the exit. The option `world` picks the Magical Forest instead (not tested yet: one run a start). |
| Another Dungeon | [moonlight-forest](../macros/dungeon/moonlight-forest.yaml) | Moonlight Forest runs. |
| Another Dungeon | [underworld](../macros/dungeon/underworld.yaml) | Underworld runs (2 green keys a run). |
| Another Dungeon | [phantom-crystal](../macros/dungeon/phantom-crystal.yaml) | The Phantom Crystal Dimension after a White Key: every chest and paw stamp, world by world. Stops so the user picks a free Treatise/Codex/Opus. |
| Another Dungeon | [industrial-ruins](../macros/dungeon/industrial-ruins.yaml) | Industrial Ruins runs. Not tested yet. |
| Another Dungeon | [nadara-volcano](../macros/dungeon/nadara-volcano.yaml) | Nadara Volcano runs. Not tested yet. |
| Another Dungeon | [miglance-castle](../macros/dungeon/miglance-castle.yaml) | Miglance Castle runs. Not tested yet. |
| Another Dungeon | [tower-of-time](../macros/dungeon/tower-of-time.yaml) | Tower of Time runs. Not tested yet. |
| Another Dungeon | [dragon-palace](../macros/dungeon/dragon-palace.yaml) | Dragon Palace runs. Not tested yet. |
| Another Dungeon | [corridor-of-time-layers](../macros/dungeon/corridor-of-time-layers.yaml) | Corridor of Time Layers runs. Not tested yet. |
| Another Dungeon | [hanging-garden](../macros/dungeon/hanging-garden.yaml) | Hanging Garden runs. Not tested yet. |
| Another Dungeon | [antiquity-zerberiya-continent-crystal](../macros/dungeon/antiquity-zerberiya-continent-crystal.yaml) | Antiquity Zerberiya Continent: Crystal runs. Not tested yet. |
| Another Dungeon | [antiquity-zerberiya-continent-shade](../macros/dungeon/antiquity-zerberiya-continent-shade.yaml) | Antiquity Zerberiya Continent: Shade runs. Not tested yet. |
| Another Dungeon | [antiquity-zerberiya-continent-thunder](../macros/dungeon/antiquity-zerberiya-continent-thunder.yaml) | Antiquity Zerberiya Continent: Thunder runs. Not tested yet. |
| Another Dungeon | [beast-kings-castle](../macros/dungeon/beast-kings-castle.yaml) | Beast King's Castle runs. Not tested yet. |
| Another Dungeon | [sakis-dream-world](../macros/dungeon/sakis-dream-world.yaml) | Saki's Dream World runs. Not tested yet. |
| Another Dungeon | [mayus-dream-world](../macros/dungeon/mayus-dream-world.yaml) | Mayu's Dream World runs. Not tested yet. |
| Another Dungeon | [xeno-domain](../macros/dungeon/xeno-domain.yaml) | Xeno-Domain runs. Not tested yet. |
| Another Dungeon | [the-riftbreaker](../macros/dungeon/the-riftbreaker.yaml) | The Riftbreaker runs. Not tested yet. |
| Another Dungeon | [former-kms-hq](../macros/dungeon/former-kms-hq.yaml) | Former KMS HQ runs. Not tested yet. |
| Another Dungeon | [snake-liver-damaku](../macros/dungeon/snake-liver-damaku.yaml) | Snake Liver Damaku runs. Not tested yet. |
| Another Dungeon | [proto-eden](../macros/dungeon/proto-eden.yaml) | Proto Eden runs. Not tested yet. |
| Another Dungeon | [toto-dreamland](../macros/dungeon/toto-dreamland.yaml) | Toto Dreamland runs. Not tested yet. |
| Another Dungeon | [ruins-of-rucyana](../macros/dungeon/ruins-of-rucyana.yaml) | Ruins of Rucyana: the entrance room, the outer chests, the exit's condition, the Treasure Room, the Picture Room when asked for and the exit. Not tested yet. |
| Another Dungeon | [homes-lost-atelier](../macros/dungeon/homes-lost-atelier.yaml) | Home's Lost Atelier: the Graveyard of Sorrow or Tears painting (every sparkle or Sword Fragment, the chest, the boss), the Shadowed Hall (sacks, waves, boss) or Glow (two areas, boss; locked until its story). Not tested yet. |
| Another Dungeon | [forest-of-forgetfulness](../macros/dungeon/forest-of-forgetfulness.yaml) | Forest of Forgetfulness runs. Not tested yet. |
| Another Dungeon | [sapient-complex-midnight](../macros/dungeon/sapient-complex-midnight.yaml) | Sapient Complex: Midnight runs. Not tested yet. |
| Another Dungeon | [another-grave](../macros/dungeon/another-grave.yaml) | Another Grave runs. Not tested yet. |
| Another Dungeon | [edge-of-contradiction](../macros/dungeon/edge-of-contradiction.yaml) | Edge of Contradiction runs. Not tested yet. |
| Another Dungeon | [evils-nest-arena](../macros/dungeon/evils-nest-arena.yaml) | Evil's Nest Arena runs. Not tested yet. |
| Another Dungeon | [riftbreaker-ark](../macros/dungeon/riftbreaker-ark.yaml) | Riftbreaker Ark runs. Not tested yet. |
| Another Dungeon | [astral-ruins](../macros/dungeon/astral-ruins.yaml) | Astral Ruins runs. Not tested yet. |
| Another Dungeon | [burning-kurosagi-castle](../macros/dungeon/burning-kurosagi-castle.yaml) | Burning Kurosagi Castle runs. Not tested yet. |
| Another Dungeon | [what-the-planet-dreamt](../macros/dungeon/what-the-planet-dreamt.yaml) | What the Planet Dreamt runs. Not tested yet. |
| Another Dungeon | [wyrmrest-isle-dragons-depths](../macros/dungeon/wyrmrest-isle-dragons-depths.yaml) | Wyrmrest Isle - Dragon's Depths runs. Not tested yet. |
| Another Dungeon | [meigoku](../macros/dungeon/meigoku.yaml) | Meigoku runs. Not tested yet. |
| Another Dungeon | [man-eating-marsh](../macros/dungeon/man-eating-marsh.yaml) | Man-eating Marsh runs. Not tested yet. |
| Another Dungeon | [miglance-labyrinth](../macros/dungeon/miglance-labyrinth.yaml) | Miglance Labyrinth runs. Not tested yet. |
| Another Dungeon | [tower-of-stars](../macros/dungeon/tower-of-stars.yaml) | Tower of Stars runs. Not tested yet. |
| Another Dungeon | [dream-flower](../macros/dungeon/dream-flower.yaml) | Dream Flower runs. Not tested yet. |
| Another Dungeon | [otherlands-baruoki-area-1](../macros/dungeon/otherlands-baruoki-area-1.yaml) | Otherlands: Baruoki Region. Area 1 runs. Not tested yet. |
| Another Dungeon | [otherlands-baruoki-area-2](../macros/dungeon/otherlands-baruoki-area-2.yaml) | Otherlands: Baruoki Region. Area 2 runs. Not tested yet. |
| Another Dungeon | [otherlands-baruoki-area-4](../macros/dungeon/otherlands-baruoki-area-4.yaml) | Otherlands: Baruoki Region. Area 4 runs. Not tested yet. |
| Another Dungeon | [otherlands-elzion-area-4](../macros/dungeon/otherlands-elzion-area-4.yaml) | Otherlands: Elzion Region. Area 4 runs. Not tested yet. |
| Another Dungeon | [otherlands-ratle-area-1](../macros/dungeon/otherlands-ratle-area-1.yaml) | Otherlands: Ratle Region. Area 1 runs. Not tested yet. |
| Another Dungeon | [otherlands-ratle-area-4](../macros/dungeon/otherlands-ratle-area-4.yaml) | Otherlands: Ratle Region. Area 4 runs. Not tested yet. |
| Another Dungeon | [otherlands-baruoki-area-3](../macros/dungeon/otherlands-baruoki-area-3.yaml) | Otherlands: Baruoki Region. Area 3 runs. Not tested yet. |
| Another Dungeon | [otherlands-elzion-area-2](../macros/dungeon/otherlands-elzion-area-2.yaml) | Otherlands: Elzion Region. Area 2 runs. Not tested yet. |
| Another Dungeon | [path-of-avarice](../macros/dungeon/path-of-avarice.yaml) | Path of Avarice runs. Not tested yet. |
| Another Dungeon | [forgotten-tale-unborn-visions](../macros/dungeon/forgotten-tale-unborn-visions.yaml) | Forgotten Tale: Unborn Visions runs. Not tested yet. |
| Another Dungeon | [dreamslip-tower-of-time](../macros/dungeon/dreamslip-tower-of-time.yaml) | Dreamslip Tower of Time runs. Not tested yet. |
| Another Dungeon | [present-garulea-continent](../macros/dungeon/present-garulea-continent.yaml) | Present Garulea Continent runs. Not tested yet. |
| Another Dungeon | [temporal-surveillance-ship-kairos-holy-meadow](../macros/dungeon/temporal-surveillance-ship-kairos-holy-meadow.yaml) | Temporal Surveillance Ship Kairos - Holy Meadow runs. Not tested yet. |
| Another Dungeon | [temporal-surveillance-ship-kairos-institute-of-despair](../macros/dungeon/temporal-surveillance-ship-kairos-institute-of-despair.yaml) | Temporal Surveillance Ship Kairos - Institute of Despair runs. Not tested yet. |
| Another Dungeon | [temporal-surveillance-ship-kairos-ruins-of-glory](../macros/dungeon/temporal-surveillance-ship-kairos-ruins-of-glory.yaml) | Temporal Surveillance Ship Kairos - Ruins of Glory runs. Not tested yet. |
| Another Dungeon | [temporal-surveillance-ship-kairos-blood-ritual-site](../macros/dungeon/temporal-surveillance-ship-kairos-blood-ritual-site.yaml) | Temporal Surveillance Ship Kairos - Blood Ritual Site runs. Not tested yet. |
| Another Dungeon | [omegapolis](../macros/dungeon/omegapolis.yaml) | Omegapolis runs. Not tested yet. |
| Another Dungeon | [future-garulea-continent](../macros/dungeon/future-garulea-continent.yaml) | Future Garulea Continent runs. Not tested yet. |
| Another Dungeon | [entrana](../macros/dungeon/entrana.yaml) | Entrana runs. Not tested yet. |
| Another Dungeon | [edax-unigan](../macros/dungeon/edax-unigan.yaml) | Edax Unigan runs. Not tested yet. |
| Another Dungeon | [jasmond](../macros/dungeon/jasmond.yaml) | Jasmond runs. Not tested yet. |
| Another Dungeon | [mysterious-vortex-thundering-fortress](../macros/dungeon/mysterious-vortex-thundering-fortress.yaml) | Mysterious Vortex - Thundering Fortress runs. Not tested yet. |
| Another Dungeon | [mysterious-vortex-the-tower-argentauri](../macros/dungeon/mysterious-vortex-the-tower-argentauri.yaml) | Mysterious Vortex - The Tower Argentauri runs. Not tested yet. |
| Another Dungeon | [mysterious-vortex-tower-of-selection](../macros/dungeon/mysterious-vortex-tower-of-selection.yaml) | Mysterious Vortex - Tower of Selection runs. Not tested yet. |
| Another Dungeon | [mysterious-vortex-land-of-ro](../macros/dungeon/mysterious-vortex-land-of-ro.yaml) | Mysterious Vortex - Land of Ro runs. Not tested yet. |
| Another Dungeon | [mysterious-vortex-isle-of-gospel](../macros/dungeon/mysterious-vortex-isle-of-gospel.yaml) | Mysterious Vortex - Isle of Gospel runs. Not tested yet. |
| Another Dungeon | [mysterious-vortex-dust-city](../macros/dungeon/mysterious-vortex-dust-city.yaml) | Mysterious Vortex - Dust City runs. Not tested yet. |
| Another Dungeon | [mysterious-vortex-warped-cochlea](../macros/dungeon/mysterious-vortex-warped-cochlea.yaml) | Mysterious Vortex - Warped Cochlea runs. Not tested yet. |
| Another Dungeon | [transitory-time-space](../macros/dungeon/transitory-time-space.yaml) | Transitory Time Space runs. Not tested yet. |
| Another Dungeon | [ephemeral-time-space](../macros/dungeon/ephemeral-time-space.yaml) | Ephemeral Time Space runs. Not tested yet. |
| Another Dungeon | [antiquity-garulea-continent](../macros/dungeon/antiquity-garulea-continent.yaml) | Antiquity Garulea Continent runs. Not tested yet. |
| Another Dungeon | [otherlands-elzion-area-1](../macros/dungeon/otherlands-elzion-area-1.yaml) | Otherlands: Elzion Region. Area 1 runs. Not tested yet. |
| Another Dungeon | [otherlands-elzion-area-3](../macros/dungeon/otherlands-elzion-area-3.yaml) | Otherlands: Elzion Region. Area 3 runs. Not tested yet. |
| Another Dungeon | [otherlands-ratle-area-3](../macros/dungeon/otherlands-ratle-area-3.yaml) | Otherlands: Ratle Region. Area 3 runs. Not tested yet. |
| Another Dungeon | [city-of-lost-paradise](../macros/dungeon/city-of-lost-paradise.yaml) | City of Lost Paradise runs. Not tested yet. |
| Another Dungeon | [otherlands-ratle-area-2](../macros/dungeon/otherlands-ratle-area-2.yaml) | Otherlands: Ratle Region. Area 2 runs. Not tested yet. |
| Another Dungeon | [mementos](../macros/dungeon/mementos.yaml) | Mementos runs. Not tested yet. |
| Another Dungeon | [darkrealm-wyrmkings-domain](../macros/dungeon/darkrealm-wyrmkings-domain.yaml) | Darkrealm - Wyrmking's Domain runs. Not tested yet. |
| Another Dungeon | [wyrmrest-isle-quadra-wastes](../macros/dungeon/wyrmrest-isle-quadra-wastes.yaml) | Wyrmrest Isle - Quadra Wastes runs. Not tested yet. |
| Another Dungeon | [iscariot](../macros/dungeon/iscariot.yaml) | Iscariot runs. Not tested yet. |
| Other | [calibrate-walk](../macros/other/calibrate-walk.yaml) | Measures how far walks move the party and how well their spot is predicted, on a long street of a town. Start it there, on the field. |
| Items | [list-items](../macros/items/list-items.yaml) | Reads the Items menu and saves it on the phone, searchable on the macro's page: opens Items once, then runs the page macros below (each has a switch "include …"; options `from`, `to` by page). Start it on the field. |
| Items | [list-currencies](../macros/items/list-currencies.yaml) | Read the six currency totals beside the Items menu's category list. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-key-item](../macros/items/list-key-item.yaml) | Read the Items menu's Key Item list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-materials](../macros/items/list-materials.yaml) | Read the Items menu's Materials list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-weapons](../macros/items/list-weapons.yaml) | Read the Items menu's Weapons list, every side tab, and save it on the phone. Steps (`from`, `to`): menu, Items page, its lists (one per side tab), close. |
| Items | [list-armor](../macros/items/list-armor.yaml) | Read the Items menu's Armor list, every side tab, and save it on the phone. Steps (`from`, `to`): menu, Items page, its lists (one per side tab), close. |
| Items | [list-badge](../macros/items/list-badge.yaml) | Read the Items menu's Badge list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-fish-cooling-box](../macros/items/list-fish-cooling-box.yaml) | Read the Items menu's Fish Cooling Box list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-cooling-box-harpoon](../macros/items/list-cooling-box-harpoon.yaml) | Read the Items menu's Cooling Box (Harpoon Fishing) list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-fishing-goods](../macros/items/list-fishing-goods.yaml) | Read the Items menu's Fishing Goods list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-fishing-gear](../macros/items/list-fishing-gear.yaml) | Read the Items menu's Fishing Gear list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-memoirs](../macros/items/list-memoirs.yaml) | Read the Items menu's Memoirs list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-enhancement-items](../macros/items/list-enhancement-items.yaml) | Read the Items menu's Enhancement Items list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-coal-mining-item](../macros/items/list-coal-mining-item.yaml) | Read the Items menu's Coal Mining Item list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-construct-item](../macros/items/list-construct-item.yaml) | Read the Items menu's Construct Item list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-alchemy-item](../macros/items/list-alchemy-item.yaml) | Read the Items menu's Alchemy Item list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-sidekick-item](../macros/items/list-sidekick-item.yaml) | Read the Items menu's Sidekick Item list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-grasta](../macros/items/list-grasta.yaml) | Read the Items menu's Grasta list, every side tab, and save it on the phone. Steps (`from`, `to`): menu, Items page, its lists (one per side tab), close. |
| Items | [list-grasta-piece](../macros/items/list-grasta-piece.yaml) | Read the Items menu's Grasta Piece list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-cat-equipment](../macros/items/list-cat-equipment.yaml) | Read the Items menu's Cat Equipment list, every side tab, and save it on the phone. Steps (`from`, `to`): menu, Items page, its lists (one per side tab), close. |
| Items | [list-cat-materials](../macros/items/list-cat-materials.yaml) | Read the Items menu's Cat Materials list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-straw-dummy-items](../macros/items/list-straw-dummy-items.yaml) | Read the Items menu's Straw Dummy Items list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-grasta-upgrade-item](../macros/items/list-grasta-upgrade-item.yaml) | Read the Items menu's Grasta Upgrade Item list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-cooking-ingredients](../macros/items/list-cooking-ingredients.yaml) | Read the Items menu's Cooking Ingredients list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-element](../macros/items/list-element.yaml) | Read the Items menu's Element list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-oopart](../macros/items/list-oopart.yaml) | Read the Items menu's OOPArt list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-charm](../macros/items/list-charm.yaml) | Read the Items menu's Charm list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Items | [list-spt-abl-gear](../macros/items/list-spt-abl-gear.yaml) | Read the Items menu's Spt Abl Gear list and save it on the phone. Steps (`from`, `to`): menu, Items page, its list, close. |
| Game | [start-game](../macros/game/start-game.yaml) | Opens the game, takes the daily login-bonus ad, stops on the field. |
| Game | [stop-game](../macros/game/stop-game.yaml) | Closes the game the clean way (Back → "Close the app?" → Yes). |
| Basic | [battle](../macros/basic/battle.yaml) | Fights the battle on screen to its end, with a skill per party slot. Every fight uses it. |
| Basic | [grind-battles](../macros/basic/grind-battles.yaml) | Walks a map back and forth and fights every encounter. Also works on its own. |
| Basic | [watch-ad](../macros/basic/watch-ad.yaml) | Waits out the commercial that just started, closes it and takes the reward. |
| Basic | [open-menu](../macros/basic/open-menu.yaml) | From the field, opens the game's menu. |
| Basic | [open-menu-page](../macros/basic/open-menu-page.yaml) | Opens one page of the menu (commercials, shop, inbox) with the game open. |
| Basic | [pick-party](../macros/basic/pick-party.yaml) | Puts party N (its number in the game's party list) in front. |
| Basic | [back-to-field](../macros/basic/back-to-field.yaml) | Presses Back until the field shows. |
| Basic | [login-ad](../macros/basic/login-ad.yaml) | Watches the daily login-bonus ad when it is offered with the game already open. |
| Basic | [teleport](../macros/basic/teleport.yaml) | Travels by the World Map to a place (era, continent, place, destination). Every trip of the other macros goes through it. |
| Basic | [dungeon-door](../macros/basic/dungeon-door.yaml) | Goes to the Another Dungeon door and opens one dungeon's panel (era tab, area, label from the stored door list). Every dungeon macro runs it. `mode: survey` reads every dungeon's panel without a key. |

Every Another Dungeon run (except the Phantom Crystal Dimension) works the same way: it enters
with the chosen key (or skips with a Cat Express Ticket), walks fixed routes to every chest
(fighting on the way), optionally clears the enemies left until "The enemies have disappeared",
then takes the exit and fights the boss. It stops at 0 keys (never buys) and reports a White Key.
The details are below.

## See them run

Mock-ups drawn for this project: every place, character, item and advert is made up.

### Watching the ads

The login bonus video, the five daily video chests and the shop's video. Every one is watched to its reward.

![A login bonus video is watched, five video chests open and the shop's video gives a reward](media/watching-ads.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#watching-ads)

| | What the app does |
|---|---|
| ![The login bonus box with Watch Video being tapped](media/watching-ads-1.jpg) | **Login bonus:** taps Watch Video, never Don't Watch (`start-game`, `login-ad`). |
| ![A made-up advert with a countdown](media/watching-ads-2.jpg) | **The commercial:** lets it play, then presses Back (`watch-ad`). |
| ![The video chests, some of them open](media/watching-ads-3.jpg) | **Video chests:** one commercial each, until none are left (`daily-ads`). |
| ![The shop's reward box](media/watching-ads-4.jpg) | **Shop:** watches its video, takes the reward and buys nothing (`shop-ad`). |

### The cat scratchbook

Today's clues are read, then each cat is reached by a stored route and found.

![The diary lists two cats, the party travels to each and walks a stored route to it](media/cat-scratchbook.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#cat-scratchbook)

| | What the app does |
|---|---|
| ![The scratchbook with two made-up cats](media/cat-scratchbook-1.jpg) | **Reads today's clues** from the Diary. |
| ![A made-up world map with one place picked](media/cat-scratchbook-2.jpg) | **Travels** to the cat's place. |
| ![The party next to the cat, with Cat found on screen](media/cat-scratchbook-3.jpg) | **Walks the stored route** and taps the cat's bubble. |
| ![The world map with the next place picked](media/cat-scratchbook-4.jpg) | **Goes on** until every cat is found. |

### The inbox

Every item not opened yet is opened, and its rewards are listed at the end.

![The inbox is opened from the menu and three items are claimed one by one](media/inbox.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#inbox)

| | What the app does |
|---|---|
| ![The game's menu with Inbox picked](media/inbox-1.jpg) | **Opens the inbox** from the menu. |
| ![A box that lists a received item](media/inbox-2.jpg) | **Opens an item** and reads what it gave. |
| ![The inbox with one item marked Opened](media/inbox-3.jpg) | **Next item** not marked as opened. |
| ![The end message with the three rewards](media/inbox-4.jpg) | **Reports** what was received. |

### The weekly keys

The week's green and red keys, bought with Tsubura's Gems. It is the only thing the app spends a premium currency on, and it is not tested on the phone yet.

![The party walks to a merchant and buys two green keys and one red key](media/weekly-keys.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#weekly-keys)

| | What the app does |
|---|---|
| ![The party walks left to an arrow on the floor](media/weekly-keys-1.jpg) | **Walks** to the way down, then to the merchant. |
| ![The key exchange with Green Key picked](media/weekly-keys-2.jpg) | **Picks the key by name** and sets how many can be held. |
| ![The key exchange after two green keys were bought](media/weekly-keys-3.jpg) | **Buys** only after the confirm box names that key and price. |
| ![The key exchange with Red Key being picked](media/weekly-keys-4.jpg) | **Then the red key.** |

### Battles and parties

A party is picked by its number, and every battle uses the skill you set for each slot. Another Force is used when you switch it on.

![A party is picked by number, then two battles are fought with set skills and Another Force](media/battles.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#battles)

| | What the app does |
|---|---|
| ![The party page with party 3 in front](media/battles-1.jpg) | **Picks a party** by its number (`pick-party`). |
| ![A battle against a made-up crystal golem](media/battles-2.jpg) | **Fights** with a skill per slot (`battle`). |
| ![A battle with the Another Force bar](media/battles-3.jpg) | **Another Force**, if switched on. |
| ![The end message after two battles](media/battles-4.jpg) | **Reports** the battles won (`grind-battles`). |

### Starting and stopping the game

One macro opens the game up to the field, another closes it the clean way.

![The game opens past its title screen and login bonus, then is closed with Back and Yes](media/start-stop.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#start-stop)

| | What the app does |
|---|---|
| ![The made-up game's title screen](media/start-stop-1.jpg) | **Title screen:** taps Continue once the server answers (`start-game`). |
| ![The login bonus box](media/start-stop-2.jpg) | **Login bonus:** watches its video. |
| ![The Close the app box with Yes being tapped](media/start-stop-3.jpg) | **Closing:** Back on the field, then Yes (`stop-game`). |
| ![The end message: the game is off](media/start-stop-4.jpg) | **Reports** that the game is off. |

### Running only part of a dungeon

A dungeon run can be only some of its maps (`from`, `to`), as often as you like (`repeat`), and without opening
anything (`dry_run`). A run that starts past the first map never spends a key.

![The options of a made-up dungeon are set to map 3 only, twice, as a dry run; the party walks to two chests and opens neither](media/part-runs.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#part-runs)

| | What the app does |
|---|---|
| ![The options From 3, To 3, Repeat 2 and Dry run on](media/part-runs-1.jpg) | **Takes your options:** which maps, how many passes, dry run or not. |
| ![A chest with a "!" and the note not tapped](media/part-runs-2.jpg) | **Dry run:** walks the stored route and taps no chest. |
| ![The party walks back through the cave](media/part-runs-3.jpg) | **Repeat:** walks back to where the map was entered and goes again. |
| ![The end message of a part run](media/part-runs-4.jpg) | **Reports** a part run, kept out of par times and Statistics. |

### The Phantom Crystal Dimension

`phantom-crystal` takes every chest and paw stamp of each world a White Key opens. The world and item names in the
demo are made up.

![Three made-up worlds, each with a chest, two of them with a cat, and a message that leaves the last choice to you](media/crystal-worlds.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#crystal-worlds)

| | What the app does |
|---|---|
| ![A violet cave with a chest, a cat and a ring of light](media/crystal-worlds-1.jpg) | **Walks the stored route** of the world it is in. |
| ![A green cave with a chest and a cat](media/crystal-worlds-2.jpg) | **Takes every chest and paw stamp.** |
| ![A red cave marked Last World](media/crystal-worlds-3.jpg) | **Takes the way on** until the last world. |
| ![The end message that leaves the choice to you](media/crystal-worlds-4.jpg) | **Stops** before the free book, which you choose yourself. |

### The medal missions

`toto-theater-world` buys its pass, reads the mission, finds the medals and greets the four keepers before the exit.
The theater in the demo is made up.

![A pass is bought, a mission read, three medals found on fixed walks and four keepers greeted](media/medal-missions.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#medal-missions)

| | What the app does |
|---|---|
| ![A shop box that offers the pass for ten medals](media/medal-missions-1.jpg) | **Buys the pass**, only after it reads the name and the price. |
| ![A mission box asking for three medals](media/medal-missions-2.jpg) | **Reads the mission.** |
| ![The party walks a theater floor to a light](media/medal-missions-3.jpg) | **Finds the medals:** one look at the area map, then fixed walks. |
| ![The party passes four keepers on the way to a door](media/medal-missions-4.jpg) | **Greets the keepers** and leaves by the exit. |

### Dungeons with their own rules

`ruins-of-rucyana` reads what the exit asks for and takes the Treasure Room on the way. `homes-lost-atelier` enters a
painting for its sparkles, chest and boss. Neither is tested on the phone yet. The places in the demo are made up.

![An inscription is read in a manor, chests are opened, then the party enters a painting and beats its boss](media/manor-and-paintings.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#manor-and-paintings)

| | What the app does |
|---|---|
| ![A box with an inscription](media/manor-and-paintings-1.jpg) | **Reads the inscription** at the exit. |
| ![The party opens a chest in a stone hall](media/manor-and-paintings-2.jpg) | **Takes every outer chest** in a stored order. |
| ![The party stands before a large painting](media/manor-and-paintings-3.jpg) | **Enters the painting.** |
| ![The party fights a crystal golem](media/manor-and-paintings-4.jpg) | **Sparkles, chest, then the boss.** |

### Item lists

`list-items` reads the lists of the Items menu and saves them on the phone, so you can search them in the app.

![The Items menu's lists are scrolled and read, then searched on the macro's page](media/item-lists.webp)

[▶ With sound](https://brunoccst.github.io/another-macro/#item-lists)

| | What the app does |
|---|---|
| ![The Items menu's categories](media/item-lists-1.jpg) | **Opens the Items menu** and each list you switched on. |
| ![A list of made-up materials with their amounts](media/item-lists-2.jpg) | **Scrolls the list** and reads names and amounts. |
| ![The end message that names the lists saved](media/item-lists-3.jpg) | **Reports** what was saved. |
| ![A search for silver over the saved lists](media/item-lists-4.jpg) | **Search** every saved list without opening the game. |

## Another Dungeons: one macro per dungeon

The goal is a macro for every Another Dungeon. The full list (82 dungeons) is
[All dungeons](#all-dungeons) below: each row's Macro says which macro runs it (`todo` until one
does). What the wiki says about each one is in
[the knowledge base](knowledge-base/another-dungeon-list.md); what the project learned on the phone
is in [the dungeon pages](knowledge-base/dungeons/README.md).

### What every dungeon macro reuses

Every dungeon macro is the same YAML steps plus its own dungeon: the whole run is the
`{another_dungeon: <macro>}` action (`AnotherDungeon.kt`), which reads the dungeon from the
macro's `dungeon:` block, in its `macros/dungeon/<macro>.yaml` ([fields](dungeon-data.md)) and already does the parts every
dungeon shares, so a fix to the shared flow reaches every dungeon at once:

- **To the door** (`go_to_door`, on by default, on every dungeon macro including the Phantom
  Crystal Dimension): started anywhere on the field, the macro opens the World Map's "???" tab
  (Expand → Illusion World when it shows another continent), travels to the Spacetime Rift and
  walks left to the Another Dungeon door (`logic/DungeonDoor.kt`, the trip itself is the basic macro `teleport`); a "!" in view that opens something
  else sends it there too. Off: start it next to the door (or inside the dungeon).
- **Entry**: the basic macro `dungeon-door` (`DungeonDoor.via`): Spacetime Rift door "!" → era tab →
  (optional `area:` sub-map such as "Parallel Time Layer") → the dungeon's label (`label:` when it
  wraps), all from the stored door list `macros/pictures/another_dungeon/known_doors.yaml` (a label not
  where it was stored is searched for and the outcome says so) → Hard/Very Hard
  (`key: green/red`) → Move, or Skip with a Cat Express Ticket.
- **Stops first**: the map's fixed `path:` (from `another-macro dungeon-routes --write`) to
  every chest and pickup at once, fighting the battles met on the way with the basic `battle`
  macro's skills; after a battle the walk reads the party's spot again and goes on from there.
  A chest not found on the way gets one more try, walked to by the area map, before the exit.
- **Enemies left, then the exit**: on a map whose enemies run out (the banner can show), with
  `defeat_all` on and the banner not seen yet, walk back and forth fighting until
  "The enemies have disappeared" (`clear_max_battles` is only a safety cap); then the exit
  (ground bars sign, or `door_sign` for grand staircases). The option is only offered by
  dungeons with such a map. Each follows the Global parameters' `defeat_all` (System →
  Settings, off by default) unless set on the macro.
- **Small maps by steps** (`steps:`), maps without enemies (`enemies: false`), and the
  **boss map** (sweep, "!" taps, "A major trial awaits... Proceed?" → Yes, `boss_setup` skills).
- **End of run**: rewards, light/shadow animation, "Continue to skip?" → End, White Key
  (`white_key: phantom/stop/keep_going`), never buying keys.
- **Before the first run**: `party` picks one of the game's saved parties by its number in the
  game's party list (1 = the first; read from the dots on Menu → Party), through the basic macro
  `pick-party` (`logic/Party.kt`); `current` keeps the party in front. Never by a party's name or
  members, and the log only says "party N": every user names and fills their parties differently.
- **Keys and runs**: one switch per key colour the dungeon takes (`green_key` Hard, `red_key`
  Very Hard; a dungeon with one colour only has just that switch), `runs` (any number, a
  `type: number` box) and beside it the switch `all_keys` (`beside: runs`: until the keys run
  out). With both colours on, `runs` runs are done with each colour: red keys first, then
  green (a colour that runs out ends its runs). No colour on = only the party is picked (a safe test). Keys are never bought. A
  dungeon whose run takes more than one key sets `key_cost` (Underworld: 2) in its `dungeon:` block.

So a new dungeon needs **data, not code**: one short macro file (see
[dungeon-data.md](dungeon-data.md)), usually written by `another-macro dungeon-draft` from the dungeon's page. Code
changes are only needed for a family with its own rules.

### Per dungeon (skill `map-dungeon`)

The steps, the questions asked of the user and how to read a map are in the skill:
[map-dungeon](../.claude/skills/map-dungeon/SKILL.md).

### Order

What is built and tested is in [progress.md](progress.md#map-all-another-dungeons).

1. First runs of the not tested macros whose pages have every map, lowest level first, Hard before Very Hard.
2. Dungeons that require a particular character wait until the user says so.
3. Last, the dungeons without map pictures or with no macro yet: mapped on the phone.

### Idea: an explore mode before a dungeon is mapped

The run already sweeps a map that has no layout (the boss map). Letting a dungeon entry
with only `era` + `maps: [{names}]` sweep every map (fight until cleared, walk each way,
tap every "!", take the exit sign) would give a slow but working macro for any dungeon
on day one, and its logs (where chests and exits were found) would seed the fixed routes.

### All dungeons

Every dungeon in the game with its id in this list (a dungeon's macro is its id with dashes), its kind
(standard = Spacetime Rift door → era tab → the dungeon's label; otherlands / mysterious_vortex /
kairos / sealed_realm = families with their own entry and rules) and the macro that runs it
(`todo` until one does). A test checks this table against `macros/dungeon/`.
The wiki's facts for each (era, levels, elements, tomes, wiki page) are in
[the knowledge base](knowledge-base/another-dungeon-list.md).

| Id | Dungeon | Kind | Macro |
|---|---|---|---|
| `moonlight_forest` | Moonlight Forest | standard | [moonlight-forest](../macros/dungeon/moonlight-forest.yaml) |
| `industrial_ruins` | Industrial Ruins | standard | [industrial-ruins](../macros/dungeon/industrial-ruins.yaml), not tested |
| `transitory_time_space` | Transitory Time Space | sealed_realm | [transitory-time-space](../macros/dungeon/transitory-time-space.yaml), not tested |
| `nadara_volcano` | Nadara Volcano | standard | [nadara-volcano](../macros/dungeon/nadara-volcano.yaml), not tested |
| `man_eating_marsh` | Man-eating Marsh | standard | [man-eating-marsh](../macros/dungeon/man-eating-marsh.yaml), not tested |
| `miglance_labyrinth` | Miglance Labyrinth | standard | [miglance-labyrinth](../macros/dungeon/miglance-labyrinth.yaml), not tested |
| `sakis_dream_world` | Saki's Dream World | standard | [sakis-dream-world](../macros/dungeon/sakis-dream-world.yaml), not tested |
| `tower_of_time` | Tower of Time | standard | [tower-of-time](../macros/dungeon/tower-of-time.yaml), not tested |
| `dragon_palace` | Dragon Palace | standard | [dragon-palace](../macros/dungeon/dragon-palace.yaml), not tested |
| `miglance_castle` | Miglance Castle | standard | [miglance-castle](../macros/dungeon/miglance-castle.yaml), not tested |
| `xeno_domain` | Xeno-Domain | standard | [xeno-domain](../macros/dungeon/xeno-domain.yaml), not tested |
| `mementos` | Mementos | standard | [mementos](../macros/dungeon/mementos.yaml), not tested |
| `corridor_of_time_layers` | Corridor of Time Layers | standard | [corridor-of-time-layers](../macros/dungeon/corridor-of-time-layers.yaml), not tested |
| `another_grave` | Another Grave | standard | [another-grave](../macros/dungeon/another-grave.yaml), not tested |
| `darkrealm_wyrmkings_domain` | Darkrealm - Wyrmking's Domain | standard | [darkrealm-wyrmkings-domain](../macros/dungeon/darkrealm-wyrmkings-domain.yaml), not tested |
| `dream_flower` | Dream Flower | standard | [dream-flower](../macros/dungeon/dream-flower.yaml), not tested |
| `dreamslip_tower_of_time` | Dreamslip Tower of Time | standard | [dreamslip-tower-of-time](../macros/dungeon/dreamslip-tower-of-time.yaml), not tested |
| `edge_of_contradiction` | Edge of Contradiction | standard | [edge-of-contradiction](../macros/dungeon/edge-of-contradiction.yaml), not tested |
| `evils_nest_arena` | Evil's Nest Arena | standard | [evils-nest-arena](../macros/dungeon/evils-nest-arena.yaml), not tested |
| `forgotten_tale_unborn_visions` | Forgotten Tale: Unborn Visions | standard | [forgotten-tale-unborn-visions](../macros/dungeon/forgotten-tale-unborn-visions.yaml), not tested |
| `path_of_avarice` | Path of Avarice | standard | [path-of-avarice](../macros/dungeon/path-of-avarice.yaml), not tested |
| `riftbreaker_ark` | Riftbreaker Ark | standard | [riftbreaker-ark](../macros/dungeon/riftbreaker-ark.yaml), not tested |
| `wyrmrest_isle_dragons_depths` | Wyrmrest Isle - Dragon's Depths | standard | [wyrmrest-isle-dragons-depths](../macros/dungeon/wyrmrest-isle-dragons-depths.yaml), not tested |
| `wyrmrest_isle_quadra_wastes` | Wyrmrest Isle - Quadra Wastes | standard | [wyrmrest-isle-quadra-wastes](../macros/dungeon/wyrmrest-isle-quadra-wastes.yaml), not tested |
| `otherlands_baruoki_area_1` | Otherlands: Baruoki Region. Area 1 | otherlands | [otherlands-baruoki-area-1](../macros/dungeon/otherlands-baruoki-area-1.yaml), not tested |
| `otherlands_elzion_area_1` | Otherlands: Elzion Region. Area 1 | otherlands | [otherlands-elzion-area-1](../macros/dungeon/otherlands-elzion-area-1.yaml), not tested |
| `otherlands_ratle_area_1` | Otherlands: Ratle Region. Area 1 | otherlands | [otherlands-ratle-area-1](../macros/dungeon/otherlands-ratle-area-1.yaml), not tested |
| `mayus_dream_world` | Mayu's Dream World | standard | [mayus-dream-world](../macros/dungeon/mayus-dream-world.yaml), not tested |
| `the_riftbreaker` | The Riftbreaker | standard | [the-riftbreaker](../macros/dungeon/the-riftbreaker.yaml), not tested |
| `tower_of_stars` | Tower of Stars | standard | [tower-of-stars](../macros/dungeon/tower-of-stars.yaml), not tested |
| `otherlands_baruoki_area_2` | Otherlands: Baruoki Region. Area 2 | otherlands | [otherlands-baruoki-area-2](../macros/dungeon/otherlands-baruoki-area-2.yaml), not tested |
| `otherlands_elzion_area_2` | Otherlands: Elzion Region. Area 2 | otherlands | [otherlands-elzion-area-2](../macros/dungeon/otherlands-elzion-area-2.yaml), not tested |
| `otherlands_ratle_area_2` | Otherlands: Ratle Region. Area 2 | otherlands | [otherlands-ratle-area-2](../macros/dungeon/otherlands-ratle-area-2.yaml), not tested |
| `dogma_tower` | Dogma Tower | standard | [dogma-tower](../macros/dungeon/dogma-tower.yaml) |
| `otherlands_baruoki_area_3` | Otherlands: Baruoki Region. Area 3 | otherlands | [otherlands-baruoki-area-3](../macros/dungeon/otherlands-baruoki-area-3.yaml), not tested |
| `otherlands_baruoki_area_4` | Otherlands: Baruoki Region. Area 4 | otherlands | [otherlands-baruoki-area-4](../macros/dungeon/otherlands-baruoki-area-4.yaml), not tested |
| `otherlands_elzion_area_3` | Otherlands: Elzion Region. Area 3 | otherlands | [otherlands-elzion-area-3](../macros/dungeon/otherlands-elzion-area-3.yaml), not tested |
| `otherlands_elzion_area_4` | Otherlands: Elzion Region. Area 4 | otherlands | [otherlands-elzion-area-4](../macros/dungeon/otherlands-elzion-area-4.yaml), not tested |
| `otherlands_ratle_area_3` | Otherlands: Ratle Region. Area 3 | otherlands | [otherlands-ratle-area-3](../macros/dungeon/otherlands-ratle-area-3.yaml), not tested |
| `otherlands_ratle_area_4` | Otherlands: Ratle Region. Area 4 | otherlands | [otherlands-ratle-area-4](../macros/dungeon/otherlands-ratle-area-4.yaml), not tested |
| `beast_kings_castle` | Beast King's Castle | standard | [beast-kings-castle](../macros/dungeon/beast-kings-castle.yaml), not tested |
| `burning_beast_kings_castle` | Burning Beast King's Castle | standard | [burning-beast-kings-castle](../macros/dungeon/burning-beast-kings-castle.yaml) |
| `former_kms_hq` | Former KMS HQ | standard | [former-kms-hq](../macros/dungeon/former-kms-hq.yaml), not tested |
| `ruins_of_rucyana` | Ruins of Rucyana | standard | [ruins-of-rucyana](../macros/dungeon/ruins-of-rucyana.yaml), not tested |
| `snake_liver_damaku` | Snake Liver Damaku | standard | [snake-liver-damaku](../macros/dungeon/snake-liver-damaku.yaml), not tested |
| `proto_eden` | Proto Eden | standard | [proto-eden](../macros/dungeon/proto-eden.yaml), not tested |
| `toto_dreamland` | Toto Dreamland | standard | [toto-dreamland](../macros/dungeon/toto-dreamland.yaml), not tested |
| `antiquity_garulea_continent` | Antiquity Garulea Continent | standard | [antiquity-garulea-continent](../macros/dungeon/antiquity-garulea-continent.yaml), not tested |
| `edax_unigan` | Edax Unigan | standard | [edax-unigan](../macros/dungeon/edax-unigan.yaml), not tested |
| `entrana` | Entrana | standard | [entrana](../macros/dungeon/entrana.yaml), not tested |
| `future_garulea_continent` | Future Garulea Continent | standard | [future-garulea-continent](../macros/dungeon/future-garulea-continent.yaml), not tested |
| `jasmond` | Jasmond | standard | [jasmond](../macros/dungeon/jasmond.yaml), not tested |
| `omegapolis` | Omegapolis | standard | [omegapolis](../macros/dungeon/omegapolis.yaml), not tested |
| `present_garulea_continent` | Present Garulea Continent | standard | [present-garulea-continent](../macros/dungeon/present-garulea-continent.yaml), not tested |
| `underworld` | Underworld | standard | [underworld](../macros/dungeon/underworld.yaml) |
| `mysterious_vortex_warped_cochlea` | Mysterious Vortex - Warped Cochlea | mysterious_vortex | [mysterious-vortex-warped-cochlea](../macros/dungeon/mysterious-vortex-warped-cochlea.yaml), not tested |
| `mysterious_vortex_dust_city` | Mysterious Vortex - Dust City | mysterious_vortex | [mysterious-vortex-dust-city](../macros/dungeon/mysterious-vortex-dust-city.yaml), not tested |
| `mysterious_vortex_isle_of_gospel` | Mysterious Vortex - Isle of Gospel | mysterious_vortex | [mysterious-vortex-isle-of-gospel](../macros/dungeon/mysterious-vortex-isle-of-gospel.yaml), not tested |
| `mysterious_vortex_land_of_ro` | Mysterious Vortex - Land of Ro | mysterious_vortex | [mysterious-vortex-land-of-ro](../macros/dungeon/mysterious-vortex-land-of-ro.yaml), not tested |
| `mysterious_vortex_the_tower_argentauri` | Mysterious Vortex - The Tower Argentauri | mysterious_vortex | [mysterious-vortex-the-tower-argentauri](../macros/dungeon/mysterious-vortex-the-tower-argentauri.yaml), not tested |
| `mysterious_vortex_thundering_fortress` | Mysterious Vortex - Thundering Fortress | mysterious_vortex | [mysterious-vortex-thundering-fortress](../macros/dungeon/mysterious-vortex-thundering-fortress.yaml), not tested |
| `mysterious_vortex_tower_of_selection` | Mysterious Vortex - Tower of Selection | mysterious_vortex | [mysterious-vortex-tower-of-selection](../macros/dungeon/mysterious-vortex-tower-of-selection.yaml), not tested |
| `forest_of_forgetfulness` | Forest of Forgetfulness | standard | [forest-of-forgetfulness](../macros/dungeon/forest-of-forgetfulness.yaml), not tested |
| `hanging_garden` | Hanging Garden | standard | [hanging-garden](../macros/dungeon/hanging-garden.yaml), not tested |
| `astral_ruins` | Astral Ruins | standard | [astral-ruins](../macros/dungeon/astral-ruins.yaml), not tested |
| `burning_kurosagi_castle` | Burning Kurosagi Castle | standard | [burning-kurosagi-castle](../macros/dungeon/burning-kurosagi-castle.yaml), not tested |
| `meigoku` | Meigoku | standard | [meigoku](../macros/dungeon/meigoku.yaml), not tested |
| `what_the_planet_dreamt` | What the Planet Dreamt | standard | [what-the-planet-dreamt](../macros/dungeon/what-the-planet-dreamt.yaml), not tested |
| `homes_lost_atelier` | Home's Lost Atelier | standard | [homes-lost-atelier](../macros/dungeon/homes-lost-atelier.yaml), not tested |
| `ephemeral_time_space` | Ephemeral Time Space | sealed_realm | [ephemeral-time-space](../macros/dungeon/ephemeral-time-space.yaml), not tested |
| `antiquity_zerberiya_continent_crystal` | Antiquity Zerberiya Continent: Crystal | standard | [antiquity-zerberiya-continent-crystal](../macros/dungeon/antiquity-zerberiya-continent-crystal.yaml), not tested |
| `antiquity_zerberiya_continent_shade` | Antiquity Zerberiya Continent: Shade | standard | [antiquity-zerberiya-continent-shade](../macros/dungeon/antiquity-zerberiya-continent-shade.yaml), not tested |
| `antiquity_zerberiya_continent_thunder` | Antiquity Zerberiya Continent: Thunder | standard | [antiquity-zerberiya-continent-thunder](../macros/dungeon/antiquity-zerberiya-continent-thunder.yaml), not tested |
| `city_of_lost_paradise` | City of Lost Paradise | standard | [city-of-lost-paradise](../macros/dungeon/city-of-lost-paradise.yaml), not tested |
| `iscariot` | Iscariot | standard | [iscariot](../macros/dungeon/iscariot.yaml), not tested |
| `sapient_complex_midnight` | Sapient Complex: Midnight | standard | [sapient-complex-midnight](../macros/dungeon/sapient-complex-midnight.yaml), not tested |
| `sea_of_ice` | Sea of Ice | standard | [sea-of-ice](../macros/dungeon/sea-of-ice.yaml) |
| `temporal_surveillance_ship_kairos_blood_ritual_site` | Temporal Surveillance Ship Kairos - Blood Ritual Site | kairos | [temporal-surveillance-ship-kairos-blood-ritual-site](../macros/dungeon/temporal-surveillance-ship-kairos-blood-ritual-site.yaml), not tested |
| `temporal_surveillance_ship_kairos_holy_meadow` | Temporal Surveillance Ship Kairos - Holy Meadow | kairos | [temporal-surveillance-ship-kairos-holy-meadow](../macros/dungeon/temporal-surveillance-ship-kairos-holy-meadow.yaml), not tested |
| `temporal_surveillance_ship_kairos_institute_of_despair` | Temporal Surveillance Ship Kairos - Institute of Despair | kairos | [temporal-surveillance-ship-kairos-institute-of-despair](../macros/dungeon/temporal-surveillance-ship-kairos-institute-of-despair.yaml), not tested |
| `temporal_surveillance_ship_kairos_ruins_of_glory` | Temporal Surveillance Ship Kairos - Ruins of Glory | kairos | [temporal-surveillance-ship-kairos-ruins-of-glory](../macros/dungeon/temporal-surveillance-ship-kairos-ruins-of-glory.yaml), not tested |
| `toto_theater_world` | Toto Theater World | standard | [toto-theater-world](../macros/dungeon/toto-theater-world.yaml) |
