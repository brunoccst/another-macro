package anothermacro.logic

import macroforge.Context

/**
 * The game's side of the run trail (docs/recording.md in macro-forge): events only the game knows
 * (positions, legs, map reads, pickups) and every fallback with the spot it was meant for.
 * An app without the trail API (older than this logic pack) throws NoSuchMethodError on the first
 * call: every call here swallows that, so the macros keep working.
 */
object Trail {
    /** Add a game event of [kind] to the run's trail. */
    fun event(ctx: Context, kind: String, vararg fields: Pair<String, Any?>) {
        try { ctx.trail(kind, fields.toMap()) } catch (_: NoSuchMethodError) {}
    }

    /**
     * The macro fell back to discovery: [what] in plain words (the same words every run, so the spot
     * groups over runs), [fields] what was expected and what was found.
     */
    fun fallback(ctx: Context, what: String, fields: Map<String, Any?> = emptyMap()) {
        oldAppShot(ctx, what)
        try { ctx.fallback(what, fields, key(what)) } catch (_: NoSuchMethodError) {}
    }

    /**
     * [what] was expected on screen and is not there (and is no discovery): the app saves a screenshot, logs it, adds it to the
     * run's outcome and the trail (macro-forge `ctx.missing`, docs/recording.md). An app older than that saves the screen itself.
     */
    fun missing(ctx: Context, what: String, fields: Map<String, Any?> = emptyMap()) {
        val api = missingApi
        if (api != null && runCatching { api.invoke(ctx, what, fields, key(what)) }.isSuccess) return
        macroforge.MacroLog.i("MISSING: $what")
        oldAppShot(ctx, what)
        try { ctx.trail("missing", linkedMapOf<String, Any?>("what" to what) + fields) } catch (_: NoSuchMethodError) {}
    }

    /**
     * A picture of [what] (a line already reported as a fallback or as missing) when that report kept none: the app
     * keeps only a few shots a run. Used for the few things worth a picture each, like a chest that was not opened.
     */
    fun keepPicture(ctx: Context, what: String) {
        if (runCatching { ctx.fallbacks.toList().any { what in it && "[screenshot" in it } }.getOrDefault(false)) return
        runCatching { ctx.saveScreenShot("missed: $what") }.onSuccess { macroforge.MacroLog.i("a screenshot was kept of: $what") }
    }

    /** Whether the app has `ctx.missing` (it saves the shots of fallbacks too). */
    private val missingApi: java.lang.reflect.Method? = runCatching {
        Context::class.java.getMethod("missing", String::class.java, Map::class.java, String::class.java)
    }.getOrNull()
    private val hasMissingApi: Boolean get() = missingApi != null

    private var shotCtx: Context? = null
    private val shotKeys = HashSet<String>()

    /** On an app without `ctx.missing`: save the screen once per key and run, at most 8 per run (the app's own cap on newer ones). */
    private fun oldAppShot(ctx: Context, what: String) {
        if (hasMissingApi) return
        synchronized(shotKeys) {
            if (shotCtx !== ctx) { shotCtx = ctx; shotKeys.clear() }
            if (shotKeys.size >= 8 || !shotKeys.add(key(what))) return
        }
        // by reflection: the pinned core may not have it yet, and the running app may not either
        val saved = runCatching { Context::class.java.getMethod("saveScreenShot", String::class.java).invoke(ctx, "missing: $what") }.isSuccess
        if (!saved) runCatching { saveGrayShot(ctx, what) }.onFailure { macroforge.MacroLog.i("no screenshot could be saved for: $what") }
    }

    /** An app with neither `ctx.missing` nor `saveScreenShot`: the last frame (grey) saved as a shot the connector's stuck_screenshot lists. */
    private fun saveGrayShot(ctx: Context, what: String) {
        val gray = ctx.frame?.gray ?: throw IllegalStateException("no frame")
        val buf = org.opencv.core.MatOfByte()
        org.opencv.imgcodecs.Imgcodecs.imencode(".jpg", gray, buf, org.opencv.core.MatOfInt(org.opencv.imgcodecs.Imgcodecs.IMWRITE_JPEG_QUALITY, 75))
        val shot = macroforge.StuckShots.save(macroforge.StuckShots.dir(ctx.appContext.filesDir), buf.toArray(), "missing", what, null, null)
        buf.release()
        macroforge.MacroLog.i("screenshot saved: ${shot.name}")
    }

    /** The fixed path or stored spot [what] worked: closes the open fallback with the same key. */
    fun fixed(ctx: Context, what: String) {
        try { ctx.fixed(key(what)) } catch (_: NoSuchMethodError) {}
    }

    /**
     * A fallback's group key: its words without the final "(why)" note, colons and spacing, so the
     * same spot is the same key whatever made the macro leave the fixed path. A final group that starts
     * with a number is a position and stays.
     */
    fun key(what: String): String {
        var s = what.trim()
        val m = Regex("\\s*\\(([^()]*)\\)$").find(s)
        if (m != null && s.substring(0, m.range.first).isNotBlank() && !m.groupValues[1].trim().matches(Regex("-?\\d.*"))) s = s.substring(0, m.range.first)
        return s.replace(":", "").replace(Regex("\\s+"), " ").trim()
    }

    /**
     * A list of what a run reported (told in its outcome) that also saves each entry in the trail as a
     * fallback, with [fields] (map, dungeon, party position) read when the entry is added. [notes]
     * entries (deliberate notes, not discovery) are saved as plain events.
     */
    class FallbackList(private val ctx: Context, private val kind: String, private val fields: () -> Map<String, Any?>,
                       private val notes: List<String> = emptyList()) : ArrayList<String>() {
        override fun add(element: String): Boolean {
            if (notes.any { it in element }) event(ctx, "note", "kind" to kind, "text" to element)
            else fallback(ctx, element, fields() + ("kind" to kind))
            return super.add(element)
        }
    }
}
