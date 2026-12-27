package anothermacro

import anothermacro.logic.ItemCards
import anothermacro.logic.ItemCards.Card
import anothermacro.logic.ItemCards.Detail
import anothermacro.logic.ItemCards.Text
import macroforge.logic.ScrollRows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ItemCardsTest {
    private fun t(text: String, x: Int, y: Int) = Text(text, x / 1024.0, y / 461.0)

    @Test fun readsGearCardsWithLevelHolderAndUpgrade() {
        val cards = ItemCards.cards(
            listOf(
                t("Lv 60", 663, 49), t("18", 765, 49),
                t("9 Old Staff III", 637, 97), t("Holder", 822, 97), t("NS AS ES", 822, 111), t("Lv 60", 663, 133), t("19", 765, 133),
                t("9Plain Rod", 628, 180), t("+8 Lv 60", 637, 215),
                t("Magic Cane", 633, 264), t("Lv10 Lv 1", 650, 300),
                t("9Cut Off", 624, 430),
            ),
            Detail.GEAR,
        )
        assertEquals(listOf("Old Staff III (Lv 60, Holder)", "Plain Rod (Lv 60, +8)", "Magic Cane (Lv 1)"), cards.map(ItemCards::label))
    }

    @Test fun dropsTheIconAndNeverTakesAStatForTheLevel() {
        val cards = ItemCards.cards(
            listOf(
                t("OBlade", 620, 64), t("Lv 60", 663, 99), t("20", 765, 99),
                t("P9 Old Mace", 620, 147), t("Lv", 644, 182), t("22", 765, 182),
                t("JSharp Edge II", 620, 230), t("+8 Lv 1", 640, 265), t("23", 765, 265),
            ),
            Detail.GEAR,
        )
        assertEquals(listOf("Blade (Lv 60)", "Old Mace (Lv ?)", "Sharp Edge II (Lv 1, +8)"), cards.map(ItemCards::label))
        assertEquals("Lv 1", ItemCards.merge(cards[1], cards[1].copy(detail = "Lv 1")).detail)
    }

    @Test fun keepsACardWhoseLineBelowWasMissed() {
        val texts = listOf(t("First Stone", 600, 64), t("PWR 10", 712, 99), t("Second Stone", 600, 147), t("Third Stone", 600, 230), t("PWR 10", 712, 265), t("Size M", 640, 313), t("12cm", 700, 340))
        val cards = ItemCards.cards(texts, Detail.GEAR, 83.5 / 461)
        assertEquals(listOf("First Stone", "Second Stone", "Third Stone"), cards.map { it.name })
    }

    @Test fun readsTextCardsAndCountsTheirCopies() {
        val screen = ArrayList<Text>()
        listOf(60 to "Bandana", 133 to "Bandana", 205 to "Twist Band", 277 to "Bandana").forEach { (y, name) ->
            screen += t(name, 562, y)
            screen += t("PWR +10", 540, y + 27)
        }
        val cards = ItemCards.cards(screen, Detail.TEXT)
        assertEquals(listOf("Bandana (PWR +10)" to 3, "Twist Band (PWR +10)" to 1), ItemCards.copies(cards))
        assertEquals(73 / 461.0, ItemCards.pitch(cards)!!, 0.005)
    }

    @Test fun readsASizeAcrossTheCard() {
        val card = ItemCards.cards(listOf(t("Igoma Tuna", 608, 137), t("Size", 642, 164), t("M", 713, 164), t("135.0cm", 826, 164)), Detail.TEXT).single()
        assertEquals("Igoma Tuna (M 135.0cm)", ItemCards.label(card))
    }

    @Test fun takesOnlyTheNameOfACardWithALongText() {
        val cards = ItemCards.cards(
            listOf(
                t("Purify", 552, 61), t("Restore all statuses of all party members", 667, 93), t("and remove all buffs", 600, 112),
                t("Reduce MP consumption", 640, 130), t("of stacked levels", 600, 149), t("only max -20", 560, 167),
                t("Healing Wind", 583, 211), t("Holder", 818, 211), t("Restore all HP", 660, 243),
            ),
            Detail.NONE,
        )
        assertEquals(listOf("Purify", "Healing Wind (Holder)"), cards.map(ItemCards::label))
    }

    @Test fun joinsAScrolledListOfTallCardsWithoutTakingALineOfTextForACard() {
        // four cards with a name and five lines of text, a third of the screen apart, scrolled short
        val names = listOf("First Gem", "Second Gem", "Third Gem", "Fourth Gem")
        val list = names.flatMapIndexed { i, name ->
            val top = 0.135 + i * 0.326
            listOf(Text(name, 0.55, top)) + listOf(0.058, 0.099, 0.142, 0.184, 0.227).mapIndexed { n, down -> Text("words of line $n", 0.65, top + down) }
        }
        fun screen(at: Int) = list.map { it.copy(y = it.y - at * 0.118) }.filter { it.y in 0.11..0.95 }
        var at = 0
        val view = object : ScrollRows.View<Card> {
            override fun read() = ItemCards.cards(screen(at), Detail.NONE, 0.2, even = false).map { ScrollRows.Seen(it.name, it.y, it) }
            override fun scroll(rows: Double) { if (at < 5) at++ }
            override fun top() { at = 0 }
        }
        val rows = ScrollRows.read(view, 0.2, ItemCards::merge, same = ItemCards::same, long = 0.0, tallest = 3.0)!!
        assertEquals(names, rows.map { it.key })
    }

    @Test fun readsCardsThatAreANameOnly() {
        val texts = listOf(t("Red Powder", 560, 64), t("Red Powder", 560, 120), t("Blue Powder", 560, 176))
        assertEquals(listOf("Red Powder" to 2, "Blue Powder" to 1), ItemCards.copies(ItemCards.cards(texts, Detail.NAME, 0.121)))
    }

    @Test fun dumpsTheReadTextsWithTheirPlaces() {
        assertEquals(listOf("0.500 0.250 A b"), ItemCards.dump(listOf(ItemCards.Text("A b", 0.5, 0.25))))
    }

    @Test fun takesAHoldersTagOutOfTheName() {
        val cards = ItemCards.cards(
            listOf(
                t("Cup of the WinnerHolder", 724, 147), t("PWR", 714, 182),
                t("Enh. if Max HP (Staff) Holder", 724, 230), t("PWR", 714, 265),
                t("o Enh. if Max HP (Ha.)", 660, 313), t("PWR", 714, 348),
                t("Other Stone", 680, 396), t("PWR", 714, 431), t("Holder", 822, 396),
                t("Old Stone 6 Items: reading Grasta", 730, 446),
            ),
            Detail.GEAR,
        )
        assertEquals(listOf("Cup of the Winner (Holder)", "Enh. if Max HP (Staff) (Holder)", "Enh. if Max HP (Ha.)", "Other Stone (Holder)"), ItemCards.copies(cards).map { it.first })
    }

    @Test fun aCutOrTaggedReadIsTheSameRow() {
        assertEquals(true, ItemCards.same("Power of Sorc. Mind (S", "Power of Sorc. Mind (Staff)"))
        assertEquals(false, ItemCards.same("Iron Ring", "Iron Ring of Fire"))
        val cut = Card("Power of Sorc. Mind (S", "", "", 0.2)
        assertEquals("Power of Sorc. Mind (Staff)", ItemCards.merge(cut, cut.copy(name = "Power of Sorc. Mind (Staff)")).name)
    }

    @Test fun readsAScreenWhereNoCardHasALineBelow() {
        val names = listOf(t("t First Gem", 616, 55), t("Second Gem", 668, 137), t("6 Third Gem", 662, 220), t("Fourth Gem", 680, 304), t("Fifth Gem", 669, 388))
        val cards = ItemCards.cards(names, Detail.GEAR, 0.181)
        assertEquals(listOf("First Gem", "Second Gem", "Third Gem", "Fourth Gem", "Fifth Gem"), cards.map { it.name })
        assertEquals(emptyList<Card>(), ItemCards.cards(names.take(2), Detail.GEAR, 0.181))
        assertEquals(emptyList<Card>(), ItemCards.cards(listOf(t("A title", 600, 60), t("Some words", 600, 120), t("More words", 600, 300)), Detail.GEAR, 0.181))
    }

    @Test fun dropsTheIconBeforeAShortCapitalWord() {
        val names = listOf("O MP Badge", "OMP Badge", "MP Badge", "OHP/SPD Badge", "Orb Badge")
        val texts = names.flatMapIndexed { i, n -> listOf(t(n, 570, 60 + i * 83), t("Increase MP by 20", 570, 96 + i * 83)) }
        assertEquals(listOf("MP Badge", "MP Badge", "MP Badge", "HP/SPD Badge", "Orb Badge"), ItemCards.cards(texts, Detail.TEXT).map { it.name })
    }

    @Test fun aSecondReadFillsWhatTheFirstMissed() {
        assertEquals(Card("A", "Lv 5", "Holder", 0.2), ItemCards.merge(Card("A", "", "", 0.2), Card("A", "Lv 5", "Holder", 0.5)))
    }

    @Test fun leavesOutAStatLineAmongCardsThatShowOnlyNames() {
        val cards = ItemCards.cards(
            listOf(
                Text("INT", 0.697, 0.136), Text("Darkshade", 0.616, 0.239), Text("Power of Gale", 0.652, 0.418),
                Text("Power of Quake", 0.660, 0.599), Text("Power of Fire", 0.663, 0.783),
            ),
            Detail.GEAR, 0.181,
        )
        assertEquals(listOf("Darkshade", "Power of Gale", "Power of Quake", "Power of Fire"), cards.map { it.name })
    }

    @Test fun leavesTheNameTheAppsLogLineRunsInto() {
        val cards = ItemCards.cards(
            listOf(
                Text("Blow of Quake", 0.650, 0.189), Text("Blow of Fire", 0.665, 0.370), Text("Blow of Void", 0.658, 0.552),
                Text("Deadly Blow", 0.684, 0.732), Text("Deadly Roadinic", 0.665, 0.915), Text("Items:", 0.699, 0.931),
            ),
            Detail.GEAR, 0.181,
        )
        assertEquals(4, cards.size)
    }

    @Test fun dropsAnIconReadAsALetterBeforeAStatName() {
        val cards = ItemCards.cards(
            listOf(Text("OINTLCK Charm", 0.65, 0.2), Text("INT", 0.66, 0.265), Text("OSPD/END Charm", 0.65, 0.381), Text("SPD", 0.66, 0.446)),
            Detail.GEAR,
        )
        assertEquals(listOf("INTLCK Charm", "SPD/END Charm"), cards.map { it.name })
    }

    @Test fun aZeroInsideAWordIsAnO() {
        val texts = listOf(ItemCards.Text("Insulated Isop0d", 0.6, 0.2), ItemCards.Text("Size S 15.4cm", 0.6, 0.27))
        assertEquals("Insulated Isopod", ItemCards.cards(texts, ItemCards.Detail.TEXT).single().name)
    }

    @Test fun statNamesReadInDifferentWaysComeOutAlike() {
        fun name(read: String) = ItemCards.cards(
            listOf(ItemCards.Text(read, 0.6, 0.2), ItemCards.Text("HP +2O00, MP -50%", 0.6, 0.27)), ItemCards.Detail.TEXT,
        ).single()
        assertEquals("INT/SPD Badge", name("ONTSPD Badge").name)
        assertEquals("END/PWR Badge", name("ENDPWR Badge").name)
        assertEquals("SPR/INT Badge", name("SPRTNT Badge").name)
        assertEquals("INT+ / HP Halved Badge", name("NT+/ HP Halyed Badge").name)
        assertEquals("END+ / HP Halved Badge", name("END+ /HP Halved Badge").name)
        assertEquals("HP +2000, MP -50%", name("HP+/ MP Halved Badge").detail)
    }

    @Test fun theScrollBarsThumbSaysWhereTheListStands() {
        fun column(at: Int, thumb: Int = 24) = IntArray(400) { if (it in at until at + thumb) 243 else 218 }
        assertEquals(0.0, ItemCards.bar(column(0))!!, 1e-9)
        assertEquals(0.5, ItemCards.bar(column(188))!!, 1e-9)
        assertEquals(1.0, ItemCards.bar(column(376))!!, 1e-9)
        // something dark over the foot: left out, the thumb above it reads as before
        val covered = IntArray(400) { if (it >= 340) 40 else column(188)[it] }
        assertNull(ItemCards.bar(covered))
        assertEquals(0.5, ItemCards.bar(covered, 340)!!, 1e-9)
        assertNull(ItemCards.bar(IntArray(400) { if (it >= 340) 40 else 218 }, 340))
        // no thumb, a bright panel where the track should be, and something drawn over the track
        assertNull(ItemCards.bar(IntArray(400) { 218 }))
        assertNull(ItemCards.bar(IntArray(400) { 250 }))
        assertNull(ItemCards.bar(IntArray(400) { if (it in 100..180) 90 else if (it in 10..33) 243 else 218 }))
    }
}
