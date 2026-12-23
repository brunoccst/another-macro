package anothermacro

import anothermacro.logic.ItemRows
import anothermacro.logic.ItemRows.Row
import anothermacro.logic.ItemRows.Text
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemRowsTest {
    private fun rows(vararg names: String) = names.mapIndexed { i, n -> Row(n, 1, 0.15 + i * 0.12) }

    @Test fun makesRowsFromTheTwoColumns() {
        val rows = ItemRows.rows(
            listOf(Text("Soft Roast Held:", 0.15), Text("Old Map", 0.27), Text("Cut off row", 0.97)),
            listOf(Text("1,125", 0.151), Text("5 LO", 0.269)),
        )
        assertEquals(listOf("Soft Roast", "Old Map"), rows.map { it.name })
        assertEquals(1125L, rows[0].amount)
        assertNull(rows[1].amount)
    }

    @Test fun readsLargeNumbersWithTheirSeparators() {
        for (text in listOf("1234567", "1,234,567", "1.234.567", "1, 234,567", "1 ,234.567")) {
            assertEquals(text, 1234567L, ItemRows.number(text))
        }
        for (text in listOf("9 100", "1,23", "12,3456", "5 LO", "")) assertNull(text, ItemRows.number(text))
    }

    @Test fun readsACappedCountAsThatOrMore() {
        val row = ItemRows.rows(listOf(Text("Old Map", 0.27)), listOf(Text("999+", 0.27))).single()
        assertEquals(999L, row.amount)
        assertTrue(row.orMore)
        assertEquals(false, ItemRows.count("999")!!.orMore)
        assertNull(ItemRows.count("+"))
        // two reads that differ only in the "+" don't agree
        assertTrue(ItemRows.agree(listOf(row), listOf(row.copy(orMore = false))).single().unsure)
    }

    @Test fun keepsWhatWasReadInsteadOfANumber() {
        assertEquals("1.O23", ItemRows.rows(listOf(Text("Old Map", 0.27)), listOf(Text("1.O23", 0.27))).single().seen)
    }

    @Test fun marksWhatTwoReadsDisagreeOn() {
        val agreed = ItemRows.agree(rows("Apple", "Pear"), listOf(Row("Apple", 1, 0.15), Row("Pear", 7, 0.27)))
        assertEquals(false, agreed[0].unsure)
        assertTrue(agreed[1].unsure)
        assertNull(agreed[1].amount)
    }

    @Test fun joinsAScrolledScreenOnTheRepeatedRow() {
        val read = rows("Apple", "Route 1 Chip", "Route 3 Chip")
        val next = rows("Route 3 Chip", "Route 4 Chip", "Plum")
        val overlap = ItemRows.overlap(read, next)
        assertEquals(1, overlap)
        assertEquals(listOf("Apple", "Route 1 Chip", "Route 3 Chip", "Route 4 Chip", "Plum"), ItemRows.join(read, next, overlap!!).map { it.name })
    }

    @Test fun seesAScrollThatPassedRowsOver() {
        assertNull(ItemRows.overlap(rows("Apple", "Pear"), rows("Water", "Stone")))
        assertTrue(ItemRows.same(rows("Apple", "Pear"), rows("Apple", "Pear")))
    }

    @Test fun aScreenThatDidNotMoveMayHaveOneRowReadWrong() {
        val shown = rows("Apple", "Pear", "Plum", "Fig", "Lime")
        assertTrue(ItemRows.same(shown, rows("Apple", "Pear", "Xqzt", "Fig", "Lime")))
        assertTrue(ItemRows.same(shown, shown + Row("Lime", 1, 0.86)))
        assertEquals(false, ItemRows.same(shown, rows("Apple", "Xqzt", "Wvuk", "Fig", "Lime")))
        // a scroll of one row puts other names at the same heights
        assertEquals(false, ItemRows.same(shown, rows("Pear", "Plum", "Fig", "Lime", "Date")))
    }

    @Test fun aRepeatedRowFillsAMissedNumber() {
        val joined = ItemRows.join(listOf(Row("Apple", null, 0.8)), listOf(Row("Apple", 4, 0.15)), 1)
        assertEquals(4L, joined.single().amount)
    }
}
