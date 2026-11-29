package ai.jadestar.pocket.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.jadestar.pocket.agent.AgentBrain
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed class Msg {
    data class User(val text: String) : Msg()
    data class Agent(val text: String, val streaming: Boolean = false) : Msg()
    data class Tool(val name: String, val detail: String, val ok: Boolean = true) : Msg()
}

@Composable
fun ChatScreen() {
    val ctx = LocalContext.current
    val msgs = remember { mutableStateListOf<Msg>(
        Msg.Agent("JADE online. Drop your API key in Settings and I'm actually awake.")
    ) }
    val history = remember { mutableStateListOf<AgentBrain.Turn>() }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    fun send() {
        val t = input.trim()
        if (t.isEmpty() || busy) return
        input = ""
        busy = true
        msgs.add(Msg.User(t))
        history.add(AgentBrain.Turn("user", t))
        scope.launch {
            msgs.add(Msg.Tool("think", "llm round-trip…"))
            val reply = AgentBrain.chat(ctx, history)
            history.add(AgentBrain.Turn("assistant", reply))
            msgs.add(Msg.Agent("", streaming = true))
            val idx = msgs.lastIndex
            // typewriter (fake-stream; real SSE streaming lands with the workshop bridge)
            var i = 0
            while (i < reply.length) {
                i = minOf(reply.length, i + 3)
                msgs[idx] = Msg.Agent(reply.take(i), streaming = i < reply.length)
                listState.animateScrollToItem(msgs.lastIndex)
                delay(8)
            }
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(msgs) { m ->
                when (m) {
                    is Msg.User -> Row(Modifier.fillMaxWidth(), Arrangement.End) {
                        Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(14.dp)) {
                            Text(m.text, Modifier.padding(10.dp, 8.dp))
                        }
                    }
                    is Msg.Agent -> Surface(color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp)) {
                        Text(m.text + if (m.streaming) " ▍" else "", Modifier.padding(10.dp, 8.dp))
                    }
                    is Msg.Tool -> Surface(color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp)) {
                        Row(Modifier.padding(10.dp, 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Build, null, tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("${m.name} · ${m.detail}",
                                fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("tell jade what to make…") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }),
                singleLine = true
            )
            IconButton(onClick = { send() }) {
                Icon(Icons.Default.Send, "send", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
