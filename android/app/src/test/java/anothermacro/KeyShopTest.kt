package anothermacro

import anothermacro.logic.BuyKeys
import anothermacro.logic.KeyShop
import anothermacro.logic.Price
import macroforge.Ocr
import macroforge.Region
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The key exchange's screen texts, at their spots on a 1024x461 screenshot. */
class KeyShopTest {
    private fun line(text: String, x: Int, y: Int) = Ocr.Line(text, Region(x / 1024.0 - 0.03, y / 461.0 - 0.015, 0.06, 0.03))

    private fun shop(name: String = "Green Key", held: String = "2/10", left: String = "10", quantity: String = "1", price: String = "5", gems: String = "1,115", full: Boolean = false) =
        listOfNotNull(
            line("Royal Nopaew Emporium", 512, 10), line(gems, 800, 10), line(name, 199, 57), line("Held:", 311, 96), line(held, 386, 97),
            line("Left:", 310, 123), line(left, 395, 123), line("Number Purchased", 199, 264), line(quantity, 265, 308),
            line("Exchange", 265, 392), line(price, 316, 412), if (full) line("Cannot hold any more.", 269, 341) else null,
            line("Bold Pulse", 567, 62), line("5", 850, 90), line("B Green Key", 565, 137), line("Red Key", 560, 211),
        )

    @Test fun findsTheRowsByNameAlone() {
        assertTrue(KeyShop.open(shop()))
        assertNotNull(KeyShop.row(shop(), KeyShop.Key.GREEN))
        assertNotNull(KeyShop.row(shop(), KeyShop.Key.RED))
        assertNull(KeyShop.row(listOf(line("White Key", 560, 200), line("Green Key Fragment", 600, 260)), KeyShop.Key.GREEN))
    }

    @Test fun readsTheItemAndWorksOutTheAmount() {
        val item = KeyShop.item(shop())
        assertEquals(2, item.held)
        assertEquals(10, item.max)
        assertEquals(10, item.left)
        assertEquals(1115, item.gems)
        assertEquals(8, KeyShop.amount(item, KeyShop.Key.GREEN))
        assertEquals(3, KeyShop.amount(KeyShop.item(shop(left = "3")), KeyShop.Key.GREEN))
        assertEquals(2, KeyShop.amount(KeyShop.item(shop(gems = "14")), KeyShop.Key.GREEN))
        // no maximum on screen: what the colour can hold
        assertEquals(4, KeyShop.amount(KeyShop.item(shop(name = "Red Key", held = "1")), KeyShop.Key.RED))
        assertNull(KeyShop.amount(KeyShop.item(shop(held = "?")), KeyShop.Key.GREEN))
    }

    @Test fun cleanStops() {
        fun why(lines: List<Ocr.Line>) = KeyShop.nothingToBuy(KeyShop.item(lines), KeyShop.Key.GREEN)
        assertTrue(why(shop(held = "10/10"))!!.startsWith("full"))
        assertTrue(why(shop(full = true))!!.startsWith("full"))
        assertTrue(why(shop(left = "0"))!!.startsWith("sold out"))
        assertTrue(why(shop(gems = "4"))!!.startsWith("short of gems"))
        assertNull(why(shop()))
    }

    @Test fun onlyTheKeyAtItsPrice() {
        val key = KeyShop.Key.GREEN
        assertNull(KeyShop.refusal(KeyShop.item(shop(quantity = "3", price = "15")), key, 3))
        assertNotNull(KeyShop.refusal(KeyShop.item(shop(name = "Red Key")), key, 1))
        assertNotNull(KeyShop.refusal(KeyShop.item(shop(price = "70")), key, 1))
        assertNotNull(KeyShop.refusal(KeyShop.item(shop(quantity = "2", price = "10")), key, 3))
    }

    @Test fun theConfirmBoxNamesTheKeyAndTheTotal() {
        val before = shop(quantity = "3", price = "15")
        fun box(vararg text: String) = KeyShop.newLines(before, before + text.mapIndexed { i, t -> line(t, 400, 150 + 30 * i) } +
            listOf(line("Cancel", 400, 320), line("Exchange", 620, 320)))
        val good = box("Exchange 15 Tsubura's Gems for", "Green Key x3?")
        assertNull(KeyShop.confirmRefusal(good, KeyShop.Key.GREEN, 15))
        assertEquals("Exchange", KeyShop.confirmButton(good)!!.text)
        assertNotNull(KeyShop.confirmRefusal(box("Exchange 15 Tsubura's Gems for Red Key?"), KeyShop.Key.GREEN, 15))
        assertNotNull(KeyShop.confirmRefusal(box("Exchange 50 Chronos Stones for Green Key?", "15"), KeyShop.Key.GREEN, 15))
        assertNotNull(KeyShop.confirmRefusal(box("Get Green Key?"), KeyShop.Key.GREEN, 15))
        assertNotNull(KeyShop.confirmRefusal(emptyList(), KeyShop.Key.GREEN, 15))
        assertFalse(Price.gemsOnly("15 paid stones", 15))
    }

    @Test fun aColourIsLeftOutWhenSwitchedOffOrWithoutADungeon() {
        assertTrue(BuyKeys.wanted(emptyMap(), KeyShop.Key.GREEN))
        assertFalse(BuyKeys.wanted(mapOf("green" to "false"), KeyShop.Key.GREEN))
        assertFalse(BuyKeys.wanted(mapOf("red_dungeon" to "none"), KeyShop.Key.RED))
        assertTrue(BuyKeys.wanted(mapOf("red_dungeon" to "sea-of-ice"), KeyShop.Key.RED))
    }
}
