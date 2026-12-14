package ru.lotjason.schoolwidget

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.lotjason.schoolwidget.ui.ColorScreen
import ru.lotjason.schoolwidget.ui.EditorScreen
import ru.lotjason.schoolwidget.ui.MenuScreen
import ru.lotjason.schoolwidget.widget.refreshWidgets
import ru.lotjason.schoolwidget.widget.scheduleWidgetRefresh

private enum class Screen { MENU, EDITOR, COLOR }

class MainActivity : ComponentActivity() {

    private lateinit var prefs: Prefs

    private fun currentState(): WidgetUiState = buildUiState(
        now = System.currentTimeMillis(),
        parsed = prefs.parsedWeek(),
        accentHex = prefs.accent,
        monochrome = prefs.monochrome,
    )

    private fun reschedule() {
        val now = System.currentTimeMillis()
        scheduleWidgetRefresh(this, currentState().refreshAt - now)
    }

    private fun applyChanges() {
        reschedule()
        lifecycleScope.launch { refreshWidgets(this@MainActivity) }
    }

    private fun copyWeek() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Расписание", prefs.weekText))
        Toast.makeText(this, "Неделя и звонки скопированы", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF69E6CD),
                    background = Color(0xFF0D172C),
                    surface = Color(0xFF142845),
                ),
            ) {
                AppScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::prefs.isInitialized) {
            applyChanges()
        }
    }

    @Composable
    private fun AppScreen() {
        var screen by remember {
            mutableStateOf(if (prefs.weekText.isBlank()) Screen.EDITOR else Screen.MENU)
        }
        var tick by remember { mutableIntStateOf(0) }

        LaunchedEffect(Unit) {
            while (true) {
                delay(30_000)
                tick++
            }
        }

        @Suppress("UNUSED_VARIABLE")
        val time = tick

        val state = remember(tick) { currentState() }

        when (screen) {
            Screen.EDITOR -> EditorScreen(
                initial = prefs.weekText,
                onSave = { text ->
                    prefs.weekText = text
                    screen = Screen.MENU
                    applyChanges()
                },
                onCancel = if (prefs.weekText.isNotBlank()) ({ screen = Screen.MENU }) else null,
            )

            Screen.COLOR -> ColorScreen(
                initialHex = prefs.accent,
                initialMono = prefs.monochrome,
                state = state,
                onSave = { hex, mono ->
                    prefs.accent = hex
                    prefs.monochrome = mono
                    screen = Screen.MENU
                    applyChanges()
                },
                onCancel = { screen = Screen.MENU },
            )

            Screen.MENU -> MenuScreen(
                state = state,
                onColor = { screen = Screen.COLOR },
                onEdit = { screen = Screen.EDITOR },
                onCopy = { copyWeek() },
                onToggleMono = {
                    prefs.monochrome = !prefs.monochrome
                    applyChanges()
                },
                onClose = { finish() },
            )
        }
    }
}
