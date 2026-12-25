package anothermacro

import java.io.File

/**
 * The library as the phone gets it: `macros/` with every short macro written out in full by the core's pack tool
 * (core/docs/writing-macros.md, "Short macros"; needs python3 with pyyaml). Written once per test run.
 */
object FullMacros {
    val root: File by lazy {
        val repo = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "macros").isDirectory }
        val out = File.createTempFile("full-macros", "").apply { delete(); mkdirs() }
        val tool = File(repo, "core/tools/macroforge_pack.py")
        val run = ProcessBuilder("python3", tool.path, "--root", repo.path, "--expand", File(out, "macros").path).inheritIO().start()
        check(run.waitFor() == 0) { "${tool.name} --expand failed: see its output above" }
        out
    }
}
