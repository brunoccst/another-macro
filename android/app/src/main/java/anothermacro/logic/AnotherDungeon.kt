package anothermacro.logic

import macroforge.logic.Game
import macroforge.logic.BlockedWalk
import macroforge.logic.MapSweep
import macroforge.logic.Parts

import macroforge.*

import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import kotlin.math.abs

/**
 * One run of an Another Dungeon (data in its macro file's `dungeon:` block, see docs/dungeon-data.md):
 *
 *  1. enter: the "!" over the Another Dungeon door → era tab → the dungeon's label → Hard
 *     (green key) or Very Hard (red key) → Move, or Skip when the user chose to spend a
 *     Cat Express Ticket;
 *  2. every map: follow its fixed path (the dungeon data's `path:`, planned from the map's
 *     layout by `another-macro dungeon-routes`) to each chest and sparkle and open it with the "!"
 *     bubble, fighting the battles on the way (after a battle the walk reads its spot again
 *     and goes on from there, see Route.kt); a map without a path walks its layout looking
 *     at the area map;
 *  3. a chest not found on the way gets a second try, walked to by the area map;
 *  4. a map with `enemies:` not false, whose "The enemies have disappeared" banner hasn't
 *     shown yet, with the `defeat_all` option on: walk back and forth fighting until the
 *     banner shows; then walk to the map's exit and take it;
 *  5. the last map (no layout): sweep it, tapping every "!"; the boss battle gets the boss
 *     skill setup when one is chosen;
 *  6. stop when the run ends, and say so when a White Key was found.
 *
 * A dungeon whose maps are picked at random (`pick:`) has a set of maps, not an order: each map is known by its title,
 * and at its end the doors are read to choose the next one ([DoorChoice]).
 *
 * A map that can be walked back and forth (`free: true`) is never swept: once its stops are done, the way to the next
 * map is searched door by door, and what was found is kept on the phone ([FreeRoute]).
 *
 * Nothing that costs anything is ever confirmed: the "+" beside the panel's counters is
 * never tapped, and any purchase offer stops the run.
 */
object AnotherDungeon {
    data class MapSpec(val names: List<String>, val layout: AreaNav.Layout?, val chests: List<Point>, val exit: Point?, val boss: Boolean, val arrival: Point? = null, val chestsCount: Int = 0,
                       /** The fixed walk: one leg per chest (in order), then the exit. */
                       val path: List<Route.Leg>? = null,
                       /** Stairs that need an item the player owns (`item_links:`, by item), and the path planned with each item's (`path_<item>:`). */
                       val shortcuts: Map<String, List<AreaNav.Link>> = emptyMap(),
                       val shortcutPaths: Map<String, List<Route.Leg>> = emptyMap(),
                       /** The item stairs that are part of [layout]: those of the items owned ([owning]). */
                       val itemLinks: List<AreaNav.Link> = emptyList(),
                       /** False: the map is never cleared (the dungeon data's `enemies: false`). */
                       val enemies: Boolean = true,
                       /** A small map done by fixed steps instead of a layout: "bubble", "gate" (a "!" that travels on, Yes), "yes" (Yes to the travel question a flick opened), "U"/"D", "L 1000"/"R 1000", "chest L" (walk until the chest's "!"), "boss L" (walk to the boss). */
                       val steps: List<String>? = null,
                       /** Items picked up from the ground (sparkles): stops on the path, tapped when they show. */
                       val sparkles: List<Point> = emptyList(),
                       /** The sparkles are read off the area map's bag icons on arrival instead of the path's fixed stops. */
                       val sparkleIcons: Boolean = false,
                       /** Fish to harpoon (the area map's fish icons) and bait jars to empty (its jar icons): stops on the path. */
                       val fish: List<Point> = emptyList(),
                       val jars: List<Point> = emptyList(),
                       /** The way on is walking off the screen's edge at [exit] (no sign). */
                       val exitWalk: Boolean = false,
                       /** This map's area map scrolls up and down with the party (see [Spec.areaMapScrolls]). */
                       val scrolls: Boolean = false,
                       /** The view stops before a street's end on this map (see [Route.cameraEdge]). */
                       val cameraEdge: Boolean = false,
                       /** Only this sign template counts as the exit (another sign may sit nearer). */
                       val exitSign: String? = null,
                       /** This area map's zoom against walk.yaml's: the same hold walks this many times the table's distance on it. */
                       val walkScale: Double = 1.0,
                       /** [walkScale] is stored in the data, so measured (never guessed): a followed spot is trusted further. */
                       val scaleMeasured: Boolean = false,
                       /** How far the party really walks against the hold table's distance on this map (a fit, learned further during the run); used by dungeons with `minimap: false`. */
                       val walkFit: Double = 1.0,
                       /** How long a run of this map should take, in seconds, from a recording of a run played by hand (the dungeon data's `par:`); 0 = none. The run's outcome names a map that took over 1.5 times it. */
                       val parSec: Int = 0,
                       /** A side trip that shows only some runs: a door icon on the area map near [Portal.sign] (read with the sparkles). */
                       val portal: Portal? = null,
                       /** The area-map icon template (a file name in templates/another_dungeon/) the sparkles are read off, instead of the bag; drawn on the street itself. */
                       val sparkleIcon: String? = null,
                       /** Fixed steps run once the party stands at [exit] (after the walk there), instead of looking for the exit's ground arrow. */
                       val exitSteps: List<String>? = null,
                       /** Stored moves ("W x", "U x") from the arrival spot to the exit spot, walked with map looks before each climb; replaces the timed `exit` leg of the path. */
                       val exitMoves: List<Pair<Boolean?, Double>> = emptyList(),
                       /** The sparkles are medal spots of a mission: after each one the mission is checked, and the rest are left out once it is done. */
                       val missionSparkles: Boolean = false,
                       /** Street gaps the area map draws as one street: (row y, from x, to x), cut out of every layout of this map (the dungeon data's `gaps:`). */
                       val gaps: List<Triple<Double, Double, Double>> = emptyList(),
                       /** A map the party comes into at one of several starts (`starts:`), each a whole map of its own; the arrival look picks one ([pickStart]). */
                       val starts: List<MapSpec> = emptyList(),
                       /** Lone "!" icons of the area map answered in earlier runs: (x, y, answer kind), the dungeon data's `lone_icons:`. The hologram search tries unknown icons first. */
                       val loneIcons: List<Triple<Double, Double, String>> = emptyList(),
                       /** The map's warp statues (the dungeon data's `statues:`): each one's entry name in the statue's list and its street spot. A target nearer another statue is reached by it. */
                       val statues: List<Statue> = emptyList(),
                       /** Medal legs planned the same in several runs (the dungeon data's `known_legs:`): walked from the stored moves without a map look. */
                       val knownLegs: List<KnownLeg> = emptyList(),
                       /** The medal mission's fixed tour (the dungeon data's `medal_tour:`): the medal spots are the same every run, so one look tells the active ones and stored walks go there. */
                       val medalTour: FixedTour? = null,
                       /** The same for the chest mission (`chest_tour:`): the chest sacks are the same every run. */
                       val chestTour: FixedTour? = null,
                       /** The Mimic hunt (`mimic_tour:`): every triangle spot of the area map, walked in a stored order until the book's count is reached. */
                       val mimicTour: FixedTour? = null,
                       /** The enemy mission (`enemy_tour:`, "defeat the enemies that block the path"): the same over every field-enemy spot (white star with "!"). */
                       val enemyTour: FixedTour? = null,
                       /** The Horror mission (`horror_tour:`): the same over the spots the Horrors patrol. */
                       val horrorTour: FixedTour? = null,
                       /** How this map's chest sacks are looked for when the default look misses them (`bag_icon:`). */
                       val bagLook: BagLook? = null,
                       /** The hologram mission's tour: every candidate "!" in the stored order of the entry statue, the dungeon data's `holo_tour:`. */
                       val holoTour: FixedTour? = null,
                       /** Horrors to fight (the dungeon data's `horrors:`, a map can have several): stops of [horrorPath], used only with the option `hunt_horrors`. */
                       val horrors: List<Point> = emptyList(),
                       /** The path planned with the Horrors as stops (`horror_path:`); [path] stays the route without them. */
                       val horrorPath: List<Route.Leg>? = null,
                       /** [path] and [horrorPath] planned without the sparkle stops (`path_no_sparkles:`, `horror_path_no_sparkles:`), walked when sparkles are not collected. */
                       val barePath: List<Route.Leg>? = null,
                       val bareHorrorPath: List<Route.Leg>? = null,
                       /** The Lab's Souvenir Sams as fixed stops west of the stair wall, then the exit door (the dungeon data's `sam_tour:`). */
                       val samTour: SamTour? = null,
                       /** No run has confirmed this map's stored data (`unchecked: true`): it is lined up with the area map on arrival and every repeat is capped ([CarefulRun]). */
                       val unchecked: Boolean = false,
                       /** Ways off the map that the source does not tell apart (`ways:`): the one the party comes in at is the arrival; of two the other is the exit, of more the run tries them ([WaySearch]). */
                       val ways: List<Point> = emptyList(),
                       /** Two ways, one of them a "!" that asks (`search_ways:`): tried like three or more. */
                       val searchWays: Boolean = false,
                       /** The positions are pixels of the wiki's drawing (`units: picture`): nothing is walked until the first look has placed them. */
                       val picture: Boolean = false,
                       /** Boss spots on a map of a dungeon with several bosses (`bosses:`): stops of the path, each "!" pressed only there. */
                       val bosses: List<Point> = emptyList(),
                       /** The spots at the end of this map where a route is picked (the dungeon data's `choice:`); [choiceCount] is how many choices are drawn. */
                       val choice: List<Point> = emptyList(),
                       val choiceCount: Int = choice.size,
                       /** The map holds chests whose places are not known (`chests_unknown:`): an unchecked map with streets is searched for them ([ChestSearch]). */
                       val chestsUnknown: Boolean = false,
                       /** What the map of a `pick:` dungeon is for: "start", "chest", "sparkle", "safe" or "boss". */
                       val group: String? = null,
                       /** The doors of a `pick:` dungeon's map: each leads on, where is read on the spot (`exits:`). */
                       val exits: List<Point> = emptyList(),
                       /** The boss of this map, in a dungeon with several boss maps (`boss_name:`). */
                       val bossName: String? = null,
                       /** The map can be walked back and forth (`free:`): never swept; its way on is searched ([FreeRoute]). */
                       val free: Boolean = false,
                       /** A free map's doors (`doors: [{at, to}]`). */
                       val doors: List<FreeRoute.Way> = emptyList(),
                       /** The ends of the live streets that are tried for doors too (`door_ends:`): "left", "right" or "both". */
                       val doorEnds: String? = null,
                       /** Chests behind a door on their street (`side_rooms:`), taken through the room ([takeRoomChest]). */
                       val sideRooms: List<SideRoom> = emptyList(),
                       /** The statues' stored starts were never measured (`measure_start: true`): each is checked by one look ([measuredStart]). */
                       val measureStart: Boolean = false,
                       /** A room of waves (`trap_room:`), worked by the steps "sacks" and "waves" ([TrapRoom]). */
                       val trap: TrapRoom.Room? = null,
                       /** A combat area's door in the entrance, as the hold to it from the middle (`door:`, "L 1100"; [LostSector]). */
                       val door: String? = null) {
        /** The way on is found by trying ([WaySearch]). */
        val searches get() = ways.size >= 3 || searchWays && ways.size == 2
        /** The same map with the stairs of the [owned] items, and the path planned with them. */
        fun owning(owned: Set<String>): MapSpec {
            val started = copy(starts = starts.map { it.owning(owned) })
            val got = shortcuts.filterKeys { it in owned }
            val l = layout
            if (got.isEmpty() || l == null) return started
            val extra = got.values.flatten()
            return started.copy(layout = l.with(links = l.links + extra), itemLinks = extra,
                path = got.keys.firstNotNullOfOrNull { shortcutPaths[it] } ?: path)
        }
        /** The same map drawn [dx] further right. */
        fun shifted(dx: Double) = copy(
            layout = layout?.let { l -> AreaNav.Layout(l.segs.map { it.copy(x1 = it.x1 + dx, x2 = it.x2 + dx) }, l.links.map { it.copy(x = it.x + dx) }, l.slopes.map { it.copy(x1 = it.x1 + dx, x2 = it.x2 + dx) }, l.warps.map { it.copy(x1 = it.x1 + dx, x2 = it.x2 + dx) }) },
            gaps = gaps.map { Triple(it.first, it.second + dx, it.third + dx) },
            chests = chests.map { Point(it.x + dx, it.y) }, exit = exit?.let { Point(it.x + dx, it.y) },
            sparkles = sparkles.map { Point(it.x + dx, it.y) },
            portal = portal?.let { it.copy(sign = Point(it.sign.x + dx, it.sign.y), at = Point(it.at.x + dx, it.at.y)) },
            fish = fish.map { Point(it.x + dx, it.y) }, jars = jars.map { Point(it.x + dx, it.y) },
            horrors = horrors.map { Point(it.x + dx, it.y) },
            ways = ways.map { Point(it.x + dx, it.y) },
            bosses = bosses.map { Point(it.x + dx, it.y) },
            choice = choice.map { Point(it.x + dx, it.y) },
            exits = exits.map { Point(it.x + dx, it.y) },
            doors = doors.map { it.copy(at = Point(it.at.x + dx, it.at.y)) },
            sideRooms = sideRooms.map { it.copy(chest = Point(it.chest.x + dx, it.chest.y), doorX = it.doorX + dx) },
            trap = trap?.map { Point(it.x + dx, it.y) },
        )
        /** The same map drawn where [f] puts it (a first run's line-up with the area map). */
        fun fitted(f: CarefulRun.Fit) = copy(
            layout = layout?.let { f.layout(it) },
            gaps = gaps.map { Triple(f.y(it.first), f.x(it.second), f.x(it.third)) },
            chests = chests.map { f.at(it) }, exit = exit?.let { f.at(it) }, arrival = arrival?.let { f.at(it) },
            sparkles = sparkles.map { f.at(it) }, fish = fish.map { f.at(it) }, jars = jars.map { f.at(it) },
            horrors = horrors.map { f.at(it) }, ways = ways.map { f.at(it) }, bosses = bosses.map { f.at(it) }, choice = choice.map { f.at(it) },
            exits = exits.map { f.at(it) },
            doors = doors.map { it.copy(at = f.at(it.at)) },
            statues = statues.map { Statue(it.name, f.at(it.at)) },
            portal = portal?.let { it.copy(sign = f.at(it.sign), at = f.at(it.at)) },
            sideRooms = sideRooms.map { it.copy(chest = f.at(it.chest), doorX = f.x(it.doorX)) },
            trap = trap?.map { f.at(it) },
            // a drawing's own scale says nothing about how far a hold walks: only a stored, measured walk_scale does
            walkScale = if (picture) walkScale else walkScale * f.scale,
            picture = false,
        )
    }
    /** The sizes (against the asset) and the lowest score of a chest sack look. */
    data class BagLook(val sizes: List<Double>, val min: Double)

    /** A chest behind a door: its stored spot [chest] (one of `chests`) and the door's x [doorX] on the same street. */
    data class SideRoom(val chest: Point, val doorX: Double, val dir: Int = -1)

    data class Spec(
        val id: String, val name: String, val era: String, val boss: String, val maps: List<MapSpec>,
        /** A place on the era's map that opens a smaller map holding the dungeon's label. */
        val area: String? = null,
        /** The label's first line when the game wraps the name. */
        val label: String? = null,
        /** Every look at the area map lines the layout up with the streets it shows. */
        val areaMapScrolls: Boolean = false,
        /** A walk's first second may look still on screen: no late-start correction. */
        val cameraLags: Boolean = false,
        /** Keys one run takes (the dungeon data's `key_cost`). */
        val keyCost: Int = 1,
        /** Characters the party must hold to enter (the dungeon data's `requires`). */
        val requires: List<String> = emptyList(),
        /** False: the party is never read on the minimap in this dungeon (its read has no separation there); walks go by the hold table and screen anchors. */
        val minimap: Boolean = true,
        /** On maps whose area map scrolls, the minimap is read only within this (x) of where the party can be; null = not read there. */
        val minimapJump: Double? = null,
        /** False: no run has confirmed this dungeon's data (`tested: false`): one run per start, whatever the runs options say. */
        val tested: Boolean = true,
        /** The key colour a Very Hard run takes (the dungeon data's `very_hard_key`). */
        val veryHardKey: String = "red",
        /** Cat Express Tickets one skip takes (the dungeon data's `ticket_cost`). */
        val ticketCost: Int = 1,
        /** The route this run takes (a `routes:` key), and each route's words (what names it on screen). */
        val route: String? = null,
        val routes: Map<String, List<String>> = emptyMap(),
        /** Maps picked at random between the start and the boss (`pick: {maps: n}`); 0 = the maps are walked in order. */
        val pick: Int = 0,
        /** Items only this dungeon pays with (`currency:`): no door question naming one is answered Yes. */
        val currency: List<String> = emptyList(),
        /** A selection map behind the door (`portal: {words:}`): what names the portal to this dungeon there. Empty: none. */
        val portal: List<String> = emptyList(),
        /** The `areas:` key this run's maps come from (null: the default area), and all of its keys. */
        val areaKey: String? = null,
        val areaKeys: List<String> = emptyList(),
        /** The dungeon is picked on a ship the door leads to (`ship:`), with the option `level`; null = the door enters it. */
        val ship: Ship? = null,
        /** The data was drafted from a knowledge page (it has a `tested:` key, true or false). */
        val drafted: Boolean = false,
        /** `decline_boxes: true`: a Yes/No box after a "!" that no rule knows is answered No (and logged). */
        val declineBoxes: Boolean = false,
        /** The variations of a dungeon that is one large map picked at random (`layouts:`); the step "rucyana" finds which. Its boss question rule is off. */
        val layouts: List<Rucyana.Variant> = emptyList(),
        /** `clock: true`: the screen shows a clock; it is noted at every map and told in the run outcome ([Trial]). */
        val clock: Boolean = false,
        /** `trader: true`: someone offers an exchange for the dungeon's currency; it is closed, never taken. */
        val trader: Boolean = false,
        /** The taken route's walk from the arrival spot to its painting (`enter:`) and its level (`level:`), for the step "painting". */
        val enter: List<String> = emptyList(),
        val paintingLevel: String = "",
        /** The short walks tried around the painting's spot, in ms, + right (`search:`); null = the usual ones. */
        val paintingSearch: List<Long>? = null,
        /** What the taken route's painting asks to pay (`entry:`); null = nothing. Paid only with the option `pay_entry`. */
        val entryFee: Fee? = null,
        /** What the taken route's painting waits for in the story (`needs:`); null = nothing. */
        val needs: Needs? = null,
        /** The score of each kill (`score:`), for the run outcome; null = none counted. */
        val score: LostSector.Score? = null,
        /** The route's own boss skills by party slot (`boss_skills:`), used when `boss_setup` is off. */
        val bossSkills: Map<Int, String> = emptyMap(),
    ) {
        /** The boss stops of a dungeon with several bosses; 0 = one boss, or none. */
        val bossStops get() = maps.sumOf { it.bosses.size }
        /** The colour of the keys a run of plan entry [key] ("green" = Hard, "red" = Very Hard) spends. */
        fun colour(key: String) = if (key == "red") veryHardKey else "green"
    }

    /** An entry price: [amount] of [currency]. */
    data class Fee(val currency: String, val amount: Int,
                   /** Other names the game's question uses for [currency] (`asked_as:`). */
                   val askedAs: List<String> = emptyList())

    /** A painting open only once [story] is finished: the macro option [option] says it is. */
    data class Needs(val option: String, val story: String)

    /** Where a dungeon is picked after the door: the ship's title banner and the words that name the dungeon there. */
    data class Ship(val title: String, val words: List<String>)

    private const val BUBBLE = "field_interact_bubble"
    /** A teleporter search: this many short walks of this long. */
    private const val TELEPORT_STEPS = 18
    private const val TELEPORT_HOLD = 450L
    /** The entrance room's search: this many short walks. */
    private const val ENTRANCE_STEPS = 30
    /** A walk to a street's wall: this many holds of this long at most. */
    private const val WALL_HOLD = 4000L
    private const val WALL_HOLDS = 4
    /** A short step to or from the central room's stair. */
    private const val STAIR_STEP = 800L
    /** An enemy that blocks a street is walked to this far short, then stepped toward this often. */
    private const val BLOCKER_SHORT = 0.008
    private const val BLOCKER_TRIES = 4
    /** Street ends of the Secret Factory where a medal sparkle was found though no hand icon showed (why: docs/knowledge-base/dungeons/toto-theater-world.md). */
    private val KNOWN_MEDAL_ENDS = listOf(Point(0.660, 0.660))
    private const val HOLOGRAM_ICON = "templates/another_dungeon/area_map_excl.png"
    /** A sparkle's bag icon on the area map. */
    private const val BAG_ICON = "templates/another_dungeon/area_map_bag.png"
    private const val BAG_MIN = 0.75
    /** A seen start further than this from the stored one (area-map fraction of x) replaces it ([measuredStart]). */
    private const val START_OFF = 0.01
    /** The option `world` when unset: the world the dungeon's own maps are. */
    private const val DEFAULT_WORLD = "Secret Factory"
    private val CORNERS = listOf("Northwest", "Northeast", "Southwest", "Southeast")
    /** With a map's own bag look: the item icons of the top row are left out. */
    private const val BAG_TOP = 0.12

    /** The chest sacks of the area map frame [f] with [ms]'s own look (`bag_icon:`), else the default one; the right-hand panel left out. */
    private fun findBags(ctx: Context, f: Frame, ms: MapSpec, looser: Double = 0.0): List<Point> {
        val look = ms.bagLook
        val hits = AreaNav.findIcons(ctx, f, BAG_ICON, min = (look?.min ?: BAG_MIN) - looser, sizes = look?.sizes ?: AreaNav.ICON_SIZES)
        return hits.filter { it.x < ICON_MAP_RIGHT && (look == null || it.y > BAG_TOP) }
    }
    /** The area map's door icon (two arrows), a way to another map. */
    private const val DOOR_ICON = "templates/another_dungeon/area_map_door.png"
    /** How far above its spot on the street the bag icon is drawn (area-map fraction). */
    private const val BAG_ABOVE = 0.027
    /** The bubble's inside only, for bright or busy backgrounds. */
    private const val BUBBLE_CORE = "field_interact_bubble_core"
    /** The bubble's inside, looked for only in the Research Lab's Sam band, with no dim check (a pink machine behind it passes). */
    private const val BUBBLE_LAB = "field_interact_bubble_core_lab"
    /** The star of a portrait box (Rucyana.kt), and the part of the screen all of the box's buttons lie in. */
    private const val STAR = "picture_star"
    private val STAR_AREA = Region(0.28, 0.40, 0.37, 0.37)
    /** The whole "!" bubble as it shows over a Lab Sam, cut on the phone (2026-12-21); the other bubble templates missed it there. */
    private const val BUBBLE_SAM = "field_interact_bubble_sam"
    /** Where the party's leader stands on the screen after the Lab's stored hold east from the guide's wall: the door's "!" is the one nearest. */
    private const val DOOR_X = 0.45
    /** The signs of a side room's door; the sign's y splits the way in (above) from the way out (below). */
    private val ROOM_SIGNS = listOf("door_sign", "door_sign_round", "door_sign_light")
    private const val ROOM_SIGN_Y = 0.55
    private const val ROOM_SIGN_X = 0.2
    /** A side room's walk: one short hold, and how many of them to the left before the right is tried. */
    private const val ROOM_STEP_MS = 400L
    private const val ROOM_STEPS = 8
    /** How far the walk into a street's end goes when a chest there shows no "!" (the wall stops the party). */
    private const val WALL_PUSH = 0.03
    /** The bubble drawn small, for a map shown zoomed out. */
    private const val BUBBLE_SMALL = "field_interact_bubble_small"
    /** The round bubble with a jar icon shown over a bait jar when the party stands by it. */
    private const val JAR_BUBBLE = "field_jar_bubble"
    /** How far the party walks each way while clearing a map's enemies (area-map units). */
    private const val GRIND_SPAN = 0.09
    /** Placing a drawing by walking: one hold (map units), the most holds to one end, and the most stairs tried. */
    private const val PLACE_STEP = 0.06
    private const val PLACE_STEPS = 10
    private const val PLACE_STAIRS = 6
    private const val PLACE_LOOKS = 3
    private const val DRAFTED_END = 0.016
    /** An exit this close to a drawn end is pushed on into the wall when its sign does not show at its spot. */
    private const val DRAFTED_EXIT_END = 0.036
    private const val BOSS_STEPS = 48
    /** A room of waves: walks with no battle before the run stops. */
    private const val QUIET_WALKS = 16
    /** The step "door": walks of half a second tried before giving up. */
    private const val DOOR_WALKS = 16
    /** The painting's stair: the walk before each flick (ms; + is right). */
    private val STAIR_NUDGES = listOf(0L, -150L, 300L, -450L)
    private const val OUT_TRIES = 3
    /** Most talk boxes tapped through at a painting or with the trader. */
    private const val TALK_BOXES = 8
    /** How much longer a chest's banner is waited for. */
    private const val BANNER_MS = 3000L
    /** Walks by the area map toward one spot that may fail before it is given up. */
    private const val WALK_TRIES = 2
    /** Before stairs the minimap's spot replaces the followed one when this far off; on a map with a measured scale, the second. */
    private const val MINIMAP_OFF = 0.003
    private const val MINIMAP_OFF_MEASURED = 0.008
    /** On a map measuring its walk scale: a read this far (map x) from the followed spot is still the party... */
    private const val SCALE_REACH = 0.12
    /** ...and a walk read this far short of (or past) its aim gets another hold, at most [SCALE_HOLDS] in all. */
    private const val SCALE_REST = 0.006
    private const val SCALE_HOLDS = 3
    /** A stop the followed spot is farther off than this gets one closing walk. */
    private const val CLOSING_OFF = 0.004
    /** Stairs tries in all, and how far off its aimed spot a try's stop may be before the try counts as no offset used. */
    private const val STAIRS_TRIES = 7
    private const val STAIRS_OFF_TARGET = 0.004

    /**
     * Words that mean the game wants something bought (game.yaml's safety words): never tap on,
     * cancel and stop. "buy " is left out on purpose (talk in dungeons uses it without a sale).
     */
    private fun buyWords(ctx: Context) = Game.of(ctx).buyWords.filter { it.trim() != "buy" }

    /** Words that show a screen lists what the party was given (a dungeon's rewards), not what is for sale. */
    private val RESULT_SCREEN_WORDS = listOf("congratulations", "obtained dungeon items", "another bonus")

    /**
     * The safety word that makes [all] (the screen text, normalised) a purchase screen, or null.
     * Purchase words always count. Premium-currency words are left out on a rewards screen
     * (game.yaml reward_words, or a result heading), where they are only item names.
     */
    internal fun purchaseHit(purchase: List<String>, premium: List<String>, reward: List<String>, all: String): String? {
        purchase.firstOrNull { it.trim() != "buy" && it in all }?.let { return it }
        val rewardScreen = (reward + RESULT_SCREEN_WORDS).any { w -> Ocr.norm(w).let { it.isNotEmpty() && it in all } }
        return if (rewardScreen) null else premium.firstOrNull { it in all }
    }

    internal fun purchaseHit(ctx: Context, all: String): String? =
        Game.of(ctx).let { purchaseHit(it.purchaseWords, it.premiumWords, it.rewardWords, all) }

    /**
     * The dungeon the macro [macro] runs: its file's `dungeon:` block (the macro running the step
     * names itself), with the chest area its `area` option picks.
     */
    fun spec(ctx: Context, macro: String, area: String? = area(ctx.params)): Spec {
        val file = ctx.findMacro(macro) as? FlowScenario ?: throw IllegalArgumentException("no macro '$macro' to read the dungeon from")
        val data = dungeonOf(file.spec, macro)
        if (area != null && !ctx.params["area"].isNullOrBlank() && (data["areas"] as? Map<*, *>)?.containsKey(area) != true) MacroLog.i("area '$area': the dungeon's own data")
        val dungeon = owning(spec(data, macro, area, route(ctx.params)), ownedItems(ctx.params))
        // the option `hunt_horrors`: the maps that have Horrors walk the path planned with them (off: the path without them, unchanged)
        val horrors = huntsHorrors(ctx)
        // sparkles not collected: the maps that have a path planned without their stops walk it
        val bare = !collects(ctx, "sparkles") || sparklesGone(ctx, dungeon.name)
        return dungeon.copy(maps = dungeon.maps.map { m ->
            val path = if (horrors && m.horrorPath != null) (if (bare) m.bareHorrorPath ?: m.horrorPath else m.horrorPath)
                else if (bare) m.barePath ?: m.path else m.path
            if (path === m.path) m else m.copy(path = path)
        })
    }

    /** The items the player says they own: the options `own_<item>` that are on. */
    internal fun ownedItems(params: Map<String, String>): Set<String> =
        params.filter { (k, v) -> k.startsWith(OWN) && v.trim() == "true" }.keys.map { it.removePrefix(OWN) }.toSet()

    /** [spec] with the stairs and routes of the [owned] items. */
    internal fun owning(spec: Spec, owned: Set<String>): Spec =
        if (owned.isEmpty()) spec else spec.copy(maps = spec.maps.map { it.owning(owned) }, layouts = spec.layouts.map { it.owning(owned) })

    private const val OWN = "own_"

    /** Whether the box at a shortcut asks about opening it (nothing named to be paid or used up). */
    internal fun opensShortcut(words: String): Boolean {
        val t = Ocr.norm(words)
        return !Price.refuses(words) && !AreaNav.spends(words) && "firework" !in t &&
            listOf("hammer", "smash", "break", "crack", "wall").any { it in t }
    }

    // "gone2": flags written before a stop needed the party seen on it are not trusted
    private fun goneKey(dungeon: String) = "sparkles.gone2.$dungeon"

    /**
     * Whether a run may remember that a dungeon's stored sparkle stops show nothing: a whole run, at least 5 stops, none
     * with a light, and the party seen on each ([unconfirmed] counts the dark stops where it was not).
     */
    internal fun sparklesAllDark(partial: Boolean, stops: Int, lit: Int, unconfirmed: Int): Boolean =
        !partial && stops >= 5 && lit == 0 && unconfirmed == 0

    /** A party seen this close to a sparkle's spot (area map widths, rows) stands on it (a position read can be 0.01 off). */
    internal fun onSparkleSpot(party: Point?, at: Point): Boolean =
        party != null && abs(party.x - at.x) <= SPARKLE_SEEN_ON && abs(party.y - at.y) <= 0.05

    /**
     * An earlier run of [dungeon] saw no sparkle at any of its stored stops (why: docs/knowledge-base/dungeons/sea-of-ice.md):
     * they are left out until the option `sparkles_recheck` is on, or a later look finds one.
     */
    private fun sparklesGone(ctx: Context, dungeon: String): Boolean =
        ctx.params["sparkles_recheck"]?.trim()?.lowercase() !in setOf("1", "true", "yes", "on", "y") &&
            runCatching { ctx.store.get(goneKey(dungeon)) == "1" }.getOrDefault(false)

    /** The macro option `hunt_horrors` (off unless switched on): fight the Horrors a map's data lists. */
    internal fun huntsHorrors(ctx: Context): Boolean =
        ctx.params["hunt_horrors"]?.trim()?.lowercase()?.let { it in setOf("1", "true", "yes", "on", "y") } ?: false

    /**
     * A hunt [mission] still open that no stored tour of this map took: the run stops. A hunt whose tour ended the mission
     * ([accomplished], or [done] on the book's first read) goes on to the exit.
     */
    internal fun huntHasNoTour(mission: String?, done: Boolean, accomplished: Boolean): Boolean =
        mission in setOf("mimic", "horror", "enemy") && !done && !accomplished

    /**
     * The `area` option, else the option `world`, as an `areas:` key ("Demon's Den" -> "demon_s_den"), or null. A value no
     * `areas:` key matches (the default world) is the dungeon's own data.
     */
    internal fun area(params: Map<String, String>): String? = areaKey(params["area"]) ?: areaKey(params["world"])

    private fun areaKey(value: String?): String? =
        value?.trim()?.lowercase()?.replace(Regex("[^a-z0-9]+"), "_")?.trim('_')?.takeIf { it.isNotEmpty() }

    /** The `dungeon:` block of a parsed macro file. */
    @Suppress("UNCHECKED_CAST")
    internal fun dungeonOf(macroFile: Map<String, Any?>, macro: String): Map<String, Any?> =
        macroFile["dungeon"] as? Map<String, Any?> ?: throw IllegalArgumentException("the macro '$macro' has no dungeon: block")

    /** The dungeon in the text of the macro file [macro] (also read by the app's "How it works": HowItWorks.kt). */
    @Suppress("UNCHECKED_CAST")
    fun spec(macroText: String, macro: String, area: String? = null, route: String? = null): Spec =
        spec(dungeonOf(Load(LoadSettings.builder().build()).loadFromString(macroText) as Map<String, Any?>, macro), macro, area, route)

    /** The `route` option as a `routes:` key, or null. */
    internal fun route(params: Map<String, String>): String? = params["route"]?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }

    /**
     * The dungeon from a macro's `dungeon:` block [data]. A hub dungeon's other chest area [area]
     * (`areas:` key) replaces the keys it sets (its boss and maps); an area it doesn't list is the
     * dungeon's own (its default area). A dungeon with `routes:` has the maps they share in `maps:`;
     * the route [route] (none or unknown: the first listed) adds its maps and names the boss.
     */
    @Suppress("UNCHECKED_CAST")
    fun spec(data: Map<String, Any?>, id: String, area: String? = null, route: String? = null): Spec {
        val areas = data["areas"] as? Map<String, Any?> ?: emptyMap()
        val own = area?.let { areas[it] } as? Map<String, Any?>
        val routes = data["routes"] as? Map<String, Map<String, Any?>> ?: emptyMap()
        val taken = route?.takeIf { it in routes } ?: routes.keys.firstOrNull()
        val picked = taken?.let { routes.getValue(it) }
        val d = data - "areas" - "routes" + own.orEmpty() + (if (picked == null) emptyMap() else mapOf(
            "boss" to picked["boss"],
            "maps" to (data["maps"] as List<Any?>) + (picked["maps"] as List<Any?>),
        ))
        fun nums(v: Any?) = (v as? List<*>)?.map { (it as Number).toDouble() }
        fun lists(v: Any?) = (v as? List<*>)?.mapNotNull { nums(it) } ?: emptyList()
        // stored moves "W x" (walk to x), "X x" (walk to x and clear the "!" there: a blockage, answered with the tool), "U x" / "D x" (climb up / down at x)
        fun parseMoves(v: Any?): List<Pair<Boolean?, Double>> = (v as? List<*>)?.mapNotNull { mv ->
            val w = mv.toString().trim().split(Regex("\\s+"))
            val x = w.getOrNull(1)?.toDoubleOrNull() ?: return@mapNotNull null
            when (w[0].uppercase()) { "W" -> null to x; "X" -> null to (x + AreaNav.CLEAR); "U" -> true to x; "D" -> false to x; else -> return@mapNotNull null }
        } ?: emptyList()
        fun parseMap(m: Map<String, Any?>): MapSpec {
            val segs = lists(m["segs"]).map { AreaNav.Seg(it[0], it[1], it[2]) }
            val links = lists(m["links"]).map { AreaNav.Link(it[0], it[1], it[2]) }
            val slopes = lists(m["slopes"]).map { AreaNav.Slope(it[0], it[1], it[2], it[3]) }
            val shortcuts = (m["item_links"] as? Map<String, Any?>)?.mapValues { (_, v) -> lists(v).map { AreaNav.Link(it[0], it[1], it[2]) } } ?: emptyMap()
            fun legs(v: Any?) = (v as? List<*>)?.mapNotNull { (it as? List<*>)?.let { leg -> Route.parseLeg(leg) } }?.takeIf { it.isNotEmpty() }
            val warps = lists(m["warps"]).map { AreaNav.Warp(it[0], it[1], it[2], it[3]) }
            return MapSpec(
                (m["names"] as List<*>).map { it.toString() },
                if (segs.isEmpty()) null else cutGaps(AreaNav.Layout(segs, links, slopes, warps), lists(m["gaps"]).map { Triple(it[0], it[1], it[2]) }),
                lists(m["chests"]).map { Point(it[0], it[1]) },
                nums(m["exit"])?.let { Point(it[0], it[1]) },
                m["boss"] == true,
                nums(m["arrival"])?.let { Point(it[0], it[1]) },
                (m["chests_count"] as? Number)?.toInt() ?: 0,
                legs(m["path"]),
                shortcuts = shortcuts,
                shortcutPaths = shortcuts.keys.mapNotNull { item -> legs(m["path_$item"])?.let { item to it } }.toMap(),
                itemLinks = emptyList(),
                m["enemies"] != false,
                (m["steps"] as? List<*>)?.map { it.toString() },
                lists(m["sparkles"]).map { Point(it[0], it[1]) },
                m["sparkle_icons"] == true,
                lists(m["fish"]).map { Point(it[0], it[1]) },
                lists(m["jars"]).map { Point(it[0], it[1]) },
                m["exit_walk"] == true,
                m["area_map_scrolls"] == true,
                m["camera_edge"] == true,
                m["exit_sign"]?.toString(),
                (m["walk_scale"] as? Number)?.toDouble() ?: 1.0,
                scaleMeasured = m["walk_scale"] is Number,
                walkFit = (m["walk_fit"] as? Number)?.toDouble() ?: 1.0,
                parSec = (m["par"] as? Number)?.toInt() ?: 0,
                portal = (m["portal"] as? Map<String, Any?>)?.let { p ->
                    val sign = nums(p["sign"]) ?: return@let null
                    val at = nums(p["at"]) ?: return@let null
                    Portal(Point(sign[0], sign[1]), Point(at[0], at[1]), p["what"]?.toString() ?: "portal")
                },
                sparkleIcon = m["sparkle_icon"]?.toString(),
                exitSteps = (m["exit_steps"] as? List<*>)?.map { it.toString() },
                exitMoves = parseMoves(m["exit_moves"]),
                missionSparkles = m["mission_sparkles"] == true,
                gaps = lists(m["gaps"]).map { Triple(it[0], it[1], it[2]) },
                starts = (m["starts"] as? List<*>)?.map { @Suppress("UNCHECKED_CAST") parseMap(it as Map<String, Any?>) } ?: emptyList(),
                loneIcons = (m["lone_icons"] as? List<*>)?.mapNotNull { e ->
                    val l = e as? List<*> ?: return@mapNotNull null
                    if (l.size < 3) return@mapNotNull null
                    Triple((l[0] as? Number)?.toDouble() ?: return@mapNotNull null, (l[1] as? Number)?.toDouble() ?: return@mapNotNull null, l[2].toString())
                } ?: emptyList(),
                knownLegs = (m["known_legs"] as? List<*>)?.mapNotNull { e ->
                    val t = e as? Map<*, *> ?: return@mapNotNull null
                    val from = nums(t["from"]) ?: return@mapNotNull null
                    val to = nums(t["to"]) ?: return@mapNotNull null
                    val moves = (t["moves"] as? List<*>)?.mapNotNull { mv ->
                        val w = mv.toString().trim().split(Regex("\\s+"))
                        val x = w.getOrNull(1)?.toDoubleOrNull() ?: return@mapNotNull null
                        when (w[0].uppercase()) { "W" -> null to x; "X" -> null to (x + AreaNav.CLEAR); "U" -> true to x; "D" -> false to x; else -> return@mapNotNull null }
                    } ?: return@mapNotNull null
                    KnownLeg(Point(from[0], from[1]), Point(to[0], to[1]), moves)
                } ?: emptyList(),
                medalTour = parseTour(m["medal_tour"], ::nums, ::parseMoves),
                chestTour = parseTour(m["chest_tour"], ::nums, ::parseMoves),
                mimicTour = parseTour(m["mimic_tour"], ::nums, ::parseMoves),
                enemyTour = parseTour(m["enemy_tour"], ::nums, ::parseMoves),
                horrorTour = parseTour(m["horror_tour"], ::nums, ::parseMoves),
                bagLook = (m["bag_icon"] as? Map<*, *>)?.let { b ->
                    val sizes = nums(b["sizes"]) ?: return@let null
                    BagLook(sizes, (b["min"] as? Number)?.toDouble() ?: BAG_MIN)
                },
                holoTour = parseTour(m["holo_tour"], ::nums, ::parseMoves),
                horrors = lists(m["horrors"]).map { Point(it[0], it[1]) },
                horrorPath = (m["horror_path"] as? List<*>)?.mapNotNull { (it as? List<*>)?.let { leg -> Route.parseLeg(leg) } }?.takeIf { it.isNotEmpty() },
                barePath = (m["path_no_sparkles"] as? List<*>)?.mapNotNull { (it as? List<*>)?.let { leg -> Route.parseLeg(leg) } }?.takeIf { it.isNotEmpty() },
                bareHorrorPath = (m["horror_path_no_sparkles"] as? List<*>)?.mapNotNull { (it as? List<*>)?.let { leg -> Route.parseLeg(leg) } }?.takeIf { it.isNotEmpty() },
                samTour = (m["sam_tour"] as? Map<*, *>)?.let { t ->
                    val stops = (t["stops"] as? List<*>)?.mapNotNull { e ->
                        val st = e as? Map<*, *> ?: return@mapNotNull null
                        val at = nums(st["at"]) ?: return@mapNotNull null
                        SamStop(((st["hold"] as? Number)?.toLong() ?: return@mapNotNull null).coerceIn(50L, 4000L), Point(at[0], at[1]),
                            ((st["sams"] as? Number)?.toInt() ?: 1).coerceIn(1, 4))
                    } ?: emptyList()
                    if (stops.isEmpty()) null else SamTour(stops, ((t["to_door"] as? Number)?.toLong() ?: 1450L).coerceIn(0L, 6000L),
                        ((t["wall"] as? Number)?.toLong() ?: 2300L).coerceIn(0L, 6000L), ((t["from_west"] as? Number)?.toLong() ?: 1300L).coerceIn(0L, 6000L))
                },
                statues = (m["statues"] as? List<*>)?.mapNotNull { e ->
                    val l = e as? List<*> ?: return@mapNotNull null
                    if (l.size < 3) return@mapNotNull null
                    Statue(l[0].toString(), Point((l[1] as? Number)?.toDouble() ?: return@mapNotNull null, (l[2] as? Number)?.toDouble() ?: return@mapNotNull null))
                } ?: emptyList(),
                unchecked = m["unchecked"] == true,
                ways = lists(m["ways"]).map { Point(it[0], it[1]) },
                searchWays = m["search_ways"] == true,
                picture = m["units"] == "picture",
                bosses = lists(m["bosses"]).map { Point(it[0], it[1]) },
                choice = lists(m["choice"]).map { Point(it[0], it[1]) },
                choiceCount = (m["choice_count"] as? Number)?.toInt() ?: lists(m["choice"]).size,
                chestsUnknown = m["chests_unknown"] == true,
                group = m["group"]?.toString(),
                exits = lists(m["exits"]).map { Point(it[0], it[1]) },
                bossName = m["boss_name"]?.toString(),
                free = m["free"] == true,
                doors = (m["doors"] as? List<*>)?.mapNotNull { e ->
                    val door = e as? Map<*, *> ?: return@mapNotNull null
                    val at = nums(door["at"]) ?: return@mapNotNull null
                    FreeRoute.Way(Point(at[0], at[1]), door["to"]?.toString())
                } ?: emptyList(),
                doorEnds = m["door_ends"]?.toString(),
                sideRooms = lists(m["side_rooms"]).map { SideRoom(Point(it[0], it[1]), it[2], if ((it.getOrNull(3) ?: -1.0) > 0) 1 else -1) },
                measureStart = m["measure_start"] == true,
                door = m["door"]?.toString(),
                trap = (m["trap_room"] as? Map<*, *>)?.let { t ->
                    fun spots(k: String) = lists(t[k]).map { Point(it[0], it[1]) }
                    TrapRoom.Room(spots("sacks"), spots("fixtures"), spots("ways_in"),
                        (t["stair"] as? List<*>)?.map { (it as Number).toDouble() }?.let { Point(it[0], it[1]) })
                },
            )
        }
        val maps = (d["maps"] as List<Map<String, Any?>>).map(::parseMap)
        val layouts = (d["layouts"] as? List<Map<String, Any?>>)?.map { l ->
            val stored = l + mapOf("names" to maps.last().names, "arrival" to l["teleporter"], "exit" to l["door"], "ways" to l["gears"])
            fun orders(v: Any?) = (v as? List<*>)?.map { t -> (t as List<*>).map { (it as Number).toInt() } }
            val map = parseMap(stored)
            Rucyana.Variant((l["id"] as Number).toInt(), map, orders(l["tours"]) ?: emptyList(),
                lists(l["blockers"]).map { Point(it[0], it[1]) },
                lists(l["switches"]).map { Point(it[0], it[1]) },
                lists(l["rollers"]).map { Point(it[0], it[1]) },
                map.shortcuts.keys.mapNotNull { item -> orders(l["tours_$item"])?.let { item to it } }.toMap(),
                statues = lists(l["statues"]).map { Point(it[0], it[1]) }, pictureTours = orders(l["picture_tours"]) ?: emptyList(),
                shortcutPictureTours = map.shortcuts.keys.mapNotNull { item -> orders(l["picture_tours_$item"])?.let { item to it } }.toMap())
        } ?: emptyList()
        return Spec(id, d["name"].toString(), d["era"].toString(), d["boss"]?.toString() ?: "", maps, d["area"]?.toString(), d["label"]?.toString(),
            d["area_map_scrolls"] == true, d["camera_lags"] == true, (d["key_cost"] as? Number)?.toInt()?.coerceAtLeast(1) ?: 1,
            (d["requires"] as? List<*>)?.map { it.toString() } ?: emptyList(),
            d["minimap"] != false, (d["minimap_jump"] as? Number)?.toDouble(), d["tested"] != false,
            d["very_hard_key"]?.toString() ?: "red", (d["ticket_cost"] as? Number)?.toInt()?.coerceAtLeast(1) ?: 1,
            taken, routes.mapValues { (name, r) -> (r["words"] as? List<*>)?.map { it.toString() } ?: listOf(name) },
            ((d["pick"] as? Map<*, *>)?.get("maps") as? Number)?.toInt()?.coerceAtLeast(1) ?: 0,
            (d["currency"] as? List<*>)?.map { it.toString() } ?: emptyList(),
            ((d["portal"] as? Map<*, *>)?.get("words") as? List<*>)?.map { it.toString() } ?: emptyList(),
            area?.takeIf { it in areas }, areas.keys.toList(),
            (d["ship"] as? Map<String, Any?>)?.let { sh ->
                Ship(sh["title"].toString(), (sh["words"] as List<*>).map { it.toString() })
            }, drafted = d.containsKey("tested"), declineBoxes = d["decline_boxes"] == true, layouts = layouts, clock = d["clock"] == true, trader = d["trader"] == true,
            enter = (routes[taken]?.get("enter") as? List<*>)?.map { it.toString() } ?: emptyList(),
            bossSkills = (routes[taken]?.get("boss_skills") as? Map<*, *>)?.map { (k, v) -> k.toString().toDouble().toInt() to v.toString().removeSuffix(".0") }?.toMap() ?: emptyMap(),
            paintingLevel = routes[taken]?.get("level")?.toString() ?: "",
            paintingSearch = (routes[taken]?.get("search") as? List<*>)?.map { (it as Number).toLong() },
            entryFee = (routes[taken]?.get("entry") as? Map<*, *>)?.let { Fee(it["currency"].toString(), (it["amount"] as Number).toInt(),
                (it["asked_as"] as? List<*>)?.map { n -> n.toString() } ?: emptyList()) },
            needs = (routes[taken]?.get("needs") as? Map<*, *>)?.let { Needs(it["option"].toString(), it["story"].toString()) },
            score = (routes[taken]?.get("score") as? Map<*, *>)?.let { sc ->
                fun ints(k: String) = (sc[k] as List<*>).map { (it as Number).toInt() }
                LostSector.Score(ints("mob"), ints("horror"), ints("boss"))
            })
    }

    /**
     * A map's side trip that is open only some runs: its door icon shows on the area map near [sign];
     * [at] is the street spot under it, where the field's door sign is tapped. The trip's own map:
     * tap the "!" there, tap through, then the door sign back. [what] names it in the report.
     */
    data class Portal(val sign: Point, val at: Point, val what: String)

    /**
     * A mission's fixed tour (`medal_tour:` / `chest_tour:` of the dungeon data): after the statue [entry] the party stands at [start]; the [spots]
     * are listed in the order they are walked; [legs] holds the stored moves, keyed "@<statue>>id" (statue to spot), "id>id" (to a later spot)
     * and "id>@<statue>" (spot to a statue: the way out).
     */
    data class FixedTour(val entry: String, val start: Point, val spots: List<TourSpot>, val legs: Map<String, List<Pair<Boolean?, Double>>>,
                         /** Where the party stands after each statue's entry (by statue name); empty in old data: only [entry] is known. */
                         val starts: Map<String, Point> = emptyMap(),
                         /** The cheapest order of all spots per entry statue (hunts); empty = the [spots] order for every entry. */
                         val orders: Map<String, List<String>> = emptyMap(),
                         /** With the option all_chests: the stored order per entry statue with the chest spots (ids of the chest tour) mixed in; empty = none stored. */
                         val mixed: Map<String, List<String>> = emptyMap(),
                         /** Spot ids walked first without a look at the area map; the look follows only when they leave the mission short. Empty = read the look. */
                         val always: Set<String> = emptySet()) {
        /** The statue a hop move (`H <statue>`, stored as an x below 0) takes the entry of. */
        fun hopTo(code: Double): String? = starts.keys.toList().getOrNull((-1.0 - code).toInt())
        /** The statue name this tour has stored legs for that matches [corner] (any case); null when unknown. */
        fun statue(corner: String?): String? {
            if (corner == null) return null
            if (starts.isEmpty()) return if (entry.equals(corner, ignoreCase = true)) entry else null
            return starts.keys.firstOrNull { it.equals(corner, ignoreCase = true) }
        }
        fun startAt(statue: String): Point = starts[statue] ?: start
        /** All [spots] in the stored order of the [statue] entry. */
        fun orderedFor(statue: String): List<TourSpot> {
            val ids = orders[statue] ?: return spots
            return ids.mapNotNull { id -> spots.firstOrNull { it.id == id } }.takeIf { it.size == spots.size } ?: spots
        }
    }

    /** One spot [at] of a tour; [end] is the side of the street end where a medal's sparkle shows (1 right, -1 left, 0 none). */
    data class TourSpot(val id: String, val at: Point, val end: Double)

    /** Reads a tour (see [FixedTour]) from the dungeon data; null when it is missing or empty. */
    private fun parseTour(v: Any?, nums: (Any?) -> List<Double>?, moves: (Any?) -> List<Pair<Boolean?, Double>>): FixedTour? {
        val t = v as? Map<*, *> ?: return null
        val start = nums(t["start"]) ?: return null
        val spots = (t["spots"] as? List<*>)?.mapNotNull { e ->
            val st = e as? Map<*, *> ?: return@mapNotNull null
            val at = nums(st["at"]) ?: return@mapNotNull null
            TourSpot(st["id"]?.toString() ?: return@mapNotNull null, Point(at[0], at[1]), (st["end"] as? Number)?.toDouble() ?: 0.0)
        } ?: emptyList()
        val starts = (t["starts"] as? Map<*, *>)?.entries?.mapNotNull { (k, w) -> nums(w)?.let { k.toString() to Point(it[0], it[1]) } }?.toMap() ?: emptyMap()
        // a hop move `H <statue>` is stored as (null, -1 - the statue's index in [starts]): an x below 0 is never a street position
        val hopNames = starts.keys.toList()
        val legs = (t["legs"] as? Map<*, *>)?.entries?.associate { (k, w) ->
            k.toString() to w.toString().trim().split(Regex("\\s+")).chunked(2).flatMap { c ->
                if (c[0].uppercase() == "H") listOf<Pair<Boolean?, Double>>(null to (-1.0 - hopNames.indexOf(c.getOrNull(1) ?: "").coerceAtLeast(0)))
                else moves(listOf(c.joinToString(" ")))
            }
        } ?: emptyMap()
        val orders = (t["orders"] as? Map<*, *>)?.entries?.associate { (k, w) -> k.toString() to ((w as? List<*>)?.map { it.toString() } ?: emptyList()) } ?: emptyMap()
        val mixed = (t["mixed_orders"] as? Map<*, *>)?.entries?.associate { (k, w) -> k.toString() to ((w as? List<*>)?.map { it.toString() } ?: emptyList()) } ?: emptyMap()
        val always = (t["always"] as? List<*>)?.map { it.toString() }?.toSet() ?: emptySet()
        return if (spots.isEmpty()) null else FixedTour(t["entry"]?.toString() ?: "", Point(start[0], start[1]), spots, legs, starts, orders, mixed, always)
    }

    /**
     * The Lab's Sams: from where the party stands after the stair walk west; each stop is a hold of [SamStop.hold] ms from the stop before
     * to a Sam, whose "!" is pressed at [SamStop.at] when the template does not see it. [toDoor] ms further west reaches the exit door.
     */
    data class SamTour(val stops: List<SamStop>, val toDoor: Long, val wall: Long = 2300L, val fromWest: Long = 1300L)
    data class SamStop(val hold: Long, val at: Point, val sams: Int = 1)

    /** A leg of the dungeon data's `known_legs:`: the party at [from] walks to [to] by [moves] (null = walk to x, true/false = climb up/down at x). */
    data class KnownLeg(val from: Point, val to: Point, val moves: List<Pair<Boolean?, Double>>)

    /** A switch of the running macro: off when this dungeon's macro does not declare it. */
    private fun option(ctx: Context, name: String) = name in ctx.params && ctx.bool(name)

    /** A warp statue of the map: its entry [name] in the statue's list and its street spot [at]. */
    data class Statue(val name: String, val at: Point)

    private class Run(val ctx: Context, var spec: Spec, /** The key this run enters with: "green" (Hard) or "red" (Very Hard). */ val key: String) {
        // every fight is the basic macro battle's step with its skills as this dungeon macro has them
        // (battle.skill_1.. among its options, taken over from the battle macro: InnerParams); the boss
        // with the dungeon's own boss skills when set. (Done here, not by running that macro: the run
        // must tell the boss by its name on the first turn and read the White Key off the results.)
        val mobs = Battle.Setup.from(ctx.innerOptions("battle"), "skill_")
        val bossSetup get() = if (option(ctx, "boss_setup")) Battle.Setup.from(ctx.params, "boss_skill_") else mobs.with(spec.bossSkills)
        var map = -1
        /** A `pick:` dungeon: the map's number in the run ([DoorChoice]), and whether a door was just taken. */
        var place = 1
        var newPlace = false
        /** Free maps: the ones whose stops are done (by name), and the search for the way on. */
        val freeDone = HashSet<String>()
        var search: FreeRoute.Search? = null
        /** The boss map a door's question named. */
        var bossNamed: Int? = null
        var shift = 0.0
        var chestsDone = 0
        /** The maps' walk scales as measured in this run (by map number), and what the outcome says about them. */
        val scales = HashMap<Int, ScaleLearn>()
        val scaleNotes = ArrayList<String>()
        /** Following a path: how many of its legs (chests, sparkles) are done. */
        var legsDone = 0
        /** Why the party is not at the stop the next leg's fixed steps start from (null: it is): that leg is planned from one read of its spot. */
        var offPlan: String? = null
        /** The last spot read off a map (not followed by hold times): see [measured]. */
        var readAt: Point? = null
        var cleared = false
        /** The maps already searched for chests whose spots are not known. */
        val chestSearched = HashSet<Int>()
        /** How many "Obtained ..." banners a tapped "!" has shown. */
        var obtainedBanners = 0
        /** Chests on this map not found on the way: tried once more (by the area map) before the exit. */
        val retryLater = ArrayList<Point>()
        /** Where the walk's own hook opened a chest on this map, not yet counted at its stop. */
        val walkOpened = ArrayList<Point>()
        /** The chest the party is walking to: a walk whose "!" opens it ends there. */
        var aimChest: Point? = null
        /** This map's chests already tried a second time (each gets one retry only). */
        val retried = HashSet<Point>()
        var onBossMap = false
        var sacksOpened = 0
        var trapReport: String? = null
        var sectorReport: String? = null
        var bossNext = false
        /** Since when the field's menu button has been missing without a battle (the unknown-screen watchdog in [fight]); 0 = it is there. */
        var noMenuSince = 0L
        var noMenuLogged = 0L
        var noMenuLast = 0L
        /** Looks in a row that found no map of the dungeon while its boss wasn't beaten yet. */
        var notOnAMap = 0
        var bossBeaten = false
        /** A dungeon with several bosses: the fights won against them, and this map's boss stops already done. */
        var bossesBeaten = 0
        var bossesDone = 0
        /** At a boss stop (walking to it or pressing its "!"), and pressing it: a battle that follows is the boss. */
        var atBoss = false
        var pressingBoss = false
        /** Every stop of the last map is done and the portal out is looked for: its question is answered. */
        var leaving = false
        /** The exit door's question was answered Yes: no more map steps, the run goes to its end screens. */
        var leftDungeon = false
        var phantom = false
        var entered = false
        /** The map may have changed (after taking stairs): read its name again. */
        var moved = true
        var order: List<Int> = emptyList()
        // the run's report
        val start = System.currentTimeMillis()
        val items = LinkedHashMap<String, Int>()
        val rewards = LinkedHashMap<String, Int>()
        /** "<name>'s Shadow|Light has raised by n" lines seen at the run's end (the report names them). */
        val points = LinkedHashSet<String>()
        /** What each Souvenir Sam gave (the screen's text). */
        val sams = mutableListOf<String>()
        /** What this run paid to enter (the report names it). */
        val paid = ArrayList<String>()
        /** Toto Medals spent in the shop this run (the report names them). */
        val shopSpent = mutableListOf<String>()
        var chestsTotal = 0
        /** The stored chests and fish of the maps walked: which were taken, and why not (the outcome names the missed). */
        val ledger = ItemLedger()
        /** The last "!" tapped while walking to a chest showed no "Obtained ..." message. */
        var quietTap = false
        /** Chests the search gave up on, with where the map showed the party (the report names them: the log rolls over). */
        val missed = Trail.FallbackList(ctx, "missed", { trailFields() })
        /** Where the run left its fixed path and looked its way by the area map or a sweep (told to the user). */
        val searched = Trail.FallbackList(ctx, "searched", { trailFields() }, NOTES)
        /** Horror spots (the `hunt_horrors` option) where nothing came: "map n (x, y)" (told in the run outcome). */
        val horrorsMissing = Trail.FallbackList(ctx, "horror_missing", { trailFields() })
        /** Battles won this run: a hunt reads its book again when one was won since its last read. */
        var fightsWon = 0
        /** Horrors fought this run. */
        var horrorsFought = 0
        /** Where discovery ([discoverSparkles]) walked instead of a fixed path: positions and stairs (told to the user). */
        val discovered = Trail.FallbackList(ctx, "discovered", { trailFields() })
        /** Where the trail says the run is: the dungeon, the map (1-based) and the followed position. */
        fun trailFields(): Map<String, Any?> = mapOf("dungeon" to spec.name, "map" to map + 1, "party" to pos?.let { listOf(Math.round(it.x * 1000) / 1000.0, Math.round(it.y * 1000) / 1000.0) })
        /** Known legs that failed in this run: not tried again, the live walk is used. */
        val legsFailed = HashSet<String>()
        /** This map lined up with the area map (an unchecked map's first run); null = the stored data. */
        var fitted: MapSpec? = null
        /** The repeat limits of an unchecked map; null on a checked one. */
        var caps: CarefulRun.Caps? = null
        /** The time spent in battles so far, and when this map began: the map's time limit leaves them out. */
        var battleMs = 0L
        var mapBattleMs = 0L
        /** The map title last read on the area map, and the one this map was taken by; [mapNamed]: it held the dungeon's name. */
        var rawTitle = ""
        var mapTitle = ""
        var mapNamed = true
        /** The planned legs already counted in this run (a leg counts once per run). */
        val legsCounted = mutableSetOf<String>()
        /** Street ends found by discovery: (y, x, direction) where the party stalled with nothing blocking; cut out of every live map. */
        val walls = mutableListOf<Triple<Double, Double, Double>>()
        /** Stairs (x, y of the street they leave from) the party could not reach although the street was cut at its wall: left out of every live map. */
        val deadStairs = mutableListOf<Pair<Double, Double>>()
        /** The item stairs left out for the rest of the run, after one stayed shut. */
        val shutLinks = mutableSetOf<AreaNav.Link>()
        /** Walks by the area map that did not arrive, by map and spot. */
        val failedWalks = HashMap<String, Int>()
        /** The clock as read along the run (`clock:` dungeons): "map 2 14:56". */
        val clock = ArrayList<String>()
        /** Presses on a way out after the last map (`trader:` dungeons). */
        var outTries = 0
        /** The questions the blocked-walk hook answered on the way (rule phrases, game.yaml `blockers:`). */
        val unblocked = mutableListOf<String>()
        var skipped = false
        /** What the run is doing (the live log shows it again after a battle). */
        var task = ""
        /** The chosen key ran out (read on the dungeon panel): the loop ends. */
        var outOfKeys = false
        /** The macro's counters when this run started. */
        val base: Map<String, Int> = HashMap(ctx.stats)
        /** The run's timed parts when it started ([Timings]): the report says where this run's time went. */
        val timesBase: Map<String, Timings.Entry> = ctx.timings.snapshot()
        /** Ground sparkles (not a mission's spots): stops tried, picked up, the ones missed (told in the run outcome). */
        var sparklesTried = 0
        var sparklesGot = 0
        val sparklesMissed = ArrayList<String>()
        /** Stored sparkle stops (a map's `sparkles:`) tried, and those where a light showed at the spot. */
        var storedStops = 0
        var storedLit = 0
        /** Stored stops with no light where the party was not seen standing on the spot: they prove nothing. */
        var storedUnconfirmed = 0
        /** The last stop's first look showed nothing with the party off the spot, or its position not read. */
        var sparkleOffSpot = false
        /** A sparkle map's area map showed no bag icon at all. */
        var noSparklesOnMap = false
        /** A White Key was already held before entering. */
        var heldKey = false
        /** Enter even though a White Key is held (the loop was told to keep going). */
        var ignoreHeldKey = false
        /** Following a map's path: where the party is (by the walk table) and where the plan has it. */
        var pos: Point? = null
        var planPos: Point? = null
        /** The map the exit led to, already read on the area map (null: read it again). */
        var nextMap: Int? = null
        /** Walks to this map's exit so far: a second one starts from where the party is, not the path's last stop. */
        var exitTries = 0
        /** The followed position is unsure (a chest was looked for around its spot): read it on the map before the next leg. */
        var unsure = false
        /** The mission book's kind once read. */
        var mission: String? = null // "medal", "hologram", "chests", "mimic", "enemy" or "horror"
        /** The warp statue's corner entry taken to the Factory ("corner" step), null before. */
        var corner: String? = null
        /** Where the party stood when the run began inside the map (no statue entry): the tours start there as the entry "here". */
        var hereAt: Point? = null
        /** The start used after each statue's entry on a map with `measure_start` (by statue name), once it was looked at. */
        val measuredStarts = mutableMapOf<String, Point>()
        /** The recorded hologram walk was tried on this visit of the map. */
        var tourDone = false
        /** The fixed medal tour was tried on this visit of the map. */
        var medalTourDone = false
        /** The option `all_chests` ran the stored chest tour over every chest spot of the map (the live icon search then leaves the chests out). */
        var allChestsTourDone = false
        // the all-chests tour was looked at once (also when it did not run): the step loop never picks it twice
        var allChestsTourTried = false
        /** The fixed way back to the statue after the medal tour: where it starts and its moves; the exit walks it first. */
        var medalBack: Pair<Point, List<Pair<Boolean?, Double>>>? = null
        /** The recorded way back to the statue after a hologram found by the recorded walk; the exit runs it first. */
        /** Which way an "ask" pushes while the exit's "!" is not on screen (0.4 left, 0.6 right); null: by the map's exit spot. */
        var exitSide: Double? = null
        /** Direction (+1 right, -1 left) of the last "l"/"r" walk step on this map; the "ask" step searches that way first. */
        var lastWalkDir: Double? = null
        /** Lab near-miss frames saved this run (best "!" score 0.82 to 0.85), capped. */
        var nearMissSaved = 0
        /** Warp statue hops taken on this map (a cap against a loop). */
        var hops = 0
        /** The mission book showed its total reached (Total: n/n) at the start of this run: no map is searched, every exit is walked to. */
        var missionDone = false
        /** The voice guide said "Mission accomplished" on this map. */
        var missionAccomplished = false
        /** The mission book's count (done / needed) as last read; null while unread. */
        var missionN: Int? = null
        var missionNeeded: Int? = null
        /** The item bar's x where the mission book was found (tried first next time). */
        var bookX: Double? = null
        /** Spots a discovery search has been to, by map: a second search does not walk to them again. */
        val visited = HashMap<Int, ArrayList<Point>>()
        /** Sparkles read off the area map on a map whose sparkles move ([MapSpec.sparkleIcons]), in walking order; null: not read yet. */
        var live: MutableList<Point>? = null
        /** The map an exit was just taken toward: wins a tie when two maps share a title. */
        var expect: Int? = null
        /** Several ways ([WaySearch]), by map: the way the party came in at (-1 not known), the ways tried as "map.way", the map changes, the titles and data of the maps walked, and the map a way back leads to again. */
        val arrivals = HashMap<Int, Int>()
        val waysTried = HashSet<String>()
        var wayChanges = 0
        val titles = HashMap<Int, String>()
        val walkedSpecs = HashMap<Int, MapSpec>()
        var returnTo: Int? = null
        /** The way each map was last left by, to stand at when a way back leads there. */
        val leftBy = HashMap<Int, Point>()
        /** The portal out of a dungeon with several bosses was looked for on its last map. */
        var portalLooked = false
        /** A BannerWatch is reading the whole screen for "the enemies have disappeared" (no extra look after a win needed). */
        var watching = false
        /** A battle was fought since the party's spot was last read off a map: read it once before the next stairs. */
        var foughtSinceRead = false
        /** The direction of the last walk on the path (+1 right, -1 left): a chest is looked for that way first. */
        var lastDir = 0.0
        /** This map's open portal's spot, planned with the sparkles (null: none open). */
        var portalAt: Point? = null
        /** Side trips taken (or missed) this run, for the report. */
        val trips = mutableListOf<String>()
        /** The part run asked for (from, to, repeat, dry_run: macroforge.logic.Parts); null = the whole run. */
        var parts: Parts.Range? = null
        /** The pass of a part run this is (1-based). */
        var pass = 1
        /** The part run's last pass reached the end of its part: the run stops here. */
        var partEnd = false
        /** The entrance room's door was answered Yes. */
        var doorAnswered = false
        /** Enemies blocking a street that were walked to and fought. */
        var blockersFought = 0
        /** A part run: left out of the par times and the Statistics totals. */
        val partial: Boolean get() = parts?.partial == true
        val dry: Boolean get() = parts?.dryRun == true
    }

    /** Entries of `searched` that are notes about a choice (nothing bought, a box cancelled), not discovery. */
    private val NOTES = listOf("not bought", "cancelled (nothing spent)", "Souvenir Sams were pressed", "Souvenir Sams were found by pressing", "was taken on in the Picture Room")

    private fun task(r: Run, text: String) { r.task = text; MacroLog.status(text) }

    /**
     * The key colours a pass ran out of, with when. Keys are shared by colour, so a later pass of any
     * dungeon macro asks for it: a colour listed is checked at the door before the party is picked.
     * An old entry is no harm: it only means one look at the door.
     */
    internal object OutOfKeys {
        const val KEEP_MS = 6 * 3600_000L
        private val at = HashMap<String, Long>()
        @Synchronized fun mark(key: String, now: Long = System.currentTimeMillis()) { at[key] = now }
        @Synchronized fun clear(key: String) { at.remove(key) }
        @Synchronized fun recently(key: String, now: Long = System.currentTimeMillis()): Boolean = at[key]?.let { now - it < KEEP_MS } ?: false
        @Synchronized fun reset() = at.clear()
    }

    /** Which keys the loop uses, in order (red first), and how many runs with each (Int.MAX_VALUE = until it runs out). */
    internal data class KeyPlan(val keys: List<String>, val runs: Int)

    /**
     * The loop's plan from the options: one switch per key colour (`red_key`, `green_key`; a
     * dungeon that takes one colour only has only that switch), `runs` (a number) and `all_keys`
     * (on: until every switched-on key runs out, `runs` not used). With both colours on, `runs`
     * runs are done with each colour: red keys first, then green ones. No colour on: no runs.
     * Old saved options still work: `key` green/red when neither switch is there, `runs` "all".
     */
    internal fun keyPlan(p: Map<String, String>): KeyPlan {
        fun on(v: String?) = v?.trim()?.lowercase() in setOf("1", "true", "yes", "on", "y")
        // (`very_hard` in place of `red_key`: a dungeon whose Very Hard takes green keys too; "red" is the Very Hard run)
        val keys = if ("very_hard" in p) listOfNotNull("red".takeIf { on(p["very_hard"]) }, "green".takeIf { on(p["green_key"]) })
            else if ("red_key" in p || "green_key" in p) listOf("red", "green").filter { on(p["${it}_key"]) }
            else listOf(p["key"]?.trim()?.lowercase()?.takeIf { it == "red" || it == "green" } ?: "green")
        val t = p["runs"]?.trim()?.lowercase()?.removeSuffix(".0")
        val runs = if (on(p["all_keys"]) || t == "all") Int.MAX_VALUE else t?.toIntOrNull()?.coerceAtLeast(1) ?: 1
        return KeyPlan(keys, runs)
    }

    /**
     * Run the dungeon by [keyPlan]: `runs` times in a row with each switched-on key colour, red
     * first ("all keys": each until it runs out); a colour that runs out ends its runs and the
     * next colour goes on. Keys are never bought. Before the first run the `party` option picks the game's party
     * (Party.kt). After every run a White Key is checked for: `white_key` = phantom runs the
     * Phantom Crystal Dimension and comes back to the loop, stop ends the loop, keep_going ignores it.
     */
    fun run(ctx: Context, id: String): String {
        val spec = spec(ctx, id)
        // part run options (from, to, repeat, dry_run): checked before anything is tapped
        // (maps picked at random: the parts are the places in the run)
        // (one large map: the parts are the steps of its run)
        val partNames = if (spec.pick > 0) DoorChoice.partNames(spec.pick) else if (spec.layouts.isNotEmpty()) Rucyana.PARTS else spec.maps.map { it.names }
        val parts = Parts.parse(ctx.params, partNames).let { p ->
            p.error?.let { ctx.stop("failed: $it") }
            p.range!!.takeIf { it.partial }
        }
        if (parts != null) {
            if (spec.pick == 0 && spec.maps.getOrNull(parts.to)?.steps != null && parts.repeat > 1)
                ctx.stop("failed: part run: map ${parts.to + 1} is done by fixed steps (they include the way out) and cannot be repeated")
            if (spec.layouts.isNotEmpty() && parts.repeat > 1) ctx.stop("failed: part run: this dungeon's parts cannot be repeated")
            MacroLog.i("${spec.name}: part run, ${Parts.outcome(parts, 1)}")
        }
        spec.needs?.let { n ->
            if (parts?.neverEnters != true && !option(ctx, n.option)) ctx.stop("${spec.name}: not entered, no key spent: this painting opens " +
                "only after the side story \"${n.story}\": once it is finished, switch on the option ${n.option}")
        }
        spec.entryFee?.let { fee ->
            if (parts?.neverEnters != true && !collects(ctx, "pay_entry")) ctx.stop("${spec.name}: not entered, no key spent: this painting costs " +
                "${fee.amount} ${fee.currency}s: switch on \"Pay entry\" or pick another painting")
        }
        // a part run is one pass with the first switched-on key (it enters only from the first map, where the key is spent)
        val plan = keyPlan(ctx.params).let { k ->
            if (parts == null) k else KeyPlan(listOf(k.keys.firstOrNull() ?: "green"), 1)
        }.let { k ->
            // data no run has confirmed: one run a start, so a wrong value costs one key at most
            if (spec.tested || k.keys.isEmpty() || (k.runs == 1 && k.keys.size == 1)) k else {
                MacroLog.i("${spec.name} is not tested yet: one run with ${spec.colour(k.keys.first())} keys, whatever the runs options say")
                KeyPlan(listOf(k.keys.first()), 1)
            }
        }
        // a colour an earlier pass ran out of: look at the door's key count before anything else; the party is
        // picked only when a key is there (the commercials can give keys, so the pass isn't skipped outright)
        val spent = if (parts?.neverEnters == true) emptyList() else plan.keys.filter { OutOfKeys.recently(spec.colour(it)) }
        if (spent.isNotEmpty() && waitForField(ctx, 5) && !PhantomCrystal.inside(ctx)) {
            val none = spent.filter { key ->
                val r = Run(ctx, spec, key).also { it.ignoreHeldKey = true }
                val left = openPanel(r)?.keys
                closePanel(ctx)
                MacroLog.i("${spec.name}: an earlier pass ran out of ${spec.colour(key)} keys; at the door: ${left ?: "not read"}")
                left != null && left < spec.keyCost
            }
            none.forEach { OutOfKeys.mark(spec.colour(it)) }
            if (none.size == plan.keys.size) {
                val out = "${spec.name}: out of ${none.map { spec.colour(it) }.distinct().joinToString(" and ")} keys (read at the door, no party picked)"
                MacroLog.status(out)
                return out
            }
            spent.filter { it !in none }.forEach { OutOfKeys.clear(spec.colour(it)) }
        }
        // the party first, from the field (the menu's Party page)
        // (by its number in the game's list, through the basic macro pick-party)
        Party.number(ctx.params["party"]).takeIf { parts?.neverEnters != true }?.let { n ->
            // inside a dungeon the menu has no party list: a run started there keeps the party in front
            if (waitForField(ctx, 5) && PhantomCrystal.inside(ctx)) {
                MacroLog.i("party $n: started inside a dungeon, keeping the party in front")
            } else if (waitForField(ctx, 5)) {
                val got = ctx.runBasic("pick-party", mapOf("party" to "$n"))
                if (got != "party $n picked") ctx.stop("failed: party $n: $got")
            } else MacroLog.i("party $n: not on the field (a battle?), keeping the party in front")
        } ?: ctx.params["party"]?.trim()?.takeIf { parts?.neverEnters != true && it.isNotEmpty() && it.lowercase() != "current" }?.let {
            MacroLog.i("the party option takes a number (1 = the first party of the list): keeping the party in front")
        }
        // no key switched on: only the party is picked
        if (plan.keys.isEmpty()) return "${spec.name}: no runs to do (no key switched on)"
        val onWhiteKey = ctx.params["white_key"]?.trim()?.lowercase() ?: "phantom"
        val start = System.currentTimeMillis()
        val lines = ArrayList<String>()
        var done = 0
        var phantoms = 0
        var ignore = false
        var end = ""
        val notes = ArrayList<String>()
        val total = plan.runs
        val single = plan.keys.size == 1 && total == 1
        val both = plan.keys.size > 1
        legs@ for (key in plan.keys) {
            var legDone = 0
            if (both) MacroLog.i("${spec.name}: ${if (total == Int.MAX_VALUE) "all" else "$total"} run(s) with ${spec.colour(key)} keys")
            while (legDone < total) {
                val count = if (total == Int.MAX_VALUE) "" else "/$total"
                if (!single) MacroLog.status("${spec.name}: ${if (both) "$key key " else ""}run ${legDone + 1}$count")
                AreaNav.resetLooks()
                MiniMap.compare = ctx.params["minimap_compare"]?.trim()?.lowercase() in setOf("1", "true", "yes", "on", "y")
                MiniMap.off = !spec.minimap
                MiniMap.jump = spec.minimapJump
                AreaNav.resetFit()
                MacroLog.i("dungeon data: minimap ${if (spec.minimap) "on" else "off"}, walk fit ${spec.maps.joinToString(", ") { "${it.names.first()} ${"%.2f".format(it.walkFit)}" }}")
                val r = Run(ctx, spec, key).also { it.ignoreHeldKey = ignore; it.parts = parts }
                if (spec.pick > 0 && parts != null && parts.fromGiven) r.place = parts.from + 1
                Route.cameraLags = spec.cameraLags
                // the hook answers Yes by itself: not used where a shortcut can cost the dungeon's own currency
                Route.stallHook = if (spec.currency.isEmpty()) ({ at -> blockedWalk(r, at) }) else null
                AreaNav.currency = spec.currency
                val outcome = try { runInner(r) } catch (s: StopScenario) { s.message ?: "stopped" } finally { AreaNav.align = null; Route.cameraLags = false; Route.cameraEdge = false; Route.loose = false; Route.stallHook = null; Route.stopHere = false; MiniMap.jump = null; AreaNav.currency = emptyList() }
                if (r.outOfKeys) {
                    // this colour is used up: on to the next one (never buy); a later pass checks the door first
                    OutOfKeys.mark(spec.colour(key))
                    notes += outcome
                    MacroLog.i("${spec.name}: $outcome after $legDone $key run(s)")
                    continue@legs
                }
                if (r.heldKey && !r.entered) {
                    // a White Key from before: deal with it first, then this run
                    when (onWhiteKey) {
                        "phantom" -> { if (!phantom(ctx, lines)) { end = "the Phantom Crystal Dimension run failed"; break@legs }; phantoms++; continue }
                        "stop" -> { end = outcome; break@legs }
                        else -> { ignore = true; continue }
                    }
                }
                val ok = outcome.startsWith("${spec.name} done") || r.phantom || r.partEnd
                // a run that stopped before entering (or skipping) isn't a run
                if (!ok && !r.entered && !r.skipped) { end = if (done > 0) "stopped after run $done: $outcome" else outcome; break@legs }
                lines += "run ${done + 1} ($key key): " + report(r, outcome)
                done++
                legDone++
                if (!r.partial) {
                    OutOfKeys.clear(spec.colour(key))
                    ctx.count("runs")
                    ctx.count("runs_$key")
                }
                if (!ok) { end = "stopped after run $done: $outcome"; break@legs }
                if (r.phantom) when (onWhiteKey) {
                    "phantom" -> { if (!phantom(ctx, lines)) { end = "the Phantom Crystal Dimension run failed"; break@legs }; phantoms++ }
                    "stop" -> { end = "a White Key dropped: stopping for you (Phantom Crystal Dimension open)"; break@legs }
                    else -> ignore = true
                }
            }
        }
        if (end.isEmpty() && notes.isNotEmpty()) end = notes.joinToString("; ")
        if (single && lines.size == 1 && phantoms == 0 && end.isEmpty()) return lines[0].substringAfter(": ")
        if (single && lines.isEmpty() && phantoms == 0) return end
        val mins = (System.currentTimeMillis() - start) / 60000
        val perKey = if (both) " (" + plan.keys.joinToString { k -> "${ctx.stats["runs_$k"] ?: 0} $k" } + ")" else ""
        val summary = "${spec.name}: $done run(s)$perKey" + (if (phantoms > 0) ", $phantoms Phantom Crystal Dimension run(s)" else "") +
            " in ${mins}m" + (if (end.isNotEmpty()) "; $end" else "")
        lines.forEach { MacroLog.i(it) }
        MacroLog.status(summary)
        return summary
    }

    /** Whether a part run from part [from] starts at a sector's entrance. A part is not always a map: a dungeon of one large map has more parts than maps. */
    internal fun sectorStart(maps: List<MapSpec>, from: Int): Boolean = maps.getOrNull(from)?.steps?.contains("sector") == true

    /** The Phantom Crystal Dimension, from next to the door; back to the loop afterwards. */
    private fun phantom(ctx: Context, lines: MutableList<String>): Boolean {
        MacroLog.status("White Key: on to the Phantom Crystal Dimension")
        val out = PhantomCrystal.run(ctx, partOptions = false)
        lines += "Phantom Crystal Dimension: $out"
        return out.startsWith("Phantom Crystal Dimension done")
    }

    private fun runInner(r: Run): String {
        val ctx = r.ctx
        // (a door can lead into another area: the run's maps change then)
        val spec by r::spec
        // a part run from a later map: the free maps before it count as done
        r.parts?.let { p -> spec.maps.take(p.from).filter { it.free }.forEach { r.freeDone += FreeRoute.name(it) } }
        MacroLog.i("${spec.name}: key ${r.key}, cat ticket ${option(ctx, "cat_ticket")}, " +
            "mobs ${r.mobs}" + if (spec.maps.any { it.boss }) ", boss ${r.bossSetup}" else "")
        // started on the boss gate's question, or outside: else already inside. A dungeon's first
        // map can be a town also open outside a run (Underworld's Nazrik): inside, the field's bar
        // has only Menu and Rewards
        val parts = r.parts
        if (parts != null && parts.neverEnters) {
            // a part run past the first map never enters: the party must already be on that map (no key spent)
            // (a sector's entrance has no map's title: the step `sector` reads where the party is)
            val sector = sectorStart(spec.maps, parts.from)
            val at = if (!PhantomCrystal.inside(ctx)) null else if (sector) parts.from.also { r.nextMap = it }
                else (0 until 3).firstNotNullOfOrNull { n -> whereAmI(r).also { if (it == null && n < 2) ctx.wait(1.5) } }
            // (a picked map's place can't be seen: `from` is trusted for it)
            Parts.startError(parts, at?.let { if (spec.pick > 0 || spec.layouts.isNotEmpty()) parts.from else it })?.let { ctx.stop("failed: part run: $it") }
        } else if (spec.ship != null && onShip(r)) {
            pickOnShip(r)
        } else if (!bossGate(r) && (whereAmI(r) == null || !PhantomCrystal.inside(ctx)) && !Battle.inBattle(ctx)) {
            enter(r)?.let { return it }
            if (spec.ship != null) pickOnShip(r)
        }
        // a part run's passes take more steps
        repeat(300 * (parts?.repeat ?: 1)) {
            if (r.phantom) return phantomDone(r)
            // the boss was beaten in a fight that ended the last step early (e.g. its question met
            // while not on the map's own steps): the run is over
            if (r.bossBeaten || r.leftDungeon) return finish(r)
            val idx = r.nextMap ?: if (r.map >= 0 && !r.moved) r.map else whereAmI(r)
            // an exit was just taken (moved) but the title was not read yet: keep looking at the title on the
            // next pass, never fall back to the map the party just left
            if (idx != null) r.moved = false
            r.nextMap = null
            if (idx == null) {
                if (fight(r)) return@repeat
                if (bossGate(r)) return@repeat
                // talk on screen hides the map title: tap through it, the run goes on
                if (!r.bossBeaten && !r.bossNext && talkThrough(r)) return@repeat
                // the boss not beaten yet: the map's title can still be coming in (just arrived, a
                // fade): look again a few times before taking the run as over
                if (!r.bossBeaten && r.notOnAMap < 5) { r.notOnAMap++; ctx.wait(1.5); return@repeat }
                // no title read, the exit not taken, the boss not beaten: the party can still be inside (a fade or talk hides the
                // title), so the run waits and looks longer instead of ending "done" inside the dungeon
                if (!r.bossBeaten && !r.leftDungeon && r.notOnAMap < TITLE_TRIES && PhantomCrystal.inside(ctx)) {
                    r.notOnAMap++
                    if (r.notOnAMap == 6) MacroLog.i("${spec.name}: the map title is not read yet, waiting (screen: ${ctx.readText().joinToString(" | ") { it.text }.take(120)})")
                    // the load after an exit question (a cut scene, a fade) takes ~70 s: only a longer wait is told in the run outcome
                    if (r.notOnAMap == 12) {
                        r.searched += "map title not read after ${r.notOnAMap} looks: waiting longer"
                    }
                    ctx.wait(3.0); return@repeat
                }
                if (!r.bossBeaten && !r.leftDungeon && PhantomCrystal.inside(ctx)) {
                    return "${spec.name}: stopped, the map title was not read after $TITLE_TRIES looks (title read: '${r.rawTitle.trim()}'; screen: ${ctx.readText().joinToString(" | ") { it.text }.take(120)})"
                }
                // not on one of the dungeon's maps any more: the run ended
                return finish(r)
            }
            r.notOnAMap = 0
            if (spec.pick > 0 && r.map < 0) startPlace(r, idx)
            // the part of the run this map is: its number in the data, or its place when maps are picked at random
            val part = if (spec.pick > 0) r.place - 1 else if (spec.layouts.isNotEmpty()) parts?.from ?: 0 else idx
            if (parts != null && r.map < 0) Parts.startError(parts, part)?.let { ctx.stop("failed: part run: $it") }
            if (parts != null && spec.pick == 0 && idx > parts.to && r.map == parts.to && spec.maps[parts.to].steps != null) {
                // a map done by fixed steps has its way out in the steps: the part run ends on the arrival in the next map
                r.partEnd = true
                MacroLog.status("Map ${parts.to + 1}: part run done (its steps include the way out; the party stands on map ${idx + 1})")
                return Parts.outcome(parts, r.pass) + ": map ${parts.to + 1}'s steps include the way out, so the party now stands on map ${idx + 1}"
            }
            if (parts != null && part > parts.to) ctx.stop("failed: part run: the party is on map ${part + 1}, past map ${parts.to + 1}")
            // several bosses: a way taken that leads back would walk the run's maps again
            if (spec.bossStops > 0 && idx < r.map && r.returnTo != idx) ctx.stop("${spec.name}: stopped, the way taken from map ${r.map + 1} led back to map ${idx + 1} " +
                "(${r.bossesBeaten} of ${spec.bossStops} bosses fought); party still inside")
            if (r.returnTo == idx) {
                backOn(r, idx)
            } else if (idx != r.map || r.newPlace) {
                r.newPlace = false
                noteClock(r, "map ${idx + 1}")
                if (spec.pick > 0) runCatching { ctx.store.put(placeKey(r), DoorChoice.Saved(r.place, idx).toString()) }
                if (spec.maps[idx].starts.isNotEmpty()) pickStart(r, idx)
                AreaNav.align = if (spec.areaMapScrolls || spec.maps[idx].scrolls) spec.maps[idx].layout else null
                Route.cameraEdge = spec.maps[idx].cameraEdge
                r.live = null; r.expect = null; r.portalAt = null
                r.fitted = null
                r.mapTitle = r.rawTitle
                r.mapNamed = Ocr.norm(r.rawTitle).contains(Ocr.norm(spec.name))
                r.mapBattleMs = r.battleMs
                r.caps = if (spec.maps[idx].unchecked) CarefulRun.Caps(System.currentTimeMillis()) else null
                // (a picked or free map is always planned from the arrival look: where the party comes in is not stored)
                // a free map walked before: its stops are not walked again
                val stored = spec.maps[idx].let { m ->
                    if (m.free && FreeRoute.name(m) in r.freeDone) m.copy(sparkles = emptyList(), sparkleIcons = false, path = null) else m
                }
                if (stored !== spec.maps[idx]) r.fitted = stored
                val careful = stored.takeIf { (it.unchecked || spec.pick > 0 || it.free) && it.layout != null && it.steps == null }
                val path = stored.path
                val arrival = stored.arrival
                if (careful != null) {
                    firstLook(r, idx, careful)
                } else if (path != null && arrival != null) {
                    // a fixed path: no look at the area map, the party starts where it arrives
                    r.shift = 0.0
                    r.pos = arrival; r.planPos = arrival
                    r.order = path.mapNotNull { it.chest }
                    MacroLog.i("following the path; chest order: ${r.order.map { it + 1 }}")
                } else {
                    // line the layout up with where the party arrived (only when it just came in)
                    // a map with stored tours starts from the statue entry the party took (no look)
                    val toured = hasTours(spec.maps[idx])
                    val party = arrival?.takeIf { !toured }?.let { a -> AreaNav.look(ctx, why = "arrival: line the layout up") { emptyList() }.candidates.minByOrNull { abs(it.x - a.x) + 3 * abs(it.y - a.y) } }
                    // a map with a layout but no arrival yet: where the party came in, for its fixed path
                    // (copy into the dungeon data as `arrival`, then `another-macro dungeon-routes --write`)
                    // (a map whose sparkles are read on arrival gets the draft from that look instead)
                    if (arrival == null && !toured && !spec.maps[idx].sparkleIcons) spec.maps[idx].layout?.let { l ->
                        val seen = AreaNav.look(ctx, why = "arrival draft (the map has no stored arrival)") { emptyList() }.party
                        val seg = seen?.let { Route.segOf(l, it) }
                        MacroLog.i("ARRIVAL draft for map ${idx + 1} (${spec.maps[idx].names.first()}): " +
                            if (seen != null && seg != null) "arrival: [${"%.3f".format(seen.x.coerceIn(seg.x1, seg.x2))}, ${"%.3f".format(seg.y)}]"
                            else "party not seen on a street (${seen ?: "no marker"})")
                    }
                    r.shift = if (arrival != null && party != null && abs(party.y - arrival.y) < AreaNav.ROW_TOL && abs(party.x - arrival.x) < 0.025)
                        party.x - arrival.x else 0.0
                    MacroLog.i("layout offset ${"%.3f".format(r.shift)}")
                    r.pos = null; r.planPos = null
                    r.order = chestOrder(spec.maps[idx].shifted(r.shift), party)
                }
                // the path is walked at once and the battles on the way are fought where they come (the
                // walk reads its spot on the area map after each one); the enemies left, if any, after it
                r.map = idx; r.walls.clear(); r.deadStairs.clear(); r.chestsDone = 0; r.bossesDone = 0; r.leaving = false; r.legsDone = 0; r.exitTries = 0; r.cleared = !spec.maps[idx].enemies || spec.maps[idx].free
                r.retryLater.clear(); r.retried.clear()
                r.onBossMap = spec.maps[idx].boss
                r.chestsTotal += spec.maps[idx].chests.size.takeIf { it > 0 } ?: spec.maps[idx].chestsCount
                task(r, if (spec.pick > 0) "Map ${r.place}/${DoorChoice.bossPlace(spec.pick)}: ${spec.maps[idx].names.first()}"
                    else "Map ${idx + 1}/${spec.maps.size}: ${spec.maps[idx].names.first()}")
                ctx.count("maps")
                r.titles[idx] = r.mapTitle
            }
            val ms = locatedSpec(r, (r.fitted ?: spec.maps[idx]).shifted(r.shift))
            expectItems(r, idx, ms)
            r.caps?.time(System.currentTimeMillis(), r.battleMs - r.mapBattleMs)?.let { carefulStop(r, ms, it) }
            // where the time goes (the app's Statistics): each map, and each stop on it
            // (a part run is not timed as a map: it stays out of the par times)
            val mapPart = ctx.timings.begin(if (r.partial) "" else "map ${idx + 1}", ms.parSec * 1000L)
            if (r.dry && ((ms.steps != null && spec.layouts.isEmpty()) || ms.layout == null || ms.sparkleIcons))
                ctx.stop("failed: dry run: map ${idx + 1} is walked by steps, live icons or a sweep, which would tap: no dry run there")
            try { when {
                ms.steps != null -> {
                    r.caps?.stepsRound()?.let { carefulStop(r, ms, it) }
                    ctx.timed("steps") { runSteps(r, ms) }
                }
                // the sweep presses every "!" it meets: on a picked map only the boss's room is swept
                spec.pick > 0 && ms.layout == null && !ms.boss -> carefulStop(r, ms, "it has no stored streets to walk to a door")
                // (a free map is never swept)
                ms.layout == null && !ms.free -> ctx.timed("sweep") { lookAround(r, ms) }
                // sparkles that move every run: read where they are on arrival, then each in turn
                ms.sparkleIcons && ms.layout != null && r.live == null && !collects(ctx, "sparkles") && ms.portal == null -> r.live = mutableListOf()
                // the option all_chests on a map with a stored chest tour: for a mission whose own tour mixes the chests in, they are stops of that route;
                // for any other mission (or none read yet) every chest spot first, then back to the entry statue
                ms.chestTour != null && r.mission != "chests" && r.mission !in MIXED_MISSIONS && allChests(ctx) && !r.allChestsTourTried && !r.allChestsTourDone && r.live == null && !r.missionDone ->
                    ctx.timed("all chests tour") { allChestsTour(r, ms, ms.chestTour) }
                // the hologram mission: the recorded walk from the statue corner first (no look at the area map), the live search only when it did not finish the mission
                ms.holoTour != null && r.mission == "hologram" && !r.missionDone && !r.tourDone && !r.medalTourDone && r.live == null -> ctx.timed("hologram tour") { fixedTour(r, ms, ms.holoTour, "hologram") }
                // the medal mission: the fixed tour of the medal spots first (they are the same every run, no look at the area map), the live search only when it did not finish the mission
                ms.medalTour != null && r.mission == "medal" && !r.missionDone && !r.medalTourDone && r.live == null -> ctx.timed("medal tour") { fixedTour(r, ms, ms.medalTour, "medal") }
                ms.chestTour != null && r.mission == "chests" && !r.missionDone && !r.medalTourDone && r.live == null -> ctx.timed("chest tour") { fixedTour(r, ms, ms.chestTour, "chest") }
                // the Mimic and Horror hunts: every stored spot in the stored order (no icon look: a Mimic can be any triangle and moves), until the book's count is reached
                ms.mimicTour != null && r.mission == "mimic" && !r.missionDone && !r.medalTourDone && r.live == null -> ctx.timed("mimic tour") { fixedTour(r, ms, ms.mimicTour, "mimic") }
                ms.enemyTour != null && r.mission == "enemy" && !r.missionDone && !r.medalTourDone && r.live == null -> ctx.timed("enemy tour") { fixedTour(r, ms, ms.enemyTour, "enemy") }
                ms.horrorTour != null && r.mission == "horror" && !r.missionDone && !r.medalTourDone && r.live == null -> ctx.timed("horror tour") { fixedTour(r, ms, ms.horrorTour, "horror") }
                huntHasNoTour(r.mission, r.missionDone, r.missionAccomplished) && ms.layout != null && ms.sparkleIcons ->
                    ctx.stop("${r.spec.name}: the mission is the ${r.mission} hunt and map ${idx + 1} has no stored ${r.mission} tour: do it by hand (the exit unlocks when it is done); the key is spent")
                ms.sparkleIcons && ms.layout != null && r.live == null && discovers(ctx, ms) -> ctx.timed("discover sparkles") { if (r.mission == null) missionRead(r); if (!r.missionDone) {
                    // a second pass when the first gave up before the mission was done (the exit stays locked until it is)
                    for (pass in 0 until 2) {
                        // the second pass matches the icons more loosely
                        discoverSparkles(r, ms, holo = r.mission == "hologram", chests = r.mission == "chests", loose = pass > 0,
                            mix = r.mission != "chests" && !r.allChestsTourDone && allChests(ctx))
                        if (r.missionAccomplished) break
                        MacroLog.i("mission not accomplished after the search (pass ${pass + 1} of 2)")
                        if (pass == 0) r.discovered += "map ${r.map + 1}: mission not done after the first search (${missionProgress(r)}), searching again with a looser icon match"
                    }
                    if (!r.missionAccomplished) {
                        // the book is the truth: read it once more before giving up (the exit stays locked until the total is reached)
                        missionCheck(r)
                        if (!r.missionAccomplished && r.missionNeeded != null) {
                            r.discovered += "mission not done: ${missionProgress(r)}"
                            ctx.stop("${r.spec.name}: mission not done, ${missionProgress(r)}: the exit stays locked. The search found no more spots; finish it by hand (the key is spent)")
                        }
                    }
                }
                r.live = mutableListOf() }
                ms.sparkleIcons && ms.layout != null && r.live == null -> ctx.timed("read sparkles") { readSparkles(r, ms) }
                ms.sparkleIcons && ms.layout != null && r.live!!.isNotEmpty() -> ctx.timed("sparkle") { takeSparkleAt(r, ms, r.live!!.removeAt(0)) }
                // on a path: its legs in order (chests, sparkles), then the exit
                ms.path != null && r.pos != null && r.legsDone < ms.path.size && ms.path[r.legsDone].target != "exit" -> {
                    val leg = ms.path[r.legsDone]
                    val off = (leg.sparkle != null && !collects(ctx, "sparkles")) || (leg.fish != null && !collects(ctx, "fish")) ||
                        (leg.jar != null && !collects(ctx, "jars"))
                    val opened = ctx.stats["chests"] ?: 0
                    ctx.timed(leg.target) { when {
                        off -> { MacroLog.i("${leg.target}: left out (its option is off)"); r.offPlan = "the stop before is switched off" }
                        leg.chest != null && leg.chest < ms.chests.size -> takeChest(r, ms, ms.chests[leg.chest])
                        leg.sparkle != null && leg.sparkle < ms.sparkles.size -> takeSparkle(r, ms, leg, ms.sparkles[leg.sparkle])
                        leg.fish != null && leg.fish < ms.fish.size -> takeFish(r, ms, leg, ms.fish[leg.fish])
                        leg.jar != null && leg.jar < ms.jars.size -> takeJar(r, ms, leg, ms.jars[leg.jar])
                        leg.horror != null && leg.horror < ms.horrors.size -> takeHorror(r, ms, leg, ms.horrors[leg.horror])
                        leg.boss != null && leg.boss < ms.bosses.size -> takeBoss(r, ms, leg, ms.bosses[leg.boss])
                        else -> MacroLog.i("path leg ${leg.target}: nothing to do")
                    } }
                    if (ms.unchecked) Trail.event(ctx, "stop", "dungeon" to spec.name, "map" to idx + 1, "target" to leg.target,
                        "stored" to leg.chest?.let { ms.chests.getOrNull(it) }?.let { listOf(it.x, it.y) },
                        "party" to r.pos?.let { listOf(it.x, it.y) }, "party_from" to source(r, r.pos), "opened" to ((ctx.stats["chests"] ?: 0) > opened))
                    r.legsDone++
                }
                // chests the pictures do not place: the map is walked through once, looking for them
                ms.chestsUnknown && ms.unchecked && ms.layout != null && !ms.boss && !r.dry && idx !in r.chestSearched &&
                    !option(ctx, "without_chests") -> ctx.timed("chest search") { searchChests(r, ms, idx) }
                r.chestsDone < ms.chests.size -> ctx.timed("chest ${r.chestsDone + 1}") { takeChest(r, ms, ms.chests[r.order.getOrElse(r.chestsDone) { r.chestsDone }]) }
                // the rewards first: a chest missed on the way gets a second, slower try by the area map
                r.retryLater.isNotEmpty() && ms.layout != null -> ctx.timed("chest second try") { retryChest(r, ms, r.retryLater.removeAt(0)) }
                // boss stops no planned walk covered
                r.bossesDone < ms.bosses.size && ms.layout != null -> ctx.timed("boss ${r.bossesDone + 1}") { takeBoss(r, ms, null, ms.bosses[r.bossesDone]) }
                // every stop done: the enemies still left, when the map's can run out and the user wants them all
                !r.cleared && !r.onBossMap && (ms.exit != null || ms.choice.isNotEmpty()) && defeatAll(ctx) -> {
                    // a chest search or a battle can have moved the party: its spot first (the back and forth stays on its street)
                    val l = ms.layout
                    if (r.unsure && l != null) r.pos?.let { p -> readSpot(r, l, p, "the party's spot before defeating the enemies left")?.let { r.pos = it; r.planPos = it } }
                    val wall = ctx.timed("defeat all") { grind(r, ms) }
                    if (wall != null && l != null) {
                        // the last walk ended at its street's end: a short walk into the wall there makes the followed spot exact,
                        // so no read of the spot (which can be a little off) replaces it
                        Stick.walk(ctx, wall, table(r, ms).let { it.holdMs(it.wallMargin) }.toLong()); ctx.wait(0.5)
                        r.lastDir = 0.0
                        r.unsure = fight(r)
                    } else if (r.pos != null) { r.unsure = true; r.lastDir = 0.0 }  // the fights moved the party a little: read its spot once before the exit
                }
                // a part run stops here, before the exit: another pass starts again from the arrival spot
                parts != null && parts.stopsBeforeExit && part == parts.to -> {
                    if (r.pass < parts.repeat) nextPass(r, ms, parts) else { r.partEnd = true; MacroLog.status("Map ${idx + 1}: part run done, stopped before the exit") }
                }
                ms.free -> ctx.timed("way") { findWay(r, ms, idx) }
                // several bosses, the last map with a drawn way too: the portal out first, that way only when none is found
                spec.bossStops > 0 && idx == spec.maps.lastIndex && ms.ways.size >= 2 && !r.portalLooked -> {
                    r.portalLooked = true
                    r.leaving = true
                    r.searched += "map ${idx + 1}: ${r.bossesBeaten} of ${spec.bossStops} bosses fought; the portal out has no stored spot: looking for it"
                    ctx.timed("sweep") { lookAround(r, ms) }
                    // the look moved the party: its spot is read before the next walk
                    r.exitTries = 1; r.unsure = r.pos != null
                }
                ms.searches && ms.exit != null -> ctx.timed("way") { tryWays(r, ms, idx) }
                ms.choice.isNotEmpty() -> ctx.timed("route choice") { chooseRoute(r, ms, idx) }
                // maps picked at random: before `exit`, as the next map is not the next of the list
                spec.pick > 0 && ms.exits.isNotEmpty() -> {
                    r.caps?.exitRound()?.let { carefulStop(r, ms, it) }
                    ctx.timed("door") { chooseDoor(r, ms, idx) }
                }
                ms.exit != null -> {
                    r.caps?.exitRound()?.let { carefulStop(r, ms, it) }
                    ctx.timed("exit") { leave(r, ms, idx) }
                }
                else -> {
                    // several bosses and no way drawn on the last map: the portal out is unlocked somewhere on it
                    if (spec.bossStops > 0 && idx == spec.maps.lastIndex && !r.leaving) {
                        r.leaving = true
                        r.searched += "map ${idx + 1}: ${r.bossesBeaten} of ${spec.bossStops} bosses fought; the portal out has no stored spot: looking for it"
                    }
                    ctx.timed("sweep") { lookAround(r, ms) }
                }
            } } finally { ctx.timings.end(mapPart) }
            if (r.partEnd) return Parts.outcome(parts!!, r.pass)
            if (r.bossBeaten || r.leftDungeon) return finish(r)
        }
        return "${spec.name}: gave up after 300 steps"
    }

    /**
     * A map with several starts ([MapSpec.starts]): one look tells which the party is at (by its marker, else by the
     * streets shown), and that start's map takes this map's place for the run. None fits: stop with a screenshot.
     */
    private fun pickStart(r: Run, idx: Int) {
        val ctx = r.ctx
        val starts = r.spec.maps[idx].starts
        AreaNav.align = null
        var got: Int? = null
        for (attempt in 0..1) {
            val view = AreaNav.look(ctx, why = "which of this map's starts the party is at") { emptyList() }
            got = StartPick.byMarker(starts.map { it.arrival }, view.candidates)
                ?: SameTitle.byStreets(starts.mapIndexedNotNull { i, s -> s.layout?.let { i to it } }, view.candidates, view.streets())
            if (got != null) break
            ctx.wait(1.5)
        }
        val start = got ?: run {
            val what = "map ${idx + 1}: none of its ${starts.size} stored starts fits where the party stands"
            Trail.missing(ctx, what, r.trailFields())
            ctx.stop("${r.spec.name}: stopped, $what; " + (if (r.entered) "key spent, " else "") + "party still inside")
        }
        MacroLog.i("map ${idx + 1}: start ${start + 1} of ${starts.size}, at ${starts[start].arrival?.let { fmt(it) }}")
        Trail.event(ctx, "start", "dungeon" to r.spec.name, "map" to idx + 1, "start" to start + 1)
        r.spec = r.spec.copy(maps = r.spec.maps.mapIndexed { i, m -> if (i == idx) starts[start] else m })
    }

    /** [sweep], counted on an unchecked map: it stops instead of looking around for ever. */
    private fun lookAround(r: Run, ms: MapSpec) {
        r.caps?.sweepRound()?.let { carefulStop(r, ms, it) }
        sweep(r)
        // (a sweep that found a chest or the way on leaves early and marks the map as maybe changed)
        if (!r.moved && !r.bossBeaten) r.caps?.sweepFoundNothing()
    }

    /** An unchecked map that does not get on: screenshot, say where the party is, stop. A part run goes on from here with no key. */
    private fun carefulStop(r: Run, ms: MapSpec, why: String): Nothing {
        val what = "map ${r.map + 1} (${ms.names.first()}): $why"
        Trail.missing(r.ctx, what, r.trailFields())
        r.ctx.stop("${r.spec.name}: stopped, $what; party at ${r.pos?.let { fmt(it) } ?: "a spot not read"}; " +
            (if (r.entered) "key spent, " else "") + "party still inside. Start again with from = ${r.map + 1} (no key is spent)")
    }

    private fun wayKey(r: Run, idx: Int) = "ways.${r.spec.id}.${idx + 1}"

    private fun onKey(r: Run, idx: Int) = "on.${r.spec.id}.${idx + 1}"

    private fun learnedWay(r: Run, idx: Int) = runCatching { r.ctx.store.get(onKey(r, idx))?.toIntOrNull() }.getOrNull()

    /** A way back led to map [idx], walked before: its stops are not walked again. */
    private fun backOn(r: Run, idx: Int) {
        val ms = r.walkedSpecs[idx] ?: r.spec.maps[idx]
        r.returnTo = null
        // the way that led on from here ended in a dead end: not learned any more
        runCatching { r.ctx.store.put(onKey(r, idx), "") }
        r.leftBy[idx]?.let { r.pos = it; r.planPos = it }
        r.map = idx; r.fitted = ms; r.shift = 0.0; r.live = mutableListOf(); r.cleared = true; r.leaving = false
        r.chestsDone = ms.chests.size; r.bossesDone = ms.bosses.size; r.legsDone = ms.path?.size ?: 0
        r.retryLater.clear()
        r.mapTitle = r.titles[idx] ?: r.rawTitle
        r.mapNamed = Ocr.norm(r.mapTitle).contains(Ocr.norm(r.spec.name))
        AreaNav.align = if (r.spec.areaMapScrolls || ms.scrolls) ms.layout else null
        Route.cameraEdge = ms.cameraEdge
        task(r, "Map ${idx + 1}: back again, its stops are done")
    }

    /**
     * The end of a map with several ways: they are tried one after another ([WaySearch.order]) until one leads to a
     * later map, which is learned. A way that leads to an earlier map is taken back again. A map with no other way the
     * stored streets reach is left by the way the party came in at. Nothing left stops the run.
     */
    private fun tryWays(r: Run, ms: MapSpec, idx: Int) {
        val ctx = r.ctx
        if (r.dry) ctx.stop("failed: dry run: trying a way would tap: run the part up to this map without Dry run")
        val layout = ms.layout ?: carefulStop(r, ms, "it has no stored streets to walk to a way")
        r.walkedSpecs[idx] = ms
        val arrival = r.arrivals[idx] ?: -1
        val candidates = r.spec.maps.indices.filter { it != idx }
        task(r, "Map ${idx + 1}: trying the ways on")
        while (true) {
            if (r.wayChanges >= WaySearch.MAX_CHANGES) carefulStop(r, ms, "the way on was not found in ${WaySearch.MAX_CHANGES} map changes")
            val tried = ms.ways.indices.filter { "$idx.$it" in r.waysTried }.toSet()
            val from = r.pos ?: ms.arrival ?: ms.ways.first()
            val n = WaySearch.order(layout, from, ms.ways, arrival, tried, learnedWay(r, idx), emptyList()).firstOrNull()
            if (n == null) {
                if (tried.isNotEmpty() || arrival < 0 || idx == 0) carefulStop(r, ms, "every way was tried and none leads on")
                r.searched += "map ${idx + 1}: no other way can be walked to from here (a dead end): back by the way in"
                val got = takeWay(r, ms, ms.ways[arrival], idx, candidates)
                if (got == null || got >= idx) carefulStop(r, ms, "the way back did not lead back")
                r.wayChanges++
                r.returnTo = got; r.nextMap = got; r.moved = true
                return
            }
            r.waysTried += "$idx.$n"
            val way = ms.ways[n]
            val got = takeWay(r, ms, way, idx, candidates)
            when {
                got == null -> MacroLog.i("the way at ${fmt(way)} did not take the party on")
                got < idx -> {
                    r.wayChanges++
                    r.searched += "map ${idx + 1}: the way at ${fmt(way)} leads back to map ${got + 1}: taken back again"
                    if (pressHere(r, idx = got, candidates = r.spec.maps.indices.filter { it != got }, door = null) != idx)
                        carefulStop(r, ms, "the way back from map ${got + 1} did not lead here again: take it by hand")
                    r.wayChanges++
                    r.pos = way
                }
                else -> {
                    r.wayChanges++
                    if (learnedWay(r, idx) != n) {
                        runCatching { ctx.store.put(onKey(r, idx), "$n") }
                        Trail.event(ctx, "way_on", "dungeon" to r.spec.name, "map" to idx + 1, "way" to listOf(way.x, way.y), "to" to got + 1)
                        r.searched += "way found: the one at ${fmt(way)} on map ${idx + 1} leads on to map ${got + 1}"
                    }
                    r.leftBy[idx] = way
                    r.moved = true; r.nextMap = got
                    return
                }
            }
        }
    }

    /** Walks to the way at [door] on map [idx] and takes it: the map the party is then on, or null when it did not take it on. */
    private fun takeWay(r: Run, ms: MapSpec, door: Point, idx: Int, candidates: List<Int>): Int? {
        val ctx = r.ctx
        val leg = plannedLeg(r, ms, door, "door")
        if (leg != null) walkLeg(r, ms, leg, door) else searchWalk(r, ms.layout!!, door, "way at ${fmt(door)} (no fixed path)")
        fight(r)
        r.pos = door
        val seg = ms.layout?.let { Route.segOf(it, door) }
        // a way drawn at its street's end: a little further into the wall when no sign shows
        val wall = seg?.let { if (ms.layout!!.hi(it) - door.x <= door.x - ms.layout!!.lo(it)) 1.0 else -1.0 }
        return pressHere(r, idx, candidates, wall?.let { it to table(r, ms).holdMs(WALL_PUSH).toLong() })
    }

    /**
     * Presses the "!" or ground sign where the party stands on map [idx] and answers its question (Yes only when it
     * spends nothing): the map the party is on after it, or null when it did not take it on. [door] is the push tried
     * when no sign shows.
     */
    private fun pressHere(r: Run, idx: Int, candidates: List<Int>, door: Pair<Double, Long>?): Int? {
        val ctx = r.ctx
        fun sign(): Match? {
            var mark: Match? = null
            val until = System.currentTimeMillis() + 3000
            while (mark == null && System.currentTimeMillis() < until) {
                ctx.refresh()
                mark = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE) ?: ARROWS.mapNotNull { ctx.find(it) }.minByOrNull { abs(it.center.x - 0.5) }
                if (mark == null) ctx.wait(0.25)
            }
            return mark
        }
        r.expect = idx + 1
        var mark = sign()
        if (mark == null && door != null) { Stick.walk(ctx, door.first, door.second); ctx.wait(0.4); fight(r); mark = sign() }
        mark?.let { ctx.tap(it); ctx.wait(1.5) }
        val got = readDoor(r, idx, candidates, pressed = mark != null)
        when (got) {
            is Door.Moved -> {}
            is Door.Asked -> {
                val yes = DoorChoice.mayAnswerYes(got.text, r.spec.currency)
                MacroLog.i("question at the way: '${got.text.take(120)}' → ${if (yes) "Yes" else "No"}")
                ctx.tapExact(if (yes) got.yes else got.no); ctx.wait(if (yes) 2.0 else 1.5)
                if (!yes) { r.searched += "map ${idx + 1}: a way asked '${got.text.take(100)}': answered No (it may spend something)"; return null }
                if ("major trial" in Ocr.norm(got.text)) r.bossNext = true
            }
            is Door.Listed -> { ctx.tap(Point(0.5, 0.93)); ctx.wait(1.0); return null }
            is Door.Closed -> { r.searched += "map ${idx + 1}: a way did not open: '${got.text.take(100)}'"; return null }
            is Door.Silent -> {
                if (mark == null) Trail.missing(ctx, "map ${idx + 1}: no \"!\" or sign at a way", r.trailFields())
                return null
            }
        }
        return landed(r, idx).takeIf { it != idx }
    }

    /** The map the party came to from map [idx]. Null when it is still on it or no title is read. */
    private fun landed(r: Run, idx: Int): Int? {
        waitForField(r.ctx, 8); r.ctx.wait(0.5)
        r.expect = idx + 1
        val titled = arrivalTitle(r, idx, 6.0)
        if (titled != null) return titled
        val now = whereAmI(r)
        // map names that are cut off don't tell an earlier map: its title as it read before does
        if (cutStem(r.spec.maps.first().names.first()) != null) {
            val seen = r.titles.entries.filter { it.key != idx && it.value.isNotBlank() && Ocr.similarity(r.rawTitle.trim(), it.value.trim()) >= SEEN_TITLE }
            seen.firstOrNull()?.let { return it.key }
        }
        return now
    }

    private const val SEEN_TITLE = 0.95

    /**
     * The end of a map where a route is picked: each stored spot in turn, press what shows there (a "!" or a ground
     * sign) and read it. Yes only to a question that names the chosen route and no other; every other question is
     * answered No. Never more presses than there are choices drawn; nothing found stops the run, with a screenshot.
     */
    private fun chooseRoute(r: Run, ms: MapSpec, idx: Int) {
        val ctx = r.ctx
        val chosen = r.spec.route ?: ctx.stop("${r.spec.name}: stopped, map ${idx + 1} has a route choice and the dungeon lists no routes")
        task(r, "Map ${idx + 1}: picking the route ($chosen)")
        if (r.dry) ctx.stop("failed: dry run: the route choice would tap: run the part up to map ${idx + 1} without Dry run")
        val key = "route.${r.spec.id}.$chosen"
        val known = runCatching { ctx.store.get(key)?.toIntOrNull() }.getOrNull()
        val targets = RouteChoice.targets(ms.choice.map { it.x to it.y }, ms.choiceCount, known).map { Point(it.first, it.second) }
        val answered = LinkedHashSet<String>()
        var tries = 0
        for (target in targets) {
            if (tries >= ms.choiceCount) break
            val leg = plannedLeg(r, ms, target, "route choice")
            if (leg != null) walkLeg(r, ms, leg, target) else searchWalk(r, ms.layout!!, target, "route choice at ${fmt(target)} (no fixed path)")
            fight(r)
            var mark: Match? = null
            val until = System.currentTimeMillis() + 3000
            while (mark == null && System.currentTimeMillis() < until) {
                ctx.refresh()
                mark = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE) ?: ARROWS.mapNotNull { ctx.find(it) }.minByOrNull { abs(it.center.x - 0.5) }
                if (mark == null) ctx.wait(0.25)
            }
            if (mark == null) { MacroLog.i("route choice: no \"!\" or sign at ${fmt(target)}"); continue }
            ctx.tap(mark); ctx.wait(1.5)
            val before = answered.size
            val taken = readChoice(r, idx, chosen, answered)
            // on a map with "!" pairs a press can have moved the party: its spot is read before the next walk
            if (taken == null) { if (ms.layout?.warps?.isNotEmpty() == true) r.unsure = true; continue }
            // a question that named another route: its spot is kept, for a run that picks that one
            if (!taken && answered.size > before) RouteChoice.named(answered.last(), r.spec.routes).singleOrNull()?.takeIf { it != chosen }?.let { other ->
                ms.choice.indices.minByOrNull { abs(ms.choice[it].x - target.x) + abs(ms.choice[it].y - target.y) }
                    ?.let { runCatching { ctx.store.put("route.${r.spec.id}.$other", "$it") } }
            }
            if (taken) {
                val spot = ms.choice.indices.minByOrNull { abs(ms.choice[it].x - target.x) + abs(ms.choice[it].y - target.y) }
                runCatching { ctx.store.put(key, "$spot") }
                r.moved = true
                r.expect = idx + 1
                val titled = arrivalTitle(r, idx, 6.0)
                if (titled != null) { waitForField(ctx, 8); ctx.wait(0.5); r.nextMap = titled }
                return
            }
            tries++
        }
        val what = "map ${idx + 1}: the route '$chosen' was not found at the choice (" +
            (if (answered.isEmpty()) "no question read" else "read: ${answered.joinToString(" / ")}") + ")"
        Trail.missing(ctx, what, r.trailFields())
        ctx.stop("${r.spec.name}: stopped, $what; " + (if (r.entered) "key spent, " else "") +
            "party still inside. Pick the route by hand, then start again with from = ${idx + 2} (no key is spent)")
    }

    /**
     * What the press at a route choice opened: true when the chosen route was taken, false when another box was turned
     * down, null when nothing opened.
     */
    private fun readChoice(r: Run, idx: Int, chosen: String, answered: MutableSet<String>): Boolean? {
        val ctx = r.ctx
        var talked = false
        repeat(20) {
            if (Battle.inBattle(ctx)) { fight(r); return@repeat }
            val lines = ctx.readText()
            val all = lines.joinToString(" ") { Ocr.norm(it.text) }
            val text = lines.joinToString(" ") { it.text }
            val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" }
            val no = lines.firstOrNull { Ocr.norm(it.text) == "no" }
            if (purchaseHit(ctx, all) != null || buyWords(ctx).any { it in all }) {
                no?.let { ctx.tapExact(it.center) }
                ctx.stop("${r.spec.name}: safety stop at the route choice, something is asked to be bought: '${text.take(120)}'; nothing bought")
            }
            if (yes != null && no != null) {
                answered += "'${text.take(80)}'"
                // a dungeon with its own currency: the chosen route is taken only when the question spends nothing
                val free = !Price.refuses(text) && (r.spec.currency.isEmpty() || DoorChoice.mayAnswerYes(text, r.spec.currency))
                if (!free) r.searched += "map ${idx + 1}: a question asked '${text.take(100)}': answered No (it may spend something)"
                return if (free && RouteChoice.answer(text, r.spec.routes, chosen) == RouteChoice.Answer.CHOSEN) {
                    MacroLog.i("route choice: '${text.take(120)}' → Yes")
                    ctx.tapExact(yes.center); ctx.wait(2.0)
                    true
                } else {
                    MacroLog.i("route choice: '${text.take(120)}' not taken (it does not name only '$chosen', or spends something) → No")
                    ctx.tapExact(no.center); ctx.wait(1.5)
                    false
                }
            }
            // the trader beside the choice answered the press: closed, nothing exchanged
            if (r.spec.trader && closeTrader(r, lines)) return false
            // a list of the routes: the chosen one's own line
            val option = lines.firstOrNull { RouteChoice.answer(it.text, r.spec.routes, chosen) == RouteChoice.Answer.CHOSEN && it.center.y > 0.12 }
            val others = lines.count { RouteChoice.named(it.text, r.spec.routes).isNotEmpty() }
            if (option != null && others > 1) {
                MacroLog.i("route choice: the list's line '${option.text}'")
                ctx.tapExact(option.center); ctx.wait(1.5)
                return@repeat
            }
            ctx.refresh()
            if (ctx.find("field_menu_button") != null) {
                // the field again with no question: either nothing happened, or the press led on by itself
                val now = whereAmI(r)
                if (now == null || now <= idx) return if (talked) false else null
                if (RouteChoice.answer(r.rawTitle, r.spec.routes, chosen) == RouteChoice.Answer.OTHER) {
                    ctx.stop("${r.spec.name}: stopped, the choice led to another route with no question ('${r.rawTitle.trim()}'); " +
                        "party still inside. Set the route option to it and start again with from = ${now + 1} (no key is spent)")
                }
                r.searched += "map ${idx + 1}: the route was taken with no question (title '${r.rawTitle.trim()}')"
                return true
            }
            talked = true
            answered += "'${text.take(80)}'"
            ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
        }
        return false
    }

    /** What walking to place a drawing gave: the line-up (null when still unsure), where the party now stands and the last streets read. */
    private class Walked(val found: CarefulRun.Found?, val party: Point?, val live: AreaNav.Layout?)

    /**
     * One look at the area map while placing a drawing: the party (the marker nearest [last]) and the streets shown.
     * A battle that starts as the look is taken hides the map: it is fought and the look taken again.
     */
    private fun placingLook(r: Run, last: Point): Pair<Point?, AreaNav.Layout?> {
        var party: Point? = null
        var streets: AreaNav.Layout? = null
        for (attempt in 1..PLACE_LOOKS) {
            val view = AreaNav.look(r.ctx, why = "first run of this map: walking its streets to place the drawing") { emptyList() }
            party = view.candidates.minByOrNull { abs(it.x - last.x) + 3 * abs(it.y - last.y) }
            streets = view.streets()
            if (party != null && streets != null) break
            if (attempt < PLACE_LOOKS) {
                r.ctx.wait(1.5)
                fight(r)
            }
        }
        return party to streets
    }

    /**
     * Walks the party's street to one end, to the other, and back to the middle (so the marker covers neither end), so
     * that the area map shows the whole of it. Null when an end was not reached. No stored number is used.
     */
    private fun wholeStreet(r: Run, from: Point): Pair<Point, AreaNav.Layout>? {
        var at = from
        val ends = ArrayList<Double>()
        for (dir in listOf(-1.0, 1.0)) {
            var still = 0
            for (step in 0 until PLACE_STEPS) {
                AreaNav.hold(r.ctx, dir, PLACE_STEP)
                // a battle cuts the hold short: it says nothing about the street's end
                val fought = fight(r)
                val now = placingLook(r, at).first ?: continue
                still = if (!fought && abs(now.x - at.x) < 0.004) still + 1 else 0
                at = now
                if (still >= 2) break
            }
            if (still < 2) { MacroLog.i("placing the drawing: no end of the street found walking ${if (dir < 0) "left" else "right"}"); return null }
            ends += at.x
        }
        AreaNav.hold(r.ctx, -1.0, (ends[1] - ends[0]) / 2)
        fight(r)
        val (party, live) = placingLook(r, at)
        return if (party == null || live == null) null else party to live
    }

    /** Walks under the stair predicted at [stair] and takes it; the party's new spot, or null when there was none to take. */
    private fun tryStair(r: Run, stair: CarefulRun.Stair, from: Point): Point? {
        var at = from
        for (step in 0 until PLACE_STEPS) {
            val d = stair.x - at.x
            if (abs(d) < 0.008) break
            AreaNav.hold(r.ctx, if (d > 0) 1.0 else -1.0, abs(d))
            fight(r)
            at = placingLook(r, at).first ?: at
        }
        for (nudge in listOf(0.0, 0.008, -0.016)) {
            if (nudge != 0.0) { AreaNav.hold(r.ctx, if (nudge > 0) 1.0 else -1.0, abs(nudge)); fight(r); at = placingLook(r, at).first ?: at }
            AreaNav.flick(r.ctx, stair.up)
            fight(r)
            val now = placingLook(r, at).first ?: continue
            if (abs(now.y - at.y) > 0.05) return now
            at = now
        }
        return null
    }

    /**
     * A drawing (`units: picture`) that the streets shown on arrival can't place (the area map draws only what was
     * walked): the party's street is walked from end to end, which tells what stairs it may have; one of them is taken
     * and that street walked too; then the drawing is placed on both ([CarefulRun.fitPicture]). No stored position is
     * walked to before that, except to look for a stair, which either takes the party to another street or does nothing.
     */
    private fun placeByWalking(r: Run, idx: Int, layout: AreaNav.Layout, spot: Point, doors: List<Point>, aspect: Double,
                               gaps: Pair<Double, Double>? = null): Walked {
        val ctx = r.ctx
        task(r, "Map ${idx + 1}: walking the street to place the map")
        fun fit(live: AreaNav.Layout) = if (gaps == null) CarefulRun.fitPicture(layout, live, listOf(spot), doors, aspect)
            else CarefulRun.fitPicture(layout, live, listOf(spot), doors, aspect, gaps.first, gaps.second)
        fun note(what: String, live: AreaNav.Layout) {
            val seen = live.segs.joinToString { "[%.3f, %.3f, %.3f]".format(it.y, it.x1, it.x2) }
            MacroLog.i("placing the drawing, $what: streets $seen")
            Trail.event(ctx, "placing", "map" to idx + 1, "what" to what, "spot" to listOf(spot.x, spot.y),
                "live_segs" to live.segs.map { listOf(it.y, it.x1, it.x2) }, "live_links" to live.links.map { listOf(it.x, it.y1, it.y2) })
        }
        val here = placingLook(r, spot).first ?: return Walked(null, null, null)
        val (at, live) = wholeStreet(r, here) ?: return Walked(null, null, null)
        note("first street walked", live)
        fit(live)?.let { return Walked(it, at, live) }
        val street = CarefulRun.streetAt(live, at) ?: return Walked(null, at, live)
        var party = at
        val fits = if (gaps == null) CarefulRun.streetFits(layout, street, spot, doors, aspect)
            else CarefulRun.streetFits(layout, street, spot, doors, aspect, gaps.first, gaps.second)
        for (stair in CarefulRun.stairsOn(layout, street, fits).take(PLACE_STAIRS)) {
            task(r, "Map ${idx + 1}: looking for stairs ${if (stair.up) "up" else "down"} to place the map")
            val up = tryStair(r, stair, party)
            if (up == null) { party = placingLook(r, party).first ?: party; continue }
            task(r, "Map ${idx + 1}: walking the second street to place the map")
            val (end, both) = wholeStreet(r, up) ?: return Walked(null, up, null)
            note("second street walked", both)
            return Walked(fit(both), end, both)
        }
        return Walked(null, party, live)
    }

    /**
     * The arrival on an unchecked map with a layout: one look at the area map, the stored layout lined up with it, and the
     * walk planned over the result. When the line-up is unsure the stored values are kept and the run outcome says so.
     */
    private fun firstLook(r: Run, idx: Int, stored: MapSpec) {
        val ctx = r.ctx
        val layout = stored.layout ?: return
        // just come in (from the door or the map before), not a run that began here
        val fresh = r.map >= 0 || r.entered
        // the look is taken as drawn: the streets and the party marker must be in the same place
        AreaNav.align = null
        var live: AreaNav.Layout? = null
        var parties: List<Point> = emptyList()
        var aspect = 0.0
        var icons: List<Point> = emptyList()
        // the spots the party can have come in at (none to hold it to on a run that began here)
        val doors = stored.arrival?.let { listOf(it) } ?: stored.ways
        val ways = if (!fresh) emptyList() else doors
        // (a drawing's ways are picture pixels: nothing on the screen can be at one)
        fun atDoor() = if (stored.picture) null else CarefulRun.atDoor(parties, ways)
        for (attempt in 0..1) {
            val view = AreaNav.look(ctx, why = "first run of this map: line the stored layout up") { f ->
                val spots = (r.spec.pick > 0 || stored.free) && stored.sparkleIcons && stored.sparkles.isNotEmpty()
                if ((mixes(stored) || spots) && collects(ctx, "sparkles")) sparkleIconsOn(ctx, f, stored) else emptyList()
            }
            icons = view.targets
            live = view.streets()
            if (view.h > 0) aspect = view.w.toDouble() / view.h
            parties = view.candidates
            if ((live != null && parties.isNotEmpty()) || atDoor() != null) break
            ctx.wait(1.5)
        }
        // the party at a stored way in: the stored values are right, no streets needed
        val there = atDoor()
        if (there != null) MacroLog.i("map ${idx + 1}: the party is at the stored way in ${fmt(there.party)}: the stored layout is taken as it is")
        var found = there ?: live?.let { if (stored.picture) CarefulRun.fitPicture(layout, it, parties, ways, aspect) else CarefulRun.fit(layout, it, parties, ways) }
        // a drawing that can't be placed from what shows on arrival: walk streets until it can ([placeByWalking])
        var walkedTo: Point? = null
        if (stored.picture) {
            // where the party came in, kept for a later run that begins on this map after it has moved
            val key = "spot.${r.spec.id}.${idx + 1}"
            // (a picked map is entered at either door, so another run's spot says nothing)
            val kept = if (fresh || r.spec.pick > 0) null else runCatching { ctx.store.get(key)?.split(",")?.let { Point(it[0].toDouble(), it[1].toDouble()) } }.getOrNull()
            val spot = kept ?: parties.firstOrNull()
            if (fresh && spot != null) runCatching { ctx.store.put(key, "${spot.x},${spot.y}") }
            // a drawing sits in the middle of the area map: the way in alone can give its scale
            if (found == null && spot != null && (fresh || kept != null)) {
                val c = CarefulRun.fitCentred(layout, live, spot, doors, aspect)
                if (c != null) {
                    found = c
                    // (on a run that began here the party has moved since it came in)
                    if (!fresh) walkedTo = parties.firstOrNull { Route.segOf(c.fit.layout(layout), it) != null }
                    MacroLog.i("map ${idx + 1}: drawing placed from the way in ${fmt(spot)} and the middle of the map " +
                        "(scale ${"%.7f".format(c.fit.scale)}, x ${"%+.4f".format(c.fit.dx)}, y ${"%+.4f".format(c.fit.dy)}): not confirmed by any walked street")
                }
            }
            if (found == null && spot != null) {
                val walked = placeByWalking(r, idx, layout, spot, if (fresh || kept != null) doors else emptyList(), aspect)
                found = walked.found
                walkedTo = walked.party
                live = walked.live ?: live
            }
        }
        var ms = found?.let { stored.fitted(it.fit) } ?: stored
        val party = found?.party ?: parties.firstOrNull { !stored.picture && Route.segOf(ms.layout!!, it) != null }
        Trail.event(ctx, "fit", "dungeon" to r.spec.name, "route" to r.spec.route, "map" to idx + 1, "title" to r.rawTitle, "fresh" to fresh,
            "party" to party?.let { listOf(it.x, it.y) },
            "fit" to found?.fit?.let { listOfNotNull(it.scale, it.dx, it.dy, it.yRatio.takeIf { _ -> stored.picture }) },
            "stored_segs" to layout.segs.map { listOf(it.y, it.x1, it.x2) }, "stored_links" to layout.links.map { listOf(it.x, it.y1, it.y2) },
            "live_segs" to live?.segs?.map { listOf(it.y, it.x1, it.x2) }, "live_links" to live?.links?.map { listOf(it.x, it.y1, it.y2) })
        MacroLog.i("first run of map ${idx + 1} (title '${r.rawTitle}'): " + (found?.fit?.let {
            "stored layout lined up (zoom ${"%.3f".format(it.scale)}, x ${"%+.3f".format(it.dx)}, y ${"%+.3f".format(it.dy)})"
        } ?: "no sure line-up, the stored values are kept"))
        if (found == null && stored.picture) {
            // positions in picture pixels mean nothing on the phone: never walked on
            val seen = live?.segs?.joinToString { "[%.3f, %.3f, %.3f]".format(it.y, it.x1, it.x2) } ?: "none read"
            MacroLog.i("map ${idx + 1} live streets: $seen")
            val what = "map ${idx + 1} (${stored.names.first()}): the drawing's layout could not be placed on the area map"
            Trail.missing(ctx, what, r.trailFields())
            ctx.stop("${r.spec.name}: stopped, $what (live streets in the log); " + (if (r.entered) "key spent, " else "") + "party still inside")
        }
        if (found == null) r.searched += "map ${idx + 1}: " + (if (ways.isEmpty() || stored.picture) "" else
            (parties.firstOrNull()?.let { "the party arrived at ${fmt(it)}, not at the stored way in ${ways.joinToString(" or ") { w -> fmt(w) }}; " }
                ?: "the party was not seen on arrival; ")) + "the stored layout could not be lined up with the area map: stored values kept"
        // unlabelled ways: the one the party came in at is the arrival (remembered for a run that begins on this map)
        if (stored.ways.size >= 2) {
            val known = if (fresh) null else runCatching { ctx.store.get(wayKey(r, idx))?.toIntOrNull() }.getOrNull()?.takeIf { it in stored.ways.indices }
            val way = known ?: CarefulRun.arrivalWay(ms.ways, party)
            if (fresh && party != null) runCatching { ctx.store.put(wayKey(r, idx), "$way") }
            else if (known == null) r.searched += "map ${idx + 1}: which way is the exit is a guess (no arrival seen)"
            val exit = if (!ms.searches) 1 - way else {
                // (an arrival not seen is left in: a way that leads back is taken back again)
                r.arrivals[idx] = if (fresh) way else known ?: -1
                WaySearch.order(ms.layout!!, ms.ways[way], ms.ways, r.arrivals.getValue(idx), emptySet(), learnedWay(r, idx), stopsOf(ctx, ms))
                    .firstOrNull() ?: ms.ways.indices.first { it != way }
            }
            ms = ms.copy(arrival = ms.ways[way], exit = ms.ways[exit])
        }
        val start = walkedTo ?: if (fresh) ms.arrival ?: party else party ?: ms.arrival
        val picked = r.spec.pick > 0 || stored.free
        if (picked) {
            // where the party comes in is not stored: this look is it
            ms = ms.copy(arrival = start)
            if (ms.sparkleIcons && ms.sparkles.isNotEmpty() && collects(ctx, "sparkles")) {
                val (shown, any) = DoorChoice.shownSpots(ms.sparkles, sparkleSpots(ms, icons))
                if (!any) r.searched += "map ${r.place}: no sparkle icon matched a stored spot: all ${shown.size} are walked"
                ms = ms.copy(sparkles = shown)
            }
        } else if (ms.arrival == null) r.searched += "map ${idx + 1}: no stored arrival: " +
            (party?.let { "the party was seen at ${fmt(it)}" } ?: "the party was not seen on a street")
        if (start != null && ms.exit != null && AreaNav.moves(ms.layout!!, start, ms.exit!!) == null)
            r.searched += "map ${idx + 1}: the stored streets have no way to the exit"
        // the stored path was planned from the stored values: kept only when nothing moved them
        // (a map with chests and moving sparkles is planned from this look: one order through both)
        val bags = if (mixes(ms)) sparkleSpots(ms, icons) else emptyList()
        if (picked && ms.exits.isNotEmpty()) {
            // one order through the stops to the door that makes the shortest walk
            val stops = stopsOf(ctx, ms)
            ms = ms.copy(exit = start?.let { s -> ms.exits.minByOrNull { CarefulRun.walk(ms.layout!!, s, stops, it) } } ?: ms.exits.first())
        }
        // no line-up, but the party was seen a little off the stored way in: the first walk starts from the seen spot
        // (a sparkle icon looks like the marker too)
        val marker = if (found == null && fresh && !picked && !stored.picture && start != null && start == ms.arrival)
            Route.markerStart(ms.layout!!, start, parties, ms.chests + bags) else null
        if (start != null && (picked || mixes(ms) || ms.path == null || !fresh || (found != null && !found.fit.identity))) {
            val spec = if (mixes(ms)) ms.copy(sparkles = bags) else ms
            // a map planned from this look is planned from the seen spot; a stored path keeps its aims (planned from the way in)
            val path = CarefulRun.path(spec.layout!!, scaled(ctx, spec.walkScale), if (mixes(ms)) marker ?: start else start, stopsOf(ctx, spec), spec.exit)
            if (path == null) r.searched += "map ${idx + 1}: no walk could be planned over the stored streets to every stop"
            ms = spec.copy(path = path)
        }
        if (mixes(ms) && collects(ctx, "sparkles")) {
            MacroLog.i("sparkles on the area map: ${bags.joinToString { fmt(it) }}")
            if (bags.isEmpty()) r.noSparklesOnMap = true
            // planned: the sparkles are stops of the path; not planned: each is taken by itself, before the chests
            r.live = if (start != null && ms.path != null) mutableListOf() else bags.toMutableList()
        }
        if (picked && ms.sparkleIcons) {
            // planned: the sparkles are stops of the path; not planned: each is taken by itself
            if (ms.path != null) ms = ms.copy(sparkleIcons = false)
            else r.live = ms.sparkles.toMutableList()
        }
        r.fitted = ms
        r.shift = 0.0
        val from = marker?.takeIf { ms.path != null }
        if (from != null) MacroLog.i("map ${idx + 1}: the first walk starts from the marker ${fmt(from)}, not the stored way in ${fmt(start!!)}")
        r.pos = from ?: start; r.planPos = if (mixes(ms)) from ?: start else start
        r.order = ms.path?.mapNotNull { it.chest } ?: chestOrder(ms, start)
        AreaNav.align = if (r.spec.areaMapScrolls || ms.scrolls) ms.layout else null
        MacroLog.i("chest order: ${r.order.map { it + 1 }}")
    }

    /** A repeat pass of a dry run: walk back to the map's arrival spot and count the map's stops again. */
    private fun nextPass(r: Run, ms: MapSpec, parts: Parts.Range) {
        val ctx = r.ctx
        val arrival = ms.arrival ?: ctx.stop("failed: part run: map ${r.map + 1} has no stored arrival spot to walk back to")
        task(r, "Map ${r.map + 1}: pass ${r.pass}/${parts.repeat} done, walking back to the arrival spot")
        val leg = plannedLeg(r, ms, arrival, "arrival") ?: ctx.stop("failed: part run: no way back to the arrival spot (the party's spot is not known)")
        walkLeg(r, ms, leg, arrival)
        r.pass++
        r.chestsDone = 0; r.bossesDone = 0; r.legsDone = 0; r.exitTries = 0; r.offPlan = null; r.unsure = false
        r.retryLater.clear(); r.retried.clear(); r.walkOpened.clear(); r.cleared = !ms.enemies
        r.pos = arrival; r.planPos = arrival
        r.order = ms.path?.mapNotNull { it.chest } ?: r.order
        MacroLog.i("part run: pass ${r.pass}/${parts.repeat} starts at the arrival spot ${fmt(arrival)}")
    }

    /** Dry run: is a "!" bubble in view now (looked at for [seconds], never tapped)? */
    private fun bubbleSeen(r: Run, seconds: Double): Boolean {
        val end = System.currentTimeMillis() + (seconds * 1000).toLong()
        while (System.currentTimeMillis() < end) {
            r.ctx.refresh()
            if ((r.ctx.find(BUBBLE) ?: r.ctx.find(BUBBLE_CORE) ?: r.ctx.find(BUBBLE_SMALL) ?: r.ctx.find(JAR_BUBBLE)) != null) return true
            if (Battle.inBattle(r.ctx) && fight(r)) continue
            Thread.sleep(200)
        }
        return false
    }

    /** The chests in the order that makes the shortest walk from [from] through all of them to the exit. */
    private fun chestOrder(ms: MapSpec, from: Point?): List<Int> {
        val layout = ms.layout ?: return ms.chests.indices.toList()
        val start = from ?: ms.arrival ?: return ms.chests.indices.toList()
        fun perms(l: List<Int>): List<List<Int>> = if (l.size <= 1) listOf(l) else l.flatMap { x -> perms(l - x).map { listOf(x) + it } }
        val best = perms(ms.chests.indices.toList()).minByOrNull { order ->
            var at = start
            var cost = 0.0
            for (i in order) { cost += AreaNav.pathCost(layout, at, ms.chests[i]); at = ms.chests[i] }
            ms.exit?.let { cost += AreaNav.pathCost(layout, at, it) }
            cost
        } ?: ms.chests.indices.toList()
        MacroLog.i("chest order: ${best.map { it + 1 }}")
        return best
    }

    /**
     * The dungeon panel's counters, left to right. One OCR line can hold two of them
     * ("5/5 En 16/50"): lines go by x, then the counters in a line by their order in it.
     */
    /**
     * The character the "please include" box names. A name from the dungeon's `requires` list that
     * the screen shows wins (OCR can mangle a name); else what follows "include:" on the same line,
     * when it reads like a name; else the `requires` list itself; null when there's nothing to go by.
     */
    internal fun missingMember(lines: List<Ocr.Line>, requires: List<String>): String? {
        val ordered = lines.sortedWith(compareBy({ (it.center.y * 25).toInt() }, { it.center.x }))
        val all = Ocr.norm(ordered.joinToString(" ") { it.text })
        requires.filter { Ocr.norm(it).isNotEmpty() && Ocr.norm(it) in all }.takeIf { it.isNotEmpty() }?.let { return it.joinToString(" and ") }
        val i = ordered.indexOfFirst { Ocr.norm(it.text).contains("please include") }
        if (i >= 0) {
            // only a name on the same line: the "next" OCR line can be a party member or the screen's
            // title, not the name asked for
            val raw = ordered[i].text.substringAfter(":", "").trim()
            val name = raw.replace(Regex("""[^\p{L}'\-. ]"""), " ").trim().replace(Regex("\\s+"), " ")
            val n = Ocr.norm(name)
            // the box's buttons and the key line aren't names
            if (name.count { it.isLetter() } >= 2 && n !in setOf("back", "move", "skip", "ok", "cancel") &&
                !n.startsWith("using") && "key" !in n.split(" ") && name.split(" ").size <= 4) return name
        }
        return requires.takeIf { it.isNotEmpty() }?.joinToString(" and ")
    }

    /**
     * Close the Another Dungeon panel and map back to the field. A place's box can still be open
     * over the panel, so the close misses it: Back until the screen's title is gone.
     */
    internal fun closePanel(ctx: Context) {
        ctx.tap(AD_CLOSE); ctx.wait(1.5)
        repeat(3) {
            // (a region's screen behind an icon covers the "Another Dungeon" title and carries the icon's name)
            if (ctx.readText(Region(0.0, 0.0, 0.75, 0.12)).none { l ->
                    Ocr.norm(l.text).let { it.contains("another dungeon") || it.contains("otherlands") }
                }) return
            MacroLog.i("still on the Another Dungeon screen: Back")
            ctx.back(); ctx.wait(1.2)
        }
    }

    /** The chosen key's count and the Cat Express Tickets' count from [panelCounters]; null when not read. */
    internal fun keysAndTickets(counters: List<List<Int>>, red: Boolean): Pair<Int?, Int?> {
        val tickets = counters.firstOrNull { it[1] == 50 }?.get(0)
        val keys = if (red) counters.firstOrNull { it[1] == 5 }?.get(0)
            else counters.firstOrNull { it[1] != 5 && it[1] != 50 }?.get(0)
        return keys to tickets
    }

    internal fun panelCounters(lines: List<Ocr.Line>): List<List<Int>> =
        lines.sortedBy { it.center.x }.flatMap { l ->
            // the denominators are 50, 10 or one digit: "5/515/50" (no space read) is 5/5 and 15/50
            Regex("""(\d{1,2})\s*/\s*(50|10|[1-9])(?=\D|$|\d{1,2}\s*/)""").findAll(l.text.replace(Regex("[Oo]"), "0").replace(Regex("[Il|]"), "1"))
                .map { m -> m.groupValues.drop(1).map { v -> v.toInt() } }.toList()
        }

    /**
     * An item name as read by OCR, cleaned: "LOw Class Scroll" → "Low Class Scroll". Null for junk
     * ("X4( X400") with no word of three letters or more.
     */
    internal fun cleanName(raw: String): String? {
        val words = raw.replace(Regex("""[^A-Za-z'\- ]"""), " ").trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.none { w -> w.count { it.isLetter() } >= 3 }) return null
        return words.joinToString(" ") { w -> w.lowercase().replaceFirstChar { it.uppercase() } }
    }

    /**
     * "Obtained Dark Residue x200." → items. The banner can come as several OCR lines and with
     * junk ("Obtained Dark Residue x e x800", "Obtained Dark Residue Dark Residue x800"): the
     * lines are read together, the count is the first "x<number>", the name the words before it.
     */
    internal fun obtained(lines: List<Ocr.Line>): List<Pair<String, Int>> {
        val text = lines.sortedWith(compareBy({ (it.center.y * 25).toInt() }, { it.center.x })).joinToString(" ") { it.text }
        val out = ArrayList<Pair<String, Int>>()
        for (m in Regex("""Obtained\s+(.+?)\s*[x×X]\s*([0-9OoIl,]*[0-9][0-9OoIl,]*)""").findAll(text)) {
            val n = m.groupValues[2].replace(Regex("[Oo]"), "0").replace(Regex("[Il]"), "1").replace(",", "").toIntOrNull() ?: continue
            // drop one-letter junk ("x e"), then a name read twice ("Dark Residue Dark Residue")
            var words = m.groupValues[1].replace(Regex("""[^A-Za-z'\- ]"""), " ").trim().split(Regex("\\s+")).filter { it.length >= 2 }
            if (words.size % 2 == 0 && words.size >= 2 && words.subList(0, words.size / 2).map { it.lowercase() } == words.subList(words.size / 2, words.size).map { it.lowercase() })
                words = words.subList(0, words.size / 2)
            val name = cleanName(words.joinToString(" ")) ?: continue
            out += name to n
        }
        return out
    }

    /** The name already counted that [name] is an OCR variant of ("Medium Class Soroll" → "Medium Class Scroll"), else [name]. */
    internal fun sameName(seen: Map<String, Int>, name: String): String =
        seen.keys.filter { Ocr.similarity(it, name) >= 0.85 }.maxByOrNull { Ocr.similarity(it, name) } ?: name

    private fun noteItems(r: Run, lines: List<Ocr.Line>) {
        Trail.event(r.ctx, "pickup", "map" to r.map + 1, "items" to obtained(lines).map { "${it.first} x${it.second}" })
        for ((raw, n) in obtained(lines)) { val name = sameName(r.items, raw); r.items[name] = (r.items[name] ?: 0) + n }
    }

    /** The screen is one of the end screens that list rewards. */
    private fun rewardScreen(lines: List<Ocr.Line>): Boolean {
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        return "congratulations" in all || "items obtained" in all
    }

    /** The badges a "Congratulations" screen lists with no count: one each. */
    internal fun badgeRows(lines: List<String>): List<String> {
        if (lines.none { "congratulations" in Ocr.norm(it) }) return emptyList()
        return lines.filter { it.trim().endsWith("Badge") }.mapNotNull { cleanName(it.trim().removePrefix("Obtained ")) }
    }

    /**
     * The end screens: "Congratulations" rows ("Medium Class Scroll  × 2", the count read as its own
     * line or on the name's line) and "Items Obtained" ("Dark Residue / Amount 4,250 / Held …").
     * Returns how many rewards were read off this screen.
     */
    private fun noteRewards(r: Run, lines: List<Ocr.Line>): Int {
        fun num(t: String) = t.replace(Regex("[Oo]"), "0").replace(Regex("[Il]"), "1").replace(Regex("[^0-9]"), "").toIntOrNull()
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        var read = 0
        if ("congratulations" in all) {
            val count = Regex("""^\s*[x×X]\s*([0-9OoIl,]+)\s*$""")
            val inline = Regex("""^(.*[A-Za-z]{3}.*?)\s*[x×X]\s*([0-9OoIl,]+)\s*$""")
            for (c in lines) {
                val (name, n) = if (count.matches(c.text)) {
                    // the name to the left on the same row, else just above or below the count (icon grids)
                    val left = lines.filter { it !== c && abs(it.center.y - c.center.y) < 0.03 && it.center.x < c.center.x && Regex("[A-Za-z]{3}").containsMatchIn(it.text) }
                        .maxByOrNull { it.center.x }
                    val near = left ?: lines.filter { it !== c && abs(it.center.x - c.center.x) < 0.12 && abs(it.center.y - c.center.y) < 0.08 &&
                        Regex("[A-Za-z]{3}").containsMatchIn(it.text) && "congratulations" !in Ocr.norm(it.text) }
                        .minByOrNull { abs(it.center.y - c.center.y) }
                    (near?.text?.let { cleanName(it) } ?: continue) to (num(c.text) ?: continue)
                } else {
                    val m = inline.find(c.text) ?: continue
                    (cleanName(m.groupValues[1]) ?: continue) to (num(m.groupValues[2]) ?: continue)
                }
                val key = sameName(r.rewards, name)
                r.rewards[key] = (r.rewards[key] ?: 0) + n
                read++
            }
        }
        if ("items obtained" in all) {
            for (a in lines.filter { Ocr.norm(it.text).startsWith("amount") }) {
                val sameRow = lines.filter { abs(it.center.y - a.center.y) < 0.03 }.sortedBy { it.center.x }.joinToString(" ") { it.text }
                val n = Regex("""[Aa]mount\s*([0-9OoIl,]+)""").find(sameRow)?.groupValues?.get(1)?.let { num(it) } ?: continue
                val name = lines.filter { it.center.y < a.center.y && a.center.y - it.center.y < 0.1 && abs(it.center.x - a.center.x) < 0.2 &&
                    Regex("[A-Za-z]{3}").containsMatchIn(it.text) && !Regex("[0-9]").containsMatchIn(it.text) && !Ocr.norm(it.text).startsWith("items") }
                    .maxByOrNull { it.center.y }?.text?.let { cleanName(it) } ?: continue
                r.rewards[sameName(r.rewards, name)] = n // the run's total of that item (shown once)
                read++
            }
        }
        return read
    }

    /** The run outcome's sparkle part; also remembers a dungeon whose stored sparkle stops showed nothing at all. */
    private fun sparkleReport(r: Run): String {
        // only stops that are dark with the party on them leave the sparkle stops out of later runs
        if (sparklesAllDark(r.partial, r.storedStops, r.storedLit, r.storedUnconfirmed)) runCatching { r.ctx.store.put(goneKey(r.spec.name), "1") }
        if (r.storedLit > 0) runCatching { r.ctx.store.put(goneKey(r.spec.name), "0") }
        val stored = r.spec.maps.any { it.sparkles.isNotEmpty() }
        return when {
            r.sparklesTried > 0 -> "sparkles ${r.sparklesGot}/${r.sparklesTried}" +
                (if (r.sparklesMissed.isNotEmpty()) " (missed: ${r.sparklesMissed.joinToString("; ")})" else "") + "; "
            stored && collects(r.ctx, "sparkles") && sparklesGone(r.ctx, r.spec.name) ->
                "sparkles skipped: none showed at any stop in an earlier run (switch the option sparkles_recheck on to check); "
            r.noSparklesOnMap -> "no sparkles on the map; "
            else -> ""
        }
    }

    /** One line about the run: how long, what it got. Also appended to the app's runs.log. */
    private fun report(r: Run, outcome: String): String {
        val secs = (System.currentTimeMillis() - r.start) / 1000
        // this run's counts (the macro's stats add up over the loop)
        val st = r.ctx.stats.mapValues { (k, v) -> v - (r.base[k] ?: 0) }
        val items = r.items.entries.joinToString { "${it.key} ×${it.value}" }.ifEmpty { "none read" }
        val rewards = r.rewards.entries.joinToString { "${it.key} ×${it.value}" }.ifEmpty { "none read" }
        // (a dry run takes nothing, a skipped one walks nothing)
        val walked = !r.dry && !r.skipped
        val missedChests = if (walked && (st["chests"] ?: 0) < r.chestsTotal) missedChests(r) else emptyList()
        val missedFish = if (walked) r.ledger.missed("fish") else emptyList()
        // chests the list can't name (given up on before they were numbered) keep the search's own lines
        val missedLines = missedChests.ifEmpty { r.missed.toList() }
        val doubts = if (walked) r.ledger.doubtful("chest") else emptyList()
        val text = "$outcome — ${secs / 60}m ${secs % 60}s; " +
            (if (r.skipped) "skipped with a Cat Express Ticket; " else "chests ${st["chests"] ?: 0}/${r.chestsTotal}" +
                (if (missedLines.isNotEmpty()) " (MISSED: ${missedLines.joinToString("; ")})" else "") +
                (if (doubts.isNotEmpty()) " (check: ${doubts.joinToString("; ")})" else "") + ", battles ${st["battles"] ?: 0}; " +
                (if (missedFish.isNotEmpty()) "fish MISSED: ${missedFish.joinToString("; ")}; " else "")) +
            sparkleReport(r) +
            (if (r.clock.isNotEmpty()) "clock left: ${r.clock.joinToString(", ")}; " else "") +
            (if (r.trips.isNotEmpty()) "${r.trips.joinToString("; ")}; " else "") +
            (r.trapReport?.let { "$it; " } ?: "") +
            (r.sectorReport?.let { "$it; " } ?: "") +
            (if (r.scaleNotes.isNotEmpty()) "${r.scaleNotes.joinToString("; ")}; " else "") +
            (if (r.horrorsFought > 0 || r.horrorsMissing.isNotEmpty()) "Horrors fought ${r.horrorsFought}" + (if (r.horrorsMissing.isNotEmpty()) ", not there: ${r.horrorsMissing.joinToString("; ")}" else "") + "; " else "") +
            (if (r.searched.isNotEmpty()) "off the fixed path (walked by the area map): ${r.searched.distinct().joinToString("; ")}; " else "") +
            Teleport.takeSearches().takeIf { it.isNotEmpty() }?.let { "searched the World Map (no fixed path yet): ${it.joinToString("; ")}; " }.orEmpty() +
            DungeonDoor.takeSearches().takeIf { it.isNotEmpty() }?.let { "searched the door map (no stored pan yet): ${it.joinToString("; ")}; " }.orEmpty() +
            (if (r.discovered.isNotEmpty()) "discovery used (no fixed path; positions on the area map): ${r.discovered.joinToString("; ")}; " else "") +
            AreaNav.looksReport()?.let { "area map looks: $it; " }.orEmpty() +
            (if (r.unblocked.isNotEmpty()) "unblocked: ${r.unblocked.groupingBy { it }.eachCount().entries.joinToString { "${it.key} ×${it.value}" }}; " else "") +
            (if (r.paid.isNotEmpty()) "spent: ${r.paid.joinToString("; ")}; " else "") +
            (if (r.shopSpent.isNotEmpty()) "Toto Medals spent: ${r.shopSpent.joinToString("; ")}; " else "") +
            (if (r.sams.isNotEmpty()) "Souvenir Sams: ${r.sams.joinToString(" | ")}; " else "") +
            (if (r.points.isNotEmpty()) "Light/Shadow: ${r.points.joinToString("; ")}; " else "") +
            (if (r.skipped) "" else "chest items: $items; ") + "rewards: $rewards; White Key: ${if (r.phantom) "yes" else "no"}" +
            timeByKind(r).takeIf { it.isNotEmpty() }?.let { k -> "; time: " + k.take(8).joinToString(", ") { "${it.first} ${it.second / 1000}s" } }.orEmpty()
        if (!r.partial) runCatching {
            val o = org.json.JSONObject().put("when", java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date(r.start)))
                .put("dungeon", r.spec.name).put("key", r.key).put("seconds", secs).put("outcome", outcome)
                .put("skipped", r.skipped).put("chests", st["chests"] ?: 0).put("chests_total", r.chestsTotal)
                .put("missed", org.json.JSONArray(missedLines + missedFish)).put("searched", org.json.JSONArray(r.searched.distinct())).put("discovered", org.json.JSONArray(r.discovered)).put("unblocked", org.json.JSONArray(r.unblocked)).put("trips", org.json.JSONArray(r.trips)).put("battles", st["battles"] ?: 0).put("white_key", r.phantom).put("items", org.json.JSONObject(r.items as Map<*, *>))
                .put("time_s", org.json.JSONObject(timeByKind(r).associate { it.first to it.second / 1000 } as Map<*, *>)).put("rewards", org.json.JSONObject(r.rewards as Map<*, *>))
            java.io.File(r.ctx.debugDir.parentFile, "runs.log").appendText(o.toString() + "\n")
        }.onFailure { MacroLog.e("could not save the run report", it) }
        MacroLog.status(text)
        return text
    }

    /**
     * Where this run's time went by kind of part, longest first, in ms: every timed part's own time
     * (without the parts inside it) added up by its name, numbers left out ("fish 2" → "fish"; the
     * dungeon step's own time, between the timed parts, is "other").
     */
    private fun timeByKind(r: Run): List<Pair<String, Long>> = timeByKind(r.ctx.timings.since(r.timesBase))

    internal fun timeByKind(times: Map<String, Timings.Entry>): List<Pair<String, Long>> {
        val out = LinkedHashMap<String, Long>()
        for (path in times.keys) {
            val name = path.substringAfterLast(Timings.SEP)
            // the parts above the dungeon step (the screen handler) hold no time of their own here
            if (name.startsWith("on ") || name == "map") continue
            val kind = when {
                Regex("^map \\d+$").matches(name) || name == "another_dungeon" -> "other"
                else -> name.replace(Regex("\\s*\\d+$"), "")
            }
            val own = Timings.own(times, path)
            if (own > 0) out[kind] = (out[kind] ?: 0L) + own
        }
        return out.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    private fun phantomDone(r: Run) = "${r.spec.name} done: the Phantom Crystal Dimension is open (White Key)"

    // --- 1. entering ------------------------------------------------------------------
    /** Behind one of the door map's icons (the stored door list says which). */
    private fun behindIcon(ctx: Context, dungeon: String) = KnownDoors.find(ctx, dungeon)?.icon != null
    /** Through the Another Dungeon door. A message when the run ends here (skipped), else null. */
    private fun enter(r: Run): String? = r.ctx.timed("enter") { enterInner(r) }

    /** What the dungeon's panel at the door shows: the chosen key's count and the Cat Express Tickets' count. */
    private class Panel(val keys: Int?, val tickets: Int?)

    /**
     * Open the door's panel, the era's tab and the dungeon's own box, and read the counters at the bottom.
     * Null when a White Key is held (the panel is closed again, [Run.heldKey] is set).
     */
    private fun openPanel(r: Run): Panel? {
        val ctx = r.ctx
        val red = r.spec.colour(r.key) == "red"
        // the basic macro dungeon-door (DungeonDoor.kt): the door's "!" (the trip to it from anywhere
        // on the field with go_to_door on), the White Key check, the era tab, the area and the dungeon's label
        val spec = r.spec
        // (a dungeon behind a door map icon takes the difficulty on the icon's screen, before its tile)
        val difficulty = if (r.key == "red") "Very Hard" else "Hard"
        val behindIcon = behindIcon(ctx, spec.name)
        val v = DungeonDoor.via(ctx, DungeonDoor.Door(spec.name, spec.era, null, spec.area, spec.label,
            difficulty = difficulty.takeIf { behindIcon }), whiteKey = !r.ignoreHeldKey)
        if (v.held) {
            r.heldKey = true
            return null
        }
        if (!v.ok) ctx.stop(v.reason)
        v.searched?.let { MacroLog.i("off the fixed path (door map): $it") }
        // the panel's counters at the bottom, left to right: green keys, red keys, Cat Express Tickets
        // (behind an icon they sit further left, and there is no ticket counter)
        val left = if (behindIcon) 0.35 else 0.5
        val bottom = LiveLog.without { ctx.readText() }.filter { it.center.y > 0.85 && it.center.x > left }
        // OCR reads 0 as O at times ("16/5O")
        val counters = panelCounters(bottom)
        // each counter by its denominator, never by its place (a counter OCR missed shifts the rest):
        // red keys "/5", Cat Express Tickets "/50", green keys the other one
        val (keys, tickets) = keysAndTickets(counters, red)
        if (keys == null || tickets == null || counters.size < 3) MacroLog.i("panel counters read: ${bottom.joinToString(" | ") { it.text }} → $counters")
        MacroLog.i("keys (${if (red) "red" else "green"}): ${keys ?: "not read"}; Cat Express Tickets: ${tickets ?: "not read"}")
        return Panel(keys, tickets)
    }

    private fun enterInner(r: Run): String? {
        val ctx = r.ctx
        val difficulty = if (r.key == "red") "Very Hard" else "Hard"
        val red = r.spec.colour(r.key) == "red"
        if (!waitForField(ctx)) ctx.stop("failed: not on the field: start on the field, or next to the Another Dungeon door in the Spacetime Rift")
        // chests with no known place are searched for on an unchecked map with streets; elsewhere the run asks first
        val unknown = r.spec.maps.filter { it.chestsUnknown }
        val unsearchable = unknown.filter { it.layout == null || !it.unchecked }
        if (unsearchable.isNotEmpty() && !option(ctx, "without_chests")) ctx.stop("${r.spec.name}: not entered, no key spent: where its " +
            "${unsearchable.sumOf { it.chestsCount }} chests are is not known, so they would be left behind. Switch on \"Without chests\" to run anyway")
        task(r, "Entering ${r.spec.name} ($difficulty)")
        val panel = openPanel(r)
        if (panel == null) return "a White Key is held (the Phantom Crystal Dimension is open): not entering"
        val (keys, tickets) = panel.keys to panel.tickets
        if (keys != null && keys < r.spec.keyCost) {
            // the panel offers to buy keys: never; the loop ends here
            closePanel(ctx)
            r.outOfKeys = true
            return "out of ${if (red) "red" else "green"} keys" + (if (r.spec.keyCost > 1) " ($keys left, a run takes ${r.spec.keyCost})" else "")
        }
        val skip = option(ctx, "cat_ticket") && (tickets ?: 0) >= r.spec.ticketCost
        if (option(ctx, "cat_ticket") && !skip) MacroLog.i("no Cat Express Ticket to use: walking the dungeon instead")
        if (behindIcon(ctx, r.spec.name)) {
            // the dungeon's own tile asks for the key
            val tile = KnownDoors.find(ctx, r.spec.name)?.label ?: r.spec.label ?: r.spec.name
            tapText(r, tile, minY = 0.2) ?: ctx.stop("failed: no '$tile' tile for ${r.spec.name} ($difficulty): ${seen(ctx)}")
        } else {
            tapText(r, difficulty, exact = true, minX = 0.6) ?: ctx.stop("failed: no '$difficulty' entry for ${r.spec.name}: ${seen(ctx)}")
        }
        ctx.wait(2.0)
        // "Using Green Key×1 to move to <dungeon> (Hard)."
        val lines = ctx.readText()
        // "In order to move to <dungeon> (Hard) please include: <a character>": Move stays greyed out
        if (lines.any { Ocr.norm(it.text).contains("please include") }) {
            val who = missingMember(lines, r.spec.requires)
            MacroLog.i("the game asks for a character: ${lines.joinToString(" | ") { it.text }} → ${who ?: "not read"}")
            // the box's Back, then the dungeon panel and the era map: the run leaves the field as it found it
            tapText(r, "Back", exact = true)
            ctx.wait(1.0)
            closePanel(ctx)
            val party = Party.number(ctx.params["party"])?.let { "party $it" } ?: "the party in front"
            ctx.stop(if (who != null) "${r.spec.name} needs $who in the party, and $party doesn't have $who: " +
                    "add $who to it (or pick a party with $who), then start again"
                else "${r.spec.name} needs a character $party doesn't have (the game's box named them, OCR couldn't read it): " +
                    "add them to the party, then start again")
        }
        val using = lines.firstOrNull { Ocr.norm(it.text).startsWith("using") }?.text ?: ""
        val keyWord = if (red) "red" else "green"
        if (!Ocr.norm(using).contains(keyWord)) {
            tapText(r, "Back", exact = true)
            ctx.stop("expected a $keyWord key for $difficulty but the game says: '$using'")
        }
        if (r.spec.portal.isNotEmpty() && !PortalEntry.doorBox(lines.joinToString(" ") { it.text }, r.spec.portal)) {
            tapText(r, "Back", exact = true)
            ctx.stop("${r.spec.name}: not entered, no key spent: the door's box does not name the Vortex: ${lines.joinToString(" | ") { it.text }.take(160)}")
        }
        if (skip) {
            tapText(r, "Skip", exact = true) ?: ctx.stop("no Skip button (Cat Express Ticket): ${seen(ctx)}")
            // Skip has no confirmation: straight to "Congratulations" and the items
            ctx.count("cat_tickets")
            r.skipped = true
            ctx.wait(3.0)
            return finish(r)
        }
        tapText(r, "Move", exact = true) ?: ctx.stop("failed: no Move button: ${seen(ctx)}")
        ctx.count("entered")
        r.entered = true
        if (unknown.isNotEmpty()) r.searched += "${unknown.sumOf { it.chestsCount }} chests have no known spot: " +
            if (option(ctx, "without_chests")) "left behind" else "looking for them on their maps"
        ctx.wait(6.0)
        if (r.spec.portal.isNotEmpty()) passPortal(r, keyWord)
        // popups on arrival (the daily ad offer, notices): take what's free and close the rest
        repeat(8) {
            if (waitForField(ctx, 4)) return null
            clearPopup(r)
            talkThrough(r)
        }
        if (!waitForField(ctx, 20)) ctx.stop("failed: didn't arrive in ${r.spec.name}: ${seen(ctx)}")
        return null
    }


    /**
     * The selection map behind the door: take the portal that leads to this dungeon (docs/dungeon-data.md, `portal:`).
     * Only what names the dungeon is tapped or answered Yes; one "!" is pressed to see what it is. Ends on one of the
     * dungeon's maps, else the run stops with a screenshot and the party stays there, to take the portal by hand.
     */
    private fun passPortal(r: Run, keyWord: String) {
        val ctx = r.ctx
        val words = r.spec.portal
        task(r, "Looking for the portal to ${words.first()}")
        var pressed = false
        var taps = 0
        val read = LinkedHashSet<String>()
        for (look in 1..20) {
            ctx.wait(1.5)
            ctx.refresh()
            if (Battle.inBattle(ctx)) { fight(r); continue }
            val lines = ctx.readText()
            val text = lines.joinToString(" ") { it.text }
            val all = lines.joinToString(" ") { Ocr.norm(it.text) }
            val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" }
            val no = lines.firstOrNull { Ocr.norm(it.text) == "no" }
            val move = lines.firstOrNull { Ocr.norm(it.text) == "move" }
            if (purchaseHit(ctx, all) != null || buyWords(ctx).any { it in all }) {
                (no ?: lines.firstOrNull { Ocr.norm(it.text) == "back" })?.let { ctx.tapExact(it.center) }
                ctx.stop("${r.spec.name}: safety stop at the selection map, something is asked to be bought: '${text.take(120)}'; nothing bought")
            }
            if (PortalEntry.names(all, listOf("watch video"))) { clearPopup(r); continue }
            if (move != null) {
                // a box for a key of its own: only the dungeon's, with the colour this run takes
                if (PortalEntry.names(text, words) && all.contains(keyWord)) { ctx.tapExact(move.center); ctx.wait(4.0); continue }
                lines.firstOrNull { Ocr.norm(it.text) == "back" }?.let { ctx.tapExact(it.center) }
                portalFailed(r, "a box that is not for ${words.first()} with a $keyWord key: '${text.take(120)}'")
            }
            if (yes != null && no != null) {
                val answer = PortalEntry.names(text, words) && DoorChoice.mayAnswerYes(text, r.spec.currency)
                MacroLog.i("selection map: '${text.take(120)}' → ${if (answer) "Yes" else "No"}")
                read += text.take(80)
                ctx.tapExact(if (answer) yes.center else no.center)
                continue
            }
            if (ctx.find("field_menu_button") != null) {
                if (whereAmI(r) != null) return
                if (!pressed) {
                    val mark = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                    if (mark != null) { pressed = true; ctx.tap(mark); continue }
                }
                if (look >= 6) break
                continue
            }
            val line = lines.firstOrNull { it.center.y > 0.12 && PortalEntry.names(it.text, words) }
            if (line != null && taps < 3) { taps++; MacroLog.i("selection map: '${line.text}'"); ctx.tapExact(line.center); continue }
            if (text.isNotBlank()) read += text.take(80)
            talkThrough(r, 1)
        }
        portalFailed(r, "no portal that names ${words.first()}" + if (read.isEmpty()) "" else " (read: ${read.joinToString(" / ").take(200)})")
    }

    private fun portalFailed(r: Run, why: String): Nothing {
        val what = "selection map behind the door: $why"
        Trail.missing(r.ctx, what, r.trailFields())
        r.ctx.stop("${r.spec.name}: stopped, $what; key spent, party still there. Take the portal by hand, then start again: " +
            "the run goes on from map 1 with no new key")
    }

    /** A dialog over the field: the free daily ad ("Watch Video"), thank-you / OK / Close. */
    private fun clearPopup(r: Run) {
        tapText(r, "Watch Video", "Close", "OK", exact = true, tries = 1)
        r.ctx.wait(3.0)
    }

    // --- the ship, where a dungeon and its level are picked ------------------------------
    /** Is the party on the ship? Its title banner, and none of the dungeon's maps. */
    private fun onShip(r: Run): Boolean {
        val ship = r.spec.ship ?: return false
        if (!waitForField(r.ctx, 5) || whereAmI(r) != null) return false
        return Ocr.norm(r.rawTitle).contains(Ocr.norm(ship.title))
    }

    /**
     * From the ship into the dungeon at the option `level`: what the ship shows is answered by [ShipPick], else its "!" is
     * pressed once. Anything it can't do stops the run with a screenshot, the party still on the ship.
     */
    private fun pickOnShip(r: Run) {
        val ctx = r.ctx
        val ship = r.spec.ship ?: return
        val level = ctx.params["level"]?.trim()?.toDoubleOrNull()?.toInt()?.coerceIn(1, 4) ?: 1
        task(r, "Ship: picking ${ship.words.first()}, level $level")
        if (r.dry) ctx.stop("failed: dry run: picking a dungeon on the ship would tap")
        fun stuck(why: String): Nothing {
            val what = "the ship: $why (screen: ${seen(ctx)})"
            Trail.missing(ctx, what, r.trailFields())
            ctx.stop("${r.spec.name}: stopped on $what; " + (if (r.entered) "key spent, " else "") +
                "pick ${ship.words.first()} level $level by hand, then start again inside (no more key is spent)")
        }
        val picked = ShipPick.Picked()
        var pressed = false
        var idle = 0
        repeat(30) {
            if (Battle.inBattle(ctx)) { fight(r); return@repeat }
            val lines = ctx.readText()
            val all = lines.joinToString(" ") { Ocr.norm(it.text) }
            if (purchaseHit(ctx, all) != null || buyWords(ctx).any { it in all }) {
                lines.firstOrNull { Ocr.norm(it.text) == "no" }?.let { ctx.tapExact(it.center) }
                stuck("something is asked to be bought; nothing bought")
            }
            val step = ShipPick.next(lines.map { it.text }, ship.words, level, picked, r.spec.currency)
            val line = lines.getOrNull(step.line)
            when (step.kind) {
                ShipPick.Kind.TAP -> {
                    if (ShipPick.levelOf(line!!.text) == level) picked.level++
                    if (ship.words.any { Ocr.norm(it) in Ocr.norm(line.text) }) picked.dungeon++
                    MacroLog.i("ship: tapping '${line.text}'")
                    ctx.tapExact(line.center); ctx.wait(1.5)
                }
                ShipPick.Kind.YES -> { MacroLog.i("ship: Yes to '${all.take(120)}'"); ctx.tapExact(line!!.center); ctx.wait(3.0) }
                ShipPick.Kind.NO -> { ctx.tapExact(line!!.center); ctx.wait(1.0); stuck(step.why) }
                ShipPick.Kind.BACK -> { line?.let { ctx.tapExact(it.center) }; ctx.wait(1.0); stuck(step.why) }
                ShipPick.Kind.REFUSE -> stuck(step.why)
                ShipPick.Kind.NONE -> {
                    ctx.refresh()
                    if (ctx.find("field_menu_button") == null) { ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0); return@repeat }
                    if (whereAmI(r) != null) return
                    val mark = if (pressed) null else ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                    if (mark != null) { pressed = true; ctx.tap(mark); ctx.wait(1.5) }
                    else if (++idle >= 4) stuck(if (pressed) "its \"!\" opened nothing about the dungeon" else "no \"!\" where the party arrived")
                    else ctx.wait(2.0)
                }
            }
        }
        stuck("the dungeon did not open")
    }

    // --- 2-4. inside --------------------------------------------------------------------
    /** Which of the dungeon's maps the area map names (its title "<dungeon> - <map>"), or null. */
    private fun whereAmI(r: Run): Int? = whereAmIInner(r).also { i ->
        Trail.event(r.ctx, "arrival", "dungeon" to r.spec.name, "map" to i?.let { it + 1 }, "title" to i?.let { r.spec.maps[it].names.firstOrNull() })
    }

    private fun whereAmIInner(r: Run): Int? {
        val ctx = r.ctx
        if (!waitForField(ctx, 10) && !(talkThrough(r) && waitForField(ctx, 6))) return null
        ctx.tap(AreaNav.minimap(ctx)); ctx.wait(1.5)
        ctx.refresh()
        if (Battle.inBattle(ctx)) return null // a battle started: no close tap (it would hit a portrait)
        val text = ctx.readText()
        ctx.tap(Point(0.5, 0.93)); ctx.wait(1.0)
        val title = text.filter { it.center.y < 0.12 }.joinToString(" ") { it.text }
        r.rawTitle = title
        // "<dungeon> - <map>": the dungeon's name, then the map's. A dungeon whose maps carry their own
        // titles: the whole title must read as one of the map names
        val named = Ocr.norm(title).contains(Ocr.norm(r.spec.name))
        val part = if (named) title.substringAfter("-").trim() else title.trim()
        fun sim(i: Int) = r.spec.maps[i].names.maxOf { Ocr.similarity(part, it) }
        val best = r.spec.maps.indices.maxByOrNull { sim(it) } ?: return null
        if (sim(best) <= (if (named) 0.6 else 0.85)) return nextByExit(r, title, named) ?: unnamed(r, title) ?: bossRoom(r, title)
        // maps with the same title: the one an exit was just taken toward, else the one the party is on
        val tied = SameTitle.tied(r.spec.maps.indices.map { sim(it) })
        return when {
            tied.size < 2 -> best
            // the way was taken, or the party still stands at it: the area map tells which
            r.expect in tied -> if (stillBefore(r, tied)) r.map else r.expect
            r.map in tied -> r.map
            // a run that starts on a map that comes back later (the Lab, once before and once after the area): the mission
            // book says which visit this is, a finished mission means the last one (the way to the exit)
            // a part run starting past the first map says which visit it means: no mission book needed
            r.map < 0 && r.parts?.neverEnters == true && r.parts!!.from in tied -> r.parts!!.from
            // no stored tour, so no mission to read. Just come in: the first of them. Started inside: told by the
            // streets and the party's spot, never guessed
            r.map < 0 && r.spec.maps.none { hasTours(it) } ->
                if (r.entered || tied.none { r.spec.maps[it].layout != null } || !PhantomCrystal.inside(ctx)) tied.first() else byStreets(r, tied)
            r.map < 0 -> {
                if (r.mission == null) missionRead(r)
                val last = r.missionDone || r.missionAccomplished
                MacroLog.i("start on a map that comes back later: the mission is ${if (last) "done: the last visit (to the exit)" else "not done: the first visit"}")
                if (last) tied.last() else tied.first()
            }
            else -> best
        }
    }

    /** The exit of the map the party was on was not taken: it has the next map's title and the party still stands at it. */
    private fun stillBefore(r: Run, tied: List<Int>): Boolean {
        val next = r.expect ?: return false
        if (r.map < 0 || next == r.map || r.map !in tied) return false
        val exit = (r.fitted ?: r.spec.maps[r.map]).exit ?: return false
        val view = AreaNav.look(r.ctx, why = "two maps with one title: was the way taken?") { emptyList() }
        val still = SameTitle.stillAtExit(view.candidates, exit, r.spec.maps[next].arrival)
        if (still) MacroLog.i("map ${r.map + 1}: the party still stands at its way out: not on map ${next + 1} yet")
        return still
    }

    /** A run that began inside a dungeon on one of several maps with one title: the streets shown say which, else stop. */
    private fun byStreets(r: Run, tied: List<Int>): Int {
        val view = AreaNav.look(r.ctx, why = "a run that began on one of several maps with one title") { emptyList() }
        val stored = tied.mapNotNull { i -> r.spec.maps[i].layout?.let { i to it } }
        SameTitle.byStreets(stored, view.candidates, view.streets())?.let { return it }
        val numbers = tied.joinToString(", ") { "${it + 1}" }
        Trail.missing(r.ctx, "maps $numbers have one title and the streets shown don't say which this is", r.trailFields())
        r.ctx.stop("${r.spec.name}: stopped, the party is on one of maps $numbers (they have one title) and the area map doesn't say which: start again with from = that map's number (no key is spent)")
    }

    /**
     * A title that is none of the stored names, read after the exit of an unchecked map: the next map (its stored name
     * may be cut off or wrong). The raw title is logged and told in the run outcome. Null in every other case.
     */
    private fun nextByExit(r: Run, title: String, named: Boolean): Int? {
        val next = r.expect ?: return null
        if (r.bossBeaten || r.map < 0 || next != r.map + 1 || next !in r.spec.maps.indices || !r.spec.maps[r.map].unchecked) return null
        // a dungeon whose titles hold its name: so must this one; and it must not be the map just left
        if (!unknownIsNext(title, named, r.mapNamed, r.mapTitle)) return null
        r.searched += "map ${next + 1}: its title read '${title.trim()}', not the stored name: taken as the next map"
        MacroLog.i("unknown map title '${title.trim()}' after the exit: taken as map ${next + 1} (${r.spec.maps[next].names.first()})")
        return next
    }

    /**
     * A title no stored name reads as, in a dungeon not tested whose map names are cut off ("<name> (map 1)"): the
     * first map right after entering, and the map the party is on while its title stays the same. Null otherwise.
     */
    private fun unnamed(r: Run, title: String): Int? {
        if (r.spec.tested || title.trim().length <= 4) return null
        if (r.map >= 0) return r.map.takeIf { r.mapTitle.length > 4 && Ocr.similarity(title.trim(), r.mapTitle.trim()) >= 0.9 }
        val stem = cutStem(r.spec.maps.first().names.first()) ?: return null
        if (!r.entered || !Ocr.norm(title).contains(Ocr.norm(stem))) return null
        r.searched += "map 1: its title read '${title.trim()}', not the stored name: taken as map 1"
        return 0
    }

    /**
     * A dungeon with maps picked at random, at the last place: a room whose title matches nothing (a boss room need not
     * have one) is the boss map the door's question named, else the first one. Null in every other case.
     */
    private fun bossRoom(r: Run, title: String): Int? {
        if (r.spec.pick == 0 || r.place < DoorChoice.bossPlace(r.spec.pick) || r.bossBeaten || r.leftDungeon) return null
        if (!PhantomCrystal.inside(r.ctx)) return null
        val boss = r.bossNamed ?: r.spec.maps.indexOfFirst { it.boss }.takeIf { it >= 0 } ?: return null
        if (r.map != boss) r.searched += "map ${r.place}: its title read '${title.trim()}': taken as the boss room"
        return boss
    }

    private fun placeKey(r: Run) = "pick.${r.spec.id}.place"

    /** The place of the first map a run of a `pick:` dungeon reads. */
    private fun startPlace(r: Run, idx: Int) {
        val saved = DoorChoice.Saved.parse(runCatching { r.ctx.store.get(placeKey(r)) }.getOrNull())
        val from = r.parts?.takeIf { it.fromGiven }?.from
        val place = DoorChoice.startPlace(r.spec.pick, from, r.entered, saved, r.spec.maps, idx)
        if (place == null) r.searched += "the run began on a map picked at random and not remembered: counted as the first picked map"
        r.place = place ?: 2
    }

    /** What walking to a door and pressing it led to. */
    private sealed class Door {
        /** A Yes/No box; [text] holds the talk before it too. */
        class Asked(val text: String, val yes: Point, val no: Point) : Door()
        /** A list of places to go. */
        class Listed(val lines: List<Ocr.Line>) : Door()
        /** The party changed map with no question ([map] null: its title is none of the stored names). */
        class Moved(val map: Int?) : Door()
        /** Talk or a notice, and still on the same map. */
        class Closed(val text: String) : Door()
        /** No "!" or sign showed. */
        object Silent : Door()
    }

    /**
     * The end of a map in a `pick:` dungeon: its doors are read one at a time and the best way taken
     * ([DoorChoice.take]); at most 3 presses.
     */
    private fun chooseDoor(r: Run, ms: MapSpec, idx: Int) {
        val ctx = r.ctx
        val spec = r.spec
        if (r.dry) ctx.stop("failed: dry run: reading a door would tap: run the part up to this map without Dry run")
        val inside = "party still inside" + (if (r.entered) ", key spent" else "")
        if (r.place >= DoorChoice.bossPlace(spec.pick)) ctx.stop("${spec.name}: stopped, more than ${DoorChoice.bossPlace(spec.pick)} maps in this run; $inside")
        val boss = r.place > spec.pick
        val candidates = DoorChoice.candidates(spec.maps, boss, idx)
        val best = DoorChoice.best(spec.maps, candidates)
        // first the door the planned walk ends at
        val doors = ms.exits.sortedBy { if (it == ms.exit) 0 else 1 }
        task(r, "Map ${r.place}: reading where the doors lead")
        var earlier: Int? = null
        val read = ArrayList<String>()
        var unnamed = 0
        for (press in 1..3) {
            if (press == 3 && earlier == null) break
            val n = (press - 1) % doors.size
            fun note(answer: String, text: String, to: Int?) {
                MacroLog.i("door ${n + 1}: '${text.take(120)}' → $answer" + (to?.let { " (${spec.maps[it].names.first()})" } ?: ""))
                Trail.event(ctx, "door", "dungeon" to spec.name, "map" to idx + 1, "place" to r.place, "door" to listOf(doors[n].x, doors[n].y),
                    "text" to text.take(200), "to" to to?.let { spec.maps[it].names.first() }, "answer" to answer)
            }
            when (val got = takeDoor(r, ms, doors[n], idx, candidates)) {
                is Door.Silent -> {
                    note("nothing", "", null)
                    Trail.missing(ctx, "map ${r.place} (${ms.names.first()}): no \"!\" or sign at the door ${fmt(doors[n])}", r.trailFields())
                }
                is Door.Closed -> { note("closed", got.text, null); read += got.text }
                is Door.Moved -> {
                    note("moved", "", got.map)
                    r.searched += "map ${r.place}: the door was taken with no question"
                    arrived(r, got.map, boss)
                    return
                }
                is Door.Listed -> {
                    val line = got.lines.filter { DoorChoice.mayAnswerYes(it.text, spec.currency) }
                        .maxByOrNull { DoorChoice.rank(spec.maps, DoorChoice.destination(it.text, spec.maps, candidates)) } ?: continue
                    val to = DoorChoice.destination(line.text, spec.maps, candidates)
                    note("picked from the list", line.text, to)
                    ctx.tapExact(line.center); ctx.wait(1.5)
                    val next = readDoor(r, idx, candidates)
                    if (next is Door.Asked) {
                        val yes = DoorChoice.mayAnswerYes(next.text, spec.currency)
                        note(if (yes) "yes" else "no", next.text, to)
                        ctx.tapExact(if (yes) next.yes else next.no); ctx.wait(2.0)
                        if (!yes) { read += next.text; continue }
                    }
                    if (throughDoor(r, idx, to, boss)) return
                }
                is Door.Asked -> {
                    val to = DoorChoice.destination(got.text, spec.maps, candidates)
                    if (to == null) unnamed++
                    val rank = if (DoorChoice.mayAnswerYes(got.text, spec.currency)) DoorChoice.rank(spec.maps, to) else null
                    val yes = DoorChoice.take(rank, earlier, press, best)
                    note(if (yes) "yes" else "no", got.text, to)
                    read += got.text.take(80)
                    ctx.tapExact(if (yes) got.yes else got.no); ctx.wait(if (yes) 2.0 else 1.5)
                    if (rank == null) r.searched += "map ${r.place}: a door asked '${got.text.take(100)}': answered No (it may spend something)"
                    if (!yes) { earlier = listOfNotNull(earlier, rank).maxOrNull(); continue }
                    if (to == null && unnamed > 1) r.searched += "map ${r.place}: neither door's question named a known map: '${read.joinToString("' / '")}'"
                    if (throughDoor(r, idx, to, boss)) return
                }
            }
        }
        val what = "map ${r.place} (${ms.names.first()}): no door could be taken (" +
            (if (read.isEmpty()) "no question read" else "read: ${read.joinToString(" / ")}") + ")"
        Trail.missing(ctx, what, r.trailFields())
        ctx.stop("${spec.name}: stopped, $what; $inside. Take a door by hand, then start again with from = ${r.place + 1} (no key is spent)")
    }

    /**
     * The end of a free map: the next door of the search for the way ([FreeRoute.next]) is walked to and read. One
     * door may take the party to another map; the main loop goes on there. Nothing found stops the run.
     */
    private fun findWay(r: Run, ms: MapSpec, idx: Int) {
        val ctx = r.ctx
        val spec = r.spec
        if (r.dry) ctx.stop("failed: dry run: reading a door would tap: run the part up to this map without Dry run")
        val here = FreeRoute.name(spec.maps[idx])
        r.freeDone += here
        val s = r.search ?: FreeRoute.Search(System.currentTimeMillis(), r.battleMs).also { r.search = it }
        for (m in spec.maps.filter { it.free }) s.ways.getOrPut(FreeRoute.name(m)) {
            FreeRoute.merge(m.doors, (0 until SAVED_DOORS).mapNotNull { n -> FreeRoute.Way.decode(runCatching { r.ctx.store.get(doorKey(r, FreeRoute.name(m), n)) }.getOrNull()) })
        }
        // where the maps were lined up, the stored doors of this one moved with them
        if (ms.doors.isNotEmpty()) s.ways[here] = s.ways.getValue(here).mapIndexed { n, w -> ms.doors.getOrNull(n)?.let { w.copy(at = it.at) } ?: w }
        val others: Map<String?, List<MapSpec>> = (listOf<String?>(null) + spec.areaKeys).filter { it != spec.areaKey }
            .associateWith { spec(ctx, spec.id, it).maps }
        fun stopNoWay(goal: Int, why: String): Nothing {
            val what = "way to ${FreeRoute.name(spec.maps[goal])} not found, or not unlocked ($why)"
            Trail.missing(ctx, what, r.trailFields())
            ctx.stop("${spec.name}: stopped, $what; " + (if (r.entered) "key spent, " else "") + "party on $here")
        }
        task(r, "Map ${idx + 1}: searching the way on from $here")
        while (true) {
            val goal = FreeRoute.goal(spec.maps, r.freeDone, collects(ctx, "sparkles"))
                ?: ctx.stop("${spec.name}: stopped, the area has no chest map to go to; party on $here")
            s.capped(System.currentTimeMillis(), r.battleMs)?.let { stopNoWay(goal, "gave up after $it") }
            val step = FreeRoute.next(spec.maps, s, idx, goal, r.pos)
            if (step == null) {
                if (!spec.maps[goal].free) stopNoWay(goal, "every door was tried")
                r.searched += "no way found to ${FreeRoute.name(spec.maps[goal])}: its sparkles are left out"
                r.freeDone += FreeRoute.name(spec.maps[goal])
                continue
            }
            if (step.kind == FreeRoute.Kind.LOOK) { lookForDoors(r, ms, s, here); continue }
            val door = s.ways.getValue(here)[step.n]
            val key = FreeRoute.Key(here, step.n)
            val blind = step.kind == FreeRoute.Kind.BLIND
            s.tried += key
            s.unnamed -= key
            when (tryDoor(r, ms, idx, key, door, goal, blind, others)) {
                DoorTry.MOVED -> return
                DoorTry.SHUT -> stopNoWay(goal, "its door did not open")
                DoorTry.NOT_TAKEN -> {}
            }
            // a door that did not take the party on is not used again, unless its chest map's turn is still to come
            val to = s.ways.getValue(here)[step.n].to
            val later = to != null && spec.maps.indices.any { it != goal && !spec.maps[it].free && !FreeRoute.room(spec.maps[it]) && FreeRoute.name(spec.maps[it]) == to }
            if (!later && key !in s.unnamed) s.failed += key
        }
    }

    /** More doors of a free map: the door icons the area map shows, then the far ends of its streets (`door_ends:`). */
    private fun lookForDoors(r: Run, ms: MapSpec, s: FreeRoute.Search, here: String) {
        s.looked += here
        var icons: List<Point> = emptyList()
        val view = AreaNav.look(r.ctx, why = "searching the way on: doors on the area map") { f ->
            icons = AreaNav.findIcons(r.ctx, f, DOOR_ICON).filter { it.x < ICON_MAP_RIGHT }
            emptyList()
        }
        val l = view.streets()?.let { cutKnown(r, view.party?.let { p -> withParty(it, p) } ?: it) } ?: ms.layout
        if (view.party != null) r.pos = view.party
        if (l == null) return
        val ends = when (ms.doorEnds) {
            "left" -> l.segs.map { Point(it.x1, it.y) }
            "right" -> l.segs.map { Point(it.x2, it.y) }
            "both" -> l.segs.flatMap { listOf(Point(it.x1, it.y), Point(it.x2, it.y)) }
            else -> emptyList()
        }
        val found = icons.mapNotNull { onLive(l, it) }.map { FreeRoute.Way(it, source = FreeRoute.ICON) } +
            ends.map { FreeRoute.Way(it, source = FreeRoute.END) }
        s.ways[here] = FreeRoute.add(s.ways[here].orEmpty(), found)
        MacroLog.i("$here: doors ${s.ways.getValue(here).joinToString { fmt(it.at) + (it.to?.let { to -> " to $to" } ?: "") }}")
    }

    private const val SAVED_DOORS = 16

    private fun doorKey(r: Run, map: String, n: Int) = "door.${r.spec.id}.$map.$n"

    /** The way behind a door, kept on the phone and told (trail event `way_found`, the run outcome) when it is new. */
    private fun learnWay(r: Run, key: FreeRoute.Key, door: FreeRoute.Way, to: String) {
        val s = r.search ?: return
        if (door.to == to) return
        val ways = s.ways.getValue(key.map)
        s.ways[key.map] = ways.mapIndexed { n, w -> if (n == key.n) w.copy(to = to) else w }
        runCatching { r.ctx.store.put(doorKey(r, key.map, key.n), door.copy(to = to).encode()) }
        Trail.event(r.ctx, "way_found", "dungeon" to r.spec.name, "map" to key.map, "door" to listOf(door.at.x, door.at.y), "to" to to)
        r.searched += "way found: the door at ${fmt(door.at)} on ${key.map} leads to $to"
    }

    /** MOVED: the party is on another map. SHUT: the door known to lead where the party is headed did not open. */
    private enum class DoorTry { MOVED, NOT_TAKEN, SHUT }

    /** One door of a free map. */
    private fun tryDoor(r: Run, ms: MapSpec, idx: Int, key: FreeRoute.Key, door: FreeRoute.Way, goal: Int, blind: Boolean,
                        others: Map<String?, List<MapSpec>>): DoorTry {
        val ctx = r.ctx
        val spec = r.spec
        val s = r.search!!
        val candidates = spec.maps.indices.filter { it != idx && !FreeRoute.room(spec.maps[it]) }
        fun note(answer: String, text: String, to: String?) {
            MacroLog.i("door at ${fmt(door.at)}: '${text.take(120)}' → $answer" + (to?.let { " ($it)" } ?: ""))
            Trail.event(ctx, "door", "dungeon" to spec.name, "map" to idx + 1, "door" to listOf(door.at.x, door.at.y),
                "text" to text.take(200), "to" to to, "answer" to answer)
        }
        /** Yes or No to a question, noting where the door leads. True when the party went on. */
        fun answer(q: Door.Asked): DoorTry {
            val to = DoorChoice.destination(q.text, spec.maps, candidates)
            val away = if (to != null) null else FreeRoute.elsewhere(q.text, spec.maps, others)
            val name = to?.let { FreeRoute.name(spec.maps[it]) } ?: away?.let { FreeRoute.name(others.getValue(it.first)[it.second]) }
            if (name != null) learnWay(r, key, door, name)
            val yes = FreeRoute.yes(q.text, spec.maps, spec.currency, to, away != null, goal, blind)
            note(if (yes) "yes" else "no", q.text, name)
            ctx.tapExact(if (yes) q.yes else q.no); ctx.wait(if (yes) 2.0 else 1.5)
            if (!DoorChoice.mayAnswerYes(q.text, spec.currency)) r.searched += "map ${idx + 1}: a door asked '${q.text.take(100)}': answered No (it may spend something)"
            if (!yes) {
                if (name == null && !blind && DoorChoice.mayAnswerYes(q.text, spec.currency)) s.unnamed += key
                return DoorTry.NOT_TAKEN
            }
            if (!throughDoor(r, idx, to, false)) return DoorTry.NOT_TAKEN
            moved(r, key, door, others)
            return DoorTry.MOVED
        }
        val got = takeDoor(r, ms, door.at, idx, candidates)
        r.pos = if (got is Door.Silent) null else door.at
        when (got) {
            is Door.Silent -> {
                note("nothing", "", null)
                Trail.missing(ctx, "${key.map}: no \"!\" or sign at the door ${fmt(door.at)}", r.trailFields())
            }
            is Door.Closed -> {
                note("closed", got.text, door.to)
                r.searched += "map ${idx + 1}: the door at ${fmt(door.at)} did not open: '${got.text.take(100)}'"
                if (door.to == FreeRoute.name(spec.maps[goal])) return DoorTry.SHUT
            }
            is Door.Moved -> {
                note("moved", "", null)
                arrived(r, got.map, false)
                moved(r, key, door, others)
                return DoorTry.MOVED
            }
            is Door.Asked -> return answer(got)
            is Door.Listed -> {
                val allowed = got.lines.filter { DoorChoice.mayAnswerYes(it.text, spec.currency) }
                    .mapNotNull { l -> DoorChoice.destination(l.text, spec.maps, candidates)?.let { it to l } }
                val line = allowed.firstOrNull { it.first == goal } ?: allowed.firstOrNull { spec.maps[it.first].free }
                if (line == null) {
                    note("closed", got.lines.joinToString(" / ") { it.text }, null)
                    ctx.tap(Point(0.5, 0.93)); ctx.wait(1.0)
                    return DoorTry.NOT_TAKEN
                }
                val (to, l) = line
                note("picked from the list", l.text, FreeRoute.name(spec.maps[to]))
                learnWay(r, key, door, FreeRoute.name(spec.maps[to]))
                ctx.tapExact(l.center); ctx.wait(1.5)
                val next = readDoor(r, idx, candidates)
                if (next is Door.Asked) return answer(next)
                if (!throughDoor(r, idx, to, false)) return DoorTry.NOT_TAKEN
                moved(r, key, door, others)
                return DoorTry.MOVED
            }
        }
        return DoorTry.NOT_TAKEN
    }

    /**
     * A door took the party on: count it and keep the way. A map that is none of this area's is looked for in the
     * other areas: the party can't leave another area's chest map, so the run goes on there.
     */
    private fun moved(r: Run, key: FreeRoute.Key, door: FreeRoute.Way, others: Map<String?, List<MapSpec>>) {
        val s = r.search!!
        s.changes++
        val map = r.nextMap ?: whereAmI(r).also { r.nextMap = it }
        if (map != null) {
            if (!FreeRoute.room(r.spec.maps[map])) learnWay(r, key, door, FreeRoute.name(r.spec.maps[map]))
            return
        }
        val away = FreeRoute.elsewhere(r.rawTitle, r.spec.maps, others) ?: return
        val name = FreeRoute.name(others.getValue(away.first)[away.second])
        learnWay(r, key, door, name)
        if (r.parts != null) r.ctx.stop("failed: part run: the door led to $name, a map of another area")
        r.spec = spec(r.ctx, r.spec.id, away.first)
        r.map = -1
        r.nextMap = away.second
        r.searched += "the door led into $name, another area's chest map: the run goes on as that area"
    }

    /** After a Yes (or a line picked): the next map, unless the party is still on map [idx] (false). */
    private fun throughDoor(r: Run, idx: Int, to: Int?, boss: Boolean): Boolean {
        val titled = arrivalTitle(r, idx, 6.0)
        if (titled != null) { arrived(r, titled, boss, to); return true }
        val now = whereAmI(r)
        if (now == idx) { MacroLog.i("the door did not take the party on"); return false }
        arrived(r, now, boss, to)
        return true
    }

    /** A door was taken: one place further. [map] is what the title told (null: read it again), [named] what the question named. */
    private fun arrived(r: Run, map: Int?, boss: Boolean, named: Int? = null) {
        waitForField(r.ctx, 8); r.ctx.wait(0.5)
        r.place++
        r.newPlace = true
        r.moved = true
        r.bossNamed = named?.takeIf { boss }
        r.nextMap = map
    }

    /** Walks to [door] on map [idx], presses its "!" or sign once and reads what opened. */
    private fun takeDoor(r: Run, ms: MapSpec, door: Point, idx: Int, candidates: List<Int>): Door {
        val ctx = r.ctx
        val leg = plannedLeg(r, ms, door, "door")
        if (leg != null) walkLeg(r, ms, leg, door)
        else if (ms.layout != null) searchWalk(r, ms.layout, door, "door at ${fmt(door)} (no fixed path)")
        else discoverTo(r, door, "door at ${fmt(door)}")
        fight(r)
        var mark: Match? = null
        val until = System.currentTimeMillis() + 3000
        while (mark == null && System.currentTimeMillis() < until) {
            ctx.refresh()
            mark = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE) ?: ARROWS.mapNotNull { ctx.find(it) }.minByOrNull { abs(it.center.x - 0.5) }
            if (mark == null) ctx.wait(0.25)
        }
        // no mark: the walk itself can have opened the question, or taken the party on
        if (mark == null) return readDoor(r, idx, candidates, pressed = false)
        ctx.tap(mark); ctx.wait(1.5)
        return readDoor(r, idx, candidates)
    }

    /** Reads what is on screen at a door until it is a question, a list, the field again, or another map. */
    private fun readDoor(r: Run, idx: Int, candidates: List<Int>, pressed: Boolean = true): Door {
        val ctx = r.ctx
        var talk = ""
        repeat(20) {
            if (Battle.inBattle(ctx)) { fight(r); return@repeat }
            val lines = ctx.readText()
            val all = lines.joinToString(" ") { Ocr.norm(it.text) }
            val text = lines.joinToString(" ") { it.text }
            val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" }
            val no = lines.firstOrNull { Ocr.norm(it.text) == "no" }
            if (purchaseHit(ctx, all) != null || buyWords(ctx).any { it in all }) {
                no?.let { ctx.tapExact(it.center) }
                ctx.stop("${r.spec.name}: safety stop at a door, something is asked to be bought: '${text.take(120)}'; nothing bought")
            }
            if (yes != null && no != null) return Door.Asked("$talk $text".trim(), yes.center, no.center)
            val places = lines.filter { it.center.y > 0.12 && DoorChoice.destination(it.text, r.spec.maps, candidates) != null }
            if (places.size > 1) return Door.Listed(places)
            ctx.refresh()
            if (ctx.find("field_menu_button") != null) {
                val now = whereAmI(r)
                if (now != null && now != idx) return Door.Moved(now)
                // a title none of the stored names, unlike the map's own: a room beyond the door
                if (now == null && PhantomCrystal.inside(ctx) && r.rawTitle.isNotBlank() && Ocr.similarity(r.rawTitle.trim(), r.mapTitle.trim()) < 0.85)
                    return Door.Moved(null)
                return if (talk.isBlank() || !pressed) Door.Silent else Door.Closed(talk.trim())
            }
            talk = "$talk $text".takeLast(400)
            ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
        }
        return Door.Closed(talk.trim())
    }

    /** "Route 99" of a map name stored as "Route 99 (map 2)"; null for a whole name. */
    internal fun cutStem(name: String): String? = Regex("""^(.+) \(map \d+\)$""").find(name)?.groupValues?.get(1)

    internal fun unknownIsNext(title: String, named: Boolean, leftNamed: Boolean, leftTitle: String): Boolean =
        title.trim().length > 4 && (named || !leftNamed) && Ocr.similarity(title.trim(), leftTitle.trim()) < 0.85

    /** Where a map's title shows as it opens. */
    private val ARRIVAL_TITLE = Region(0.15, 0.05, 0.7, 0.2)

    /**
     * Watch the arrival title for up to [seconds]: the index of a map other than [from] that it
     * names, or null. Only a whole-title match counts (map titles can share most of their words).
     */
    private fun arrivalTitle(r: Run, from: Int, seconds: Double): Int? {
        val ctx = r.ctx
        val end = System.currentTimeMillis() + (seconds * 1000).toLong()
        while (System.currentTimeMillis() < end) {
            ctx.refresh()
            if (Battle.inBattle(ctx)) return null
            val lines = ctx.readText(ARRIVAL_TITLE).map { it.text }.filter { Ocr.norm(it) != "hard" && it.length > 4 }
            for (t in lines) {
                val named = Ocr.norm(t).contains(Ocr.norm(r.spec.name))
                val part = if (named) t.substringAfter("-").trim() else t.trim()
                SameTitle.arrival(r.spec.maps.map { m -> m.names.maxOf { Ocr.similarity(part, it) } }, from, r.expect, 0.9)?.let { return it }
            }
            ctx.wait(0.3)
        }
        return null
    }

    /** Fight what interrupted a walk; true if there was a battle. */
    private fun onStep(r: Run): () -> Boolean = { fight(r) }

    /** The walk table for [ms] (walk.yaml scaled by the map's walk_scale, or by the one learned in this run). */
    private fun table(r: Run, ms: MapSpec): Route.Table =
        scaled(r.ctx, r.scales[r.map]?.takeIf { learnsScale(ms) }?.scale ?: ms.walkScale)

    private fun scaled(ctx: Context, scale: Double): Route.Table = if (scale == 1.0) Route.table(ctx) else CatRoute.table(ctx, scale)

    /** A map no run has confirmed, with no stored walk scale: the run measures it ([ScaleLearn]). */
    private fun learnsScale(ms: MapSpec) = ms.unchecked && !ms.scaleMeasured && ms.layout != null

    /** This map's scale measuring while it wants reads and the minimap can give them, else null. */
    private fun scaleLearn(r: Run, ms: MapSpec): ScaleLearn? =
        if (!learnsScale(ms) || MiniMap.off || MiniMap.compare || (AreaNav.align != null && MiniMap.jump == null)) null
        else r.scales.getOrPut(r.map) { ScaleLearn(ms.walkScale) }.takeIf { it.open }

    /** The party's spot from the minimap, on a street near one of [near], or null. */
    private fun minimapSpot(ctx: Context, l: AreaNav.Layout, near: List<Point>): Point? {
        ctx.wait(0.3)
        ctx.refresh()
        val at = try { MiniMap.locate(ctx, l, near)?.at } catch (e: Exception) { MacroLog.i("minimap: ${e.message}"); null } ?: return null
        val seg = Route.segOf(l, at) ?: return null
        return l.snap(seg, at.x)
    }

    /**
     * After a clean hold from the read spot [from], followed to [to]: reads the spot and counts it toward the map's
     * walk scale. Returns the read spot (to go on from), or null when there is no usable read.
     */
    private fun measureScale(r: Run, ms: MapSpec, learn: ScaleLearn, l: AreaNav.Layout, from: Point, to: Point): Point? {
        val dir = if (to.x > from.x) 1.0 else -1.0
        val read = minimapSpot(r.ctx, l, listOf(to, from, Point((from.x + to.x) / 2, from.y))) ?: return null
        if (!l.sameRoad(Route.segOf(l, read), Route.segOf(l, from))) return null
        Route.logRead(r.ctx, read, SCALE_REACH)
        r.readAt = read; r.foughtSinceRead = false
        // a walk into a street's end was cut short by it: it says nothing about the scale
        if (Route.atEnd(l, to, dir) || Route.atEnd(l, read, dir)) return read
        val got = learn.add(to.x - from.x, read.x - from.x) ?: return read
        // the value to store: without the zoom this run's line-up put on the map
        val stored = got / ms.walkScale * r.spec.maps[r.map].walkScale
        val line = "map ${r.map + 1} walks at ${"%.2f".format(got)} on this screen, not ${"%.2f".format(ms.walkScale)}: store walk_scale ${"%.2f".format(stored)}"
        MacroLog.i(line)
        r.scaleNotes += line
        Trail.event(r.ctx, "walk_scale", "dungeon" to r.spec.name, "map" to r.map + 1, "scale" to got, "used" to ms.walkScale, "store" to stored)
        return read
    }

    /** A walk by the area map (a look after every move) instead of fixed steps: noted for the run's report. */
    private fun searchWalk(r: Run, l: AreaNav.Layout, goal: Point, what: String, planned: Boolean = false): Boolean {
        val spot = "${r.map}:${"%.2f".format(goal.x)},${"%.2f".format(goal.y)}"
        if ((r.failedWalks[spot] ?: 0) >= WALK_TRIES) {
            val line = "map ${r.map + 1}: gave up walking to ${fmt(goal)} ($what): $WALK_TRIES walks did not get there"
            MacroLog.i(line); if (line !in r.discovered) r.discovered += line
            return false
        }
        FieldCheck.clear(r.ctx, "before a walk by the area map", deep = true)
        // [planned]: a walk the dungeon data itself asks for (step `to`) is not a fallback unless it fails
        if (!planned) r.searched += "map ${r.map + 1}: $what"
        r.ctx.count("area_map_walks")
        val got = r.ctx.timed(if (planned) "walk by the area map" else "off path: walk by the area map") {
            AreaNav.walkLayout(r.ctx, usable(r, l, r.pos, goal), goal, onStep(r))
        }
        if (!got) {
            r.failedWalks[spot] = (r.failedWalks[spot] ?: 0) + 1
            if (planned) r.searched += "map ${r.map + 1}: $what did not get there"
        }
        return got
    }

    /**
     * The party's spot on the area map: the marker-like blob on a street nearest to [near] (the
     * followed position). Gold chest icons look like the marker too, so the most marker-like blob
     * isn't taken blindly.
     */
    private fun readSpot(r: Run, l: AreaNav.Layout, near: Point, why: String, minimapFirst: Boolean = false): Point? {
        fun areaMap() = AreaNav.look(r.ctx, why = why) { emptyList() }.candidates.filter { Route.segOf(l, it) != null }
            .minByOrNull { abs(it.x - near.x) + 2 * abs(it.y - near.y) }
        val seen = (if (minimapFirst) Route.seen(r.ctx, l, listOf(near), why) { areaMap() } else areaMap().also { Route.logRead(r.ctx, it) }) ?: return null
        val seg = Route.segOf(l, seen) ?: return null
        return l.snap(seg, seen.x).also { r.readAt = it; r.foughtSinceRead = false }
    }

    private fun takeChest(r: Run, ms: MapSpec, chest: Point) {
        r.aimChest = chest
        r.quietTap = false
        val found = r.ctx.stats["chests"] ?: 0
        val banners = r.obtainedBanners
        try { takeChestAt(r, ms, chest) } finally { r.aimChest = null; Route.stopHere = false }
        if (r.quietTap && r.obtainedBanners == banners) Trail.keepPicture(r.ctx, "map ${r.map + 1}: chest at ${fmt(chest)}: a \"!\" was tapped, no \"Obtained\" read")
        if ((r.ctx.stats["chests"] ?: 0) > found) r.ledger.take(r.map, "chest", chest,
            "a \"!\" was tapped but no \"Obtained\" message read".takeIf { r.quietTap && r.obtainedBanners == banners })
    }

    /** What map [idx] stores, noted once for the outcome. A map walked by steps has a count, not spots, to tick off. */
    private fun expectItems(r: Run, idx: Int, ms: MapSpec) {
        // a chosen layout's chests are told where its tour is known (outerChests)
        if (r.spec.layouts.isNotEmpty()) return
        val counted = ms.layout == null || ms.steps != null
        val chests = ms.chests.size.takeIf { it > 0 } ?: ms.chestsCount
        r.ledger.expect(idx, "chest", ms.names, if (counted || ms.chestsUnknown) emptyList() else ms.chests, chests)
        if (collects(r.ctx, "fish")) r.ledger.expect(idx, "fish", ms.names, ms.fish)
    }

    /** The missed chests of the run, with the wiki's reward where chest_loot.yaml has it. */
    private fun missedChests(r: Run): List<String> {
        val loot = runCatching {
            val text = r.ctx.assets.open("templates/another_dungeon/chest_loot.yaml").bufferedReader().use { it.readText() }
            ItemLedger.parseLoot(text, r.spec.id)
        }.onFailure { MacroLog.i("no chest rewards to tell: ${it.message}") }.getOrDefault(emptyMap())
        val difficulty = if (r.key == "red") "very_hard" else "hard"
        return r.ledger.missed("chest") { map, names, n -> ItemLedger.rewardOf(loot, r.titles[map], names, n, difficulty) { Ocr.norm(it) } }
    }

    /**
     * A chest that shows no "!" but is in view: walks toward it until its "!" shows. False when no closed chest is on screen
     * or it did not open (the caller goes on looking). [chest] null: a chest whose spot is not known, told as opened by its banner;
     * the walk then stops short of the [doors]. [against]: the party was walked into its street's end that way (1 right, -1 left).
     */
    private fun walkToSeenChest(r: Run, ms: MapSpec, chest: Point?, doors: List<Point> = emptyList(), against: Double = 0.0): Boolean {
        val l = ms.layout ?: return false
        val ctx = r.ctx
        FieldCheck.clear(ctx, "before looking for a chest", deep = true)
        val t = table(r, ms)
        // where on the screen the party stands: off the middle at a street's end, unless the view was seen to follow a walk
        var follows = false
        fun partyX(): Double {
            val p = r.pos ?: return 0.5
            val seg = Route.segOf(l, p)
            if (follows || seg == null) return 0.5
            return ChestSearch.partyX(p.x, l.lo(seg), l.hi(seg), t.scale)
        }
        fun see(party: Double): Point? { ctx.refresh(); return PhantomCrystal.closedChests(ctx).minByOrNull { abs(it.x - party) } }
        val atWall = r.pos?.let { Route.segOf(l, it) }?.takeIf { against != 0.0 }
        var party = if (atWall == null) partyX()
            else ChestSearch.partyX(if (against > 0) l.hi(atWall) else l.lo(atWall), l.lo(atWall), l.hi(atWall), t.scale)
        var seen = see(party) ?: return false
        val banners = r.obtainedBanners
        val reliable = t.distance(RELIABLE_HOLD_MS.toDouble())
        var turns = 0
        for (step in 0 until if (chest == null) SEARCH_CHEST_STEPS else SEEN_CHEST_STEPS) {
            val p = r.pos ?: return false
            val d = ChestSearch.toChest(seen.x, party, t.scale)
            MacroLog.i("no \"!\" but a closed chest is in view at x ${"%.2f".format(seen.x)}, the party at about ${"%.2f".format(party)}: walking to it")
            // a short walk steps back first, or goes past: never onto a way off the map
            var noRoom = false
            if (chest == null) {
                val way = if (d > 0) 1.0 else -1.0
                if (ChestSearch.nearDoor(Point(p.x + d, p.y), doors)) return false
                if (abs(d) < reliable && ChestSearch.nearDoor(Point(p.x - way * reliable, p.y), doors)) {
                    if (ChestSearch.nearDoor(Point(p.x + d + way * reliable, p.y), doors)) return false
                    noRoom = true
                }
            }
            stepNear(r, ms, d, noRoom)
            if (chest == null) {
                waitBubble(r, 1.5)
                if (r.obtainedBanners > banners) return true
            } else if (chestOpened(r, chest, 1.5)) {
                r.searched += "map ${r.map + 1}: walked to the chest seen on screen at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}) (no \"!\" at its spot)"
                return true
            }
            // the chest moved on the screen: the view follows the party, which is then in the middle
            val was = seen
            seen = see(party) ?: break
            if (!Twinkle.unmoved(was.x, listOf(seen.x))) follows = true
            party = partyX()
            // walked past it twice: its "!" does not come
            if ((seen.x > party) != (d > 0) && ++turns >= 2) break
        }
        return false
    }

    /**
     * A map whose chest spots are not known: its streets are walked through once ([ChestSearch]), and every closed
     * chest that comes into view is walked to and opened. Where each was found goes to the trail and the run's
     * outcome, to be stored; what was not found is told there too.
     */
    private fun searchChests(r: Run, ms: MapSpec, idx: Int) {
        val ctx = r.ctx
        val l = ms.layout ?: return
        val from = r.pos ?: ms.arrival ?: l.segs.first().let { Point(it.x1, it.y) }
        r.chestSearched += idx
        val doors = listOfNotNull(ms.exit, ms.arrival) + ms.ways + ms.exits
        task(r, "Map ${idx + 1}: looking for ${ms.chestsCount} chests (spots not known)")
        var found = 0
        fun note() {
            r.pos?.let { p -> readSpot(r, l, p, "where the chest was found") }?.let { r.pos = it; r.planPos = it }
            val at = r.pos
            found++; r.chestsDone++; ctx.count("chests"); r.ledger.take(idx, "chest", null)
            r.searched += "map ${idx + 1}: found a chest" + (at?.let { " at ${fmt(it)}: its spot can be stored" } ?: "")
            Trail.event(ctx, "chest_found", "dungeon" to r.spec.name, "map" to idx + 1, "at" to at?.let { listOf(it.x, it.y) })
        }
        r.walkOpened.clear()
        val end = System.currentTimeMillis() + CHEST_SEARCH_MS
        for (spot in ChestSearch.tour(l, from, doors)) {
            if (found >= ms.chestsCount || r.bossBeaten || r.leftDungeon) break
            if (System.currentTimeMillis() > end) { MacroLog.i("chest search: the time limit of ${CHEST_SEARCH_MS / 1000} s is over"); break }
            val banners = r.obtainedBanners
            if (searchWalk(r, l, spot, "looking for a chest", planned = true)) { r.pos = spot; r.planPos = spot; r.unsure = true }
            else readSpot(r, l, r.pos ?: spot, "a walk of the chest search did not arrive")?.let { r.pos = it; r.planPos = it }
            // the walk's own hook can open one on the way; else one here, else one in view
            if (r.obtainedBanners > banners) { note(); continue }
            val here = r.pos ?: spot
            if (!ChestSearch.nearDoor(here, doors) && openBubble(r, small = true) && r.obtainedBanners > banners) note()
            else if (walkToSeenChest(r, ms, null, doors)) note()
        }
        r.walkOpened.clear()
        if (found < ms.chestsCount) {
            val line = "map ${idx + 1}: ${ms.chestsCount - found} of ${ms.chestsCount} chests whose spots are not known were not found"
            Trail.missing(ctx, line, r.trailFields())
            r.missed += line
            repeat(ms.chestsCount - found) { r.ledger.why(idx, "chest", null, "its spot is not known and the search of the map's streets did not find it") }
        }
        // the party is somewhere else now: the next walk is planned from a read of its spot, and the map's name is read again
        r.offPlan = "the party was looking for chests"
        r.pos?.let { p -> readSpot(r, l, p, "after looking for chests") }?.let { r.pos = it; r.planPos = it }
        r.moved = true
    }

    private fun takeChestAt(r: Run, ms: MapSpec, chest: Point) {
        val ctx = r.ctx
        task(r, "Map ${r.map + 1}: chest ${r.chestsDone + 1}/${ms.chests.size}")
        MacroLog.i("chest ${r.chestsDone + 1}/${ms.chests.size} at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)})")
        val leg = ms.path?.firstOrNull { it.chest != null && ms.chests.getOrNull(it.chest) == chest }
        val party = if (leg != null && r.pos != null) {
            walkLeg(r, ms, leg, chest)
            r.pos
        } else {
            searchWalk(r, ms.layout!!, chest, "chest at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}) (no fixed path)")
            AreaNav.look(ctx, why = "after the walk to a chest with no fixed path") { emptyList() }.party
        }
        if (r.dry) {
            MacroLog.i(Parts.dryStop("chest", r.chestsDone + 1, ms.chests.size, chest.x, chest.y, bubbleSeen(r, 3.0)))
            r.chestsDone++
            return
        }
        // test hook (never in a macro's options): param test_miss_chest = "map.chest" (1-based, in the
        // order taken) treats that chest's first try as missed, to exercise the second try live
        if (chest !in r.retried && ms.layout != null &&
            ctx.params["test_miss_chest"]?.trim() == "${r.map + 1}.${r.chestsDone + 1}") {
            MacroLog.i("test: treating chest ${r.chestsDone + 1} on map ${r.map + 1} as missed on its first try")
            r.retryLater += chest
            r.unsure = r.pos != null
            r.chestsDone++
            return
        }
        // behind a door: in, take it, out again. No door there: the chest is looked for on the street as usual
        val room = ms.sideRooms.firstOrNull { abs(it.chest.x - chest.x) < 0.004 && abs(it.chest.y - chest.y) < AreaNav.ROW_TOL }
        if (room != null && takeRoomChest(r, ms, chest, room)) return
        // close by: the chest's "!" shows; look around the spot, a little further each side, until it does
        val dir = if (party != null && chest.x < party.x) -1.0 else 1.0
        // a chest at a street's end: the walk can stop a little short of the wall. In a drafted dungeon, whose
        // drawn streets end a little early, the walk goes on into the wall before the first look
        val endSeg = ms.layout?.let { Route.segOf(it, chest) }
        // a drawn map puts a chest's icon a little inside the end it stands at
        val near = if (r.spec.drafted) DRAFTED_END else 0.012
        val toWall = when {
            endSeg == null || r.pos == null -> 0.0
            abs(chest.x - ms.layout!!.hi(endSeg)) < near -> 1.0
            abs(chest.x - ms.layout!!.lo(endSeg)) < near -> -1.0
            else -> 0.0
        }
        val pushFirst = r.spec.drafted && toWall != 0.0
        // (a chosen layout's chests stand where they are stored, inside the end: the walk into the wall leaves the party at
        // the end itself, so the step back below starts from a known spot)
        val atStored = pushFirst && r.spec.layouts.isNotEmpty()
        if (pushFirst) {
            Stick.walk(ctx, toWall, table(r, ms).holdMs(WALL_PUSH).toLong())
            ctx.wait(0.4)
            fight(r)
        }
        if (atStored) r.pos?.let { p ->
            val l = ms.layout!!
            if (l.sameRoad(Route.segOf(l, p), endSeg)) r.pos = l.snap(endSeg!!, if (toWall > 0) l.hi(endSeg) else l.lo(endSeg))
        }
        // on a zoomed-out map the wall stops the party short of a chest near the end: a step back to it
        // (a drawn map's chest icon sits inside the end its chest stands at: no step there)
        val wallAt = r.pos
        if ((!r.spec.drafted || atStored) && ms.layout != null && wallAt != null) {
            val t = table(r, ms)
            if (Route.chestOffWall(ms.layout, t, wallAt, chest)) {
                MacroLog.i("the chest is further from the wall than its \"!\" reaches: a step back to it")
                r.lastDir = if (chest.x > wallAt.x) 1.0 else -1.0
                r.pos = Route.hold(ctx, ms.layout, t, wallAt, r.lastDir > 0, t.holdMs(abs(chest.x - wallAt.x)).toLong()) { fight(r) }
                r.unsure = true
            }
        }
        // the "!" pops up a while after the party stops: watch for it before looking around
        if (chestOpened(r, chest, 3.0)) { r.chestsDone++; ctx.count("chests"); return }
        // one short extra walk into the wall and another look is still the fixed path; only then the
        // look-around below (reported)
        if (!pushFirst && ms.layout != null) {
            if (toWall != 0.0) {
                val t = table(r, ms)
                MacroLog.i("no \"!\" at the chest on the street's end: one short walk into the wall, then another look")
                r.pos = Route.hold(ctx, ms.layout, t, r.pos!!, toWall > 0, t.holdMs(WALL_PUSH).toLong()) { fight(r) }
                if (chestOpened(r, chest, 3.0)) { r.chestsDone++; ctx.count("chests"); r.unsure = true; return }
            }
        }
        // the chest itself may be on screen: walk to it before any look at the area map
        if (walkToSeenChest(r, ms, chest, against = toWall)) { r.chestsDone++; ctx.count("chests"); return }
        // from here on the chest is looked for around its spot (a fallback): the run's report says so
        val looked = "map ${r.map + 1}: looked for the chest at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}) around its spot (no \"!\" there)"
        r.searched += looked
        Trail.keepPicture(ctx, looked)
        ctx.count("chest_lookarounds")
        // not there: read the real spot on the map and walk to the chest's x from it (a hold can
        // come up short, a battle can cut it), then look again
        val l0 = ms.layout
        val p0 = r.pos
        if (l0 != null && p0 != null) {
            val t = table(r, ms)
            for (look in 0 until 4) {
                // a battle can start just as the party stops by the chest (no "!" then, and no area
                // map to read): fight it first, then look for the "!" again
                if (fight(r) && chestOpened(r, chest, 3.0)) { r.chestsDone++; ctx.count("chests"); return }
                // the minimap first; the area map once that read did not bring the "!"
                val at = readSpot(r, l0, r.pos ?: p0, "no \"!\" at the chest", minimapFirst = look == 0) ?: continue
                MacroLog.i("no \"!\" yet: the map shows the party at (${"%.3f".format(at.x)}, ${"%.3f".format(at.y)}), chest at ${"%.3f".format(chest.x)}")
                r.pos = at
                val d = chest.x - at.x
                if (!l0.sameRoad(Route.segOf(l0, at), Route.segOf(l0, chest))) {
                    // on another street (stairs missed): walk there by the area map, then look again
                    MacroLog.i("not on the chest's street: walking there by the area map")
                    if (!searchWalk(r, l0, chest, "chest at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}) (off its street)")) break
                    r.pos = Point(chest.x, Route.segOf(l0, chest)?.y ?: chest.y)
                    if (chestOpened(r, chest, 3.0)) { r.chestsDone++; ctx.count("chests"); r.unsure = true; return }
                    continue
                }
                // the party reads at the chest (a read a little behind the way it walked is a wobbly marker: don't
                // turn back for it). Drafted data: looking at the map again tells nothing new, so step on to look around
                if (Route.readAtChest(d, r.lastDir, t.scale, Route.atEnd(l0, at, r.lastDir))) {
                    if (r.spec.drafted) break else continue
                }
                // the first try walks the difference; when that did not do it, in a way that surely moves the party
                if (look == 0) r.pos = Route.hold(ctx, l0, t, at, d > 0, t.holdMs(abs(d)).toLong()) { fight(r) }
                else stepNear(r, ms, d)
                if (chestOpened(r, chest, 3.0)) { r.chestsDone++; ctx.count("chests"); return }
            }
        }
        // looking around moves the party off the chest's spot: read it on the map before the next leg
        r.unsure = r.pos != null
        // forward first (the way the party was walking: the chest is usually just ahead), then back past the spot
        var fwd = if (r.pos != null && r.lastDir != 0.0) r.lastDir else dir
        // against the wall there is no "ahead": the chest is behind
        if (ms.layout != null && r.pos?.let { Route.atEnd(ms.layout, it, fwd) } == true) fwd = -fwd
        // (a chest behind a door is not found by stepping along the street: the map reads above were the look)
        val lookScale = table(r, ms).scale
        val from = r.pos?.x
        var gone = 0.0
        for (off in if (room != null) emptyList() else LOOK_AROUND) {
            val to = fwd * off * lookScale
            // (counted from where the look began, as far as the party's spot is known)
            val here = r.pos?.x
            stepNear(r, ms, if (from != null && here != null) from + to - here else to - gone)
            gone = to
            if (chestOpened(r, chest, 1.5)) { r.chestsDone++; ctx.count("chests"); return }
        }
        // (where the party stands on the map tells whether the chest's spot in the dungeon data is off)
        val at = r.pos?.let { p -> ms.layout?.let { readSpot(r, it, p, "where the party stands after no chest was found") } }
        Trail.keepPicture(ctx, "map ${r.map + 1}: chest at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}) not opened" +
            if (chest in r.retried) " (second try)" else "")
        // a picture of the screen for working out why (the app's own storage, never shared)
        runCatching {
            ctx.colorMat()?.let { m ->
                val f = java.io.File(ctx.debugDir, "no-chest-map${r.map + 1}-${r.chestsDone + 1}.png")
                org.opencv.imgcodecs.Imgcodecs.imwrite(f.path, m); m.release()
                MacroLog.i("saved ${f.name} in the app's debug folder")
            }
        }
        if (ms.layout != null && chest !in r.retried) {
            MacroLog.i("no chest found by (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}) yet: trying again before the exit")
            r.ledger.why(r.map, "chest", chest, "no \"!\" on the first try; the run ended before the second")
            r.retryLater += chest
            r.unsure = r.pos != null
            r.chestsDone++
            return
        }
        r.ledger.why(r.map, "chest", chest, "no \"!\" at its spot or around it" +
            (if (chest in r.retried) " (two tries)" else "") +
            (at?.let { "; the party ended at (${"%.3f".format(it.x)}, ${"%.3f".format(it.y)})" } ?: ""))
        r.missed += "map ${r.map + 1} chest at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)})" +
            (at?.let { ", party at (${"%.3f".format(it.x)}, ${"%.3f".format(it.y)})" } ?: "")
        MacroLog.i("no chest found by (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}); skipping it" +
            (at?.let { " (the map shows the party at (${"%.3f".format(it.x)}, ${"%.3f".format(it.y)}))" } ?: ""))
        r.unsure = r.pos != null
        r.chestsDone++
    }

    /** The sign of a side room's door: above the party on the street ([inside] false), below it in the room. */
    private fun roomSign(r: Run, inside: Boolean, seconds: Double): Match? {
        val until = System.currentTimeMillis() + (seconds * 1000).toLong()
        while (true) {
            r.ctx.refresh()
            ROOM_SIGNS.mapNotNull { r.ctx.find(it) }
                .filter { (it.center.y > ROOM_SIGN_Y) == inside && abs(it.center.x - 0.5) < ROOM_SIGN_X }
                .minByOrNull { abs(it.center.x - 0.5) }?.let { return it }
            if (System.currentTimeMillis() >= until) return null
            r.ctx.wait(0.25)
        }
    }

    /** Tap a side room's door sign and wait for the field on the other side. */
    private fun useRoomDoor(r: Run, door: Match) {
        r.ctx.tap(door); r.ctx.wait(1.5)
        answerExitQuestion(r)
        if (!waitForField(r.ctx, 10)) { fight(r); waitForField(r.ctx, 10) }
        r.ctx.wait(0.8)
    }

    /**
     * A chest in a side room, from its stop on the path: walk to the door's x, tap the door's sign, walk the room
     * until the chest's "!" shows (left first), walk back under the way in, take the same door out and return to
     * the stop. False when no door shows at the spot: the party is back at the stop and the chest is looked for on
     * the street.
     */
    private fun takeRoomChest(r: Run, ms: MapSpec, chest: Point, room: SideRoom): Boolean {
        val ctx = r.ctx
        val doorX = room.doorX
        val layout = ms.layout ?: return false
        // where the leg to this chest ended: the next leg's stored holds are counted from there
        val from = r.pos ?: return false
        val planFrom = r.planPos
        val t = table(r, ms)
        val spot = "(${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)})"
        fun street(dx: Double) {
            val p = r.pos ?: return
            if (abs(dx) >= 0.004) r.pos = Route.hold(ctx, layout, t, p, dx > 0, t.holdMs(abs(dx)).toLong()) { fight(r) }
        }
        task(r, "Map ${r.map + 1}: chest ${r.chestsDone + 1}/${ms.chests.size}, at its side room's door")
        street(doorX - chest.x)
        // the party can stand a little off after the walk (and the stairs before it): one minimap read, no area map
        r.pos?.let { p ->
            try {
                MiniMap.locate(ctx, layout, listOf(p))?.takeIf { layout.sameRoad(Route.segOf(layout, it.at), Route.segOf(layout, chest)) }?.let { m ->
                    r.pos = m.at; r.readAt = m.at
                    MacroLog.i("at the side room's door: the minimap shows x ${"%.3f".format(m.at.x)}, followed ${"%.3f".format(p.x)}")
                    street(doorX - m.at.x)
                }
            } catch (e: Exception) { MacroLog.i("minimap: ${e.message}") }
        }
        var door = roomSign(r, inside = false, seconds = 2.5)
        if (door == null) {
            r.searched += "map ${r.map + 1}: looked for the side room's door by the chest at $spot"
            fight(r)
            val at = readSpot(r, layout, r.pos ?: from, "no door sign at the side room")
            if (at != null) {
                r.pos = at
                if (layout.sameRoad(Route.segOf(layout, at), Route.segOf(layout, chest))) stepNear(r, ms, doorX - at.x)
                else searchWalk(r, layout, Point(doorX, chest.y), "the side room's door (off its street)").also { r.pos = Point(doorX, chest.y) }
                door = roomSign(r, inside = false, seconds = 2.5)
            }
        }
        if (door == null) {
            MacroLog.i("no side room door by the chest at $spot: looking for the chest on the street")
            r.pos?.let { street(chest.x - it.x) }
            return false
        }
        val tappedAt = r.pos?.x ?: doorX
        task(r, "Map ${r.map + 1}: chest ${r.chestsDone + 1}/${ms.chests.size}, entering the side room")
        useRoomDoor(r, door)
        roomSign(r, inside = false, seconds = 1.0)?.let { useRoomDoor(r, it) }
        if (roomSign(r, inside = false, seconds = 0.5) != null) {
            r.missed += "map ${r.map + 1} chest at $spot: the side room's door did not open"
            r.ledger.why(r.map, "chest", chest, "the side room's door did not open")
            Trail.missing(ctx, "map ${r.map + 1}: the side room's door did not open (chest at $spot)", r.trailFields())
            street(from.x - tappedAt)
            r.planPos = planFrom
            r.chestsDone++
            return true
        }
        task(r, "Map ${r.map + 1}: chest ${r.chestsDone + 1}/${ms.chests.size}, in the side room")
        // net walk from the way in, in ms (left is negative): walked back to stand by the door again
        var net = 0L
        fun walk(dir: Int) {
            Stick.walk(ctx, dir.toDouble(), ROOM_STEP_MS)
            net += dir * ROOM_STEP_MS
            ctx.wait(0.6)
            fight(r)
        }
        var opened = openBubble(r)
        var steps = 0
        while (!opened && steps < ROOM_STEPS) { walk(room.dir); steps++; opened = openBubble(r) }
        if (!opened) {
            val (first, other) = if (room.dir < 0) "left" to "right" else "right" to "left"
            r.searched += "map ${r.map + 1}: no chest $first of the side room's way in (chest at $spot): looked $other of it"
            steps = 0
            while (!opened && steps < 2 * ROOM_STEPS) { walk(-room.dir); steps++; opened = openBubble(r) }
        }
        task(r, "Map ${r.map + 1}: chest ${r.chestsDone + 1}/${ms.chests.size}, leaving the side room")
        // (one long hold goes further than the same time in short ones, so it is walked back the way it was walked)
        val backDir = if (net > 0) -1 else 1
        repeat((abs(net) / ROOM_STEP_MS).toInt()) { walk(backDir) }
        var back = roomSign(r, inside = true, seconds = 2.5)
        if (back == null) {
            r.searched += "map ${r.map + 1}: looked for the side room's way out (chest at $spot)"
            for (dir in listOf(1, 1, -1, -1, -1, -1, 1, 1)) {
                walk(dir)
                back = roomSign(r, inside = true, seconds = 0.8)
                if (back != null) break
            }
        }
        if (back == null) {
            val what = "map ${r.map + 1}: no way out of the side room found (chest at $spot)"
            Trail.missing(ctx, what, r.trailFields())
            ctx.stop("${r.spec.name}: stopped, $what; " + (if (r.entered) "key spent, " else "") +
                "party still inside: walk out by hand, then start again with from = ${r.map + 1}")
        }
        useRoomDoor(r, back)
        roomSign(r, inside = true, seconds = 0.5)?.let { useRoomDoor(r, it) }
        // out again at the door: back to the stop the next leg starts from
        r.pos = Point(tappedAt, chest.y)
        street(from.x - tappedAt)
        r.planPos = planFrom
        r.lastDir = 0.0
        when {
            opened -> ctx.count("chests")
            // a run that began inside has no chest left to show where an earlier run opened it
            !r.entered -> MacroLog.i("no chest \"!\" in the side room at $spot: taken by an earlier run")
            else -> {
                r.missed += "map ${r.map + 1} chest at $spot: not found in its side room"
                r.ledger.why(r.map, "chest", chest, "no \"!\" in its side room")
                Trail.missing(ctx, "map ${r.map + 1}: no chest \"!\" in the side room (chest at $spot)", r.trailFields())
            }
        }
        r.chestsDone++
        return true
    }

    /**
     * The second try at a chest missed on the way: walked to by the area map from wherever the
     * party is (looking at it, slower but sure of the spot), then the same look around as the first
     * try. Counted already as tried ([Run.chestsDone]), so only a found one adds to the count.
     */
    private fun retryChest(r: Run, ms: MapSpec, chest: Point) {
        val ctx = r.ctx
        r.retried += chest
        task(r, "Map ${r.map + 1}: second try at a missed chest")
        MacroLog.i("second try at the chest at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}): by the area map")
        val l = ms.layout!!
        val arrived = searchWalk(r, l, chest, "second try at the chest at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)})")
        val seg = Route.segOf(l, chest)
        if (r.pos != null) { r.pos = Point(chest.x, seg?.y ?: chest.y); r.planPos = r.pos; r.lastDir = 0.0 }
        // the path's fixed steps start at the stop before them, not here
        r.offPlan = "the party was walked here for a second try at a chest"
        if (chestOpened(r, chest, 3.0)) { ctx.count("chests"); ctx.count("chests_second_try"); r.ledger.take(r.map, "chest", chest); r.unsure = r.pos != null; return }
        // the same careful look as the first try (reads the spot, walks the rest, looks either side;
        // its walk there is by the area map too, as the party already stands by the spot)
        val before = r.chestsDone
        val found = ctx.stats["chests"] ?: 0
        r.chestsDone = before - 1
        takeChest(r, ms, chest)
        if ((ctx.stats["chests"] ?: 0) > found) ctx.count("chests_second_try")
        // takeChest counts every chest it was given; this one was counted on the first try
        r.chestsDone = before
        if (!arrived) r.ledger.why(r.map, "chest", chest, "the walk there for the second try was given up, and no \"!\" was found")
        r.offPlan = "the party comes from a second try at a chest"
    }

    /**
     * A sparkle stop: walk the path's leg there, then watch a few frames for the sparkle and tap
     * it. A stop without one is fine (not every sparkle shows every run). The party can step
     * toward the sparkle: the spot is read again before the next leg.
     */
    private fun takeSparkle(r: Run, ms: MapSpec, leg: Route.Leg, at: Point) {
        val ctx = r.ctx
        task(r, "Map ${r.map + 1}: ${leg.target}")
        walkLeg(r, ms, leg, at)
        fight(r)
        if (r.dry) { MacroLog.i(Parts.dryStop("sparkle", r.legsDone + 1, ms.path?.size ?: 0, at.x, at.y, null)); return }
        pickSparkle(r, ms, at)
    }

    /**
     * On a map with [MapSpec.sparkleIcons]: the bag icons on the area map, each put on the street
     * under it ([SPARKLE_ICON_ABOVE]), ordered for the shortest walk from the party to the exit.
     */
    private fun readSparkles(r: Run, ms: MapSpec) {
        val ctx = r.ctx
        val l = ms.layout!!
        var doors: List<Point> = emptyList()
        val view = AreaNav.look(ctx, why = "reading where the sparkles are this run") { f ->
            if (ms.portal != null) doors = AreaNav.findIcons(ctx, f, DOOR_ICON)
            if (collects(ctx, "sparkles")) sparkleIconsOn(ctx, f, ms) else emptyList()
        }
        val portal = ms.portal?.takeIf { p -> doors.any { abs(it.x - p.sign.x) < 0.03 && abs(it.y - p.sign.y) < 0.04 } }
        if (ms.portal != null) MacroLog.i("${ms.portal.what} portal: ${if (portal != null) "open (its door icon is on the area map)" else "not open"}" +
            " (door icons: ${doors.joinToString { "(${"%.3f".format(it.x)}, ${"%.3f".format(it.y)})" }})")
        val bags = sparkleSpots(ms, view.targets)
        // the portal's spot is one more stop, planned with the sparkles
        val spots = bags.filter { b -> portal == null || abs(b.x - portal.at.x) > 0.01 || abs(b.y - portal.at.y) > 0.01 } + listOfNotNull(portal?.at)
        r.portalAt = portal?.at
        val from: Point? = view.party ?: r.pos ?: ms.arrival
        if (ms.arrival == null) view.party?.let { p -> Route.segOf(l, p)?.let { seg ->
            MacroLog.i("ARRIVAL draft for map ${r.map + 1} (${ms.names.first()}): arrival: [${"%.3f".format(p.x.coerceIn(seg.x1, seg.x2))}, ${"%.3f".format(seg.y)}]")
        } }
        fun perms(xs: List<Point>): List<List<Point>> = if (xs.size <= 1) listOf(xs) else xs.flatMap { x -> perms(xs - x).map { listOf(x) + it } }
        val start = from
        val order = if (start == null || spots.size > 7) spots else perms(spots).minByOrNull { o ->
            var at: Point = start; var cost = 0.0
            for (q in o) { cost += AreaNav.pathCost(l, at, q); at = q }
            ms.exit?.let { cost += AreaNav.pathCost(l, at, it) }
            cost
        } ?: spots
        if (bags.isEmpty() && !ms.missionSparkles && collects(ctx, "sparkles")) r.noSparklesOnMap = true
        MacroLog.i("sparkles on the area map: ${order.joinToString { "(${"%.3f".format(it.x)}, ${"%.3f".format(it.y)})" }}" +
            " (party ${from?.let { "(${"%.3f".format(it.x)}, ${"%.3f".format(it.y)})" } ?: "not seen"})")
        r.live = order.toMutableList()
        // the party's spot from this look: the legs to the sparkles and the exit are walked as fixed steps from it
        view.party?.let { p -> Route.segOf(l, p)?.let { seg -> r.pos = l.snap(seg, p.x); r.planPos = r.pos; r.unsure = false } }
        // chests on the same map: one order through the chests and this run's sparkles (not planned: the sparkles first, as read)
        val at = r.pos
        if (mixes(ms) && at != null && order.isNotEmpty()) {
            val spec = ms.copy(sparkles = order)
            CarefulRun.path(l, table(r, spec), at, stopsOf(ctx, spec), spec.exit)?.let { path ->
                r.fitted = spec.copy(path = path)
                r.shift = 0.0
                r.order = path.mapNotNull { it.chest }
                r.live = mutableListOf()
            }
        }
    }

    /**
     * A map with chests and sparkles that move every run: both go into one walk, planned from one look at the area map.
     * (A mission's spots and a map with a side trip keep their own way.)
     */
    internal fun mixes(ms: MapSpec): Boolean =
        ms.sparkleIcons && !ms.missionSparkles && ms.portal == null && ms.chests.isNotEmpty() && ms.layout != null

    /** The sparkle icons of the area map frame [f] (the bag, or the map's own icon), right-hand panel left out. */
    private fun sparkleIconsOn(ctx: Context, f: Frame, ms: MapSpec): List<Point> =
        ms.sparkleIcon?.let { icon -> AreaNav.findIcons(ctx, f, "templates/another_dungeon/$icon", min = 0.86).filter { it.x < ICON_MAP_RIGHT } }
            ?: findBags(ctx, f, ms)

    /** The sparkle icons [icons], each put on the street it belongs to; on a map that [mixes] a chest's own icon is left out. */
    internal fun sparkleSpots(ms: MapSpec, icons: List<Point>): List<Point> {
        val l = ms.layout ?: return emptyList()
        // a bag icon is drawn above its street; a custom icon sits on the street itself
        val above = if (ms.sparkleIcon != null) 0.0 else BAG_ABOVE
        val spots = icons.mapNotNull { p ->
            val y = p.y + above
            val seg = l.segs.filter { abs(it.y - y) < 0.05 && p.x >= it.x1 - 0.02 && p.x <= it.x2 + 0.02 }.minByOrNull { abs(it.y - y) }
            seg?.let { Point(p.x.coerceIn(it.x1, it.x2), it.y) }
        }
        if (!mixes(ms)) return spots
        return spots.filter { b -> ms.chests.none { abs(it.x - b.x) < CHEST_ICON_X && abs(it.y - b.y) < AreaNav.ROW_TOL } }
    }

    /** A sparkle icon this close to a stored chest is that chest's. */
    private const val CHEST_ICON_X = 0.025

    /** Every stop of the map that this run collects, by its leg name. */
    private fun stopsOf(ctx: Context, ms: MapSpec): List<Pair<String, Point>> =
        ms.chests.mapIndexed { i, p -> "chest ${i + 1}" to p } +
            (if (collects(ctx, "sparkles")) ms.sparkles.mapIndexed { i, p -> "sparkle ${i + 1}" to p } else emptyList()) +
            (if (collects(ctx, "fish")) ms.fish.mapIndexed { i, p -> "fish ${i + 1}" to p } else emptyList()) +
            (if (collects(ctx, "jars")) ms.jars.mapIndexed { i, p -> "jar ${i + 1}" to p } else emptyList()) +
            (if (huntsHorrors(ctx)) ms.horrors.mapIndexed { i, p -> "horror ${i + 1}" to p } else emptyList()) +
            ms.bosses.mapIndexed { i, p -> "boss ${i + 1}" to p }

    /** The macro's switch for discovery: the medal spots (and the exit) of a sparkle map are found on the live area map (default off). */
    private fun discovers(ctx: Context, ms: MapSpec): Boolean = ms.sparkleIcons && ms.portal == null &&
        ctx.params["discover_sparkles"]?.trim()?.lowercase() in setOf("1", "true", "yes", "on", "y")

    /**
     * Counts a planned leg across runs (the macro's store): the same leg (map, kind, start, spot and moves) in [LEG_RUNS] runs in a
     * row is reported as "ready to fix: ..." in the log and the run outcome, so it can be added to the dungeon data by hand.
     * A different leg from the same start resets the count. Nothing is promoted automatically.
     */
    private fun countLeg(r: Run, kind: String, party: Point, target: Point, moves: List<Pair<Boolean?, Double>>?) {
        val map = r.spec.maps.getOrNull(r.map)?.names?.firstOrNull() ?: "map ${r.map + 1}"
        fun q(p: Point) = "%.2f,%.2f".format(java.util.Locale.ROOT, p.x, p.y)
        val key = "leg.$map.$kind.${q(party)}"
        if (!r.legsCounted.add(key)) return
        val sig = "${q(target)} ${fmtMoves(moves)}"
        val streak = runCatching {
            val old = r.ctx.store.get(key)?.split("|", limit = 2)
            val n = if (old != null && old.size == 2 && old[1] == sig) (old[0].toIntOrNull() ?: 0) + 1 else 1
            r.ctx.store.put(key, "$n|$sig")
            n
        }.getOrDefault(1)
        // the same walk already stored in a tour of this map: nothing to fix, the tour just did not run (say why)
        val m0 = r.spec.maps.getOrNull(r.map)
        val stored = m0?.let { m -> listOfNotNull(m.medalTour, m.chestTour, m.holoTour, m.mimicTour, m.enemyTour, m.horrorTour).flatMap { it.legs.entries } }
            ?.firstOrNull { fmtMoves(it.value) == fmtMoves(moves) }?.key
        if (stored != null) {
            if (streak >= LEG_RUNS) {
                val why = r.discovered.lastOrNull { "tour" in it }?.take(120) ?: "no tour line in this run"
                val line = "$map, $kind leg from ${fmt(party)} to ${fmt(target)} is already stored as $stored (the tour did not run: $why)"
                MacroLog.i("discovery: $line")
                r.discovered += line
            }
            return
        }
        if (streak >= LEG_RUNS) {
            val line = "ready to fix: $map, $kind leg from ${fmt(party)} to ${fmt(target)} came back the same in $streak runs in a row: ${fmtMoves(moves)}"
            MacroLog.i("discovery: $line")
            r.discovered += line
        }
    }

    private const val LEG_RUNS = 3

    /** Looks for a map title (about 3 s apart after the first 5) before a run with no title read, still inside, stops. */
    private const val TITLE_TRIES = 20

    private fun fmt(p: Point) = "(${"%.3f".format(p.x)}, ${"%.3f".format(p.y)})"

    private fun fmtMoves(m: List<Pair<Boolean?, Double>>?): String =
        m?.joinToString(" ") { (up, x) -> when (up) { null -> if (x >= AreaNav.CLEAR / 2) "clear@${"%.3f".format(x - AreaNav.CLEAR)}" else "walk ${"%.3f".format(x)}"; true -> "up@${"%.3f".format(x)}"; false -> "down@${"%.3f".format(x)}" } } ?: "no route"

    /** A spot on the live map's nearest street (null: no street near it). */
    private fun onLive(l: AreaNav.Layout, p: Point): Point? =
        l.segs.filter { abs(it.y - p.y) < 0.08 && p.x >= it.x1 - 0.03 && p.x <= it.x2 + 0.03 }.minByOrNull { abs(it.y - p.y) }
            ?.let { Point(p.x.coerceIn(it.x1, it.x2), it.y) }

    /** [l] with the street gaps the dungeon data lists cut out (the picture draws the pieces on either side as one street). */
    internal fun cutGaps(l: AreaNav.Layout, gaps: List<Triple<Double, Double, Double>>): AreaNav.Layout {
        if (gaps.isEmpty()) return l
        var segs = l.segs
        for ((y, x1, x2) in gaps) {
            segs = segs.flatMap { sg ->
                if (abs(sg.y - y) > AreaNav.ROW_TOL || sg.x2 <= x1 || sg.x1 >= x2) listOf(sg)
                else listOfNotNull(
                    if (x1 - sg.x1 > 0.01) AreaNav.Seg(sg.y, sg.x1, x1) else null,
                    if (sg.x2 - x2 > 0.01) AreaNav.Seg(sg.y, x2, sg.x2) else null,
                )
            }
        }
        // a stair that lands inside a gap keeps a short stub of street under its foot, so the stair stays usable
        val stubs = gaps.flatMap { (y, x1, x2) ->
            l.links.filter { k -> k.x in x1..x2 && (abs(k.y1 - y) <= AreaNav.ROW_TOL || abs(k.y2 - y) <= AreaNav.ROW_TOL) }
                .map { k -> AreaNav.Seg(if (abs(k.y1 - y) <= AreaNav.ROW_TOL) k.y1 else k.y2, k.x - 0.012, k.x + 0.012) }
        }
        // each stub joins the street pieces it touches into one street again (the planner links only within one piece)
        var out = segs
        for (st in stubs) {
            val hit = out.filter { abs(it.y - st.y) < AreaNav.ROW_TOL && it.x2 >= st.x1 - 0.002 && it.x1 <= st.x2 + 0.002 }
            val joined = AreaNav.Seg(st.y, minOf(st.x1, hit.minOfOrNull { it.x1 } ?: st.x1), maxOf(st.x2, hit.maxOfOrNull { it.x2 } ?: st.x2))
            out = out.filter { it !in hit } + joined
        }
        return l.with(segs = out)
    }

    /** Stairs that no flick took ([x] on the row [y]): told in the report, and no later walk on this map plans them. */
    private fun noteDeadStairs(r: Run, x: Double, y: Double) {
        if (r.deadStairs.any { abs(it.first - x) < 0.012 && abs(it.second - y) < AreaNav.ROW_TOL }) return
        r.deadStairs += x to y
        val line = "map ${r.map + 1}: no flick took the stairs at x ${"%.3f".format(x)} (row ${"%.3f".format(y)}): left out for the rest of this map; check the stored stairs"
        MacroLog.i(line); r.discovered += line
        Trail.missing(r.ctx, line, r.trailFields())
    }

    /** A shortcut at [at] stayed shut: no item stairs are walked any more in this run (told once). */
    private fun shutShortcuts(r: Run, ms: MapSpec, at: Point) {
        if (r.shutLinks.isNotEmpty()) return
        r.shutLinks += ms.itemLinks
        r.shutLinks += r.spec.maps.flatMap { it.itemLinks }
        val line = "map ${r.map + 1}: the shortcut at ${fmt(at)} did not open (is the item really owned?): ordinary streets for the rest of the run"
        MacroLog.i(line); r.searched += line
        Trail.missing(r.ctx, line, r.trailFields())
    }

    /** [l] without what this map's walks proved wrong ([cutKnown]), unless that leaves no way from the party to [goal]. */
    private fun usable(r: Run, l: AreaNav.Layout, from: Point?, goal: Point): AreaNav.Layout {
        if (r.deadStairs.isEmpty() && r.walls.isEmpty() && r.shutLinks.isEmpty()) return l
        val cut = cutKnown(r, l)
        return if (from != null && AreaNav.moves(cut, from, goal) != null) cut else l
    }

    /** The live map [l] without the learned walls and the listed gaps of the map the run is on. */
    private fun cutKnown(r: Run, l: AreaNav.Layout): AreaNav.Layout {
        val gapped = cutGaps(cutWalls(l, r.walls), r.spec.maps.getOrNull(r.map)?.gaps ?: emptyList())
        val cut = if (r.shutLinks.isEmpty()) gapped else gapped.with(links = gapped.links.filterNot { it in r.shutLinks })
        if (r.deadStairs.isEmpty()) return cut
        return cut.with(links = cut.links.filterNot { k -> r.deadStairs.any { (x, y) -> abs(k.x - x) < 0.012 && (abs(k.y1 - y) < AreaNav.ROW_TOL || abs(k.y2 - y) < AreaNav.ROW_TOL) } })
    }

    /** The live map without the street ends discovery learned: each wall splits its street (the picture draws the two pieces as one). */
    private fun cutWalls(l: AreaNav.Layout, walls: List<Triple<Double, Double, Double>>): AreaNav.Layout {
        var segs = l.segs
        for ((y, x, dir) in walls) {
            segs = segs.flatMap { sg ->
                if (abs(sg.y - y) > AreaNav.ROW_TOL || x < sg.x1 || x > sg.x2) listOf(sg)
                else if (dir > 0) listOfNotNull(AreaNav.Seg(sg.y, sg.x1, x + 0.003), if (sg.x2 > x + 0.015) AreaNav.Seg(sg.y, x + 0.015, sg.x2) else null)
                else listOfNotNull(if (sg.x1 < x - 0.015) AreaNav.Seg(sg.y, sg.x1, x - 0.015) else null, AreaNav.Seg(sg.y, x - 0.003, sg.x2))
            }
        }
        return l.with(segs = segs)
    }

    /**
     * The street under the party marker can be missing from the live map (the marker and icons cover its pixels):
     * the street piece on the party's row nearest to it is stretched to the party, or a short piece is added there.
     */
    private fun withParty(l: AreaNav.Layout, party: Point): AreaNav.Layout {
        if (l.segs.any { abs(it.y - party.y) < AreaNav.ROW_TOL && party.x >= it.x1 - 0.002 && party.x <= it.x2 + 0.002 }) return l
        val near = l.segs.filter { abs(it.y - party.y) < AreaNav.ROW_TOL }.minByOrNull { maxOf(it.x1 - party.x, party.x - it.x2) }
        val gap = near?.let { maxOf(it.x1 - party.x, party.x - it.x2) } ?: 1.0
        MacroLog.i("discovery: no street under the party at ${fmt(party)} on the live map: " + if (near != null && gap < 0.06) "the street nearby is stretched to it" else "a short piece is added")
        val segs = if (near != null && gap < 0.06)
            l.segs.map { if (it === near) AreaNav.Seg(it.y, minOf(it.x1, party.x - 0.004), maxOf(it.x2, party.x + 0.004)) else it }
        else l.segs + AreaNav.Seg(party.y, party.x - 0.03, party.x + 0.03)
        return l.with(segs = segs)
    }

    /** The live map's streets and stairs in the log (for working out why a plan found no route). */
    private fun dumpLive(l: AreaNav.Layout) {
        MacroLog.i("discovery: live streets: " + l.segs.sortedBy { it.y }.joinToString(" ") { "y${"%.3f".format(it.y)}[${"%.3f".format(it.x1)}-${"%.3f".format(it.x2)}]" })
        MacroLog.i("discovery: live stairs: " + l.links.sortedBy { it.y1 }.joinToString(" ") { "x${"%.3f".format(it.x)}(${"%.3f".format(it.y1)}-${"%.3f".format(it.y2)})" })
    }

    /**
     * The fixed layout's stairs that the live read lacks (stairs under the party marker and icons are not seen):
     * each is added when both its streets are on the live map. Told in the report; a last resort after the looser reading.
     */
    private fun withHints(r: Run, live: AreaNav.Layout, fixed: AreaNav.Layout?): Pair<AreaNav.Layout, List<AreaNav.Link>> {
        if (fixed == null) return live to emptyList()
        fun segAt(y: Double, x: Double) = live.segs.any { abs(it.y - y) < 0.02 && x >= it.x1 - 0.03 && x <= it.x2 + 0.03 }
        val added = fixed.links.filter { k ->
            segAt(k.y1, k.x) && segAt(k.y2, k.x) &&
                r.deadStairs.none { (x, y) -> abs(k.x - x) < 0.012 && (abs(k.y1 - y) < AreaNav.ROW_TOL || abs(k.y2 - y) < AreaNav.ROW_TOL) } &&
                live.links.none { abs(it.x - k.x) < 0.03 && abs(it.y1 - k.y1) < 0.02 && abs(it.y2 - k.y2) < 0.02 }
        }
        return live.with(links = live.links + added) to added
    }

    /** Which way the plan's first walk goes from [party]: +1 right, -1 left, 0 if it starts with stairs or has no walk. */
    private fun firstDir(moves: List<Pair<Boolean?, Double>>?, party: Point): Double {
        val first = moves?.firstOrNull() ?: return 0.0
        if (first.first != null) return 0.0
        return Math.signum(first.second - party.x)
    }

    /**
     * The party stood where it was a look before. First the hook may clear what blocks it (true: go on). If
     * nothing blocks, the street ends here (the area map draws the two pieces joined): the end is learned
     * as a wall, told in the report, and the plan is made again without it (true). False: no way found to go on.
     */
    private fun stalled(r: Run, party: Point, moves: List<Pair<Boolean?, Double>>?, what: String): Boolean {
        if (blockedWalk(r, party)) return true
        val dir = firstDir(moves, party)
        if (dir == 0.0 || r.walls.size >= 8) return false
        // the same wall again: cutting the street did not change the plan, so the first stairs of the plan are
        // out of reach from here: leave them out
        val again = r.walls.any { (y, x, d) -> d == dir && abs(x - party.x) < 0.02 && abs(y - party.y) < AreaNav.ROW_TOL }
        val stairX = moves?.firstOrNull { it.first != null }?.second
        if (again && stairX != null) {
            r.deadStairs += stairX to party.y
            val line = "stairs at x ${"%.3f".format(stairX)} are out of reach from ${fmt(party)} (the wall there stays; $what): planned without them"
            MacroLog.i("discovery: $line")
            r.discovered += line
            return true
        }
        r.walls += Triple(party.y, party.x, dir)
        val line = "street ends at ${fmt(party)} going ${if (dir > 0) "right" else "left"} (nothing blocks it; $what): planned without it"
        MacroLog.i("discovery: $line")
        r.discovered += line
        return true
    }

    /**
     * A stored walk whose climb did not change the row after every try ([AreaNav.lastFailedClimb]) proved those stairs out of reach from
     * where the party stood: they are never walked again in this map, by a stored leg or by the live plan, and it is told in the report
     * (the leg is a failed leg, not a fixed path). True when such a climb was noted (now or before).
     */
    private fun noteFailedClimb(r: Run): Boolean {
        AreaNav.lastShutBlockage?.let { x ->
            AreaNav.lastShutBlockage = null
            val line = "map ${r.map + 1}: the blockage at x ${"%.3f".format(x)} stays shut after every press: the leg that passes it failed (a wall for this walk)"
            MacroLog.i(line); if (line !in r.discovered) r.discovered += line
            return true
        }
        val c = AreaNav.lastFailedClimb ?: return false
        AreaNav.lastFailedClimb = null
        if (r.deadStairs.any { abs(it.first - c.first) < 0.012 && abs(it.second - c.second) < AreaNav.ROW_TOL }) return true
        r.deadStairs += c
        val line = "map ${r.map + 1}: the climb at x ${"%.3f".format(c.first)} (row ${"%.3f".format(c.second)}) did not take the party up or down after every try: no walk uses it again in this map (the leg that needs it failed)"
        MacroLog.i(line); r.discovered += line
        return true
    }

    /** Whether [moves] climb stairs that [noteFailedClimb] put out of reach (by x: the rows are not tracked). */
    private fun hasDeadClimb(r: Run, moves: List<Pair<Boolean?, Double>>) =
        r.deadStairs.isNotEmpty() && moves.any { m -> m.first != null && r.deadStairs.any { abs(it.first - m.second) < 0.012 } }

    private fun same(a: Point?, b: Point) = a != null && abs(a.x - b.x) < 0.006 && abs(a.y - b.y) < AreaNav.ROW_TOL

    /**
     * Discovery (map option `discover_sparkles`, a reported fallback, not the fixed path): the street graph is
     * ignored. Every step reads the live area map, takes the streets and stairs it shows, walks to the nearest
     * medal spot (blue star icon), and picks it up. Every look is logged and told in the run's outcome
     * ("discovery used"), with the party's position, the spot and the stairs planned, so the fixed path
     * can be worked out from the numbers.
     */
    private fun discoverSparkles(r: Run, ms: MapSpec, holo: Boolean = false, chests: Boolean = false, loose: Boolean = false, extraChests: Boolean = false, mix: Boolean = false) {
        val ctx = r.ctx
        val icon = if (holo) HOLOGRAM_ICON else if (chests) BAG_ICON else ms.sparkleIcon?.let { "templates/another_dungeon/$it" } ?: BAG_ICON
        val min = (if (holo) 0.8 else if (chests) 0.75 else if (ms.sparkleIcon != null) 0.86 else 0.75) - (if (loose) 0.08 else 0.0)
        // tries per spot: a spot whose pickup did not show in the mission book stays listed for one more try
        val tries = HashMap<String, Int>()
        val walkFails = HashMap<String, Int>()
        var blockerTaps = 0
        val above = if ((ms.sparkleIcon != null && !chests) || holo) 0.0 else BAG_ABOVE
        val picked = r.visited.getOrPut(r.map) { ArrayList() }
        var before: Point? = null
        var blind = 0
        var stalls = 0
        val kind = if (holo) "hologram machines (lone \"!\" icons)" else if (chests) "chest spots (sack icons)" else "medal spots"
        MacroLog.i("discovery used: the $kind are found on the live area map, no fixed path")
        r.discovered += "map ${r.map + 1}: $kind by the live area map"
        val holoLimit = System.currentTimeMillis() + HOLO_SEARCH_MS
        repeat(if (holo) 80 else if (chests) 30 else if (loose) 40 else 20) {
            if (holo && System.currentTimeMillis() > holoLimit) {
                r.discovered += "gave up on the hologram search: the time limit of ${HOLO_SEARCH_MS / 1000} s is over"
                MacroLog.i("discovery: the hologram search time limit is over")
                return
            }
            var seen = emptyList<Point>()
            var seenBags = emptyList<Point>()
            // one look reads every icon kind: the mission's icons and, with the option all_chests, the chests (sack icons) too
            // (a party standing on a medal or machine icon hides under it: those icons are not gold like the party's marker, so a gold blob there is the party)
            val view = AreaNav.look(ctx, partyOverTargets = holo || ms.sparkleIcon != null, why = "discovery: searching the live area map") { f ->
                if (mix) seenBags = findBags(ctx, f, ms)
                when {
                    holo -> AreaNav.findDiscs(ctx, f, icon, min = min).filter { it.x < ICON_MAP_RIGHT }
                    icon == BAG_ICON -> findBags(ctx, f, ms, looser = if (loose) 0.08 else 0.0)
                    else -> AreaNav.findIcons(ctx, f, icon, min = min).filter { it.x < ICON_MAP_RIGHT }
                }.also { seen = it }
            }
            val party = view.party
            var cur = view.streets()?.let { l -> cutKnown(r, if (party != null) withParty(l, party) else l) }
            if (cur == null || party == null) {
                MacroLog.i("discovery: the area map shows no ${if (cur == null) "streets" else "party marker"}")
                if (fight(r)) return@repeat
                // what the screen says instead of the map (a box, a question), so the cause shows in the log
                MacroLog.i("discovery: the screen reads: ${ctx.readText().joinToString(" | ") { it.text }.take(160).ifBlank { "nothing" }}")
                if (++blind >= 8) { r.discovered += "gave up: the map was not readable"; return }
                // a box over the field (the voice guide's or a medal's) hides the map: tap it away and look again
                ctx.tap(Point(0.5, 0.85)); ctx.wait(1.5)
                return@repeat
            }
            val base: AreaNav.Layout = cur
            var chosen = base
            // the spots to visit on a layout: the mission's icons (none once the mission is done, with the option all_chests) and the chests
            fun spotsOn(l: AreaNav.Layout): List<Point> {
                val mission = if (mix && r.missionAccomplished) emptyList() else seen.mapNotNull { onLive(l, Point(it.x, it.y + above)) }
                val bags = seenBags.mapNotNull { onLive(l, Point(it.x, it.y + BAG_ABOVE)) }
                return (mission + bags).filter { s -> picked.none { abs(it.x - s.x) < 0.02 && abs(it.y - s.y) < 0.04 } }
            }
            var spots = spotsOn(base)
            var ends = false
            if (spots.isEmpty() && loose && ms.missionSparkles && !holo && !chests && !r.missionAccomplished) {
                // the mission is short and no icon is left: the street ends not visited yet are tried, the places a medal was
                // found before first (why: docs/knowledge-base/dungeons/toto-theater-world.md), told in the report
                val known = if (DEFAULT_WORLD in ms.names) KNOWN_MEDAL_ENDS.mapNotNull { onLive(base, it) } else emptyList()
                val all = base.segs.flatMap { sg -> listOf(Point(sg.x1, sg.y), Point(sg.x2, sg.y)) }
                spots = (known + all).filter { s -> picked.none { abs(it.x - s.x) < 0.03 && abs(it.y - s.y) < 0.04 } }
                if (spots.isNotEmpty()) {
                    ends = true
                    MacroLog.i("discovery: no medal icon left but the mission is short (${missionProgress(r)}): trying the street ends not visited, ${spots.size} left")
                    if ("street ends tried" !in r.discovered.joinToString()) r.discovered += "no medal icon left with ${missionProgress(r)}: street ends tried"
                }
            }
            if (spots.isEmpty()) { MacroLog.i("discovery: no ${if (holo) "lone icon" else "medal spot"} left on the map"); return }
            var reachable = spots.filter { AreaNav.moves(base, party, it) != null }
            if (reachable.isEmpty()) {
                // stairs under icons can be missed: read the map again with a looser rule and say so
                val loose = view.streets(relaxed = true)?.let { l -> cutKnown(r, withParty(l, party)) }
                val looseSpots = if (loose == null) emptyList() else spotsOn(loose)
                if (loose != null && looseSpots.any { AreaNav.moves(loose, party, it) != null }) {
                    MacroLog.i("discovery: no route with the usual stairs; a looser reading of the stairs finds one")
                    r.discovered += "looser stair reading at ${fmt(party)}"
                    chosen = loose; spots = looseSpots
                    reachable = spots.filter { AreaNav.moves(loose, party, it) != null }
                }
            }
            if (reachable.isEmpty()) {
                val (hinted, added) = withHints(r, chosen, ms.layout)
                val hintSpots = spotsOn(hinted)
                if (added.isNotEmpty() && hintSpots.any { AreaNav.moves(hinted, party, it) != null }) {
                    val what = added.joinToString { "x${"%.3f".format(it.x)} (${"%.3f".format(it.y1)}-${"%.3f".format(it.y2)})" }
                    MacroLog.i("discovery: no route in the live read; stairs of the earlier map data added: $what")
                    r.discovered += "stairs from the earlier map data added: $what"
                    chosen = hinted; spots = hintSpots
                    reachable = spots.filter { AreaNav.moves(hinted, party, it) != null }
                }
            }
            val live = chosen
            if (reachable.isEmpty()) {
                val line = "no route from ${fmt(party)} to the ${spots.size} spot(s) ${spots.joinToString { fmt(it) }} (${live.segs.size} streets)"
                MacroLog.i("discovery: $line"); r.discovered += line
                dumpLive(live)
                return
            }
            // the hologram search tries the icons that earlier runs did not answer with a blockage first (the list is only an order: a
            // blockage follows when none else is left; a machine "damaged" before can work in this run, so it is not put last)
            val knownIcons = if (holo) r.spec.maps.getOrNull(r.map)?.loneIcons.orEmpty() else emptyList()
            val unanswered = if (holo) reachable.filter { c -> knownIcons.none { k -> abs(k.first - c.x) < 0.04 && abs(k.second - c.y) < 0.05 && k.third == "blockage" } } else emptyList()
            // an icon that worked in an earlier run (answer "hologram" in the list) wins only a near tie: the nearest icon still goes first
            fun workedBonus(c: Point) = if (holo && knownIcons.any { k -> abs(k.first - c.x) < 0.04 && abs(k.second - c.y) < 0.05 && k.third == "hologram" }) WORKED_BONUS else 0.0
            val choices = if (unanswered.isNotEmpty()) unanswered else reachable
            val target = (if (ends) reachable.firstOrNull { c -> KNOWN_MEDAL_ENDS.mapNotNull { onLive(live, it) }.any { abs(it.x - c.x) < 0.03 && abs(it.y - c.y) < 0.04 } } else null)
                ?: choices.minByOrNull { AreaNav.pathCost(live, party, it) - workedBonus(it) }!!
            val moves = AreaNav.moves(live, party, target)
            // a chest among the mission's spots (option all_chests): same route, picked by the bubble like a chest mission
            val tChest = chests || seenBags.mapNotNull { onLive(live, Point(it.x, it.y + BAG_ABOVE)) }.any { abs(it.x - target.x) < 0.01 && abs(it.y - target.y) < 0.02 }
            val line = "planned leg (${if (tChest) "chest" else if (holo) "hologram icon" else "medal"}, repeatable: a candidate for a fixed leg when it comes back the same) party ${fmt(party)} → spot ${fmt(target)} (${spots.size} on the map, ${live.segs.size} streets, ${live.links.size} stairs): ${fmtMoves(moves)}"
            MacroLog.i("discovery: $line")
            countLeg(r, if (tChest) "chest" else if (holo) "hologram" else "medal", party, target, moves)
            if (same(before, party)) {
                if (stalled(r, party, moves, "spot ${fmt(target)}")) { before = null; return@repeat }
                if (++stalls >= 2) { r.discovered += "gave up: the party does not move at ${fmt(party)}"; return }
            }
            // a statue nearer the target than the walk: walk to the statue the party is near and take the entry of the statue nearest the target
            if (statueHop(r, ms, live, party, target)) { before = null; return@repeat }
            r.discovered += line
            before = party
            task(r, "Map ${r.map + 1}: discovery, spot ${fmt(target)}")
            // the last walk to an icon is exact (0.005, not 0.012): a machine's "!" and a medal show only within a short step
            // a leg stored in the data (planned the same in earlier runs) is walked without a map look; when it fails the live walk takes over, told in the report
            val known = ms.knownLegs.firstOrNull { k -> abs(k.from.x - party.x) < 0.015 && abs(k.from.y - party.y) < 0.03 && abs(k.to.x - target.x) < 0.01 && abs(k.to.y - target.y) < 0.03 }
            val knownKey = "${fmt(party)}>${fmt(target)}"
            var viaKnown = false
            val deadBefore = r.deadStairs.size
            if (known != null && knownKey !in r.legsFailed && !hasDeadClimb(r, known.moves)) {
                MacroLog.i("discovery: known leg from ${fmt(party)} to ${fmt(target)}, walked without a map look: ${fmtMoves(known.moves)}")
                viaKnown = AreaNav.walkMoves(ctx, known.from, known.moves, onStep(r), ms.layout, anchorTable(r, ms), mapKey = ms.names.first()) { openBubble(r, small = true) }
                // a battle or a banner cut it: one look, then the rest of the same known leg from where the party stands (twice at most)
                var cutFrom = known.from
                var cutLeft = known.moves
                var cuts = 0
                while (!viaKnown && cuts < 2) {
                    if (noteFailedClimb(r)) break
                    cuts++
                    fight(r)
                    val here = AreaNav.partySpot(ctx, ms.layout, AreaNav.nearLeg(ms.layout, cutFrom, cutLeft), "after a battle cut a known leg") ?: break
                    val rest = restOfLeg(ms, null, cutFrom, cutLeft, here) ?: break
                    MacroLog.i("discovery: the known leg to ${fmt(target)} was cut at ${fmt(here)}; walking the rest of the same leg")
                    cutFrom = here; cutLeft = rest
                    viaKnown = AreaNav.walkMoves(ctx, here, rest, onStep(r), ms.layout, anchorTable(r, ms), mapKey = ms.names.first()) { openBubble(r, small = true) }
                }
                if (!viaKnown) noteFailedClimb(r)
                if (viaKnown) r.discovered += "known leg ${fmt(party)} to ${fmt(target)} walked without a map look"
                else {
                    r.legsFailed += knownKey
                    val line = "known leg from ${fmt(party)} to ${fmt(target)} was interrupted: the live walk takes over"
                    MacroLog.i("discovery: $line"); r.discovered += line
                    fight(r)
                }
            }
            // a stored climb that failed is out of every plan from here: the next round plans without it (never the same leg again)
            if (!viaKnown && r.deadStairs.size > deadBefore) { before = null; return@repeat }
            if (viaKnown || AreaNav.walkLayout(ctx, live, target, onStep(r), tries = 8, tolerance = 0.005, verifyEnd = true)) {
                fight(r)
                MacroLog.i("discovery: reached the spot ${fmt(target)}")
                r.discovered += "reached ${fmt(target)}"
                // the street's end nearest the spot: the sparkle shows only once the party stands there
                val endDir = live.segs.filter { abs(it.y - target.y) < AreaNav.ROW_TOL && target.x >= it.x1 - 0.03 && target.x <= it.x2 + 0.03 }
                    .minByOrNull { minOf(abs(target.x - it.x1), abs(it.x2 - target.x)) }
                    ?.let { if (abs(target.x - it.x1) <= abs(it.x2 - target.x)) -1.0 else 1.0 } ?: 0.0
                var got = true
                var holoAnswer = ""
                if (tChest) { repeat(3) { openBubble(r, small = true) } } else if (holo) holoAnswer = tryHologram(r, target) else got = pickSparkle(r, ms, target, endDir)
                before = null
                // the book counts it (not the banner): a spot is done when the count rose or the pickup showed its banner
                val rose = if (ms.missionSparkles && !extraChests && (chests || !tChest)) missionCheck(r, pickedUp = got && !holo && !chests) else false
                if (holo && !rose) {
                    r.discovered += "lone icon at ${fmt(target)}: ${if ("damaged" in Ocr.norm(holoAnswer)) "damaged" else holoAnswer.take(60).ifBlank { "no answer read" }}"
                }
                if (holo && rose) {
                    MacroLog.i("hologram found: the icon at ${fmt(target)} was the working one (answer: ${holoAnswer.ifBlank { "none read" }}); mission book ${missionProgress(r)}")
                    r.discovered += "hologram found at ${fmt(target)}: ${holoAnswer.take(60).ifBlank { "no answer read" }} (add it to this map's lone_icons)"
                }
                if (got || rose || (tries.merge("${"%.2f".format(target.x)},${"%.2f".format(target.y)}", 1, Int::plus) ?: 0) >= 2) picked += target
                else MacroLog.i("discovery: the spot ${fmt(target)} gave nothing (book ${missionProgress(r)}): it stays listed for one more try")
                if (ms.missionSparkles && !extraChests && !mix && r.live != null) return
            } else {
                fight(r)
                // the walk stopped in front of a "!" (a weed or tree blockage asks to cut it with the Sabre: the profile's blocker
                // rule answers Yes): press it and walk on, at most BLOCKER_TAPS times a map (why: docs/knowledge-base/dungeons/toto-theater-world.md)
                if (blockerTaps < BLOCKER_TAPS && openBubble(r, small = true)) {
                    blockerTaps++
                    MacroLog.i("discovery: the walk to ${fmt(target)} stopped at a \"!\" and it was pressed (blockage $blockerTaps)")
                    r.discovered += "pressed a \"!\" that blocked the walk at ${fmt(party)} (add the blockage to this map's data)"
                    before = null
                    return@repeat
                }
                // the walk to this spot gave up twice: a statue hop instead of the same walk again (reported)
                val key = "${"%.2f".format(target.x)},${"%.2f".format(target.y)}"
                val fails = walkFails.merge(key, 1, Int::plus) ?: 0
                if (fails >= GIVE_UP_FAILS && statueHop(r, ms, live, party, target, force = true)) { walkFails.remove(key); before = null }
                else if (fails >= GIVE_UP_FAILS) {
                    // no statue shortens it and the party does not get there: the spot is left (the search goes on with the others), told in the outcome
                    picked += target
                    val line = "gave up the spot ${fmt(target)}: the walk from ${fmt(party)} did not move the party in $fails tries (a wall or a blockage the map does not show)"
                    MacroLog.i("discovery: $line")
                    r.discovered += line
                    before = null
                }
            }
        }
    }


    /** Walking a statue hop is worth it when it saves more than this much path (map widths, about 10 s of walking). */
    private const val HOP_SAVES = 0.3

    /** What clearing a blockage on a stored leg costs, in map widths (the tool prompt and the walk on). */
    private const val CLEAR_COST = 0.15

    /** "!" presses (blockages, chests) per map before a stalled walk stops pressing; walks that fail this often give the spot up. */
    private const val BLOCKER_TAPS = 12
    private const val GIVE_UP_FAILS = 3

    /** Walk length (map widths) an icon that worked before counts as shorter when the hologram icons are ordered: a tie-break only. */
    private const val WORKED_BONUS = 0.25

    /**
     * The party is at [party] and walks on to [target]: when another warp statue's entry (the dungeon data's `statues:`) reaches it with
     * a shorter walk (walk to the statue nearest the party, take the entry of the statue nearest the target), do that. True when a hop was
     * taken (the party then stands at the other statue: the caller looks again). Told in the log and the run outcome.
     */
    private fun statueHop(r: Run, ms: MapSpec, live: AreaNav.Layout, party: Point, target: Point, force: Boolean = false): Boolean {
        if (ms.statues.size < 2 || r.hops >= 6) return false
        val on = ms.statues.mapNotNull { st -> onLive(live, st.at)?.let { st to it } }
        if (on.size < 2) return false
        val direct = AreaNav.pathCost(live, party, target)
        var best: Triple<Pair<Statue, Point>, Pair<Statue, Point>, Double>? = null
        for (a in on) for (b in on) {
            if (a.first.name == b.first.name) continue
            val toA = AreaNav.pathCost(live, party, a.second)
            val c = toA + AreaNav.pathCost(live, b.second, target)
            // a forced hop (the walk to the target failed twice) needs a statue the party can reach
            if (force && toA >= 9.0) continue
            if (best == null || c < best.third) best = Triple(a, b, c)
        }
        val h = best ?: return false
        // (a forced hop is another way round the stalled walk: it need not be shorter than the walk that failed, only reachable)
        if (!force && h.third + HOP_SAVES >= direct) return false
        val ctx = r.ctx
        r.hops++
        if (force) MacroLog.i("statue hop: the walk to ${fmt(target)} failed twice, so a statue is tried")
        MacroLog.i("statue hop: the walk to ${fmt(target)} costs ${"%.2f".format(direct)}, by the ${h.first.first.name} statue and the ${h.second.first.name} entry ${"%.2f".format(h.third)}")
        r.discovered += "map ${r.map + 1}: statue hop ${h.first.first.name} to ${h.second.first.name} (walk ${"%.2f".format(direct)} against ${"%.2f".format(h.third)})"
        task(r, "Map ${r.map + 1}: walking to the ${h.first.first.name} statue to travel to the ${h.second.first.name} one")
        if (!AreaNav.walkLayout(ctx, live, h.first.second, onStep(r), tries = 8)) { fight(r); return true }
        fight(r)
        runSteps(r, ms, listOf("ask", "text ${h.second.first.name}", "settle"), last = false)
        return true
    }

    /** Longest one pass of the live hologram search may take before it gives up and says so. */
    private const val HOLO_SEARCH_MS = 240_000L

    /** Longest the live area map may take to walk to the exit before the run goes on and says so. */
    private const val EXIT_DISCOVERY_MS = 120_000L

    /** Discovery walk to a fixed point ([goal], the exit) over the live area map; true when the party got there. */
    private fun discoverTo(r: Run, goal: Point, what: String, fixed: AreaNav.Layout? = null, maxMs: Long = Long.MAX_VALUE): Boolean {
        val ctx = r.ctx
        val limit = if (maxMs == Long.MAX_VALUE) Long.MAX_VALUE else System.currentTimeMillis() + maxMs
        var before: Point? = null
        var stalls = 0
        MacroLog.i("discovery used: the $what is walked to on the live area map")
        r.discovered += "map ${r.map + 1}: $what by the live area map"
        repeat(12) {
            if (System.currentTimeMillis() > limit) { r.discovered += "gave up on the $what: the time limit of ${maxMs / 1000} s is over"; return false }
            val view = AreaNav.look(ctx, why = "discovery: walking to the exit on the live area map") { emptyList() }
            val party = view.party
            val usual = view.streets()?.let { l -> cutKnown(r, if (party != null) withParty(l, party) else l) }
            var live = usual
            if (usual != null && party != null) {
                val t0 = onLive(usual, goal)
                if (t0 != null && AreaNav.moves(usual, party, t0) == null) {
                    // stairs under icons can be missed: a looser reading, told in the report
                    val loose = view.streets(relaxed = true)?.let { l -> cutKnown(r, withParty(l, party)) }
                    val t1 = loose?.let { onLive(it, goal) }
                    if (loose != null && t1 != null && AreaNav.moves(loose, party, t1) != null) {
                        MacroLog.i("discovery: no route with the usual stairs; a looser reading of the stairs finds one")
                        r.discovered += "looser stair reading at ${fmt(party)}"
                        live = loose
                    } else {
                        val (hinted, added) = withHints(r, loose ?: usual, fixed)
                        val t2 = onLive(hinted, goal)
                        if (added.isNotEmpty() && t2 != null && AreaNav.moves(hinted, party, t2) != null) {
                            val what = added.joinToString { "x${"%.3f".format(it.x)} (${"%.3f".format(it.y1)}-${"%.3f".format(it.y2)})" }
                            MacroLog.i("discovery: no route in the live read; stairs of the earlier map data added: $what")
                            r.discovered += "stairs from the earlier map data added: $what"
                            live = hinted
                        }
                    }
                }
            }
            val target = live?.let { onLive(it, goal) }
            if (live == null || party == null || target == null) {
                MacroLog.i("discovery: the $what is not on the live map (streets ${live?.segs?.size}, party ${party?.let { fmt(it) }}, goal ${target?.let { fmt(it) }})")
                if (fight(r)) return@repeat
                if (live == null) MacroLog.i("discovery: the screen reads: ${ctx.readText().joinToString(" | ") { it.text }.take(160).ifBlank { "nothing" }}")
                if (++stalls >= 4) { r.discovered += "gave up on the $what: the map was not readable"; return false }
                return@repeat
            }
            val moves = AreaNav.moves(live, party, target)
            if (moves == null && stalls == 0) dumpLive(live)
            val line = "$what: party ${fmt(party)} → ${fmt(target)}: ${fmtMoves(moves)}"
            MacroLog.i("discovery: $line")
            if (abs(party.x - target.x) < 0.012 && abs(party.y - target.y) < AreaNav.ROW_TOL) { r.discovered += line; return true }
            if (same(before, party)) {
                dumpLive(live)
                if (stalled(r, party, moves, what)) { before = null; return@repeat }
                if (++stalls >= 2) { r.discovered += "gave up on the $what: the party does not move at ${fmt(party)}"; return false }
            }
            r.discovered += line
            before = party
            if (AreaNav.walkLayout(ctx, live, target, onStep(r), tries = 8)) return true
            fight(r)
        }
        return false
    }

    /** Walk to a sparkle read off the area map and pick it up (or, at the open portal's spot, take its trip). */
    private fun takeSparkleAt(r: Run, ms: MapSpec, at: Point) {
        if (at == r.portalAt && ms.portal != null) { takePortal(r, ms, ms.portal); return }
        task(r, "Map ${r.map + 1}: sparkle at (${"%.3f".format(at.x)}, ${"%.3f".format(at.y)})")
        val leg = plannedLeg(r, ms, at, "sparkle")
        if (leg != null) walkLeg(r, ms, leg, at) else searchWalk(r, ms.layout!!, at, "sparkle (party not seen on the map)")
        fight(r)
        val got = pickSparkle(r, ms, at)
        if (ms.missionSparkles) missionCheck(r, pickedUp = got)
    }

    /** "n/m" of the mission book as last read, or "not read". */
    private fun missionProgress(r: Run): String = if (r.missionN != null && r.missionNeeded != null) "mission ${r.missionN}/${r.missionNeeded}" else "mission count not read"

    /**
     * Reads the screen's text until two reads in a row are the same (a box types its words out, so a
     * first read is cut), up to [maxMs]. Decide on the text this returns, never on the first read.
     */
    private fun stableText(ctx: Context, maxMs: Long = 4500, gapS: Double = 0.5): String {
        val end = System.currentTimeMillis() + maxMs
        var prev = ""
        while (true) {
            val t = ctx.readText().joinToString(" ") { it.text }
            val n = Ocr.norm(t)
            if (n.isNotBlank() && n == prev) return t
            prev = n
            if (System.currentTimeMillis() >= end) return t
            ctx.wait(gapS)
        }
    }

    /** The item bar's x where the mission book was last found, kept between runs: tried first, so the bar is not tapped through item by item. */
    private var lastBookX: Double? = null

    /** The mission book's text: its kind line, and the count (done of needed, null when no "Total n/m" showed). */
    private class Book(val text: String, val kind: String, val done: Int?, val needed: Int?)

    /**
     * The item bar's items from the right, tapped in turn until the box shows "[Mission]" and "Total n/m"
     * (the book is the rightmost item, but a bar of another length moves it). The box is read until its text
     * stops typing, then closed. Null when no item showed a mission book.
     */
    private fun readBook(r: Run): Book? {
        val ctx = r.ctx
        val xs = (0 until 8).map { 0.684 - 0.052 * it }
        val order = (listOfNotNull(r.bookX ?: lastBookX) + xs).distinct()
        var partial: Book? = null
        // the item bar hides a few seconds after the last tap: a tap that opens nothing twice in a row means it is hidden, and the rest
        // of the bar is not tapped through (the caller reads the book again later)
        var blank = 0
        for (x in order) {
            ctx.tap(Point(x, 0.082)); ctx.wait(1.0)
            val text = stableText(ctx)
            val n = Ocr.norm(text)
            if (n.isBlank()) { if (++blank >= 2) { MacroLog.i("mission book: two taps on the item bar opened nothing (the bar is hidden): not tapping the rest"); break } } else blank = 0
            if ("mission" !in n) { ctx.tap(Point(0.5, 0.61)); ctx.wait(0.6); continue }
            val m = Regex("""total\D{0,3}(\d+)\s*/\s*(\d+)""", RegexOption.IGNORE_CASE).find(text)
            // the kind is read between "[Mission]" and "Total": the rest of the box may name rewards
            val from = n.indexOf("mission")
            val to = n.indexOf("total", from).let { if (it < 0) n.length else it }
            val book = Book(text, n.substring(from, to), m?.groupValues?.get(1)?.toIntOrNull(), m?.groupValues?.get(2)?.toIntOrNull())
            ctx.tap(Point(0.5, 0.61)); ctx.wait(0.8)
            if (m != null) {
                r.bookX = x; lastBookX = x
                MacroLog.i("mission book: ${text.take(160)}")
                return book
            }
            partial = book
        }
        partial?.let { MacroLog.i("mission book (no total read): ${it.text.take(160)}") }
        return partial
    }

    /**
     * After a medal, chest or hologram: the mission book is read again (it is the truth; the voice guide's
     * "Mission accomplished" banner shows only a few seconds and can be missed). True when its count rose.
     * Total reached: the rest of the spots are left out, the run goes to the exit.
     */
    private fun missionCheck(r: Run, pickedUp: Boolean = false): Boolean {
        val ctx = r.ctx
        // a medal's own banner showed and the count is still short of the total: counted here, the item bar is not tapped through
        // (the book is opened when the count reaches the total, or when no banner showed)
        if (pickedUp && r.mission == "medal") {
            val n = r.missionN; val need = r.missionNeeded
            if (n != null && need != null && n + 1 < need) {
                r.missionN = n + 1
                // the game's own "[Mission] ... Total n/m" box stays over the field and hides the menu button: tapped away, its count is the truth
                val until0 = System.currentTimeMillis() + 3000
                while (System.currentTimeMillis() < until0) {
                    val line = ctx.readText().joinToString(" | ") { it.text }
                    val low = line.lowercase()
                    if ("total" in low && "mission" in low) {
                        Regex("(\\d+)\\s*/\\s*(\\d+)").find(line.substringAfter("otal", line))?.let { m ->
                            val d = m.groupValues[1].toInt(); val t = m.groupValues[2].toInt()
                            if (t == need && d in 0..t) r.missionN = d
                        }
                        ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
                        MacroLog.i("mission: the game's mission box (${line.take(80)}) was tapped away")
                        break
                    }
                    ctx.wait(0.5)
                }
                MacroLog.i("mission: the pickup banner showed, counted ${r.missionN}/$need without opening the book")
                return true
            }
        }
        val before = r.missionN ?: 0
        // the banner, if it is still up, hides the item bar: a short look, then it is tapped away
        var banner = false
        val until = System.currentTimeMillis() + 1500
        while (System.currentTimeMillis() < until) {
            val all = ctx.readText().joinToString(" ") { Ocr.norm(it.text) }
            if ("accomplished" in all || "has been unlocked" in all) { banner = true; break }
            ctx.wait(0.4)
        }
        if (banner) { ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0) }
        val book = readBook(r)
        if (book?.done != null && book.needed != null) { r.missionN = book.done; r.missionNeeded = book.needed }
        // the voice guide's "Mission accomplished!" came up late, over the item bar tap: its talk is read in place of the book
        val talk = book != null && book.done == null && "accomplished" in Ocr.norm(book.text)
        val reached = (book?.done != null && book.needed != null && book.needed > 0 && book.done >= book.needed) || ((banner || talk) && book?.needed == null)
        if (reached) {
            MacroLog.i("mission accomplished (${missionProgress(r)}): the rest of the spots are left out")
            r.missionAccomplished = true
            r.live = mutableListOf()
        }
        return (r.missionN ?: 0) > before
    }

    /**
     * The mission book: its kind and count. Only the medal search, the hologram search and opening chests
     * are built; any other mission (Horrors, Mimics, a new one) stops the run at the start and names it.
     */
    private fun missionRead(r: Run) {
        val ctx = r.ctx
        val book = readBook(r)
        if (book == null) {
            ctx.stop("${r.spec.name}: the mission book was not found on the item bar (no box with \"[Mission]\" showed): do the mission by hand (the key is spent)")
            return
        }
        if (book.done != null && book.needed != null) { r.missionN = book.done; r.missionNeeded = book.needed }
        if (book.done != null && book.needed != null && book.needed > 0 && book.done >= book.needed) {
            r.missionDone = true
            MacroLog.i("mission book shows the total reached: no search on this map")
        }
        val k = book.kind
        when {
            "hologram" in k -> { MacroLog.i("mission is the hologram search: the lone \"!\" icons are visited one by one"); r.mission = "hologram" }
            "chest" in k -> { MacroLog.i("mission is opening chests: the sack icons of the area map are visited one by one"); r.mission = "chests" }
            "horror" in k -> { MacroLog.i("mission is the Horror hunt: the stored patrol spots are visited in order"); r.mission = "horror" }
            "enem" in k || "block" in k -> { MacroLog.i("mission is the enemy hunt: the stored field-enemy spots are visited in order"); r.mission = "enemy" }
            "mimic" in k -> { MacroLog.i("mission is the Mimic hunt: the stored triangle spots are visited in order"); r.mission = "mimic" }
            "medal" in k -> r.mission = "medal"
            else -> ctx.stop("${r.spec.name}: the mission is not the medal search, the hologram search or opening chests ('${book.text.take(120)}'): only those are built so far. " +
                "Do it by hand (the exit unlocks when it is done); the key is spent")
        }
    }

    /**
     * At a lone "!" icon of the area map: open its "!" and read the answer. "Damaged" is the usual one
     * (why: docs/knowledge-base/dungeons/toto-theater-world.md); any other answer is logged whole and
     * the mission check then tells whether it was the working hologram.
     */
    private fun tryHologram(r: Run, at: Point, nudge: Boolean = true): String {
        val ctx = r.ctx
        var bubble: Match? = null
        val look = System.currentTimeMillis() + 4000
        while (System.currentTimeMillis() < look && bubble == null) {
            ctx.refresh()
            bubble = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
            if (bubble == null) { if (Battle.inBattle(ctx) && fight(r)) continue; ctx.wait(0.2) }
        }
        // FALLBACK (reported in the run outcome): the exact walk to the icon (planned on the area map, within 0.005) ended with no "!" in sight:
        // short steps left and then right, a look after each
        // (why: docs/knowledge-base/dungeons/toto-theater-world.md, the phone run of 2026-12-07)
        if (bubble == null && nudge) {
            r.discovered += "fallback: no \"!\" at the icon at ${fmt(at)} after the exact walk: short steps left and right"
            var stepped = 0
            for (dir in listOf(-1.0, -1.0, 1.0, 1.0, 1.0, 1.0)) {
                MacroLog.i("hologram: no \"!\" at the icon at ${fmt(at)}: a short step ${if (dir < 0) "left" else "right"} and a look again")
                Stick.walk(ctx, dir, 300); ctx.wait(0.8)
                stepped++
                r.unsure = true
                val until = System.currentTimeMillis() + 1500
                while (System.currentTimeMillis() < until && bubble == null) { ctx.refresh(); bubble = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE); if (bubble == null) ctx.wait(0.2) }
                if (bubble != null) { r.discovered += "lone icon at ${fmt(at)}: its \"!\" showed after $stepped short step(s) from the walk's end"; break }
            }
        }
        if (bubble == null) { MacroLog.i("hologram: no \"!\" at the icon at ${fmt(at)}"); r.discovered += "lone icon at ${fmt(at)} with no \"!\" in reach"; return "" }
        ctx.tap(bubble)
        // the answer is a short banner at the top (or a question): read the top of the screen often and keep what shows
        val seen = LinkedHashSet<String>()
        var question = false
        val until = System.currentTimeMillis() + 3500
        while (System.currentTimeMillis() < until) {
            val t = ctx.readText(POPUP).joinToString(" ") { it.text }.trim()
            val n = Ocr.norm(t)
            if (t.isNotBlank() && !n.startsWith("menu")) seen += t
            if ("cut the" in n) { question = true; break }
            ctx.wait(0.15)
        }
        val all = seen.joinToString(" | ")
        val n = Ocr.norm(all)
        val known = r.spec.maps.getOrNull(r.map)?.loneIcons?.firstOrNull { abs(it.first - at.x) < 0.04 && abs(it.second - at.y) < 0.05 }?.third
        MacroLog.i("hologram: the icon at ${fmt(at)} (${known?.let { "earlier runs: $it" } ?: "not seen before"}) says: ${all.take(160).ifBlank { "(nothing read)" }}")
        if (question) {
            // a tree or weeds, not a machine: the item cuts them at no cost (why: the knowledge base page)
            r.discovered += "lone icon at ${fmt(at)}: a blockage (${all.take(50)}), cut"
            ctx.tap(Point(0.587, 0.549)); ctx.wait(1.5)
            return all
        }
        // the outcome line for this answer is written by the caller after the mission check (the book tells a working machine from a damaged one)
        ctx.tap(Point(0.5, 0.75)); ctx.wait(0.8)
        return all
    }


    /**
     * Pick up the sparkle at [at]. A mission's spot (medals) is chased by its star ([pickMissionSparkle]);
     * a ground sparkle shows only with the party on its spot ([sweepSparkle]).
     */
    private fun pickSparkle(r: Run, ms: MapSpec, at: Point, endDir: Double = 0.0): Boolean {
        if (ms.missionSparkles) return pickMissionSparkle(r, ms, at, endDir)
        r.sparklesTried++
        val lights = IntArray(1)
        var got = sweepSparkle(r, ms, at, lights)
        // on a map read by its bag icons the sparkle is known to be there: a miss is checked on the area map
        if (!got && ms.sparkleIcons && ms.layout != null) got = checkBag(r, ms, at, lights)
        if (!ms.sparkleIcons) {
            r.storedStops++
            if (got || lights[0] > 0) r.storedLit++ else if (r.sparkleOffSpot) r.storedUnconfirmed++
        }
        if (got) r.sparklesGot++ else {
            r.sparklesMissed += "map ${r.map + 1} at ${fmt(at)}"
            MacroLog.i("no sparkle picked up at ${fmt(at)}")
            // a stored stop can be empty by itself; a screenshot only where something was there to get
            if (ms.sparkleIcons || lights[0] > 0) "map ${r.map + 1}: the sparkle at ${fmt(at)} was not picked up".let { noteMissing(r, it); Trail.keepPicture(r.ctx, it) }
        }
        return got
    }

    /** Where on the screen the stars of the spot [at] show ([Twinkle.window]). */
    private fun byParty(ms: MapSpec, at: Point): ClosedFloatingPointRange<Double> {
        val l = ms.layout
        val seg = l?.let { Route.segOf(it, at) }
        return Twinkle.window(at.x, seg?.let { l.lo(it) }, seg?.let { l.hi(it) })
    }

    /**
     * The stars of a sparkle where the one under a party standing on its spot shows: the screen is watched for a few
     * frames (the stars come and go) and every one seen there is kept. Empty when none showed.
     */
    private fun twinkles(ctx: Context, window: ClosedFloatingPointRange<Double>): List<Point> {
        val seen = mutableListOf<Point>()
        for (frame in 0 until TWINKLE_FRAMES) {
            seen += twinkleStars(ctx, window)
            // nothing after half the frames: there is no sparkle here
            if (seen.isEmpty() && frame >= TWINKLE_FRAMES / 2) break
            ctx.wait(0.2)
        }
        return seen
    }

    /** The stars in the sparkle's part of the screen right now (a fresh capture), as fractions of the screen. */
    private fun twinkleStars(ctx: Context, window: ClosedFloatingPointRange<Double>): List<Point> {
        val bgr = ctx.colorMat() ?: return emptyList()
        val w = bgr.cols(); val h = bgr.rows()
        // read a little past the window, as the finder skips its own edges
        val xs = (window.start - TWINKLE_EDGE).coerceAtLeast(0.0)..(window.endInclusive + TWINKLE_EDGE).coerceAtMost(1.0)
        val x0 = (xs.start * w).toInt(); val x1 = (xs.endInclusive * w).toInt()
        val ys = TWINKLE_Y
        val y0 = (ys.start * h).toInt(); val y1 = (ys.endInclusive * h).toInt()
        val part = bgr.submat(y0, y1, x0, x1)
        val small = org.opencv.core.Mat()
        val scale = Twinkle.WIDTH.toDouble() / w
        org.opencv.imgproc.Imgproc.resize(part, small, org.opencv.core.Size((x1 - x0) * scale, (y1 - y0) * scale), 0.0, 0.0, org.opencv.imgproc.Imgproc.INTER_AREA)
        val pixels = ByteArray(small.cols() * small.rows() * 3)
        small.get(0, 0, pixels)
        val found = Twinkle.find(pixels, small.cols(), small.rows())
            .map { Point((x0 + it.x / scale) / w, (y0 + it.y / scale) / h) }
            .filter { it.x in window && it.y in STAR_Y }
        listOf(bgr, part, small).forEach { it.release() }
        return found
    }

    /**
     * No light by the party: one seen elsewhere on the ground is walked to, until it shows by the party. A light that
     * stays at the same screen x after a walk is left for the next one. With none left, one that stayed is given back to
     * be tapped where it is (the view does not follow the walk at a street's end), once a stop ([tapped]). Else the
     * party goes back to the sparkle's spot [at]. Returns the stars to tap, empty when none.
     */
    private fun walkToLight(r: Run, ms: MapSpec, at: Point, lights: IntArray, tapped: MutableList<Double>, until: Long): List<Point> {
        val ctx = r.ctx
        val scale = table(r, ms).scale
        var walked = false
        var last: Double? = null
        val still = mutableListOf<Double>()
        val window = byParty(ms, at)
        var stayed = emptyList<Point>()
        for (step in 0 until LIGHT_STEPS) {
            if (System.currentTimeMillis() > until) break
            val away = twinkles(ctx, WIDE_STAR_X).filter { it.x !in window }
            if (away.isNotEmpty()) {
                lights[0]++
                MacroLog.i("lights away from the party (party at ${r.pos?.let { fmt(it) } ?: "?"}): ${spots(away)}")
            }
            val seen = away.map { it.x }
            last?.let { x ->
                if (Twinkle.unmoved(x, seen)) {
                    still += x
                    if (!Twinkle.unmoved(x, tapped)) stayed = away.filter { abs(it.x - x) < LIGHT_STAYED }
                }
            }
            val x = Twinkle.nextLight(seen, still) ?: break
            last = x
            val d = (abs(x - 0.5) * SCREEN_MAP).coerceIn(LIGHT_MIN, LIGHT_MAX) * scale * (if (x < 0.5) -1 else 1)
            MacroLog.i("a sparkle light at screen x ${"%.3f".format(x)}: walking to it")
            stepBy(r, ms, d)
            walked = true
            val there = twinkles(ctx, window)
            if (there.isNotEmpty()) return there
        }
        if (stayed.isNotEmpty()) {
            MacroLog.i("a light that no walk moved: tapping it where it shows")
            tapped += stayed.map { it.x }
            return stayed
        }
        if (walked) r.pos?.let { stepBy(r, ms, at.x - it.x) }
        return emptyList()
    }

    /** The distinct places of [seen], for the log. */
    private fun spots(seen: List<Point>): String =
        seen.map { "(${"%.3f".format(it.x)}, ${"%.3f".format(it.y)})" }.distinct().take(8).joinToString()

    /**
     * A short walk of [d] map units (right positive) by held sticks, none shorter than [RELIABLE_HOLD_MS]: a shorter one
     * can leave the party where it was ([Twinkle.walkHolds]). Then the minimap says where the party ended up.
     * [noRoom]: no step back first, for another reason than the street's end.
     */
    private fun stepBy(r: Run, ms: MapSpec, d: Double, noRoom: Boolean = false) {
        val ctx = r.ctx
        val t = table(r, ms)
        val l = ms.layout
        val reliable = t.distance(RELIABLE_HOLD_MS.toDouble())
        val here = r.pos
        // no room behind the party for the step back: go past first, then come back
        val blocked = noRoom || l != null && here != null && abs(Route.walked(l, here, d < 0, reliable).x - here.x) < reliable * 0.8
        val holds = Twinkle.walkHolds(d, reliable, t.minWalk, blocked)
        for (h in holds) {
            val p = r.pos
            r.unsure = true
            if (l != null && p != null) r.pos = Route.hold(ctx, l, t, p, h > 0, t.holdMs(abs(h)).toLong()) { fight(r) }
            else ctx.hold(Stick.PRESS, Stick.end(if (h > 0) 1.0 else -1.0), t.holdMs(abs(h)).toLong()) { false }
            ctx.wait(0.4)
            fight(r)
        }
        if (holds.isEmpty() || l == null) return
        val at = Route.seen(ctx, l, listOfNotNull(r.pos), "after a walk at a sparkle") { null } ?: return
        Route.segOf(l, at)?.let { seg -> r.pos = l.snap(seg, at.x); r.planPos = r.pos; r.unsure = false; r.lastDir = 0.0 }
    }

    /** [stepBy] around a stop of the stored path: the next leg is still counted from the stop, from a fresh read of the party's spot. */
    private fun stepNear(r: Run, ms: MapSpec, d: Double, noRoom: Boolean = false) {
        val plan = r.planPos
        stepBy(r, ms, d, noRoom)
        r.planPos = plan
        r.unsure = r.pos != null
    }

    /**
     * Look for the stars at the spot and tap among them until the banner; with none, short steps to both sides of the
     * spot. Lights elsewhere on the screen are walked to. [lights] counts the looks that saw one. A stop gets
     * [SPARKLE_BUDGET_MS] of walking and looking at most.
     */
    private fun sweepSparkle(r: Run, ms: MapSpec, at: Point, lights: IntArray): Boolean {
        val ctx = r.ctx
        val until = System.currentTimeMillis() + SPARKLE_BUDGET_MS
        var pictured = false
        r.sparkleOffSpot = false
        val window = byParty(ms, at)
        val tapped = mutableListOf<Double>()
        for (off in SPARKLE_SWEEP) {
            if (off != 0.0) {
                if (System.currentTimeMillis() > until) { MacroLog.i("the sparkle at ${fmt(at)}: out of time for this stop"); break }
                val to = at.x + off * table(r, ms).scale
                stepBy(r, ms, to - (r.pos?.x ?: at.x))
            }
            // a trader's dungeon can draw a stop as a sack with a "!" instead: the one that shows is pressed
            if (r.spec.trader) {
                ctx.refresh()
                val b = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                if (b != null) {
                    MacroLog.i("a \"!\" at the sparkle's spot: pressed")
                    ctx.tap(b)
                    if (sparkleBanner(r, ms, at, 2000)) return true
                    lights[0]++
                    // words with no "Obtained" banner can stay up and block the walks
                    ctx.refresh()
                    if (ctx.find("field_menu_button") == null && !Battle.inBattle(ctx)) {
                        MacroLog.i("the \"!\" opened: ${ctx.readText().joinToString(" ") { it.text }.take(120)}: tapped away")
                        ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
                    }
                }
            }
            var seen = twinkles(ctx, window)
            if (seen.isEmpty() && !pictured) {
                pictured = true
                Trail.keepPicture(ctx, "map ${r.map + 1}: sparkle at ${fmt(at)}: nothing by the party on arrival")
                // a stored stop only: a dark one counts for the memory when the party is seen standing on it
                if (!ms.sparkleIcons) {
                    val here = AreaNav.partySpot(ctx, ms.layout, listOf(at), "nothing at the sparkle's spot: is the party on it?")
                    r.sparkleOffSpot = !onSparkleSpot(here, at)
                    if (r.sparkleOffSpot) MacroLog.i("the sparkle at ${fmt(at)}: the party is not seen on the spot (${here?.let { fmt(it) } ?: "not read"})")
                }
            }
            if (seen.isEmpty()) seen = walkToLight(r, ms, at, lights, tapped, until)
            if (seen.isEmpty()) { MacroLog.i("no sparkle light by the party"); continue }
            lights[0]++
            MacroLog.i("sparkle lights seen at ${spots(seen)}")
            for (p in Twinkle.taps(seen.map { Twinkle.Star(it.x, it.y) }, window, SPARKLE_TAP_Y)) {
                MacroLog.i("sparkle light: tap at (${"%.3f".format(p.x)}, ${"%.3f".format(p.y)})")
                ctx.tapExact(Point(p.x, p.y)); ctx.wait(0.3)
                r.unsure = true
                if (sparkleBanner(r, ms, at, 1200)) return true
            }
            MacroLog.i("tapped among the lights at the spot, no \"Obtained\" banner")
        }
        return false
    }

    /**
     * After a miss: the area map tells whether the bag icon is still there. Gone (with the party not covering it):
     * picked up after all. Still there with the party off the spot: walk the difference and look once more.
     */
    private fun checkBag(r: Run, ms: MapSpec, at: Point, lights: IntArray): Boolean {
        val ctx = r.ctx
        val view = AreaNav.look(ctx, why = "a sparkle gave nothing: is its bag icon still there, and where is the party") { f ->
            findBags(ctx, f, ms)
        }
        val party = view.party ?: return false
        val there = view.targets.any { abs(it.x - at.x) < 0.015 && abs(it.y + BAG_ABOVE - at.y) < 0.03 }
        val dx = at.x - party.x
        ms.layout?.let { l -> Route.segOf(l, party)?.let { seg -> r.pos = l.snap(seg, party.x); r.planPos = r.pos; r.unsure = false; r.lastDir = 0.0 } }
        if (!there && abs(dx) > 0.02) {
            MacroLog.i("the bag icon at ${fmt(at)} is gone: picked up")
            ctx.count("sparkles")
            return true
        }
        if (!there || abs(party.y - at.y) > 0.05 || abs(dx) <= SPARKLE_ON_SPOT) return false
        MacroLog.i("the party is ${"%.3f".format(dx)} from the sparkle's spot: walking the difference and looking again")
        stepBy(r, ms, dx)
        return sweepSparkle(r, ms, at, lights)
    }

    /** A banner line that says something was picked up: "Obtained ..." (OCR reads "Obtalned" at times) or "You picked up ...". */
    internal fun pickupBanner(text: String): Boolean =
        Ocr.norm(text).let { "obtain" in it || "obtalned" in it || "picked up" in it }

    /** Waits up to [waitMs] for that banner; when it shows, counts it, taps it away and takes the party to be on [at]. */
    private fun sparkleBanner(r: Run, ms: MapSpec, at: Point, waitMs: Long): Boolean {
        val ctx = r.ctx
        val until = System.currentTimeMillis() + waitMs
        while (System.currentTimeMillis() < until) {
            val read = ctx.readText(POPUP)
            if (read.any { pickupBanner(it.text) }) {
                MacroLog.i("sparkle: ${read.joinToString(" ") { it.text }.take(120)}")
                noteItems(r, read)
                ctx.count("sparkles")
                ctx.tap(Point(0.5, 0.75)); ctx.wait(0.5)
                if (!waitForField(ctx, 6)) { fight(r); return true }
                // the tap walked the party onto the sparkle: it stands at the sparkle's spot, so no area-map
                // look before the next leg
                ms.layout?.let { l -> Route.segOf(l, at)?.let { seg ->
                    r.pos = l.snap(seg, at.x); r.planPos = r.pos; r.unsure = false; r.lastDir = 0.0
                } }
                return true
            }
            ctx.wait(0.2)
        }
        return false
    }

    /** Tap a mission spot's sparkle by the party (it must stand close: ~0.01 on the area map) and read its banner. */
    private fun pickMissionSparkle(r: Run, ms: MapSpec, at: Point, endDir: Double): Boolean {
        val ctx = r.ctx
        // up to three taps: a tap that got no banner is tried again; from the 2nd try a sparkle right
        // by the party is first stepped away from, so the tap lands on it and not on the party
        var taps = 0
        // (3 s to see it, then 3 s more after a tap that got no banner)
        var end = System.currentTimeMillis() + 3000
        var approach = 0
        var lastNoBanner: Point? = null
        // every position tapped with no banner in this pick
        val noBanner = mutableListOf<Point>()
        // screen x of the sparkle before the last approach step: a step that moved it < 0.015 means the party stands at a street end
        var xBeforeStep: Double? = null
        var stuckAtEnd = false
        // the sparkle's row and the step's direction before the last approach step: a sparkle that vanishes right after it is under the party
        var vanishY: Double? = null
        var vanishX = 0.5
        var vanishDir = 0.0
        // approach steps taken with the star already within 0.2 of the reach point: at most 2 (a third would carry the party past it)
        var nearSteps = 0
        // where the star was last seen on the screen: the look-around goes first toward that side
        var lastStarX: Double? = null
        var oriented = false
        var vanishTried = false
        // none seen by the spot: the party (or the camera) can hide it, so steps and a look again. The icon sits at a
        // street's end and the sparkle shows only once the party stands at that end (up to ~1.5 s of walking past the
        // map marker). With the street's end known (endDir): six steps toward it (about 5 s: the sparkle can stand that
        // far past the spot the map shows), then back past the spot the other way
        // (why: docs/knowledge-base/dungeons/toto-theater-world.md)
        val looks = if (endDir != 0.0) mutableListOf(endDir, endDir, endDir, endDir, endDir, endDir, -endDir, -endDir, -endDir, -endDir, -endDir, -endDir, -endDir, -endDir)
            else mutableListOf(-1.0, 1.0, 1.0, 1.0)
        while (taps < 3) {
            if (System.currentTimeMillis() >= end) {
                // the look steps go on after a tap that got no banner (the tapped star can be scenery)
                if (looks.isEmpty()) break
                if (!oriented) {
                    oriented = true
                    val side = lastStarX?.let { it - SPARKLE_REACH_X }
                    if (side != null && abs(side) > 0.02 && looks.isNotEmpty() && side * looks[0] < 0) looks.replaceAll { -it }
                }
                val dir = looks.removeAt(0)
                MacroLog.i("no sparkle in sight: a ${if (abs(dir) < 1.0) "half " else ""}step ${if (dir < 0) "left" else "right"} and a look again")
                // the steps move the party off its followed spot: the next leg reads it on the map first
                r.unsure = true
                Stick.walk(ctx, if (dir < 0) -1.0 else 1.0, (SPARKLE_STAR_STEP_MS * abs(dir)).toLong()); ctx.wait(0.6)
                fight(r)
                end = System.currentTimeMillis() + 1500
                continue
            }
            // the read waits for the camera to settle; of several sparkles the one nearest the party's
            // centre is taken first, and after a tap with no banner the next one before any step
            // (a position that got no banner stays out of both reads: the same scenery star is not chased again)
            fun fresh(c: Point) = noBanner.none { abs(c.x - it.x) < 0.03 && abs(c.y - it.y) < 0.03 }
            val seenP = sparkleStarsSettled(ctx).filter { fresh(it) }.minByOrNull { abs(it.x - 0.55) }
                ?: sparkleStars(ctx).filter { fresh(it) }.minByOrNull { abs(it.x - 0.55) }
            val vanished = seenP == null && xBeforeStep != null && vanishY != null && !vanishTried
            val p = if (vanished) {
                // the sparkle vanished right after an approach step: it is under the party now. One tap at the star's last screen spot,
                // then (no banner) a half step back the other way and a look
                vanishTried = true
                MacroLog.i("sparkle vanished after a step toward it (under the party): a tap at its last spot (${"%.2f".format(vanishX)}, ${"%.2f".format(vanishY!!)}), then a half step back")
                looks.add(0, -0.5 * vanishDir)
                Point(vanishX, vanishY!!)
            } else seenP
            if (p == null) { ctx.wait(0.2); continue }
            if (!vanished) lastStarX = p.x
            if (!vanished) xBeforeStep?.let { x0 -> if (abs(p.x - x0) < 0.015) { stuckAtEnd = true; MacroLog.i("sparkle did not move after a step (party at a street end): tapped from here") } }
            xBeforeStep = null
            // the same spot again after a tap that got no banner: not a pickup, so no further taps here
            // (a sparkle still off to one side is walked up to first, below: the tap may have missed only for reach)
            val offSide = taps > 0 && approach < 12 && abs(p.x - 0.5) > 0.06
            if (!offSide && taps > 0 && lastNoBanner != null && abs(p.x - lastNoBanner.x) < 0.03 && abs(p.y - lastNoBanner.y) < 0.03) {
                MacroLog.i("sparkle at (${"%.2f".format(p.x)}, ${"%.2f".format(p.y)}) again after a tap with no banner: left alone")
                break
            }
            // a sparkle far from the party is walked up to first: a tap only picks it up when the party stands by it
            // (why: docs/knowledge-base/dungeons/toto-theater-world.md)
            // (reach: a tap picks the star up only within [SPARKLE_REACH] of screen x [SPARKLE_REACH_X]; measured 12-22: 0.548 picked, 0.48 / 0.647 / 0.654 missed)
            val near = abs(p.x - SPARKLE_REACH_X) < 0.2
            if (!stuckAtEnd && approach < 12 && (!near || nearSteps < 2) && (abs(p.x - SPARKLE_REACH_X) > SPARKLE_REACH || offSide)) {
                approach++
                if (near) nearSteps++
                // the step grows with the distance: 350 ms per 0.1 of screen, 120 to 800 ms
                // (400 ms at most once the star is within 0.2: a longer step carries the party past it)
                val stepFor = (abs(p.x - (if (offSide) 0.5 else SPARKLE_REACH_X)) / 0.1 * 350).toLong().coerceIn(120L, if (near) 400L else 800L)
                MacroLog.i("sparkle at (${"%.2f".format(p.x)}, ${"%.2f".format(p.y)}) out of reach (screen x ${"%.2f".format(SPARKLE_REACH_X)} +-${"%.2f".format(SPARKLE_REACH)}): a step toward it ($stepFor ms)")
                r.unsure = true
                xBeforeStep = p.x
                vanishX = p.x
                vanishY = p.y
                vanishDir = if (p.x > (if (offSide) 0.5 else SPARKLE_REACH_X)) 1.0 else -1.0
                Stick.walk(ctx, vanishDir, stepFor); ctx.wait(0.1)
                fight(r)
                end = maxOf(end, System.currentTimeMillis() + 2000)
                continue
            }
            end = System.currentTimeMillis() + 7000
            taps++
            MacroLog.i("sparkle in reach at screen x ${"%.2f".format(p.x)}, y ${"%.2f".format(p.y)}")
            ctx.tapExact(p); ctx.wait(0.5)
            r.unsure = true
            if (sparkleBanner(r, ms, at, 3000)) return true
            lastNoBanner = p
            noBanner += p
            MacroLog.i("tapped the sparkle, no \"Obtained\" banner: ${ctx.readText().joinToString(" | ") { it.text }.take(160)}")
            // a picture of the screen for working out why (the app's own storage, never shared)
            if (taps == 1) runCatching {
                ctx.colorMat()?.let { m ->
                    val f = java.io.File(ctx.debugDir, "no-sparkle-banner-map${r.map + 1}.png")
                    org.opencv.imgcodecs.Imgcodecs.imwrite(f.path, m); m.release()
                    MacroLog.i("saved ${f.name} in the app's debug folder")
                }
            }
            waitForField(ctx, 4)
        }
        if (taps == 0) MacroLog.i("no sparkle by (${"%.3f".format(at.x)}, ${"%.3f".format(at.y)})")
        return false
    }

    /**
     * The shared Horror step: [walk] to the spot, fight what comes (a Horror starts its battle when the party reaches it, or shows a "!" to press),
     * and say whether there was one. True when a battle was fought. Used by the path's Horror stops ([takeHorror]) and the Toto Horror hunt
     * ([huntTour]); only the decision which spot to visit differs.
     */
    private fun horrorStop(r: Run, walk: () -> Unit): Boolean {
        walk()
        var hit = fight(r)
        if (waitBubble(r, 1.5)) { hit = true; if (!fight(r)) openBubble(r, small = true) }
        return fight(r) || hit
    }

    /**
     * A boss stop of a dungeon with several bosses: walk to its stored spot, press the "!" there, say Yes to the
     * boss's question and fight it. No "!" and no boss battle there is reported with a screenshot, never searched for.
     */
    private fun takeBoss(r: Run, ms: MapSpec, leg: Route.Leg?, at: Point) {
        val ctx = r.ctx
        task(r, "Map ${r.map + 1}: boss ${r.bossesDone + 1}/${ms.bosses.size}")
        val before = r.bossesBeaten
        r.atBoss = true
        try {
            if (leg != null && r.pos != null) walkLeg(r, ms, leg, at)
            else searchWalk(r, ms.layout!!, at, "boss at ${fmt(at)} (no fixed path)")
            if (r.dry) {
                MacroLog.i(Parts.dryStop("boss", r.bossesDone + 1, ms.bosses.size, at.x, at.y, bubbleSeen(r, 3.0)))
                return
            }
            if (r.bossesBeaten == before) {
                r.pressingBoss = true
                if (waitBubble(r, 4.0) && r.bossesBeaten == before) {
                    // the boss can talk first
                    talkThrough(r)
                    bossGate(r); fight(r)
                }
            }
        } finally {
            r.atBoss = false; r.pressingBoss = false; r.bossNext = false
            r.bossesDone++
        }
        if (r.bossesBeaten == before) {
            val what = "map ${r.map + 1}: no boss fight at its spot ${fmt(at)}"
            Trail.missing(ctx, what, r.trailFields())
            r.searched += what
        }
    }

    /** A Horror stop on the path (option `hunt_horrors`): walk there and fight it; one that is not there is reported and skipped, no search. */
    private fun takeHorror(r: Run, ms: MapSpec, leg: Route.Leg, at: Point) {
        task(r, "Map ${r.map + 1}: ${leg.target}")
        if (r.dry) {
            walkLeg(r, ms, leg, at); fight(r)
            MacroLog.i(Parts.dryStop("Horror", r.legsDone + 1, ms.path?.size ?: 0, at.x, at.y, null)); return
        }
        if (horrorStop(r) { walkLeg(r, ms, leg, at) }) {
            r.horrorsFought++
            r.ctx.count("horrors")
            MacroLog.i("Horror at ${fmt(at)} fought")
        } else {
            val line = "map ${r.map + 1} ${fmt(at)}"
            MacroLog.i("Horror at ${fmt(at)} is not there: skipped")
            r.horrorsMissing += line
        }
    }

    /**
     * A fish stop: walk the path's leg there, find the fish and tap it once (one harpoon throw;
     * hit or miss, the fish is gone for the run, so a stop without one is fine). A fish more than
     * [FISH_REACH] from the party is walked toward first.
     */
    private fun takeFish(r: Run, ms: MapSpec, leg: Route.Leg, at: Point) {
        val ctx = r.ctx
        task(r, "Map ${r.map + 1}: ${leg.target}")
        walkLeg(r, ms, leg, at)
        fight(r)
        if (r.dry) { MacroLog.i(Parts.dryStop("fish", r.legsDone + 1, ms.path?.size ?: 0, at.x, at.y, fishShadow(ctx) != null)); return }
        var steps = 0
        var walked = false
        var battles = 0
        var end = System.currentTimeMillis() + 2500
        while (System.currentTimeMillis() < end) {
            val p = fishShadow(ctx)
            if (p == null) {
                // a battle that started as the party looked hides the fish: fight it, look again at the same spot
                if (battles < 3 && Battle.inBattle(ctx) && fight(r)) {
                    battles++
                    MacroLog.i("a battle came while looking for the fish: fought, looking again at the same spot")
                    end = System.currentTimeMillis() + 2500
                    continue
                }
                // not in view: the walk can stop short of the spot (a false "stood still"): walk there by the
                // area map once and look again
                if (System.currentTimeMillis() + 200 >= end && !walked && ms.layout != null) {
                    fishShadow(ctx, explain = true)
                    walked = true
                    MacroLog.i("no fish in view: walking to (${"%.3f".format(at.x)}, ${"%.3f".format(at.y)}) by the area map")
                    val there = searchWalk(r, ms.layout, at, "${leg.target} (none in view)")
                    // the walk ends on the spot by the map's own reads: no second look before the next leg
                    // unless a battle came after it
                    val fought = fight(r)
                    val seg = Route.segOf(ms.layout, at)
                    if (there && !fought && seg != null) {
                        r.pos = ms.layout.snap(seg, at.x); r.planPos = r.pos; r.unsure = false; r.lastDir = 0.0
                    } else r.unsure = true
                    end = System.currentTimeMillis() + 3000
                }
                ctx.wait(0.2); continue
            }
            // the throw itself doesn't move the party: only a step toward the fish makes its spot unsure
            if (abs(p.x - 0.5) > FISH_REACH && steps < 4) {
                r.unsure = true
                val dir = if (p.x < 0.5) -1.0 else 1.0
                MacroLog.i("fish at (${"%.2f".format(p.x)}, ${"%.2f".format(p.y)}): a step toward it")
                Stick.walk(ctx, dir, FISH_STEP_MS); ctx.wait(0.4)
                fight(r)
                steps++
                continue
            }
            MacroLog.i("fish at (${"%.2f".format(p.x)}, ${"%.2f".format(p.y)}): throwing")
            ctx.tapExact(p); ctx.wait(0.8)
            val until = System.currentTimeMillis() + 4000
            while (System.currentTimeMillis() < until) {
                val read = ctx.readText()
                val all = read.joinToString(" ") { Ocr.norm(it.text) }
                if ("dodged" in all || "harpoon" in all) {
                    MacroLog.i("fish: missed (${read.joinToString(" ") { it.text }.take(80)})")
                    r.ledger.why(r.map, "fish", at, "thrown at, it dodged")
                    ctx.count("fish_missed")
                    ctx.tap(Point(0.5, 0.65)); ctx.wait(0.5); fieldAfterFish(r)
                    return
                }
                // the catch's card: the fish's name over "Size ... cm"
                if ("size" in all && "cm" in all) {
                    MacroLog.i("fish: caught ${read.joinToString(" ") { it.text }.take(80)}")
                    ctx.count("fish")
                    r.ledger.take(r.map, "fish", at)
                    ctx.tap(Point(0.5, 0.5)); ctx.wait(0.8)
                    // one throw can show more than one card: close every card
                    for (extra in 1..3) {
                        var more = ctx.readText()
                        val look = System.currentTimeMillis() + 1500
                        while (!isFishCard(more) && System.currentTimeMillis() < look) { ctx.wait(0.3); more = ctx.readText() }
                        if (!isFishCard(more)) break
                        MacroLog.i("fish: another card ${more.joinToString(" ") { it.text }.take(80)}")
                        ctx.count("fish")
                        ctx.tap(Point(0.5, 0.5)); ctx.wait(0.8)
                    }
                    fieldAfterFish(r)
                    return
                }
                ctx.wait(0.3)
            }
            MacroLog.i("tapped the fish, nothing came: ${ctx.readText().joinToString(" | ") { it.text }.take(120)}")
            r.ledger.why(r.map, "fish", at, "the fish was tapped and nothing came")
            fieldAfterFish(r)
            return
        }
        fishShadow(ctx, explain = true)
        MacroLog.i("no fish by (${"%.3f".format(at.x)}, ${"%.3f".format(at.y)})")
        r.ledger.why(r.map, "fish", at, "no fish in view at its spot")
    }

    /**
     * Back to the field after a throw. A catch can be followed by lines of talk (an item levelling
     * up, see the knowledge base): when the field doesn't come back, tap them through, so the next
     * leg doesn't walk blind behind the text box.
     */
    private fun fieldAfterFish(r: Run) {
        if (waitForField(r.ctx, 4)) return
        if (talkThrough(r)) waitForField(r.ctx, 4)
    }

    /** A catch's card on screen: the fish's name over "Size ... cm". */
    private fun isFishCard(read: List<Ocr.Line>): Boolean {
        val all = read.joinToString(" ") { Ocr.norm(it.text) }
        return "size" in all && "cm" in all
    }

    /**
     * A bait jar stop: walk there and tap the jar's bubble (or a "!"); a full jar's catch ("You've
     * caught a total of N fish.", maybe a catch card first) is tapped through to the field. The macro
     * never sets or buys bait: anything that is not a plain collect (a bait list, a purchase) is
     * closed untouched.
     */
    private fun takeJar(r: Run, ms: MapSpec, leg: Route.Leg, at: Point) {
        val ctx = r.ctx
        task(r, "Map ${r.map + 1}: ${leg.target}")
        walkLeg(r, ms, leg, at)
        fight(r)
        if (r.dry) { MacroLog.i(Parts.dryStop("jar", r.legsDone + 1, ms.path?.size ?: 0, at.x, at.y, bubbleSeen(r, 3.0))); return }
        var b: Point? = null
        val end = System.currentTimeMillis() + 3000
        while (b == null && System.currentTimeMillis() < end) {
            ctx.refresh()
            b = (ctx.find(JAR_BUBBLE) ?: ctx.find(BUBBLE))?.center?.takeIf { abs(it.x - 0.5) < JAR_REACH }
            if (b == null) ctx.wait(0.2)
        }
        if (b == null) { MacroLog.i("${leg.target}: no jar bubble (no bait set, or not full yet)"); return }
        r.unsure = true
        ctx.tapExact(b)
        // the party walks to the jar and pulls it up (about 2 s), then the catch shows
        var caught = false
        val until = System.currentTimeMillis() + 12000
        while (System.currentTimeMillis() < until) {
            ctx.wait(1.0)
            val read = ctx.readText()
            val all = read.joinToString(" ") { Ocr.norm(it.text) }
            if (all.isNotBlank()) MacroLog.i("${leg.target}: ${read.joinToString(" | ") { it.text }.take(160)}")
            if (buyWords(r.ctx).any { it in all } || "bait" in all) {
                closeMenu(r)
                MacroLog.i("${leg.target}: not full (the game offered bait or a purchase): closed, nothing set or bought")
                return
            }
            // a question to collect first ("Collect ...?" Yes)
            if (listOf("collect", "gather", "retrieve").any { it in all }) {
                val yes = read.firstOrNull { Ocr.norm(it.text) in setOf("yes", "ok") }
                if (yes != null && !Price.refuses(all)) { ctx.tapExact(yes.center); continue }
            }
            if ("obtain" in all || "obtalned" in all || "caught" in all || ("size" in all && "cm" in all)) {
                if (!caught) { caught = true; ctx.count("jars") }
                noteItems(r, read)
                ctx.tap(Point(0.5, 0.75))
                continue
            }
            if (caught && waitForField(ctx, 1)) break
        }
        if (caught) { MacroLog.i("${leg.target}: emptied"); waitForField(ctx, 4); return }
        MacroLog.i("${leg.target}: nothing to take")
        closeMenu(r)
    }

    /** A collect option of the macro (sparkles, fish, jars): on unless the macro switches it off. */
    private fun collects(ctx: Context, name: String): Boolean =
        ctx.params[name]?.trim()?.lowercase()?.let { it in setOf("1", "true", "yes", "on", "y") } ?: true

    /** Close what a tap opened without choosing anything in it: its Close / Cancel / No / Back, else Android Back. */
    private fun closeMenu(r: Run) {
        val ctx = r.ctx
        repeat(3) {
            if (waitForField(ctx, 1)) return
            val lines = ctx.readText()
            val close = lines.firstOrNull { Ocr.norm(it.text) in setOf("close", "cancel", "no", "back") }
            if (close != null) ctx.tapExact(close.center) else ctx.back()
            ctx.wait(1.0)
            // Back on the field asks "Close the app?": No
            ctx.readText().takeIf { l -> l.any { "close the app" in Ocr.norm(it.text) } }
                ?.firstOrNull { Ocr.norm(it.text) == "no" }?.let { ctx.tapExact(it.center); ctx.wait(1.0) }
        }
    }

    /**
     * A fish over the water: an all-black fish-shaped blob (V <= 24; wider than tall, filling over
     * half its box, area 900-1530 in 1024-wide units) in the upper middle of the screen, with a
     * coloured ring around it (mean saturation 140+, or 70+ for a blob filling 0.53+ of its box). The best by area, or null.
     */
    private fun fishShadow(ctx: Context, explain: Boolean = false): Point? {
        val bgr = ctx.colorMat() ?: return null
        val hsv = org.opencv.core.Mat(); org.opencv.imgproc.Imgproc.cvtColor(bgr, hsv, org.opencv.imgproc.Imgproc.COLOR_BGR2HSV)
        val dark = org.opencv.core.Mat()
        org.opencv.core.Core.inRange(hsv, org.opencv.core.Scalar(0.0, 0.0, 0.0), org.opencv.core.Scalar(180.0, 255.0, 24.0), dark)
        val w = bgr.cols(); val h = bgr.rows(); val s = w / 1024.0
        val keep = org.opencv.core.Mat.zeros(h, w, org.opencv.core.CvType.CV_8U)
        keep.submat((h * 0.1).toInt(), (h * 0.6).toInt(), (w * 0.03).toInt(), (w * 0.86).toInt()).setTo(org.opencv.core.Scalar(255.0))
        org.opencv.core.Core.bitwise_and(dark, keep, dark)
        val sat = org.opencv.core.Mat(); org.opencv.core.Core.extractChannel(hsv, sat, 1)
        val labels = org.opencv.core.Mat(); val stats = org.opencv.core.Mat(); val cents = org.opencv.core.Mat()
        val n = org.opencv.imgproc.Imgproc.connectedComponentsWithStats(dark, labels, stats, cents)
        var best: Point? = null; var bestArea = 0.0
        // (explain: every dark blob of a fish's rough size, with why it was turned down, for tuning)
        val notes = mutableListOf<String>()
        for (k in 1 until n) {
            val area = stats.get(k, org.opencv.imgproc.Imgproc.CC_STAT_AREA)[0] / (s * s)
            val bw = stats.get(k, org.opencv.imgproc.Imgproc.CC_STAT_WIDTH)[0] / s
            val bh = stats.get(k, org.opencv.imgproc.Imgproc.CC_STAT_HEIGHT)[0] / s
            val cx = cents.get(k, 0)[0]; val cy = cents.get(k, 1)[0]
            fun note(why: String) {
                if (explain && area >= 300 && area <= 30000) notes += "(${"%.2f".format(cx / w)},${"%.2f".format(cy / h)} a${area.toInt()} ${bw.toInt()}x${bh.toInt()} " +
                    "fill ${"%.2f".format(area / (bw * bh))}: $why)"
            }
            if (area < 600 || area > 3000 || bw < 45 || bw > 160 || bh < 15 || bh > 70 || bw / bh < 1.5) { note("size"); continue }
            if (area / (bw * bh) < 0.48) { note("fill"); continue }
            if (cy < h * 0.2 || cy > h * 0.55) { note("height"); continue }
            val m = (14 * s).toInt()
            val bx = stats.get(k, org.opencv.imgproc.Imgproc.CC_STAT_LEFT)[0].toInt(); val by = stats.get(k, org.opencv.imgproc.Imgproc.CC_STAT_TOP)[0].toInt()
            val x0 = (bx - m).coerceAtLeast(0); val y0 = (by - m).coerceAtLeast(0)
            val x1 = (bx + (bw * s).toInt() + m).coerceAtMost(w); val y1 = (by + (bh * s).toInt() + m).coerceAtMost(h)
            val ring = org.opencv.core.Mat()
            val labSub = labels.submat(y0, y1, x0, x1); val satSub = sat.submat(y0, y1, x0, x1)
            org.opencv.core.Core.compare(labSub, org.opencv.core.Scalar(k.toDouble()), ring, org.opencv.core.Core.CMP_NE)
            val glow = org.opencv.core.Core.mean(satSub, ring).`val`[0]
            listOf(ring, labSub, satSub).forEach { it.release() }
            // a fish over the blue water has a weaker ring (84-85, 2026-11-24): taken there when its shape is
            // a full one (scenery fills under 0.4)
            if (glow < 140 && (glow < 70 || area / (bw * bh) < 0.53)) { note("glow ${glow.toInt()}"); continue }
            if (area <= bestArea) continue
            bestArea = area; best = Point(cx / w, cy / h)
        }
        if (explain && best == null) MacroLog.i("fish finder: ${if (notes.isEmpty()) "no dark blob of a fish's size" else notes.take(6).joinToString(" ")}")
        listOf(bgr, hsv, dark, keep, sat, labels, stats, cents).forEach { it.release() }
        return best
    }

    /**
     * Every star-icon sparkle in view, best score first. Settled: the screen is read again 0.3 s later and the result
     * is taken once two reads agree (at most 1.5 s), so a camera that is still sliding after a step is not read.
     */
    private fun sparkleStarsSettled(ctx: Context): List<Point> {
        var prev = sparkleStars(ctx)
        val until = System.currentTimeMillis() + 1500
        while (System.currentTimeMillis() < until) {
            ctx.wait(0.3)
            val cur = sparkleStars(ctx)
            val agree = cur.size == prev.size && cur.all { c -> prev.any { abs(it.x - c.x) < 0.01 && abs(it.y - c.y) < 0.01 } }
            if (agree) return cur
            prev = cur
        }
        return prev
    }

    /**
     * A sparkle's star: a small near-white green core (H 45-82, S 10-75, V 215+) inside a teal glow (H 74-102,
     * S 85+), on the ground band (y 0.53-0.58). Every core found, best size x glow first.
     */
    private fun sparkleStars(ctx: Context): List<Point> {
        val found = mutableListOf<Pair<Double, Point>>()
        val bgr = ctx.colorMat() ?: return emptyList()
        val hsv = org.opencv.core.Mat(); org.opencv.imgproc.Imgproc.cvtColor(bgr, hsv, org.opencv.imgproc.Imgproc.COLOR_BGR2HSV)
        val core = org.opencv.core.Mat(); val glow = org.opencv.core.Mat()
        org.opencv.core.Core.inRange(hsv, org.opencv.core.Scalar(45.0, 10.0, 215.0), org.opencv.core.Scalar(115.0, 75.0, 255.0), core)
        org.opencv.core.Core.inRange(hsv, org.opencv.core.Scalar(74.0, 85.0, 70.0), org.opencv.core.Scalar(125.0, 255.0, 200.0), glow)
        val w = bgr.cols(); val h = bgr.rows(); val s = w / 1024.0
        val labels = org.opencv.core.Mat(); val stats = org.opencv.core.Mat(); val cents = org.opencv.core.Mat()
        val n = org.opencv.imgproc.Imgproc.connectedComponentsWithStats(core, labels, stats, cents)
        for (k in 1 until n) {
            val area = stats.get(k, org.opencv.imgproc.Imgproc.CC_STAT_AREA)[0] / (s * s)
            val bw = stats.get(k, org.opencv.imgproc.Imgproc.CC_STAT_WIDTH)[0] / s
            val bh = stats.get(k, org.opencv.imgproc.Imgproc.CC_STAT_HEIGHT)[0] / s
            if (area < 8 || bw > 16 || bh > 16) continue
            val cx = cents.get(k, 0)[0]; val cy = cents.get(k, 1)[0]
            if (cx < w * 0.08 || cx > w * 0.9 || cy < h * 0.45 || cy > h * 0.68) continue
            val r = (10 * s).toInt().coerceAtLeast(3)
            val x0 = (cx - r).toInt().coerceAtLeast(0); val x1 = (cx + r).toInt().coerceAtMost(w)
            val y0 = (cy - r).toInt().coerceAtLeast(0); val y1 = (cy + r).toInt().coerceAtMost(h)
            val sub = glow.submat(y0, y1, x0, x1)
            val share = org.opencv.core.Core.countNonZero(sub).toDouble() / ((y1 - y0) * (x1 - x0)).coerceAtLeast(1)
            sub.release()
            if (share < 0.5) continue
            found += (area * share) to Point(cx / w, cy / h)
        }
        listOf(bgr, hsv, core, glow, labels, stats, cents).forEach { it.release() }
        return found.sortedByDescending { it.first }.map { it.second }
    }

    /**
     * Follow one leg of the map's path. Each hold aims at the spot the plan puts it at, from
     * where the party really is (a battle can cut a hold short), so the stored ms are what's
     * held when nothing gets in the way. A flick that seems to have done nothing (the screen
     * barely changed) is checked on the area map; when the party isn't where the plan has it,
     * the rest of the leg is walked the old way (looking at the area map).
     */
    private fun walkLeg(r: Run, ms: MapSpec, leg: Route.Leg, goal: Point) {
        val from = r.pos
        val before = r.searched.size + r.discovered.size
        Trail.event(r.ctx, "leg", "map" to r.map + 1, "target" to leg.target.toString(), "from" to from?.let { listOf(it.x, it.y) }, "goal" to listOf(goal.x, goal.y), "steps" to leg.steps.joinToString(", "))
        FieldCheck.clear(r.ctx, "before a walk")
        r.ctx.timed("walk") { walkLegInner(r, ms, leg, goal) }
        Trail.event(r.ctx, "leg_end", "map" to r.map + 1, "target" to leg.target.toString(), "pos" to r.pos?.let { listOf(it.x, it.y) })
        // the recorded steps got there without a search: the fixed path for this leg worked
        if (r.searched.size + r.discovered.size == before) Trail.fixed(r.ctx, "map ${r.map + 1}: ${leg.target}")
    }

    /** Whether [p] is still the spot last read off a map: nothing has walked the party since. */
    private fun measured(r: Run, p: Point?) = p != null && r.readAt?.let { it.x == p.x && it.y == p.y } == true

    private fun source(r: Run, p: Point?) = if (measured(r, p)) "read" else "followed"

    /** A stair taken off its stored x: only a spot read off a map is a value to store. */
    private fun noteStairs(st: Route.Step, x: Double, stored: Double, read: Boolean) = MacroLog.i(
        "stairs $st taken at ${if (read) "x" else "followed x"}≈${"%.3f".format(x)} (data ${"%.3f".format(stored)}): " +
            if (read) "read off the map: fix the link in the dungeon data" else "worked out from hold times, not measured: no value to store")

    private fun walkLegInner(r: Run, ms: MapSpec, leg: Route.Leg, goal: Point) {
        val ctx = r.ctx
        val l = ms.layout!!
        var t = table(r, ms)
        // the steps' times are read with the scale they were planned with, whatever the run walks by
        var planned = scaled(ctx, leg.planScale ?: ms.walkScale)
        var p = r.pos!!
        var plan = r.planPos ?: p
        var steps = leg.steps
        MacroLog.i("path to ${leg.target}: ${leg.steps.joinToString(", ")}")
        fun offPath(why: String) {
            MacroLog.i("$why: walking to ${leg.target} by the area map instead")
            searchWalk(r, l, goal, "${leg.target} ($why)")
            r.pos = Point(goal.x, Route.segOf(l, goal)?.y ?: goal.y)
            r.planPos = r.pos
        }
        // the fixed steps start at another spot: read this one once and plan the steps from it
        r.offPlan?.let { why ->
            r.offPlan = null
            val at = readSpot(r, l, p, "$why: the party's spot before the walk to ${leg.target}")
            val anew = at?.let { Route.plan(l, t, it, goal, leg.target) }
            if (at == null || anew == null) { offPath(why); return }
            MacroLog.i("$why: steps planned from ${fmt(at)}: ${anew.steps.joinToString(", ")}")
            p = at; plan = at; steps = anew.steps; planned = t; r.pos = at; r.unsure = false; Route.disturbed = false
        }
        /**
         * Read where the party is on the area map (once, after a battle or a chest search) and
         * follow from there. False if it isn't on the street the plan has it on.
         */
        fun resync(why: String, target: Double? = null): Boolean {
            fun read() = Route.seen(ctx, l, listOf(p, plan), why) { AreaNav.look(ctx, why = why) { emptyList() }.candidates.filter { Route.segOf(l, it) != null }
                .minByOrNull { abs(it.x - p.x) + 2 * abs(it.y - p.y) } }
            // no party marker on the first look: a battle that is starting hides it (fight it first, then read
            // again), or the map is still opening after a battle (look once more)
            val seen = read() ?: run {
                if (fight(r)) { MacroLog.i("$why: no party marker on the map, a battle was starting: fought it, reading the map again") }
                else { MacroLog.i("$why: no party marker on the map: looking once more"); ctx.wait(0.5) }
                read()
            }
            Route.disturbed = false; r.unsure = false; r.foughtSinceRead = false
            if (seen == null) { MacroLog.i("$why: no party marker on the map; keeping (${"%.3f".format(p.x)}, ${"%.3f".format(p.y)})"); return true }
            val seg = Route.segOf(l, seen)!!
            MacroLog.i("$why: the map shows (${"%.3f".format(seen.x)}, ${"%.3f".format(seen.y)}), followed (${"%.3f".format(p.x)}, ${"%.3f".format(p.y)})")
            var x = seen.x.coerceIn(l.lo(seg), l.hi(seg))
            // the party only walks forward: a read a little past the target (a stale or wobbly marker)
            // is taken as being there, so the walk doesn't turn back; only clearly past it (>0.01) turns
            val to = target ?: plan.x
            if (r.lastDir != 0.0 && l.sameRoad(seg, Route.segOf(l, plan)) && (x - to) * r.lastDir > 0 && abs(x - to) <= 0.01) x = to
            p = l.snap(seg, x)
            if (x == seen.x.coerceIn(l.lo(seg), l.hi(seg))) r.readAt = p
            return l.sameRoad(seg, Route.segOf(l, plan))
        }
        /** Hold toward [x] on this street (into the wall when [x] is the street's end). */
        fun walkTo(x: Double) {
            val s = Route.segOf(l, p)
            val toEnd = s != null && (abs(x - l.lo(s)) < 1e-6 || abs(x - l.hi(s)) < 1e-6)
            // (more than one hold only on a map that is measuring its walk scale)
            for (hold in 1..SCALE_HOLDS) {
                val learn = scaleLearn(r, ms)
                // the measuring needs a start read off a map, not a followed one
                if (learn != null && !measured(r, p)) minimapSpot(ctx, l, listOf(p))?.let {
                    if (l.sameRoad(Route.segOf(l, it), Route.segOf(l, p))) { p = it; r.readAt = it; r.foughtSinceRead = false }
                }
                var d = x - p.x
                if (toEnd && abs(d) >= t.minWalk) d += if (d > 0) t.wallMargin else -t.wallMargin
                if (abs(d) < t.minWalk) return
                r.lastDir = if (d > 0) 1.0 else -1.0
                Route.stuck = null
                val from = p
                val fromRead = measured(r, from)
                var fought = false
                p = Route.hold(ctx, l, t, p, d > 0, t.holdMs(abs(d)).toLong()) { fight(r).also { if (it) fought = true } }
                if (MiniMap.compare) try {
                    val m = MiniMap.locate(ctx, l, listOf(p))
                    MacroLog.i("minimap after the hold: ${m?.let { "x ${"%.3f".format(it.at.x)} (followed ${"%.3f".format(p.x)}, off by ${"%.3f".format(it.at.x - p.x)})" } ?: "no clear read"}")
                } catch (e: Exception) { MacroLog.i("minimap: ${e.message}") }
                // a battle the hold didn't see (it came anyway): where the party stopped is unknown, read it and walk the rest
                repeat(6) {
                    if (!Route.unseen) return@repeat
                    Route.unseen = false
                    fought = true
                    if (!resync("a battle came during the hold", x)) return
                    val rest = x - p.x
                    if (abs(rest) < t.minWalk) return
                    p = Route.hold(ctx, l, t, p, rest > 0, t.holdMs(abs(rest) + if (toEnd) t.wallMargin else 0.0).toLong()) { fight(r) }
                }
                if (learn == null || !fromRead || fought || Route.readAtEnd || Route.stuck != null) return
                p = measureScale(r, ms, learn, l, from, p) ?: return
                t = table(r, ms)
                if (abs(x - p.x) < SCALE_REST) return
            }
        }
        val reliable = t.distance(RELIABLE_HOLD_MS.toDouble())
        /** [walkTo] for a short way that a plain hold did not move the party: a step back first (or past [x], with no room behind). */
        fun stepTo(x: Double) {
            val d = x - p.x
            val blocked = abs(Route.walked(l, p, d < 0, reliable).x - p.x) < reliable * 0.8
            val holds = Twinkle.walkHolds(d, reliable, t.minWalk, blocked)
            if (holds.size > 1) walkTo(Route.walked(l, p, holds[0] > 0, abs(holds[0])).x)
            walkTo(x)
        }
        /**
         * Takes item stairs from [plan] to [next]: a flick, and when the party does not move, the "!" there (only a question
         * about opening it is answered Yes) and a flick again, then the same a little to either side.
         */
        fun openShortcut(up: Boolean, next: Point): Boolean {
            fun took(): Boolean {
                val before = ctx.refresh().gray.clone()
                AreaNav.flickSettled(ctx, up)
                val after = ctx.refresh().gray.clone()
                val change = Route.change(before, after)
                before.release(); after.release()
                if (!fight(r) && change >= t.flickChange) return true
                val seen = AreaNav.look(ctx, why = "after a shortcut's flick: did it take the stairs") { emptyList() }.candidates
                    .filter { Route.segOf(l, it) != null }.minByOrNull { abs(it.x - next.x) + 2 * abs(it.y - next.y) }
                return seen != null && abs(seen.y - next.y) < AreaNav.ROW_TOL
            }
            for (nudge in listOf(0.0, -0.006, 0.006)) {
                val at = plan.x + nudge
                if (abs(p.x - at) >= t.minWalk) walkTo(at)
                fight(r)
                if (took()) return true
                val words = pressForWords(r) ?: continue
                if (opensShortcut(words)) tapText(r, "Yes", exact = true, tries = 2)
                closeBox(r, AreaNav.spends(words))
                fight(r)
                if (took()) return true
            }
            return false
        }
        Route.disturbed = false
        // a leg to a sparkle with no stairs on the way needs no exact spot: the sparkle is found on screen,
        // and its pickup puts the party on its spot. The unsure spot is read later only if the sparkle
        // doesn't show (saves an area-map look)
        val roughOk = leg.sparkle != null && steps.none { it is Route.Step.Flick || it is Route.Step.Warp }
        if (r.unsure && roughOk) MacroLog.i("path to ${leg.target}: no stairs, no map look for the spot")
        if (r.unsure && !roughOk && !resync("before the leg (the spot is unsure)")) { r.pos = p; offPath("not on the street the path expects"); return }
        for (st in steps) {
            if (!l.sameRoad(Route.segOf(l, p), Route.segOf(l, plan))) { r.pos = p; offPath("not on the street the path expects"); return }
            when (st) {
                is Route.Step.Hold -> {
                    plan = Route.walked(l, plan, st.right, planned.distance(st.ms.toDouble()))
                    walkTo(plan.x)
                    Route.stuck?.let { at ->
                        // the stored street goes on where the game's doesn't: cut it there and plan from the map
                        Route.stuck = null
                        r.walls += Triple(at.y, at.x, if (st.right) 1.0 else -1.0)
                        val line = "map ${r.map + 1}: the street ends at ${fmt(at)}, the stored one goes on: check the dungeon data"
                        MacroLog.i(line); r.discovered += line
                        Trail.missing(ctx, line, r.trailFields())
                        r.pos = at
                        offPath("the street is shut")
                        return
                    }
                }
                is Route.Step.Warp -> {
                    val told = "map ${r.map + 1}: moved by a \"!\" pair (not checked on the phone)"
                    if (ms.unchecked && told !in r.searched) r.searched += told
                    AreaNav.takeWarp(ctx)
                    if (fight(r)) Route.disturbed = true
                    p = st.to; plan = st.to
                    // where the party came out is read: a "!" that did nothing leaves it on the other street
                    if (!resync("after a \"!\" pair")) { r.pos = p; offPath("the \"!\" pair did not lead where it is drawn"); return }
                }
                is Route.Step.Flick -> {
                    // stairs that need an item: opened first; one that stays shut ends the shortcuts for the run
                    val over = Route.climbed(l, plan, st.up)
                    if (over != null && ms.itemLinks.any { Route.isLink(it, plan, over) }) {
                        if (r.shutLinks.isNotEmpty() || !openShortcut(st.up, over)) {
                            shutShortcuts(r, ms, plan)
                            r.pos = p; offPath("the shortcut's stairs are shut"); return
                        }
                        plan = over
                        p = Point(p.x, over.y)
                        r.pos = p
                        continue
                    }
                    // stairs that already failed on this map are not tried again while there is another way to the goal
                    if (r.deadStairs.any { abs(it.first - plan.x) < 0.012 && abs(it.second - plan.y) < AreaNav.ROW_TOL } && AreaNav.moves(cutKnown(r, l), p, goal) != null) {
                        r.pos = p; offPath("those stairs failed before"); return
                    }
                    // a battle since the last read (on this walk or at a stop before it): read the real spot once, stairs need it
                    val fought = Route.disturbed || r.foughtSinceRead
                    if (fought && !resync("before the stairs after a battle")) { r.pos = p; offPath("not on the street the path expects"); return }
                    // no battle: still check the spot on the minimap (no area map, it's cheap); stairs need ±0.006. On a map
                    // with a measured scale the followed spot is better than a small difference (the minimap errs too)
                    val minimapOff = if (ms.scaleMeasured) MINIMAP_OFF_MEASURED else MINIMAP_OFF
                    if (!fought && !MiniMap.compare) try {
                        MiniMap.locate(ctx, l, listOf(p))?.let { m ->
                            if (l.sameRoad(Route.segOf(l, m.at), Route.segOf(l, plan)) && abs(m.at.x - p.x) >= minimapOff) {
                                MacroLog.i("before the stairs: the minimap shows x ${"%.3f".format(m.at.x)}, followed ${"%.3f".format(p.x)}")
                                p = m.at
                                r.readAt = p
                            }
                        }
                    } catch (e: Exception) { MacroLog.i("minimap: ${e.message}") }
                    val next = Route.climbed(l, plan, st.up) ?: run { r.pos = p; offPath("the path has no stairs ${if (st.up) "up" else "down"} here"); return }
                    var took = false
                    // the stairs can be a little off in the data: from the 2nd try, flick a little either side.
                    // A try where the party stopped off its target (more than STAIRS_OFF_TARGET away) used no offset:
                    // it aims at the same spot again (up to STAIRS_TRIES tries in all)
                    val offsets = listOf(0.0, -0.006, 0.006, -0.012, 0.012)
                    var offsetIdx = 0
                    // a short walk to the stairs that a later read shows did not move the party: the next ones step back first
                    var stepBack = false
                    var shortFrom: Double? = null
                    fun noteRead(x: Double) {
                        if (!stepBack && shortFrom?.let { abs(x - it) < t.minWalk } == true) {
                            stepBack = true
                            MacroLog.i("the short walk to the stairs did not move the party: stepping back first from now on")
                        }
                    }
                    for (attempt in 1..STAIRS_TRIES) {
                        val stairsPart = ctx.timings.begin(if (attempt == 1) "stairs" else "stairs again")
                        try {
                            // stairs only take the party standing on them
                            val at = plan.x + offsets[offsetIdx]
                            var offTarget = false
                            shortFrom = p.x.takeIf { measured(r, p) && abs(it - at) >= t.minWalk && abs(it - at) < reliable }
                            if (abs(p.x - at) >= t.minWalk) { if (stepBack) stepTo(at) else walkTo(at) }
                            offTarget = abs(p.x - at) > STAIRS_OFF_TARGET
                            // a battle on the walk to the stairs: read where it left the party and walk on to them
                            // before flicking (a flick from the wrong spot is a wasted try). A hold's last moment often
                            // starts one: stand still a moment, fight it first, then flick from the real spot
                            for (again in 1..4) {
                                ctx.wait(0.2) // standing still on the stairs before the flick (the hold already stood 0.4 s)
                                if (fight(r)) Route.disturbed = true
                                if (!Route.disturbed) break
                                if (!resync("on the way to the stairs after a battle", at)) { r.pos = p; offPath("not on the street the path expects"); return }
                                if (abs(p.x - at) >= t.minWalk) walkTo(at)
                                offTarget = abs(p.x - at) > STAIRS_OFF_TARGET
                            }
                            val usedIdx = offsetIdx
                            if (offTarget) MacroLog.i("stairs ${st} (try $attempt): the party stopped at x≈${"%.3f".format(p.x)}, off the aimed ${"%.3f".format(at)}: the offset ${offsets[offsetIdx]} counts as not used")
                            offsetIdx = nextOffset(offsetIdx, offsets.size, used = !offTarget)
                            val fromRead = measured(r, p)
                            val flickAt = System.currentTimeMillis()
                            val before = ctx.refresh().gray.clone()
                            AreaNav.flickSettled(ctx, st.up)
                            val settledMs = System.currentTimeMillis() - flickAt
                            val after = ctx.refresh().gray.clone()
                            val change = Route.change(before, after)
                            before.release(); after.release()
                            val battle = fight(r)
                            // a battle that came at the flick says nothing about the spot: the next flick is from the same one
                            if (battle) offsetIdx = usedIdx
                            MacroLog.i("flick ${st} (try $attempt) at ${Battle.clock(flickAt)}: settled in ${settledMs}ms, screen change ${"%.1f".format(change)}${if (battle) " (a battle came)" else ""}")
                            if (!battle && change >= t.flickChange) {
                                took = true
                                if (attempt > 1) noteStairs(st, p.x, plan.x, fromRead)
                                break
                            }
                            // the view hardly moved: a missed flick. The minimap tells when the party did change row, or how far from the stairs it
                            // stands; with neither, the area map is read below, never a flick to the side from a spot only followed by hold times
                            // (where the camera lags, a still view proves nothing)
                            if (!battle && change < t.flickChange && attempt <= 2 && !Route.cameraLags) {
                                val mini = if (MiniMap.compare) null else
                                    try { MiniMap.locate(ctx, l, listOf(next, Point(p.x, plan.y))) } catch (e: Exception) { MacroLog.i("minimap: ${e.message}"); null }
                                if (mini != null && abs(mini.at.y - next.y) < AreaNav.ROW_TOL) { took = true; break }
                                // the minimap shows the party short of or past the stairs: walk back to them, no side offset
                                // (a scrolling map's minimap is where a missed flick has read wrong: not used there)
                                val off = mini?.takeIf { AreaNav.align == null }?.let { Route.stairsMiss(l, plan, at, it.at, STAIRS_OFF_TARGET) }
                                if (off != null) {
                                    MacroLog.i("flick ${st} (try $attempt) did not move the view: the minimap shows x ${"%.3f".format(off.x)}, walking to the stairs ${"%.3f".format(at)}")
                                    noteRead(off.x)
                                    p = off; r.readAt = off; offsetIdx = usedIdx
                                    Route.unseen = false
                                    continue
                                }
                                MacroLog.i("flick ${st} (try $attempt) did not move the view: reading the map before flicking again")
                            }
                            // check on the map: on the far end of the stairs, or still at their foot?
                            fun flickSpot() = AreaNav.look(ctx, why = "after the flick ${st}: did it take the stairs") { emptyList() }.candidates.filter { Route.segOf(l, it) != null }
                                .minByOrNull { minOf(abs(it.x - next.x) + 2 * abs(it.y - next.y), abs(it.x - plan.x) + 2 * abs(it.y - plan.y)) }
                            // on a scrolling map only the area map decides a flick: a missed one is where the minimap has read wrong
                            val seen = if (AreaNav.align != null && !MiniMap.compare) flickSpot()
                                else Route.seen(ctx, l, listOf(next, Point(p.x, plan.y)), "after the flick ${st}") { flickSpot() }
                            Route.disturbed = false
                            if (seen != null && abs(seen.y - next.y) < AreaNav.ROW_TOL) {
                                took = true
                                // (the read at the far end of the stairs is where they are)
                                if (attempt > 1) noteStairs(st, seen.x, plan.x, read = true)
                                break
                            }
                            // a marker on neither row of these stairs is a misread (a stray icon), not the party's spot
                            // (why: docs/knowledge-base/dungeons/underworld.md): flick again from here, a little to the side
                            if (seen != null && attempt <= 2 && abs(seen.y - plan.y) >= AreaNav.ROW_TOL && abs(seen.y - next.y) >= AreaNav.ROW_TOL) {
                                MacroLog.i("after the flick ${st}: the map's marker at (${"%.3f".format(seen.x)}, ${"%.3f".format(seen.y)}) is on neither row of the stairs: not trusted, flicking again from here")
                                Route.unseen = false
                                continue
                            }
                            if (seen != null && l.sameRoad(Route.segOf(l, seen), Route.segOf(l, plan))) {
                                // still at the stairs (a battle came first, or the flick missed them): flick again from here
                                // a read well off the flicked-at spot explains the miss: the same offset again
                                if (Route.stairsMiss(l, plan, at, seen, STAIRS_OFF_TARGET) != null) offsetIdx = usedIdx
                                MacroLog.i("still at the stairs (map shows x=${"%.3f".format(seen.x)}, stairs ${"%.3f".format(plan.x)}): again, ${if (offsetIdx == usedIdx) "at the same spot" else "a little to the side"}")
                                noteRead(seen.x)
                                p = Point(seen.x, plan.y)
                                r.readAt = p
                                Route.unseen = false
                                continue
                            }
                            r.pos = seen?.let { l.snap(Route.segOf(l, it)!!, it.x) } ?: p
                            offPath("the flick ${st} didn't take the stairs (map shows ${seen ?: "no marker"})")
                            return
                        } finally { ctx.timings.end(stairsPart) }
                    }
                    if (!took) { r.pos = p; noteDeadStairs(r, plan.x, p.y); offPath("the flick ${st} didn't take the stairs in $STAIRS_TRIES tries"); return }
                    plan = next
                    // the party comes off the stairs where it went on (the data can be a little off)
                    p = Point(p.x, next.y)
                }
            }
            r.pos = p
        }
        // a battle on the last walk of the leg: read the real spot and finish the walk. Not for a
        // chest: its "!" shows when the followed spot is right (the usual case), and takeChest
        // reads the map only when it doesn't (saves a look at the area map, ~3 s, per battle)
        for (again in 1..4) {
            if (!Route.disturbed || leg.chest != null) break
            if (Route.readAtEnd) {
                // the last hold stood still and read the spot on the map after the battle: no second look
                Route.disturbed = false; r.unsure = false
                if (!l.sameRoad(Route.segOf(l, p), Route.segOf(l, plan)) || abs(p.x - plan.x) < t.minWalk) break
                walkTo(plan.x)
                continue
            }
            if (!resync("at the end of the leg after a battle") || abs(p.x - plan.x) < t.minWalk) break
            walkTo(plan.x)
        }
        // a sparkle stop the followed spot is off: one short walk onto it
        if (leg.sparkle != null && l.sameRoad(Route.segOf(l, p), Route.segOf(l, plan)) && abs(p.x - plan.x) > CLOSING_OFF) walkTo(plan.x)
        r.pos = p
        r.planPos = plan
    }

    /**
     * Watch for the "!" for up to [seconds] and open it. Logs the best bubble score seen when it
     * doesn't show (how close the template came).
     */
    private fun waitBubble(r: Run, seconds: Double, press: Boolean = true): Boolean {
        val end0 = System.currentTimeMillis() + (seconds * 1000).toLong()
        var best = 0.0
        var frames = 0
        var fights = 0
        var end = end0
        while (System.currentTimeMillis() < end) {
            if (press) { if (openBubble(r)) return true }
            else if (r.ctx.refresh().let { r.ctx.find(BUBBLE) ?: r.ctx.find(BUBBLE_CORE) } != null) return true
            // a battle that starts as the party stops hides the "!": fight it and look again at the same spot
            if (fights < 3 && Battle.inBattle(r.ctx) && fight(r)) {
                fights++
                MacroLog.i("a battle came while watching for the \"!\": fought, looking again at the same spot")
                end = System.currentTimeMillis() + (seconds * 1000).toLong()
                continue
            }
            frames++
            best = maxOf(best, r.ctx.vision.library.templates[BUBBLE]?.lastScore ?: 0.0)
            Thread.sleep(200)
        }
        MacroLog.i("no \"!\" in ${seconds}s ($frames frames, best bubble score ${"%.2f".format(best)})")
        return false
    }

    /**
     * A walk stopped with no battle: a "!" in front may block the street. The generic hook
     * ([BlockedWalk], rules in game.yaml `blockers:`) taps it and answers the questions the profile lists
     * (weeds, poison mist, ...). True if the way is clear: a question was answered, or the "!" was a chest's
     * and it opened (noted in [Run.walkOpened] at [at], where the party stands, so its stop counts it).
     * Any other "!" is read and left.
     */
    private fun blockedWalk(r: Run, at: Point): Boolean {
        val ctx = r.ctx
        val res = BlockedWalk.clear(ctx)
        if (res.cleared) { r.unblocked += res.rule; return true }
        if (!res.sawBubble) return false
        // a chest's "Obtained ..." banner can come after the hook's one read: watch for it a while
        fun obtainedIn(lines: List<Ocr.Line>) = lines.any { "obtained" in Ocr.norm(it.text) }
        var banner = ctx.readText(POPUP)
        val until = System.currentTimeMillis() + 2500
        while (!obtainedIn(banner) && "obtained" !in res.text && System.currentTimeMillis() < until) {
            ctx.wait(0.2)
            ctx.refresh()
            if (Battle.inBattle(ctx)) break
            banner = ctx.readText(POPUP)
        }
        MacroLog.i("a \"!\" where the walk stopped: ${banner.joinToString(" ") { it.text }.ifBlank { res.text }.take(80)}")
        if (!obtainedIn(banner) && "obtained" !in res.text) return false
        noteItems(r, banner)
        r.obtainedBanners++
        ctx.tap(Point(0.5, 0.75)); ctx.wait(0.5); waitForField(ctx, 6)
        if (countsChestsAsFound(r)) { ctx.count("chests"); r.ledger.take(r.map, "chest", null) } else r.walkOpened += at
        if (r.aimChest?.let { abs(it.x - at.x) <= WALK_CHEST_X && abs(it.y - at.y) < AreaNav.ROW_TOL } == true) Route.stopHere = true
        return true
    }

    /** A map with no chest stops to count a chest at (no layout, or walked by fixed `steps`): counted where it is opened. Chosen layouts have chest stops. */
    private fun countsChestsAsFound(r: Run): Boolean =
        r.spec.layouts.isEmpty() && r.spec.maps.getOrNull(r.map).let { it?.layout == null || it.steps != null }

    /** True once if the walk already opened the chest at [chest] (its "!" is gone then). */
    private fun openedOnWalk(r: Run, chest: Point): Boolean {
        val hit = r.walkOpened.firstOrNull { abs(it.x - chest.x) <= WALK_CHEST_X && abs(it.y - chest.y) < AreaNav.ROW_TOL } ?: return false
        r.walkOpened.remove(hit)
        MacroLog.i("the chest at (${"%.3f".format(chest.x)}, ${"%.3f".format(chest.y)}) was already opened where the walk stopped")
        return true
    }

    /** The chest at [chest] is open: the walk there opened it, or its "!" shows within [seconds] and is tapped. */
    private fun chestOpened(r: Run, chest: Point, seconds: Double): Boolean {
        if (openedOnWalk(r, chest)) return true
        return waitBubble(r, seconds)
    }

    /** Waits up to 3 s for a "!" to show on the field, without tapping it. */
    private fun seesBubble(r: Run): Boolean {
        val end = System.currentTimeMillis() + 3000
        while (System.currentTimeMillis() < end) {
            r.ctx.refresh()
            if (r.ctx.find(BUBBLE) != null || r.ctx.find(BUBBLE_CORE) != null || r.ctx.find(BUBBLE_SMALL) != null) return true
            r.ctx.wait(0.2)
        }
        return false
    }

    /** Whether what a chest's "!" opened says what it held: something obtained or got, or a Mimic. */
    internal fun chestAnswered(text: String): Boolean = Ocr.norm(text).let { "obtained" in it || "you got" in it || "mimic" in it }

    /** Tap a "!" bubble on screen and clear what it opens (a chest's "Obtained ..."). True if there was one. */
    private fun openBubble(r: Run, small: Boolean = false): Boolean {
        val ctx = r.ctx
        ctx.refresh()
        val b = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE) ?: (if (small) ctx.find(BUBBLE_SMALL) else null) ?: return false
        val tapAt = System.currentTimeMillis()
        if (r.pressingBoss) r.bossNext = true
        ctx.tap(b); ctx.wait(0.5)
        // the chest's banner comes ~1-2 s after the tap: read just the top of the screen (quicker) every
        // 0.2 s until it shows, for up to ~3.5 s; anything else (a question, a door) gets a full read
        var read = emptyList<Ocr.Line>()
        var found = false
        var last = ""
        var reads = 0
        var readMs = 0L
        val until = System.currentTimeMillis() + 3500
        while (System.currentTimeMillis() < until) {
            val readAt = System.currentTimeMillis()
            read = ctx.readText(POPUP)
            reads++
            readMs += System.currentTimeMillis() - readAt
            val all = read.joinToString(" ") { Ocr.norm(it.text) }
            if ("obtained" in all || "proceed" in all || "major trial" in all) { found = true; break }
            // the same other text twice (e.g. a place's name over a door): it's not a chest's banner
            if (all.isNotBlank() && all == last) break
            last = all
            ctx.refresh()
            if (Battle.inBattle(ctx)) break
            ctx.wait(0.2)
        }
        if (!found) read = ctx.readText()
        val text = read.joinToString(" ") { it.text }
        MacroLog.i("\"!\": ${text.take(120)} (tapped ${Battle.clock(tapAt)}, read +${System.currentTimeMillis() - tapAt}ms, $reads banner reads taking ${readMs}ms)")
        noteItems(r, read)
        if (Ocr.norm(text).contains("obtained")) r.obtainedBanners++
        if (Ocr.norm(text).contains("obtained") && countsChestsAsFound(r)) { ctx.count("chests"); r.ledger.take(r.map, "chest", null) }
        if (r.aimChest != null && !chestAnswered(text)) r.quietTap = true
        // a chest's banner is no boss question: no full-screen read for one (it cost ~1.4 s on every chest)
        val chest = "obtained" in Ocr.norm(text) && "proceed" !in Ocr.norm(text) && "major trial" !in Ocr.norm(text)
        if (!chest && bossGate(r)) { fight(r); return true }
        // a chest's "Obtained ...": close it and go on as soon as the field is back (a battle check
        // on the banner itself waits ~5 s for a battle that isn't coming)
        if ("obtained" in Ocr.norm(text)) {
            ctx.tap(Point(0.5, 0.75)); ctx.wait(0.5)
            if (!waitForField(ctx, 6)) fight(r)
            MacroLog.i("chest popup closed, field back +${System.currentTimeMillis() - tapAt}ms")
            return true
        }
        if (fight(r)) return true // the boss (or a guard) behind it
        if (r.leaving && answerPortal(r, read)) return true
        if (AreaNav.answerCutPrompt(ctx, read)) { r.unblocked += "blockage (cut)"; waitForField(ctx, 6); return true }
        // a blockage's question (weeds, ...): the profile's blocker rule answers it, as the walk's own hook does
        val rule = BlockedWalk.match(Game.of(ctx).blockers, text) { o -> ctx.params[o]?.trim()?.lowercase() in setOf("1", "true", "yes", "on", "y") }
        if (rule != null && BlockedWalk.buying(Game.of(ctx), text) == null && !AreaNav.spends(text) && !Price.refuses(text)) {
            val button = read.firstOrNull { Ocr.norm(it.text) == Ocr.norm(rule.button) }
            if (button != null) {
                ctx.tapExact(button.center)
                MacroLog.i("\"!\": \"${rule.phrase}\" -> ${rule.button}")
                ctx.wait(2.5)
                waitForField(ctx, 6)
                return true
            }
        }
        if (r.spec.declineBoxes && declineBox(r)) return true
        ctx.tap(Point(0.5, 0.75)); ctx.wait(1.2)
        waitForField(ctx, 6)
        return true
    }

    /** A Yes/No (or Yes/Cancel) box no rule knows: answered No, logged whole and told in the run outcome. False when no such box shows. */
    private fun declineBox(r: Run): Boolean {
        val ctx = r.ctx
        val lines = ctx.readText()
        if (lines.none { Ocr.norm(it.text) == "yes" }) return false
        val no = lines.firstOrNull { Ocr.norm(it.text) in setOf("no", "cancel") } ?: return false
        val text = lines.joinToString(" ") { it.text }
        ctx.tapExact(no.center)
        MacroLog.i("\"!\": an unknown question, answered ${no.text}: $text")
        r.searched += "map ${r.map + 1}: a box asked '${text.take(100)}': answered No"
        ctx.wait(1.0)
        waitForField(ctx, 6)
        return true
    }

    /**
     * Fixed steps to [goal] from the party's followed spot, for a map with no path of its own (its
     * stops are read on arrival): null when the spot isn't known, so the walk goes by the area map.
     */
    /**
     * The open portal's trip ([MapSpec.portal]): walk to its spot, tap the door sign, on its map
     * tap the "!" and tap through, then the door sign back. The report names the outcome.
     */
    private fun takePortal(r: Run, ms: MapSpec, p: Portal) {
        val ctx = r.ctx
        task(r, "Map ${r.map + 1}: ${p.what} (portal open)")
        val leg = plannedLeg(r, ms, p.at, "portal")
        if (leg != null) walkLeg(r, ms, leg, p.at) else searchWalk(r, ms.layout!!, p.at, "${p.what} portal (party not seen on the map)")
        fight(r)
        fun sign(seconds: Double): Match? {
            val until = System.currentTimeMillis() + (seconds * 1000).toLong()
            while (System.currentTimeMillis() < until) {
                ctx.refresh()
                ARROWS.mapNotNull { ctx.find(it) }.minByOrNull { abs(it.center.x - 0.5) }?.let { return it }
                ctx.wait(0.25)
            }
            return null
        }
        // the sign shows once the party stands at the portal: up onto it if it isn't there yet
        var door = sign(2.5)
        if (door == null) { AreaNav.flick(ctx, up = true); ctx.wait(1.0); fight(r); door = sign(2.0) }
        if (door == null) {
            r.trips += "${p.what}: portal open but its sign wasn't found"
            MacroLog.i("${p.what}: no door sign at the portal"); r.unsure = true; return
        }
        MacroLog.i("${p.what}: taking the portal at (${"%.2f".format(door.center.x)}, ${"%.2f".format(door.center.y)})")
        ctx.tap(door); ctx.wait(2.0)
        answerExitQuestion(r)
        if (!waitForField(ctx, 15)) { fight(r); waitForField(ctx, 10) }
        ctx.wait(1.0)
        // the "!" on the trip's map, right by the arrival
        var bubble: Match? = null
        val until = System.currentTimeMillis() + 4000
        while (bubble == null && System.currentTimeMillis() < until) { ctx.refresh(); bubble = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE); if (bubble == null) ctx.wait(0.3) }
        if (bubble != null) {
            ctx.tap(bubble); ctx.wait(2.0)
            talkThrough(r)
            waitForField(ctx, 10)
            r.trips += "${p.what}: taken"
            ctx.count("portal_trips")
            MacroLog.i("${p.what}: taken")
        } else {
            r.trips += "${p.what}: portal taken but no \"!\" on its map"
            MacroLog.i("${p.what}: no \"!\" on the portal's map")
        }
        // back: the door sign by the party
        ctx.wait(1.0)
        val back = sign(4.0)
        if (back == null) { r.trips += "${p.what}: no way back found"; MacroLog.i("${p.what}: no door sign back"); r.moved = true; return }
        ctx.tap(back); ctx.wait(2.0)
        answerExitQuestion(r)
        waitForField(ctx, 15); ctx.wait(1.0)
        // back at the portal: the walk goes on from its spot
        r.pos = p.at; r.planPos = p.at; r.unsure = false
    }

    private fun plannedLeg(r: Run, ms: MapSpec, goal: Point, target: String): Route.Leg? {
        val l = ms.layout ?: return null
        val from = r.pos ?: return null
        return Route.plan(usable(r, l, from, goal), table(r, ms), from, goal, target)
    }


    /**
     * Presses the "!" [b] and returns its words once they stop typing. A notice box with its own button (no item obtained) can come first
     * (docs/knowledge-base/dungeons/toto-theater-world.md): it is closed ([FieldCheck]) and the same "!" is pressed once more.
     */
    private fun pressBubble(r: Run, b: Match, maxMs: Long = 3000, gapS: Double = 0.4): String {
        val ctx = r.ctx
        ctx.tap(b); ctx.wait(0.8)
        val text = stableText(ctx, maxMs = maxMs, gapS = gapS)
        if ("obtained" in Ocr.norm(text) || !FieldCheck.clear(ctx, "\"!\"", deep = true, messages = false)) return text
        MacroLog.i("\"!\": a box came first (${text.take(80)}): closed, pressing the \"!\" again")
        ctx.wait(1.5)
        ctx.tap(b); ctx.wait(0.8)
        return stableText(ctx, maxMs = maxMs, gapS = gapS)
    }

    /**
     * A Souvenir Sam's "!" was pressed and said [first]: tap through its lines, noting the items. True when it wanted a Souvenir Pass
     * (it gives nothing without one), told in the run outcome.
     */
    private fun takeSam(r: Run, first: String): Boolean {
        val ctx = r.ctx
        var all = first
        var noPass = false
        var closed = false
        for (k in 0 until 6) {
            ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
            // the field's menu button is back = the box is closed (the field's own words are not more of the box)
            ctx.refresh()
            if (ctx.find("field_menu_button") != null) { closed = true; break }
            val l = ctx.readText()
            val t = l.joinToString(" ") { it.text }
            noteItems(r, l)
            all += " | $t"
            if ("have a" in Ocr.norm(t) && "pass" in Ocr.norm(t)) { noPass = true; break }
            if (t.isBlank()) break
        }
        if (!closed) { ctx.tap(Point(0.5, 0.85)); ctx.wait(0.8) }
        if (noPass) {
            MacroLog.i("sams: no Souvenir Pass: the Sams give nothing")
            r.sams += "no Souvenir Pass: a Sam gave nothing"
            return true
        }
        r.sams += all.take(120)
        return false
    }

    /** The three bubble templates' best scores of the last look, for the log. */
    private fun bubbleScores(ctx: Context): String {
        val t = ctx.vision.library.templates
        return "%.2f/%.2f/%.2f/%.2f".format(t[BUBBLE]?.lastScore ?: 0.0, t[BUBBLE_CORE]?.lastScore ?: 0.0, t[BUBBLE_LAB]?.lastScore ?: 0.0, t[BUBBLE_SAM]?.lastScore ?: 0.0)
    }

    /**
     * The first "!" of this frame that is not [skip]'s (the mission swap guide stays in view and scores best, so it would hide a Sam's "!"):
     * a skipped "!" is blanked out of a copy of the frame and the search runs again, up to 4 times.
     */
    private fun findLabBubble(r: Run, skip: SkippedBubble?, nearX: Double? = null): Match? {
        val ctx = r.ctx
        val frame = ctx.frame ?: return null
        var gray = frame.gray
        var copy: org.opencv.core.Mat? = null
        var seenSkipped = false
        // with [nearX]: every "!" in view is collected and the one nearest that screen x wins (the door beside the swap guide)
        val all = ArrayList<Match>()
        try {
            for (n in 0 until 5) {
                val f = if (gray === frame.gray) frame else Frame(gray)
                val b = ctx.vision.find(f, BUBBLE) ?: ctx.vision.find(f, BUBBLE_CORE) ?: ctx.vision.find(f, BUBBLE_LAB) ?: ctx.vision.find(f, BUBBLE_SAM)
                if (b == null) break
                if (skip == null || !skip.isNear(b.center)) {
                    if (nearX == null) return b
                    all += b
                } else { skip.follow(b.center); seenSkipped = true }
                val box = SkippedBubble.maskBox(b.region.x, b.region.y, b.region.w, b.region.h, gray.cols(), gray.rows())
                val c = copy ?: frame.gray.clone().also { copy = it; gray = it }
                c.submat(box[1], box[3], box[0], box[2]).setTo(org.opencv.core.Scalar(128.0))
            }
        } finally { copy?.release() }
        if (!seenSkipped) skip?.gone()
        return all.minByOrNull { abs(it.center.x - (nearX ?: 0.0)) }
    }

    /** Looks for a Lab "!" for up to [ms], a fresh frame every 0.2 s (the first look also waits for the camera to settle). */
    private fun lookSam(r: Run, ms: Long, skip: SkippedBubble? = null, nearX: Double? = null): Match? {
        val until = System.currentTimeMillis() + ms
        var best = 0.0
        while (true) {
            r.ctx.refresh()
            val b = findLabBubble(r, skip, nearX)
            if (b != null) return b
            val t = r.ctx.vision.library.templates
            best = maxOf(best, t[BUBBLE]?.lastScore ?: 0.0, t[BUBBLE_CORE]?.lastScore ?: 0.0, t[BUBBLE_LAB]?.lastScore ?: 0.0, t[BUBBLE_SAM]?.lastScore ?: 0.0)
            if (System.currentTimeMillis() >= until) {
                // a score just under the threshold (0.82 to 0.85): the screen is saved as a "missing" screenshot, for a template capture
                if (best in 0.82..0.8499 && r.nearMissSaved < 6) {
                    r.nearMissSaved++
                    noteMissing(r, "map ${r.map + 1}: a \"!\" in the Lab was seen only as a near miss (best score ${"%.2f".format(best)})")
                }
                return null
            }
            r.ctx.wait(0.2)
        }
    }

    /**
     * A hold of the stick the way the phone connector's walk tool holds it (a drag of 0.06 of the width), so holds measured with that tool
     * walk the same distance here: [hop]'s longer drag walks about 1.13 times as far (Lab, 2026-12-21).
     */
    // the Toto Lab's holds were measured with the shorter slide of the connector's old walk tool (0.06 from (0.5, 0.55)),
    // so this one keeps it; the reason: docs/knowledge-base/dungeons/toto-theater-world.md
    private fun stickHold(r: Run, dir: Double, ms: Long) { r.ctx.drag(Point(0.5, 0.55), Point(0.5 + 0.06 * dir, 0.55), ms); r.ctx.wait(0.3) }

    /** One hop of the party along a street: [dir] -1 west, +1 east, for [ms] milliseconds. */
    private fun hop(r: Run, dir: Double, ms: Long) { Stick.walk(r.ctx, dir, ms); r.ctx.wait(0.3) }

    /**
     * The Lab's search walk (layout: docs/knowledge-base/dungeons/toto-theater-world.md): from the stair walk west in short hops
     * pressing each "!" by its words: a Sam gives its item, the swap pedestal's box is cancelled; the exit door after the 4th Sam: Yes.
     * Used only when the stored stops ([labSamTour]) are missing or find no Sam.
     */
    private fun labSams(r: Run) {
        val ctx = r.ctx
        MacroLog.i("lab: from the stair west, pressing each \"!\" (4 Sams), then the exit door")
        var sams = 0
        var idle = 0
        var locked = 0
        var pedestal = 0
        // -1 west, +1 east: east from the door to the Sams, west again to the door once all 4 were pressed
        var dir = -1.0
        var doorBacks = 0
        // short hops while Sams are left: a Sam's "!" shows only when the party is near, and the 12-07 run walked past two of them
        var hopMs = 400L
        // the mission swap guide's "!" stays in view: pressed once, then skipped (as in [labSamTour])
        val skipped = SkippedBubble()
        walk@ for (i in 0 until 90) {
            fight(r)
            if (r.leftDungeon) return
            ctx.refresh()
            val b = findLabBubble(r, skipped)
            // each hop without a "!" is logged with the template's best score, to find where the fourth Sam's "!" shows
            if (b == null) MacroLog.i("lab: hop $i, $sams Sam(s) so far, no \"!\" seen (best bubble scores ${bubbleScores(ctx)})")
            if (b == null) {
                // east of the door with Sams left: after 14 hops without a "!" the walk gives up and returns to the door
                if (dir > 0 && idle >= 14) { dir = -1.0; idle = 0; doorBacks = 3; MacroLog.i("lab: no more \"!\" east of the door: back to the door with $sams of 4 Sams"); continue@walk }
                if (++idle > 36) { MacroLog.i("lab: no \"!\" for 36 hops: the walk is over"); break@walk }
                hop(r, dir, hopMs)
                continue@walk
            }
            val text = pressBubble(r, b)
            val norm = Ocr.norm(text)
            idle = 0
            MacroLog.i("lab: \"!\" says: ${text.take(140)}")
            when {
                "return to the spacetime rift" in norm || "leave the dungeon" in norm -> {
                    if ("leave the dungeon" !in norm) { ctx.tap(Point(0.5, 0.15)); ctx.wait(1.0) }
                    // the door's "!" at the start, or before the 4th Sam (one Sam is free, the other 3 need the Pass): No, then east to the Sams
                    if (sams < 4 && (dir > 0 || doorBacks < 3) && tapText(r, "No", exact = true, tries = 3) != null) {
                        if (dir < 0) {
                            doorBacks++; dir = 1.0; idle = 0
                            MacroLog.i("lab: the exit door came back after only $sams of 4 Souvenir Sams: said No, walking back east to the missing ones")
                            r.discovered += "map ${r.map + 1}: the exit door was reached after $sams of 4 Souvenir Sams: went back east for the rest"
                        } else MacroLog.i("lab: the exit door's \"!\" at the start: said No, walking east to the Sams")
                        hop(r, dir, hopMs)
                        continue@walk
                    }
                    if (tapText(r, "Yes", exact = true, tries = 3) != null) { r.leftDungeon = true; MacroLog.i("lab: the dungeon is left after $sams Sam(s)"); break@walk }
                }
                // the locked door's own words: the mission is not done
                "clear the mission" in norm || "unlock it" in norm || "path leading to the exit" in norm -> {
                    ctx.tap(Point(0.5, 0.85)); ctx.wait(0.8)
                    if (++locked >= 2) {
                        val book = readBook(r)
                        if (book?.done != null && book.needed != null) { r.missionN = book.done; r.missionNeeded = book.needed }
                        r.discovered += "the exit door is locked: ${missionProgress(r)}"
                        ctx.stop("${r.spec.name}: the exit door is locked (\"Clear the mission to unlock it\"), ${missionProgress(r)}. Finish the mission by hand (the key is spent)")
                    }
                }
                "swap missions" in norm || "what'll it be" in norm || "swap out the" in norm -> {
                    skipped.remember(b.center)
                    talkThrough(r, 8)
                    for (k in 0 until 4) { if (waitForField(ctx, 3)) break; ctx.tap(Point(0.5, 0.85)); ctx.wait(0.6) }
                    if (++pedestal == 1) r.searched += "map ${r.map + 1}: the mission swap box opened and was cancelled (nothing spent)"
                    hop(r, dir, 900)
                    continue@walk
                }
                ROPE.containsMatchIn(norm) -> {
                    skipped.remember(b.center)
                    leaveRope(r)
                    hop(r, dir, 900)
                    continue@walk
                }
                else -> {
                    if (sams >= 4) { hop(r, dir, 600); continue@walk }
                    if (takeSam(r, text)) { r.discovered += "map ${r.map + 1}: a Sam gave nothing (no Souvenir Pass)" }; sams++
                    if (sams >= 4) dir = -1.0
                    hopMs = 350
                }
            }
            if (r.leftDungeon) return
            hop(r, dir, hopMs)
        }
        if (sams < 4 && !r.leftDungeon) r.searched += "map ${r.map + 1}: $sams of the 4 Souvenir Sams were pressed on the walk from the door"
        else if (sams < 4) r.searched += "map ${r.map + 1}: only $sams of the 4 Souvenir Sams were pressed before the door"
    }

    /** A rope seller stands in one world's safe zone: not a Sam, and never bought (docs/knowledge-base/dungeons/toto-theater-world.md). */
    private val ROPE = Regex("\\brope\\b")

    /** Closes the rope seller's talk and question with No. */
    private fun leaveRope(r: Run) {
        MacroLog.i("lab: that \"!\" sells rope, not a Sam: nothing bought")
        talkThrough(r, 8)
        tapText(r, "No", exact = true, tries = 2) ?: tapText(r, "Cancel", exact = true, tries = 2)
        r.ctx.wait(0.8)
        talkThrough(r, 8)
        for (k in 0 until 4) { if (waitForField(r.ctx, 3)) break; r.ctx.tap(Point(0.5, 0.85)); r.ctx.wait(0.6) }
    }

    /**
     * Hook for "something the macro expected is not there": every place that reports a missing thing calls it, so one change here can
     * take a screenshot of the screen (user rule 2026-12-21).
     */
    private fun noteMissing(r: Run, what: String) {
        Trail.missing(r.ctx, what, r.trailFields())
        // (after the screenshot: the picture keeps what covered the field)
        FieldCheck.clear(r.ctx, "after a missing report", deep = true)
    }

    /**
     * The Lab's Sams on a fixed path (2026-12-22): the party walks east until the stair wall at the east end of the Sam street stops it (the start
     * mark: a resumed run can stand anywhere on the street), holds west the stored time to each stored stop and presses the "!" of as many Sams
     * as that stop reaches, then holds west to the exit door: the "!" furthest east: Yes. Every "!" is read by its words: a Sam gives its item (a
     * used Sam shows no "!"), the swap guide is closed once and skipped, the exit door answers No while Sams are searched. A run that resumed
     * inside the Lab (no key used this run) counts a Sam with no "!" as pressed by the earlier run: nothing reported missing. Fallbacks, told in
     * the log and the run outcome: a fresh visit with fewer than 4 Sams after the stops searches step by step from the stair wall; then, or when
     * the door is not under the party, the party walks west to the wall by the swap guide and holds the stored time east to the door. Never a
     * blind tap.
     */
    private fun labSamTour(r: Run, t: SamTour) {
        val ctx = r.ctx
        var got = 0
        // a pressed "!" that is no Sam (the mission swap guide): it stays on screen while the party walks on and is not pressed twice
        val skipped = SkippedBubble()

        /** Presses the "!" seen within [ms]: "sam", "left" (door: Yes), "door" (answered No), "other", or null when none was seen. */
        fun press(ms: Long, wantExit: Boolean, where: String, nearX: Double? = null): String? {
            fight(r)
            val b = lookSam(r, ms, skipped, nearX)
            if (b == null) {
                MacroLog.i("lab: $where: no \"!\", $got of 4 Sams so far, bubble scores ${bubbleScores(ctx)}")
                return null
            }
            MacroLog.i("lab: $where: \"!\" at x ${"%.2f".format(b.center.x)} y ${"%.2f".format(b.center.y)} (${b.name} ${"%.2f".format(b.score)}), tapping it")
            val text = pressBubble(r, b)
            val norm = Ocr.norm(text)
            if ("return to the space" in norm || "leave the dungeon" in norm) {
                if ("leave the dungeon" !in norm) { ctx.tap(Point(0.5, 0.15)); ctx.wait(1.0) }
                if (wantExit) {
                    if (tapText(r, "Yes", exact = true, tries = 3) != null) { r.leftDungeon = true; MacroLog.i("lab: the dungeon is left after $got of 4 Sams"); return "left" }
                    return "door"
                }
                tapText(r, "No", exact = true, tries = 3); ctx.wait(1.5)
                skipped.remember(b.center)
                return "door"
            }
            if ("swap missions" in norm || "what'll it be" in norm || "swap out the" in norm) {
                // the mission swap guide: its box is closed (the mission is never swapped) and the "!" is skipped from now on
                skipped.remember(b.center)
                MacroLog.i("lab: the \"!\" at x ${"%.2f".format(b.center.x)} is the mission swap guide, not a Sam: box closed")
                talkThrough(r, 8)
                for (k in 0 until 4) { if (waitForField(ctx, 3)) break; ctx.tap(Point(0.5, 0.85)); ctx.wait(0.6) }
                return "other"
            }
            if (ROPE.containsMatchIn(norm)) {
                skipped.remember(b.center)
                leaveRope(r)
                return "other"
            }
            if ("obtained" in norm || "pass" in norm || "souvenir" in norm) {
                got++
                MacroLog.i("lab: Sam $got of 4 pressed by its \"!\" ($where): ${text.take(100)}")
                if (takeSam(r, text)) r.discovered += "map ${r.map + 1}: a Sam gave nothing (no Souvenir Pass)"
                return "sam"
            }
            MacroLog.i("lab: a \"!\" opened something unknown: ${text.take(80)}")
            noteMissing(r, "map ${r.map + 1}: a \"!\" in the safe zone that is no Sam, guide or door")
            skipped.remember(b.center)
            talkThrough(r, 8)
            for (k in 0 until 4) { if (waitForField(ctx, 3)) break; ctx.tap(Point(0.5, 0.85)); ctx.wait(0.6) }
            return "other"
        }

        // a run that resumed inside the Lab (no key used this run) finds the Sams an earlier run pressed with no "!": they are done, not missing
        val resumed = !r.entered
        val place = r.spec.maps[r.map].names.first()
        task(r, "Map ${r.map + 1}: $place, walking east to the stair wall (start of the Sam path)")
        toWall(r, 1.0, t.wall, "the stair wall", checkMs = 300)
        // how many Sams are pressed once a stop is done: a stop never presses more, so the party walks on to where the door hold starts
        var upTo = 0
        for ((i, s) in t.stops.withIndex()) {
            if (got >= 4) break
            upTo = minOf(4, upTo + s.sams)
            task(r, "Map ${r.map + 1}: $place, walking west to Sam stop ${i + 1} of ${t.stops.size} ($got of 4 Sams pressed)")
            stickHold(r, -1.0, s.hold)
            // one look more than the stop's Sams, for a "!" that is no Sam (the swap guide)
            var n = 0
            while (got < upTo && n <= s.sams) {
                press(if (n == 0) 1200L else 600L, wantExit = false, where = "stop ${i + 1}") ?: break
                ctx.wait(0.2)
                n++
            }
        }
        // the fallback: the step-by-step search (only the Sam beside the party shows its "!"; a pressed Sam shows none)
        val searched = got < 4 && !resumed
        if (searched) {
            MacroLog.i("lab: $got of 4 Sams at the stored stops: searching step by step from the stair wall")
            r.discovered += "map ${r.map + 1}: $got of 4 Sams at the stored stops: searched for the rest step by step from the stair wall"
            task(r, "Map ${r.map + 1}: $place, walking east to the stair wall (to search for the missing Sams)")
            toWall(r, 1.0, t.wall, "the stair wall", checkMs = 300)
            var wall = 0
            for (n in 0 until 30) {
                if (got >= 4) break
                task(r, "Map ${r.map + 1}: $place, looking for the next Sam's \"!\" ($got of 4 Sams pressed), step $n west of the stair wall")
                for (m in 0 until 3) {
                    press(if (n == 0 && m == 0) 1200L else 700L, wantExit = false, where = "sweep step $n") ?: break
                    ctx.wait(0.2)
                }
                if (got >= 4) break
                val before = sceneView(ctx)
                hop(r, -1.0, 200)
                wall = if (sceneMoved(ctx, before)) 0 else wall + 1
                if (wall >= 2) { MacroLog.i("lab: the west wall stopped the sweep after $n steps, $got of 4 Sams"); break }
            }
        }
        r.sams += "Sams pressed: $got of 4"
        if (got < 4 && resumed) {
            // the run resumed in this Lab visit: a Sam with no "!" was pressed by an earlier run (nothing missing)
            val done = 4 - got
            MacroLog.i("lab: resumed in the Lab: $got Sam(s) pressed now, $done showed no \"!\" = already pressed by an earlier run of this visit")
            r.sams += "Sams already pressed by an earlier run of this Lab visit: $done"
        } else if (got < 4) {
            noteMissing(r, "map ${r.map + 1}: only $got of the 4 Souvenir Sams showed a \"!\"")
            r.searched += "map ${r.map + 1}: only $got of the 4 Souvenir Sams were pressed (the others showed no \"!\")"
        }
        skipped.gone()
        if (!searched) {
            // from the last stop the door is one stored hold further west; the guide's "!" is west of the door's, so the "!" furthest east is pressed
            task(r, "Map ${r.map + 1}: $place, walking west to the exit door (fixed path)")
            stickHold(r, -1.0, t.toDoor)
            if (press(1200L, wantExit = true, where = "door", nearX = 1.0) == "left") return
            noteMissing(r, "map ${r.map + 1}: the exit door's \"!\" was not seen after the stored walk")
            r.discovered += "map ${r.map + 1}: the exit door was not reached from the last Sam stop: walked from the wall by the swap guide"
            skipped.gone()
        }
        // after a search the party stands at no fixed spot: west until the wall by the swap guide stops it, then the stored hold east
        task(r, "Map ${r.map + 1}: $place, walking west to the wall by the swap guide (end mark of the street)")
        toWall(r, -1.0, 2000, "the wall by the swap guide")
        task(r, "Map ${r.map + 1}: $place, walking east to the exit door (from the wall by the swap guide)")
        stickHold(r, 1.0, t.fromWest)
        skipped.gone()
        if (press(1200L, wantExit = true, where = "door", nearX = DOOR_X) == "left") return
        // not under the party: one short step each way, a look after each, reported
        noteMissing(r, "map ${r.map + 1}: the exit door's \"!\" was not seen after the stored walk")
        r.searched += "map ${r.map + 1}: the exit door was not under the party after the stored walk: short steps each way (looking after each)"
        for (d in listOf(-1.0, 1.0, 1.0)) {
            hop(r, d, 250)
            if (press(800L, wantExit = true, where = "door search", nearX = DOOR_X) == "left") return
        }
    }

    /**
     * Walks [dir] (+1 east, -1 west) until a wall at an end of the Lab's Sam street stops the party: one hold of [firstMs], then short holds
     * until the scene no longer moves (the first of [checkMs], at most 10). [wall] names it in the log.
     */
    private fun toWall(r: Run, dir: Double, firstMs: Long, wall: String, checkMs: Long = 700) {
        val ctx = r.ctx
        hop(r, dir, firstMs)
        for (n in 0 until 10) {
            val before = sceneView(ctx)
            hop(r, dir, if (n == 0) checkMs else 700L)
            val moved = sceneMoved(ctx, before)
            if (!moved) { MacroLog.i("lab: at $wall after ${n + 1} short holds"); return }
        }
        MacroLog.i("lab: $wall was not felt after 10 short holds: walking on from here")
        r.searched += "map ${r.map + 1}: $wall (an end mark of the Lab street) was not felt: walked on from where the party stood"
    }

    /** A small gray copy of the field (the floating controls and the top icon row left out), to tell whether the scene moved. */
    private fun sceneView(ctx: Context): org.opencv.core.Mat {
        val g = ctx.refresh().gray
        val small = org.opencv.core.Mat()
        org.opencv.imgproc.Imgproc.resize(g.submat((g.rows() * 0.15).toInt(), (g.rows() * 0.8).toInt(), 0, (g.cols() * 0.85).toInt()), small,
            org.opencv.core.Size(120.0, 50.0), 0.0, 0.0, org.opencv.imgproc.Imgproc.INTER_AREA)
        return small
    }

    /** True when the field changed since [before] (the party walked); releases [before]. */
    private fun sceneMoved(ctx: Context, before: org.opencv.core.Mat): Boolean {
        val after = sceneView(ctx)
        val d = org.opencv.core.Mat(); org.opencv.core.Core.absdiff(before, after, d)
        val m = org.opencv.core.Core.mean(d).`val`[0]
        listOf(before, after, d).forEach { it.release() }
        return m > 3.0
    }

    /** The macro option `all_chests` (off unless switched on): open every chest of the map, whatever the mission. */
    private fun allChests(ctx: Context): Boolean =
        ctx.params["all_chests"]?.trim()?.lowercase() in setOf("1", "true", "yes", "on", "y")

    /** The missions whose own tour mixes the chests in when the option `all_chests` is on (their tours are stored with the chest legs). */
    private val MIXED_MISSIONS = setOf("medal", "mimic", "enemy", "horror", "hologram")

    /**
     * Walks the stored [moves] of a tour leg from [start]. A hop move (`H <statue>`, stored as an x below 0) is the party standing at a
     * warp statue and taking another statue's entry: the walk before it stops at the statue, its "!" is pressed, the entry is picked by
     * name, and the walk goes on from where that entry puts the party. False when a walk did not get there (the caller reports it).
     */
    private fun walkTour(r: Run, ms: MapSpec, tour: FixedTour, start: Point, moves: List<Pair<Boolean?, Double>>, endsAtStar: Boolean = false, endsAtStatue: Boolean = false): Boolean {
        val ctx = r.ctx
        var at = start
        var seg = mutableListOf<Pair<Boolean?, Double>>()
        fun flush(last: Boolean = false, statue: Boolean = false): Boolean {
            if (seg.isEmpty()) return true
            val part = seg.toList()
            seg = mutableListOf()
            return AreaNav.walkMoves(ctx, at, part, onStep(r), ms.layout, anchorTable(r, ms), endsAtStar = last && endsAtStar, mapKey = ms.names.first(), endsAtStatue = statue || (last && endsAtStatue),
                seesBubble = { seesBubble(r) }) { openBubble(r, small = true) }
        }
        for (mv in moves) {
            if (mv.first == null && mv.second < 0) {
                if (!flush(statue = true)) return false
                val to = tour.hopTo(mv.second) ?: return false
                task(r, "Map ${r.map + 1}: at a warp statue, taking the $to statue's entry (stored hop)")
                MacroLog.i("statue hop (stored): the $to statue's entry")
                fight(r)
                runSteps(r, ms, listOf("ask"), last = false)
                var entered = false
                if (tapText(r, to, tries = 5) != null) {
                    ctx.wait(1.5)
                    runSteps(r, ms, listOf("settle"), last = false)
                    entered = true
                } else {
                    // the list does not offer that corner: close it and walk there over the streets
                    tapText(r, "Cancel", exact = true, tries = 2); ctx.wait(1.0)
                    MacroLog.i("statue hop: the $to entry is not in the list: walking there over the streets instead")
                    Trail.missing(ctx, "map ${r.map + 1}: the statue's list has no $to entry", r.trailFields())
                    if (ms.layout == null || !searchWalk(r, ms.layout, tour.startAt(to), "the statue's $to entry was not listed: walked there by the area map")) return false
                }
                at = if (entered && ms.measureStart) measuredStart(r, ms, tour, to) else tour.startAt(to)
            } else seg.add(mv)
        }
        return flush(last = true)
    }

    /** The hold table of [ms] when the dungeon reads no minimap (walks go by the table, a climb by the view changing); null otherwise. */
    private fun anchorTable(r: Run, ms: MapSpec): Route.Table? =
        if (r.spec.minimap) null else { AreaNav.seedFit(ms.names.first(), ms.walkFit); table(r, ms) }

    /**
     * After a stored leg failed: one look at the area map tells where the party stands; the stored spot of [spots] on that street row with a
     * stored leg to [toId] and the least distance is returned, after a short walk to it when the party is not on it. Null when the party is
     * not seen, no spot fits, or that short walk fails (the caller then reports it).
     */
    private var lastRelocateWhy = "no stored spot on the party's street row with a leg to the target"

    private fun relocateOnTour(r: Run, ms: MapSpec, tour: FixedTour, legs: Map<String, List<Pair<Boolean?, Double>>>,
                               spots: List<TourSpot>, toId: String): TourSpot? {
        fight(r)
        val look = AreaNav.look(r.ctx, why = "locating the party after a failed stored leg") { emptyList() }
        val here = look.party ?: run {
            lastRelocateWhy = if (look.blocked) "the area map is blocked by a box over the field" else "the area map shows no party marker"
            return null
        }
        val best = spots.filter { it.id != toId && legs["${it.id}>$toId"] != null && !hasDeadClimb(r, legs["${it.id}>$toId"]!!) && abs(it.at.y - here.y) < 0.02 && abs(it.at.x - here.x) < 0.3 }
            .minByOrNull { abs(it.at.x - here.x) } ?: return null
        if (abs(best.at.x - here.x) < 0.015) return best
        return if (walkTour(r, ms, tour, here, listOf(null to best.at.x))) best else { lastRelocateWhy = "the short walk to the stored spot ${best.id} failed"; null }
    }

    /**
     * The part of the stored leg [moves] (walked from [start]) still to walk for a party seen at [here]: the first move whose street row is the
     * party's and whose walk range (or climb stair) holds its x, with the rows followed along the layout's stairs. Null when no move fits.
     */
    internal fun restOfLeg(ms: MapSpec, tour: FixedTour?, start: Point, moves: List<Pair<Boolean?, Double>>, here: Point): List<Pair<Boolean?, Double>>? {
        val links = ms.layout?.links ?: return null
        var x = start.x
        var y = start.y
        for ((i, mv) in moves.withIndex()) {
            val up = mv.first
            val at = if (mv.second >= AreaNav.CLEAR / 2) mv.second - AreaNav.CLEAR else mv.second
            val hop = up == null && at < 0
            if (!hop && abs(y - here.y) < 0.02) {
                val fits = if (up == null) here.x >= minOf(x, at) - 0.02 && here.x <= maxOf(x, at) + 0.02 else abs(here.x - at) < 0.03
                if (fits) return moves.drop(i)
            }
            if (hop) {
                val to = tour?.hopTo(at) ?: return null
                x = tour.startAt(to).x; y = tour.startAt(to).y
            } else if (up == null) x = at
            else {
                val l = links.firstOrNull { abs(it.x - at) < 0.012 && abs((if (up) it.y2 else it.y1) - y) < 0.02 } ?: return null
                y = if (up) l.y1 else l.y2
                x = at
            }
        }
        return null
    }

    /**
     * Walks the stored leg [moves] from [at] to the stop [toId]. A leg that is cut (a battle, a banner, a missed climb) is not given up:
     * one look tells where the party stands, and the rest of the same leg is walked from there; when that spot is on no move of the leg,
     * the party goes to the nearest stored spot with a stored leg to the stop (the PR 400 relocation) and walks that leg. Twice at most.
     * False when the party could not be walked there (the caller reports it).
     */
    private fun walkLeg(r: Run, ms: MapSpec, tour: FixedTour, legs: Map<String, List<Pair<Boolean?, Double>>>, spots: List<TourSpot>,
                        at: Point, toId: String, moves: List<Pair<Boolean?, Double>>, tag: String, endsAtStar: Boolean = false): Boolean {
        if (hasDeadClimb(r, moves)) {
            MacroLog.i("$tag: the stored leg to $toId needs a climb that failed before in this map: not walked again")
            return false
        }
        if (walkTour(r, ms, tour, at, moves, endsAtStar, toId.startsWith("@"))) return true
        if (noteFailedClimb(r)) return false
        var start = at
        var left = moves
        repeat(2) {
            fight(r)
            val here = AreaNav.look(r.ctx, why = "after a cut stored leg to $toId") { emptyList() }.party
            val rest = here?.let { restOfLeg(ms, tour, start, left, it) }
            if (here != null && rest != null) {
                MacroLog.i("$tag: the walk to $toId was cut at ${fmt(here)}; walking the rest of the stored leg")
                start = here; left = rest
                if (walkTour(r, ms, tour, here, rest, endsAtStar, toId.startsWith("@"))) return true
                if (noteFailedClimb(r)) return false
            } else {
                val via = relocateOnTour(r, ms, tour, legs, spots, toId)
                val again = via?.let { legs["${it.id}>$toId"] }
                if (via == null || again == null) return false
                MacroLog.i("$tag: the walk to $toId was cut; located at the stored spot ${via.id} ${fmt(via.at)}, walking the leg again")
                start = via.at; left = again
                if (walkTour(r, ms, tour, via.at, again, endsAtStar, toId.startsWith("@"))) return true
                if (noteFailedClimb(r)) return false
            }
        }
        return false
    }

    private fun hasTours(ms: MapSpec) = ms.medalTour != null || ms.chestTour != null || ms.holoTour != null || ms.mimicTour != null || ms.enemyTour != null || ms.horrorTour != null

    /** [t] with an entry "here" at [here]: its stored leg to every spot is the walk over the map's own streets and stairs (the stored street graph). */
    private fun withHere(t: FixedTour?, ms: MapSpec, here: Point): FixedTour? {
        if (t == null) return null
        val layout = ms.layout ?: return t
        val legs = t.legs.toMutableMap()
        for (sp in t.spots) AreaNav.moves(layout, here, sp.at)?.let { legs["@here>${sp.id}"] = it }
        val starts = (if (t.starts.isEmpty()) mapOf(t.entry to t.start) else t.starts) + ("here" to here)
        return t.copy(legs = legs, starts = starts)
    }

    /**
     * A run that begins inside a map with stored tours (a part run, a resume, a hand-over) has no warp statue entry: one look at the area map
     * snaps the party to the stored streets and the tours start from there as the entry "here" (the first leg is planned over the stored
     * streets, the rest are the stored spot to spot legs). Not a fallback: only a party off the known streets is reported. The mission book
     * is read here too, before any tour is picked (a tour needs the mission kind).
     */
    private fun locatedSpec(r: Run, ms: MapSpec): MapSpec {
        if (!hasTours(ms) || ms.layout == null || r.live != null || r.dry) return ms
        if (r.corner == null && r.hereAt == null) {
            task(r, "Map ${r.map + 1}: the run began inside the map: one look at the area map to find the party")
            val here = AreaNav.look(r.ctx, why = "the run began inside the map: where the party stands") { emptyList() }.party
            val on = here?.let { onLive(ms.layout, it) }
            if (here == null || on == null) {
                MacroLog.i("tour start: party ${here?.let { fmt(it) } ?: "not seen"} not on the known streets: no stored tour from here")
                r.discovered += "map ${r.map + 1}: the run began inside the map and the party was not on the known streets (${here?.let { fmt(it) } ?: "not seen"}): no stored tour"
                r.hereAt = Point(-1.0, -1.0)
                return ms
            }
            r.hereAt = Point(here.x, on.y)
            r.corner = "here"
            MacroLog.i("tour from the located spot ${fmt(r.hereAt!!)}: the run began inside the map")
        }
        if (r.mission == null && !r.missionDone) missionRead(r)
        if (ms.measureStart && r.corner != "here") return measuredSpec(r, ms)
        val here = r.hereAt?.takeIf { r.corner == "here" && it.x >= 0 } ?: return ms
        return ms.copy(medalTour = withHere(ms.medalTour, ms, here), chestTour = withHere(ms.chestTour, ms, here), holoTour = withHere(ms.holoTour, ms, here),
            mimicTour = withHere(ms.mimicTour, ms, here), enemyTour = withHere(ms.enemyTour, ms, here), horrorTour = withHere(ms.horrorTour, ms, here))
    }

    /** [ms] with the measured starts in its tours: the entry the party took is measured first when it was not yet. */
    private fun measuredSpec(r: Run, ms: MapSpec): MapSpec {
        val tour = listOfNotNull(ms.medalTour, ms.chestTour, ms.holoTour, ms.mimicTour, ms.enemyTour, ms.horrorTour).firstOrNull() ?: return ms
        tour.statue(r.corner)?.let { measuredStart(r, ms, tour, it) }
        fun at(t: FixedTour?) = t?.let { it.copy(starts = it.starts + r.measuredStarts) }
        return ms.copy(medalTour = at(ms.medalTour), chestTour = at(ms.chestTour), holoTour = at(ms.holoTour),
            mimicTour = at(ms.mimicTour), enemyTour = at(ms.enemyTour), horrorTour = at(ms.horrorTour))
    }

    /**
     * Where the [statue]'s entry puts the party, on a map whose stored starts were never measured: one area map look the first
     * time. The seen x replaces the stored one when it is more than [START_OFF] off; a party on another street row (or off the
     * streets) stops the run with a screenshot, since every stored leg would start wrong. A party not seen keeps the stored start.
     */
    private fun measuredStart(r: Run, ms: MapSpec, tour: FixedTour, statue: String): Point {
        r.measuredStarts[statue]?.let { return it }
        val stored = tour.startAt(statue)
        val layout = ms.layout ?: return stored
        task(r, "Map ${r.map + 1}: checking where the $statue statue's entry put the party (one look at the area map)")
        val seen = AreaNav.look(r.ctx, why = "measuring where the $statue entry puts the party") { emptyList() }.party
        if (seen == null) {
            MacroLog.i("start: the party was not seen after the $statue entry: the stored start ${fmt(stored)} is used")
            r.searched += "map ${r.map + 1}: the party was not seen after the $statue entry: its stored start was not checked"
            r.measuredStarts[statue] = stored
            return stored
        }
        val on = onLive(layout, seen)
        if (on == null || abs(on.y - stored.y) > AreaNav.ROW_TOL) {
            Trail.missing(r.ctx, "map ${r.map + 1}: the $statue entry did not put the party on its stored street", r.trailFields())
            r.ctx.stop("${r.spec.name}: the $statue statue's entry put the party at ${fmt(seen)}, not on the stored street (${fmt(stored)}): " +
                "go on by hand (the key is spent)")
        }
        val used = if (abs(seen.x - stored.x) > START_OFF) Point(seen.x, stored.y) else stored
        MacroLog.i("start: the $statue entry: stored ${fmt(stored)}, seen ${fmt(seen)}: ${fmt(used)} is used")
        r.measuredStarts[statue] = used
        return used
    }

    /** The stored way back from [sp] to the statue with the cheapest walk, kept for the exit (the exit step walks it). */
    private fun keepWayBack(r: Run, ms: MapSpec, tour: FixedTour, legs: Map<String, List<Pair<Boolean?, Double>>>, sp: TourSpot) {
        val back = ms.statues.mapNotNull { st -> legs["${sp.id}>@${st.name}"] }.minByOrNull { legCost(sp.at, it, tour) }
        if (back != null) r.medalBack = sp.at to back
    }

    /**
     * The option `all_chests` with a stored chest tour, for a mission that has no tour of its own mixing the chests in (a Horror mission, or the
     * mission not read yet): after the statue entry one look at the area map tells which chest spots show their sack, and the party walks the stored
     * moves to each in the cheapest order and opens it, then walks back to the entry statue so the mission's own walk starts from there. No
     * discovery: a leg that fails, a chest that did not open or a sack the tour does not know is told in the log and the run outcome, and the
     * live icon search of the option takes over for what is left. A spot with no sack on the look is not an error (the chest is already open).
     */
    private fun allChestsTour(r: Run, ms: MapSpec, tour: FixedTour) {
        r.allChestsTourDone = true
        r.allChestsTourTried = true
        val ctx = r.ctx
        fun hand(line: String) { MacroLog.i("all chests tour: $line"); r.discovered += line }
        val corner = tour.statue(r.corner)
        if (corner == null) {
            MacroLog.i("all chests tour: no stored chest legs for the ${r.corner ?: "unknown"} statue entry: the live icon search opens the chests")
            r.discovered += "map ${r.map + 1}: the chest tour has no stored legs for the ${r.corner ?: "unknown"} statue entry: the live icon search opens the chests"
            r.allChestsTourDone = false
            return
        }
        var seen = emptyList<Point>()
        task(r, "Map ${r.map + 1}: reading which chest spots show a sack (one look at the area map)")
        AreaNav.look(ctx, why = "which chest spots show their sack") { f ->
            findBags(ctx, f, ms).also { seen = it }
        }
        fun isSpot(sp: TourSpot, i: Point) = abs(i.x - sp.at.x) < 0.04 && abs(i.y + BAG_ABOVE - sp.at.y) < 0.05
        val active = tour.spots.filter { sp -> seen.any { isSpot(sp, it) } }
        val unknown = seen.filter { i -> tour.spots.none { isSpot(it, i) } }
        MacroLog.i("all chests tour: the look shows ${seen.size} sack(s), ${active.size} at stored spots (${active.joinToString { it.id }}), ${tour.spots.size - active.size} spot(s) with no sack")
        if (unknown.isNotEmpty()) hand("map ${r.map + 1}: chest sack(s) at ${unknown.joinToString { fmt(it) }} are not in the stored chest tour (add them to this map's chest_tour)")
        var from = "@$corner"
        var at = tour.startAt(corner)
        var opened = 0
        val missed = mutableListOf<String>()
        val route = cheapestRoute(ms, tour, tour.legs, corner, active, active.size)
        MacroLog.i("all chests tour from the $corner statue: stops ${route.joinToString { it.id }} (${route.size} of ${tour.spots.size})")
        for ((n, sp) in route.withIndex()) {
            val moves = tour.legs["$from>${sp.id}"]
            if (moves == null) { hand("no stored leg $from>${sp.id}: the live icon search takes over"); return }
            task(r, "Map ${r.map + 1}: opening all chests, chest ${n + 1} of ${active.size} at ${fmt(sp.at)}")
            MacroLog.i("all chests tour: chest ${n + 1} (${sp.id}): from ${fmt(at)} to ${fmt(sp.at)} by ${fmtMoves(moves)}")
            if (!walkLeg(r, ms, tour, tour.legs, tour.spots, at, sp.id, moves, "all chests tour")) {
                fight(r)
                hand("map ${r.map + 1}: the fixed walk to chest ${sp.id} at ${fmt(sp.at)} did not get there from ${fmt(at)}: the live icon search takes over")
                r.trips += "all chests: $opened of ${active.size} opened (the walk to ${sp.id} failed; the live search takes the rest)"
                return
            }
            fight(r)
            at = sp.at
            from = sp.id
            if (chestOpened(r, sp.at, 3.0)) { repeat(2) { openBubble(r, small = true) }; opened++; ctx.count("chests") }
            else missed += "${sp.id} at ${fmt(sp.at)}"
            if (r.bossBeaten || r.leftDungeon) return
        }
        if (missed.isNotEmpty()) hand("map ${r.map + 1}: chest(s) not opened: ${missed.joinToString()}")
        r.trips += "all chests: $opened of ${active.size} opened" + (if (missed.isNotEmpty()) " (skipped: ${missed.joinToString()})" else "")
        if (corner == "here") {
            // the run began inside the map: no statue to walk back to, the mission's tour starts from the last chest spot
            r.hereAt = at
            MacroLog.i("all chests tour: $opened of ${active.size} chests opened; the mission's tour starts from ${fmt(at)}")
            return
        }
        MacroLog.i("all chests tour: $opened of ${active.size} chests opened; the walk back to the $corner statue follows")
        val back = tour.legs["$from>@$corner"]
        if (back == null || !walkTour(r, ms, tour, at, back, endsAtStatue = true)) {
            fight(r)
            hand("map ${r.map + 1}: the walk back to the $corner statue after the chests did not get there: the live area map search takes over")
            return
        }
        fight(r)
    }

    /**
     * A mission's fixed tour (the dungeon data's `medal_tour:` / `chest_tour:`): the medal spots and the chest sacks are the same every run, so
     * after the statue entry one look at the area map tells which spots are active, and the party walks the stored moves to them in the cheapest
     * order (the first n the mission still needs) with no discovery, from whichever statue it came in at. A medal is taken at its street end, a
     * chest by its "!"; the mission book counts each. With the option `all_chests` every active chest sack is a stop of the same route
     * (one fastest order over the medals and the chests). The way back to the nearest statue is stored too (the exit walks it). A leg that
     * fails, a spot that gave nothing, an icon the tour does not know or a mission still short at the end hands over to the live search,
     * told in the run outcome. Why the spots are fixed: docs/knowledge-base/dungeons/toto-theater-world.md.
     */
    private fun fixedTour(r: Run, ms: MapSpec, tour: FixedTour, kind: String) {
        r.medalTourDone = true
        val ctx = r.ctx
        val medal = kind == "medal"
        fun hand(line: String) { MacroLog.i("$kind tour: $line"); r.discovered += line }
        val corner = tour.statue(r.corner)
        if (corner == null) {
            hand("map ${r.map + 1}: the fixed $kind tour has no stored legs for the ${r.corner ?: "unknown"} statue entry: live area map search")
            return
        }
        if (kind == "mimic" || kind == "enemy" || kind == "horror" || kind == "hologram") { huntTour(r, ms, tour, kind, corner); return }
        val chestTour = ms.chestTour
        val withChests = medal && allChests(ctx) && chestTour != null
        val legs = if (withChests) chestTour!!.legs + tour.legs else tour.legs
        val chestIds = if (withChests) chestTour!!.spots.map { it.id }.toSet() else emptySet()
        val allSpots = tour.spots + (if (withChests) chestTour!!.spots else emptyList())
        val need = if (kind == "chest" && allChests(ctx)) tour.spots.size else ((r.missionNeeded ?: tour.spots.size) - (r.missionN ?: 0)).coerceIn(1, tour.spots.size)
        // the one look: which of the stored spots show their icon now
        val above = if (medal) 0.0 else BAG_ABOVE
        val icon = if (medal) ms.sparkleIcon?.let { "templates/another_dungeon/$it" } ?: BAG_ICON else BAG_ICON
        val min = if (medal && ms.sparkleIcon != null) 0.86 else 0.75
        var seen = emptyList<Point>()
        var sacks = emptyList<Point>()
        var unread = medal && !withChests && tour.always.isNotEmpty()
        if (unread) {
            // the tour's `always:` spots are walked first: no look at the area map unless they leave the mission short
            seen = tour.spots.filter { it.id in tour.always }.map { Point(it.at.x, it.at.y - above) }
            MacroLog.i("$kind tour: the stored spots ${tour.always.joinToString()} are the active ones (no area map look)")
        } else {
            task(r, "Map ${r.map + 1}: reading which $kind spots are active (one look at the area map)")
            AreaNav.look(ctx, partyOverTargets = medal, why = "which $kind spots are active (sacks and icons)") { f ->
                if (withChests) sacks = findBags(ctx, f, ms)
                (if (icon == BAG_ICON) findBags(ctx, f, ms) else AreaNav.findIcons(ctx, f, icon, min = min).filter { it.x < ICON_MAP_RIGHT }).also { seen = it }
            }
        }
        fun isSpot(sp: TourSpot, i: Point) = abs(i.x - sp.at.x) < 0.04 && abs(i.y + above - sp.at.y) < 0.05
        fun isSack(sp: TourSpot, i: Point) = abs(i.x - sp.at.x) < 0.04 && abs(i.y + BAG_ABOVE - sp.at.y) < 0.05
        val active = tour.spots.filter { sp -> seen.any { isSpot(sp, it) } }
        val activeChests = chestTour?.spots?.filter { sp -> withChests && sacks.any { isSack(sp, it) } } ?: emptyList()
        val unknown = seen.filter { i -> tour.spots.none { isSpot(it, i) } }
        MacroLog.i("$kind tour: the look shows ${seen.size} icon(s), ${active.size} at stored spots (${active.joinToString { it.id }}), mission ${r.missionN ?: 0}/${r.missionNeeded ?: "?"}" +
            if (withChests) "; chest sacks at ${activeChests.size} stored spot(s) (${activeChests.joinToString { it.id }})" else "")
        if (unknown.isNotEmpty()) hand("map ${r.map + 1}: $kind icon(s) at ${unknown.joinToString { fmt(it) }} are not in the stored tour (add them to this map's ${kind}_tour)")
        if (withChests) {
            val unknownSacks = sacks.filter { i -> chestTour!!.spots.none { isSack(it, i) } }
            if (unknownSacks.isNotEmpty()) hand("map ${r.map + 1}: chest sack(s) at ${unknownSacks.joinToString { fmt(it) }} are not in the stored chest tour (add them to this map's chest_tour)")
        }
        if (active.isEmpty()) { hand("map ${r.map + 1}: no stored $kind spot shows its icon: live area map search"); return }
        val picks = cheapestRoute(ms, tour, legs, corner, active, need, activeChests)
        MacroLog.i("$kind tour from the $corner statue: stops ${picks.joinToString { it.id }} ($need $kind needed of ${active.size} active${if (withChests) ", ${activeChests.size} chest(s) on the way" else ""})")
        var from = "@$corner"
        var at = tour.startAt(corner)
        // an empty stop no longer hands the map to discovery: it is noted, a spare active spot is added after it, and the empty
        // stops are tried once more at the end by their stored legs
        val queue = picks.toMutableList()
        val spares = active.filter { a0 -> picks.none { it.id == a0.id } }.toMutableList()
        val emptied = mutableListOf<TourSpot>()
        var retried = false
        val walked = mutableSetOf<String>()
        var qi = 0
        while (true) {
            if (qi >= queue.size) {
                if (!retried && emptied.isNotEmpty() && !r.missionAccomplished) {
                    retried = true
                    MacroLog.i("$kind tour: the mission is still short (${missionProgress(r)}): trying the empty stop(s) ${emptied.joinToString { it.id }} once more by their stored legs")
                    queue.addAll(emptied); emptied.clear()
                } else if (unread && !r.missionAccomplished) {
                    // the `always:` spots were not enough: one look tells which of the other stored spots show their icon
                    unread = false
                    task(r, "Map ${r.map + 1}: mission still short, reading which other medal spots are active (one look at the area map)")
                    var icons = emptyList<Point>()
                    AreaNav.look(ctx, partyOverTargets = true, why = "which other medal spots are active (the mission is short)") { f ->
                        (if (icon == BAG_ICON) findBags(ctx, f, ms) else AreaNav.findIcons(ctx, f, icon, min = min).filter { it.x < ICON_MAP_RIGHT }).also { icons = it }
                    }
                    var near = at
                    val left = tour.spots.filter { sp -> sp.id !in walked && icons.any { isSpot(sp, it) } }.toMutableList()
                    MacroLog.i("$kind tour: the mission is still short (${missionProgress(r)}): the look shows ${left.size} other stored spot(s) (${left.joinToString { it.id }})")
                    // nearest first by stored leg
                    var id = from
                    while (left.isNotEmpty()) {
                        val next = left.minByOrNull { sp -> legs["$id>${sp.id}"]?.let { legCost(near, it, tour) } ?: Double.MAX_VALUE }!!
                        left.remove(next); queue.add(next); near = next.at; id = next.id
                    }
                    if (qi >= queue.size) break
                } else break
            }
            val n = qi
            val sp = queue[qi++]
            walked += sp.id
            val moves = legs["$from>${sp.id}"]
            if (moves == null) { hand("no stored leg $from>${sp.id}: live area map search"); return }
            val what = if (sp.id in chestIds) "chest" else kind
            task(r, "Map ${r.map + 1}: fixed walk to $what spot ${n + 1} of ${queue.size} at ${fmt(sp.at)}")
            MacroLog.i("$kind tour: stop ${n + 1} of ${queue.size} (${sp.id}): from ${fmt(at)} to ${fmt(sp.at)} by ${fmtMoves(moves)}")
            if (!walkLeg(r, ms, tour, legs, allSpots, at, sp.id, moves, kind, endsAtStar = medal && sp.id !in chestIds)) {
                fight(r)
                hand("the fixed walk to $what spot ${sp.id} at ${fmt(sp.at)} did not get there from ${fmt(at)}: stop ${sp.id} skipped")
                // the stored tour goes on: the party is located and takes the next stop's stored leg from the nearest stored spot
                // a failed leg counts like an empty stop: retried once at the end, a spare active spot joins, and the party is located
                // toward the next stop, or toward the failed stop itself when it was the last one
                if (sp.id !in chestIds) {
                    emptied += sp
                    val spare = spares.filter { legs["${sp.id}>${it.id}"] != null }.minByOrNull { legCost(sp.at, legs["${sp.id}>${it.id}"]!!, tour) }
                    if (spare != null) { spares.remove(spare); queue.add(qi, spare); MacroLog.i("$kind tour: spare spot ${spare.id} added to the route after the failed leg") }
                }
                val next = queue.drop(n + 1).firstOrNull()
                val via = relocateOnTour(r, ms, tour, legs, allSpots, (next ?: sp).id)
                if (via == null) {
                    hand("map ${r.map + 1}: the party could not be located on a stored spot (${lastRelocateWhy}): the live area map search takes over")
                    return
                }
                MacroLog.i("$kind tour: continuing the stored tour from ${via.id} ${fmt(via.at)}")
                at = via.at; from = via.id
                continue
            }
            fight(r)
            at = sp.at
            from = sp.id
            if (sp.id in chestIds) {
                if (chestOpened(r, sp.at, 3.0)) { repeat(2) { openBubble(r, small = true) }; ctx.count("chests") }
                else hand("the chest at ${sp.id} ${fmt(sp.at)} showed no \"!\": not opened")
                if (r.bossBeaten || r.leftDungeon) return
            } else {
                var got = if (medal) pickSparkle(r, ms, sp.at, sp.end) else (waitBubble(r, 3.0).also { if (it) repeat(2) { openBubble(r, small = true) } })
                if (!got && medal && !r.missionAccomplished) {
                    // nothing: one look. A party that stopped short of the spot walks the rest of the way and picks once more
                    val here = AreaNav.partySpot(ctx, ms.layout, listOf(sp.at), "nothing at the $kind spot ${sp.id}")
                    if (here != null && abs(here.x - sp.at.x) > 0.01 && abs(here.y - sp.at.y) < 0.02) {
                        MacroLog.i("$kind tour: nothing at ${sp.id} and the party stands at ${fmt(here)}, not on the spot: walking the rest, then picking once more")
                        if (walkTour(r, ms, tour, here, listOf(null to sp.at.x))) { fight(r); got = pickSparkle(r, ms, sp.at, sp.end) }
                    }
                }
                val rose = missionCheck(r, pickedUp = medal && got)
                if (r.bossBeaten || r.leftDungeon) return
                if (!got && !rose) {
                    hand("the $kind spot ${sp.id} at ${fmt(sp.at)} gave nothing (book ${missionProgress(r)}): the stored tour goes on")
                    emptied += sp
                    // a spare active spot (seen on the look, not picked) joins the route after this one, the cheapest by stored leg
                    val spare = spares.filter { legs["${sp.id}>${it.id}"] != null }.minByOrNull { legCost(sp.at, legs["${sp.id}>${it.id}"]!!, tour) }
                    if (spare != null) { spares.remove(spare); queue.add(qi, spare); MacroLog.i("$kind tour: spare spot ${spare.id} added to the route") }
                }
            }
            // the mission is done: the chests still on the route are opened first, then the stored way back to the statue nearest the last stop
            if (r.missionAccomplished && queue.drop(n + 1).none { it.id in chestIds }) {
                keepWayBack(r, ms, tour, legs, sp)
                MacroLog.i("$kind tour: mission done at spot ${sp.id} (${missionProgress(r)}); the fixed way back to a statue follows")
                return
            }
        }
        hand("map ${r.map + 1}: the fixed $kind tour ended with the mission not done (${missionProgress(r)}) after the spare and retried stops: live area map search")
    }

    /**
     * The Mimic, enemy and hologram missions: the stored spots in the stored order of the entry statue (any of the 4). A Mimic can be any
     * triangle and moves between runs, so there is no icon look: at each spot the party fights what came, presses a "!" that shows (a Mimic's
     * chest), fights its battle and reads the book. The enemy spots are the same (white stars). The hologram candidates are the lone "!"
     * icons: at each the "!" is pressed, the answer logged and the book read, and the walk stops at the one that works. A hunt stops when the
     * book's count is reached and walks back to the nearest statue by the stored leg; a second pass follows when the first ended short, and
     * then the run stops, told in the outcome (the hologram search hands over to the live search instead). With the option `all_chests` the
     * stored mixed order walks every chest spot on the way, and a spot whose sack shows on the one look is opened (no wait at the others).
     */
    private fun huntTour(r: Run, ms: MapSpec, tour: FixedTour, kind: String, corner: String) {
        val ctx = r.ctx
        val holo = kind == "hologram"
        if (holo) r.tourDone = true
        fun hand(line: String) { MacroLog.i("$kind tour: $line"); r.discovered += line }
        val chestTour = ms.chestTour?.takeIf { allChests(ctx) && tour.mixed[corner] != null }
        val legs = if (chestTour != null) chestTour.legs + tour.legs else tour.legs
        val chestIds = chestTour?.spots?.map { it.id }?.toSet() ?: emptySet()
        var sacks = emptyList<Point>()
        if (chestTour != null) {
            task(r, "Map ${r.map + 1}: reading which chest spots show a sack (one look at the area map)")
            AreaNav.look(ctx, why = "which chest spots show their sack (hunt)") { f -> findBags(ctx, f, ms).also { sacks = it } }
            MacroLog.i("$kind tour: the look shows ${sacks.size} chest sack(s)")
        }
        fun sackAt(sp: TourSpot) = sacks.any { abs(it.x - sp.at.x) < 0.04 && abs(it.y + BAG_ABOVE - sp.at.y) < 0.05 }
        val order = if (chestTour != null) {
            val all = tour.spots + chestTour.spots
            tour.mixed[corner]!!.mapNotNull { id -> all.firstOrNull { it.id == id } }
        } else tour.orderedFor(corner)
        var met = 0
        var read = r.fightsWon
        // a chest stop whose sack the one look did not show is already open: it is no stop of the route
        fun wanted(sp: TourSpot) = sp.id !in chestIds || sackAt(sp)
        MacroLog.i("$kind tour from the $corner statue: stops ${order.joinToString { it.id }} (${order.size}${if (chestTour != null) ", chests mixed in" else ""})")
        for (pass in 1..(if (holo) 1 else 2)) {
            var from = "@$corner"
            var at = tour.startAt(corner)
            for ((n, sp) in order.withIndex()) {
                if (!wanted(sp)) {
                    // skip it when the stored leg from here reaches the next wanted stop directly (else it is walked through, not opened)
                    val next = order.drop(n + 1).firstOrNull { wanted(it) }
                    if (next == null || legs["$from>${next.id}"] != null) {
                        MacroLog.i("$kind tour: chest spot ${sp.id} shows no sack on the look: skipped")
                        continue
                    }
                }
                val moves = legs["$from>${sp.id}"]
                if (moves == null) {
                    hand("no stored leg $from>${sp.id}")
                    if (holo) return
                    ctx.stop("${r.spec.name}: the $kind hunt has no stored leg $from>${sp.id}: finish it by hand (the key is spent)"); return
                }
                task(r, "Map ${r.map + 1}: $kind ${if (holo) "candidates" else "hunt, pass $pass,"} stop ${n + 1} of ${order.size} at ${fmt(sp.at)}")
                MacroLog.i("$kind tour: pass $pass stop ${n + 1} (${sp.id}): from ${fmt(at)} to ${fmt(sp.at)} by ${fmtMoves(moves)}")
                // a leg cut on the way is walked on from where the party stands, else from the nearest stored spot
                if (!walkLeg(r, ms, tour, legs, order, at, sp.id, moves, "$kind tour")) {
                    fight(r)
                    hand("map ${r.map + 1}: the fixed walk to $kind spot ${sp.id} at ${fmt(sp.at)} did not get there from ${fmt(at)}: stop ${sp.id} skipped")
                    // the stored tour goes on: locate the party again and take the next wanted stop's leg from the nearest stored spot
                    val next = order.drop(n + 1).firstOrNull { wanted(it) }
                    val via = relocateOnTour(r, ms, tour, legs, order, (next ?: sp).id)
                    if (via != null) {
                        MacroLog.i("$kind tour: continuing the stored tour from ${via.id} ${fmt(via.at)}")
                        at = via.at; from = via.id
                        continue
                    }
                    hand("map ${r.map + 1}: the party could not be located on a stored spot (${lastRelocateWhy}): ${if (holo) "live area map search follows" else "stopped"}")
                    if (holo) return
                    ctx.stop("${r.spec.name}: the $kind hunt's stored walk to ${fmt(sp.at)} did not get there: finish it by hand (the key is spent)")
                    return
                }
                at = sp.at
                from = sp.id
                if (sp.id in chestIds) {
                    fight(r)
                    if (wanted(sp)) {
                        if (chestOpened(r, sp.at, 3.0)) { repeat(2) { openBubble(r, small = true) }; ctx.count("chests") }
                        else hand("the chest at ${sp.id} ${fmt(sp.at)} showed no \"!\": not opened")
                    }
                    continue
                }
                if (holo) {
                    val answer = tryHologram(r, sp.at, nudge = false)
                    missionCheck(r)
                    if (r.bossBeaten || r.leftDungeon) return
                    if (r.missionAccomplished) {
                        r.exitSide = 0.6
                        MacroLog.i("hologram tour: the machine at ${fmt(sp.at)} (${sp.id}) worked (${answer.take(60).ifBlank { "no answer read" }}); the stored way back follows")
                        if (order.drop(n + 1).none { it.id in chestIds && wanted(it) }) { keepWayBack(r, ms, tour, legs, sp); return }
                        continue
                    }
                    MacroLog.i("hologram tour: the icon at ${fmt(sp.at)} (${sp.id}) did not finish the mission (${answer.take(60).ifBlank { "no answer read" }}; ${missionProgress(r)})")
                    continue
                }
                // a fight can be won by the walk itself, before the party is at the spot: it counts for the mission too
                val here = horrorStop(r) {}
                if (!here && r.fightsWon == read) continue
                met++
                MacroLog.i("$kind tour: " + (if (here) "something at spot ${sp.id} (${fmt(sp.at)}), fought" else "a battle was won on the way to spot ${sp.id}") + "; reading the book")
                read = r.fightsWon
                missionCheck(r)
                if (r.bossBeaten || r.leftDungeon) return
                if (r.missionAccomplished && order.drop(n + 1).none { it.id in chestIds && wanted(it) }) {
                    keepWayBack(r, ms, tour, legs, sp)
                    MacroLog.i("$kind tour: mission done at spot ${sp.id} (${missionProgress(r)}); the fixed way back to a statue follows")
                    return
                }
            }
            // a battle won after the last read (on the way to a chest stop, or on a skipped leg)
            if (!holo && !r.missionAccomplished && r.fightsWon != read) { read = r.fightsWon; missionCheck(r) }
            if (r.bossBeaten || r.leftDungeon) return
            if (r.missionAccomplished) { order.lastOrNull { it.id == from }?.let { keepWayBack(r, ms, tour, legs, it) }; return }
            if (holo) {
                hand("map ${r.map + 1}: none of the ${tour.spots.size} stored hologram candidates finished the mission (${missionProgress(r)}): live area map search follows")
                return
            }
            if (pass == 1) {
                hand("map ${r.map + 1}: pass 1 over all ${order.size} $kind spots met $met and the mission is not done (${missionProgress(r)}): second pass (they move)")
                val back = legs["$from>@$corner"]
                if (back == null || !walkTour(r, ms, tour, at, back, endsAtStatue = true)) {
                    fight(r); hand("the walk back to the $corner statue for the second pass did not get there")
                    ctx.stop("${r.spec.name}: the $kind hunt is not done (${missionProgress(r)}) and the walk back for a second pass failed: finish it by hand (the key is spent)")
                    return
                }
                fight(r)
            }
        }
        hand("map ${r.map + 1}: two passes over the $kind spots, mission not done (${missionProgress(r)})")
        ctx.stop("${r.spec.name}: the $kind hunt is not done after two passes (${missionProgress(r)}): the exit stays locked; finish it by hand (the key is spent)")
    }

    /**
     * The stops of the cheapest route from the [corner] statue entry over [legs] (any pair, both ways): [need] of the [pool] plus every one of
     * [must], in the order with the least walking (Held-Karp over the stops), the last stop's cost including its cheapest stored way back to a
     * statue. A leg that is not stored makes an order impossible; when none is possible the pool's own order is used (the walk then reports the
     * missing leg).
     */
    private fun cheapestRoute(ms: MapSpec, tour: FixedTour, legs: Map<String, List<Pair<Boolean?, Double>>>, corner: String,
                              pool: List<TourSpot>, need: Int, must: List<TourSpot> = emptyList()): List<TourSpot> {
        val n = need.coerceAtMost(pool.size)
        val inf = Double.MAX_VALUE
        fun exitCost(sp: TourSpot) = ms.statues.mapNotNull { st -> legs["${sp.id}>@${st.name}"]?.let { legCost(sp.at, it, tour) } }.minOrNull() ?: inf
        fun cost(from: String, at: Point, to: TourSpot): Double = legs["$from>${to.id}"]?.let { legCost(at, it, tour) } ?: inf
        fun route(stops: List<TourSpot>): Pair<List<TourSpot>, Double>? {
            val k = stops.size
            if (k == 0) return emptyList<TourSpot>() to 0.0
            val dp = Array(1 shl k) { DoubleArray(k) { inf } }
            val prev = Array(1 shl k) { IntArray(k) { -1 } }
            for (i in 0 until k) dp[1 shl i][i] = cost("@$corner", tour.startAt(corner), stops[i])
            for (mask in 1 until (1 shl k)) for (i in 0 until k) {
                val d = dp[mask][i]
                if (d >= inf || mask and (1 shl i) == 0) continue
                for (j in 0 until k) {
                    if (mask and (1 shl j) != 0) continue
                    val w = cost(stops[i].id, stops[i].at, stops[j])
                    if (w >= inf) continue
                    val nm = mask or (1 shl j)
                    if (d + w < dp[nm][j]) { dp[nm][j] = d + w; prev[nm][j] = i }
                }
            }
            val full = (1 shl k) - 1
            var last = -1
            var best = inf
            for (i in 0 until k) {
                val e = exitCost(stops[i])
                if (dp[full][i] < inf && e < inf && dp[full][i] + e < best) { best = dp[full][i] + e; last = i }
            }
            if (last < 0) return null
            val seq = mutableListOf<TourSpot>()
            var mask = full
            while (last >= 0) { seq += stops[last]; val p = prev[mask][last]; mask = mask and (1 shl last).inv(); last = p }
            return seq.reversed() to best
        }
        // every choice of [n] medals (or whatever the pool holds) with the must stops
        var best: List<TourSpot>? = null
        var bestCost = inf
        fun choose(from: Int, picked: List<TourSpot>) {
            if (picked.size == n) {
                route(picked + must)?.let { (seq, c) -> if (c < bestCost) { bestCost = c; best = seq } }
                return
            }
            for (i in from until pool.size) choose(i + 1, picked + pool[i])
        }
        choose(0, emptyList())
        return best ?: (pool.take(n) + must)
    }

    /**
     * Map widths a stored leg walks from [from] (a climb counts 0.06, the planner's own measure; a statue hop 0.3, the same as the live
     * hop's HOP_SAVES): picks the statue nearest a spot. [tour] tells where a hop puts the party.
     */
    private fun legCost(from: Point, moves: List<Pair<Boolean?, Double>>, tour: FixedTour? = null): Double {
        var x = from.x
        var c = 0.0
        for ((up, at) in moves) {
            if (up == null && at < 0) { c += HOP_SAVES; if (tour != null) tour.hopTo(at)?.let { x = tour.startAt(it).x } }
            else if (up == null) { val to = if (at >= AreaNav.CLEAR / 2) at - AreaNav.CLEAR else at; c += abs(to - x) + (if (to != at) CLEAR_COST else 0.0); x = to }
            else c += 0.06
        }
        return c
    }

    /** Walk to the map's exit and take its ground arrow (tap it); flick as a fallback. */
    /** The statue of this map (the dungeon data's `statues:`) with the shortest walk from where the party stands; null when unknown. */
    private fun nearestStatue(r: Run, ms: MapSpec, seen: Point? = null): Point? {
        if (ms.exitSteps == null || ms.statues.size < 2) return null
        val l = ms.layout ?: return null
        val from = r.pos ?: seen ?: return null
        return ms.statues.map { it.at }.filter { AreaNav.pathCost(l, from, it) < 9.0 }.minByOrNull { AreaNav.pathCost(l, from, it) }
    }

    /**
     * Walks a stored way back (or exit walk) [moves] from [from]. A walk cut by a box or a battle is not given up: one look tells where the party
     * stands and the rest of the same walk is taken from there, twice at most (as [walkLeg] does for a tour leg). False when it could not be walked.
     */
    private fun walkWayBack(r: Run, ms: MapSpec, from: Point, moves: List<Pair<Boolean?, Double>>, tag: String, endsAtStatue: Boolean = true): Boolean {
        val ctx = r.ctx
        if (AreaNav.walkMoves(ctx, from, moves, onStep(r), ms.layout, anchorTable(r, ms), mapKey = ms.names.first(), endsAtStatue = endsAtStatue, seesBubble = { seesBubble(r) }) { openBubble(r, small = true) }) return true
        if (noteFailedClimb(r)) return false
        var start = from
        var left = moves
        repeat(2) {
            fight(r)
            val here = AreaNav.partySpot(ctx, ms.layout, AreaNav.nearLeg(ms.layout, start, left), "after a cut way back to a statue") ?: return false
            val rest = restOfLeg(ms, null, start, left, here) ?: return false
            MacroLog.i("$tag: the way back to the statue was cut at ${fmt(here)}; walking the rest")
            start = here; left = rest
            if (AreaNav.walkMoves(ctx, here, rest, onStep(r), ms.layout, anchorTable(r, ms), mapKey = ms.names.first(), endsAtStatue = endsAtStatue, seesBubble = { seesBubble(r) }) { openBubble(r, small = true) }) return true
            if (noteFailedClimb(r)) return false
        }
        return false
    }

    private fun leave(r: Run, ms: MapSpec, idx: Int) {
        val ctx = r.ctx
        Trail.event(ctx, "exit", "dungeon" to r.spec.name, "map" to idx + 1, "exit" to ms.exit?.let { listOf(it.x, it.y) })
        r.moved = true
        val where = ms.names.first()
        // the fixed medal tour finished the mission: the stored way back to the statue nearest the last spot, then the exit's own steps
        r.medalBack?.let { (from, back) ->
            r.medalBack = null
            task(r, "$where: fixed walk back to the nearest warp statue")
            MacroLog.i("exit: the fixed walk back to a statue from ${fmt(from)}: ${fmtMoves(back)}")
            if (walkWayBack(r, ms, from, back, "exit")) {
                fight(r)
                runSteps(r, ms, ms.exitSteps ?: emptyList())
                return
            }
            fight(r)
            val line = "map ${r.map + 1}: the fixed walk back to the statue from ${fmt(from)} did not get there: the exit goes on by the live area map"
            MacroLog.i("exit: $line"); r.discovered += line
        }
        task(r, when {
            ms.exitSteps != null -> "$where: walking to the exit spot (its steps follow)"
            ms.exitWalk -> "$where: walking off the screen's edge to the next map"
            else -> "$where: walking to the exit (ground arrow)"
        })
        // an exit that is a warp statue: the statue nearest the party (every statue's menu lists the same places), told in the log
        // the live-map search leaves the party's spot unknown: one look tells it, so the nearest statue can be picked
        val seen = if (r.pos == null && ms.exitSteps != null && ms.statues.size >= 2) AreaNav.look(ctx, why = "picking the nearest statue for the exit") { emptyList() }.party else null
        // the party stands on a stored tour spot that has a stored way back to a statue: that leg is the fixed walk, no live map
        if (seen != null && ms.exitSteps != null) {
            for (tour in listOfNotNull(ms.medalTour, ms.chestTour, ms.holoTour, ms.mimicTour, ms.enemyTour, ms.horrorTour)) {
                val sp = tour.spots.firstOrNull { abs(it.at.x - seen.x) < 0.015 && abs(it.at.y - seen.y) < 0.015 } ?: continue
                val back = ms.statues.mapNotNull { st -> tour.legs["${sp.id}>@${st.name}"] }.minByOrNull { legCost(sp.at, it, tour) } ?: continue
                task(r, "$where: fixed walk back to the nearest warp statue from the stored spot ${sp.id}")
                MacroLog.i("exit: the party stands on the stored spot ${sp.id} ${fmt(sp.at)}: the stored way back to a statue: ${fmtMoves(back)}")
                if (walkWayBack(r, ms, sp.at, back, "exit")) {
                    fight(r)
                    runSteps(r, ms, ms.exitSteps)
                    return
                }
                fight(r)
                r.discovered += "map ${r.map + 1}: the stored way back from spot ${sp.id} did not get to a statue: the exit goes on by the live area map"
            }
        }
        val near = nearestStatue(r, ms, seen)
        val exit = near ?: ms.exit!!
        if (near != null && (abs(near.x - ms.exit!!.x) > 0.01 || abs(near.y - ms.exit.y) > 0.01)) {
            MacroLog.i("exit: the warp statue nearest the party is at (${"%.3f".format(near.x)}, ${"%.3f".format(near.y)}), not the corner one")
            r.discovered += "map ${r.map + 1}: left by the statue at ${fmt(near)}, the nearest one"
        }
        MacroLog.i("to the exit at (${"%.3f".format(exit.x)}, ${"%.3f".format(exit.y)})")
        // the path's exit leg starts at its last stop: only the first walk to the exit takes it
        val leg = (if (r.exitTries++ == 0) ms.path?.firstOrNull { it.target == "exit" } else null) ?: plannedLeg(r, ms, exit, "exit")
        // the fixed path first (fixed-path rule); the live area map only when the spot is unknown or the fixed walk is not possible,
        // and then with a time limit, told in the run outcome
        val arrival = ms.arrival
        val viaMoves = ms.exitMoves.isNotEmpty() && abs(exit.x - ms.exit!!.x) < 0.01 && abs(exit.y - ms.exit.y) < 0.01 && leg != null && arrival != null && r.pos.let { it != null && abs(it.x - arrival.x) < 0.03 && abs(it.y - arrival.y) < 0.03 } &&
            walkWayBack(r, ms, r.pos!!, ms.exitMoves, "exit", endsAtStatue = false)
        if (viaMoves) { r.pos = exit; MacroLog.i("exit: the stored moves (${fmtMoves(ms.exitMoves)}) reached the exit spot") }
        else if (leg != null && r.pos != null) walkLeg(r, ms, leg, exit)
        else if (ms.sparkleIcons && discovers(ctx, ms)) {
            if (!discoverTo(r, exit, "exit", ms.layout, maxMs = EXIT_DISCOVERY_MS)) {
                r.discovered += "map ${r.map + 1}: the exit was not reached by the live area map: the exit step goes on from where the party stands"
                MacroLog.i("discovery: the exit was not reached: the exit step goes on from here")
            }
        } else searchWalk(r, ms.layout!!, exit, "exit (no fixed path)")
        if (ms.exitSteps != null) {
            // the exit is a thing on the field (a warp statue's "!"), used by its own steps; the next map follows
            fight(r)
            runSteps(r, ms, ms.exitSteps)
            return
        }
        if (ms.exitWalk) {
            // off the screen's edge: hold on that way until the next map shows
            val dir = if (exit.x > 0.5) 1.0 else -1.0
            r.expect = idx + 1
            Stick.walk(ctx, dir, 3000); ctx.wait(1.5)
            fight(r)
            return
        }
        // the arrow shows on the ground once the party is near; walk on toward the exit until it does
        val toward = if (exit.x > 0.5) 1.0 else -1.0
        // a drafted map's streets end a little early (as for the chests): on into the wall before the first look
        val exitSeg = ms.layout?.let { Route.segOf(it, exit) }
        fun push(wall: Double) {
            Stick.walk(ctx, wall, table(r, ms).holdMs(WALL_PUSH).toLong())
            ctx.wait(0.4)
            fight(r)
        }
        // further from the end (still on a drawn street's last stretch): a look first, the push when no sign shows
        var laterPush = 0.0
        if (r.spec.drafted && exitSeg != null && r.pos != null) {
            val right = ms.layout!!.hi(exitSeg) - exit.x
            val left = exit.x - ms.layout!!.lo(exitSeg)
            val wall = if (right <= left) 1.0 else -1.0
            val gap = minOf(abs(right), abs(left))
            if (gap < DRAFTED_END) push(wall) else if (gap <= DRAFTED_EXIT_END) laterPush = wall
        }
        var noted = false
        // the sign can show only a moment after the party stops: watch for it a little first
        fun lookForSign(ms0: Long): Match? {
            val until = System.currentTimeMillis() + ms0
            while (System.currentTimeMillis() < until) {
                ctx.refresh()
                (ms.exitSign?.let { listOf(it) } ?: ARROWS).mapNotNull { ctx.find(it) }.minByOrNull { abs(it.center.x - 0.5) }?.let { return it }
                ctx.wait(0.25)
            }
            return null
        }
        for (attempt in 0..7) {
            var arrow = lookForSign(if (attempt == 0) 2500 else 800)
            // a battle starting as the party stops hides the sign: its intro is waited out, the battle
            // fought, and the sign looked for again before anything is reported as missing
            if (arrow == null) {
                if (ctx.find("field_menu_button") == null) waitForField(ctx, 8)
                if (fight(r)) arrow = lookForSign(2500)
            }
            if (arrow != null) {
                MacroLog.i("taking the ground arrow at (${"%.2f".format(arrow.center.x)}, ${"%.2f".format(arrow.center.y)})")
                if (ms.unchecked) Trail.event(ctx, "exit_taken", "dungeon" to r.spec.name, "map" to idx + 1,
                    "party" to r.pos?.let { listOf(it.x, it.y) }, "party_from" to source(r, r.pos), "stored" to listOf(exit.x, exit.y), "sign" to listOf(arrow.center.x, arrow.center.y))
                ctx.tap(arrow); ctx.wait(1.5)
                r.expect = idx + 1
                // a travel question at the exit ("Go to <map>? ..."): Yes
                answerExitQuestion(r)
                // the next map's title shows over the field as it opens: read it there (no area-map look)
                val titled = arrivalTitle(r, idx, 6.0)
                if (titled != null) {
                    MacroLog.i("arrived (title): ${r.spec.maps[titled].names.first()}")
                    // the title shows while the map still fades in: a hold then walks only part of its way
                    waitForField(ctx, 8); ctx.wait(0.5)
                    r.nextMap = titled; return
                }
                ctx.wait(1.0)
                fight(r)
                val now = whereAmI(r)
                // (the next map is known now: no second look at the area map for it)
                if (now != idx) { if (now != null) r.nextMap = now; return }
            }
            // the path ended a little off the exit's spot (the map read says so): one short walk to the spot is still the
            // fixed path (data: the exit's x is where the sign shows), not a search
            val at0 = r.pos
            if (attempt == 0 && at0 != null && abs(exit.x - at0.x) in 0.004..0.03 && abs(exit.y - at0.y) < 0.02) {
                MacroLog.i("the party stands at x ${"%.3f".format(at0.x)}, the exit's spot is ${"%.3f".format(exit.x)}: a short walk there")
                stepBy(r, ms, exit.x - at0.x)
                fight(r)
                continue
            }
            if (arrow == null && laterPush != 0.0) {
                MacroLog.i("no exit sign yet: on into the street's end, then another look")
                push(laterPush)
                laterPush = 0.0
                continue
            }
            // the sign didn't show (or didn't take the party on) where the path ends: looking for it nearby
            if (!noted) r.searched += "map ${idx + 1}: looked for the exit's sign around (${"%.3f".format(exit.x)}, ${"%.3f".format(exit.y)})"
            noted = true
            when (attempt) {
                3 -> AreaNav.flick(ctx, up = false)
                5 -> AreaNav.flick(ctx, up = true)
                else -> stepBy(r, ms, (if (attempt < 3) -toward else toward) * EXIT_NUDGE * table(r, ms).scale)
            }
            fight(r)
        }
        MacroLog.i("the exit didn't take us anywhere yet")
        // the search for the sign moved the party: read its spot on the map before the next walk
        r.unsure = r.pos != null
    }

    /** A fish further than this from the screen's middle (where the party stands) is walked toward before the throw. */
    private const val FISH_REACH = 0.3
    private const val FISH_STEP_MS = 400L
    private const val SPARKLE_STAR_STEP_MS = 800L
    /** A tap picks a star up only within this much of screen x [SPARKLE_REACH_X] (data: docs/knowledge-base/dungeons/toto-theater-world.md). */
    private const val SPARKLE_REACH = 0.06
    private const val SPARKLE_REACH_X = 0.55
    /**
     * The height a ground sparkle's stars show at, with the part of the screen read for them, and the height that is
     * tapped when they show mid-band (data: docs/knowledge-base/dungeons/underworld.md). Across, see [Twinkle.window].
     */
    private val STAR_Y = 0.48..0.62
    private val TWINKLE_Y = 0.45..0.64
    private const val TWINKLE_EDGE = 0.02
    private const val TWINKLE_FRAMES = 8
    /** The same across for a light away from the party: the whole ground beside the screen's buttons. */
    private val WIDE_STAR_X = 0.03..0.88
    /** Stars this near (screen x) a light that no walk moved are tapped with it. */
    private const val LIGHT_STAYED = 0.04
    /**
     * The map units one screen width shows at walk scale 1 (the distance to a thing seen on screen, corrected by each
     * new look), the shortest and longest walk toward a light, and the most walks toward one.
     */
    private const val SCREEN_MAP = ChestSearch.SCREEN_MAP
    private const val LIGHT_MIN = 0.006
    private const val LIGHT_MAX = 0.024
    private const val LIGHT_STEPS = 3
    private const val SPARKLE_TAP_Y = 0.527
    /** A jar's "!" this far from the middle still counts: at a street's end the party stands off it. */
    private const val JAR_REACH = 0.4
    /** Times a search for the exit's inscription goes down again from the street above. */
    private const val WRONG_STREETS = 2
    /** The party counts as on a sparkle's spot within this much of the area map. */
    private const val SPARKLE_ON_SPOT = 0.008
    private const val SPARKLE_SEEN_ON = 0.012
    /** Where the look around a sparkle's spot stands, map units from the spot at walk scale 1, left negative. */
    private val SPARKLE_SWEEP = doubleArrayOf(0.0, -0.008, 0.008, -0.016, 0.016)
    /** The shortest hold that moves the party every time, and the most time one sparkle stop gets. */
    private const val RELIABLE_HOLD_MS = 1000L
    private const val SPARKLE_BUDGET_MS = 45_000L
    // icons right of this x are the app's own buttons, not map icons
    private const val ICON_MAP_RIGHT = 0.88

    /**
     * A Yes/No question right after taking an exit ("Go to <map>? ..."): Yes. Never when the box
     * asks for anything bought.
     */
    private fun answerExitQuestion(r: Run) {
        val ctx = r.ctx
        val until = System.currentTimeMillis() + 1500
        while (System.currentTimeMillis() < until) {
            val lines = ctx.readText()
            val all = lines.joinToString(" ") { Ocr.norm(it.text) }
            val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" }
            if (yes != null && lines.any { Ocr.norm(it.text) == "no" }) {
                if (buyWords(r.ctx).any { it in all }) {
                    tapText(r, "No", exact = true, tries = 1)
                    ctx.stop("the way on asks for something bought: '${lines.joinToString(" ") { it.text }.take(120)}'")
                }
                // free maps and dungeons with their own currency: Yes only to a question that spends nothing
                val text = lines.joinToString(" ") { it.text }
                if (Price.refuses(text) || (r.spec.currency.isNotEmpty() || r.spec.maps.any { it.free }) && !DoorChoice.mayAnswerYes(text, r.spec.currency)) {
                    tapText(r, "No", exact = true, tries = 1)
                    r.searched += "map ${r.map + 1}: the exit asked '${text.take(100)}': answered No (it may spend something)"
                    return
                }
                MacroLog.i("question at the exit: '${lines.joinToString(" ") { it.text }.take(120)}' → Yes")
                ctx.tapExact(yes.center); ctx.wait(1.5)
                return
            }
            ctx.wait(0.3)
        }
    }

    /**
     * A Yes/No box while the portal out is looked for: Yes only when it speaks of leaving and asks for nothing
     * bought or used; any other is answered No and told in the run outcome. True if there was such a box.
     */
    private fun answerPortal(r: Run, lines: List<Ocr.Line>): Boolean {
        val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" } ?: return false
        val no = lines.firstOrNull { Ocr.norm(it.text) == "no" } ?: return false
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        val text = lines.joinToString(" ") { it.text }.take(120)
        if (leaves(all) && buyWords(r.ctx).none { it in all } && !Price.refuses(text)) {
            MacroLog.i("portal out: '$text' → Yes")
            r.ctx.tapExact(yes.center); r.ctx.wait(3.0)
            r.leftDungeon = true
        } else {
            MacroLog.i("portal out: not a question about leaving: '$text' → No")
            r.searched += "map ${r.map + 1}: a box asked '$text' while looking for the portal out: answered No"
            r.ctx.tapExact(no.center); r.ctx.wait(1.5)
        }
        return true
    }

    /** Whether a box's (normalised) text asks about leaving, and not about using something up. */
    internal fun leaves(all: String): Boolean =
        listOf("leave", "exit", "return", "escape").any { it in all } && listOf("use", "consume").none { Regex("\\b$it").containsMatchIn(all) }

    /**
     * Lines of talk on screen (no field, no battle): tap through them, up to [max] taps. Stops at
     * a Yes/No question.
     */
    private fun talkThrough(r: Run, max: Int = 40): Boolean {
        val ctx = r.ctx
        var tapped = 0
        while (tapped < max) {
            ctx.refresh()
            if (ctx.find("field_menu_button") != null) return tapped > 0
            if (Battle.inBattle(ctx)) return tapped > 0
            val lines = ctx.readText()
            if (FieldCheck.isLoginAd(lines.map { it.text })) { FieldCheck.clear(ctx, "talk"); tapped++; continue }
            if (lines.isEmpty() || lines.any { val t = Ocr.norm(it.text); t == "yes" || t == "no" }) return tapped > 0
            if (buyWords(r.ctx).any { w -> lines.any { w in Ocr.norm(it.text) } }) return tapped > 0
            // the mission swap box (spends medals): never confirmed, closed with Cancel (docs/knowledge-base/dungeons/toto-theater-world.md)
            if (lines.any { "swap missions" in Ocr.norm(it.text) }) {
                lines.firstOrNull { Ocr.norm(it.text) == "cancel" }?.let { ctx.tapExact(it.center) }
                MacroLog.i("talk: the mission swap box was cancelled, nothing spent")
                r.searched += "map ${r.map + 1}: the mission swap box opened and was cancelled (nothing spent)"
                return tapped > 0
            }
            if (r.spec.trader && closeTrader(r, lines)) return tapped > 0
            notePoints(r, lines.joinToString(" ") { it.text })
            if (tapped == 0) MacroLog.i("talk: ${lines.joinToString(" ") { it.text }.take(100)}")
            ctx.tap(Point(0.5, 0.85)); ctx.wait(0.8)
            tapped++
        }
        return true
    }

    /** The next stair offset to try: the same one when the last flick did not use it (party off target, or a battle). */
    internal fun nextOffset(idx: Int, size: Int, used: Boolean): Int = if (used && idx < size - 1) idx + 1 else idx

    /** The most walks toward a chest seen on screen: at a stored spot, and for one whose spot is not known. */
    private const val SEEN_CHEST_STEPS = 4
    private const val SEARCH_CHEST_STEPS = 6
    /** Where the look around a chest's spot stands, map units at walk scale 1 from where it began, the way walked first. */
    private val LOOK_AROUND = listOf(0.009, 0.018, -0.009, -0.018)
    /** One walk of the look for an exit's sign, map units at walk scale 1. */
    private const val EXIT_NUDGE = 0.008
    /** One map's search for chests is given up after this long. */
    private const val CHEST_SEARCH_MS = 240_000L

    /** Fights on one map before it is taken as cleared even without the banner (a safety cap). */
    internal const val CLEAR_MAX_BATTLES = 15

    /** The round signs where a staircase/door leads to another map (on the ground, or a door sign over it). */
    private val ARROWS = listOf("ground_arrow_bars", "ground_arrow_steps", "door_sign", "door_sign_round", "door_sign_light",
        "ladder_sign")

    /** The sign over the trader room's back door: a picture saved on the phone, used where it is there. */
    private const val BACK_SIGN = "door_sign_back"

    /** The signs of a way out of a trader's dungeon. */
    private fun waysOut(ctx: Context): List<String> =
        if (ctx.vision.library.templates[BACK_SIGN]?.available == true) ARROWS + BACK_SIGN else ARROWS

    /**
     * Walk back and forth fighting (like grind-battles with until_cleared) until the game says
     * "The enemies have disappeared": the enemies the walk to every stop didn't meet, with the
     * `defeat_all` option on, on a map whose enemies run out. Safety caps for a missed
     * banner: [clear_max_battles] fights won on this map (15 by default, 0 = no cap), or no
     * encounter in 12 walks.
     */
    /** Returns the way (-1 left, 1 right) of the street end the last walk ran to with no battle, or null: where the party stands is not anchored. */
    private fun grind(r: Run, ms: MapSpec): Double? {
        val ctx = r.ctx
        task(r, "${ms.names.first()}: fighting the enemies left (back and forth)")
        val cap = ctx.params["clear_max_battles"]?.trim()?.toIntOrNull() ?: CLEAR_MAX_BATTLES
        var won = 0
        var dir = 1.0
        var quiet = 0
        var wall: Double? = null
        // on a path: back and forth between two spots of this street, so the position stays known
        val l = ms.layout
        val seg = r.pos?.let { p -> l?.let { Route.segOf(it, p) } }
        // (longer one-way walks start encounters sooner than many short turns)
        val span = r.pos?.let { p -> seg?.let { s -> if (s.x2 - p.x >= p.x - s.x1) p.x to minOf(s.x2, p.x + GRIND_SPAN) else maxOf(s.x1, p.x - GRIND_SPAN) to p.x } }
        // "The enemies have disappeared" shows for a moment, often while the party walks or the game
        // autosaves: watch the whole screen for it all along, beside the walking and fighting
        // (the spot is read on the map once after clearing: no map looks for it while walking back and forth)
        Route.loose = true
        try { BannerWatch(r).use { watch ->
            while (quiet < 12) {
                if (watch.check()) return wall
                val p = r.pos
                var fought = false
                wall = null
                if (l != null && p != null && span != null) {
                    val t = table(r, ms)
                    val to = if (abs(p.x - span.first) < abs(p.x - span.second)) span.second else span.first
                    if (abs(to - p.x) >= t.minWalk) {
                        r.pos = Route.hold(ctx, l, t, p, to > p.x, t.holdMs(abs(to - p.x)).toLong()) { fight(r).also { if (it) fought = true } }
                        if (seg != null && (abs(to - seg.x1) < 1e-6 || abs(to - seg.x2) < 1e-6)) wall = if (to > p.x) 1.0 else -1.0
                    }
                } else AreaNav.hold(ctx, dir, 0.05)
                dir = -dir
                if (fight(r) || fought) { quiet = 0; won++; wall = null } else quiet++
                if (watch.check() || r.cleared) return wall
                if (cap > 0 && won >= cap) {
                    MacroLog.i("$won fights on ${ms.names.first()} and no \"enemies have disappeared\" seen: taking it as cleared (safety cap)")
                    r.cleared = true
                    return wall
                }
            }
            MacroLog.i("no encounter in $quiet walks: taking ${ms.names.first()} as cleared")
            r.cleared = true
        } } finally { Route.loose = false }
        return wall
    }

    /** Reads the whole screen over and over on its own thread while a map is being cleared, for the banner. */
    private class BannerWatch(private val r: Run) : AutoCloseable {
        @Volatile private var seen = false
        @Volatile private var done = false
        private val worker = Thread {
            while (!done && !seen) {
                try { if (noEnemiesLeft(r.ctx.readText().joinToString(" ") { Ocr.norm(it.text) })) seen = true }
                catch (_: Throwable) { }
                if (!seen) try { Thread.sleep(200) } catch (_: InterruptedException) { return@Thread }
            }
        }.apply { isDaemon = true; name = "banner-watch"; start() }

        init { r.watching = true }

        /** True (and the map marked cleared) once the banner was seen. */
        fun check(): Boolean {
            if (seen && !r.cleared) { MacroLog.i("the enemies have disappeared"); r.cleared = true; r.ctx.count("maps_cleared") }
            return r.cleared
        }

        override fun close() { r.watching = false; done = true; worker.interrupt(); runCatching { worker.join(2000) } }
    }

    /** "The enemies have disappeared" in normalized OCR text (also when OCR splits or clips the line). */
    /**
     * After every stop of a map whose enemies run out, fight the ones left until "The enemies have
     * disappeared" (`defeat_all`; options saved before it was renamed still say `clear_first`).
     * Off, or a dungeon without the option: straight to the exit.
     */
    internal fun defeatAll(params: Map<String, String>) = (params["defeat_all"] ?: params["clear_first"])?.trim()?.lowercase()?.let { it in setOf("1", "true", "yes", "on", "y") } ?: false
    private fun defeatAll(ctx: Context) = defeatAll(ctx.params)

    internal fun noEnemiesLeft(text: String) = "disappear" in text

    /** Where "The enemies have disappeared" shows: the top middle (kept wide: its exact spot is not measured). */
    private val BANNER = Region(0.05, 0.0, 0.9, 0.45)
    /** How far in x the party can stand from a chest it opened while walking (under the gap between two chests). */
    private const val WALK_CHEST_X = 0.025
    /** Where a chest's "Obtained ..." banner shows (top middle). */
    private val POPUP = Region(0.15, 0.0, 0.7, 0.25)

    /** One read of the screen after a win: the map's enemies gone, the White Key. */
    /** A Shadow or Light point gain line ("<name>'s Shadow has raised by 1!"): kept for the run's report and logged. */
    private fun notePoints(r: Run, text: String) {
        for (m in Regex("([A-Za-z][\\w-]{0,24})['\u2019]s (Shadow|Light) has raised by (\\d+)", RegexOption.IGNORE_CASE).findAll(text)) {
            val line = "${m.groupValues[1].trim()} ${m.groupValues[2].lowercase()} +${m.groupValues[3]}"
            if (r.points.add(line)) MacroLog.i("point gain: $line")
        }
    }

    private fun readAfterWin(r: Run, quick: Boolean = false): String {
        // the banner sits at the top middle: reading only there is quicker (it shows for a moment)
        val lines = if (quick) r.ctx.readText(BANNER) else r.ctx.readText()
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        if (!quick) { noteRewards(r, lines); endNotSkip(r, lines) }
        notePoints(r, lines.joinToString(" ") { it.text })
        if (!r.cleared && noEnemiesLeft(all)) { MacroLog.i("the enemies have disappeared"); r.cleared = true; r.ctx.count("maps_cleared") }
        if ("white key" in all || "phantom crystal" in all) {
            if (!r.phantom) MacroLog.i("White Key: the Phantom Crystal Dimension is open")
            r.phantom = true
        }
        return all
    }

    /**
     * A map without a known layout (the boss's): walk to one end, then to the other in
     * short steps, tapping every "!" (chests, the boss); then try the streets above/below.
     */
    private fun sweep(r: Run) {
        val ctx = r.ctx
        if (!r.cleared && !r.onBossMap && !r.leaving && defeatAll(ctx)) { grind(r, r.fitted ?: r.spec.maps[r.map]); return }
        task(r, "Map ${r.map + 1}: looking around (chest, boss)")
        if (r.searched.none { it.startsWith("map ${r.map + 1}: looked around") })
            r.searched += "map ${r.map + 1}: looked around (no layout${if (r.onBossMap) ", boss map" else ""})"
        val ms = r.fitted ?: r.spec.maps[r.map]
        val hasChests = ms.chests.isNotEmpty() || ms.chestsCount > 0
        for (vertical in listOf(null, true, false)) {
            if (vertical != null) { AreaNav.flick(ctx, vertical); fight(r); if (r.bossBeaten) return }
            for (dir in listOf(-1.0, 1.0)) {
                var still = 0
                var last: Point? = null
                for (step in 0 until 30) {
                    if (bossGate(r)) { fight(r); if (r.bossBeaten) return }
                    // a map without chests: its "!" only leads back, leave it be
                    if ((hasChests || r.leaving) && openBubble(r)) {
                        ctx.count("bubbles")
                        if (r.bossBeaten) return
                        // a chest, or a portal to the next map: look again
                        r.moved = true
                        return
                    }
                    if (r.bossBeaten) return
                    AreaNav.hold(ctx, dir, 0.025)
                    fight(r)
                    if (r.bossBeaten) return
                    val p = AreaNav.look(ctx, why = "reading the party's spot on the area map") { emptyList() }.party
                    val prev = last
                    if (p != null && prev != null && abs(p.x - prev.x) < 0.004) { if (++still >= 2) break } else still = 0
                    last = p
                }
            }
        }
    }

    /**
     * A small map by its fixed steps (the dungeon data's `steps:`). Then the map is read again: if the
     * party is still here the steps run again (a chest already open shows no "!", so it costs only
     * a look).
     */
    /** Plain words for a map step's status line (the step's own text when it has no wording here). */
    /** True while a warp statue's "Select a destination" list is on screen. */
    private fun destinationListOpen(ctx: Context): Boolean =
        "select a destination" in Ocr.norm(ctx.readText().joinToString(" ") { it.text })

    private fun stepLabel(step: String): String {
        val parts = step.trim().split(Regex("\\s+"))
        val rest = parts.drop(1).joinToString(" ")
        return when (parts[0].lowercase()) {
            "ask" -> "tapping the exit's \"!\" for its question"
            "text" -> if (rest == "\$world") "choosing the chosen movie world in the menu" else "choosing \"$rest\" in the menu"
            "wait" -> "waiting ${rest}s"
            "ok" -> "closing a box with OK"
            "sams" -> "pressing the \"!\" bubbles along the street"
            "leave" -> "leaving the dungeon (Yes)"
            "l", "r", "u", "d" -> "walking ${mapOf("l" to "left", "r" to "right", "u" to "up", "d" to "down")[parts[0].lowercase()]}${if (rest.isNotEmpty()) " $rest ms" else ""}"
            "bubble" -> "looking for a \"!\" here"
            "boss" -> "walking to the boss"
            "to" -> "walking to the boss's stair"
            "chest" -> "walking to a chest"
            "gate" -> "taking the gate (uses an item)"
            "mission" -> "reading the active mission"
            "settle" -> "waiting for the next map to show"
            "painting" -> "walking to the painting and taking on its trial"
            "sacks" -> "opening the room's sacks"
            "door" -> "walking to the room's way on"
            "waves" -> "fighting the enemies as they come, then the boss"
            "rucyana_entrance" -> "the entrance room's door"
            "rucyana" -> "the teleporter, the outer chests and the exit's inscription"
            "up", "down" -> "taking the stairs ${parts[0].lowercase()}"
            "corner" -> "choosing the warp statue's corner for the mission"
            "sams" -> "walking east to the stair wall, then west to each Souvenir Sam (fixed stops), pressing its \"!\", then to the exit door"
            else -> "step \"$step\""
        }
    }

    private fun runSteps(r: Run, ms: MapSpec, steps: List<String> = ms.steps!!, last: Boolean = true) {
        val ctx = r.ctx
        task(r, "Map ${r.map + 1}: ${ms.names.first()}")
        var skipNextText = false
        for ((stepIdx, step) in steps.withIndex()) {
            // the boss came up during an earlier step: the run is over, no more steps
            if (r.bossBeaten || r.leftDungeon) return
            val parts = step.trim().split(Regex("\\s+"))
            task(r, "${ms.names.first()}: ${stepLabel(step)}")
            when (parts[0].uppercase()) {
                "BUBBLE" -> {
                    // a chest's "!" can show a few seconds after arriving: watch for up to 8 s
                    var tapped = false
                    val until = System.currentTimeMillis() + 8000
                    while (System.currentTimeMillis() < until) { if (openBubble(r)) { tapped = true; break }; ctx.wait(0.4) }
                    if (!tapped) MacroLog.i("step bubble: no \"!\" here")
                }
                // "boss L": walk that way in short holds until the boss's question shows, or a "!" that asks it
                // (pressed), then fight. Past the far end without it: back the other way once
                "BOSS" -> {
                    var dir = if (parts.getOrNull(1)?.uppercase() == "R") 1.0 else -1.0
                    // "boss U": the "!" is at or above the spot the party stands at: pressed here, else after one
                    // flick up, before any walk sideways
                    if (parts.getOrNull(1)?.uppercase() == "U") {
                        dir = -1.0
                        for (flicked in listOf(false, true)) {
                            if (r.bossBeaten) break
                            if (flicked) AreaNav.flickSettled(ctx, true)
                            if (bossGate(r)) { fight(r); break }
                            r.pressingBoss = true
                            try { if (waitBubble(r, 4.0)) { talkThrough(r); if (bossGate(r)) fight(r) } } finally { r.pressingBoss = false }
                            if (r.bossBeaten) break
                        }
                        if (r.bossBeaten || r.leftDungeon) continue
                        r.searched += "map ${r.map + 1}: step '$step' found no boss at or above the spot: walked to look for it"
                        Trail.missing(ctx, "map ${r.map + 1}: no boss at or above the spot of '$step'", r.trailFields())
                    }
                    for (i in 0 until BOSS_STEPS) {
                        FieldCheck.clear(ctx, "walking to the boss")
                        if (bossGate(r)) { fight(r); break }
                        if (fight(r) && r.bossBeaten) break
                        if (openBubble(r) && r.bossBeaten) break
                        if (i == BOSS_STEPS / 2) {
                            dir = -dir
                            r.searched += "map ${r.map + 1}: step '$step' found no boss that way: looked for it on the way back"
                        }
                        Stick.walk(ctx, dir, 800)
                        ctx.wait(0.5)
                    }
                }
                // "chest L": walk that way in short steps until the chest's "!" shows (drawn small on a
                // zoomed-out map) and open it. The boss's question first means the chest was passed: No, and
                // back the other way
                "CHEST" -> {
                    var dir = if (parts.getOrNull(1)?.uppercase() == "R") 1.0 else -1.0
                    var turned = false
                    // "chest L 2000": one walk of that many ms first, short of the chest, then the short steps
                    parts.getOrNull(2)?.toLongOrNull()?.let { ms0 ->
                        Stick.walk(ctx, dir, ms0); ctx.wait(0.6)
                    }
                    for (i in 0 until 24) {
                        FieldCheck.clear(ctx, "walking to a chest")
                        if (openBubble(r, small = true)) break
                        val lines = ctx.readText()
                        if (lines.any { val t = Ocr.norm(it.text); "major trial" in t || "proceed" in t }) {
                            lines.firstOrNull { Ocr.norm(it.text) == "no" }?.let { ctx.tapExact(it.center); ctx.wait(1.5) }
                            if (turned) break
                            MacroLog.i("step chest: at the boss's question, no \"!\" on the way: back the other way")
                            r.searched += "map ${r.map + 1}: step '$step' passed the chest: looked for it on the way back"
                            dir = -dir; turned = true
                            continue
                        }
                        Stick.walk(ctx, dir, 400)
                        ctx.wait(0.6)
                    }
                    r.ledger.why(r.map, "chest", null, "step '$step': no chest \"!\" with an \"Obtained\" message on the walk" +
                        (if (turned) ", also walked back after the boss's question" else ""))
                }
                // "to x y": walk to a spot of this map's stored streets by the area map (stairs included)
                "TO" -> {
                    val x = parts.getOrNull(1)?.toDoubleOrNull()
                    val y = parts.getOrNull(2)?.toDoubleOrNull()
                    val l = ms.layout
                    if (x != null && y != null && l != null) searchWalk(r, l, Point(x, y), "walking to the step's spot ${fmt(Point(x, y))}", planned = true)
                    else MacroLog.i("step to: no spot or no streets")
                }
                // "gate": a "!" that asks to travel on and uses up an item ("Go to <map>? ... *Uses 1 <item>."
                // Yes). Without the item ("Not enough <item>" | Cancel) the box is closed with Back (never a
                // tap there) and the run stops
                "GATE" -> {
                    var b: Match? = null
                    val until = System.currentTimeMillis() + 6000
                    while (b == null && System.currentTimeMillis() < until) { ctx.refresh(); b = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE); if (b == null) ctx.wait(0.4) }
                    if (b == null) { MacroLog.i("step gate: no \"!\" here"); continue }
                    ctx.tap(b); ctx.wait(1.2)
                    val text = ctx.readText().joinToString(" ") { it.text }
                    MacroLog.i("gate: ${text.take(120)}")
                    if ("not enough" in Ocr.norm(text)) {
                        // Back does not close this box and the purchase guard refuses a tap on its Cancel:
                        // the user closes it
                        ctx.stop("the way on needs an item you don't have: '${text.take(100)}'. Tap Cancel on the box, " +
                            "then buy the item yourself (the macro never spends Sea-Drifts)")
                    }
                    answerExitQuestion(r)
                    r.expect = r.map + 1; r.moved = true
                    return
                }
                // "yes": the travel question a flick just opened ("Go to <map>? ... No / Yes"): Yes, and the
                // next map follows
                "YES" -> {
                    answerExitQuestion(r)
                    r.expect = r.map + 1; r.moved = true
                    return
                }
                // "ask": tap the "!" nearby and leave what it opens (a menu, a question) on screen for the
                // next steps ("bubble" would tap it away); up to 8 s for the "!" to show
                "ASK" -> {
                    var tapped = false
                    var listAlready = false
                    var nudged = 0
                    val until = System.currentTimeMillis() + 8000
                    while (System.currentTimeMillis() < until) {
                        ctx.refresh()
                        val b = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                        if (b != null) { ctx.tap(b); tapped = true; break }
                        // the exit's destination list can already be open (the "!" was pressed by the walk): read the list, not the "!"
                        if (destinationListOpen(ctx)) { tapped = true; listAlready = true; break }
                        // a walk to the exit can stop short of the thing (the map's exit spot is approximate): pushes toward it, longer each time
                        val side = r.exitSide ?: ms.exit?.let { if (it.x > 0.5) 0.6 else 0.4 }
                        if (side != null && until - System.currentTimeMillis() < 6000) {
                            Stick.walk(ctx, (side - 0.5) / 0.1, (400L + 300L * nudged).coerceAtMost(1500L))
                            nudged++
                        }
                        ctx.wait(0.4)
                    }
                    // one last look after the last push: the "!" can show only now
                    if (!tapped) {
                        ctx.wait(0.8)
                        FieldCheck.clear(ctx, "step ask", deep = true)
                        ctx.refresh()
                        val b = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                        if (b != null) { ctx.tap(b); tapped = true }
                        else if (destinationListOpen(ctx)) { tapped = true; listAlready = true }
                    }
                    if (listAlready) MacroLog.i("step ask: the destination list is already open")
                    if (nudged > 0) MacroLog.i("step ask: pushed toward the exit $nudged times to reach the \"!\"")
                    if (!tapped) { r.searched += "map ${r.map + 1}: step 'ask': no \"!\" here"; MacroLog.i("step ask: no \"!\" here after ${nudged} pushes; the screen reads: ${seen(ctx).take(140)}") }
                    ctx.wait(1.5)
                    // weeds (or the like) standing in front of the thing: the item cuts them at no cost, then the thing's own "!" again
                    for (again in 0 until 3) {
                        val q = Ocr.norm(seen(ctx))
                        if (!("cut the" in q)) break
                        if (tapText(r, "Yes", exact = true, tries = 3) == null) break
                        MacroLog.i("step ask: the way was blocked, cut ($q)")
                        r.unblocked += "weeds before the ask"
                        ctx.wait(2.0)
                        Stick.walk(ctx, if ((ms.exit?.x ?: 0.0) > 0.5) 1.0 else -1.0, 900); ctx.wait(0.8)
                        ctx.refresh()
                        val b2 = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                        if (b2 != null) { ctx.tap(b2); ctx.wait(1.5) }
                    }
                    // "ask which movie world": a "!" that says something else is cancelled and the party steps right, then left, to
                    // make another bubble the nearest
                    val needle = Ocr.norm(parts.drop(1).joinToString(" "))
                    if (needle.isNotBlank()) {
                        // search first the way the last walk step went (not always right)
                        var dirN = r.lastWalkDir ?: 1.0
                        for (tryN in 0 until 8) {
                            if (needle in Ocr.norm(seen(ctx))) break
                            MacroLog.i("step ask: that \"!\" is not the one asked for (${seen(ctx).take(60)}), cancelled and a step ${if (dirN > 0) "right" else "left"}")
                            // a shop list has no Cancel: its X (top right) closes it
                            val shopScreen = Ocr.norm(seen(ctx)).let { "souvenir shop" in it || "no items available" in it }
                            if (shopScreen) { ctx.tap(Point(0.88, 0.03)); ctx.wait(1.5) }
                            else { tapText(r, "Cancel", exact = true, tries = 2); ctx.wait(1.0) }
                            Stick.walk(ctx, dirN, 700); ctx.wait(0.6)
                            if (tryN == 3) dirN = -dirN
                            ctx.refresh()
                            val b3 = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                            if (b3 != null) { ctx.tap(b3); ctx.wait(1.5) }
                        }
                    }
                    // the next step picks a destination: the ask must show the destination list. Any other box (a reward, a Mimic's talk, a
                    // shop) is closed and the "!" asked again after a push toward the exit, never answered blind (AGENTS.md 6.4, user rule 12-15)
                    if (steps.getOrNull(stepIdx + 1)?.trim()?.startsWith("text", ignoreCase = true) == true && !listAlready && needle.isBlank()) {
                        var shown = destinationListOpen(ctx)
                        var again = 0
                        while (!shown && again < 3) {
                            again++
                            MacroLog.i("step ask: not the destination list (${seen(ctx).take(80).ifBlank { "nothing read" }}): closed, a push toward the exit and the \"!\" asked again ($again of 3)")
                            tapText(r, "Cancel", exact = true, tries = 1) ?: run { talkThrough(r, max = 6) }
                            ctx.wait(1.0)
                            Stick.walk(ctx, ((r.exitSide ?: ms.exit?.let { if (it.x > 0.5) 0.6 else 0.4 } ?: 0.5) - 0.5) / 0.1, (500L * again).coerceAtMost(1200L)); ctx.wait(0.6)
                            ctx.refresh()
                            (ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE))?.let { ctx.tap(it); ctx.wait(1.5) }
                            shown = destinationListOpen(ctx)
                        }
                        if (!shown) {
                            r.searched += "map ${r.map + 1}: step 'ask': the \"!\" nearest the party did not open the destination list after $again tries; the destination was not chosen blind"
                            MacroLog.i("step ask: the destination list never showed: the next text step is skipped (no blind taps)")
                            skipNextText = true
                        }
                    }
                    MacroLog.i("ask: ${seen(ctx).take(160)}")
                }
                // "text Research Lab": tap the on-screen text that reads like that (a menu entry), up to 5 s
                "TEXT" -> {
                    if (skipNextText) { skipNextText = false; continue }
                    // "text $world": the macro's option `world` (default Secret Factory)
                    val asked = parts.drop(1).joinToString(" ")
                    val want = if (asked != "\$world") asked else
                        (ctx.params["world"]?.trim()?.ifBlank { null } ?: DEFAULT_WORLD).also { MacroLog.i("world: $it") }
                    if (tapText(r, want, tries = 5) == null) {
                        // another world than the default has its own maps: never go on into a world that was not chosen
                        if (asked == "\$world" && !want.equals(DEFAULT_WORLD, ignoreCase = true)) {
                            val shown = seen(ctx)
                            tapText(r, "Cancel", exact = true, tries = 2)
                            Trail.missing(ctx, "map ${r.map + 1}: the portal's list has no $want", r.trailFields())
                            ctx.stop("${r.spec.name}: \"$want\" was not in the portal's list (${shown.take(140)}): cancelled, no world entered; go on by hand (the key is spent)")
                        }
                        r.searched += "map ${r.map + 1}: step '$step': text not on screen"
                        MacroLog.i("step text: '$want' not on screen: ${seen(ctx)}")
                    }
                    ctx.wait(1.5)
                }
                // "shop Souvenir Pass": the Souvenir Shop's "!" (nearest bubble), the shop's item for Toto Medals
                // (an allowed spend: the user's rule, AGENTS.md 5.3). Skipped when the Pass is held or the shop shows
                // anything but Toto Medals as the price; the run goes on without it and says so. Medals spent are logged
                // and told in the run outcome (docs/knowledge-base/dungeons/toto-theater-world.md)
                "SHOP" -> {
                    val item = parts.drop(1).joinToString(" ").ifBlank { "Souvenir Pass" }
                    // the macro's option `buy_pass` (default on): off = the shop is not visited
                    if (ctx.params["buy_pass"]?.trim()?.lowercase() in setOf("0", "false", "no", "off", "n")) {
                        MacroLog.i("shop: the option buy_pass is off: the $item is not bought")
                        r.searched += "map ${r.map + 1}: $item not bought (option buy_pass is off)"
                        continue
                    }
                    // the portal's and the guide's "!" stand beside the shop's: one that asks something else is cancelled and the
                    // party steps a little (right first, then left) to make another bubble the nearest
                    var shopOpen = false
                    var nudge = 1.0
                    val tried = mutableListOf<String>()
                    for (attempt in 0 until 8) {
                        var b: Match? = null
                        val until = System.currentTimeMillis() + 4000
                        // the menu buttons' own "!" badges (bottom left) are not field bubbles; a shop box that is already open is the shop
                        fun fieldBubble(): Match? = (ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE))?.takeIf { !(it.center.x < 0.45 && it.center.y > 0.8) }
                        while (b == null && System.currentTimeMillis() < until) {
                            ctx.refresh()
                            val open = Ocr.norm(ctx.readText().joinToString(" ") { it.text })
                            if ("souvenir shop" in open || "required materials" in open || "welcome to the" in open) { shopOpen = true; break }
                            b = fieldBubble()
                            if (b == null) ctx.wait(0.4)
                        }
                        if (shopOpen) break
                        if (b == null) {
                            // no "!" in reach: a step the other way (right first, then left) brings one into reach
                            MacroLog.i("shop: attempt ${attempt + 1}: no \"!\" on screen, a step ${if (nudge > 0) "right" else "left"}")
                            tried += "no \"!\" ${if (nudge > 0) "right" else "left"}"
                            Stick.walk(ctx, nudge, 400); ctx.wait(0.6)
                            if (attempt % 2 == 1) nudge = -nudge
                            continue
                        }
                        ctx.tap(b); ctx.wait(1.0)
                        // the box types its text in: read until it stops changing (a read at one fixed moment saw an unread box, 12-22)
                        val first = Ocr.norm(stableText(ctx, maxMs = 3500, gapS = 0.4))
                        // the shop opens with its welcome line or its list; any other box is another "!" (portal, guide, a Sam): cancelled
                        if ("souvenir shop" in first || "required materials" in first || "souvenir pass" in first || "welcome" in first) {
                            shopOpen = true
                            break
                        }
                        MacroLog.i("shop: attempt ${attempt + 1}: that \"!\" is not the shop (${first.take(60).ifBlank { "nothing read" }}), cancelled and a step ${if (nudge > 0) "right" else "left"}")
                        tried += first.take(40).ifBlank { "unread box" }
                        tapText(ctx, "Cancel", exact = true, tries = 2); ctx.wait(1.0)
                        Stick.walk(ctx, nudge, 400); ctx.wait(0.6)
                        if (attempt % 2 == 1) nudge = -nudge
                    }
                    if (shopOpen && tried.isNotEmpty()) r.searched += "map ${r.map + 1}: the shop's \"!\" was found only after ${tried.size} tries (${tried.joinToString("; ").take(120)}): the recorded steps did not stop at it"
                    if (!shopOpen) { MacroLog.i("step shop: no shop \"!\" found after ${tried.size} tries (${tried.joinToString("; ")}); the screen reads: ${seen(ctx).take(100)}"); r.searched += "map ${r.map + 1}: the shop's \"!\" was not found (${tried.joinToString("; ").take(120)}), $item not bought"; continue }
                    // the welcome line, then the item list
                    for (i in 0 until 4) {
                        val t = Ocr.norm(ctx.readText().joinToString(" ") { it.text })
                        if ("required materials" in t) break
                        ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
                    }
                    val shown = ctx.readText()
                    val all = Ocr.norm(shown.joinToString(" ") { it.text })
                    MacroLog.i("shop: ${all.take(160)}")
                    // the Toto Medals held (the "Held" after "Required materials", read right on the phone 2026-12-07): the Pass costs 10, so
                    // fewer than that is not bought (the game would refuse too); a count that could not be read leaves the game's own check
                    val medals = Regex("held:?\\s*(\\d+)").find(all.substringAfter("required materials", ""))?.groupValues?.get(1)?.toIntOrNull()
                    medals?.let { MacroLog.i("shop: Toto Medals held: $it (the Pass costs 10)") }
                    // the item's name and its exact price, or nothing is bought: the shop may show another item (AGENTS.md 5.3)
                    val wrong = ShopOffer.refusal(all, item, 10)
                    // the item's own "Held" count stands above "Required materials"; the "Held" below it is the Toto Medals
                    val held = Regex("held:?\\s*(\\d+)").find(all.substringBefore("required materials"))?.groupValues?.get(1)?.toIntOrNull()
                    when {
                        buyWords(ctx).any { it in all } || Game.of(ctx).premiumWords.any { it in all } -> {
                            MacroLog.i("shop: the price is not Toto Medals only, nothing bought")
                            r.searched += "map ${r.map + 1}: $item not bought (the shop's price was not Toto Medals only)"
                        }
                        held != null && held > 0 && Ocr.norm(item) in all -> MacroLog.i("shop: $item already held ($held)")
                        wrong != null -> {
                            MacroLog.i("shop: $wrong: nothing bought, the shop is closed")
                            r.searched += "map ${r.map + 1}: $item not bought ($wrong)"
                        }
                        medals != null && medals < 10 -> {
                            MacroLog.i("shop: only $medals Toto Medals held, the $item costs 10: not bought")
                            r.searched += "map ${r.map + 1}: $item not bought (only $medals Toto Medals held, it costs 10)"
                        }
                        else -> if (tapText(ctx, "Exchange", exact = true, tries = 2) != null) {
                            ctx.wait(1.5)
                            val q = ctx.readText()
                            val qt = Ocr.norm(q.joinToString(" ") { it.text })
                            MacroLog.i("shop: after Exchange: ${qt.take(140)}")
                            // the confirmation box ("Confirm Exchange ... Cancel / Exchange"): the box's own Exchange button is the one
                            // right of Cancel and above the list's Exchange button; it names the item and asks nothing else
                            val yes = q.firstOrNull { Ocr.norm(it.text) == "yes" }
                            val confirm = q.filter { Ocr.norm(it.text) == "exchange" && it.center.y < 0.8 && it.center.x > 0.5 }.maxByOrNull { it.center.x }
                            val okToPay = Game.of(ctx).premiumWords.none { it in qt } && buyWords(ctx).none { it in qt }
                            var paid = false
                            // the box must name the whole item (the shop's own title behind it shares its first word)
                            val named = Ocr.norm(item) in qt
                            if (okToPay && named && "confirm exchange" in qt && confirm != null) { ctx.tapExact(confirm.center); ctx.wait(1.5); paid = true }
                            else if (okToPay && named && yes != null && "toto medal" in qt) { ctx.tapExact(yes.center); ctx.wait(1.5); paid = true }
                            if (paid) {
                                r.shopSpent += "$item for 10 Toto Medals"
                                MacroLog.i("shop: $item exchanged for Toto Medals")
                            } else {
                                r.searched += "map ${r.map + 1}: $item was not bought (the exchange box was not recognised)"
                                MacroLog.i("shop: the exchange box was not recognised, nothing bought")
                            }
                            // the "Exchange was completed" box: its OK button
                            if (paid) { tapText(ctx, "OK", exact = true, tries = 3); ctx.wait(1.0) }
                        } else MacroLog.i("shop: no Exchange button on screen")
                    }
                    // the shop's X (top right), then the field
                    ctx.tap(Point(0.88, 0.03)); ctx.wait(1.5)
                    ctx.refresh()
                    if (ctx.find("field_menu_button") == null) { ctx.tap(Point(0.88, 0.03)); ctx.wait(1.5) }
                }
                // "leave": at the exit door, press the "!" bubbles in turn: the mission swap machine's box is cancelled,
                // the door's question gets Yes. Nudges the party a little between presses so the other bubble is the nearest
                "LEAVE" -> {
                    var left = false
                    // the book first: a mission not done keeps the door locked, so the run stops with the count instead of trying the door
                    val book = readBook(r)
                    if (book?.done != null && book.needed != null) {
                        r.missionN = book.done; r.missionNeeded = book.needed
                        if (book.needed > 0 && book.done < book.needed) {
                            r.discovered += "mission not done at the exit: ${missionProgress(r)}"
                            ctx.stop("${r.spec.name}: mission not done at the exit, ${missionProgress(r)}: the door stays locked. Finish the mission by hand (the key is spent)")
                        }
                    }
                    var dir = -1.0
                    var pedestalTalks = 0
                    var locked = 0
                    // the west end first: the Sams stand east of the door
                    Stick.walk(ctx, -1.0, 2500); ctx.wait(0.8)
                    leave@ for (i in 0 until 16) {
                        fight(r)
                        ctx.wait(0.5)
                        ctx.refresh()
                        // the nearest "!" is pressed and told by its words (read until they stop typing), never by where it sits
                        // (docs/knowledge-base/dungeons/toto-theater-world.md)
                        val b = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                        if (b == null) {
                            FieldCheck.clear(ctx, "leave", deep = true)
                            Stick.walk(ctx, dir, 250); dir = -dir; continue
                        }
                        val text = pressBubble(r, b, maxMs = 4500, gapS = 0.5)
                        val norm = Ocr.norm(text)
                        MacroLog.i("leave: \"!\" says: ${text.take(140)}")
                        when {
                            "return to the spacetime rift" in norm || "leave the dungeon" in norm || "which movie world" in norm -> {
                                if ("leave the dungeon" !in norm) { ctx.tap(Point(0.5, 0.15)); ctx.wait(1.0) }
                                if (tapText(r, "Yes", exact = true, tries = 3) != null) { left = true; r.leftDungeon = true; MacroLog.i("leave: the dungeon is left"); break@leave }
                            }
                            // the locked door's own words: the mission is not done (the book is read again for the count)
                            "clear the mission" in norm || "unlock it" in norm || "path leading to the exit" in norm -> {
                                ctx.tap(Point(0.5, 0.85)); ctx.wait(0.8)
                                if (++locked >= 2) {
                                    val b2 = readBook(r)
                                    if (b2?.done != null && b2.needed != null) { r.missionN = b2.done; r.missionNeeded = b2.needed }
                                    r.discovered += "the exit door is locked: ${missionProgress(r)}"
                                    ctx.stop("${r.spec.name}: the exit door is locked (\"Clear the mission to unlock it\"), ${missionProgress(r)}. Finish the mission by hand (the key is spent)")
                                }
                            }
                            else -> {
                                // not the door: the swap pedestal (its box is cancelled by talkThrough, nothing is spent). Talk through
                                // it, wait for the field (a drag while a text box is open does nothing), then a step east to the door
                                if (++pedestalTalks > 3) {
                                    r.discovered += "the exit door was not found: only the pedestal answered"
                                    ctx.stop("${r.spec.name}: the exit door was not found after ${pedestalTalks - 1} tries (only the mission swap pedestal answered): leave by hand (the run is otherwise done)")
                                }
                                talkThrough(r, 40)
                                for (k in 0 until 4) { if (waitForField(ctx, 4)) break; ctx.tap(Point(0.5, 0.85)); ctx.wait(0.8) }
                                // the door's "!" is ~0.27 of the width east of the pedestal's (seen 2026-12-06): a step east
                                Stick.walk(ctx, 1.0, 1100); ctx.wait(0.5); dir = 1.0
                                continue@leave
                            }
                        }
                        Stick.walk(ctx, dir, 250); dir = -dir
                    }
                    if (!left) MacroLog.i("leave: no exit door answered")
                }
                // "tap 0.59 0.28": tap a fixed screen spot (fractions), for a "!" that sits next to another one
                "TAP" -> {
                    val x = parts.getOrNull(1)?.toDoubleOrNull(); val y = parts.getOrNull(2)?.toDoubleOrNull()
                    if (x == null || y == null) MacroLog.i("step '$step': needs x and y") else { ctx.tap(Point(x, y)); ctx.wait(1.5) }
                    MacroLog.i("tap: ${seen(ctx).take(160)}")
                }
                // "ok": tap away a toast or a box (the dialog's lower middle)
                "OK" -> { ctx.tap(Point(0.5, 0.85)); ctx.wait(0.8) }
                // "wait 2.5"
                "WAIT" -> ctx.wait(parts.getOrNull(1)?.toDoubleOrNull() ?: 1.0)
                // "mission": reads the mission book (rightmost of the item bar); a mission that is not the
                // medal search stops the run and says so (the other kinds are not built yet)
                "MISSION" -> missionRead(r)
                "U" -> AreaNav.flick(ctx, up = true)
                "D" -> AreaNav.flick(ctx, up = false)
                // "up" / "down": a flick on a stair, then on as soon as the picture holds still (at most 2.5 s)
                "UP" -> AreaNav.flickSettled(ctx, up = true)
                "DOWN" -> AreaNav.flickSettled(ctx, up = false)
                // "settle": a fade to another map is over when the field shows (the next map's title is read by the loop)
                "SETTLE" -> { ctx.wait(1.0); waitForField(ctx, 8) }
                // "door L": walk that way until a "!" shows, press it and answer Yes to its question (a room's way on)
                "DOOR" -> {
                    wayOn(r, if (parts.getOrNull(1)?.uppercase() == "R") 1.0 else -1.0)
                    return
                }
                // "sacks" / "waves": the trap room's sacks in their stored order, then its enemies until the boss or the stair
                "SACKS" -> openSacks(r, trapRoom(r, ms))
                "WAVES" -> fightWaves(r, trapRoom(r, ms))
                // "painting": walk to the chosen painting and take on its trial
                "PAINTING" -> { painting(r); return }
                // "sector": the combat areas round an entrance, then the boss
                "SECTOR" -> { lostSector(r); return }
                // "rucyana_entrance": the room before the one large map: its door asks, Yes, and the map follows
                "RUCYANA_ENTRANCE" -> {
                    rucyanaEntrance(r)
                    if (r.partEnd) return
                }
                // "rucyana": the whole run of the one large map with several layouts
                "RUCYANA" -> {
                    rucyana(r)
                    if (r.partEnd) return
                }
                // "corner hologram=Southeast medal=Northwest chests=Northwest": the warp statue's entry for the mission (the corner
                // nearest its first target); else a corner the list does show, in the step's order. None: stop
                "CORNER" -> {
                    val byMission = parts.drop(1).mapNotNull { p -> p.split("=", limit = 2).takeIf { it.size == 2 } }.associate { it[0].lowercase() to it[1] }
                    val want = byMission[r.mission ?: ""] ?: "Northwest"
                    MacroLog.i("corner: the mission is ${r.mission ?: "unknown"}: the statue's $want entry")
                    var chosen = if (tapText(r, want, tries = 5) != null) want else null
                    if (chosen == null) chosen = (byMission.values + CORNERS).distinct().filter { it != want }.firstOrNull { tapText(r, it, tries = 1) != null }
                    if (chosen == null) {
                        Trail.missing(ctx, "map ${r.map + 1}: no corner entry in the statue's list", r.trailFields())
                        ctx.stop("${r.spec.name}: the statue's list shows no corner entry (${seen(ctx).take(140)}): go on by hand (the key is spent)")
                        return
                    }
                    if (chosen != want) r.searched += "map ${r.map + 1}: the statue's $want entry was not on screen, $chosen taken"
                    r.corner = chosen
                    ctx.wait(1.0)
                }
                // "sams": the Lab's fixed walk: east from the exit door pressing each Souvenir Sam's "!" (the swap pedestal's box cancelled),
                // then back west to the door, then Yes
                "SAMS" -> {
                    if (ms.samTour != null) labSamTour(r, ms.samTour) else labSams(r)
                    if (r.leftDungeon) return
                    // the steps would start again at the next title read, over and over: stop instead, told in the outcome
                    ctx.stop("${r.spec.name}: the exit door was not reached after the Lab's Sams (${r.sams.size} noted). Leave by the door's \"!\" by hand (the key is spent)")
                    return
                }
                "L", "R" -> {
                    val ms2 = parts.getOrNull(1)?.toLongOrNull() ?: 500
                    Stick.walk(ctx, if (parts[0].uppercase() == "L") -1.0 else 1.0, ms2)
                    r.lastWalkDir = if (parts[0].uppercase() == "L") -1.0 else 1.0
                    ctx.wait(0.5)
                }
                else -> MacroLog.i("unknown step '$step'")
            }
            fight(r)
            if (r.bossBeaten || r.leftDungeon) return
        }
        // the next map may share this one's title: the next one is expected
        if (last) { r.expect = r.map + 1; r.moved = true }
    }

    // --- the one large map with several layouts (Rucyana.kt) ----------------------------

    private class Placed(val variant: Rucyana.Variant, val map: MapSpec, val corner: Int) {
        /** The enemies still standing in a street (fought once, gone for the run). */
        val alive = variant.blockers.toMutableList()
    }

    /**
     * The step "rucyana_entrance": the room before the map. Its streets are not stored: the party walks one way, then the
     * other, taps the door sign when it shows and reads what opened (else a "!", until one is the trader's). Only the door's question (no way back) is answered Yes; the rest is closed.
     */
    private fun rucyanaEntrance(r: Run) {
        val ctx = r.ctx
        if ((r.parts?.from ?: 0) > 0) ctx.stop("failed: part run: the party is still in the entrance room: start with from = 1 (entrance)")
        if (r.doorAnswered) rucyanaStuck(r, "the entrance door was answered but the map did not follow")
        task(r, "Looking for the entrance door")
        var dir = -1.0
        var trader = false
        for (step in 0 until ENTRANCE_STEPS) {
            fight(r)
            ctx.refresh()
            // the door shows a door sign; the trader's "!" is pressed once at most
            val sign = ROOM_SIGNS.firstNotNullOfOrNull { ctx.find(it) }
            val words = if (sign != null) wordsAfter(r, sign) else if (!trader) pressForWords(r) else null
            if (words != null) {
                if (Rucyana.box(words, AreaNav.spends(words)) == Rucyana.Box.ENTRANCE) {
                    if (tapText(r, "Yes", exact = true, tries = 3) == null) rucyanaStuck(r, "the door's question shows no Yes")
                    r.doorAnswered = true
                    ctx.wait(2.0)
                    waitForField(ctx, 15)
                    if ((r.parts?.to ?: Rucyana.PARTS.lastIndex) == 0) {
                        r.partEnd = true
                        MacroLog.status("${r.spec.name}: part run done, stopped after 'entrance'")
                    }
                    return
                }
                if (AreaNav.spends(words)) trader = true
                closeBox(r, AreaNav.spends(words))
            }
            if (step == ENTRANCE_STEPS / 3) dir = 1.0
            Stick.walk(ctx, dir, TELEPORT_HOLD)
            ctx.wait(0.4)
        }
        rucyanaStuck(r, "the entrance door's sign was not found")
    }

    /**
     * The step "rucyana", by its parts (`from` / `to`, [Rucyana.PARTS]): the exit's inscription; the middle teleporter to a
     * corner; the layout told by where the party lands; every outer chest in the stored order (with the Picture Room's
     * statues when it is to be opened), then what the inscription asks for; back through the corner's teleporter; the
     * Treasure Room; the Picture Room; out by the exit. An exit that stays locked ends
     * the run inside, with the reason.
     */
    private fun rucyana(r: Run) {
        val ctx = r.ctx
        val from = r.parts?.from ?: 0
        val to = r.parts?.to ?: Rucyana.PARTS.lastIndex
        fun ends(part: Int): Boolean {
            if (part < to) return false
            r.partEnd = true
            MacroLog.status("${r.spec.name}: part run done, stopped after '${Rucyana.PARTS[part].first()}'")
            return true
        }
        var landed: Point? = null
        var asked: Rucyana.Condition? = null
        val pictureOption = ctx.params["picture_room"] ?: "exit"
        if (from <= 1) {
            asked = readInscription(r)?.let { Rucyana.condition(it) }
            if (asked == null) r.searched += "map ${r.map + 1}: the exit's condition was not read before the teleporter"
            upToTeleporter(r)
            landed = takeTeleporter(r, fromCentre = true)
            if (ends(1)) return
        }
        if (from <= 3) {
            val placed = placeLayout(r, landed)
            if (from <= 2) {
                outerChests(r, placed, Rucyana.wantsPicture(pictureOption, asked))
                if (!r.dry) asked?.let { meetCondition(r, placed, it) }
                if (ends(2)) return
            }
            backToMiddle(r, placed)
            if (ends(3)) return
            downToExit(r)
        }
        val host = rucyanaHost(r)
        if (r.dry) ctx.stop("${r.spec.name}: dry run done at the exit, party still inside")
        if (from <= 4) {
            val words = readInscription(r)
            MacroLog.i("the inscription: ${words?.take(160) ?: "not found"}")
            if (asked == null) asked = words?.let { Rucyana.condition(it) }
            if (ends(4)) return
        }
        if (from <= 5) {
            Rucyana.treasure(host)
            if (ends(5)) return
        }
        if (from <= 6) {
            if (Rucyana.wantsPicture(pictureOption, asked, startsThere = from == 6)) {
                task(r, "Taking the stairs up to the Picture Room's street")
                // no stair met: the party stands there already
                stair(r, up = true)
                Rucyana.picture(host)
            } else if (from == 6) r.searched += "map ${r.map + 1}: the Picture Room is left out (the option Picture room is off)"
            if (ends(6)) return
        }
        downFromGearRow(r)
        val words = readInscription(r) ?: rucyanaStuck(r, "the exit's inscription was not found")
        val now = Rucyana.condition(words)
        if (now != Rucyana.Condition.OPEN) ctx.stop("${r.spec.name}: stopped at the exit, still locked: \"${words.take(120)}\"" +
            (if (now != Rucyana.Condition.DARKNESS) "" else if (pictureOption == "off") " (the option Picture room is off)"
            else " (the Darkness of Treasure was not beaten)") +
            "; chests ${r.chestsDone}/${r.chestsTotal}, ${r.blockersFought} blocking enemies fought; party still inside")
        Rucyana.leave(host)
    }

    /** The outer stops the exit's condition takes, after the chest tour. Only the Ruins Undead one was seen on the phone. */
    private fun meetCondition(r: Run, placed: Placed, condition: Rucyana.Condition) {
        if (condition == Rucyana.Condition.UNDEAD) {
            while (r.blockersFought < Rucyana.UNDEAD_NEEDED) {
                val here = partySeen(r, "where the hunt for Ruins Undead starts") ?: return
                val at = placed.alive.minByOrNull { AreaNav.pathCost(cutKnown(r, placed.map.layout!!), here, it) } ?: return
                placed.alive.remove(at)
                r.pos = here; r.planPos = here
                engage(r, placed, Rucyana.Blocker(at, if (at.x >= here.x) 1.0 else -1.0))
            }
            return
        }
        val stops = Rucyana.stops(placed.variant, condition)
        if (stops.isEmpty()) return
        r.searched += "map ${r.map + 1}: the exit asks for ${condition.name.lowercase()}: these steps were never run on the phone"
        for (spot in stops) {
            val here = partySeen(r, "where the walk for the exit's condition starts") ?: rucyanaStuck(r, "the party is not on the area map")
            r.pos = here; r.planPos = here
            if (condition == Rucyana.Condition.ROLLERS) {
                engage(r, placed, Rucyana.Blocker(spot, if (spot.x >= here.x) 1.0 else -1.0))
                continue
            }
            task(r, "Walking to what the exit asks for (${condition.name.lowercase()})")
            walkOuter(r, placed, spot)
            for (step in 0 until 3) {
                // the "!" at the spot, then a little to either side of it
                if (step > 0) { Stick.walk(r.ctx, if (step == 1) -1.0 else 1.0, TELEPORT_HOLD * step); r.ctx.wait(0.4) }
                fight(r)
                val words = pressForWords(r) ?: continue
                if (condition == Rucyana.Condition.SWITCHES && "switch" in Ocr.norm(words) && !AreaNav.spends(words))
                    tapText(r, "Yes", exact = true, tries = 1)
                closeBox(r, AreaNav.spends(words))
                fight(r)
            }
        }
    }

    /** Walks to [goal] in the outer area, fighting the enemies on the way. */
    private fun walkOuter(r: Run, placed: Placed, goal: Point) {
        clearWay(r, placed, goal)
        val leg = plannedLeg(r, placed.map, goal, "outer stop")
        if (leg != null) walkLeg(r, placed.map, leg, goal) else searchWalk(r, placed.map.layout!!, goal, "an outer stop (no stored way)")
        fight(r)
    }

    private fun rucyanaHost(r: Run) = object : Rucyana.Host {
        private val ctx = r.ctx
        override fun task(text: String) { task(r, text) }
        override fun note(text: String) { r.searched += "map ${r.map + 1}: $text" }
        override fun missing(what: String) { r.searched += "map ${r.map + 1}: $what"; Trail.missing(ctx, "map ${r.map + 1}: $what", r.trailFields()) }
        override fun stuck(what: String): Nothing = rucyanaStuck(r, what)
        override fun walk(dir: Double, ms: Long) { Stick.walk(ctx, dir, ms); ctx.wait(0.5); fight(r) }
        override fun flick(up: Boolean): Boolean {
            val before = partySeen(r, "before the stairs") ?: return false
            AreaNav.flick(ctx, up)
            fight(r)
            val now = partySeen(r, "did the flick take the stairs") ?: return false
            return if (up) now.y < before.y - 0.04 else now.y > before.y + 0.04
        }
        override fun press(): String? {
            var words = pressForWords(r) ?: return null
            // the banner can come later than the first steady read, which then holds only the field's own words
            val until = System.currentTimeMillis() + BANNER_MS
            while (Ocr.norm(words).let { it.isBlank() || "menu" in it && "obtained" !in it } && System.currentTimeMillis() < until) {
                ctx.wait(0.3)
                words = ctx.readText().joinToString(" ") { it.text }
            }
            if ("obtained" in Ocr.norm(words)) {
                noteItems(r, ctx.readText())
                ctx.tap(Point(0.5, 0.75)); ctx.wait(0.5)
            }
            return words
        }
        override fun close() { closeBox(r) }
        override fun sign(below: Boolean, seconds: Double): Match? = roomSign(r, inside = below, seconds = seconds)
        override fun waitForField(seconds: Int) { AnotherDungeon.waitForField(ctx, seconds) }
        override fun confirmLeave(): Boolean = answerPortal(r, ctx.readText()) && r.leftDungeon
        override fun bubbles(): List<Match> = allBubbles(r)
        override fun open(mark: Match): String = wordsAfter(r, mark)
        override fun read(): String = ctx.readText().joinToString(" ") { it.text }
        override fun tap(p: Point) { ctx.tap(p) }
        override fun pause(seconds: Double) { ctx.wait(seconds) }
        override fun cancel(): Boolean = (tapText(r, "Cancel", exact = true, tries = 3) != null).also { ctx.wait(1.0) }
        override fun knowsStar(): Boolean = starTemplate(r) != null
        override fun star(): Match? {
            ctx.wait(0.5)
            val frame = ctx.refresh()
            return starTemplate(r)?.match(frame.gray)
        }
        override fun bossNext() { r.bossNext = true }
        override fun fight(): Boolean {
            val won = r.fightsWon
            fight(r)
            return r.fightsWon > won
        }
        override fun confirmBoss(words: String): Boolean {
            val t = Ocr.norm(words)
            if ("major trial" !in t && "proceed" !in t || AreaNav.spends(words) || Price.refuses(t)) return false
            return tapText(r, "Yes", exact = true, tries = 3) != null
        }
    }

    /**
     * The star beside a portrait box's starred picture. The phone's own saved picture of it is searched over all of the
     * box's buttons (its stored region is round one button only); without one, a shipped picture of that name.
     */
    private fun starTemplate(r: Run): Template? {
        val stored = r.ctx.vision.library.templates[STAR] ?: return null
        val own = r.ctx.userTemplates?.let { java.io.File(it, "$STAR.png") }?.takeIf { it.isFile }
            ?: return stored.takeIf { it.available }
        val image = org.opencv.imgcodecs.Imgcodecs.imread(own.path, org.opencv.imgcodecs.Imgcodecs.IMREAD_GRAYSCALE)
        if (image.empty()) return null
        return Template(STAR, image, stored.ref, STAR_AREA, stored.threshold, stored.scales)
    }

    /** Every "!" on screen, left to right: each one found is blanked out of a copy of the frame and the search runs again. */
    private fun allBubbles(r: Run): List<Match> {
        val ctx = r.ctx
        ctx.wait(0.5)
        val frame = ctx.refresh()
        val copy = frame.gray.clone()
        val all = ArrayList<Match>()
        try {
            for (n in 0 until 4) {
                val f = Frame(copy)
                val b = ctx.vision.find(f, BUBBLE) ?: ctx.vision.find(f, BUBBLE_CORE) ?: break
                all += b
                val box = SkippedBubble.maskBox(b.region.x, b.region.y, b.region.w, b.region.h, copy.cols(), copy.rows())
                copy.submat(box[1], box[3], box[0], box[2]).setTo(org.opencv.core.Scalar(128.0))
            }
        } finally { copy.release() }
        return all.sortedBy { it.center.x }
    }

    /** The party's marker, read off the area map: the first that stands on a street of a stored layout. */
    private fun partySeen(r: Run, why: String): Point? {
        val view = AreaNav.look(r.ctx, why = why) { emptyList() }
        return view.candidates.firstOrNull { p -> Rucyana.onStreet(r.spec.layouts, p).isNotEmpty() }
    }

    private fun rucyanaStuck(r: Run, what: String): Nothing {
        Trail.missing(r.ctx, "map ${r.map + 1}: $what", r.trailFields())
        r.ctx.stop("${r.spec.name}: stopped, $what; party still inside")
    }

    /** Presses the "!" on screen, if any, and returns the words of what opened; null when there is none. */
    private fun pressForWords(r: Run): String? {
        val ctx = r.ctx
        ctx.refresh()
        val b = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE) ?: return null
        return wordsAfter(r, b)
    }

    /** Taps [mark] (a "!" or a door sign) and returns the words of what opened. */
    private fun wordsAfter(r: Run, mark: Match): String {
        val ctx = r.ctx
        ctx.tap(mark); ctx.wait(1.0)
        val words = stableText(ctx)
        MacroLog.i("box: ${words.take(200)}")
        Trail.event(ctx, "box", "dungeon" to r.spec.name, "text" to words.take(400))
        return words
    }

    /**
     * Closes a box without agreeing to anything: its No / Cancel / Close / Back, else a tap to move the talk on (a box
     * that names the dungeon's currency, [trader], is closed at its top right X instead).
     */
    private fun closeBox(r: Run, trader: Boolean = false) {
        val ctx = r.ctx
        repeat(3) {
            ctx.refresh()
            if (ctx.find("field_menu_button") != null) return
            if (tapText(r, "No", "Cancel", "Close", "Back", exact = true, tries = 1) == null) ctx.tap(if (trader) AD_CLOSE else Point(0.5, 0.85))
            ctx.wait(1.0)
        }
    }

    /** Walks along the street to screen x [x] by hold time (the marker is read once before). */
    private fun walkToX(r: Run, x: Double, why: String) {
        val here = partySeen(r, why) ?: return
        val d = x - here.x
        if (abs(d) < 0.003) return
        Stick.walk(r.ctx, if (d > 0) 1.0 else -1.0, (abs(d) / Rucyana.SPEED * 1000).toLong().coerceIn(100, 8000))
        r.ctx.wait(0.5)
        fight(r)
    }

    /**
     * Walks to the central room's stair and flicks, a little to either side, until the marker is a street higher ([up]) or
     * lower. False: no stair was met, so the party is taken to stand on that street already.
     */
    private fun stair(r: Run, up: Boolean): Boolean {
        val ctx = r.ctx
        val start = partySeen(r, "where the party stands in the central room") ?: rucyanaStuck(r, "the party is not on a street of the area map")
        walkToX(r, Rucyana.STAIR_X, "walking to the stair")
        for (nudge in listOf(0L, 250L, -500L, 750L)) {
            if (nudge != 0L) { Stick.walk(ctx, if (nudge > 0) 1.0 else -1.0, abs(nudge)); ctx.wait(0.4) }
            AreaNav.flick(ctx, up)
            fight(r)
            val now = partySeen(r, "did the flick take the stairs") ?: continue
            if (if (up) now.y < start.y - 0.04 else now.y > start.y + 0.04) return true
        }
        return false
    }

    /** From the central room's lower street up the stair to the teleporter's (no stair met is told). */
    private fun upToTeleporter(r: Run) {
        task(r, "Taking the stairs up to the teleporter")
        if (!stair(r, up = true))
            r.searched += "map ${r.map + 1}: no stair up was met right of the exit door: looked for the teleporter on the party's own street"
    }

    /** To the exit door's street, then a short step left to the door. */
    private fun downFromGearRow(r: Run) {
        task(r, "Going back down to the exit door")
        stair(r, up = false)
        Stick.walk(r.ctx, -1.0, STAIR_STEP)
        r.ctx.wait(0.4)
    }

    /**
     * Uses the teleporter near the party: walks its street, presses each "!" and, at the one that offers destinations,
     * the button for [fromCentre] ([Rucyana.destination]). Returns where it came out, only when that is by a stored teleporter.
     * With [orNull] a teleporter that is not found or offers no such button gives null; else it stops the run.
     */
    private fun takeTeleporter(r: Run, fromCentre: Boolean): Point = takeTeleporter(r, fromCentre, orNull = false)!!

    private fun takeTeleporter(r: Run, fromCentre: Boolean, orNull: Boolean): Point? {
        val ctx = r.ctx
        val what = if (fromCentre) "to a corner" else "back to the middle"
        task(r, "Looking for the teleporter $what")
        var dir = -1.0
        for (step in 0 until TELEPORT_STEPS) {
            fight(r)
            val words = pressForWords(r)
            if (words != null) {
                val spends = AreaNav.spends(words)
                if (Rucyana.box(words, spends) == Rucyana.Box.DESTINATION) {
                    val button = Rucyana.destination(ctx.readText().map { it.text }, fromCentre)
                    if (button == null) { closeBox(r); if (orNull) return null; rucyanaStuck(r, "the teleporter offers no destination $what") }
                    MacroLog.i("teleporter $what: \"$button\"")
                    if (tapText(r, button, exact = true, tries = 3) == null) rucyanaStuck(r, "the destination \"$button\" could not be pressed")
                    ctx.wait(2.0)
                    waitForField(ctx, 10)
                    val now = partySeen(r, "where the teleporter put the party")
                    val spots = if (fromCentre) r.spec.layouts.flatMap { it.map.ways } else r.spec.layouts.mapNotNull { it.map.arrival }
                    if (now == null || !Rucyana.at(spots, now))
                        rucyanaStuck(r, "the teleporter was used but the party is not by a stored teleporter (${now?.let { fmt(it) } ?: "not seen"})")
                    MacroLog.i("teleporter $what: the party is at ${fmt(now)}")
                    return now
                }
                closeBox(r, spends)
                // a teleporter's first use only wakes it: press its "!" again where the party stands
                if ("activated" in Ocr.norm(words)) continue
            }
            if (step == TELEPORT_STEPS / 3) dir = 1.0
            Stick.walk(ctx, dir, TELEPORT_HOLD)
            ctx.wait(0.4)
        }
        if (orNull) return null
        rucyanaStuck(r, "no teleporter $what was found on the party's street")
    }

    /**
     * Which layout this run has and which corner the party is in: by the teleporter it stands at (in screen fractions,
     * the area map never moves). Where two layouts have one there, the street is walked to both walls and its ends tell.
     */
    private fun placeLayout(r: Run, landed: Point?): Placed {
        val ctx = r.ctx
        task(r, "Finding which of the ${r.spec.layouts.size} layouts this is")
        AreaNav.align = null
        val layouts = r.spec.layouts
        val here = landed ?: partySeen(r, "finding the layout: where the party stands") ?: rucyanaStuck(r, "the party is not on the area map")
        var candidates = Rucyana.corners(layouts, here)
        MacroLog.i("layout: the party at ${fmt(here)} stands by the teleporter of ${candidates.joinToString { "layout ${layouts[it.layout].id} corner ${it.corner + 1}" }.ifEmpty { "none" }}")
        // not by a teleporter (a part run): only one layout with a street here tells it
        if (candidates.isEmpty()) {
            val only = Rucyana.onStreet(layouts, here).singleOrNull() ?: layoutByStreets(r, here)
                ?: rucyanaStuck(r, "the layout could not be told from where the party stands (${fmt(here)}): start it by a corner teleporter")
            val map = layouts[only].map
            candidates = listOf(Rucyana.Corner(only, map.ways.indices.minByOrNull { AreaNav.pathCost(map.layout!!, here, map.ways[it]) } ?: 0))
        }
        var found = candidates.singleOrNull()
        if (found == null) {
            task(r, "Walking to both walls to tell the layouts apart")
            val left = wall(r, -1.0, here.x)
            val right = wall(r, 1.0, left)
            MacroLog.i("layout: the street runs from ${"%.3f".format(left)} to ${"%.3f".format(right)}")
            found = Rucyana.byWalls(layouts, candidates, left, right)
                ?: rucyanaStuck(r, "the layout could not be told from the street's ends (${"%.3f".format(left)} to ${"%.3f".format(right)})")
        }
        val variant = layouts[found.layout]
        MacroLog.i("layout ${variant.id}, corner ${found.corner + 1} at ${fmt(variant.map.ways[found.corner])}")
        Trail.event(ctx, "layout", "dungeon" to r.spec.name, "layout" to variant.id, "corner" to found.corner + 1, "party" to listOf(here.x, here.y))
        return Placed(variant, variant.map, found.corner)
    }

    /** The one layout whose stored streets the area map shows ([SameTitle.byStreets]), or null. */
    private fun layoutByStreets(r: Run, here: Point): Int? {
        val view = AreaNav.look(r.ctx, why = "finding the layout: which streets the map shows") { emptyList() }
        val stored = r.spec.layouts.mapIndexedNotNull { i, v -> v.map.layout?.let { i to it } }
        return SameTitle.byStreets(stored, listOf(here), view.streets())?.also { MacroLog.i("layout ${r.spec.layouts[it].id}: told by the streets on the area map") }
    }

    /** Walks [dir] until the marker stops moving: the screen x of that end of the street. */
    private fun wall(r: Run, dir: Double, from: Double): Double {
        var at = from
        for (hold in 0 until WALL_HOLDS) {
            Stick.walk(r.ctx, dir, WALL_HOLD)
            r.ctx.wait(0.5)
            fight(r)
            val now = partySeen(r, "how far the wall is") ?: continue
            if (hold > 0 && abs(now.x - at) < 0.004) return now.x
            at = now.x
        }
        return at
    }

    /** The enemies standing on the way from [r.pos] to [goal] are walked to and fought, one by one. */
    private fun clearWay(r: Run, placed: Placed, goal: Point) {
        val layout = placed.map.layout!!
        var tries = 0
        while (tries++ < placed.variant.blockers.size) {
            val at = r.pos ?: return
            val b = Rucyana.blocking(usable(r, layout, at, goal), at, goal, placed.alive).firstOrNull() ?: return
            placed.alive.remove(b.at)
            engage(r, placed, b)
        }
    }

    /** Walks to the enemy [b] and fights it; none met is told. */
    private fun engage(r: Run, placed: Placed, b: Rucyana.Blocker) {
        val layout = placed.map.layout!!
        task(r, "Walking to the enemy that blocks the street")
        MacroLog.i("fighting the enemy at ${fmt(b.at)}")
        val near = Point(b.at.x - b.dir * BLOCKER_SHORT, b.at.y)
        val leg = plannedLeg(r, placed.map, near, "blocker")
        if (leg != null) walkLeg(r, placed.map, leg, near) else searchWalk(r, layout, near, "the enemy in the street (no stored way)")
        val won = r.fightsWon
        for (i in 0 until BLOCKER_TRIES) {
            openBubble(r)
            fight(r)
            if (r.fightsWon > won) break
            Stick.walk(r.ctx, b.dir, TELEPORT_HOLD)
            r.ctx.wait(0.4)
        }
        if (r.fightsWon > won) r.blockersFought++
        else {
            r.searched += "map ${r.map + 1}: no enemy was met at ${fmt(b.at)} (fought before, or not there this run)"
            Trail.fallback(r.ctx, "map ${r.map + 1}: no enemy at ${fmt(b.at)}", r.trailFields())
        }
        // the fight and the last holds moved the party: read it before the next leg
        val now = partySeen(r, "where the party stands after the enemy") ?: b.at
        r.pos = now; r.planPos = now; r.lastDir = 0.0
    }

    /**
     * Every outer chest, in the stored order of the corner the party landed in; enemies in the way are fought first. With
     * [statues] the order also goes to the four statues and memorizes each.
     */
    private fun outerChests(r: Run, placed: Placed, statues: Boolean) {
        val ctx = r.ctx
        var stops = placed.variant.tour(placed.corner, statues) ?: rucyanaStuck(r, "layout ${placed.variant.id} has no stored tour")
        fun chestsOf(list: List<Rucyana.Stop>) = list.filter { !it.statue }.map { it.at }
        var chests = chestsOf(stops)
        r.chestsTotal = chests.size
        r.chestsDone = 0
        r.ledger.expect(r.map, "chest", placed.map.names, chests)
        val start = partySeen(r, "where the chest tour starts") ?: rucyanaStuck(r, "the party is not on the area map")
        r.pos = start; r.planPos = start
        val layout = placed.map.layout!!
        var reordered = false
        var i = 0
        var chestAt = 0
        while (i < stops.size) {
            // a shortcut stayed shut: the stops left are taken in the order planned for the ordinary streets
            if (!reordered && r.shutLinks.isNotEmpty()) {
                reordered = true
                val left = stops.drop(i)
                val ordinary = placed.variant.tour(placed.corner, statues, ordinary = true).orEmpty()
                stops = stops.take(i) + ordinary.filter { it in left }
                chests = chestsOf(stops)
            }
            val stop = stops[i++]
            clearWay(r, placed, stop.at)
            if (stop.statue) {
                memorize(r, placed, stop.at)
                continue
            }
            // each leg is planned from where the party stands now (a fight or a search can have moved it)
            val n = chestAt++
            val leg = r.pos?.let { Route.plan(usable(r, layout, it, stop.at), table(r, placed.map), it, stop.at, "chest ${n + 1}")?.copy(chest = n) }
            takeChest(r, placed.map.copy(chests = chests, path = listOfNotNull(leg)), stop.at)
        }
        val ms = placed.map.copy(chests = chests, path = emptyList())
        while (r.retryLater.isNotEmpty()) retryChest(r, ms, r.retryLater.removeAt(0))
        MacroLog.i("outer chests done: ${r.chestsDone}/${r.chestsTotal}")
    }

    /** Walks to the statue at [spot] and presses its "!": one press memorizes its picture for a portrait. */
    private fun memorize(r: Run, placed: Placed, spot: Point) {
        task(r, "Walking to a statue for the Picture Room's portraits")
        walkOuter(r, placed, spot)
        // the fight or the last holds can have moved the party: the next leg is planned from a read of its spot
        val now = partySeen(r, "where the party stands at the statue") ?: spot
        r.pos = now; r.planPos = now; r.lastDir = 0.0
        if (r.dry) return
        for (step in 0 until 3) {
            // the "!" at the spot, then a little to either side of it
            if (step > 0) { Stick.walk(r.ctx, if (step == 1) -1.0 else 1.0, TELEPORT_HOLD * step); r.ctx.wait(0.4) }
            fight(r)
            val words = rucyanaHost(r).press() ?: continue
            closeBox(r, AreaNav.spends(words))
            if ("memorized" in Ocr.norm(words)) {
                MacroLog.i("statue at ${fmt(spot)}: memorized")
                return
            }
        }
        // no failure by itself: an owned key opens the door without it
        r.searched += "map ${r.map + 1}: the statue at ${fmt(spot)} was not memorized"
        Trail.missing(r.ctx, "map ${r.map + 1}: the statue at ${fmt(spot)} was not memorized", r.trailFields())
    }

    /** Back to the corner's teleporter, and through it to the middle. */
    private fun backToMiddle(r: Run, placed: Placed) {
        val layout = placed.map.layout!!
        val here = partySeen(r, "where the walk back starts") ?: rucyanaStuck(r, "the party is not on the area map")
        r.pos = here; r.planPos = here
        val near = Rucyana.nearestGear(cutKnown(r, layout), here, placed.map.ways, placed.alive)
        MacroLog.i("back to the middle by corner ${near + 1}'s teleporter (the party started at corner ${placed.corner + 1}'s)")
        walkToGear(r, placed, near)
        if (takeTeleporter(r, fromCentre = false, orNull = near != placed.corner) != null) return
        val what = "map ${r.map + 1}: corner ${near + 1}'s teleporter gave no way to the middle: walked to the starting corner's"
        r.searched += what
        Trail.fallback(r.ctx, what, r.trailFields())
        val now = partySeen(r, "where the walk to the starting corner starts") ?: rucyanaStuck(r, "the party is not on the area map")
        r.pos = now; r.planPos = now
        walkToGear(r, placed, placed.corner)
        takeTeleporter(r, fromCentre = false)
    }

    private fun walkToGear(r: Run, placed: Placed, corner: Int) {
        val gear = placed.map.ways[corner]
        task(r, "Walking to a corner teleporter to go back to the middle")
        clearWay(r, placed, gear)
        val leg = plannedLeg(r, placed.map, gear, "teleporter")
        if (leg != null) walkLeg(r, placed.map, leg, gear) else searchWalk(r, placed.map.layout!!, gear, "the corner teleporter (no stored way)")
        fight(r)
    }

    /** From the middle teleporter down to the exit door's street: a short step right, the stairs, a short step left. */
    private fun downToExit(r: Run) {
        val ctx = r.ctx
        task(r, "Taking the stairs down to the exit door")
        Stick.walk(ctx, 1.0, STAIR_STEP)
        ctx.wait(0.4)
        AreaNav.flick(ctx, up = false)
        fight(r)
        Stick.walk(ctx, -1.0, STAIR_STEP)
        ctx.wait(0.4)
    }

    /** The exit's inscription: each "!" near the party is read until one tells a condition; nothing is agreed to. */
    private fun readInscription(r: Run): String? {
        val ctx = r.ctx
        task(r, "Looking for the exit's inscription")
        var dir = -1.0
        var backs = 0
        for (step in 0 until TELEPORT_STEPS * 2) {
            fight(r)
            val words = pressForWords(r)
            if (words != null) {
                val spends = AreaNav.spends(words)
                val box = Rucyana.box(words, spends)
                closeBox(r, spends)
                if (box == Rucyana.Box.CONDITION) {
                    MacroLog.status("Inscription: ${words.take(120)}")
                    return words
                }
                // a teleporter or a portrait: the party is on the street above, the way down was not taken
                if (backs < WRONG_STREETS && (box == Rucyana.Box.DESTINATION || Rucyana.portraitBox(words))) {
                    backs++
                    MacroLog.i("this is the teleporter's street: going down again")
                    downFromGearRow(r)
                    task(r, "Looking for the exit's inscription")
                    continue
                }
            }
            // a box already read stays behind: the walk goes on past it
            if (step == TELEPORT_STEPS / 2 || step == TELEPORT_STEPS * 3 / 2) dir = -dir
            Stick.walk(ctx, dir, TELEPORT_HOLD)
            ctx.wait(0.4)
        }
        Trail.missing(ctx, "map ${r.map + 1}: the exit's inscription was not found", r.trailFields())
        return null
    }

    /** Fight a battle if one is on screen: boss setup for the boss. True if there was one. */
    private fun fight(r: Run): Boolean {
        val ctx = r.ctx
        var wasBoss = false
        val t0 = System.currentTimeMillis()
        var resultsMs = 0L
        // the run's end follows the boss battle's results: read every screen for the White Key
        val out = Battle.fight(ctx, afterWin = {
            val r0 = System.currentTimeMillis()
            val seen = readAfterWin(r)
            resultsMs += System.currentTimeMillis() - r0
            // (for tuning how long the boss's result screens take)
            if (wasBoss) MacroLog.i("boss results ${Battle.clock()}: ${seen.take(70)}")
        }, over = { c -> r.spec.trader && (wasBoss || r.onBossMap) && inTraderRoom(c) }) { c ->
            // the enemies' names show while a skill list is open: look on the boss's map
            // (a dungeon with several boss maps names each one's boss on the map; which room it is may not be known)
            val bosses = r.spec.maps.mapNotNull { it.bossName }.ifEmpty { listOfNotNull(r.spec.boss.takeIf { it.isNotEmpty() }) }
            if (!r.bossNext && r.onBossMap && bosses.isNotEmpty()) {
                val names = Battle.enemyNames(c)
                wasBoss = bosses.any { Ocr.norm(names).contains(Ocr.norm(it)) }
                MacroLog.i("enemies: ${names.take(80)}${if (wasBoss) " (boss)" else ""}")
            }
            if (r.bossNext) { wasBoss = true; r.bossNext = false; MacroLog.i("boss battle") }
            if (wasBoss) r.bossSetup else r.mobs
        }
        when (out) {
            Battle.Outcome.LOST -> ctx.stop("${Battle.DEFEATED} in ${r.spec.name}")
            Battle.Outcome.NONE -> {
                // the boss's question pops up where the walk triggers it
                if ((r.onBossMap || r.atBoss) && ctx.find("field_menu_button") == null && bossGate(r)) return fight(r)
                if (ctx.find("field_menu_button") == null) {
                    // a game question (cut the tree / weeds) answers itself; any other screen is watched so a run never hangs silently
                    val lines = ctx.readText()
                    if (AreaNav.answerCutPrompt(ctx, lines)) { r.noMenuSince = 0; return true }
                    if (FieldCheck.closeMessage(ctx, lines, "on the way")) { r.noMenuSince = 0; return false }
                    val now = System.currentTimeMillis()
                    if (r.noMenuSince == 0L || now - r.noMenuLast > 30_000) r.noMenuSince = now
                    r.noMenuLast = now
                    val gone = now - r.noMenuSince
                    val text = lines.joinToString(" | ") { it.text }.take(160)
                    if (gone > 60_000 && now - r.noMenuLogged > 30_000) {
                        r.noMenuLogged = now
                        MacroLog.i("unknown screen for ${gone / 1000}s, the field's menu button is not there: $text")
                    }
                    if (gone > 240_000) ctx.stop("${r.spec.name}: stuck on a screen the macro does not know for ${gone / 1000}s ($text)")
                } else r.noMenuSince = 0
                return false
            }
            Battle.Outcome.WON -> {
                r.fightsWon++
                r.foughtSinceRead = true
                ctx.count("battles")
                if (r.task.isNotEmpty()) MacroLog.status(r.task)
                val several = r.spec.bossStops > 0
                if (wasBoss && several) { r.bossesBeaten++; ctx.count("bosses"); MacroLog.i("boss ${r.bossesBeaten} of ${r.spec.bossStops} is beaten"); checkPhantom(r) }
                else if (wasBoss) { r.bossBeaten = true; ctx.count("bosses"); MacroLog.i("the boss is beaten") }
                // "The enemies have disappeared" shows for a moment: a short look here (while a map is
                // cleared, BannerWatch keeps looking as the party walks on)
                val end = System.currentTimeMillis() + 1000
                val seen = LinkedHashSet<String>()
                while (!r.watching && !r.cleared && !r.bossBeaten && System.currentTimeMillis() < end) readAfterWin(r, quick = true).takeIf { it.isNotBlank() }?.let { seen += it }
                // for tuning the banner's spot and timing: what the top of the screen said meanwhile
                if (!r.cleared && !r.onBossMap && seen.isNotEmpty()) MacroLog.i("top after the win: ${seen.joinToString(" | ").take(160)}")
                if (r.bossBeaten) checkPhantom(r)
                r.battleMs += System.currentTimeMillis() - t0
                if (wasBoss && r.spec.maps.getOrNull(r.map)?.unchecked == true)
                    Trail.event(ctx, "boss_spot", "dungeon" to r.spec.name, "map" to r.map + 1, "party" to r.pos?.let { listOf(it.x, it.y) })
                // where the time goes: the fight, and its result screens apart
                val kind = if (wasBoss) "boss battle" else "battle"
                ctx.timings.add(kind, System.currentTimeMillis() - t0 - resultsMs)
                if (resultsMs > 0) ctx.timings.add("$kind results", resultsMs)
            }
        }
        return true
    }

    /** The clock on the field now, kept for the report (`clock:` dungeons). */
    private fun noteClock(r: Run, at: String) {
        if (!r.spec.clock || r.clock.any { it.startsWith("$at ") }) return
        r.ctx.refresh()
        val t = Trial.clock(r.ctx.readText()) ?: return
        r.clock += "$at $t"
        MacroLog.i("clock at $at: $t left")
    }

    /**
     * A trader's offer or exchange list ([Trial.trader]): No, Cancel or Close, else its X. Nothing is ever exchanged.
     * True when the screen was one.
     */
    private fun closeTrader(r: Run, lines: List<Ocr.Line>): Boolean {
        val ctx = r.ctx
        if (!Trial.trader(lines.joinToString(" ") { Ocr.norm(it.text) })) return false
        val out = listOf("no", "cancel", "close", "back").firstNotNullOfOrNull { w -> lines.firstOrNull { Ocr.norm(it.text) == w } }
        MacroLog.i("trader: '${lines.joinToString(" ") { it.text }.take(100)}': closed, nothing exchanged")
        if (out != null) ctx.tapExact(out.center) else ctx.tap(AD_CLOSE)
        ctx.wait(1.5)
        return true
    }

    /** "A major trial awaits you beyond this point. Proceed?": the boss. Yes, and the next battle is the boss. */
    private fun bossGate(r: Run): Boolean {
        // one large map with layouts: its doors ask "proceed" too, and there is no boss to fight
        if (r.spec.layouts.isNotEmpty()) return false
        val lines = r.ctx.readText()
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        if ("major trial" !in all && "proceed" !in all) return false
        // "Moving to <place>. Do you wish to proceed?" is a trip on the world map, not the boss
        if ("moving to" in all) return false
        // a question that names a cost is never the boss's
        if (Price.refuses(all)) return false
        // a dungeon with doors: a question that spends something is left to the doors' own guard
        if ((r.spec.pick > 0 || r.spec.currency.isNotEmpty()) && !DoorChoice.mayAnswerYes(all, r.spec.currency)) return false
        val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" } ?: return false
        task(r, "The boss: proceeding")
        r.ctx.tapExact(yes.center)
        r.bossNext = true
        r.ctx.wait(3.0)
        return true
    }

    // --- 6. the end ------------------------------------------------------------------
    /** The room a `trader:` dungeon ends in, which has no field menu: its trader's talk or "!" shows. */
    private fun inTraderRoom(ctx: Context): Boolean {
        if (ctx.find("field_menu_button") != null || Battle.inBattle(ctx)) return false
        if (ctx.find(BUBBLE) != null || ctx.find(BUBBLE_CORE) != null) return true
        return ctx.readText().any { "mysterious bard" in Ocr.norm(it.text) }
    }

    /**
     * One try at leaving that room: the trader's talk and menu are closed (nothing exchanged), then a flick up to the
     * back door, its sign tapped, and its question answered by [answerPortal].
     */
    private fun leaveTraderRoom(r: Run) {
        val ctx = r.ctx
        task(r, "Leaving by the back door")
        for (box in 0 until TALK_BOXES) {
            val lines = ctx.readText()
            if (answerPortal(r, lines)) return
            if (closeTrader(r, lines)) continue
            if (lines.none { "mysterious bard" in Ocr.norm(it.text) }) break
            ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
        }
        AreaNav.flickSettled(ctx, up = true)
        ctx.wait(1.0)
        for (step in 0 until 5) {
            val lines = ctx.readText()
            if (answerPortal(r, lines)) return
            if (closeTrader(r, lines)) return
            if (lines.any { "spacetime rift" in Ocr.norm(it.text) }) { ctx.tap(Point(0.5, 0.85)); ctx.wait(1.5); continue }
            ctx.refresh()
            val door = waysOut(ctx).mapNotNull { ctx.find(it) }.minByOrNull { abs(it.center.x - 0.5) } ?: break
            ctx.tap(door); ctx.wait(1.5)
        }
    }

    /**
     * The step "painting": the walk to the chosen painting (the route's `enter:` steps, from where the party arrives),
     * then its "!". The trial is taken only when the talk named this painting and the question spends nothing.
     */
    // --- a room of waves -------------------------------------------------------------
    /** The trap room's map, lined up with the area map once per run (the stored spots are read off a drawing). */
    private fun trapRoom(r: Run, ms: MapSpec): MapSpec {
        r.fitted?.takeIf { it.trap != null }?.let { return it }
        val layout = ms.layout
        val view = AreaNav.look(r.ctx, why = "line the trap room's stored streets up") { emptyList() }
        val found = layout?.let { l -> view.streets()?.let { CarefulRun.fit(l, it, view.candidates) } }
        val got = found?.let { ms.fitted(it.fit) } ?: ms
        if (found == null) r.searched += "map ${r.map + 1}: the stored streets could not be lined up with the area map: stored values kept"
        else MacroLog.i("trap room lined up (zoom ${"%.3f".format(found.fit.scale)}, x ${"%+.3f".format(found.fit.dx)}, y ${"%+.3f".format(found.fit.dy)})")
        r.fitted = got
        return got
    }

    /**
     * The step "door": short walks toward [dir] until a "!" shows, then its talk, answered Yes when it spends nothing.
     * Stops the run when no "!" asked anything.
     */
    private fun wayOn(r: Run, dir: Double) {
        val ctx = r.ctx
        for (step in 0 until DOOR_WALKS) {
            FieldCheck.clear(ctx, "walking to the way on")
            if (fight(r)) continue
            if (pressWayOn(r)) return
            Stick.walk(ctx, dir, 500)
            ctx.wait(0.5)
        }
        Trail.missing(ctx, "map ${r.map + 1}: no \"!\" that asks to go on", r.trailFields())
        ctx.stop("${r.spec.name}: stopped, no way on was found (map ${r.map + 1}); key spent, party still inside")
    }

    /** A "!" on screen is pressed and its boxes tapped through to a question; Yes when it spends nothing. True then. */
    private fun pressWayOn(r: Run): Boolean {
        val ctx = r.ctx
        ctx.refresh()
        val b = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE) ?: return false
        ctx.tap(b); ctx.wait(1.0)
        for (box in 0 until TALK_BOXES) {
            val text = stableText(ctx)
            val lines = ctx.readText()
            val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" }
            if (yes != null) {
                MacroLog.i("way on: ${text.take(160)}")
                if (Price.refuses(text) || !DoorChoice.mayAnswerYes(text, r.spec.currency)) {
                    lines.firstOrNull { Ocr.norm(it.text) == "no" }?.let { ctx.tapExact(it.center); ctx.wait(1.5) }
                    return false
                }
                ctx.tapExact(yes.center); ctx.wait(2.5)
                waitForField(ctx, 15)
                r.expect = r.map + 1; r.moved = true
                return true
            }
            ctx.refresh()
            if (ctx.find("field_menu_button") != null || Battle.inBattle(ctx)) return false
            ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
        }
        closeBox(r)
        return false
    }

    private fun openSacks(r: Run, ms: MapSpec) {
        val ctx = r.ctx
        val layout = ms.layout
        val room = ms.trap
        if (layout == null || room == null) { ctx.stop("${r.spec.name}: step sacks: the map has no stored streets or trap room"); return }
        for ((i, sack) in room.sacks.withIndex()) {
            if (r.bossBeaten || r.leftDungeon) return
            task(r, "Map ${r.map + 1}: sack ${i + 1}/${room.sacks.size}")
            searchWalk(r, layout, sack, "walking to a sack at ${fmt(sack)}", planned = true)
            fight(r)
            if (waitBubble(r, 2.5)) {
                r.sacksOpened++
                closeBox(r)
            } else {
                val what = "map ${r.map + 1}: no \"!\" at the sack at ${fmt(sack)}"
                Trail.missing(ctx, what, r.trailFields())
                r.searched += what
            }
            fight(r)
        }
    }

    /**
     * The waves (and the boss, when it is in this room): the area map is read for an enemy ([TrapRoom.enemies]) and the
     * nearest walked to; with none to be seen the stored ways in are walked in turn, and the stored stair is tried once
     * its icon shows (or after two walks with no battle): its "!" ends the step. Stops after [QUIET_WALKS] walks with no
     * battle.
     */
    private fun fightWaves(r: Run, ms: MapSpec) {
        val ctx = r.ctx
        val layout = ms.layout
        val room = ms.trap
        if (layout == null || room == null || room.waysIn.isEmpty()) { ctx.stop("${r.spec.name}: step waves: the map has no stored streets or ways in"); return }
        val t0 = System.currentTimeMillis()
        val turns0 = Battle.turnsPressed
        val fights0 = r.fightsWon
        val ruledOut = mutableListOf<Point>()
        var quiet = 0
        var way = 0
        var fights = r.fightsWon
        fun told() = "trap room: ${r.sacksOpened} sacks opened, ${r.fightsWon - fights0} battles, ${Battle.turnsPressed - turns0} turns, ${(System.currentTimeMillis() - t0) / 1000}s"
        while (!r.bossBeaten && !r.leftDungeon) {
            if (r.fightsWon != fights) { fights = r.fightsWon; quiet = 0; ruledOut.clear() }
            r.trapReport = told()
            FieldCheck.clear(ctx, "trap room")
            if (fight(r)) continue
            if (bossGate(r)) { fight(r); continue }
            if (quiet >= QUIET_WALKS) {
                Trail.missing(ctx, "map ${r.map + 1}: no battle in $quiet walks and no boss", r.trailFields())
                ctx.stop("${r.spec.name}: stopped in the trap room, no battle in $quiet walks and no boss (${told()}); key spent, party still inside")
            }
            val view = AreaNav.look(ctx, why = "trap room: where the enemies are") { emptyList() }
            val icons = view.iconSpots()
            val seen = TrapRoom.enemies(icons, view.party, layout, room, ruledOut)
            Trail.event(ctx, "trap_room", "party" to view.party?.let { listOf(it.x, it.y) }, "icons" to icons.map { listOf(it.x, it.y) },
                "enemies" to seen.map { listOf(it.x, it.y) })
            val enemy = seen.firstOrNull()
            val stair = room.stair?.takeIf { s -> enemy == null && (quiet >= 2 || icons.any { TrapRoom.same(it, s) }) }
            if (stair != null) {
                task(r, "Map ${r.map + 1}: no enemy left: walking to the stair at ${fmt(stair)}")
                searchWalk(r, layout, stair, "walking to the stair at ${fmt(stair)}", planned = true)
                if (fight(r)) continue
                if (waitBubble(r, 1.5, press = false) && pressWayOn(r)) { r.trapReport = told(); return }
            }
            val to = enemy ?: room.waysIn[way++ % room.waysIn.size]
            task(r, "Map ${r.map + 1}: " + if (enemy != null) "walking to the enemy at ${fmt(to)}" else "no enemy on the map: walking to the way in at ${fmt(to)}")
            searchWalk(r, layout, to, if (enemy != null) "walking to an enemy at ${fmt(to)}" else "walking to a way in at ${fmt(to)}", planned = true)
            var came = fight(r)
            // an enemy can ask with a "!" instead of starting by itself
            if (!came && waitBubble(r, 1.5)) { fight(r); came = r.fightsWon != fights }
            if (!came && r.fightsWon == fights) {
                quiet++
                if (enemy != null) { ruledOut += enemy; MacroLog.i("nothing at ${fmt(enemy)}: not taken as an enemy until the next battle") }
                else ctx.wait(2.0)
            }
        }
        r.trapReport = told()
    }

    // --- combat areas round an entrance ([LostSector]) -------------------------------
    /** The title on the area map (opened and closed), or null with a battle or no field. */
    private fun sectorTitle(r: Run): String? {
        val ctx = r.ctx
        if (!waitForField(ctx, 10) && !(talkThrough(r) && waitForField(ctx, 6))) return null
        ctx.tap(AreaNav.minimap(ctx)); ctx.wait(1.5)
        ctx.refresh()
        if (Battle.inBattle(ctx)) return null
        val text = ctx.readText()
        ctx.tap(Point(0.5, 0.93)); ctx.wait(1.0)
        return text.filter { it.center.y < 0.12 }.joinToString(" ") { it.text }.also { r.rawTitle = it }
    }

    private fun sectorPlace(r: Run): LostSector.Place? = sectorTitle(r)?.let { LostSector.place(it) }

    /**
     * The step "sector", from wherever the party stands in it: each area of the part run through its door, its Horror
     * walked to (the mobs on the way are fought), then the boss. The game moves the party back after a Horror, and to
     * the boss when the time is up.
     */
    private fun lostSector(r: Run) {
        val ctx = r.ctx
        if (r.dry) ctx.stop("failed: dry run: the doors would be taken: run without Dry run")
        val depths = r.spec.maps.indexOfFirst { it.boss }
        val to = r.parts?.to ?: depths
        val areas = r.spec.maps.indices.filter { r.spec.maps[it].door != null }
        // the areas cleared, in order, with the mob battles won in each
        val cleared = LinkedHashMap<Int, Int>()
        var mobsElsewhere = 0
        var lost = 0
        var doors = 0
        fun told() {
            r.sectorReport = "areas cleared ${cleared.size}/${areas.size}" +
                (r.spec.score?.let { ", score by the kills about ${it.total(cleared.values.toList(), r.bossBeaten, mobsElsewhere)}" } ?: "") +
                ", boss " + if (r.bossBeaten) "beaten" else "not beaten"
        }
        fun partDone(what: String) {
            r.partEnd = true
            told()
            MacroLog.status("${r.spec.name}: part run done, $what")
        }
        while (!r.bossBeaten && !r.leftDungeon) {
            told()
            if (fight(r)) continue
            val place = sectorPlace(r)
            MacroLog.i("sector: title '${r.rawTitle.trim()}' -> ${place?.javaClass?.simpleName ?: "unknown"}")
            if (place == null) {
                if (bossGate(r) || talkThrough(r)) continue
                if (++lost >= TITLE_TRIES) {
                    Trail.missing(ctx, "sector: the map title was not read", r.trailFields())
                    ctx.stop("${r.spec.name}: stopped, the map title was not read after $lost looks (title read: '${r.rawTitle.trim()}'); key spent, party still inside")
                }
                ctx.wait(3.0); continue
            }
            lost = 0
            when (place) {
                is LostSector.Place.Area -> {
                    val idx = areas.getOrNull(place.n)
                    if (idx == null) {
                        ctx.stop("${r.spec.name}: stopped, combat area ${'A' + place.n} has no stored map; key spent, party still inside")
                        return
                    }
                    if (idx > to) { partDone("the party stands in area ${'A' + place.n}"); return }
                    val before = r.fightsWon
                    val horror = sectorArea(r, idx, place)
                    if (horror && idx !in cleared) cleared[idx] = (r.fightsWon - before - 1).coerceAtLeast(0)
                    else mobsElsewhere += r.fightsWon - before
                }
                LostSector.Place.Entrance -> {
                    val next = areas.firstOrNull { it !in cleared && it <= to }
                    if (next == null && to < depths) { partDone("stopped in the entrance"); return }
                    if (++doors > areas.size + 3) ctx.stop("${r.spec.name}: stopped, the entrance's doors led nowhere new " +
                        "(${cleared.size} of ${areas.size} areas cleared); key spent, party still inside")
                    takeSectorDoor(r, next)
                }
                LostSector.Place.Depths -> {
                    if (to < depths) { partDone("the party was moved to the boss room"); return }
                    val missing = areas.size - cleared.size
                    if (missing > 0 && r.parts?.neverEnters != true) r.searched += "boss room reached with $missing area(s) not cleared (time up, or moved on)"
                    r.map = depths; r.onBossMap = true
                    noteClock(r, "boss room")
                    runSteps(r, r.spec.maps[depths], listOf("boss L"), last = false)
                    if (!r.bossBeaten) {
                        Trail.missing(ctx, "boss room: no boss fight", r.trailFields())
                        ctx.stop("${r.spec.name}: stopped, the boss was not found in the boss room; key spent, party still inside")
                    }
                }
            }
        }
        told()
    }

    /**
     * One combat area: the walk to its stored Horror, then, while the party is still in it, to whatever enemy the area map
     * shows. True when the Horror fell (the party was moved back to the entrance, or on to the boss).
     */
    private fun sectorArea(r: Run, idx: Int, here: LostSector.Place.Area): Boolean {
        val ctx = r.ctx
        if (r.map != idx) { r.map = idx; r.walls.clear(); r.deadStairs.clear(); r.failedWalks.clear(); r.fitted = null }
        r.pos = null; r.planPos = null; r.onBossMap = false
        noteClock(r, "map ${idx + 1}")
        val stored = r.spec.maps[idx]
        val view = AreaNav.look(ctx, why = "line the area's stored streets up") { emptyList() }
        val found = stored.layout?.let { l -> view.streets()?.let { CarefulRun.fit(l, it, view.candidates) } }
        val ms = found?.let { stored.fitted(it.fit) } ?: stored
        if (found == null) r.searched += "map ${idx + 1}: the stored streets could not be lined up with the area map: stored values kept"
        val layout = ms.layout
        val horror = ms.horrors.firstOrNull()
        if (layout == null || horror == null) {
            ctx.stop("${r.spec.name}: step sector: map ${idx + 1} has no stored streets or Horror")
            return false
        }
        val ruledOut = mutableListOf<Point>()
        var quiet = 0
        var target: Point? = horror
        while (!r.bossBeaten && !r.leftDungeon) {
            val fights = r.fightsWon
            val to = target ?: run {
                val look = AreaNav.look(ctx, why = "the area's enemies") { emptyList() }
                TrapRoom.enemies(look.iconSpots(), look.party, layout, TrapRoom.Room(emptyList(), emptyList(), emptyList()), ruledOut).firstOrNull() ?: horror
            }
            task(r, "Map ${idx + 1}: " + if (to == horror) "walking to the Horror" else "walking to the enemy at ${fmt(to)}")
            horrorStop(r) { searchWalk(r, layout, to, "walking to ${fmt(to)}", planned = true) }
            val place = sectorPlace(r)
            // moved by the game: after a battle there it was the Horror; else the time was up
            if (place != null && place != here) return r.fightsWon > fights && (place == LostSector.Place.Entrance || to == horror)
            if (r.fightsWon > fights) quiet = 0 else { quiet++; ruledOut += to }
            target = null
            if (quiet >= QUIET_WALKS) {
                Trail.missing(ctx, "map ${idx + 1}: no battle in $quiet walks", r.trailFields())
                ctx.stop("${r.spec.name}: stopped in area ${'A' + here.n}, no battle in $quiet walks; key spent, party still inside")
            }
        }
        return false
    }

    /**
     * From the entrance: the door of area map [next], or the boss's (null). The walk is the stored hold, then a few short
     * ones; the sign or "!" that shows is pressed. A question that spends anything, or asks for the boss while areas are
     * left, is answered No.
     */
    private fun takeSectorDoor(r: Run, next: Int?) {
        val ctx = r.ctx
        val name = if (next == null) "the boss" else "area ${'A' + (next - 1)}"
        task(r, "Entrance: to the door of $name")
        val door = next?.let { r.spec.maps[it].door!!.split(" ") }
        val dir = if (door?.first()?.uppercase() == "L") -1.0 else 1.0
        door?.getOrNull(1)?.toLongOrNull()?.let { Stick.walk(ctx, dir, it); ctx.wait(0.5) }
        for (walk in if (door == null) LostSector.BOSS_NUDGES else LostSector.DOOR_NUDGES) {
            if (walk != 0L) { Stick.walk(ctx, if (walk > 0) dir else -dir, abs(walk)); ctx.wait(0.4) }
            ctx.refresh()
            val sign = (ARROWS + BUBBLE + BUBBLE_CORE).firstNotNullOfOrNull { ctx.find(it) } ?: continue
            ctx.tap(sign); ctx.wait(1.5)
            val lines = ctx.readText()
            val text = lines.joinToString(" ") { it.text }
            val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" }
            if (yes != null) {
                MacroLog.i("sector door: ${text.take(160)}")
                val bossAsk = "major trial" in Ocr.norm(text)
                if (Price.refuses(text) || !DoorChoice.mayAnswerYes(text, r.spec.currency) || bossAsk && next != null) {
                    lines.firstOrNull { Ocr.norm(it.text) == "no" }?.let { ctx.tapExact(it.center); ctx.wait(1.5) }
                    continue
                }
                if (bossAsk) r.bossNext = true
                ctx.tapExact(yes.center); ctx.wait(2.5)
            }
            waitForField(ctx, 10)
            val now = sectorPlace(r)
            if (now != null && now != LostSector.Place.Entrance) return
        }
        Trail.missing(ctx, "entrance: no door to $name", r.trailFields())
        ctx.stop("${r.spec.name}: stopped, no door to $name was found in the entrance; key spent, party still inside")
    }

    private fun painting(r: Run) {
        val ctx = r.ctx
        if (r.dry) ctx.stop("failed: dry run: the painting's question would be answered: run without Dry run, or from = ${r.map + 2}")
        val words = r.spec.routes[r.spec.route]?.map { Ocr.norm(it) } ?: emptyList()
        task(r, "Walking to the painting")
        for (step in r.spec.enter) {
            val p = step.trim().uppercase().split(Regex("\\s+"))
            when (p[0]) {
                "UP" -> paintingStairs(r, up = true)
                "DOWN" -> paintingStairs(r, up = false)
                "L", "R" -> { Stick.walk(ctx, if (p[0] == "L") -1.0 else 1.0, p.getOrNull(1)?.toLongOrNull() ?: 500); ctx.wait(0.5) }
                else -> MacroLog.i("unknown painting step '$step'")
            }
        }
        // a wrong painting stands further on, so the look goes a little back and forth around the stored spot
        val nudges = r.spec.paintingSearch ?: listOf(0L, 150L, -300L, -150L, 450L)
        val fee = r.spec.entryFee
        for (nudge in nudges) {
            if (nudge != 0L) { Stick.walk(ctx, if (nudge > 0) 1.0 else -1.0, abs(nudge)); ctx.wait(0.4) }
            var bubble: Match? = null
            val until = System.currentTimeMillis() + 2500
            while (bubble == null && System.currentTimeMillis() < until) {
                ctx.refresh()
                bubble = ctx.find(BUBBLE) ?: ctx.find(BUBBLE_CORE)
                if (bubble == null) ctx.wait(0.3)
            }
            if (bubble == null) continue
            ctx.tap(bubble); ctx.wait(1.0)
            var named = false
            var asked = false
            for (box in 0 until TALK_BOXES) {
                val text = stableText(ctx)
                val lines = ctx.readText()
                val all = Ocr.norm(text)
                MacroLog.i("painting: ${text.take(160)}")
                paintingGuard(r, text)
                if (words.isNotEmpty() && words.all { it in all }) named = true
                if (Price.expected(text, fee)) asked = true
                val take = lines.filter { Ocr.norm(it.text) == "take on the trial" }.maxByOrNull { it.center.y }
                if (take != null && lines.any { "check the trial" in Ocr.norm(it.text) }) {
                    // the painting's price is the only thing that may be spent
                    val free = DoorChoice.mayAnswerYes(text, r.spec.currency)
                    if (named && r.spec.paintingLevel in all && (free || asked && "ticket" !in all)) {
                        MacroLog.i("painting: taking on the trial")
                        ctx.tapExact(take.center); ctx.wait(2.0)
                        asked = confirmPainting(r) || asked
                        if (fee != null) r.paid += "the painting's entry, ${fee.amount} ${fee.currency}s" +
                            (if (asked) "" else " (its question did not name them)")
                        waitForField(ctx, 15)
                        r.expect = r.map + 1; r.moved = true
                        // a sector's entrance has no map's title: the next map's steps read where the party is
                        if (r.spec.maps.getOrNull(r.map + 1)?.steps?.contains("sector") == true) r.nextMap = r.map + 1
                        return
                    }
                    break
                }
                // another painting, or the trader beside it: closed
                if (closeTrader(r, lines) || ("painting of" in all && !named)) break
                ctx.refresh()
                if (ctx.find("field_menu_button") != null) break
                ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
            }
            closeBox(r)
        }
        Trail.missing(ctx, "map ${r.map + 1}: the painting's \"!\" was not found", r.trailFields())
        val locked = r.spec.needs?.let { " (is the side story \"${it.story}\" finished?)" } ?: ""
        ctx.stop("${r.spec.name}: stopped, the painting was not found$locked; " + (if (r.entered) "key spent, " else "") +
            "party still inside. Take on the painting by hand, then start again with from = ${r.map + 2} (no key is spent)")
    }

    /**
     * The flick at the painting's stair, checked: a climb moves the view. While it doesn't, a short walk to either side
     * and another flick; with none taking, the run stops before anything along the wrong row is pressed.
     */
    private fun paintingStairs(r: Run, up: Boolean) {
        val ctx = r.ctx
        for (nudge in STAIR_NUDGES) {
            if (nudge != 0L) { Stick.walk(ctx, if (nudge > 0) 1.0 else -1.0, abs(nudge)); ctx.wait(0.4) }
            val before = ctx.refresh().gray.clone()
            AreaNav.flickSettled(ctx, up)
            val change = Route.change(before, ctx.refresh().gray)
            before.release()
            MacroLog.i("painting stair flick: screen change ${"%.1f".format(change)}")
            if (change >= Route.table(ctx).flickChange) {
                if (nudge != 0L) r.searched += "map ${r.map + 1}: the painting's stair was not under the first flick"
                return
            }
        }
        Trail.missing(ctx, "map ${r.map + 1}: the flick at the painting's stair did not take", r.trailFields())
        ctx.stop("${r.spec.name}: stopped, the stair to the painting was not taken; " + (if (r.entered) "key spent, " else "") +
            "party still inside. Take on the painting by hand, then start again with from = ${r.map + 2} (no key is spent)")
    }

    /** Words at the painting that stop the run: a price the party can't pay, or anything asked to be bought. */
    private fun paintingGuard(r: Run, text: String) {
        val ctx = r.ctx
        val all = Ocr.norm(text)
        val fee = r.spec.entryFee
        if (fee != null && ("not enough" in all || "insufficient" in all)) ctx.stop("${r.spec.name}: stopped, not enough ${fee.currency}s " +
            "for the painting (${fee.amount}); nothing bought: '${text.take(120)}'; key spent, party still inside")
        if (purchaseHit(ctx, all) != null || buyWords(ctx).any { it in all })
            ctx.stop("${r.spec.name}: safety stop at the painting, something is asked to be bought: '${text.take(120)}'; nothing bought")
    }

    /**
     * A Yes / No box after "Take on the trial": Yes to the painting's own price (option `pay_entry`) or to a question that
     * spends nothing, else No and stop. True when the box named the price.
     */
    private fun confirmPainting(r: Run): Boolean {
        val ctx = r.ctx
        val fee = r.spec.entryFee
        var named = false
        for (box in 0 until 3) {
            val lines = ctx.readText()
            val yes = lines.firstOrNull { Ocr.norm(it.text) == "yes" } ?: return named
            val text = lines.joinToString(" ") { it.text }
            MacroLog.i("painting: ${text.take(160)}")
            paintingGuard(r, text)
            val price = Price.expected(text, fee)
            if (!price && !DoorChoice.mayAnswerYes(text, r.spec.currency)) {
                lines.firstOrNull { Ocr.norm(it.text) == "no" }?.let { ctx.tapExact(it.center); ctx.wait(1.5) }
                ctx.stop("${r.spec.name}: stopped, the painting asks to spend something else: '${text.take(120)}'; answered No; key spent, party still inside")
            }
            named = named || price
            ctx.tapExact(yes.center); ctx.wait(2.0)
        }
        return named
    }

    /** Tap through the completion screens, noting a White Key / Phantom Crystal Dimension. */
    private fun finish(r: Run): String = r.ctx.timed("after the last map") { finishInner(r) }

    private fun finishInner(r: Run): String {
        val ctx = r.ctx
        var rewardWaits = 0
        var lastBanner = ""
        // a trader's dungeon leaves by hand after its end screens: room for both
        repeat(if (r.spec.trader) 50 else 25) {
            ctx.refresh()
            if (ctx.find("field_menu_button") != null) {
                noteClock(r, "end")
                // a trader's dungeon can keep the party inside after the boss: a "!" or way out that shows is pressed
                if (r.spec.trader && !r.leftDungeon && r.outTries < OUT_TRIES && PhantomCrystal.inside(ctx)) {
                    r.outTries++
                    val way = waysOut(ctx).mapNotNull { ctx.find(it) }.minByOrNull { abs(it.center.x - 0.5) }
                    if (way != null) ctx.tap(way) else openBubble(r)
                    ctx.wait(2.0)
                    return@repeat
                }
                val still = whereAmI(r) != null
                if (still && r.spec.trader) Trail.missing(ctx, "no way out was found after the boss", r.trailFields())
                if (still) return "${r.spec.name}: ${if (r.leftDungeon) "the exit was taken" else if (r.spec.maps.any { it.boss } || r.spec.bossStops > 0) "the boss is beaten" else "the run is done"} but the party is still inside"
                return if (r.phantom) phantomDone(r) else "${r.spec.name} done"
            }
            if (Battle.inBattle(ctx)) { fight(r); return@repeat }
            if (r.spec.trader && !r.leftDungeon && r.outTries < OUT_TRIES && inTraderRoom(ctx)) { r.outTries++; leaveTraderRoom(r); return@repeat }
            val lines = ctx.readText()
            // (for tuning how long the screens after the last map take)
            MacroLog.i("after the last map ${Battle.clock()}: ${lines.joinToString(" | ") { it.text }.take(70)}")
            // an end screen still showing: the room was not free, so the tries to leave it start over
            if (r.spec.trader && endScreen(lines.map { it.text })) r.outTries = 0
            readPhantom(r, lines)
            if (r.spec.trader && closeTrader(r, lines)) return@repeat
            if (r.spec.trader && answerPortal(r, lines)) return@repeat
            // after End the game is back on the Another Dungeon map: its "???" tab glows with a White Key
            if (lines.any { Ocr.norm(it.text) == "another dungeon" } && lines.any { Ocr.norm(it.text) == "hollow" }) {
                if (phantomTabGlows(ctx)) { if (!r.phantom) MacroLog.i("the ??? tab glows: White Key"); r.phantom = true }
                ctx.tap(AD_CLOSE); ctx.wait(2.0)
                return@repeat
            }
            if (rewardScreen(lines)) {
                val before = r.rewards.toMap()
                val counted = noteRewards(r, lines)
                // the rows fade in after the title: give them a moment before tapping past the screen
                if (counted == 0 && rewardWaits < 2) { rewardWaits++; ctx.wait(1.5); return@repeat }
                // a badge has no count: taken beside the counted rows, unless one of those was it
                val badges = badgeRows(lines.map { it.text })
                for (name in badges) sameName(r.rewards, name).let { if (r.rewards[it] == before[it]) r.rewards[it] = (r.rewards[it] ?: 0) + 1 }
                if (counted == 0 && badges.isEmpty()) MacroLog.i("no rewards read on: ${lines.joinToString(" | ") { it.text }.take(400)}")
            }
            rewardWaits = 0
            // the end's own "Obtained <item> x<n>" banners; one that stayed up is counted once
            val banner = obtained(lines)
            if (banner.isNotEmpty() && banner.toString() != lastBanner)
                for ((raw, n) in banner) sameName(r.rewards, raw).let { r.rewards[it] = (r.rewards[it] ?: 0) + n }
            lastBanner = if (banner.isEmpty()) "" else banner.toString()
            // "Continue to skip?  End / Skip": End (Skip would spend another key and ticket)
            if (endNotSkip(r, lines)) return@repeat
            // "Travel to <place>? No / Yes" after the run: No, never travel away from where the run ended
            if (lines.any { Ocr.norm(it.text).startsWith("travel to") }) {
                lines.firstOrNull { Ocr.norm(it.text) == "no" }?.let {
                    MacroLog.i("\"${lines.first { l -> Ocr.norm(l.text).startsWith("travel to") }.text}\": No")
                    ctx.tapExact(it.center); ctx.wait(1.5)
                    return@repeat
                }
            }
            tapText(r, "OK", "Close", "Next", exact = true, tries = 1)
                ?: ctx.tap(Point(0.5, 0.2)) // the rest closes with a tap anywhere: up here, away from buttons
            // (a longer wait made the screens after the last map take much longer; each read takes a moment itself)
            ctx.wait(1.0)
        }
        // the picture kept with the report shows what stayed on screen
        if (r.spec.trader && !r.leftDungeon) Trail.missing(ctx, "no way out was found after the boss", r.trailFields())
        if (r.spec.trader && !r.leftDungeon && inTraderRoom(ctx)) return "${r.spec.name}: the boss is beaten but the party is still inside"
        return "${r.spec.name}: finished, but stuck on the screens after it (${seen(ctx)})"
    }

    /** Whether a screen is one of those that follow the last battle (the record, what was obtained, the rewards). */
    internal fun endScreen(lines: List<String>): Boolean {
        val all = lines.joinToString(" ") { Ocr.norm(it) }
        return listOf("obtain", "record this time", "congratulations").any { it in all }
    }

    /** On the "Continue to skip?" box, tap End. True if it was there. */
    private fun endNotSkip(r: Run, lines: List<Ocr.Line>): Boolean {
        if (lines.none { Ocr.norm(it.text).contains("continue to skip") }) return false
        val end = lines.firstOrNull { Ocr.norm(it.text) == "end" } ?: return false
        MacroLog.i("\"Continue to skip?\": End")
        r.ctx.tapExact(end.center); r.ctx.wait(2.5)
        return true
    }

    /** On the Another Dungeon map: the "???" tab glows cyan while a White Key is held. */
    internal fun phantomTabGlows(ctx: Context): Boolean {
        val bgr = ctx.colorMat() ?: return false
        val roi = bgr.submat((bgr.rows() * 0.037).toInt(), (bgr.rows() * 0.185).toInt(), (bgr.cols() * 0.342).toInt(), (bgr.cols() * 0.417).toInt())
        val hsv = org.opencv.core.Mat(); org.opencv.imgproc.Imgproc.cvtColor(roi, hsv, org.opencv.imgproc.Imgproc.COLOR_BGR2HSV)
        val mask = org.opencv.core.Mat(); org.opencv.core.Core.inRange(hsv, org.opencv.core.Scalar(80.0, 80.0, 180.0), org.opencv.core.Scalar(105.0, 255.0, 255.0), mask)
        val frac = org.opencv.core.Core.countNonZero(mask).toDouble() / (mask.rows() * mask.cols()).coerceAtLeast(1)
        listOf(roi, hsv, mask, bgr).forEach { it.release() }
        return frac > 0.15
    }

    internal val AD_CLOSE = Point(0.88, 0.03)
    /** The Another Dungeon map's "???" tab (it glows with a White Key: see [phantomTabGlows]). */
    internal val AD_OTHER_TAB = Point(0.38, 0.11)

    private fun readPhantom(r: Run, lines: List<Ocr.Line>) {
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        if ("white key" in all || "phantom crystal" in all) {
            if (!r.phantom) MacroLog.i("White Key: the Phantom Crystal Dimension is open")
            r.phantom = true
        }
    }

    private fun checkPhantom(r: Run) {
        val all = r.ctx.readText().joinToString(" ") { Ocr.norm(it.text) }
        if ("white key" in all || "phantom crystal" in all) {
            MacroLog.i("White Key: the Phantom Crystal Dimension is open")
            r.phantom = true
        }
    }

    // --- helpers ---------------------------------------------------------------------
    /** Tap the first on-screen text matching one of [wants]; never on a purchase offer, never a "+". */
    private fun tapText(
        r: Run, vararg wants: String, exact: Boolean = false, tries: Int = 3,
        minY: Double = 0.0, minX: Double = 0.0, maxX: Double = 1.0,
    ): Ocr.Line? = tapText(r.ctx, *wants, exact = exact, tries = tries, minY = minY, minX = minX, maxX = maxX)

    /** [tapText] outside a run (DungeonDoor.kt): the same purchase guard. */
    internal fun tapText(
        ctx: Context, vararg wants: String, exact: Boolean = false, tries: Int = 3,
        minY: Double = 0.0, minX: Double = 0.0, maxX: Double = 1.0, accept: (Ocr.Line) -> Boolean = { true },
    ): Ocr.Line? {
        repeat(tries) {
            val lines = ctx.readText()
            val all = lines.joinToString(" ") { Ocr.norm(it.text) }
            purchaseHit(ctx, all)?.let { w ->
                lines.firstOrNull { Ocr.norm(it.text) in setOf("cancel", "no", "close", "back") }?.let { ctx.tapExact(it.center) }
                ctx.stop("safety stop: the game offered a purchase ('$w'); nothing bought")
            }
            for (want in wants) {
                val n = Ocr.norm(want)
                val hit = lines.firstOrNull { l ->
                    val t = Ocr.norm(l.text)
                    l.center.y >= minY && l.center.x in minX..maxX && t.isNotEmpty() && accept(l) &&
                        (if (exact) t == n else t == n || t.contains(n) || Ocr.similarity(l.text, want) >= 0.8)
                }
                if (hit != null) {
                    if (Ocr.norm(hit.text) == "yes" && Price.refuses(lines.joinToString(" ") { it.text })) {
                        lines.firstOrNull { Ocr.norm(it.text) == "no" }?.let { ctx.tapExact(it.center) }
                        MacroLog.i("a question names a cost that is not expected, not answered Yes: '${all.take(120)}'")
                        return null
                    }
                    ctx.tapExact(hit.center); return hit
                }
            }
            if (it < tries - 1) ctx.wait(1.0)
        }
        return null
    }

    private fun seen(ctx: Context) = ctx.readText().joinToString(" | ") { it.text }.take(300)

    internal fun waitForField(ctx: Context, seconds: Int = 20): Boolean {
        val end = System.currentTimeMillis() + seconds * 1000
        while (System.currentTimeMillis() < end) {
            ctx.refresh()
            if (ctx.find("field_menu_button") != null) return true
            if (Battle.inBattle(ctx)) return false
            ctx.wait(0.3)
        }
        return false
    }
}
