package ru.lotjason.schoolwidget.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.lotjason.schoolwidget.Prefs
import ru.lotjason.schoolwidget.WidgetUiState

private val PRESETS = listOf(
    "#69E6CD" to "Мята",
    "#78BEFF" to "Лёд",
    "#C1A5FF" to "Сирень",
    "#FF8CAB" to "Роза",
    "#FFAE75" to "Персик",
    "#FFDC78" to "Мёд",
)

@Composable
fun ColorScreen(
    initialHex: String,
    initialMono: Boolean,
    state: WidgetUiState,
    onSave: (String, Boolean) -> Unit,
    onCancel: () -> Unit,
) {
    var hex by remember { mutableStateOf(initialHex) }
    var mono by remember { mutableStateOf(initialMono) }
    val valid = Prefs.isValidHex(hex)
    val preview = state.copy(
        accentHex = if (valid) hex else initialHex,
        monochrome = mono,
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0D172C))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text("Цвет виджета", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Выберите цвет или введите свой HEX. Для контраста тёмный оттенок осветляется.",
            color = Color(0xFFC7CED8),
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(16.dp))

        WidgetPreview(preview, compact = false, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            PRESETS.forEachIndexed { index, (value, name) ->
                Box(
                    Modifier
                        .size(42.dp)
                        .background(Color(android.graphics.Color.parseColor(value)), CircleShape)
                        .clickable { hex = value; mono = false },
                    contentAlignment = Alignment.Center,
                ) {
                    if (value.equals(hex, ignoreCase = true)) {
                        Box(
                            Modifier
                                .size(10.dp)
                                .background(Color(0xFF0D172C), CircleShape),
                        )
                    }
                }
                if (index < PRESETS.lastIndex) Spacer(Modifier.width(8.dp))
            }
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = hex,
            onValueChange = { hex = it },
            label = { Text("Свой HEX") },
            singleLine = true,
            isError = !valid,
            supportingText = {
                Text(
                    if (valid) "Например, ${PRESETS[0].first}" else "Нужно шесть символов 0–9 или A–F",
                    color = if (valid) Color(0xFF69E6CD) else Color(0xFFFFB598),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Однотонный режим", color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Switch(checked = mono, onCheckedChange = { mono = it })
        }
        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = { onSave(hex, mono) },
                enabled = valid,
                modifier = Modifier.weight(1f),
            ) { Text("Сохранить") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Отмена") }
        }
    }
}
