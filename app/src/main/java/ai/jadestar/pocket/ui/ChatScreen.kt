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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed class Msg {
    data class User(val text: String) : Msg()
    data class Agent(val text: String, val streaming: Boolean = false) : Msg()
    data class Tool(val name: String, val detail: String, val ok: Boolean = true) : Msg()
}

@Composable
fun ChatScreen() {
    val msgs = remember { mutableStateListOf<Msg>(
        Msg.Agent("JADE online. Workshop status: not installed yet — grab the modules in Settings, then we cook.")
    ) }
    var input by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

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
                keyboardActions = KeyboardActions(onSend = {
                    val t = input.trim()
                    if (t.isNotEmpty()) {
                        msgs.add(Msg.User(t)); input = ""
                        scope.launch {
                            // P0 stub: echo agent; P2 wires the real tool loop
                            msgs.add(Msg.Tool("plan", "blueprint stub"))
                            msgs.add(Msg.Agent("", streaming = true))
                            val reply = "heard: \"$t\". Agent core lands in P2 — for now the Workshop terminal is live if you want to poke around."
                            val idx = msgs.lastIndex
                            for (i in 1..reply.length) {
                                msgs[idx] = Msg.Agent(reply.take(i), streaming = i < reply.length)
                                listState.animateScrollToItem(msgs.lastIndex)
                                delay(6)
                            }
                        }
                    }
                }),
                singleLine = true
            )
            IconButton(onClick = {
                val t = input.trim()
                if (t.isNotEmpty()) { msgs.add(Msg.User(t)); input = "" }
            }) { Icon(Icons.Default.Send, "send", tint = MaterialTheme.colorScheme.primary) }
        }
    }
}
