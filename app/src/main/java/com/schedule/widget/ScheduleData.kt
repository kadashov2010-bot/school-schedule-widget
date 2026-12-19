package com.schedule.widget

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

data class BellSlot(
    val number: Int,
    val start: LocalTime,
    val end: LocalTime
) {
    val startFormatted: String
        get() = start.format(DateTimeFormatter.ofPattern("HH:mm"))
}

enum class SubjectKind {
    REGULAR,
    RUSSIAN,
    LITERATURE
}

data class Lesson(
    val number: Int,
    val fullName: String,
    val shortName: String,
    val kind: SubjectKind = SubjectKind.REGULAR
)

data class ResolvedLesson(
    val number: Int,
    val startFormatted: String,
    val fullName: String,
    val shortName: String,
    val isCurrent: Boolean
)

data class WidgetDisplayState(
    val lessons: List<ResolvedLesson>,
    val rightLabel: String,
    val rightMain: String,
    val rightSub: String?
)

object ScheduleData {

    val bells: List<BellSlot> = listOf(
        BellSlot(1, LocalTime.of(9, 0), LocalTime.of(9, 45)),
        BellSlot(2, LocalTime.of(10, 0), LocalTime.of(10, 45)),
        BellSlot(3, LocalTime.of(11, 0), LocalTime.of(11, 45)),
        BellSlot(4, LocalTime.of(12, 0), LocalTime.of(12, 45)),
        BellSlot(5, LocalTime.of(13, 0), LocalTime.of(13, 45)),
        BellSlot(6, LocalTime.of(14, 0), LocalTime.of(14, 45)),
        BellSlot(7, LocalTime.of(15, 0), LocalTime.of(15, 45)),
        BellSlot(8, LocalTime.of(15, 50), LocalTime.of(16, 20))
    )

    val bellBoundaryTimes: List<LocalTime> = listOf(
        LocalTime.of(0, 1),
        LocalTime.of(9, 0), LocalTime.of(9, 45),
        LocalTime.of(10, 0), LocalTime.of(10, 45),
        LocalTime.of(11, 0), LocalTime.of(11, 45),
        LocalTime.of(12, 0), LocalTime.of(12, 45),
        LocalTime.of(13, 0), LocalTime.of(13, 45),
        LocalTime.of(14, 0), LocalTime.of(14, 45),
        LocalTime.of(15, 0), LocalTime.of(15, 45),
        LocalTime.of(15, 50), LocalTime.of(16, 20)
    )

    private val baseSchedule: Map<DayOfWeek, List<Lesson>> = mapOf(
        DayOfWeek.MONDAY to listOf(
            Lesson(1, "РоВ", "РоВ"),
            Lesson(2, "Алгебра", "Алгебра"),
            Lesson(3, "Химия", "Химия"),
            Lesson(4, "Физ-ра", "Физ-ра"),
            Lesson(5, "Биология", "Биология"),
            Lesson(6, "ОБЖ", "ОБЖ"),
            Lesson(7, "Английский", "Английский")
        ),
        DayOfWeek.TUESDAY to listOf(
            Lesson(1, "Русский язык", "Русский", SubjectKind.RUSSIAN),
            Lesson(2, "Русский", "Русский", SubjectKind.RUSSIAN),
            Lesson(3, "Обществознание", "Общество"),
            Lesson(4, "География", "География"),
            Lesson(5, "Физика", "Физика"),
            Lesson(6, "История", "История"),
            Lesson(7, "Вероятность", "Вероятность")
        ),
        DayOfWeek.WEDNESDAY to listOf(
            Lesson(1, "История", "История"),
            Lesson(2, "Алгебра", "Алгебра"),
            Lesson(3, "Физика", "Физика"),
            Lesson(4, "Английский", "Английский"),
            Lesson(5, "Информатика", "Инфа"),
            Lesson(6, "Геометрия", "Геометрия"),
            Lesson(7, "Литература", "Литература", SubjectKind.LITERATURE),
            Lesson(8, "ОБЖ", "ОБЖ")
        ),
        DayOfWeek.THURSDAY to listOf(
            Lesson(1, "Информатика", "Инфа"),
            Lesson(2, "Информатика", "Инфа"),
            Lesson(3, "Алгебра", "Алгебра"),
            Lesson(4, "Физика", "Физика"),
            Lesson(5, "Английский", "Английский"),
            Lesson(6, "Геометрия", "Геометрия"),
            Lesson(7, "Литература", "Литература", SubjectKind.LITERATURE),
            Lesson(8, "Билет в будущее", "БвБ")
        ),
        DayOfWeek.FRIDAY to listOf(
            Lesson(1, "Информатика", "Инфа"),
            Lesson(2, "Русский", "Русский", SubjectKind.RUSSIAN),
            Lesson(3, "Обществознание", "Общество"),
            Lesson(4, "История", "История"),
            Lesson(5, "ВПР", "ВПР"),
            Lesson(6, "Математика", "Математика"),
            Lesson(7, "Физкультура", "Физ-ра")
        )
    )

    fun nextSchoolDate(from: LocalDate): LocalDate {
        var d = from.plusDays(1)
        while (d.dayOfWeek == DayOfWeek.SATURDAY || d.dayOfWeek == DayOfWeek.SUNDAY) {
            d = d.plusDays(1)
        }
        return d
    }

    fun mondayOfWeek(date: LocalDate): LocalDate {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }

    fun mondayOfNextWeek(date: LocalDate): LocalDate {
        return date.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
    }

    private fun applyRusLitOverride(lesson: Lesson, mode: RusLitMode): Lesson {
        if (lesson.kind == SubjectKind.REGULAR || mode == RusLitMode.DEFAULT) {
            return lesson
        }
        return when (mode) {
            RusLitMode.ALL_RUSSIAN -> lesson.copy(
                fullName = "Русский язык",
                shortName = "Русский",
                kind = SubjectKind.RUSSIAN
            )
            RusLitMode.ALL_LITERATURE -> lesson.copy(
                fullName = "Литература",
                shortName = "Литература",
                kind = SubjectKind.LITERATURE
            )
            RusLitMode.SWAP -> {
                if (lesson.kind == SubjectKind.RUSSIAN) {
                    lesson.copy(
                        fullName = "Литература",
                        shortName = "Литература",
                        kind = SubjectKind.LITERATURE
                    )
                } else {
                    lesson.copy(
                        fullName = "Русский язык",
                        shortName = "Русский",
                        kind = SubjectKind.RUSSIAN
                    )
                }
            }
            RusLitMode.DEFAULT -> lesson
        }
    }

    fun lessonsForDate(date: LocalDate, prefs: WidgetPrefs): List<Lesson> {
        val raw = baseSchedule[date.dayOfWeek] ?: return emptyList()
        val activeMode = prefs.getEffectiveRusLitMode(date)
        return raw.map { applyRusLitOverride(it, activeMode) }
    }

    fun buildDisplayState(now: LocalDateTime, prefs: WidgetPrefs): WidgetDisplayState {
        val today = now.toLocalDate()
        val time = now.toLocalTime()
        val dayOfWeek = today.dayOfWeek

        // Выходные: показываем расписание на понедельник
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            val mondayDate = nextSchoolDate(today)
            val mondayLessons = lessonsForDate(mondayDate, prefs)
            val resolved = mondayLessons.map { lesson ->
                val slot = bells[lesson.number - 1]
                ResolvedLesson(
                    number = lesson.number,
                    startFormatted = slot.startFormatted,
                    fullName = lesson.fullName,
                    shortName = lesson.shortName,
                    isCurrent = false
                )
            }
            val firstName = mondayLessons.firstOrNull()?.fullName ?: "—"
            return WidgetDisplayState(
                lessons = resolved,
                rightLabel = "В понедельник",
                rightMain = firstName,
                rightSub = "1 урок в 09:00"
            )
        }

        val todayLessons = lessonsForDate(today, prefs)
        val lessonCount = todayLessons.size
        val lastSlot = bells[lessonCount - 1]

        // Определяем текущий идущий урок (если сейчас урок)
        var currentLessonNumber: Int? = null
        for (i in 0 until lessonCount) {
            val slot = bells[i]
            if (!time.isBefore(slot.start) && time.isBefore(slot.end)) {
                currentLessonNumber = slot.number
                break
            }
        }

        val resolvedLessons = todayLessons.map { lesson ->
            val slot = bells[lesson.number - 1]
            ResolvedLesson(
                number = lesson.number,
                startFormatted = slot.startFormatted,
                fullName = lesson.fullName,
                shortName = lesson.shortName,
                isCurrent = (lesson.number == currentLessonNumber)
            )
        }

        val nextDay = nextSchoolDate(today)
        val nextDayFirst = lessonsForDate(nextDay, prefs).firstOrNull()?.fullName ?: "—"
        val nextDayPrefix = if (dayOfWeek == DayOfWeek.FRIDAY) "Пн" else "Завтра"

        // 1. Утром до 09:00
        if (time.isBefore(bells[0].start)) {
            return WidgetDisplayState(
                lessons = resolvedLessons,
                rightLabel = "Следующий",
                rightMain = todayLessons[0].fullName,
                rightSub = "в 09:00"
            )
        }

        // 2. После окончания последнего урока дня
        if (!time.isBefore(lastSlot.end)) {
            return WidgetDisplayState(
                lessons = resolvedLessons,
                rightLabel = "Уроки окончены",
                rightMain = "$nextDayPrefix: $nextDayFirst",
                rightSub = "1 урок в 09:00"
            )
        }

        // 3. Во время 6-го урока (14:00–14:45) и во время обеденной перемены (14:45–15:00)
        val slot6 = bells[5]
        val slot7 = bells[6]
        if (!time.isBefore(slot6.start) && time.isBefore(slot7.start) && lessonCount >= 7) {
            val seventhLesson = todayLessons[6].fullName
            return WidgetDisplayState(
                lessons = resolvedLessons,
                rightLabel = "Следующий",
                rightMain = "Обед",
                rightSub = "далее: $seventhLesson"
            )
        }

        // 4. Во время последнего урока дня (7-го в пн/вт/пт или 8-го в ср/чт)
        if (currentLessonNumber == lessonCount) {
            return WidgetDisplayState(
                lessons = resolvedLessons,
                rightLabel = "После урока",
                rightMain = "Конец дня",
                rightSub = "$nextDayPrefix: $nextDayFirst"
            )
        }

        // 5. Во время любого другого урока (показываем следующий по номеру)
        if (currentLessonNumber != null) {
            val nextLesson = todayLessons[currentLessonNumber]
            val nextSlot = bells[currentLessonNumber]
            return WidgetDisplayState(
                lessons = resolvedLessons,
                rightLabel = "Следующий",
                rightMain = nextLesson.fullName,
                rightSub = "в ${nextSlot.startFormatted}"
            )
        }

        // 6. Во время обычной перемены (ищем ближайший урок, который еще не начался)
        for (i in 0 until lessonCount) {
            val slot = bells[i]
            if (time.isBefore(slot.start)) {
                return WidgetDisplayState(
                    lessons = resolvedLessons,
                    rightLabel = "Следующий",
                    rightMain = todayLessons[i].fullName,
                    rightSub = "в ${slot.startFormatted}"
                )
            }
        }

        return WidgetDisplayState(
            lessons = resolvedLessons,
            rightLabel = "Уроки окончены",
            rightMain = "$nextDayPrefix: $nextDayFirst",
            rightSub = "1 урок в 09:00"
        )
    }
}