package anothermacro.logic

import macroforge.MacroSteps
import macroforge.MacroSteps.Step

/**
 * The logic's own steps in plain words, for the app's "How it works" ([MacroSteps]): what the
 * code in this package does, read from the same data it runs on (a dungeon's maps, chests and
 * fixed route from its macro file's `dungeon:` block) and the options as set now. Kept next to the code it describes:
 * change a step there, change its words here (both ship in the logic pack).
 */
object HowItWorks {
    fun explain(action: String, arg: Any?, env: MacroSteps.Env): List<Step>? = when (action) {
        "another_dungeon" -> dungeon(arg.toString(), env)
        "phantom_crystal" -> phantom(env)
        "cat_daily" -> catDaily(env)
        "list_items" -> listItems(arg.toString())
        "teleport" -> teleport(env.options)
        "calibrate_walk" -> listOf(
            Step("Read on the area map where the party is; stay within the span option of that spot"),
            Step("Part holds: walk left and right for set times from 0.1 to 6 s"),
            Step("Part swipes: the same walk with a shorter or longer swipe, slid slowly or at once"),
            Step("Part stroke: the watched hold against one unbroken stroke"),
            Step("Part goals: walk to random spots, holding for the time the hold-time formula gives; when the view stands still too long, or stood at the lift and never scrolls on, take the paused time off the predicted spot and close the gap with a short walk"),
            Step("Part freezes: the same walks, started just before the game's next expected pause (about every 60 s), with a screenshot during one"),
            Step("For every walk: predict the spot from the time the finger was really down, read the area map to check it and log both; walks ending at a wall are left out; a battle stops the macro"),
        )
        "fight" -> listOf(Step("Fight the battle on screen to its end: each party slot uses its skill from the options " +
            "(${skills(env.options, arg?.toString()?.takeIf { it != "true" } ?: "skill_")}); a defeat stops the macro"))
        "pick_party" -> listOf(Step("Tap Party; on the Party page tap the arrows until party ${env.options[arg.toString()]?.let { MacroSteps.shown(it) } ?: arg} " +
            "(its number in the game's list, read from the dots under it) is in front, then close the page"))
        "find_feather" -> listOf(Step("Look for the cat's feather bubble around the party and tap it"))
        "read_cat_clues" -> listOf(Step("Read today's clues in the Cat Scratchbook (on-screen text)"))
        "cat_trips" -> listOf(Step("For every cat spot in the data: travel there by the World Map (place, panel entry), take its door or stairs and walk in, without looking for the cat, and read the map it ended on; then stop listing which trips arrived, which ended on another map and which failed (option spots: only the spots named)"))
        "cat_measured" -> listOf(Step("Write every cat spot this phone measured to the log (one \"MEASURED cat spot\" line each), then stop; the game isn't needed"))
        else -> null
    }

    private fun listItems(macro: String): List<Step> {
        val read = listOf(
            Step("A list with amounts: read names and amounts twice, scroll so that a row repeats, and read on until the list stops moving"),
            Step("Gear, badges and other card lists: read every card and scroll; where cards look alike, scroll less than one card at a time, so each copy is counted"),
        )
        val lost = Step("Items page expected but not there: go back to the field, open it again and report it")
        if (macro == "list-items") return listOf(
            Step("Open the menu, then Items"),
            Step("For each list switched on (options from, to): run its own macro from its list step, which leaves the category list open", read),
            lost,
            Step("Back to the field; no item is tapped"),
        )
        return listOf(
            Step("Open the menu, then Items (steps menu and Items page)"),
            Step("Scroll to the category's name and tap it, then each side tab if it has any; the currencies are read beside the category list", read),
            lost,
            Step("Save each list on this phone, then go back to the field (step close); no item is tapped"),
        )
    }

    private fun on(v: String?, default: Boolean = false) = v?.trim()?.lowercase()?.let { it in setOf("1", "true", "yes", "on", "y") } ?: default

    /** "slot 1: skill 4, slots 2-4: Attack" from skill_1..4 (auto = Attack). */
    internal fun skills(o: Map<String, String>, prefix: String): String {
        val setup = Battle.Setup.from(o, prefix)
        fun one(v: String) = if (v == "auto") "Attack" else "skill $v"
        fun all(s: List<String>) = if (s.all { it == "auto" }) "all slots: plain Attack" else s.mapIndexed { i, v -> "slot ${i + 1}: ${one(v)}" }.joinToString(", ")
        val force = setup.anotherForce ?: return all(setup.skills)
        return all(setup.skills) + "; Another Force before attacking, from ${if (force.full) "a full" else "half a"} bar (${all(setup.forceSkills)})"
    }

    /** The battle macro's options this macro keeps for it (battle.skill_1 -> skill_1). */
    private fun battle(o: Map<String, String>) = o.filterKeys { it.startsWith("battle.") }.mapKeys { it.key.removePrefix("battle.") }

    // --- Another Dungeon ---------------------------------------------------------------------

    private fun dungeon(id: String, env: MacroSteps.Env): List<Step> {
        val o = env.options
        val text = env.file("macros/dungeon/$id.yaml") ?: return listOf(Step("Play the Another Dungeon run \"${id.replace('-', ' ')}\" (its data isn't downloaded yet)"))
        val spec = runCatching { AnotherDungeon.spec(text, id, AnotherDungeon.area(o), AnotherDungeon.route(o)) }.getOrElse { return listOf(Step("Play the Another Dungeon run \"$id\" (${it.message})")) }
        val out = ArrayList<Step>()
        val opt = { keys: List<String> -> MacroSteps.optionsIn(keys.joinToString(" "), o) }

        // 1. the party
        out += Step("A key colour an earlier pass ran out of: first look at the key count at the Another Dungeon door; no key left: stop here, no party picked")
        val n = Party.number(o["party"])
        out += if (n != null) Step("Put party $n in front (Menu → Party), from the field", env.steps("pick-party", mapOf("party" to "$n")).orEmpty(),
            macro = "pick-party", note = opt(listOf("party")), label = "macro pick-party")
        else Step("Keep the party that is in front now", note = opt(listOf("party")))

        // 2. the runs
        val plan = AnotherDungeon.keyPlan(o)
        val keyNote = opt(listOf("red_key", "green_key", "very_hard", "runs", "all_keys"))
        if (plan.keys.isEmpty()) {
            out += Step("Stop: no key is switched on, so no run is done (only the party is picked)", note = keyNote)
            return out
        }
        fun keyName(k: String) = "${spec.colour(k)} keys (${if (k == "red") "Very Hard" else "Hard"})"
        val all = plan.runs == Int.MAX_VALUE
        val head = plan.keys.joinToString(", then ") { k -> if (all) "runs with ${keyName(k)} until they run out" else "${plan.runs} run(s) with ${keyName(k)}" }
            .replaceFirstChar { it.uppercase() } + (if (spec.keyCost > 1) " (${spec.keyCost} keys a run)" else "") + ". Each run:"
        out += Step(head, run(spec, env), note = keyNote)

        // 3. the battles
        val bossOwn = on(o["boss_setup"])
        out += Step("Every battle: the battle macro with this macro's Battle options (${skills(battle(o), "skill_")})" +
            (if (bossOwn) "; the boss with the Boss skill options (${skills(o, "boss_skill_")})" else spec.bossSkills.takeIf { it.isNotEmpty() }?.let { own -> "; the boss with skill " + own.entries.joinToString(", skill ") { "${it.value} for party slot ${it.key}" } + " and the same otherwise" } ?: "; the boss too"),
            macro = "battle", note = opt(listOf("boss_setup")), label = "macro battle")
        // 4. the end
        out += Step("Stop with a report: runs done, time, chests and items found. Keys are never bought: the runs also end when the keys run out, " +
            "and any purchase offer stops the macro")
        return out
    }

    private fun run(spec: AnotherDungeon.Spec, env: MacroSteps.Env): List<Step> {
        val o = env.options
        val out = ArrayList<Step>()
        val opt = { keys: List<String> -> MacroSteps.optionsIn(keys.joinToString(" "), o) }
        out += toDoor(env, "inside ${spec.name}")
        val era = if (spec.era == "???") "\"???\"" else spec.era
        out += Step("Open the door's panel for ${spec.name}: the \"!\" over the door, the $era tab (a tab that ignores the tap: another continent first, Migleina, then the next ones, then the tab again)" + (spec.area?.let { ", $it" } ?: "") +
            ", the label (the view is located by its labels and panned straight to the label's stored spot; a label not found that way is searched for, nearest parts first, and the outcome says so)",
            env.steps(DungeonDoor.MACRO, DungeonDoor.Door(spec.name, spec.era, null, spec.area, spec.label).params(DungeonDoor.enabled(o), true)).orEmpty(),
            macro = DungeonDoor.MACRO, label = "macro ${DungeonDoor.MACRO}")
        out += Step("Pick the difficulty of the key (green: Hard, red: Very Hard)")
        out += Step("Check the key the game asks for (never bought; with none left these runs end). A White Key already held is dealt with first (White Key option)")
        spec.ship?.let { sh ->
            out += Step("On the ship the door leads to (title ${sh.title}): tap ${sh.words.first()} and the level chosen (option level: ${o["level"] ?: "1"}), after the ship's \"!\" when nothing is open; " +
                "Yes only to a question naming them; an exchange screen is left. A locked level or anything not found stops the run with a screenshot, the party still on the ship",
                note = opt(listOf("level")))
        }
        val ticket = on(o["cat_ticket"])
        out += if (ticket) Step("Tap Skip with a Cat Express Ticket (when there is one): straight to the clear screen, the maps below are skipped; with no ticket, Move as usual",
            note = opt(listOf("cat_ticket")))
        else Step("Tap Move", note = opt(listOf("cat_ticket")))

        if (spec.portal.isNotEmpty()) out += Step("Behind the door is a selection map: take the portal to ${spec.portal.first()} (only what names it is tapped or answered Yes, " +
            "and one \"!\" is pressed to see what it is). Not found: stop with a screenshot; the party stays there, take the portal by hand and start again with no new key. " +
            "Nothing is moved to if the door's box does not name the Vortex")
        val unknown = spec.maps.filter { it.chestsUnknown }.sumOf { it.chestsCount }
        if (unknown > 0) out += if (on(o["without_chests"])) Step("Chest spots are not known ($unknown chests): they are left behind", note = opt(listOf("without_chests")))
            else Step("Chest spots are not known ($unknown chests): each of their maps is walked through once, street by street, and a closed chest seen on screen " +
                "is walked to and opened. The outcome says where each was found and how many were not. The Without chests option skips the search", note = opt(listOf("without_chests")))
        val clear = AnotherDungeon.defeatAll(o)
        val cap = o["clear_max_battles"]?.let { MacroSteps.shown(it) }?.takeIf { it != "0" }
        if (!spec.tested) out += Step("Not tested yet: one run per start, whatever the Runs and All keys options say")
        if (spec.pick > 0) out += Step("Maps picked at random: the start, ${spec.pick} of the maps below chosen at their doors, then a boss room. " +
            "Each map is known by its title; the parts of from and to are the places in the run (1 = the start, ${spec.pick + 2} = the boss)")
        // (a map with several starts is told by its first one)
        for ((i, m) in spec.maps.map { it.starts.firstOrNull() ?: it }.withIndex()) {
            val sub = ArrayList<Step>()
            if (m.unchecked) sub += Step("First run of this map: " + (if (m.layout != null && m.steps == null)
                "one look at the area map: a party standing at a stored way in takes the stored streets as they are, else they are lined up with the live ones; then they are walked " +
                    (if (m.picture) "; this map is stored as the wiki drew it, so it is placed from where the party came in and the middle of the map, and when that does not fit it walks the party's street from end to end, takes a stair and walks that street too until the drawing can be placed, and with no sure line-up stops there, with the live streets in the log"
                    else " (no sure line-up: the stored values, and the run outcome says so)") +
                    (if (m.searches) "; of the map's ${m.ways.size} ways the one the party came in at is the arrival, the others are tried after the stops (the one learned to lead on first, else the shortest walk): " +
                        "Yes only to a question that asks to buy, use or give nothing; a way that leads back is taken back again, a map with no other way is left by the way in; at most 8 map changes, then the run stops"
                    else if (m.ways.size == 2) "; of the map's two ways the one the party came in at is the arrival, the other the exit" else "") +
                    "; with no stored arrival the party's spot is used, and an exit no stored street leads to is searched by the area map after the chests"
                else "no stored streets to line up") +
                (if (m.layout != null && m.steps == null && !m.scaleMeasured) ". How far a hold walks on this map is not stored: it is measured on the way from the minimap, " +
                    "and once ${ScaleLearn.NEEDED} walks agree on something over ${(ScaleLearn.OFF * 100).toInt()}% off, the run walks by that and the outcome says to store it" else "") +
                ". At most 3 tries at the exit, 2 empty looks around and 10 minutes without battles; then it stops and says where the party is")
            // a map whose enemies run out: the ones the walk to the stops didn't meet, before the exit
            val enemiesLeft = if (m.enemies && !m.boss && m.layout != null && m.steps == null) {
                if (clear) Step("Every stop done: fight the enemies still left, walking back and forth, until the game says \"The enemies have disappeared\"" +
                    " (skipped when it already said so on the way)" + (cap?.let { " (at most $it battles)" } ?: "") +
                    ". When the last walk ran to the street's end, a short walk into the wall there keeps the party's spot exact", note = opt(listOf("defeat_all", "clear_max_battles")))
                else Step("Don't stop for the enemies left: straight to the exit once the stops are done", note = opt(listOf("defeat_all")))
            } else null
            if (m.enemies && !m.boss && m.layout != null && m.steps == null)
                sub += Step("Walk to the stops below at once, fighting the battles met on the way (after each one the party's spot is read again, and when the first look shows no party marker, a battle that was starting is fought first, then it looks again). A stairs flick that does not move the view is tried twice more a little to the side before the area map is opened; after a battle at the flick it is made again from the same spot. When the view stands still with no battle in a walk (a pause of the game, or only the camera), the spot is read on the minimap (else the area map) and only what is left is walked")
            if (m.cameraEdge) sub += Step("Where the view stops before the street's end on this map, walk on to the end with no area map look")
            when {
                m.free -> {
                    if (m.sparkles.isNotEmpty()) sub += Step("One look at the area map on arrival: walk the stored sparkle spots that show an icon (all of them when none does), planned from where the party stands",
                        note = opt(listOf("sparkles")))
                    sub += Step("Search the way on (never looking around): a known way is walked at once; else the doors not tried yet, stored ones first, then the door icons of the area map" +
                        (if (m.doorEnds != null) ", then the street ends" else "") + ". Each door's question is read: Yes only to a way that helps and asks to buy, use or give nothing, " +
                        "No to another area's chest map. At most 8 map changes and 10 minutes without battles; every way found is remembered and told in the outcome")
                }
                m.steps != null -> m.steps.forEach { sub += fixedStep(it, spec) }
                m.layout == null -> sub += Step("Look around the map and tap each \"!\": its chest, then ${boss(spec)}")
                spec.pick > 0 -> {
                    sub += Step("One look at the area map on arrival: the walk is planned from where the party stands" +
                        (if (m.sparkleIcons) ", through the stored sparkle spots that show an icon (all of them when none does)" else "") +
                        (if (m.chests.isNotEmpty()) ", through its ${m.chests.size} chest(s)" else "") + " to the nearer door")
                    if (m.exits.isNotEmpty()) sub += Step("Read where the doors lead (at most 3 presses): a chest map is taken before a sparkle map before a safe one, bosses in the order listed. " +
                        "Yes only to a question that asks to buy, use or give nothing; unknown names: the door the party stands at, told in the outcome")
                }
                m.path != null -> {
                    if (m.barePath != null) sub += Step("The route has the sparkle stops unless sparkles are switched off, or an earlier run stood on every one and saw none: then the route planned without them is walked", note = opt(listOf("sparkles", "sparkles_recheck")))
                    // the option hunt_horrors walks the path planned with the Horrors
                    if (m.chests.isNotEmpty()) sub += Step("A chest that the walk runs into is opened there (its \"Obtained\" banner is waited for) and counts at its stop, with no search around it (the walk ends there)")
                    if (m.chests.isNotEmpty()) sub += Step("A chest with no \"!\" at its stop but in view on screen is walked to before the area map is opened (at a street's end the party stands off the middle of the screen, and is taken to)")
                    if (spec.drafted && m.chests.isNotEmpty()) sub += Step("At a stop for a chest at a street's end, walk on into the wall before looking for its \"!\" (an exit a little short of a street's end: walked on into the wall when its sign does not show)")
                    if (m.sideRooms.isNotEmpty()) sub += Step("${m.sideRooms.size} of the chests may sit behind a door on their street: at such a stop walk to the door, tap its sign, walk in the room to the side the chest is stored on (left unless the data says right) until its \"!\" shows (then the other way), take the same door out and go on. The spot is checked on the minimap before the sign is looked for. No door sign there: one area map read and another look, then the chest is looked for on the street with no stepping about")
                    for (leg in (if (on(o["hunt_horrors"], false) && m.horrorPath != null) m.horrorPath else m.path)) {
                        if (leg.target == "exit") {
                            if (m.chests.isNotEmpty()) sub += Step("A chest not found on the way: one more try, walking to it by the area map")
                            enemiesLeft?.let { sub += it }
                        }
                        sub += leg(leg, o)
                    }
                }
                else -> {
                    if (m.measureStart) sub += Step("After a warp statue's entry, the first time for each statue: one look at the area map; the party's x replaces the stored start when it is off, and a party on another street stops the run")
                    if (m.medalTour != null || m.chestTour != null || m.holoTour != null || m.mimicTour != null || m.enemyTour != null || m.horrorTour != null) sub += Step("A run that begins inside the map (a part run, a resume): one look at the area map finds the party on the stored streets, the mission book is read, and every tour starts from that spot (its first leg is planned over the stored streets, the rest are the stored legs); only a party off the known streets is told as a fallback")
                    if (m.medalTour != null) sub += Step("Medal mission: walk the stored moves from whichever statue entry the party came in at to the medal spots that runs found active, without a look at the area map, in the cheapest stored order (as many as the book needs, no discovery); when those leave the mission short, one look at the area map adds the other stored spots that show their icon; then the stored way back to the nearest statue; an icon that is not stored, a walk that fails or a mission still short hands over to the live area map, and the run outcome says so")
                    if (m.chestTour != null) sub += Step("Chest mission: one look at the area map tells which of the stored chest sacks are shown, then walk the stored moves to them from whichever statue entry the party came in at, in the cheapest stored order, and press each chest's \"!\" (as many as the book needs), then the stored way back to the nearest statue; a walk that fails or a mission still short hands over to the live area map, and the run outcome says so")
                    if (m.mimicTour != null) sub += Step("Mimic mission: no icon look (a Mimic can be any triangle and moves), so walk the stored moves to every stored triangle spot in the stored order of the statue entry the party came in at; at each spot fight what came, press a \"!\" that shows, fight its battle and read the mission book; stop when the count is reached, then the stored way back to the nearest statue; a second pass follows when the first ended short, and the run stops, told in the outcome, when two passes were not enough")
                    if (m.enemyTour != null) sub += Step("Enemy mission (defeat the enemies that block the path): the same over every stored field-enemy spot (white star with a \"!\") from the statue entry the party came in at; an enemy is fought, or defeated at once with the tool, until the book's count is reached. A Horror mission has no stored spots yet: the run stops, told in the outcome")
                    sub += Step("A game question to cut a blockage (\"Use the item to cut the weeds / the tree?\") is answered Yes wherever a walk meets it; a field screen with no menu button for a minute is logged with what it shows, and after four minutes the run stops and says so instead of hanging")
                    if (m.holoTour != null) sub += Step("Hologram mission: the stored order of the 4 hologram spots from whichever statue entry the party came in at; at each one its \"!\" is pressed, the answer logged and the mission book read, and the walk stops at the machine that works, then the stored way back to the nearest statue. A walk that does not get there, or no candidate working, is told in the outcome and the live area map search follows")
                    if (m.chestTour != null && (m.medalTour != null || m.mimicTour != null || m.enemyTour != null || m.horrorTour != null || m.holoTour != null)) sub += Step("With the option all chests on, every chest sack the one area map look shows is a stop of the same stored route as the mission's stops (a hop to another statue is stored where it saves walking), not a second loop; a chest spot with no sack on the look is skipped", note = opt(listOf("all_chests")))
                    if (m.medalTour != null || m.chestTour != null) sub += Step("A stop whose stored walk fails counts like an empty stop: a spare active spot joins, it is tried once more at the end, and the party is located toward the next stop (or the failed one when it was the last); a box over the field is closed with its own button, and a message with nothing to choose is tapped away (the login-bonus ad is watched, a question is left) before a walk or an area map look, and a look still blocked never triggers blind moves. In a dungeon walked by the hold table, a stored hold that something cuts (the menu button goes, or a battle comes) is waited out and only the rest is walked; a stair that does not take the first flick is flicked again from three spots around it; a cut walk to a warp statue is checked for the statue's \"!\", walked once more when it does not show, and only then read on the area map")
                    if (AnotherDungeon.mixes(m)) sub += Step("This run's sparkles move: the one area map look on arrival reads them, and one walk is planned through the chests and the sparkles together, then the exit (a party not seen there: the sparkles first, then the chests)", note = opt(listOf("sparkles")))
                    if (m.sparkleIcons && !AnotherDungeon.mixes(m)) sub += Step("Read where this run's sparkles are on the area map and pick each one up" +
                        (if (m.missionSparkles) "" else " (only the twinkle's four-pointed stars by the party are looked for (at a street's end also toward that end, where the party then stands), and tapped among; a light elsewhere is walked to, and one a walk does not move is tapped where it shows; no walk is held for less than a second, a shorter one steps back first, and one stop gets 45 s; a picture is kept where nothing showed by the party; a miss is checked on the area map's bag icon and tried once more from the right spot)") + " (a walk that stops at a \"!\" answers the questions game.yaml lists, like weeds to cut: Yes)" +
                        (if (on(o["discover_sparkles"], false)) " (discovery is on: no fixed street graph, the spots are found on the live area map and the run outcome says so; the exit takes its fixed path when the party's spot is known, else the live map for at most 2 minutes)" else "") +
                        (if (m.missionSparkles) " (the mission's medal spots: once the voice guide says the mission is accomplished, the rest are left out)" else "") +
                        (if (on(o["sparkles"], true)) "" else " (left out)"), skipped = !on(o["sparkles"], true), note = opt(listOf("sparkles")))
                    if (m.chests.isNotEmpty() && !AnotherDungeon.mixes(m)) sub += Step("Walk to its ${m.chests.size} chest(s), nearest first, and open each one (a chest not found gets one more try before the exit)")
                    if (m.exit != null) enemiesLeft?.let { sub += it }
                    if (m.exit != null) sub += Step(if (m.exitWalk) "Walk off the edge of the map to the next one" else "Walk to the exit and take it")
                    m.exitSteps?.forEach { sub += fixedStep(it, spec) }
                }
            }
            if (m.layout?.warps?.isNotEmpty() == true) sub += Step("Some streets are reached only by a \"!\" pair: the walk presses the \"!\" at one end, then reads on the area map that the party came out at the other; reported in the run outcome")
            if (m.choice.isNotEmpty()) sub += Step("Pick the route (option route: ${spec.route}): go to each choice spot (the one that was right before first), press the \"!\" or sign there and answer Yes only to a question naming that route, No to any other; " +
                "never more presses than the ${m.choiceCount} choices drawn, then the run stops with a screenshot", note = opt(listOf("route")))
            if (m.boss && m.steps == null && m.layout != null) sub += Step("Fight ${boss(spec)}")
            if (spec.bossStops > 0 && i == spec.maps.lastIndex) sub += Step(if (m.ways.size >= 2)
                "Every stop done: look around for the portal out the bosses unlock, and answer Yes only to a question about leaving; when none is found, leave by the other drawn way"
                else if (m.exit != null || m.ways.isNotEmpty())
                "Every stop done: leave by the map's way out (the portal the bosses unlock)"
                else "Every stop done: look around for the portal out the bosses unlock, and answer Yes only to a question about leaving")
            val title = (if (spec.pick > 0) "Map (${m.group ?: "boss"}): " else "Map ${i + 1}: ") + m.names.first() + if (m.boss) " (${boss(spec)})" else ""
            out += Step(title, sub)
        }
        val starts = spec.maps.sumOf { it.starts.size }
        if (starts > 0) out += Step("A map the party can come into at several places: one look at the area map on arrival picks the stored start (by the party's marker); none fitting stops the run with a screenshot")
        if (spec.trader) out += Step("The trader's offer or exchange list is always closed (No, Cancel, Close or its X): nothing is exchanged. " +
            "Party still inside after the boss: a \"!\" or way out that shows is pressed, and only a question about leaving is answered Yes. " +
            "In the room with no field menu (the tries start over while end screens still show) the trader's talk is closed, then a flick up to the back door" +
            (if (spec.clock) ". The clock is noted at each map and told in the run outcome" else ""))
        out += Step("After the boss: read the rewards, tap through the result screens, and on \"Continue to skip?\" tap End")
        out += when (o["white_key"]?.trim()?.lowercase() ?: "phantom") {
            "stop" -> Step("If a White Key dropped: stop and leave the Phantom Crystal Dimension to you", note = opt(listOf("white_key")))
            "keep_going" -> Step("If a White Key dropped: ignore it and go on with the runs", note = opt(listOf("white_key")))
            else -> Step("If a White Key dropped: play the Phantom Crystal Dimension, then go on with the runs",
                env.steps("phantom-crystal").orEmpty(), macro = "phantom-crystal", note = opt(listOf("white_key")), label = "macro phantom-crystal")
        }
        return out
    }

    /** "the boss Ancient Sentry", or "the boss" when the data has no name. */
    private fun boss(spec: AnotherDungeon.Spec) = "the boss" + if (spec.boss.isNotBlank()) " ${spec.boss}" else ""

    /** One leg of a map's fixed route. */
    private fun leg(leg: Route.Leg, o: Map<String, String>): Step {
        fun collect(option: String, text: String): Step {
            val take = on(o[option], true)
            return Step(if (take) text else "$text: left out", skipped = !take, note = MacroSteps.optionsIn(option, o))
        }
        return when {
            leg.chest != null -> Step("Walk to chest ${leg.chest + 1} and open it")
            leg.sparkle != null -> collect("sparkles", "Walk to sparkle ${leg.sparkle + 1}: tap among its twinkling stars by the party until the \"Obtained\" banner, with short steps to both sides when none shows")
            leg.fish != null -> collect("fish", "Walk to fish ${leg.fish + 1} and throw the harpoon (one try)")
            leg.boss != null -> Step("Walk to boss spot ${leg.boss + 1}, press its \"!\", say Yes and fight it (no fight there is reported)")
            leg.horror != null -> Step("Walk to Horror ${leg.horror + 1} and fight it (a Horror that is not there is reported and skipped)")
            leg.jar != null -> collect("jars", "Walk to bait jar ${leg.jar + 1} and empty it if it is full")
            leg.target == "exit" -> Step("Walk to the exit and take it to the next map")
            else -> Step("Walk to ${leg.target}")
        }
    }

    /** A small map's fixed step (the dungeon data's `steps:`). */
    private fun fixedStep(raw: String, spec: AnotherDungeon.Spec): Step {
        val p = raw.trim().split(Regex("\\s+"))
        fun dir() = if (p.getOrNull(1)?.uppercase() == "R") "right" else "left"
        return Step(when (p[0].uppercase()) {
            "BUBBLE" -> "Tap the \"!\" here (a chest or the way on)"
            "DOOR" -> "Walk that way in short steps until a \"!\" shows, press it and answer Yes to its question (only one that spends nothing)"
            "SACKS" -> "Trap room: walk to each sack in its stored order (the stored streets are lined up with the area map first) and press its \"!\""
            "WAVES" -> "Trap room: read the area map for an enemy and walk to the nearest; with none to be seen, walk the ways they come in by; fight until the boss is beaten, or take the stored stair once its icon shows. Stops after 16 walks with no battle"
            "SECTOR" -> "Combat areas: from the entrance, take each area's door and walk to its Horror (fighting what is on the way; the streets are lined up with the area map first), then the boss's door and the boss. When the time is up the game moves the party to the boss"
            "PAINTING" -> "From where the party arrives, walk to the chosen painting (${spec.enter.joinToString()}), press its \"!\" and take on the trial only when the talk named that painting and " +
                (spec.entryFee?.let { "nothing but its price (${it.amount} ${it.currency}s, option pay_entry) is spent; with too few the run stops" } ?: "nothing is spent") +
                "; any other box is closed. Not found: the run stops with a screenshot"
            "TO" -> "Walk to the stored spot by the area map (stairs included)"
            "RUCYANA_ENTRANCE" -> "In the entrance room, walk both ways; tap the door sign when it shows, else read the \"!\" (the trader's only once); Yes only to the door's question that there is no return, anything else is closed (the trader included)"
            "RUCYANA" -> "In the one large map: read the exit's inscription; up the stair to the middle teleporter and pick a corner (never Current or Unknown Location, never Cancel); the layout is told by where the party lands, and where two layouts share a corner by walking to both walls, and a part run that starts elsewhere tells it by the streets on the area map; every outer chest in the stored order (when the Picture Room is wanted the order also memorizes its four statues), each enemy standing in a street walked to and fought first (with the option for an owned Smashy Hammer, the order also goes through the cracked walls: a flick, else the \"!\" there and Yes only to a question about opening it; a wall that stays shut ends the shortcuts for the run and is told); then what the inscription asks for (more Ruins Undead, the Armored Rollers, the switches, or the Mimics by the teleporters); back to the middle (Center) through the corner teleporter nearest to where the chests ended (the starting corner's when that one offers no Center); down to the exit door (a teleporter or a portrait met on the way means the stair down was missed: it goes down again), the two Ingot pots, the Treasure Room's chests; the Picture Room when the exit asks for the Darkness of Treasure or the option says always (its door if it opens by itself, else each portrait set to its starred picture, then the boss and the pot; a portrait without a star leaves it out); down, and out by the exit door (\"Leave the dungeon?\" Yes). An exit that stays locked stops the run inside. Anything that does not match stops the run with a screenshot"
            "BOSS" -> "Walk ${dir()} to the boss, say Yes to \"Proceed?\" and fight ${boss(spec)}"
            "CHEST" -> "Walk ${dir()} until the chest's \"!\" shows and open it"
            "ASK" -> "Tap the \"!\" here and leave its menu or question open for the next step; when the next step picks a destination, the destination list must show, else the box is closed, the party pushes toward the exit and asks again (never a blind pick)"
            "TEXT" -> "Tap the text \"${p.drop(1).joinToString(" ")}\" on the screen"
            "OK" -> "Tap away a toast or a message box"
            "WAIT" -> "Wait ${p.getOrNull(1) ?: "1"} s"
            "MISSION" -> "Read the mission book (kind and Total n/m); a mission other than the medal search, the hologram search or opening chests stops the run"
            "YES" -> "Answer the question with Yes"
            "UP", "DOWN" -> "Take the stairs ${if (p[0].uppercase() == "UP") "up" else "down"} and go on once the picture holds still"
            "SETTLE" -> "Wait for the next map to show"
            "CORNER" -> "Pick the warp statue's corner entry for the mission (hologram: south-east, others: north-west)"
            "SAMS" -> "Walk east until the stair wall stops the party (the start mark), then hold west to each stored stop and press the \"!\" of the Sams it reaches (3 at the first, the last one at the second), by their words: a Sam gives its item, the swap guide is closed once and skipped, the exit door says No. Then one hold west to the exit door (the \"!\" furthest east): Yes. A run that resumed inside the Lab counts a Sam with no \"!\" as pressed by the earlier run (not missing). Fallbacks, told in the log and the run outcome: a fresh visit with a Sam still missing searches step by step from the stair wall; after that search, or when the door is not there, west until the wall by the swap guide stops the party and the stored hold east to the door. Never a blind tap; no exit = the run stops"
            "U" -> "Take the stairs up"
            "D" -> "Take the stairs down"
            "L", "R" -> "Walk ${if (p[0].uppercase() == "R") "right" else "left"}"
            else -> raw
        })
    }

    // --- World Map trips (Teleport.kt) --------------------------------------------------------

    private fun teleport(o: Map<String, String>): List<Step> {
        if (o["mode"] == "map_places") return listOf(
            Step("Open the World Map; for every era tab, every entry of its Expand list: sweep the whole map (corner first, then row by row until it stops moving)",
                note = MacroSteps.optionsIn("mode map_era continent", o)),
            Step("Open the entry again and replay the pans to each label: only a way that shows the label again is stored. Open an island's panel for the places in it; no other place is tapped"),
            Step("Save each map as known_places.yaml lines in the saved lists \"Map: <era> / <entry>\""))
        val t = Teleport.Trip.of(o)
        val place = t.place.ifEmpty { "the place" }
        return listOf(
            Step("From the field: open the World Map and pick the ${t.era.ifEmpty { "era's" }} tab (when the tab doesn't open from the " +
                "continent in view: another continent first (Migleina, then up to two others), then the tab; not when the labels in view are known places of that era)", note = MacroSteps.optionsIn("era", o)),
            Step((t.continent?.let { "Find where the view is by the known labels in it and pan straight to the place (no Expand when the view is already on $it); else Expand → $it and do the same, else follow the fixed path learned for the label (only from the view the continent opens on by itself)" } ?: "Look") + ". Only when that doesn't reach the label, search for $place's label, the nearest parts of the map not seen yet first, never a part twice (drags start below the top bar, off the labels); the search is said in the log and the run outcome (\"searched the World Map\") and its pans are remembered as the fixed path, shortened to the net movement measured from the screenshots (a longer stored path is shortened on its next trip; if the short one misses, the longer one is tried before searching, and it is said in the log)" +
                (t.area?.let { " (inside $it's panel or mini map: that label first)" } ?: "") + "; not there: the map the tab " +
                "shows, then every entry of the Expand list (the continent found is remembered)", note = MacroSteps.optionsIn("continent area place", o)),
            Step("Tap the label" + (if (t.destination.isNotEmpty()) ", pick ${t.destination} in its panel" else "") +
                ", Yes, and wait for the field", note = MacroSteps.optionsIn("destination", o)),
            Step("The label gives no travel dialog (already there, or the party is on a map that counts as the same place): with the map still open, " +
                "travel through another place first (the other labels in view, the farthest from the target first and not the map the party is on, up to ${Teleport.HOP_TRIES}, else a place known on the same era and continent), " +
                "then run the trip again, so it ends at the arrival point. Once per trip; the stop reason and the log say it hopped"),
            Step("A label inside an island's panel is tapped where it is (the panel doesn't pan, so no drag; never on the panel's own X). " +
                "A trip that doesn't arrive closes the panel and the World Map and gets the game back to the field (Back presses if needed)"),
        )
    }

    // --- Phantom Crystal Dimension -------------------------------------------------------------

    /** The way to the Another Dungeon door (DungeonDoor.kt), by the go_to_door option. */
    private fun toDoor(env: MacroSteps.Env, inside: String): Step {
        val o = env.options
        val note = MacroSteps.optionsIn(DungeonDoor.OPTION, o)
        return if (DungeonDoor.enabled(o))
            Step("If not next to the Another Dungeon door or $inside: travel to the Spacetime Rift (\"???\" tab, Illusion World) " +
                "and walk left to the door", env.steps(Teleport.MACRO, DungeonDoor.RIFT.params()).orEmpty(),
                macro = Teleport.MACRO, note = note, label = "macro ${Teleport.MACRO}")
        else Step("Start next to the Another Dungeon door or $inside: the macro doesn't travel there by itself", note = note)
    }

    private fun phantom(env: MacroSteps.Env) = listOf(
        toDoor(env, "inside the Phantom Crystal Dimension"),
        Step("Tap the \"!\" over the Another Dungeon door, the glowing \"???\" tab, Phantom Crystal Dimension (its label shows only with a White Key: without it the run stops there, with no search), Hard (uses the White Key), Move"),
        Step("In every world: walk its fixed route (picked by the world's title, or by its place in the run when the title can't be read) " +
            "to every chest and cat, then the portal; a world with no route, or whose route loses its way, is looked around " +
            "instead, and the run's outcome tells you so"),
        Step("A \"!\" that shows away from its spot tells the route how far the party stands off (logged); one that doesn't show is " +
            "searched with nudges of growing size, starting on the side the last offset points to (with none, the way of the last walk); when only the way out is left, " +
            "only the way out is looked for, and the outcome tells you so"),
        Step("In every world: open every chest, tap the cats for their paw stamps, then take a portal (any \"!\" leading on)"),
        Step("World I has no chests: its king cat and notice board open the paw stamp menu, which is closed (claiming is left to you)"),
        Step("Bonus worlds move on by themselves once emptied. One with a stored route is walked by it and is not counted in the world's number: the stamp world with many cats is known by the banner on the black of the fade into it (\"You got 20 stamps\"), the straw dummy room by what is left of its cut title"),
        Step("A route step \"wall\" holds toward an edge until the party stops against it, which resets the route's offset"),
        Step("Started again inside a world whose title no longer shows, the run uses the world it remembers and counts the chests and cats it already took there as done; with nothing remembered, a `from` part run takes your word for the world"),
        Step("The outcome lists, per world, the rewards taken against what the world holds, also when the run stops inside it: MISSING when fewer, with the missed items named when the banners read make that certain"),
        Step("The last world: its chests, then stop before the character who offers a free Treatise/Codex/Opus, so you choose"),
        Step("The World's Cape: its chests and cat; if that character is there too, stop so you choose, otherwise take the stairs out"),
        Step("If the run stops for any other reason while still inside (e.g. no way on found): close any banner and start again from where the party stands, up to 3 times in 10 minutes; each resume is told in the run's outcome (RESUMED)"),
        Step("Still stuck after the resumes: open the Menu and tap Quit if it has it (the rest of the dimension is lost and the routine goes on); the run says it left only after seeing the screen outside, else it says the party is still inside"),
    )

    // --- Cat Scratchbook ---------------------------------------------------------------------

    private fun catDaily(env: MacroSteps.Env) = listOf(
        Step("Open Diary → Cat Scratchbook and read today's clues"),
        Step("For each cat not found yet:", listOf(
            Step("Travel to the clue's place on the World Map (the spot's era, continent and place where cat_spots has it, else the clue's place)", env.steps(Teleport.MACRO).orEmpty(), macro = Teleport.MACRO, label = "macro ${Teleport.MACRO}"),
            Step("Where the way to the cat's map crosses maps with no area map (cat_spots `approach`), walk its fixed holds, flicks, bubble presses and choices first"),
            Step("Walk to the cat's spot by its stored path, with no area map look before or during the walk (a fixed path where known, else toward the feather on the area map); a spot with no area map but an approach and `sweep_ms` only paces that short range after the approach"),
            Step("If the cat isn't at its spot: pace a few steps each side, growing back and forth, starting on the side it was last found; only when that finds nothing, open the area map once and steer by it (listed as LOOKED AROUND)"),
            Step("Tap the cat's feather bubble and tap its talk along until the book shows (no walk meanwhile); a cat found a few steps from its spot has the party's spot saved for the next route import"),
            Step("Battles met on the way: the battle macro with this macro's Battle options " +
                "(${skills(battle(env.options), "skill_")})", macro = "battle", label = "macro battle"),
        )),
        Step("Back to the book after each cat (a cat that ran away leaves a new clue) until all are found; stop with the cats found and missed"),
    )
}
