package anothermacro.logic

import macroforge.Ocr

/** What a text read at a dungeon's door or selection map names (`portal:` in the dungeon data; AnotherDungeon.kt). */
object PortalEntry {
    /** One of [words] stands in [text] as whole words. */
    fun names(text: String, words: List<String>): Boolean {
        val all = " ${Ocr.norm(text)} "
        return words.any { Ocr.norm(it).isNotEmpty() && " ${Ocr.norm(it)} " in all }
    }

    /** The door's box, before a key is spent: it must name the selection map's door or the dungeon. */
    fun doorBox(text: String, words: List<String>): Boolean = names(text, words + DOOR_WORDS)

    private val DOOR_WORDS = listOf("Vortex", "Arat")
}
