package anothermacro.logic

/**
 * A painting of combat areas round an entrance, then a boss (the dungeon data's step `sector`; why:
 * docs/knowledge-base/dungeons/homes-lost-atelier.md). Only working out here; AnotherDungeon.kt looks and taps.
 */
object LostSector {
    /** Where the party is, told by a map's title. */
    sealed class Place {
        object Entrance : Place()
        /** A combat area: 0 = A, 1 = B. */
        data class Area(val n: Int) : Place()
        object Depths : Place()
    }

    private val AREA = Regex("""\barea\s*([a-d])\b""")

    fun place(title: String): Place? {
        val t = title.lowercase()
        AREA.find(t)?.let { return Place.Area(it.groupValues[1][0] - 'a') }
        return when {
            "entrance" in t -> Place.Entrance
            "depths" in t -> Place.Depths
            else -> null
        }
    }

    /** The score of each kill: mobs and Horrors by the areas cleared before, the boss by the areas cleared. */
    data class Score(val mob: List<Int>, val horror: List<Int>, val boss: List<Int>) {
        private fun at(l: List<Int>, n: Int) = l.getOrElse(n) { l.lastOrNull() ?: 0 }

        /** [mobs]: the mob battles won in each cleared area, in the order cleared; [rest]: mob battles in areas not cleared. */
        fun total(mobs: List<Int>, boss: Boolean, rest: Int = 0): Int =
            mobs.withIndex().sumOf { (level, n) -> n * at(mob, level) + at(horror, level) } +
                rest * at(mob, mobs.size) + if (boss) at(this.boss, mobs.size) else 0
    }

    /** The short walks tried from the stored hold (ms, + onward), each from where the last one ended. */
    val DOOR_NUDGES = listOf(0L, 250L, -500L, 750L, -1000L)

    /** The walks tried for the boss's door when the party's place in the entrance is not known (ms, + right). */
    val BOSS_NUDGES = listOf(0L, -550L, -550L, 1650L, 550L, 550L, -550L)
}
