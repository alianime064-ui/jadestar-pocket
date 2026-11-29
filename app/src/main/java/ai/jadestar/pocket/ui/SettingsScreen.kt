package ai.jadestar.pocket.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.jadestar.pocket.data.Settings
import ai.jadestar.pocket.workshop.Workshop
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var apiKey by remember { mutableStateOf("") }
    var apiBase by remember { mutableStateOf("https://api.openai.com/v1") }
    var model by remember { mutableStateOf("gpt-4o-mini") }
    var watermark by remember { mutableStateOf("@jadestar_23") }
    var saved by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val b = Settings.load(ctx)
        apiKey = b.apiKey; apiBase = b.apiBase; model = b.model
        watermark = Settings.watermark(ctx)
        status = Workshop.status(ctx)
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("SETTINGS", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(value = apiKey, onValueChange = { apiKey = it; saved = false },
            label = { Text("LLM API key") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = apiBase, onValueChange = { apiBase = it; saved = false },
            label = { Text("API base URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            supportingText = { Text("OpenAI https://api.openai.com/v1 · OpenRouter https://openrouter.ai/api/v1 · Gemini https://generativelanguage.googleapis.com/v1beta/openai") })
        OutlinedTextField(value = model, onValueChange = { model = it; saved = false },
            label = { Text("Model") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = watermark, onValueChange = { watermark = it; saved = false },
            label = { Text("Watermark (Profile 1, final op)") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true)

        Button(onClick = {
            scope.launch { Settings.save(ctx, apiKey, apiBase, model, watermark); saved = true }
        }) { Text(if (saved) "Saved ✓" else "Save") }
        Text("Keys stay on-device (app-private DataStore). Offline brain lands in P4.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        HorizontalDivider()
        Text("WORKSHOP MODULES", style = MaterialTheme.typography.titleMedium)
        Text(status, fontFamily = FontFamily.Monospace, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary)
        Button(onClick = { scope.launch { Workshop.install(ctx) { s -> status = s } } }) {
            Text("Install / repair workshop")
        }

        HorizontalDivider()
        Text("SKILLS LOADED", style = MaterialTheme.typography.titleMedium)
        val skillNames = remember {
            ctx.assets.list("skills")?.sorted()?.joinToString("\n") ?: "none"
        }
        Text(skillNames, fontFamily = FontFamily.Monospace, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
