package anothermacro.logic

import kotlin.math.abs

/**
 * A map's walk scale, learned in the run from map reads after holds: for a map whose data stores none (an
 * unchecked map's scale is only assumed, [used]). Each clean hold says how far the party was read to have
 * walked against how far the hold was followed. Once [NEEDED] of them agree, the run keeps [used] when they are
 * near it ([settled]), else takes their median ([scale]).
 */
class ScaleLearn(private val used: Double) {
    private val values = ArrayList<Double>()

    /** The learned scale, or null while the reads don't say, or say [used] holds. */
    var scale: Double? = null
        private set

    /** Enough reads agree with [used]: no more are needed. */
    var settled = false
        private set

    /** More reads are wanted. */
    val open get() = scale == null && !settled

    /**
     * One clean hold: followed [expected] (map x, signed) from a read spot, read [walked] from it.
     * Returns the new scale when this read decides it.
     */
    fun add(expected: Double, walked: Double): Double? {
        if (!open || abs(expected) < MIN_WALK) return null
        val ratio = walked / expected
        // a wall, a misread or a stop, not the map's scale
        if (ratio < LOWEST || ratio > HIGHEST) return null
        values += used * ratio
        if (values.size < NEEDED) return null
        val middle = median(values)
        val agreeing = values.filter { abs(it / middle - 1) <= AGREE }
        if (agreeing.size < NEEDED) return null
        val got = median(agreeing)
        if (abs(got / used - 1) <= OFF) settled = true else scale = got
        return scale
    }

    private fun median(v: List<Double>): Double = v.sorted().let { (it[(it.size - 1) / 2] + it[it.size / 2]) / 2 }

    companion object {
        /** A hold followed for less than this (map x) is too short to tell a scale from. */
        const val MIN_WALK = 0.015
        /** Reads that have to agree before the scale is judged. */
        const val NEEDED = 3
        /** Values within this share of their median agree. */
        const val AGREE = 0.1
        /** Only a scale this far (share) from the one in use replaces it. */
        const val OFF = 0.15
        const val LOWEST = 0.4
        const val HIGHEST = 1.6
    }
}
