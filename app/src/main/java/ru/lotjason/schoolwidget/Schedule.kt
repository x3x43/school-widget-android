package ru.lotjason.schoolwidget

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Индексы совпадают с Date.getDay(): 0 — воскресенье. */
val WEEKDAYS = arrayOf("Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб")

const val DEFAULT_BELLS =
    "08:30-09:15, 09:25-10:10, 10:30-11:15, 11:35-12:20, " +
        "12:30-13:15, 13:25-14:10, 14:20-15:05, 15:15-16:00"

data class Bell(val start: String, val end: String)

data class Lesson(
    val name: String,
    val room: String?,
    val number: Int,
    val start: String,
    val end: String,
)

data class WeekData(
    val week: List<List<Lesson>>,
    val bellText: String,
    val text: String,
)

class ScheduleException(message: String) : IllegalArgumentException(message)

/** Парсер текста недели — порт parseWeek из оригинального сценария Scriptable. */
object ScheduleParser {
    private val fullNames = arrayOf(
        "воскресенье", "понедельник", "вторник", "среда",
        "четверг", "пятница", "суббота",
    )
    private val bellRegex =
        Regex("^([01]?\\d|2[0-3]):([0-5]\\d)\\s*[-–—]\\s*([01]?\\d|2[0-3]):([0-5]\\d)$")
    private val dashRegex = Regex("^[-–—]$")

    fun parseWeek(text: String, fallback: String = DEFAULT_BELLS): WeekData {
        val rows = arrayOfNulls<String>(7)
        var times: String? = null

        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val split = line.indexOf(':')
            if (split < 0) throw ScheduleException("Добавьте двоеточие после дня: $line")
            val key = line.substring(0, split).trim().lowercase()
            val value = line.substring(split + 1).trim()

            if (key == "звонки") {
                if (times != null) throw ScheduleException("Две строки со звонками")
                times = value
                continue
            }
            var day = WEEKDAYS.indexOfFirst { it.lowercase() == key }
            if (day < 0) day = fullNames.indexOf(key)
            if (day < 0) throw ScheduleException("Неизвестный день: $key")
            if (rows[day] != null) throw ScheduleException("${WEEKDAYS[day]}: день указан дважды")
            rows[day] = value
        }

        var previous = ""
        val bells = (times ?: fallback).split(Regex("[,;]")).mapIndexed { index, range ->
            val match = bellRegex.matchEntire(range.trim())
            if (match == null || index >= 8) {
                throw ScheduleException(
                    "Проверьте звонок №${index + 1}. До 8 интервалов в формате 8:30-9:15.",
                )
            }
            val start = match.groupValues[1].padStart(2, '0') + ":" + match.groupValues[2]
            val end = match.groupValues[3].padStart(2, '0') + ":" + match.groupValues[4]
            if (start < previous || start >= end) {
                throw ScheduleException("Проверьте порядок и длительность звонка №${index + 1}")
            }
            previous = end
            Bell(start, end)
        }

        val week = rows.mapIndexed { day, row ->
            if (row.isNullOrEmpty()) return@mapIndexed emptyList()
            val lessons = mutableListOf<Lesson>()
            row.split(Regex("[,;]")).forEachIndexed { index, item ->
                val slot = "${WEEKDAYS[day]}, урок ${index + 1}: "
                val bell = bells.getOrNull(index)
                    ?: throw ScheduleException(slot + "нет звонка")
                if (dashRegex.matches(item.trim())) return@forEachIndexed
                val parts = item.split('@').map { it.trim() }
                if (parts[0].isEmpty() || parts.size > 2 ||
                    (parts.size == 2 && parts[1].isEmpty())
                ) {
                    throw ScheduleException(slot + "введите предмет, предмет @кабинет или тире")
                }
                lessons.add(
                    Lesson(parts[0], parts.getOrNull(1), index + 1, bell.start, bell.end),
                )
            }
            lessons.toList()
        }

        if (week.none { it.isNotEmpty() }) {
            throw ScheduleException("Добавьте хотя бы один урок")
        }

        val bellText = bells.joinToString(", ") { "${it.start}-${it.end}" }
        val lines = listOf(1, 2, 3, 4, 5, 6, 0)
            .filter { rows[it] != null && rows[it]!!.isNotEmpty() }
            .map { "${WEEKDAYS[it]}: ${rows[it]}" }
        val text = (listOf("Звонки: $bellText") + lines).joinToString("\n")
        return WeekData(week, bellText, text)
    }
}

sealed class ScheduleState {
    data class DayOff(val refreshAt: Long) : ScheduleState()

    data class Running(
        val date: LocalDate,
        val lessons: List<Lesson>,
        val index: Int,
        val active: Boolean,
        val refreshAt: Long,
    ) : ScheduleState()
}

fun atTime(day: LocalDate, clock: String): Long =
    day.atTime(LocalTime.parse(clock)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun dayIndex(date: LocalDate): Int = date.dayOfWeek.value % 7

/** Порт schedule(): после последнего звонка поиск продолжается до ближайшего учебного дня. */
fun schedule(now: Long, week: List<List<Lesson>>): ScheduleState {
    var day = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
    repeat(8) {
        val lessons = week[dayIndex(day)]
        val index = lessons.indexOfFirst { now < atTime(day, it.end) }
        if (index >= 0) {
            val lesson = lessons[index]
            val start = atTime(day, lesson.start)
            val showAfter = start - 24L * 60L * 60L * 1000L
            if (now <= showAfter) return ScheduleState.DayOff(showAfter + 1000)
            val active = now >= start
            val refresh = if (active) atTime(day, lesson.end) else start
            return ScheduleState.Running(day, lessons, index, active, refresh)
        }
        day = day.plusDays(1)
    }
    return ScheduleState.DayOff(now + 60_000)
}
