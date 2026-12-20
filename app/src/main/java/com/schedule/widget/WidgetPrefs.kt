package com.schedule.widget

import android.content.Context
import android.content.SharedPreferences
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

enum class GlassStyle {
    FROSTED,
    LIQUID
}

enum class TextColorMode {
    ADAPTIVE,
    WHITE,
    BLACK
}

enum class RusLitMode(val title: String) {
    DEFAULT("По расписанию"),
    ALL_RUSSIAN("Русский язык"),
    ALL_LITERATURE("Литература"),
    SWAP("Поменять местами (Рус ↔ Лит)")
}

class WidgetPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("schedule_widget_prefs", Context.MODE_PRIVATE)

    var widgetTheme: WidgetTheme
        get() = runCatching {
            WidgetTheme.valueOf(prefs.getString(KEY_WIDGET_THEME, WidgetTheme.ORANGE.name)!!)
        }.getOrDefault(WidgetTheme.ORANGE)
        set(value) = prefs.edit().putString(KEY_WIDGET_THEME, value.name).apply()

    var glassStyle: GlassStyle
        get() = runCatching {
            GlassStyle.valueOf(prefs.getString(KEY_GLASS_STYLE, GlassStyle.FROSTED.name)!!)
        }.getOrDefault(GlassStyle.FROSTED)
        set(value) = prefs.edit().putString(KEY_GLASS_STYLE, value.name).apply()

    var textColorMode: TextColorMode
        get() = runCatching {
            TextColorMode.valueOf(prefs.getString(KEY_TEXT_COLOR, TextColorMode.ADAPTIVE.name)!!)
        }.getOrDefault(TextColorMode.ADAPTIVE)
        set(value) = prefs.edit().putString(KEY_TEXT_COLOR, value.name).apply()

    var opacityPercent: Int
        get() = prefs.getInt(KEY_OPACITY, 45).coerceIn(0, 100)
        set(value) = prefs.edit().putInt(KEY_OPACITY, value.coerceIn(0, 100)).apply()

    // Раздельные размеры шрифта в виджете (в sp, от 6 до 48)
    var sizeLaterHeaderSp: Int
        get() = prefs.getInt(KEY_SIZE_LATER_HEADER, DEFAULT_LATER_HEADER_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_LATER_HEADER, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    var sizeLaterTitleSp: Int
        get() = prefs.getInt(KEY_SIZE_LATER_TITLE, DEFAULT_LATER_TITLE_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_LATER_TITLE, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    var sizeLaterSubSp: Int
        get() = prefs.getInt(KEY_SIZE_LATER_SUB, DEFAULT_LATER_SUB_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_LATER_SUB, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    var sizeNextLabelSp: Int
        get() = prefs.getInt(KEY_SIZE_NEXT_LABEL, DEFAULT_NEXT_LABEL_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_NEXT_LABEL, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    var sizeNextTitleSp: Int
        get() = prefs.getInt(KEY_SIZE_NEXT_TITLE, DEFAULT_NEXT_TITLE_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_NEXT_TITLE, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    var sizeNextMetaSp: Int
        get() = prefs.getInt(KEY_SIZE_NEXT_META, DEFAULT_NEXT_META_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_NEXT_META, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    var sizeAfterLabelSp: Int
        get() = prefs.getInt(KEY_SIZE_AFTER_LABEL, DEFAULT_AFTER_LABEL_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_AFTER_LABEL, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    var sizeAfterTitleSp: Int
        get() = prefs.getInt(KEY_SIZE_AFTER_TITLE, DEFAULT_AFTER_TITLE_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_AFTER_TITLE, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    var sizeAfterMetaSp: Int
        get() = prefs.getInt(KEY_SIZE_AFTER_META, DEFAULT_AFTER_META_SP).coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)
        set(value) = prefs.edit().putInt(KEY_SIZE_AFTER_META, value.coerceIn(MIN_TEXT_SIZE_SP, MAX_TEXT_SIZE_SP)).apply()

    fun resetTextSizes() {
        prefs.edit()
            .putInt(KEY_SIZE_LATER_HEADER, DEFAULT_LATER_HEADER_SP)
            .putInt(KEY_SIZE_LATER_TITLE, DEFAULT_LATER_TITLE_SP)
            .putInt(KEY_SIZE_LATER_SUB, DEFAULT_LATER_SUB_SP)
            .putInt(KEY_SIZE_NEXT_LABEL, DEFAULT_NEXT_LABEL_SP)
            .putInt(KEY_SIZE_NEXT_TITLE, DEFAULT_NEXT_TITLE_SP)
            .putInt(KEY_SIZE_NEXT_META, DEFAULT_NEXT_META_SP)
            .putInt(KEY_SIZE_AFTER_LABEL, DEFAULT_AFTER_LABEL_SP)
            .putInt(KEY_SIZE_AFTER_TITLE, DEFAULT_AFTER_TITLE_SP)
            .putInt(KEY_SIZE_AFTER_META, DEFAULT_AFTER_META_SP)
            .apply()
    }

    // Пользовательское расписание по дням недели (слоты 1..8)
    fun hasCustomDaySchedule(day: DayOfWeek): Boolean {
        return prefs.getBoolean("$KEY_CUSTOM_DAY_FLAG${day.value}", false)
    }

    fun getCustomDaySlots(day: DayOfWeek): List<String> {
        return (1..8).map { slot ->
            prefs.getString("$KEY_CUSTOM_SLOT${day.value}_$slot", "")?.trim().orEmpty()
        }
    }

    fun saveCustomDaySlots(day: DayOfWeek, slots: List<String>) {
        val editor = prefs.edit()
        editor.putBoolean("$KEY_CUSTOM_DAY_FLAG${day.value}", true)
        for (i in 0 until 8) {
            val value = slots.getOrNull(i)?.trim().orEmpty()
            editor.putString("$KEY_CUSTOM_SLOT${day.value}_${i + 1}", value)
        }
        editor.apply()
    }

    fun clearCustomDaySchedule(day: DayOfWeek) {
        val editor = prefs.edit()
        editor.remove("$KEY_CUSTOM_DAY_FLAG${day.value}")
        for (slot in 1..8) {
            editor.remove("$KEY_CUSTOM_SLOT${day.value}_$slot")
        }
        editor.apply()
    }

    // Кабинеты по названию предмета
    fun getRoom(subjectKey: String): String? {
        val raw = prefs.getString("$KEY_ROOM_PREFIX$subjectKey", null)?.trim()
        return if (raw.isNullOrEmpty()) null else raw
    }

    fun setRoom(subjectKey: String, room: String?) {
        val cleaned = room?.trim()
        val editor = prefs.edit()
        if (cleaned.isNullOrEmpty()) {
            editor.remove("$KEY_ROOM_PREFIX$subjectKey")
        } else {
            editor.putString("$KEY_ROOM_PREFIX$subjectKey", cleaned)
        }
        editor.apply()
    }

    // Переопределение Русский/Литература на конкретный день
    var dayOverrideDateIso: String?
        get() = prefs.getString(KEY_DAY_OVERRIDE_DATE, null)
        set(value) = prefs.edit().putString(KEY_DAY_OVERRIDE_DATE, value).apply()

    var dayOverrideMode: RusLitMode
        get() = runCatching {
            RusLitMode.valueOf(prefs.getString(KEY_DAY_OVERRIDE_MODE, RusLitMode.DEFAULT.name)!!)
        }.getOrDefault(RusLitMode.DEFAULT)
        set(value) = prefs.edit().putString(KEY_DAY_OVERRIDE_MODE, value.name).apply()

    // Переопределение Русский/Литература на неделю
    var weekOverrideMondayIso: String?
        get() = prefs.getString(KEY_WEEK_OVERRIDE_MONDAY, null)
        set(value) = prefs.edit().putString(KEY_WEEK_OVERRIDE_MONDAY, value).apply()

    var weekOverrideMode: RusLitMode
        get() = runCatching {
            RusLitMode.valueOf(prefs.getString(KEY_WEEK_OVERRIDE_MODE, RusLitMode.DEFAULT.name)!!)
        }.getOrDefault(RusLitMode.DEFAULT)
        set(value) = prefs.edit().putString(KEY_WEEK_OVERRIDE_MODE, value.name).apply()

    // Тестовый режим времени
    var testModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_TEST_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_TEST_ENABLED, value).apply()

    var testDayOfWeek: Int
        get() = prefs.getInt(KEY_TEST_DOW, 1).coerceIn(1, 7)
        set(value) = prefs.edit().putInt(KEY_TEST_DOW, value.coerceIn(1, 7)).apply()

    var testHour: Int
        get() = prefs.getInt(KEY_TEST_HOUR, 14).coerceIn(0, 23)
        set(value) = prefs.edit().putInt(KEY_TEST_HOUR, value.coerceIn(0, 23)).apply()

    var testMinute: Int
        get() = prefs.getInt(KEY_TEST_MINUTE, 15).coerceIn(0, 59)
        set(value) = prefs.edit().putInt(KEY_TEST_MINUTE, value.coerceIn(0, 59)).apply()

    fun getEffectiveNow(): LocalDateTime {
        if (!testModeEnabled) {
            return LocalDateTime.now()
        }
        val today = LocalDate.now()
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val targetDate = monday.plusDays((testDayOfWeek - 1).toLong())
        return LocalDateTime.of(targetDate, LocalTime.of(testHour, testMinute))
    }

    fun getEffectiveRusLitMode(date: LocalDate): RusLitMode {
        val dayIso = dayOverrideDateIso
        if (dayIso != null && dayOverrideMode != RusLitMode.DEFAULT) {
            val savedDate = runCatching { LocalDate.parse(dayIso) }.getOrNull()
            if (savedDate == date) {
                return dayOverrideMode
            }
        }

        val weekIso = weekOverrideMondayIso
        if (weekIso != null && weekOverrideMode != RusLitMode.DEFAULT) {
            val savedMonday = runCatching { LocalDate.parse(weekIso) }.getOrNull()
            val targetMonday = ScheduleData.mondayOfWeek(date)
            if (savedMonday == targetMonday) {
                return weekOverrideMode
            }
        }

        return RusLitMode.DEFAULT
    }

    companion object {
        const val MIN_TEXT_SIZE_SP = 6
        const val MAX_TEXT_SIZE_SP = 48

        const val DEFAULT_LATER_HEADER_SP = 18
        const val DEFAULT_LATER_TITLE_SP = 16
        const val DEFAULT_LATER_SUB_SP = 13
        const val DEFAULT_NEXT_LABEL_SP = 18
        const val DEFAULT_NEXT_TITLE_SP = 22
        const val DEFAULT_NEXT_META_SP = 14
        const val DEFAULT_AFTER_LABEL_SP = 12
        const val DEFAULT_AFTER_TITLE_SP = 16
        const val DEFAULT_AFTER_META_SP = 13

        private const val KEY_WIDGET_THEME = "widget_theme"
        private const val KEY_GLASS_STYLE = "glass_style"
        private const val KEY_TEXT_COLOR = "text_color"
        private const val KEY_OPACITY = "opacity"

        private const val KEY_SIZE_LATER_HEADER = "size_later_header_sp"
        private const val KEY_SIZE_LATER_TITLE = "size_later_title_sp"
        private const val KEY_SIZE_LATER_SUB = "size_later_sub_sp"
        private const val KEY_SIZE_NEXT_LABEL = "size_next_label_sp"
        private const val KEY_SIZE_NEXT_TITLE = "size_next_title_sp"
        private const val KEY_SIZE_NEXT_META = "size_next_meta_sp"
        private const val KEY_SIZE_AFTER_LABEL = "size_after_label_sp"
        private const val KEY_SIZE_AFTER_TITLE = "size_after_title_sp"
        private const val KEY_SIZE_AFTER_META = "size_after_meta_sp"

        private const val KEY_CUSTOM_DAY_FLAG = "custom_day_flag_"
        private const val KEY_CUSTOM_SLOT = "custom_slot_"

        private const val KEY_ROOM_PREFIX = "room_"
        private const val KEY_DAY_OVERRIDE_DATE = "day_override_date"
        private const val KEY_DAY_OVERRIDE_MODE = "day_override_mode"
        private const val KEY_WEEK_OVERRIDE_MONDAY = "week_override_monday"
        private const val KEY_WEEK_OVERRIDE_MODE = "week_override_mode"
        private const val KEY_TEST_ENABLED = "test_enabled"
        private const val KEY_TEST_DOW = "test_dow"
        private const val KEY_TEST_HOUR = "test_hour"
        private const val KEY_TEST_MINUTE = "test_minute"
    }
}