package ru.lotjason.schoolwidget.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.lotjason.schoolwidget.ScheduleParser

private const val EXAMPLE = """Звонки: 8:30-9:15, 9:25-10:10, 10:30-11:15, 11:35-12:20
Пн: Алгебра @204, История @15, Физ-ра, Английский @12
Вт: —, Химия @101, Музыка
Ср: Литература, География @7Б
Чт: Русский язык, Алгебра, ИЗО
Пт: Биология @112, Геометрия @204"""

@Composable
fun EditorScreen(
    initial: String,
    onSave: (String) -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    var text by remember { mutableStateOf(initial) }
    val result = remember(text) {
        try {
            ScheduleParser.parseWeek(text) to null
        } catch (error: Exception) {
            null to (error.message ?: "Ошибка в расписании")
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0D172C))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text(
            "Моя неделя",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Вставьте всю неделю или заполните дни по одному. Предметы через запятую, " +
                "кабинет после @, окно — тире. Каждое сохранение заменяет всю неделю.",
            color = Color(0xFFC7CED8),
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Пн: Алгебра @204, —, Физика",
            color = Color(0xFF69E6CD),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Расписание") },
            minLines = 12,
            maxLines = 12,
            textStyle = TextStyle(fontSize = 14.sp),
            isError = result.second != null,
            supportingText = {
                val message = result.second ?: run {
                    val days = result.first!!.week.count { it.isNotEmpty() }
                    val lessons = result.first!!.week.sumOf { it.size }
                    "Дней: $days · Уроков: $lessons"
                }
                Text(
                    message,
                    color = if (result.second != null) Color(0xFFFFB598) else Color(0xFF69E6CD),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedButton(onClick = { text = EXAMPLE }) { Text("Пример") }
            Spacer(Modifier.width(8.dp))
            if (onCancel != null) {
                OutlinedButton(onClick = onCancel) { Text("Отмена") }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { result.first?.let { onSave(it.text) } },
            enabled = result.first != null,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Сохранить")
        }
    }
}
