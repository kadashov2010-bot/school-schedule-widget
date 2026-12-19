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

    // Базовый размер шрифта в виджете (в sp, от 8 до 40, по умолчанию 16)
    var baseTextSizeSp: Int
        get() = prefs.getInt(KEY_BASE_TEXT_SIZE, 16).coerceIn(8, 40)
        set(value) = prefs.edit().putInt(KEY_BASE_TEXT_SIZE, value.coerceIn(8, 40)).apply()

    // Кабинеты по названию предмета (ключ — shortName)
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
        private const val KEY_GLASS_STYLE = "glass_style"
        private const val KEY_TEXT_COLOR = "text_color"
        private const val KEY_OPACITY = "opacity"
        private const val KEY_BASE_TEXT_SIZE = "base_text_size_sp"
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