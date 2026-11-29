package ai.jadestar.pocket.workshop

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The Workshop: proot Debian userland living in app-private storage.
 * P0: exec via /system/bin/sh shim until rootfs lands; install() pulls module
 * manifests, downloads rootfs + ffmpeg + python, extracts, verifies.
 *
 * Layout (app-private, no root):
 *   <files>/workshop/rootfs/        debian userland
 *   <files>/workshop/bin/proot      proot binary (per-abi)
 *   <files>/workshop/tools/         our arsenal (composer, packs, yt-dlp...)
 */
object Workshop {

    private fun root(ctx: Context) = File(ctx.filesDir, "workshop")

    fun status(ctx: Context): String {
        val r = root(ctx)
        val rootfs = File(r, "rootfs/bin/bash").exists()
        val ffmpeg = File(r, "rootfs/usr/bin/ffmpeg").exists()
        val py = File(r, "rootfs/usr/bin/python3").exists()
        return buildString {
            appendLine("rootfs:   ${if (rootfs) "OK" else "—"}")
            appendLine("ffmpeg:   ${if (ffmpeg) "OK" else "—"}")
            appendLine("python3:  ${if (py) "OK" else "—"}")
            appendLine("ff-kit:   OK (on-device x264/x265 via ffmpeg-kit)")
            append("path:     ${r.absolutePath}")
        }
    }

    /** Run a command. ffmpeg/ffprobe route to on-device ffmpeg-kit (REAL codecs);
     *  everything else goes to the system sh shim until the rootfs lands. */
    private fun ecBin(ctx: Context): String? {
        val dir = ctx.applicationInfo.nativeLibraryDir
        val f = File(dir, "libec_cli.so")
        return if (f.exists()) f.absolutePath else null
    }

    fun exec(ctx: Context, cmd: String): String {
        val c = cmd.trim()
        if (c.startsWith("ec ") || c.startsWith("effectcraft-cli")) {
            val bin = ecBin(ctx)
                ?: return "effectcraft engine not packaged in this build (P0.3+)."
            val args = c.removePrefix("effectcraft-cli").removePrefix("ec").trim()
            return try {
                val workdir = File(ctx.filesDir, "work").apply { mkdirs() }
                val p = ProcessBuilder(listOf(bin) + args.split(Regex("\\s+")))
                    .directory(workdir).redirectErrorStream(true).start()
                "[ec] " + (p.inputStream.bufferedReader().readText().ifBlank { "(no output)" })
                    .takeLast(3000) + " [exit " + p.waitFor() + "]"
            } catch (e: Exception) { "ec error: ${e.message}" }
        }
        if (c.startsWith("ffmpeg ") || c == "ffmpeg" ||
            c.startsWith("ffprobe ") || c == "ffprobe") {
            return try {
                val args = c.removePrefix("ffprobe").removePrefix("ffmpeg").trim()
                val session = if (c.startsWith("ffprobe"))
                    com.arthenica.ffmpegkit.FFprobeKit.execute(args)
                else
                    com.arthenica.ffmpegkit.FFmpegKit.execute(args)
                val out = session.allLogsAsString.takeLast(3000)
                "[$ " + c + "]\n" + out
            } catch (e: Exception) { "ffmpeg-kit error: ${e.message}" }
        }
        return try {
            val workdir = File(ctx.filesDir, "work").apply { mkdirs() }
            val p = ProcessBuilder("/system/bin/sh", "-c", cmd)
                .directory(workdir)
                .redirectErrorStream(true)
                .start()
            val out = p.inputStream.bufferedReader().readText()
            val code = p.waitFor()
            out.ifBlank { "(no output)" } + if (code != 0) "\n[exit $code]" else ""
        } catch (e: Exception) {
            "error: ${e.message}"
        }
    }

    /** P0 stub: manifest fetch comes online when module hosting lands.
     *  Plan: modules from GitHub Releases of this repo (resumable, sha256). */
    suspend fun install(ctx: Context, onStatus: (String) -> Unit) = withContext(Dispatchers.IO) {
        onStatus(status(ctx) + "\n\n[installer] module hosting not wired yet — P0 ships the shell shim.\n" +
                "Next milestone: rootfs manifest → resumable download → proot verify.")
    }
}
