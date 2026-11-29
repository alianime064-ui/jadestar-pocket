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
    private const val DEFAULT_KEY = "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"
    private val K_WATERMARK = stringPreferencesKey("watermark")

    suspend fun load(ctx: Context): Brain {
        val p = ctx.ds.data.first()
        return Brain(
            apiKey = p[K_KEY]?.ifBlank { DEFAULT_KEY } ?: DEFAULT_KEY,
            apiBase = p[K_BASE]?.ifBlank { "https://integrate.api.nvidia.com/v1" } ?: "https://integrate.api.nvidia.com/v1",
            model = p[K_MODEL]?.ifBlank { "nvidia/nemotron-3.5-bolt-e4b" } ?: "nvidia/nemotron-3.5-bolt-e4b",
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
