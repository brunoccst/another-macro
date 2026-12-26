package anothermacro

import anothermacro.logic.PhantomCrystal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import java.io.File

/** The Phantom Crystal Dimension's fixed world routes (the macro's `worlds:` data), picked by the world's title. */
class PhantomRoutesTest {
    private val repo = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "macros").isDirectory }

    private val routes = listOf(
        PhantomCrystal.WorldRoute("I", listOf("L 700", "portal 0.64 0.56")),
        PhantomCrystal.WorldRoute("II", listOf("chest 0.56 0.34")),
        PhantomCrystal.WorldRoute("World's Cape", listOf("stairs")),
    )

    @Test fun titleWordsPickTheRoute() {
        assertEquals("I", PhantomCrystal.routeFor(routes, "Phantom Crystal Dimension I")?.title)
        assertEquals("II", PhantomCrystal.routeFor(routes, "Phantom Crystal Dimension II")?.title)
        assertEquals("World's Cape", PhantomCrystal.routeFor(routes, "Phantom Crystal Dimension World's Cape")?.title)
        assertEquals("World's Cape", PhantomCrystal.routeFor(routes, "World's Cape")?.title)
    }

    @Test fun noRouteForAnUnknownOrUnreadTitle() {
        assertNull(PhantomCrystal.routeFor(routes, "Phantom Crystal Dimension IV"))
        assertNull(PhantomCrystal.routeFor(routes, "Phantom Crystal Dimension"))
        assertNull(PhantomCrystal.routeFor(routes, ""))
    }

    @Test fun onlyAStopOfItsOwnIsResumed() {
        assertEquals(true, PhantomCrystal.resumable("no way out of world 3 found"))
        assertEquals(true, PhantomCrystal.resumable("World's Cape: no Sensationalist here, but the stairs out weren't found: take them yourself"))
        assertEquals(false, PhantomCrystal.resumable("stop requested"))
        assertEquals(false, PhantomCrystal.resumable("safety stop: the shop or a purchase popup was on screen (no tap made there)"))
        assertEquals(false, PhantomCrystal.resumable("Last World: chests taken; the Sensationalist is left for you (free Treatise/Codex/Opus of your choice, then the way out)"))
        assertEquals(false, PhantomCrystal.resumable("World's Cape: the Sensationalist is here! Chests and cat taken; talk to him"))
        assertEquals(false, PhantomCrystal.resumable("an NPC offers a free Treatise/Codex/Opus: choose it yourself"))
    }

    private val placed = listOf(
        PhantomCrystal.WorldRoute("World I", listOf("R 1450"), world = 1),
        PhantomCrystal.WorldRoute("World II", listOf("chest 0.56 0.34"), world = 2),
    )

    @Test fun anUnreadTitlePicksTheRouteByPlace() {
        assertEquals("World II", PhantomCrystal.routeFor(placed, "", 2)?.title)
        assertNull(PhantomCrystal.routeFor(placed, "", 3))
        // the first world's numeral is often misread
        assertEquals("World I", PhantomCrystal.routeFor(placed, "HARD Phantom Crystal Dimension World!I", 1)?.title)
        // a title whose numeral was lost ("World" alone) also falls back to the place
        assertEquals("World II", PhantomCrystal.routeFor(placed, "HARD Phantom Crystal Dimension World", 2)?.title)
        // a title that was read but matches no route never falls back to the place
        assertNull(PhantomCrystal.routeFor(placed, "Phantom Crystal Dimension Somewhere Else", 2))
    }

    @Test fun aRememberedWorldIsUsedWhileFresh() {
        val k = PhantomCrystal.KnownWorld("World I", at = 1_000L, endSteps = listOf("R 1450"))
        assertEquals("World I", PhantomCrystal.rememberedRoute(placed, k, 1_000L + 60_000L)?.title)
        // too old: the party may have been moved by hand
        assertNull(PhantomCrystal.rememberedRoute(placed, k, 1_000L + PhantomCrystal.KNOWN_WORLD_MAX_AGE_MS + 1))
        // nothing remembered, or a world that has no route any more
        assertNull(PhantomCrystal.rememberedRoute(placed, null, 5_000L))
        assertNull(PhantomCrystal.rememberedRoute(placed, k.copy(title = "World IX"), 5_000L))
        // a clock that went back is not trusted
        assertNull(PhantomCrystal.rememberedRoute(placed, k, 500L))
    }

    @Test fun aNewWorldReplacesTheRememberedOne() {
        // its title was read during the fade: that world is remembered, with nothing taken in it
        val k = PhantomCrystal.knownAfter(placed, "", "HARD Phantom Crystal Dimension World II", 5_000L)
        assertEquals("World II", k?.title)
        assertEquals(emptySet<Int>(), k?.taken)
        // not read: nothing is remembered (never the world left behind)
        assertNull(PhantomCrystal.knownAfter(placed, "", "", 5_000L))
        assertNull(PhantomCrystal.knownAfter(placed, "", "HARD Phantom Crystal Dimension World", 5_000L))
    }

    @Test fun theMacroFileRoutesParse() {
        @Suppress("UNCHECKED_CAST")
        val file = Load(LoadSettings.builder().build()).loadFromString(File(FullMacros.root, "macros/dungeon/phantom-crystal.yaml").readText()) as Map<String, Any?>
        for (w in PhantomCrystal.routes(file)) for (s in w.steps)
            assert(s.split(Regex("\\s+"))[0].lowercase() in PhantomCrystal.STEP_WORDS) { "${w.title}: unknown step '$s'" }
        assertEquals(2, PhantomCrystal.routes(mapOf("worlds" to listOf(mapOf("title" to "I", "route" to listOf("R 500")), mapOf("title" to "II")))).size)
    }

    @Test fun nudgesStartOnTheSideTheOffsetPointsTo() {
        val right = PhantomCrystal.nudgePlan(0.06)
        val left = PhantomCrystal.nudgePlan(-0.06)
        assertEquals(1.0, right.first().dir, 0.0)
        assertEquals(-1.0, left.first().dir, 0.0)
        // no offset worth correcting: the way of the last walk
        assertEquals(-1.0, PhantomCrystal.nudgePlan(0.0, -1.0).first().dir, 0.0)
        assertEquals(-1.0, PhantomCrystal.nudgePlan(0.01, -1.0).first().dir, 0.0)
        assertEquals(1.0, PhantomCrystal.nudgePlan(0.06, -1.0).first().dir, 0.0)
    }

    @Test fun nudgesGrowAndComeBack() {
        val plan = PhantomCrystal.nudgePlan(-0.06)
        assertEquals(listOf(300L, 300, 300, 300, 600, 600, 600, 600, 900, 900, 900, 900), plan.map { it.ms })
        // every size goes out, back, to the other side and back: the party ends where it began
        assertEquals(0.0, plan.sumOf { it.dir * it.ms }, 0.0)
        // only the outward holds are looked at
        assertEquals(listOf(true, false, true, false), plan.take(4).map { it.look })
        // the second look of a size is on the other side
        assertEquals(1.0, plan[2].dir * -plan[0].dir, 0.0)
    }

    @Test fun offsetSignTellsWhichWayToWalk() {
        // a "!" seen right of its spot: the party is short of it, walk right (+)
        assert(PhantomCrystal.offsetOf(0.38, 0.32) > 0)
        // the 2026-11-28 cape cat: seen at 0.26 where 0.32 was expected: walk left (-)
        assert(PhantomCrystal.offsetOf(0.26, 0.32) < 0)
        assertEquals(0.0, PhantomCrystal.offsetOf(0.5, 0.5), 0.0)
    }

    @Test fun aCatNeverMovesTheRouteOffset() {
        // 2026-12-14: a walking cat's "!" at 0.33 for a spot at 0.48 moved the portal spot off screen
        assert(!PhantomCrystal.setsOffset("cat"))
        assert(PhantomCrystal.setsOffset("chest") && PhantomCrystal.setsOffset("portal") && PhantomCrystal.setsOffset("stairs"))
    }

    @Test fun aNudgeMeasuresHowFarAHoldMovesA() {
        // walking right moves a "!" left on screen
        assertEquals(0.0002, PhantomCrystal.shiftPerMs(0.60, 0.54, 1.0, 300)!!, 1e-9)
        assertEquals(0.0002, PhantomCrystal.shiftPerMs(0.54, 0.60, -1.0, 300)!!, 1e-9)
        // the wrong way, or a different "!": no measure
        assertNull(PhantomCrystal.shiftPerMs(0.54, 0.60, 1.0, 300))
        assertNull(PhantomCrystal.shiftPerMs(0.9, 0.2, 1.0, 300))
    }

    @Test fun theCorrectionFollowsTheOffsetAndIsCapped() {
        assertEquals(300.0, PhantomCrystal.correctionMs(0.06, 0.0002), 1e-9)
        assertEquals(-300.0, PhantomCrystal.correctionMs(-0.06, 0.0002), 1e-9)
        assertEquals(0.0, PhantomCrystal.correctionMs(0.01, 0.0002), 0.0)
        assertEquals(600.0, PhantomCrystal.correctionMs(0.5, 0.0002), 1e-9)
    }

    @Test fun aResumeKeepsTheWorldNameWhenNoFadeHappened() {
        val r = PhantomCrystal.resumeState("Phantom Crystal Dimension World II", "", 2, false)
        assertEquals("Phantom Crystal Dimension World II", r.title)
        assertEquals(2, r.world)
    }

    @Test fun aFadeBeforeTheResumeMeansTheNextWorld() {
        val r = PhantomCrystal.resumeState("Phantom Crystal Dimension World II", "Phantom Crystal Dimension World III", 2, true)
        assertEquals("Phantom Crystal Dimension World III", r.title)
        assertEquals(3, r.world)
        // the next title wasn't read: it is looked around (title empty), not given the old name
        assertEquals("", PhantomCrystal.resumeState("World II", "", 2, true).title)
    }

    @Test fun aBannerOnTheBlackOfAFadeIsRecognised() {
        assertEquals(PhantomCrystal.Banner.STAMP, PhantomCrystal.bannerIn("you got 20 stamps"))
        assertEquals(PhantomCrystal.Banner.ITEM, PhantomCrystal.bannerIn("obtained medium class scroll x5"))
        assertNull(PhantomCrystal.bannerIn("phantom crystal dimension world i"))
    }

    private val bonus = PhantomCrystal.WorldRoute("Nuaru Uplands", listOf("R 1450", "cat 0.66 0.22", "wall L", "moves_on"), arrival = listOf("20 stamps"), bonus = true)

    @Test fun aBonusWorldIsPickedByItsArrivalBanner() {
        val all = placed + bonus
        assertEquals("Nuaru Uplands", PhantomCrystal.routeByArrival(all, "You got 20 stamps. Stamps collected: 738")?.title)
        assertNull(PhantomCrystal.routeByArrival(all, "obtained medium class scroll x5"))
        assertNull(PhantomCrystal.routeByArrival(all, ""))
        assertNull(PhantomCrystal.routeByArrival(placed, "you got 20 stamps"))
    }

    @Test fun aCutTitleNeverPicksTheWrongRoute() {
        // the stamp world's title reads cut, and at place 2 it must not fall back to World II
        assertNull(PhantomCrystal.routeFor(placed + bonus, "HARD Phantom Crystal Dimens", 2))
    }

    @Test fun aBonusWorldIsNotCountedInTheWorldNumber() {
        assertEquals(2, PhantomCrystal.resumeState("", "World III", 2, true, bonus = true).world)
        assertEquals(3, PhantomCrystal.resumeState("", "World III", 2, true).world)
    }

    @Test fun aCutTitlePicksItsBonusWorldOnlyWhenReadExactly() {
        val dummies = PhantomCrystal.WorldRoute("Ratle shop", listOf("moves_on"), bonus = true, cutTitle = "a")
        val all = placed + dummies
        assertEquals("Ratle shop", PhantomCrystal.routeFor(all, "Ks HARD Phantom Crystal Dimension A", 2)?.title)
        assertNull(PhantomCrystal.routeFor(all, "Phantom Crystal Dimension Somewhere Else", 2))
        assertEquals("World II", PhantomCrystal.routeFor(all, "", 2)?.title)
    }

    @Test fun quitIsTappedOnItsOwnWordOfAJoinedLine() {
        val box = macroforge.Region(0.5, 0.85, 0.2, 0.05)
        assertEquals(0.54, PhantomCrystal.quitSpot("Quit Other", box)!!.x, 0.001)
        assertEquals(0.60, PhantomCrystal.quitSpot("Quit", box)!!.x, 0.001)
        assertNull(PhantomCrystal.quitSpot("Quite", box))
    }

    @Test fun theStoredBonusAndWorldTwoRoutesParse() {
        @Suppress("UNCHECKED_CAST")
        val file = Load(LoadSettings.builder().build()).loadFromString(File(FullMacros.root, "macros/dungeon/phantom-crystal.yaml").readText()) as Map<String, Any?>
        val all = PhantomCrystal.routes(file)
        val nuaru = all.first { it.bonus }
        assertEquals(listOf("20 stamps"), nuaru.arrival)
        assertEquals(3, nuaru.steps.count { it.startsWith("cat") })
        assertEquals("Nuaru Uplands", PhantomCrystal.routeByArrival(all, "you got 20 stamps")?.title)
        assertEquals(3, all.first { it.title == "World II" }.steps.count { it.startsWith("chest") })
        assertEquals(1, all.first { it.title == "World II" }.steps.count { it.startsWith("cat") })
        // the wiki lists one cat in World II, III, IV and the Cape, none elsewhere
        for (t in listOf("World III", "World IV", "World's Cape")) assertEquals(t, 1, all.first { it.title == t }.steps.count { it.startsWith("cat") })
        for (t in listOf("World I", "World V")) assertEquals(t, 0, all.first { it.title == t }.steps.count { it.startsWith("cat") })
    }

    @Test fun theStoredRoutesAreTakenByTheTitlesAsRead() {
        @Suppress("UNCHECKED_CAST")
        val file = Load(LoadSettings.builder().build()).loadFromString(File(FullMacros.root, "macros/dungeon/phantom-crystal.yaml").readText()) as Map<String, Any?>
        val all = PhantomCrystal.routes(file)
        assertEquals("World IV", PhantomCrystal.routeFor(all, "HARD Phantom Crystal Dimension World IV A")?.title)
        assertEquals("World V", PhantomCrystal.routeFor(all, "HARD Phantom Crystal Dimension World V AS")?.title)
        assertEquals("World I", PhantomCrystal.routeFor(all, "HARD Phantom Crystal Dimension World I")?.title)
    }

    @Test fun theItemsOfAWorldAreToldAgainstItsStoredCount() {
        val two = PhantomCrystal.WorldRoute("World II", listOf("R 350", "cat 0.67 0.37", "chest 0.54 0.36", "chest 0.5 0.36", "chest 0.56 0.36", "portal 0.44 0.37"))
        assertEquals("world 2 3/3", PhantomCrystal.worldItemsNote("world 2", 3, two))
        assertEquals("world 2 2/3 MISSING 1", PhantomCrystal.worldItemsNote("world 2", 2, two))
        // the route has a cat: a world that gave no stamp says so
        assertEquals("world 2 3/3 NO CAT STAMP", PhantomCrystal.worldItemsNote("world 2", 3, two, stamped = false))
        // a bonus world's cats each give an item
        assertEquals("Nuaru Uplands 1/1", PhantomCrystal.worldItemsNote("Nuaru Uplands", 1, bonus))
        assertEquals("world 4 3 (world not identified: count unknown)", PhantomCrystal.worldItemsNote("world 4", 3, null))
    }

    @Test fun aMissedRewardIsNamedOnlyWhenTheBannersMakeItCertain() {
        val items = listOf("Git", "High Class Scroll", "Murmur Script|Prayer Script")
        val reward = PhantomCrystal.WorldReward("World IV", items, 3)
        val git = "100 000 git obtained"
        val scroll = "obtained high class scroll x5"
        assertEquals("world 4 2/3 MISSING 1 (Murmur Script or Prayer Script)",
            PhantomCrystal.worldItemsNote("world 4", 2, null, reward = reward, loot = listOf(git, scroll)))
        // a banner that read badly, or a chest without one: the count only
        assertEquals("world 4 2/3 MISSING 1",
            PhantomCrystal.worldItemsNote("world 4", 2, null, reward = reward, loot = listOf(git, "obtained h gh c ass")))
        assertEquals(null, PhantomCrystal.missingNames(items, listOf(git), 2))
        // a world with no route still has its count
        val last = PhantomCrystal.WorldReward("Last World", listOf("Git", "Chant Script"), 2)
        assertEquals(last, PhantomCrystal.rewardFor(listOf(reward, last), null, "", last = true))
        assertEquals(reward, PhantomCrystal.rewardFor(listOf(reward, last), null, "Phantom Crystal Dimension World IV"))
        assertEquals(null, PhantomCrystal.rewardFor(listOf(reward, last), null, "Phantom Crystal Dimension World I"))
    }
}
