package com.tewodros.codeclass

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Alerts.createChannel(this)
        setContent { App() }
    }
}

@Composable
fun App() {
    val ctx = LocalContext.current
    val store = remember { Store(ctx) }
    val classes = remember { mutableStateListOf<ClassItem>().apply { addAll(store.loadClasses()) } }
    val deadlines = remember { mutableStateListOf<Deadline>().apply { addAll(store.loadDeadlines()) } }
    var dark by remember { mutableStateOf(store.dark) }
    var tab by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }

    fun rescheduleAlerts() {
        val n = Alerts.scheduleAll(ctx)
        message = if (Alerts.canScheduleExact(ctx)) {
            "Alerts are on ($n)"
        } else {
            "Alerts are on ($n), but may be a few minutes late. In phone Settings, allow \"Alarms & reminders\" for CodeClass."
        }
    }

    fun persist() {
        store.saveClasses(classes.toList())
        store.saveDeadlines(deadlines.toList())
        rescheduleAlerts()
    }

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) rescheduleAlerts()
        else message = "Notifications are not allowed. Allow them in phone Settings."
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        rescheduleAlerts()
    }

    val colors = if (dark) {
        darkColorScheme(
            primary = Color(0xFF8B8BFF), background = Color(0xFF0F1117), surface = Color(0xFF1A1D27),
            surfaceVariant = Color(0xFF232734), outline = Color(0xFF343A4D),
            onBackground = Color(0xFFECEEF5), onSurface = Color(0xFFECEEF5), onSurfaceVariant = Color(0xFF9AA0B2)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF5B5BF0), background = Color(0xFFEEF1F8), surface = Color.White,
            surfaceVariant = Color(0xFFE8EBF2), outline = Color(0xFFD5D9E4),
            onBackground = Color(0xFF1E2230), onSurface = Color(0xFF1E2230), onSurfaceVariant = Color(0xFF6B7280)
        )
    }

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            topBar = {
                Header(dark = dark, onToggleTheme = { dark = !dark; store.dark = dark })
            },
            bottomBar = {
                NavigationBar {
                    val tabs = listOf("📅" to "Timetable", "⏰" to "Deadlines", "🎓" to "Courses", "✈️" to "Telegram")
                    tabs.forEachIndexed { i, (icon, label) ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Text(icon) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                when (tab) {
                    0 -> TimetableScreen(
                        classes = classes,
                        message = message,
                        onAdd = { classes.add(it); persist() },
                        onDelete = { classes.removeAt(it); persist() }
                    )
                    1 -> DeadlinesScreen(
                        deadlines = deadlines,
                        onAdd = { deadlines.add(it); persist() },
                        onDelete = { deadlines.removeAt(it); persist() }
                    )
                    2 -> CoursesScreen()
                    else -> TelegramScreen()
                }
            }
        }
    }
}
