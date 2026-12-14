package ru.lotjason.schoolwidget

import android.content.Context

/** Локальное хранилище. Расписание и настройки не уходят в сеть. */
class Prefs(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("school-widget-v1", Context.MODE_PRIVATE)

    var weekText: String
        get() = prefs.getString("week", "") ?: ""
        set(value) = prefs.edit().putString("week", value).apply()

    var accent: String
        get() {
            val value = prefs.getString("accent", DEFAULT_ACCENT) ?: DEFAULT_ACCENT
            return if (isValidHex(value)) value else DEFAULT_ACCENT
        }
        set(value) = prefs.edit().putString("accent", value).apply()

    var monochrome: Boolean
        get() = prefs.getBoolean("monochrome", false)
        set(value) = prefs.edit().putBoolean("monochrome", value).apply()

    fun parsedWeek(): WeekData? {
        val text = weekText
        if (text.isBlank()) return null
        return try {
            ScheduleParser.parseWeek(text)
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        const val DEFAULT_ACCENT = "#69E6CD"

        fun isValidHex(value: String): Boolean =
            Regex("^#[0-9a-fA-F]{6}$").matches(value)
    }
}
