package anothermacro

import anothermacro.logic.ScrollMeter
import anothermacro.logic.WalkCalibration
import macroforge.Point
import macroforge.logic.ViewShift
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** The scroll meter on synthetic frames, and the parts of the walk calibration that need no phone. */
class WalkCalibrationTest {
    private val w = 480
    private val h = 216
    /** A textured ground, wider than the screen; a frame is the part of it the camera at [camera] sees. */
    private val world = java.util.Random(7).let { r -> FloatArray((w * 4) * h) { r.nextInt(256).toFloat() } }

    private fun frame(camera: Int): ViewShift.Gray {
        val px = FloatArray(w * h)
        for (y in 0 until h) System.arraycopy(world, y * w * 4 + camera, px, y * w, w)
        return ViewShift.Gray(w, h, px)
    }

    private fun blank() = ViewShift.Gray(w, h, FloatArray(w * h) { 10f })

    /** A stand-in for phase correlation: the whole-pixel horizontal shift that matches best; none when nothing matches. */
    private val engine = ViewShift.Engine { a, b ->
        var best = 0
        var bestDiff = Double.MAX_VALUE
        for (s in -a.w / 4..a.w / 4) {
            var sum = 0.0
            var n = 0
            for (y in 0 until a.h step 7) for (x in 0 until a.w step 3) {
                if (x + s !in 0 until b.w) continue
                sum += abs(a.px[y * a.w + x] - b.px[y * b.w + x + s]); n++
            }
            if (sum / n < bestDiff) { bestDiff = sum / n; best = s }
        }
        val flat = a.px.all { it == a.px[0] }
        ViewShift.Hit(best.toDouble(), 0.0, if (!flat && bestDiff < 1.0) 0.9 else 0.01)
    }

    @Test fun walkingRightScrollsPositiveInScreenWidths() {
        val meter = ScrollMeter(engine)
        for (camera in 0..10) meter.add(frame(camera * 24))
        assertEquals(10 * 24.0 / w, meter.value()!!, 1e-9)
        assertEquals(1.0, meter.confidence, 1e-9)
        assertEquals(24.0 / w, meter.lastStep, 1e-9)
    }

    @Test fun walkingLeftScrollsNegativeAndAStillViewNothing() {
        val meter = ScrollMeter(engine)
        for (camera in listOf(500, 470, 440, 440, 440)) meter.add(frame(camera))
        assertEquals(-60.0 / w, meter.value()!!, 1e-9)
    }

    @Test fun noClearShiftGivesNoReading() {
        val meter = ScrollMeter(engine)
        assertNull(meter.value())
        repeat(5) { meter.add(blank()) }
        assertNull(meter.value())
        assertEquals(0.0, meter.confidence, 1e-9)
    }

    @Test fun oneUnclearPairAmongManyIsFilledWithTheStepBefore() {
        val meter = ScrollMeter(object : ViewShift.Engine {
            var calls = 0
            // two windows a pair: the sixth pair gives nothing
            override fun correlate(a: ViewShift.Gray, b: ViewShift.Gray) =
                if (calls++ / 2 == 5) null else ViewShift.Hit(-12.0, 0.0, 0.9)
        })
        repeat(11) { meter.add(blank()) }
        assertEquals(10 * 12.0 / w, meter.value()!!, 1e-9)
        assertEquals(0.9, meter.confidence, 1e-9)
    }

    @Test fun theFormulaUsesTheRealHeldTimeAndThePlannedSlide() {
        assertEquals(0.0292 * 2.3 - 0.0050 * 2.0 - 0.0023, WalkCalibration.walked(2300, 2000), 1e-9)
        // lifting early on a long planned slide walks less; a longer swipe loses less
        assertTrue(WalkCalibration.walked(1000, 4000) < WalkCalibration.walked(1000, 1000))
        assertTrue(WalkCalibration.walked(2000, 2000, 0.2) > WalkCalibration.walked(2000, 2000, 0.1))
        assertEquals(0.0, WalkCalibration.walked(50, 2000), 1e-9)
    }

    @Test fun theAskedTimeGivesTheDistanceBack() {
        val ask = WalkCalibration.askMs(0.05, 300, 1.04)
        assertEquals(0.05, WalkCalibration.walked(ask + 300, ask) * 1.04, 1e-4)
        assertEquals(100L, WalkCalibration.askMs(0.001, 300, 1.0))
    }

    private fun sample(dir: Int, scroll: Double?, moved: Double, raw: Double = 0.0) =
        WalkCalibration.Sample("hold", dir, 1000, 1200, scroll, 0.5, 0.5 + dir * moved, raw)

    @Test fun theScaleComesFromTheLongEnoughWalks() {
        val samples = listOf(sample(1, 0.5, 0.05), sample(-1, -0.3, 0.03), sample(1, 0.33, 0.03), sample(1, 0.9, 0.001), sample(1, null, 0.05))
        assertEquals(10.0, WalkCalibration.screensPerMap(samples)!!, 1e-6)
        assertNull(WalkCalibration.screensPerMap(listOf(sample(1, 0.9, 0.001))))
    }

    @Test fun theTownScaleIgnoresShortStopsAndNeedsThreeWalks() {
        val good = listOf(sample(1, null, 0.052, 0.05), sample(-1, null, 0.031, 0.03), sample(1, null, 0.0416, 0.04))
        assertEquals(1.0, WalkCalibration.townScale(good.take(2)), 1e-9)
        assertEquals(1.04, WalkCalibration.townScale(good + sample(1, null, 0.02, 0.05)), 1e-6)
    }

    @Test fun theMarkerNearestThePredictedSpotWins() {
        // a fixed icon near the start must not beat the party where it was predicted
        val marks = listOf(Point(0.548, 0.32), Point(0.47, 0.32))
        assertEquals(0.47, WalkCalibration.pick(marks, 0.465)!!.x, 1e-9)
        assertNull(WalkCalibration.pick(emptyList(), 0.5))
    }

    @Test fun thePartyIsTheMarkerThatMovedWithTheWalk() {
        val before = listOf(Point(0.584, 0.564), Point(0.449, 0.322))
        val after = listOf(Point(0.5845, 0.564), Point(0.465, 0.323))
        assertEquals(0.465, WalkCalibration.walker(before, after, 1)!!.x, 1e-9)
        assertNull(WalkCalibration.walker(before, after, -1))
        assertNull(WalkCalibration.walker(before, before, 1))
        assertEquals(listOf(after[0]), WalkCalibration.icons(before, after))
        // an icon nearer the prediction than the party loses, unless nothing else is close
        val marks = listOf(Point(0.548, 0.32), Point(0.56, 0.32))
        assertEquals(0.56, WalkCalibration.pick(marks, 0.55, listOf(marks[0]))!!.x, 1e-9)
        assertEquals(0.548, WalkCalibration.pick(marks.take(1), 0.55, listOf(marks[0]))!!.x, 1e-9)
    }

    @Test fun aWalkThatEndsAtTheStreetsEndIsAtTheWall() {
        assertTrue(WalkCalibration.atWall(0.3825, 0.381, 0.651, -1))
        assertFalse(WalkCalibration.atWall(0.3825, 0.381, 0.651, 1))
        assertTrue(WalkCalibration.atWall(0.648, 0.381, 0.651, 1))
        assertFalse(WalkCalibration.atWall(0.5, 0.381, 0.651, 1))
    }

    /** A walk recorded on the phone: its track ("ms:screens" scrolled), times and what the area map showed. */
    private class Recorded(
        val name: String, val dir: Int, val held: Long, val slide: Long, val before: Double, val predicted: Double, val after: Double,
        track: String,
    ) {
        val track = track.trim().split(' ').map { it.substringBefore(':').toLong() to it.substringAfter(':').toDouble() }
    }

    private fun check(r: Recorded, paused: Boolean) {
        val still = WalkCalibration.pauses(r.track, r.dir, r.held)
        assertEquals("${r.name}: $still", paused, still.isNotEmpty())
        assertFalse(r.name, WalkCalibration.unsure(r.track, r.held, 1.0))
        val scale = (r.predicted - r.before) * r.dir / WalkCalibration.walked(r.held, r.slide)
        val end = WalkCalibration.corrected(r.before, r.predicted, r.dir, still, r.slide, scale)
        assertEquals("${r.name}: $still", r.after, end, 0.005)
    }

    @Test fun recordedShortStopsAreNoticedAndTheirEndCorrected() {
        for (r in SHORT_STOPS) check(r, true)
    }

    @Test fun recordedNormalWalksAreNotTakenAsPaused() {
        for (r in NORMAL_WALKS) check(r, false)
    }

    @Test fun framesTooFarApartOrUnclearSayNothing() {
        val track = listOf(0L to 0.0, 100L to 0.0, 200L to 0.1, 900L to 0.5)
        assertTrue(WalkCalibration.unsure(track, 900, 1.0))
        assertTrue(WalkCalibration.unsure(listOf(0L to 0.0, 100L to 0.1, 200L to 0.2), 1000, 1.0))
        assertTrue(WalkCalibration.unsure(listOf(0L to 0.0, 100L to 0.1, 200L to 0.2), 200, 0.1))
        assertFalse(WalkCalibration.unsure(listOf(0L to 0.0, 100L to 0.1, 200L to 0.2), 200, 1.0))
    }

    @Test fun theCorrectionNeverGoesBehindTheStart() {
        val all = listOf(WalkCalibration.Still(0, 5000))
        assertEquals(0.5, WalkCalibration.corrected(0.5, 0.53, 1, all, 1000, 1.0), 1e-9)
        assertEquals(0.5, WalkCalibration.corrected(0.5, 0.47, -1, all, 1000, 1.0), 1e-9)
        assertEquals(0.53, WalkCalibration.corrected(0.5, 0.53, 1, emptyList(), 1000, 1.0), 1e-9)
    }

    @Test fun aTimedWalkStartsJustBeforeTheNextPause() {
        assertEquals(157_800L, WalkCalibration.nextStart(100_000, 101_000))
        assertEquals(217_800L, WalkCalibration.nextStart(100_000, 158_000))
    }

    @Test fun theScoreSetsShortStopsApart() {
        val goals = listOf(
            WalkCalibration.Goal(0.001, false, false, 0.001),
            WalkCalibration.Goal(0.004, false, true, 0.004),
            WalkCalibration.Goal(0.002, true, true, 0.003),
            WalkCalibration.Goal(0.030, true, false, 0.030, unsure = true),
        )
        val line = WalkCalibration.score(goals)
        assertTrue(line, line.startsWith("normal walks 1/2 within 0.003"))
        assertTrue(line, "2/2 within 0.005" in line)
        assertTrue(line, "short stops 2 (gate at least 15), 1 noticed" in line)
        assertTrue(line, "1 false alarms (gate at most 5 in 100), 1 unsure" in line)
    }

    @Test fun goalsFitTheRangeAndRepeatForTheSameSeed() {
        val goals = WalkCalibration.goals(100, 0.1)
        assertEquals(100, goals.size)
        assertTrue(goals.all { it in 0.01..0.12 })
        assertEquals(goals, WalkCalibration.goals(100, 0.1))
        assertTrue(WalkCalibration.goals(20, 0.03).all { it <= 0.054 + 1e-9 })
    }

    @Test fun thePartyBacksUpOnlyAsFarAsTheNextWalkNeeds() {
        assertEquals(0.0, WalkCalibration.backUp(0.5, 0.4, 0.6, 1, 0.08)!!, 1e-9)
        assertEquals(0.05, WalkCalibration.backUp(0.57, 0.4, 0.6, 1, 0.08)!!, 1e-9)
        assertEquals(0.05, WalkCalibration.backUp(0.43, 0.4, 0.6, -1, 0.08)!!, 1e-9)
        assertNull(WalkCalibration.backUp(0.5, 0.4, 0.6, 1, 0.25))
    }

    private val SHORT_STOPS get() = listOf(
        Recorded("end of the walk", -1, 4919, 4839, 0.519179, 0.403936, 0.445223,
            "0:0.000 6:-0.000 90:-0.001 166:-0.001 206:-0.002 267:-0.002 324:-0.003 376:-0.004 446:-0.006 509:-0.013 581:-0.020 638:-0.029 695:-0.040 771:-0.057 839:-0.071 922:-0.095 1001:-0.122 1069:-0.143 1127:-0.176 1188:-0.200 1247:-0.227 1305:-0.257 1382:-0.305 1423:-0.322 1465:-0.341 1521:-0.399 1573:-0.419 1624:-0.460 1692:-0.504 1785:-0.569 1835:-0.633 1918:-0.694 2019:-0.758 2102:-0.773 2171:-0.808 2241:-0.855 2296:-0.886 2378:-0.888 2451:-0.891 2498:-0.906 2579:-0.939 2651:-0.939 2736:-0.981 2796:-1.023 2868:-1.080 2924:-1.098 2987:-1.149 3050:-1.181 3151:-1.244 3219:-1.276 3286:-1.309 3356:-1.362 3427:-1.397 3484:-1.429 3564:-1.430 3629:-1.430 3698:-1.431 3759:-1.432 3808:-1.432 3880:-1.433 3948:-1.433 4016:-1.434 4079:-1.434 4173:-1.435 4240:-1.435 4327:-1.436 4421:-1.436 4462:-1.437 4521:-1.437 4579:-1.438 4622:-1.438 4673:-1.439 4723:-1.439 4775:-1.440 4830:-1.440 4888:-1.441 4979:-1.441 5039:-1.442 5099:-1.442 5159:-1.443"),
        Recorded("never moved", -1, 1044, 987, 0.537664, 0.514889, 0.535069,
            "0:0.000 5:-0.001 96:-0.001 152:-0.002 216:-0.002 288:-0.005 352:-0.008 407:-0.013 482:-0.013 541:-0.014 597:-0.014 658:-0.015 779:-0.015 866:-0.016 945:-0.016 1012:-0.017 1104:-0.017 1164:-0.018 1224:-0.018 1284:-0.019"),
        Recorded("never moved to the right", 1, 1231, 1193, 0.418991, 0.446123, 0.418885,
            "0:0.000 21:-0.001 91:-0.001 170:-0.002 250:-0.002 298:-0.003 337:-0.003 382:-0.004 433:-0.004 497:-0.005 525:-0.005 566:-0.006 609:-0.006 683:-0.007 730:-0.007 769:-0.008 817:-0.008 866:-0.009 915:-0.009 962:-0.010 995:-0.010 1050:-0.011 1097:-0.011 1146:-0.012 1199:-0.013 1291:-0.013 1351:-0.014 1411:-0.014 1471:-0.015"),
        Recorded("late start", -1, 2249, 2181, 0.447586, 0.396176, 0.412322,
            "0:0.000 14:-0.001 122:-0.001 178:-0.002 236:-0.002 295:-0.003 343:-0.003 394:-0.004 467:-0.004 533:-0.005 584:-0.005 641:-0.006 693:-0.006 762:-0.007 837:-0.007 899:-0.008 956:-0.008 1020:-0.009 1061:-0.009 1122:-0.010 1176:-0.010 1249:-0.036 1306:-0.073 1365:-0.115 1426:-0.137 1480:-0.203 1555:-0.247 1611:-0.270 1662:-0.319 1707:-0.344 1753:-0.370 1801:-0.422 1851:-0.476 1917:-0.505 1972:-0.528 2045:-0.554 2104:-0.583 2154:-0.645 2244:-0.718 2309:-0.739 2369:-0.783 2429:-0.798 2489:-0.802 2549:-0.802"),
        Recorded("middle", -1, 5185, 5150, 0.558312, 0.441884, 0.485989,
            "0:0.000 14:-0.001 77:-0.001 121:-0.001 169:-0.002 221:-0.002 259:-0.003 305:-0.004 353:-0.005 401:-0.008 443:-0.010 493:-0.016 570:-0.024 613:-0.035 668:-0.041 720:-0.054 775:-0.061 820:-0.069 873:-0.085 908:-0.086 939:-0.104 994:-0.124 1038:-0.136 1094:-0.150 1127:-0.163 1169:-0.176 1209:-0.191 1240:-0.206 1332:-0.239 1411:-0.295 1471:-0.316 1533:-0.358 1595:-0.403 1650:-0.428 1683:-0.429 1737:-0.454 1785:-0.483 1840:-0.517 1887:-0.556 1940:-0.635 1998:-0.671 2057:-0.702 2098:-0.702 2152:-0.703 2195:-0.703 2256:-0.704 2307:-0.704 2356:-0.705 2392:-0.705 2445:-0.706 2493:-0.706 2528:-0.707 2573:-0.708 2624:-0.708 2682:-0.709 2750:-0.709 2793:-0.710 2838:-0.710 2878:-0.711 2926:-0.711 2981:-0.712 3030:-0.712 3077:-0.713 3123:-0.713 3180:-0.714 3227:-0.714 3272:-0.715 3330:-0.715 3374:-0.716 3432:-0.716 3479:-0.717 3522:-0.717 3567:-0.718 3646:-0.718 3686:-0.719 3725:-0.720 3772:-0.720 3811:-0.721 3859:-0.788 3910:-0.828 3967:-0.836 4030:-0.908 4075:-0.944 4111:-0.945 4186:-0.992 4256:-1.040 4323:-1.087 4363:-1.109 4413:-1.150 4453:-1.169 4479:-1.187 4515:-1.188 4546:-1.245 4620:-1.277 4668:-1.310 4704:-1.344 4742:-1.381 4821:-1.418 4889:-1.445 4976:-1.449 5041:-1.496 5097:-1.518 5169:-1.560 5245:-1.664 5305:-1.706 5365:-1.721 5425:-1.723"),
        Recorded("middle of a long hold", -1, 5512, 4975, 0.553936, 0.426279, 0.480474,
            "0:0.000 13:-0.001 142:-0.001 244:-0.001 298:-0.002 357:-0.004 441:-0.009 525:-0.018 616:-0.030 691:-0.038 768:-0.046 858:-0.065 964:-0.088 1060:-0.113 1152:-0.128 1210:-0.144 1277:-0.183 1334:-0.225 1421:-0.246 1472:-0.267 1536:-0.289 1634:-0.343 1735:-0.402 1801:-0.435 1880:-0.498 1964:-0.532 2019:-0.568 2068:-0.606 2181:-0.690 2258:-0.774 2335:-0.832 2412:-0.841 2487:-0.878 2551:-0.909 2611:-0.941 2668:-0.941 2737:-0.942 2783:-0.942 2837:-0.943 2883:-0.943 2970:-0.944 3029:-0.944 3105:-0.945 3156:-0.945 3192:-0.946 3264:-0.946 3327:-0.947 3382:-0.947 3430:-0.948 3496:-0.948 3542:-0.949 3609:-0.949 3691:-0.950 3767:-0.951 3824:-0.951 3866:-0.952 3930:-0.952 3998:-0.953 4041:-0.953 4091:-0.954 4143:-0.954 4199:-0.955 4247:-0.955 4285:-0.956 4330:-0.956 4397:-0.957 4431:-0.957 4471:-0.958 4518:-0.958 4575:-1.016 4608:-1.074 4682:-1.135 4710:-1.161 4743:-1.161 4771:-1.187 4804:-1.213 4835:-1.240 4874:-1.270 4926:-1.292 4966:-1.317 5009:-1.341 5074:-1.385 5118:-1.429 5195:-1.472 5261:-1.493 5328:-1.539 5388:-1.584 5439:-1.626 5512:-1.648 5572:-1.731 5632:-1.761 5692:-1.774 5752:-1.778 5812:-1.779"),
        Recorded("start, to the right", 1, 4789, 4300, 0.436786, 0.547161, 0.527189,
            "0:0.000 9:-0.001 131:-0.001 199:-0.002 272:-0.002 318:-0.003 401:-0.003 460:-0.004 546:-0.004 645:-0.005 713:-0.005 802:-0.006 870:-0.006 943:-0.007 1018:-0.007 1089:-0.008 1187:-0.008 1226:-0.009 1290:-0.009 1403:-0.010 1467:-0.010 1548:-0.000 1613:0.009 1714:0.046 1775:0.061 1828:0.077 1885:0.116 1944:0.136 2024:0.183 2143:0.266 2203:0.296 2269:0.361 2363:0.428 2429:0.459 2488:0.491 2555:0.562 2653:0.599 2715:0.635 2789:0.701 2872:0.761 3003:0.816 3086:0.871 3180:0.897 3269:0.956 3349:1.024 3438:1.114 3550:1.175 3639:1.207 3715:1.268 3802:1.322 3889:1.349 3988:1.436 4107:1.524 4233:1.578 4356:1.656 4475:1.711 4549:1.737 4613:1.794 4690:1.793 4752:1.829 4849:1.828 4909:1.882 4969:1.895 5029:1.896"),
        Recorded("very late start", 1, 3426, 3058, 0.444419, 0.522345, 0.47582,
            "0:0.000 8:-0.000 127:-0.001 190:-0.002 251:-0.002 313:-0.001 385:-0.000 468:-0.001 580:-0.001 650:-0.002 725:-0.002 787:-0.003 830:-0.003 876:-0.004 919:-0.004 1017:-0.005 1062:-0.005 1138:-0.006 1198:-0.006 1255:-0.007 1324:-0.007 1382:-0.008 1446:-0.009 1526:-0.009 1597:-0.010 1661:-0.010 1708:-0.011 1781:-0.011 1848:-0.012 1933:-0.012 2011:-0.013 2094:-0.013 2155:-0.014 2207:-0.014 2260:-0.015 2341:-0.015 2411:-0.016 2479:-0.014 2536:-0.011 2592:0.010 2658:0.039 2733:0.109 2797:0.148 2884:0.191 2944:0.236 3045:0.280 3109:0.316 3161:0.381 3230:0.416 3314:0.497 3403:0.537 3486:0.578 3546:0.620 3606:0.638 3666:0.639"),
    )

    private val NORMAL_WALKS get() = listOf(
        Recorded("short walk", 1, 1566, 1500, 0.433592, 0.469519, 0.469384,
            "0:0.000 3:-0.001 67:-0.001 149:-0.001 213:-0.002 275:-0.001 361:0.003 401:0.010 454:0.016 503:0.030 560:0.049 608:0.061 668:0.089 719:0.123 769:0.143 826:0.187 888:0.234 954:0.284 1012:0.311 1070:0.366 1126:0.420 1179:0.444 1229:0.491 1290:0.577 1339:0.621 1401:0.665 1468:0.707 1530:0.753 1626:0.767 1686:0.821 1746:0.840 1806:0.847 1866:0.847"),
        Recorded("walk right", 1, 2392, 2349, 0.40312, 0.457971, 0.457517,
            "0:0.000 3:-0.001 60:-0.001 93:-0.002 124:-0.002 158:-0.003 189:-0.003 242:-0.004 284:-0.004 324:-0.004 360:-0.003 394:-0.001 423:0.003 464:0.006 493:0.010 532:0.019 567:0.031 606:0.037 649:0.044 735:0.080 787:0.117 842:0.144 896:0.159 938:0.175 982:0.213 1029:0.255 1066:0.295 1114:0.314 1148:0.333 1179:0.370 1214:0.388 1262:0.426 1303:0.463 1355:0.499 1402:0.536 1446:0.572 1496:0.625 1564:0.642 1635:0.705 1681:0.726 1740:0.738 1788:0.772 1825:0.787 1862:0.801 1910:0.830 1942:0.846 1988:0.847 2025:0.862 2057:0.893 2095:0.923 2157:0.950 2196:0.977 2251:1.003 2295:1.029 2346:1.031 2452:1.031 2512:1.071 2572:1.091 2632:1.092"),
        Recorded("walk left", -1, 1485, 1436, 0.457517, 0.424488, 0.424514,
            "0:0.000 10:-0.001 72:-0.001 116:-0.002 176:-0.002 223:-0.003 256:-0.003 313:-0.006 363:-0.008 402:-0.012 439:-0.022 486:-0.037 558:-0.058 604:-0.085 659:-0.116 737:-0.168 778:-0.206 826:-0.243 863:-0.263 912:-0.282 959:-0.322 1005:-0.364 1043:-0.408 1123:-0.471 1213:-0.551 1262:-0.571 1291:-0.591 1325:-0.630 1356:-0.637 1395:-0.647 1434:-0.652 1545:-0.679 1605:-0.724 1665:-0.746 1725:-0.748 1785:-0.751 1845:-0.751"),
        Recorded("longest walk", -1, 5724, 5130, 0.559406, 0.428029, 0.426634,
            "0:0.000 5:-0.001 74:-0.001 133:-0.002 223:-0.002 323:-0.004 393:-0.008 478:-0.016 573:-0.026 631:-0.032 702:-0.045 784:-0.054 843:-0.063 947:-0.095 1021:-0.108 1090:-0.108 1137:-0.124 1206:-0.178 1283:-0.196 1358:-0.197 1417:-0.216 1479:-0.260 1550:-0.287 1636:-0.342 1731:-0.372 1807:-0.433 1893:-0.495 1960:-0.525 2040:-0.595 2116:-0.634 2200:-0.673 2292:-0.757 2352:-0.839 2398:-0.889 2449:-0.935 2504:-0.980 2584:-1.021 2648:-1.074 2719:-1.139 2821:-1.166 2899:-1.222 3008:-1.280 3082:-1.320 3138:-1.412 3213:-1.412 3263:-1.413 3357:-1.481 3417:-1.535 3488:-1.560 3578:-1.630 3666:-1.651 3769:-1.726 3868:-1.775 3927:-1.799 3981:-1.852 4048:-1.879 4111:-1.929 4217:-1.956 4296:-2.016 4380:-2.053 4466:-2.123 4548:-2.151 4617:-2.203 4681:-2.231 4756:-2.294 4856:-2.352 4972:-2.406 5071:-2.437 5116:-2.470 5204:-2.542 5282:-2.624 5349:-2.660 5416:-2.704 5466:-2.784 5515:-2.814 5561:-2.843 5662:-2.913 5724:-2.936 5784:-3.042 5844:-3.085 5904:-3.094 5964:-3.098 6024:-3.098"),
    )
}
