package ai.jadestar.pocket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.*
import ai.jadestar.pocket.ui.*

private val Jade = Color(0xFF8BE9C9)
private val Ink = Color(0xFF0B0B0F)

private val DarkScheme = darkColorScheme(
    primary = Jade, background = Ink, surface = Color(0xFF141419),
    onBackground = Color(0xFFE8E8EC), onSurface = Color(0xFFE8E8EC),
    surfaceVariant = Color(0xFF1D1D24), onSurfaceVariant = Color(0xFFB8B8C0)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = DarkScheme) {
                val nav = rememberNavController()
                val items = listOf(
                    Triple("chat", "Chat", Icons.Default.Chat),
                    Triple("studio", "Studio", Icons.Default.Movie),
                    Triple("terminal", "Terminal", Icons.Default.Terminal),
                    Triple("files", "Files", Icons.Default.Folder),
                    Triple("settings", "Settings", Icons.Default.Settings),
                )
                Scaffold(
                    bottomBar = {
                        NavigationBar(containerColor = Color(0xFF101014)) {
                            val current = nav.currentBackStackEntryAsState().value?.destination?.route
                            items.forEach { (route, label, icon) ->
                                NavigationBarItem(
                                    selected = current == route,
                                    onClick = { nav.navigate(route) { launchSingleTop = true; popUpTo("chat") } },
                                    icon = { Icon(icon, label) },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                ) { pad ->
                    NavHost(nav, startDestination = "chat", Modifier.padding(pad)) {
                        composable("chat") { ChatScreen() }
                        composable("studio") { StudioScreen() }
                        composable("terminal") { TerminalScreen() }
                        composable("files") { FilesScreen() }
                        composable("settings") { SettingsScreen() }
                    }
                }
            }
        }
    }
}
