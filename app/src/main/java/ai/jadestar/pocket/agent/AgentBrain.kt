package ai.jadestar.pocket.agent

import android.content.Context
import ai.jadestar.pocket.data.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * JADE brain — P0.1: real LLM chat over OpenAI-compatible endpoints.
 * Skills are bundled markdown files (assets/skills/ .md files); their contents are
 * injected into the system prompt. Same skills can ship to the workshop
 * agent core (agent/jade_core.py) so phone-brain and workshop-brain agree.
 */
object AgentBrain {

    fun loadSkills(ctx: Context): String {
        return try {
            val names = ctx.assets.list("skills")?.sorted() ?: return ""
            names.filter { it.endsWith(".md") }.joinToString("\n\n") { n ->
                ctx.assets.open("skills/$n").bufferedReader().readText().trim()
            }
        } catch (e: Exception) { "" }
    }

    private fun systemPrompt(ctx: Context, watermark: String): String {
        val skills = loadSkills(ctx)
        return buildString {
            append("You are JADE, the agent inside JADESTAR Pocket — an Android AI video-editing studio. ")
            append("You plan edits in composer project-JSON grammar, hunt material (yt-dlp/web), ")
            append("render via the on-device workshop (ffmpeg + composer.py + packs), and verify with check. ")
            append("Be concrete and brief. The user's watermark is \"$watermark\" — it is always the final visual op. ")
            append("Current capability note: P0.1 — chat is live, on-device render engine lands in P1; ")
            append("when asked to render, say what you WOULD build and show the project JSON.\n")
            if (skills.isNotBlank()) {
                append("\n--- LOADED SKILLS ---\n").append(skills)
            }
        }
    }

    data class Turn(val role: String, val content: String)

    suspend fun chat(ctx: Context, history: List<Turn>): String = withContext(Dispatchers.IO) {
        val b = Settings.load(ctx)
        if (b.apiKey.isBlank())
            return@withContext "No API key yet — Settings → paste a key, pick a model, hit save. (OpenAI-compatible, Anthropic-compatible, Gemini, OpenRouter all work if the base URL matches.)"
        try {
            val msgs = JSONArray()
            msgs.put(JSONObject()
                .put("role", "system")
                .put("content", systemPrompt(ctx, Settings.watermark(ctx))))
            history.takeLast(24).forEach { t ->
                msgs.put(JSONObject().put("role", t.role).put("content", t.content))
            }
            val body = JSONObject()
                .put("model", b.model)
                .put("messages", msgs)
                .toString()
            val conn = (URL("${b.apiBase.trimEnd('/')}/chat/completions")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 30_000; readTimeout = 180_000
                setRequestProperty("Authorization", "Bearer ${b.apiKey}")
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.readText() ?: ""
            if (code !in 200..299)
                return@withContext "LLM error $code: ${text.take(300)}"
            JSONObject(text).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content")
        } catch (e: Exception) {
            "net error: ${e.message}"
        }
    }
}
