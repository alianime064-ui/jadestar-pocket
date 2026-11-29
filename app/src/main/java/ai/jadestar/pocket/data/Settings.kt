package ai.jadestar.pocket.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.ds by preferencesDataStore("jadestar")

data class Brain(val apiKey: String, val apiBase: String, val model: String)

object Settings {
    private val K_KEY = stringPreferencesKey("api_key")
    private val K_BASE = stringPreferencesKey("api_base")
    private val K_MODEL = stringPreferencesKey("model")
    private val K_WATERMARK = stringPreferencesKey("watermark")

    suspend fun load(ctx: Context): Brain {
        val p = ctx.ds.data.first()
        return Brain(
            apiKey = p[K_KEY] ?: "",
            apiBase = p[K_BASE]?.ifBlank { "https://api.openai.com/v1" } ?: "https://api.openai.com/v1",
            model = p[K_MODEL]?.ifBlank { "gpt-4o-mini" } ?: "gpt-4o-mini",
        )
    }

    suspend fun watermark(ctx: Context): String {
        val p = ctx.ds.data.first()
        return p[K_WATERMARK]?.ifBlank { "@jadestar_23" } ?: "@jadestar_23"
    }

    suspend fun save(ctx: Context, key: String, base: String, model: String, watermark: String) {
        ctx.ds.edit {
            it[K_KEY] = key.trim()
            it[K_BASE] = base.trim()
            it[K_MODEL] = model.trim()
            it[K_WATERMARK] = watermark.trim()
        }
    }
}
