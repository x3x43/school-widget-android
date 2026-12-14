package ru.lotjason.schoolwidget.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.lotjason.schoolwidget.WidgetUiState

@Composable
fun MenuScreen(
    state: WidgetUiState,
    onColor: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onToggleMono: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0D172C))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text("Расписание", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Добавьте виджет: удерживайте свободное место на экране → «Виджеты» → «Расписание».",
            color = Color(0xFFC7CED8),
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(18.dp))

        WidgetPreview(state, compact = false, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        WidgetPreview(state, compact = true, modifier = Modifier.width(120.dp))
        Spacer(Modifier.height(22.dp))

        MenuRow("Изменить расписание", "Неделя и звонки", onEdit)
        MenuRow("Изменить цвет", "Палитра и свой HEX", onColor)
        MenuRow(
            if (state.monochrome) "Включить цвет" else "Однотонный режим",
            "Оформление виджета",
            onToggleMono,
        )
        MenuRow("Скопировать неделю", "Отправить одноклассникам", onCopy)
        MenuRow("Закрыть", "На главный экран", onClose)
    }
}

@Composable
private fun MenuRow(title: String, hint: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
    ) {
        Text(title, color = Color.White, fontSize = 17.sp)
        Spacer(Modifier.height(2.dp))
        Text(hint, color = Color(0xFF69E6CD), fontSize = 12.sp)
        Divider(color = Color(0xFF245270), thickness = 1.dp)
    }
}
