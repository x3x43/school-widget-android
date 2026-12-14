package ru.lotjason.schoolwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ScheduleTest {

    private val example = """Звонки: 8:30-9:15, 9:25-10:10, 10:30-11:15, 11:35-12:20
Пн: Алгебра @204, История @15, Физ-ра, Английский @12
Вт: —, Химия @101, Музыка
Ср: Литература, География @7Б"""

    @Test
    fun parsesLessonsRoomsAndBells() {
        val week = ScheduleParser.parseWeek(example)
        assertEquals(4, week.week[1].size)
        assertEquals("Алгебра", week.week[1][0].name)
        assertEquals("204", week.week[1][0].room)
        assertEquals("08:30", week.week[1][0].start)
        assertEquals("09:15", week.week[1][0].end)

        // Тире сохраняет нумерацию: химия — второй урок.
        assertEquals("Химия", week.week[2][0].name)
        assertEquals(2, week.week[2][0].number)
        assertEquals("09:25", week.week[2][0].start)
        assertTrue(week.text.startsWith("Звонки: 08:30-09:15"))
    }

    @Test
    fun acceptsFullDayNamesAndDefaultBells() {
        val week = ScheduleParser.parseWeek("Понедельник: Математика")
        assertEquals("Математика", week.week[1][0].name)
        assertEquals(DEFAULT_BELLS, week.bellText)
    }

    @Test
    fun rejectsBadInput() {
        assertError("Неизвестный день") { ScheduleParser.parseWeek("Пн: Математика\nПн: Физика") }
        assertError("Добавьте двоеточие") { ScheduleParser.parseWeek("Пн Математика") }
        assertError("Проверьте звонок") { ScheduleParser.parseWeek("Звонки: 8:30-9:15, 25:00-26:00\nПн: Математика") }
        assertError("нет звонка") {
            ScheduleParser.parseWeek("Звонки: 8:30-9:15\nПн: Математика, Физика")
        }
    }

    @Test
    fun detectsActiveAndUpcomingLessons() {
        val week = ScheduleParser.parseWeek("Пн: Математика @204").week
        val monday = LocalDate.of(2026, 1, 5)

        val before = schedule(atTime(monday, "07:30"), week)
        assertTrue(before is ScheduleState.Running)
        val upcoming = before as ScheduleState.Running
        assertTrue(!upcoming.active)
        assertEquals(atTime(monday, "08:30"), upcoming.refreshAt)

        val during = schedule(atTime(monday, "08:45"), week) as ScheduleState.Running
        assertTrue(during.active)
        assertEquals(atTime(monday, "09:15"), during.refreshAt)
    }

    @Test
    fun showsDayOffMoreThanDayBeforeNextLesson() {
        val week = ScheduleParser.parseWeek("Пн: Математика").week
        val sunday = LocalDate.of(2026, 1, 4)
        val state = schedule(atTime(sunday, "07:00"), week)
        assertTrue(state is ScheduleState.DayOff)
    }

    private fun assertError(fragment: String, block: () -> Unit) {
        val error = try {
            block()
            null
        } catch (e: Exception) {
            e.message
        }
        assertTrue("Ожидалась ошибка с «$fragment», получено: $error", error?.contains(fragment) == true)
    }
}
