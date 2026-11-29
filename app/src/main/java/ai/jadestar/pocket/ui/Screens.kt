package ai.jadestar.pocket.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.jadestar.pocket.workshop.Workshop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun TerminalScreen() {
    val ctx = LocalContext.current
    var out by remember { mutableStateOf("jadestar pocket workshop — P0\n$ ") }
    var cmd by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    LaunchedEffect(out) { scroll.animateScrollTo(scroll.maxValue) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(10.dp)) {
        SelectionContainer {
            Text(out, fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f).verticalScroll(scroll))
        }
        OutlinedTextField(
            value = cmd, onValueChange = { cmd = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("$ ", fontFamily = FontFamily.Monospace) },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                imeAction = androidx.compose.ui.text.input.ImeAction.Go),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onGo = {
                val c = cmd.trim()
                if (c.isEmpty()) return@KeyboardActions
                cmd = ""
                scope.launch {
                    out += "$c\n"
                    val r = withContext(Dispatchers.IO) { Workshop.exec(ctx, c) }
                    out += r + "\n$ "
                }
            }),
            singleLine = true
        )
    }
}

@Composable
fun StudioScreen() {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        Text("STUDIO", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("Timeline lands in P1 — composer renders will appear here as segment blocks with waveform and per-segment tweak sheets.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium) {
            Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("preview surface", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun FilesScreen() {
    val ctx = LocalContext.current
    val files = remember { mutableStateListOf<File>() }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val dir = ctx.filesDir
            files.clear()
            dir.walkTopDown().filter { it.isFile }.take(200).forEach { files.add(it) }
        }
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        Text("FILES", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(files) { f ->
                Text("${f.relativeTo(ctx.filesDir)}  ·  ${f.length() / 1024} KB",
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}

@Composable
fun SettingsScreen() {
    val ctx = LocalContext.current
    var apiKey by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(Workshop.status(ctx)) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("SETTINGS", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(value = apiKey, onValueChange = { apiKey = it },
            label = { Text("LLM API key (OpenAI-compatible / Anthropic / Gemini)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("Keys stay on-device (app-private storage). Offline on-device brain lands in P4.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        HorizontalDivider()
        Text("WORKSHOP MODULES", style = MaterialTheme.typography.titleMedium)
        Text(status, fontFamily = FontFamily.Monospace, fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary)
        Button(onClick = {
            scope.launch {
                Workshop.install(ctx) { s -> status = s }
            }
        }) { Text("Install / repair workshop") }
        Text("Downloads: Debian rootfs (~1.2GB) · ffmpeg full (~300MB) · python+numpy+PIL (~600MB). Wifi recommended.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
