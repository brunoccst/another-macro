package anothermacro.logic

import macroforge.MacroLog
import macroforge.logic.FlowRun
import macroforge.logic.GamePlugin

import macroforge.Context
import macroforge.Expr
import macroforge.MacroSteps
import macroforge.Point
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings

/**
 * Another Eden's own macro steps ([GamePlugin]): battles, parties, Another Dungeons, the
 * Phantom Crystal Dimension and the cat scratchbook. Everything that knows the game's screens
 * and systems is reached from here; the generic steps are in [FlowRun].
 */
object AnotherEdenPlugin : GamePlugin {
    override val actions = setOf("fight", "pick_party", "another_dungeon", "phantom_crystal", "cat_daily", "cat_trips", "cat_measured", "find_feather", "read_cat_clues", "teleport", "dungeon_door", "list_items", "calibrate_walk", "buy_keys")

    /** Keep in step with the code: each step here runs these macros (ctx.runBasic / ctx.innerOptions). */
    override val stepUses = mapOf(
        // every fight: the battle macro's step with its skills; the party option: the basic macro pick-party
        "another_dungeon" to listOf("battle", "pick-party"),
        "cat_daily" to listOf("battle"),
        "cat_trips" to listOf("battle"),         // encounters on the way to a cat
        "list_items" to listOf("open-menu", "back-to-field"),
        // the trips (basic macro teleport, Teleport.via) are left out: the caller always gives all
        // of teleport's options (era, place, continent, destination), so none would show
        // (login-ad, run by FieldCheck when the ad offer covers the field, is left out too: nothing to choose there)
    )

    override fun explain(action: String, arg: Any?, env: MacroSteps.Env) = HowItWorks.explain(action, arg, env)

    override fun label(action: String, arg: Any?): String? = when (action) {
        "fight" -> "Fight the battle to its end with the skills from the options"
        "find_feather" -> "Look for the feather bubble and tap it"
        "read_cat_clues" -> "Read today's clues"
        "cat_measured" -> "Log every cat spot this phone has measured, then stop"
        "cat_trips" -> "Travel to every cat spot without hunting, then stop with which trips arrived and which failed"
        "cat_daily" -> "Read the clues, travel to each place and find what they describe, then stop"
        "another_dungeon" -> "Play the Another Dungeon run \"${arg.toString().replace('-', ' ')}\" (its steps are listed above), then stop"
        "phantom_crystal" -> "Play the Phantom Crystal Dimension world by world, then stop"
        "teleport" -> "Travel by the World Map (era, continent, place, destination from the options)"
        "dungeon_door" -> "Go to the Another Dungeon door and open the dungeon's panel (dungeon and options from the macro's options)"
        "pick_party" -> "Open Menu → Party and put party $arg (its number in the list) in front"
        "list_items" -> "Open Items in the menu and save the names and amounts of its lists"
        "calibrate_walk" -> "Walk back and forth on a town street and measure each walk (parts from the options), then stop"
        "buy_keys" -> "Buy this week's green and red keys at the Nopaew Emporium, then stop"
        else -> null
    }

    override fun newRun(): GamePlugin.Run = Steps()

    private class Steps : GamePlugin.Run {
        private var feather: FeatherFinder? = null

        /** The area map left open covers the field and its menu: closed, so the macro finds the field. */
        override fun start(ctx: Context) {
            ctx.refresh()
            // (the map's title mark, with no field menu and no battle: never a tap on another screen)
            val open = runCatching { ctx.find("area_map_title_mark") != null }.getOrDefault(false)
            if (!open || ctx.find("field_menu_button") != null || Battle.inBattle(ctx)) return
            MacroLog.i("the area map is open: closing it")
            ctx.tap(AreaNav.MAP_CLOSE); ctx.wait(1.0)
        }

        override fun run(macro: GamePlugin.Macro, action: String, step: Map<String, Any?>) {
            val ctx = macro.ctx
            when (action) {
                "find_feather" -> findFeather(ctx, macro.vars)
                "read_cat_clues" -> macro.vars["report"] = readCatClues(ctx)
                "cat_daily" -> ctx.stop(CatDaily.run(ctx))
                "cat_trips" -> ctx.stop(CatDaily.tripCheck(ctx))
                "cat_measured" -> ctx.stop(CatSurvey.logSaved(ctx))
                "fight" -> {
                    val prefix = step["fight"]?.toString()?.takeIf { it != "true" } ?: "skill_"
                    val outcome = Battle.fight(ctx) { Battle.Setup.from(ctx.params, prefix) }
                    macro.vars["outcome"] = outcome.name.lowercase()
                    if (outcome == Battle.Outcome.LOST) ctx.stop(Battle.DEFEATED)
                }
                "another_dungeon" -> ctx.stop(AnotherDungeon.run(ctx, step["another_dungeon"].toString()))
                "phantom_crystal" -> ctx.stop(PhantomCrystal.run(ctx))
                "teleport" -> macro.vars["result"] = if (ctx.params["mode"] == "map_places") Teleport.mapPlaces(ctx) else Teleport.go(ctx, Teleport.Trip.of(ctx.params))
                "dungeon_door" -> macro.vars["result"] = DungeonDoor.go(ctx)
                "list_items" -> macro.vars["result"] = ListItems.run(ctx, step["list_items"].toString())
                "calibrate_walk" -> macro.vars["result"] = WalkCalibration.run(ctx)
                "buy_keys" -> macro.vars["result"] = BuyKeys.run(ctx)
                "pick_party" -> {
                    val v = Expr.str(macro.value(step["pick_party"]))
                    val n = Party.number(v) ?: throw IllegalArgumentException("${macro.name}: pick_party: '$v' is not a party number")
                    macro.vars["result"] = Party.choose(ctx, n)
                }
                else -> throw IllegalArgumentException("${macro.name}: unknown action $action")
            }
        }

        private fun findFeather(ctx: Context, vars: MutableMap<String, Any?>) {
            val ff = feather ?: FeatherFinder.load(ctx).also { feather = it }
            vars["tapped"] = false
            val f1 = ctx.refresh()
            val seenMs = System.currentTimeMillis()
            val (score, p1) = ff.find(f1)
            if (score < FeatherFinder.MIN_SCORE) return
            ctx.tapExact(ff.aim(ctx, p1, seenMs).at)
            vars["tapped"] = true
        }

        @Suppress("UNCHECKED_CAST")
        private fun readCatClues(ctx: Context): String {
            val riddles = try {
                val text = ctx.assets.open("templates/cat_scratchbook/riddles.yaml").bufferedReader().use { it.readText() }
                Load(LoadSettings.builder().build()).loadFromString(text) as? Map<String, Map<String, Any?>> ?: emptyMap()
            } catch (e: java.io.IOException) { emptyMap() }
            val lib = ctx.vision.library.templates
            val known = riddles.keys.filter { lib[it]?.available == true && ctx.find(it) != null }
            ctx.stats["known_riddles"] = known.size
            val lines = known.map { n ->
                val r = riddles.getValue(n)
                val where = (r["location"] as? String ?: "location unknown") + ((r["era"] as? String)?.let { " ($it)" } ?: "")
                "$where: ${r["text"] ?: n}"
            }.toMutableList()
            val unknown = (3 - known.size).coerceAtLeast(0)
            ctx.stats["unknown_riddles"] = unknown
            if (unknown > 0) lines += "$unknown clue(s) not recognised yet"
            return lines.joinToString("; ")
        }
    }
}
