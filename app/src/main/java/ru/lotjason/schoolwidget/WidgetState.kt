package ru.lotjason.schoolwidget

import java.time.Instant
import java.time.ZoneId
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.roundToInt

enum class DayLineKind { PAST, CURRENT, NEXT, FUTURE }

data class DayLine(
    val number: String,
    val name: String,
    val room: String?,
    val kind: DayLineKind,
)

data class WidgetUiState(
    val configured: Boolean,
    val dayOff: Boolean,
    val refreshAt: Long,
    val badge: String = "",
    val title: String = "",
    val timeLabel: String = "",
    val room: String? = null,
    val near: Boolean = false,
    val ringFraction: Float = 0f,
    val timerText: String = "",
    val nextLabel: String = "",
    val nextSubject: String = "",
    val list: List<DayLine> = emptyList(),
    val accentHex: String = Prefs.DEFAULT_ACCENT,
    val monochrome: Boolean = false,
)

/** Короткие имена предметов, как в оригинале. */
fun subjectName(name: String): String = when (name) {
    "Обществознание" -> "Обществозн."
    "Русский язык" -> "Русский яз."
    else -> name
}

/** Для мелких подписей слишком тёмный акцент осветляется. */
fun readableAccentHex(hex: String): String {
    if (!Prefs.isValidHex(hex)) return hex
    val rgb = hex.substring(1).chunked(2).map { it.toInt(16) }
    val linear = rgb.map { n ->
        if (n <= 10) n / 3294.6 else ((n / 255.0 + 0.055) / 1.055).pow(2.4)
    }
    val luminance = 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2]
    if (luminance >= 0.33) return hex
    val lighter = rgb.map { n ->
        (n * 0.38 + 255 * 0.62).roundToInt().toString(16).padStart(2, "0")
    }
    return "#" + lighter.joinToString("")
}

private fun formatCountdown(delta: Long): String {
    val totalSeconds = maxOf(0L, ceil(delta / 1000.0).toLong())
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return if (minutes >= 60) {
        "${minutes / 60} ч ${(minutes % 60).toString().padStart(2, '0')} мин"
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

/** Всё, что нужно для отрисовки, вычисляется в чистом Kotlin и используется и приложением, и виджетом. */
fun buildUiState(
    now: Long,
    parsed: WeekData?,
    accentHex: String,
    monochrome: Boolean,
): WidgetUiState {
    if (parsed == null) {
        return WidgetUiState(
            configured = false,
            dayOff = true,
            refreshAt = now + 15 * 60_000,
            title = "Расписание",
            accentHex = accentHex,
            monochrome = monochrome,
        )
    }

    val state = schedule(now, parsed.week)
    if (state is ScheduleState.DayOff) {
        return WidgetUiState(
            configured = true,
            dayOff = true,
            refreshAt = state.refreshAt,
            title = "Выходной",
            accentHex = accentHex,
            monochrome = monochrome,
        )
    }

    val s = state as ScheduleState.Running
    val lesson = s.lessons[s.index]
    val next = s.lessons.getOrNull(s.index + 1)
    val remaining = ceil((s.refreshAt - now) / 60_000.0).toLong()
    val today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
    val sameDay = s.date == today
    val near = sameDay && remaining <= 60

    val fraction = when {
        s.active -> {
            val start = atTime(s.date, lesson.start)
            (now - start).toFloat() / (atTime(s.date, lesson.end) - start)
        }
        s.index > 0 -> {
            val previousEnd = atTime(s.date, s.lessons[s.index - 1].end)
            (now - previousEnd).toFloat() / (s.refreshAt - previousEnd)
        }
        near -> 1f - (s.refreshAt - now) / 3_600_000f
        else -> 0f
    }.coerceIn(0f, 1f)

    val badge = "УРОК ${lesson.number}"
    val timeLabel = when {
        s.active -> "до ${lesson.end}"
        sameDay -> "в ${lesson.start}"
        else -> "${WEEKDAYS[dayIndex(s.date)]} ${lesson.start}"
    }

    val nextLabel = if (next != null) {
        "Далее" + if (next.room != null) " · ${next.room}" else ""
    } else {
        "После урока"
    }
    val nextSubject = if (next != null) subjectName(next.name) else "Домой"

    val list = s.lessons.mapIndexed { position, item ->
        val kind = when {
            position < s.index -> DayLineKind.PAST
            position == s.index -> DayLineKind.CURRENT
            s.active && position == s.index + 1 -> DayLineKind.NEXT
            else -> DayLineKind.FUTURE
        }
        DayLine(item.number.toString(), subjectName(item.name), item.room, kind)
    }

    return WidgetUiState(
        configured = true,
        dayOff = false,
        refreshAt = s.refreshAt,
        badge = badge,
        title = subjectName(lesson.name),
        timeLabel = timeLabel,
        room = lesson.room,
        near = near,
        ringFraction = fraction,
        timerText = formatCountdown(s.refreshAt - now),
        nextLabel = nextLabel,
        nextSubject = nextSubject,
        list = list,
        accentHex = accentHex,
        monochrome = monochrome,
    )
}
