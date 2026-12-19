package com.schedule.widget

import java.time.DayOfWeek
import java.time.Duration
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

data class LaterLessonItem(
    val number: Int,
    val shortName: String,
    val startFormatted: String,
    val room: String?
)

data class WidgetDisplayState(
    val laterItems: List<LaterLessonItem>,
    val laterEmptyText: String,
    val nextLabel: String,
    val nextTitle: String,
    val nextMeta: String?,
    val afterLabel: String,
    val afterTitle: String,
    val afterMeta: String?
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
        LocalTime.of(8, 0),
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
            Lesson(1, "Разговоры о важном", "Разговоры о важном"),
            Lesson(2, "Алгебра", "Алгебра"),
            Lesson(3, "Химия", "Химия"),
            Lesson(4, "Физкультура", "Физкультура"),
            Lesson(5, "Биология", "Биология"),
            Lesson(6, "ОБЖ", "ОБЖ"),
            Lesson(7, "Английский", "Английский")
        ),
        DayOfWeek.TUESDAY to listOf(
            Lesson(1, "Русский язык", "Русский язык", SubjectKind.RUSSIAN),
            Lesson(2, "Русский язык", "Русский язык", SubjectKind.RUSSIAN),
            Lesson(3, "Обществознание", "Обществознание"),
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
            Lesson(5, "Информатика", "Информатика"),
            Lesson(6, "Геометрия", "Геометрия"),
            Lesson(7, "Литература", "Литература", SubjectKind.LITERATURE),
            Lesson(8, "ОБЖ", "ОБЖ")
        ),
        DayOfWeek.THURSDAY to listOf(
            Lesson(1, "Информатика", "Информатика"),
            Lesson(2, "Информатика", "Информатика"),
            Lesson(3, "Алгебра", "Алгебра"),
            Lesson(4, "Физика", "Физика"),
            Lesson(5, "Английский", "Английский"),
            Lesson(6, "Геометрия", "Геометрия"),
            Lesson(7, "Литература", "Литература", SubjectKind.LITERATURE),
            Lesson(8, "Билет в будущее", "Билет в будущее")
        ),
        DayOfWeek.FRIDAY to listOf(
            Lesson(1, "Информатика", "Информатика"),
            Lesson(2, "Русский язык", "Русский язык", SubjectKind.RUSSIAN),
            Lesson(3, "Обществознание", "Обществознание"),
            Lesson(4, "История", "История"),
            Lesson(5, "ВПР", "ВПР"),
            Lesson(6, "Математика", "Математика"),
            Lesson(7, "Физкультура", "Физкультура")
        )
    )

    private val schoolDays = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY
    )

    private fun detectSubjectKind(name: String): SubjectKind {
        val lower = name.lowercase()
        return when {
            lower.contains("русск") -> SubjectKind.RUSSIAN
            lower.contains("литератур") -> SubjectKind.LITERATURE
            else -> SubjectKind.REGULAR
        }
    }

    private fun rawLessonsForDay(day: DayOfWeek, prefs: WidgetPrefs): List<Lesson> {
        if (prefs.hasCustomDaySchedule(day)) {
            val slots = prefs.getCustomDaySlots(day)
            val result = mutableListOf<Lesson>()
            for (i in slots.indices) {
                val name = slots[i].trim()
                if (name.isNotEmpty()) {
                    result.add(
                        Lesson(
                            number = i + 1,
                            fullName = name,
                            shortName = name,
                            kind = detectSubjectKind(name)
                        )
                    )
                }
            }
            return result
        }
        return baseSchedule[day] ?: emptyList()
    }

    fun getDaySlotsForEditor(day: DayOfWeek, prefs: WidgetPrefs): List<String> {
        if (prefs.hasCustomDaySchedule(day)) {
            return prefs.getCustomDaySlots(day)
        }
        val byNumber = (baseSchedule[day] ?: emptyList()).associateBy { it.number }
        return (1..8).map { slot -> byNumber[slot]?.shortName.orEmpty() }
    }

    fun getAllSubjectKeys(prefs: WidgetPrefs): List<String> {
        return schoolDays
            .flatMap { day -> rawLessonsForDay(day, prefs) }
            .map { it.shortName }
            .distinct()
            .sorted()
    }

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
                shortName = "Русский язык",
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
                        shortName = "Русский язык",
                        kind = SubjectKind.RUSSIAN
                    )
                }
            }
            RusLitMode.DEFAULT -> lesson
        }
    }

    fun lessonsForDate(date: LocalDate, prefs: WidgetPrefs): List<Lesson> {
        val raw = rawLessonsForDay(date.dayOfWeek, prefs)
        val activeMode = prefs.getEffectiveRusLitMode(date)
        return raw.map { applyRusLitOverride(it, activeMode) }
    }

    private fun slotFor(lesson: Lesson): BellSlot {
        return bells[(lesson.number - 1).coerceIn(0, bells.lastIndex)]
    }

    private fun formatMinutesPhrase(minutes: Long): String {
        val m = minutes.coerceAtLeast(1)
        val mod100 = (m % 100).toInt()
        val mod10 = (m % 10).toInt()
        val word = when {
            mod100 in 11..14 -> "минут"
            mod10 == 1 -> "минуту"
            mod10 in 2..4 -> "минуты"
            else -> "минут"
        }
        return "через $m $word"
    }

    private fun minutesBetween(from: LocalTime, to: LocalTime): Long {
        val seconds = Duration.between(from, to).seconds
        if (seconds <= 0) return 0
        return (seconds + 59) / 60
    }

    private fun formatNextMeta(timeText: String, room: String?): String {
        return if (!room.isNullOrBlank()) "$timeText · каб. $room" else timeText
    }

    private fun formatAfterMeta(room: String?, startTime: String): String {
        return if (!room.isNullOrBlank()) "кабинет $room, $startTime" else startTime
    }

    private fun takeLaterItems(
        lessons: List<Lesson>,
        fromIndex: Int,
        prefs: WidgetPrefs
    ): List<LaterLessonItem> {
        if (fromIndex >= lessons.size) return emptyList()
        val endIndex = minOf(fromIndex + 3, lessons.size)
        return lessons.subList(fromIndex, endIndex).map { lesson ->
            LaterLessonItem(
                number = lesson.number,
                shortName = lesson.shortName,
                startFormatted = slotFor(lesson).startFormatted,
                room = prefs.getRoom(lesson.shortName)
            )
        }
    }

    private fun buildNextDayState(
        nextDayLabel: String,
        lessons: List<Lesson>,
        prefs: WidgetPrefs
    ): WidgetDisplayState {
        val first = lessons.getOrNull(0)
        val second = lessons.getOrNull(1)
        val firstRoom = first?.let { prefs.getRoom(it.shortName) }
        val secondRoom = second?.let { prefs.getRoom(it.shortName) }

        return WidgetDisplayState(
            laterItems = takeLaterItems(lessons, 1, prefs),
            laterEmptyText = "Уроков нет",
            nextLabel = nextDayLabel,
            nextTitle = first?.fullName ?: "Нет уроков",
            nextMeta = first?.let { formatNextMeta("в ${slotFor(it).startFormatted}", firstRoom) },
            afterLabel = "После",
            afterTitle = second?.fullName ?: "Конец дня",
            afterMeta = second?.let { formatAfterMeta(secondRoom, slotFor(it).startFormatted) }
        )
    }

    fun buildDisplayState(now: LocalDateTime, prefs: WidgetPrefs): WidgetDisplayState {
        val today = now.toLocalDate()
        val time = now.toLocalTime()
        val dayOfWeek = today.dayOfWeek

        // Выходные: показываем понедельник
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            val mondayLessons = lessonsForDate(nextSchoolDate(today), prefs)
            return buildNextDayState("В понедельник", mondayLessons, prefs)
        }

        val todayLessons = lessonsForDate(today, prefs)
        val nextDay = nextSchoolDate(today)
        val nextDayLessons = lessonsForDate(nextDay, prefs)
        val nextDayLabel = if (dayOfWeek == DayOfWeek.FRIDAY) "В понедельник" else "Завтра"

        if (todayLessons.isEmpty()) {
            return buildNextDayState(nextDayLabel, nextDayLessons, prefs)
        }

        val lessonCount = todayLessons.size
        val firstSlot = slotFor(todayLessons.first())
        val lastSlot = slotFor(todayLessons.last())

        // 1. После окончания последнего урока дня
        if (!time.isBefore(lastSlot.end)) {
            return buildNextDayState(nextDayLabel, nextDayLessons, prefs)
        }

        // 2. Утром до начала первого урока
        if (time.isBefore(firstSlot.start)) {
            val first = todayLessons[0]
            val second = todayLessons.getOrNull(1)
            val mins = minutesBetween(time, firstSlot.start)
            val timePart = if (mins <= 60) formatMinutesPhrase(mins) else "в ${firstSlot.startFormatted}"

            return WidgetDisplayState(
                laterItems = takeLaterItems(todayLessons, 1, prefs),
                laterEmptyText = "Уроков больше нет",
                nextLabel = "Следующий",
                nextTitle = first.fullName,
                nextMeta = formatNextMeta(timePart, prefs.getRoom(first.shortName)),
                afterLabel = "После",
                afterTitle = second?.fullName ?: "Конец дня",
                afterMeta = second?.let { formatAfterMeta(prefs.getRoom(it.shortName), slotFor(it).startFormatted) }
            )
        }

        // Определяем текущий идущий урок
        var currentIndex: Int? = null
        for (i in 0 until lessonCount) {
            val slot = slotFor(todayLessons[i])
            if (!time.isBefore(slot.start) && time.isBefore(slot.end)) {
                currentIndex = i
                break
            }
        }

        // 3. Во время 6-го урока (14:00–14:45), если после него ещё есть уроки -> следующий Обед
        if (currentIndex != null && todayLessons[currentIndex].number == 6 && currentIndex + 1 < lessonCount) {
            val slot6 = slotFor(todayLessons[currentIndex])
            val afterLunchLesson = todayLessons[currentIndex + 1]
            val minsToLunch = minutesBetween(time, slot6.end)
            return WidgetDisplayState(
                laterItems = takeLaterItems(todayLessons, currentIndex + 1, prefs),
                laterEmptyText = "Уроков больше нет",
                nextLabel = "Следующий",
                nextTitle = "Обед",
                nextMeta = formatMinutesPhrase(minsToLunch),
                afterLabel = "После",
                afterTitle = afterLunchLesson.fullName,
                afterMeta = formatAfterMeta(prefs.getRoom(afterLunchLesson.shortName), slotFor(afterLunchLesson).startFormatted)
            )
        }

        // 4. Во время последнего урока дня
        if (currentIndex == lessonCount - 1) {
            val minsToEnd = minutesBetween(time, lastSlot.end)
            val nextFirst = nextDayLessons.firstOrNull()
            return WidgetDisplayState(
                laterItems = emptyList(),
                laterEmptyText = "Последний урок",
                nextLabel = "После урока",
                nextTitle = "Конец дня",
                nextMeta = formatMinutesPhrase(minsToEnd),
                afterLabel = nextDayLabel,
                afterTitle = nextFirst?.fullName ?: "—",
                afterMeta = nextFirst?.let {
                    formatAfterMeta(prefs.getRoom(it.shortName), slotFor(it).startFormatted)
                }
            )
        }

        // 5. Индекс следующего урока (во время урока или перемены)
        val nextIndex: Int = if (currentIndex != null) {
            currentIndex + 1
        } else {
            (0 until lessonCount).firstOrNull { time.isBefore(slotFor(todayLessons[it]).start) } ?: lessonCount
        }

        if (nextIndex >= lessonCount) {
            return buildNextDayState(nextDayLabel, nextDayLessons, prefs)
        }

        val nextLesson = todayLessons[nextIndex]
        val nextSlot = slotFor(nextLesson)
        val minsToNext = minutesBetween(time, nextSlot.start)

        val afterIndex = nextIndex + 1
        val afterLesson = todayLessons.getOrNull(afterIndex)

        return WidgetDisplayState(
            laterItems = takeLaterItems(todayLessons, afterIndex, prefs),
            laterEmptyText = "Уроков больше нет",
            nextLabel = "Следующий",
            nextTitle = nextLesson.fullName,
            nextMeta = formatNextMeta(formatMinutesPhrase(minsToNext), prefs.getRoom(nextLesson.shortName)),
            afterLabel = "После",
            afterTitle = afterLesson?.fullName ?: "Конец дня",
            afterMeta = afterLesson?.let {
                formatAfterMeta(prefs.getRoom(it.shortName), slotFor(it).startFormatted)
            }
        )
    }
}