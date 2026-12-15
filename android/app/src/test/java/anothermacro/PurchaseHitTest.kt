package anothermacro

import anothermacro.logic.AnotherDungeon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The purchase guard of tapText: premium-currency item names on a rewards screen are not a purchase. */
class PurchaseHitTest {
    private val purchase = listOf("purchase", "not enough", "buy ")
    private val premium = listOf("chronos stone", "tsubura", "paid stone")
    private val reward = listOf("rewards received")

    private fun hit(text: String) = AnotherDungeon.purchaseHit(purchase, premium, reward, text)

    @Test fun rewardListWithPremiumNameIsNotAPurchase() {
        assertNull(hit("congratulations | tsubura's gems x10 | ok "))
        assertNull(hit("rewards received | tsubura's gems x10 "))
        // the dungeon's end list read without its "Congratulations" line
        assertNull(hit("obtained dungeon items | another bonus | tsubura's gems x10 "))
        assertNull(hit("another bonus | tsubura's g "))
    }

    @Test fun premiumNameElsewhereStillStops() {
        assertEquals("tsubura", hit("tsubura's gems x10 | 500 "))
    }

    @Test fun purchaseWordStopsEvenOnARewardScreen() {
        assertEquals("purchase", hit("congratulations | tsubura | purchase for 100 "))
    }
}
