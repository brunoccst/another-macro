package anothermacro.logic

import macroforge.Context
import macroforge.MacroLog
import macroforge.Ocr
import macroforge.Point

/**
 * "Is the field free?", asked before a walk, a search or a missing report: a box left over the field is closed with its OWN button,
 * never with a tap on a blind spot and never with anything that buys or agrees. The login-bonus ad offer is watched (basic macro
 * login-ad). A question no rule knows is left open and reported once.
 */
object FieldCheck {
    internal enum class Kind { FREE, LOGIN_AD, NOTICE, PURCHASE, BOX_WORDS, QUESTION, MESSAGE }

    /** The game's own boxes over the field without a button (mission progress, obtained items, autosave). */
    private val BOX_WORDS = listOf("mission", "total", "obtained", "accomplish", "unlocked", "autosav", "completed")
    private val NOTICE_BUTTONS = listOf("ok", "close")
    private val QUESTION_BUTTONS = listOf("yes", "no", "cancel")

    /** A box's button is in the middle of the screen: the app's own buttons and log line are at the right edge and the bottom. */
    internal fun inBox(at: Point) = at.x in 0.2..0.8 && at.y in 0.3..0.95

    /** The login-bonus ad offer: its Watch Video button next to Don't Watch. */
    internal fun isLoginAd(lines: List<String>): Boolean {
        val all = lines.joinToString(" ") { Ocr.norm(it) }
        return "watch video" in all && "don t watch" in all
    }

    /**
     * What the screen's text [lines] (words and where they are) show over the field. [menu] = the field's Menu button is in view
     * (then only a box with its own button counts: the field's own words are no box). [purchase] = the purchase guard matched.
     * A message with no button at all ([message]) is tapped away.
     */
    internal fun kind(lines: List<Pair<String, Point>>, menu: Boolean, purchase: Boolean): Kind {
        val words = lines.map { Ocr.norm(it.first) to it.second }
        val all = words.joinToString(" ") { it.first }
        if (isLoginAd(lines.map { it.first })) return Kind.LOGIN_AD
        // the boss's own question has its own handling
        if ("major trial" in all) return Kind.FREE
        val asks = words.any { it.first in QUESTION_BUTTONS && inBox(it.second) }
        val closes = words.any { it.first in NOTICE_BUTTONS && inBox(it.second) }
        return when {
            purchase && (closes || asks) -> Kind.PURCHASE
            closes && !asks -> Kind.NOTICE
            menu -> Kind.FREE
            asks -> Kind.QUESTION
            BOX_WORDS.any { it in all } -> Kind.BOX_WORDS
            !purchase && message(lines) != null -> Kind.MESSAGE
            else -> Kind.FREE
        }
    }

    private val CHOICES = listOf("yes", "no", "ok", "close", "cancel", "back", "quit", "continue")

    /**
     * A plain message of the game's: a sentence in the panel at the top of the screen, with nothing to choose and no
     * cost. Null when the screen asks anything, names a cost or the dungeon's currency, or says something was obtained
     * (those banners are read and counted by their own code).
     */
    internal fun message(lines: List<Pair<String, Point>>): Pair<String, Point>? {
        val all = lines.joinToString(" ") { it.first }
        if ("?" in all || lines.any { Ocr.norm(it.first) in CHOICES }) return null
        if (Price.named(all) || AreaNav.spends(all) || AnotherDungeon.pickupBanner(all) || "major trial" in Ocr.norm(all)) return null
        return lines.firstOrNull { (text, at) ->
            val t = text.trim()
            at.x in 0.3..0.7 && at.y in 0.04..0.22 && (t.endsWith(".") || t.endsWith("!")) && t.split(' ').size >= 4
        }
    }

    /** Taps a [message] away on its own panel; true when there was one. The caller knows the Menu button is not there. */
    fun closeMessage(ctx: Context, lines: List<Ocr.Line>, where: String): Boolean {
        val all = lines.joinToString(" ") { Ocr.norm(it.text) }
        if (AnotherDungeon.purchaseHit(ctx, all) != null) return false
        val (text, at) = message(lines.map { it.text to it.center }) ?: return false
        MacroLog.i("$where: a message tapped away: ${text.take(140)}")
        ctx.tap(at); ctx.wait(1.0)
        return true
    }

    @Volatile private var reported: String? = null

    /**
     * Closes what covers the field (up to 3 boxes in a row); true when something was closed. With the Menu button in view nothing
     * is read unless [deep] (a search or a missing report is coming: then the screen's words are read all the same).
     * [where] names the moment for the log.
     */
    fun clear(ctx: Context, where: String, deep: Boolean = false, messages: Boolean = true): Boolean {
        var closed = false
        repeat(3) {
            ctx.refresh()
            if (Battle.inBattle(ctx)) return closed
            val menu = ctx.find("field_menu_button") != null
            if (menu && !deep) return closed
            val lines = ctx.readText()
            if (AreaNav.answerCutPrompt(ctx, lines)) { closed = true; return@repeat }
            val all = lines.joinToString(" ") { Ocr.norm(it.text) }
            val text = lines.joinToString(" | ") { it.text }.take(140)
            when (kind(lines.map { it.text to it.center }, menu, AnotherDungeon.purchaseHit(ctx, all) != null)) {
                Kind.FREE -> return closed
                Kind.MESSAGE -> {
                    if (!messages || !closeMessage(ctx, lines, where)) return closed
                    closed = true
                }
                Kind.LOGIN_AD -> {
                    MacroLog.i("$where: the login-bonus ad is offered: watching it")
                    val why = ctx.runBasic("login-ad")
                    if (why != "login ad handled") ctx.stop(why)
                    closed = true
                }
                // (the guard taps Cancel/Close and stops the run)
                Kind.PURCHASE -> { AnotherDungeon.tapText(ctx, "Close", exact = true, tries = 1); return closed }
                Kind.NOTICE -> {
                    val button = lines.first { Ocr.norm(it.text) in NOTICE_BUTTONS && inBox(it.center) }
                    MacroLog.i("$where: a box over the field, closed with its ${button.text}: $text")
                    ctx.tapExact(button.center); ctx.wait(1.0)
                    closed = true
                }
                Kind.BOX_WORDS -> {
                    MacroLog.i("$where: a box over the field ($text) tapped away")
                    ctx.tap(Point(0.5, 0.85)); ctx.wait(1.0)
                    closed = true
                }
                Kind.QUESTION -> {
                    if (reported != text) {
                        reported = text
                        Trail.missing(ctx, "$where: a question over the field no rule knows, left open ($text)", emptyMap())
                    }
                    return closed
                }
            }
        }
        return closed
    }
}
