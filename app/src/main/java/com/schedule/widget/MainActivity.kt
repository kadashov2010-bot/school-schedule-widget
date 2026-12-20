package com.schedule.widget

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: WidgetPrefs
    private var isInitializing = true

    private lateinit var spinnerWidgetTheme: Spinner

    private lateinit var spinnerEditDay: Spinner
    private lateinit var editSlotFields: List<EditText>
    private lateinit var btnSaveDaySchedule: Button
    private lateinit var btnResetDaySchedule: Button

    private lateinit var editSizeLaterHeader: EditText
    private lateinit var editSizeLaterTitle: EditText
    private lateinit var editSizeLaterSub: EditText
    private lateinit var editSizeNextLabel: EditText
    private lateinit var editSizeNextTitle: EditText
    private lateinit var editSizeNextMeta: EditText
    private lateinit var editSizeAfterLabel: EditText
    private lateinit var editSizeAfterTitle: EditText
    private lateinit var editSizeAfterMeta: EditText
    private lateinit var btnApplyTextSizes: Button
    private lateinit var btnResetTextSizes: Button

    private lateinit var spinnerRoomSubject: Spinner
    private lateinit var editRoomNumber: EditText
    private lateinit var btnSaveRoom: Button

    private lateinit var textNextDayInfo: TextView
    private lateinit var spinnerDayOverride: Spinner
    private lateinit var radioWeekTarget: RadioGroup
    private lateinit var radioThisWeek: RadioButton
    private lateinit var radioNextWeek: RadioButton
    private lateinit var spinnerWeekOverride: Spinner

    private lateinit var textTestStatus: TextView
    private lateinit var spinnerTestDay: Spinner
    private lateinit var editTestHour: EditText
    private lateinit var editTestMinute: EditText
    private lateinit var btnApplyTest: Button
    private lateinit var btnResetTest: Button

    private lateinit var btnBatterySettings: Button
    private lateinit var btnExactAlarm: Button

    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM")
    private var subjectKeys: List<String> = emptyList()

    private val editableDays = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rootScroll = findViewById<ScrollView>(R.id.root_scroll)
        ViewCompat.setOnApplyWindowInsetsListener(rootScroll) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        prefs = WidgetPrefs(this)
        bindViews()
        populateInitialState()
        setupListeners()
        isInitializing = false

        AlarmScheduler.scheduleNextUpdate(this)
    }

    override fun onResume() {
        super.onResume()
        updateExactAlarmButtonState()
    }

    private fun bindViews() {
        spinnerWidgetTheme = findViewById(R.id.spinner_widget_theme)

        spinnerEditDay = findViewById(R.id.spinner_edit_day)
        editSlotFields = listOf(
            findViewById(R.id.edit_slot_1),
            findViewById(R.id.edit_slot_2),
            findViewById(R.id.edit_slot_3),
            findViewById(R.id.edit_slot_4),
            findViewById(R.id.edit_slot_5),
            findViewById(R.id.edit_slot_6),
            findViewById(R.id.edit_slot_7),
            findViewById(R.id.edit_slot_8)
        )
        btnSaveDaySchedule = findViewById(R.id.btn_save_day_schedule)
        btnResetDaySchedule = findViewById(R.id.btn_reset_day_schedule)

        editSizeLaterHeader = findViewById(R.id.edit_size_later_header)
        editSizeLaterTitle = findViewById(R.id.edit_size_later_title)
        editSizeLaterSub = findViewById(R.id.edit_size_later_sub)
        editSizeNextLabel = findViewById(R.id.edit_size_next_label)
        editSizeNextTitle = findViewById(R.id.edit_size_next_title)
        editSizeNextMeta = findViewById(R.id.edit_size_next_meta)
        editSizeAfterLabel = findViewById(R.id.edit_size_after_label)
        editSizeAfterTitle = findViewById(R.id.edit_size_after_title)
        editSizeAfterMeta = findViewById(R.id.edit_size_after_meta)
        btnApplyTextSizes = findViewById(R.id.btn_apply_text_sizes)
        btnResetTextSizes = findViewById(R.id.btn_reset_text_sizes)

        spinnerRoomSubject = findViewById(R.id.spinner_room_subject)
        editRoomNumber = findViewById(R.id.edit_room_number)
        btnSaveRoom = findViewById(R.id.btn_save_room)

        textNextDayInfo = findViewById(R.id.text_next_day_info)
        spinnerDayOverride = findViewById(R.id.spinner_day_override)
        radioWeekTarget = findViewById(R.id.radio_week_target)
        radioThisWeek = findViewById(R.id.radio_this_week)
        radioNextWeek = findViewById(R.id.radio_next_week)
        spinnerWeekOverride = findViewById(R.id.spinner_week_override)

        textTestStatus = findViewById(R.id.text_test_status)
        spinnerTestDay = findViewById(R.id.spinner_test_day)
        editTestHour = findViewById(R.id.edit_test_hour)
        editTestMinute = findViewById(R.id.edit_test_minute)
        btnApplyTest = findViewById(R.id.btn_apply_test)
        btnResetTest = findViewById(R.id.btn_reset_test)

        btnBatterySettings = findViewById(R.id.btn_battery_settings)
        btnExactAlarm = findViewById(R.id.btn_exact_alarm)
    }

    private fun populateTextSizeInputs() {
        editSizeLaterHeader.setText(prefs.sizeLaterHeaderSp.toString())
        editSizeLaterTitle.setText(prefs.sizeLaterTitleSp.toString())
        editSizeLaterSub.setText(prefs.sizeLaterSubSp.toString())
        editSizeNextLabel.setText(prefs.sizeNextLabelSp.toString())
        editSizeNextTitle.setText(prefs.sizeNextTitleSp.toString())
        editSizeNextMeta.setText(prefs.sizeNextMetaSp.toString())
        editSizeAfterLabel.setText(prefs.sizeAfterLabelSp.toString())
        editSizeAfterTitle.setText(prefs.sizeAfterTitleSp.toString())
        editSizeAfterMeta.setText(prefs.sizeAfterMetaSp.toString())
    }

    private fun loadDayIntoEditor(day: DayOfWeek) {
        val slots = ScheduleData.getDaySlotsForEditor(day, prefs)
        for (i in editSlotFields.indices) {
            editSlotFields[i].setText(slots.getOrNull(i).orEmpty())
        }
    }

    private fun populateInitialState() {
        // Тема виджета
        val themeAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            WidgetTheme.entries.map { it.title }
        )
        spinnerWidgetTheme.adapter = themeAdapter
        spinnerWidgetTheme.setSelection(prefs.widgetTheme.ordinal)

        // Редактор расписания
        val editDaysAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница")
        )
        spinnerEditDay.adapter = editDaysAdapter
        val todayDow = LocalDate.now().dayOfWeek
        val initialDayIndex = editableDays.indexOf(todayDow).takeIf { it >= 0 } ?: 0
        spinnerEditDay.setSelection(initialDayIndex)
        loadDayIntoEditor(editableDays[initialDayIndex])

        // Размеры шрифта
        populateTextSizeInputs()

        // Кабинеты
        refreshRoomSpinner(null)

        // Русский / Литература
        val rusLitAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            RusLitMode.entries.map { it.title }
        )
        spinnerDayOverride.adapter = rusLitAdapter
        spinnerWeekOverride.adapter = rusLitAdapter

        val today = LocalDate.now()
        val nextDay = ScheduleData.nextSchoolDate(today)
        val dayName = russianDayShort(nextDay.dayOfWeek)
        textNextDayInfo.text = "На следующий учебный день ($dayName, ${nextDay.format(dateFormatter)}):"

        val savedDayDate = prefs.dayOverrideDateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (savedDayDate == nextDay) {
            spinnerDayOverride.setSelection(prefs.dayOverrideMode.ordinal)
        } else {
            spinnerDayOverride.setSelection(0)
        }

        val thisMonday = ScheduleData.mondayOfWeek(today)
        val nextMonday = ScheduleData.mondayOfNextWeek(today)
        radioThisWeek.text = "Эта неделя (${thisMonday.format(dateFormatter)}–${thisMonday.plusDays(4).format(dateFormatter)})"
        radioNextWeek.text = "Следующая неделя (${nextMonday.format(dateFormatter)}–${nextMonday.plusDays(4).format(dateFormatter)})"

        val savedWeekMonday = prefs.weekOverrideMondayIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (savedWeekMonday == thisMonday) {
            radioWeekTarget.check(R.id.radio_this_week)
            spinnerWeekOverride.setSelection(prefs.weekOverrideMode.ordinal)
        } else {
            radioWeekTarget.check(R.id.radio_next_week)
            if (savedWeekMonday == nextMonday) {
                spinnerWeekOverride.setSelection(prefs.weekOverrideMode.ordinal)
            } else {
                spinnerWeekOverride.setSelection(0)
            }
        }

        // Тестовый режим
        val daysAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
        )
        spinnerTestDay.adapter = daysAdapter
        spinnerTestDay.setSelection(prefs.testDayOfWeek - 1)
        editTestHour.setText(prefs.testHour.toString().padStart(2, '0'))
        editTestMinute.setText(prefs.testMinute.toString().padStart(2, '0'))
        refreshTestStatusLabel()
        updateExactAlarmButtonState()
    }

    private fun refreshRoomSpinner(preferredSubjectKey: String?) {
        subjectKeys = ScheduleData.getAllSubjectKeys(prefs)
        val labels = subjectKeys.map { key ->
            val room = prefs.getRoom(key)
            if (room != null) "$key — каб. $room" else "$key — не указан"
        }
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            labels
        )
        spinnerRoomSubject.adapter = adapter
        if (subjectKeys.isNotEmpty()) {
            val targetIdx = preferredSubjectKey?.let { subjectKeys.indexOf(it) }?.takeIf { it >= 0 } ?: 0
            spinnerRoomSubject.setSelection(targetIdx)
            editRoomNumber.setText(prefs.getRoom(subjectKeys[targetIdx]).orEmpty())
        } else {
            editRoomNumber.setText("")
        }
    }

    private fun parseSizeField(field: EditText): Int? {
        val value = field.text.toString().trim().toIntOrNull() ?: return null
        return if (value in WidgetPrefs.MIN_TEXT_SIZE_SP..WidgetPrefs.MAX_TEXT_SIZE_SP) value else null
    }

    private fun setupListeners() {
        spinnerWidgetTheme.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (isInitializing) return
                prefs.widgetTheme = WidgetTheme.entries[position]
                ScheduleWidgetProvider.updateAllWidgets(this@MainActivity)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        spinnerEditDay.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position in editableDays.indices) {
                    loadDayIntoEditor(editableDays[position])
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        btnSaveDaySchedule.setOnClickListener {
            val pos = spinnerEditDay.selectedItemPosition
            if (pos !in editableDays.indices) return@setOnClickListener
            val day = editableDays[pos]
            val values = editSlotFields.map { it.text.toString().trim() }
            prefs.saveCustomDaySlots(day, values)
            val currentRoomKey = subjectKeys.getOrNull(spinnerRoomSubject.selectedItemPosition)
            refreshRoomSpinner(currentRoomKey)
            ScheduleWidgetProvider.updateAllWidgets(this)
            Toast.makeText(this, "Расписание на ${russianDayShort(day)} сохранено", Toast.LENGTH_SHORT).show()
        }

        btnResetDaySchedule.setOnClickListener {
            val pos = spinnerEditDay.selectedItemPosition
            if (pos !in editableDays.indices) return@setOnClickListener
            val day = editableDays[pos]
            prefs.clearCustomDaySchedule(day)
            loadDayIntoEditor(day)
            val currentRoomKey = subjectKeys.getOrNull(spinnerRoomSubject.selectedItemPosition)
            refreshRoomSpinner(currentRoomKey)
            ScheduleWidgetProvider.updateAllWidgets(this)
            Toast.makeText(this, "Расписание на ${russianDayShort(day)} сброшено", Toast.LENGTH_SHORT).show()
        }

        btnApplyTextSizes.setOnClickListener {
            val sLaterHeader = parseSizeField(editSizeLaterHeader)
            val sLaterTitle = parseSizeField(editSizeLaterTitle)
            val sLaterSub = parseSizeField(editSizeLaterSub)
            val sNextLabel = parseSizeField(editSizeNextLabel)
            val sNextTitle = parseSizeField(editSizeNextTitle)
            val sNextMeta = parseSizeField(editSizeNextMeta)
            val sAfterLabel = parseSizeField(editSizeAfterLabel)
            val sAfterTitle = parseSizeField(editSizeAfterTitle)
            val sAfterMeta = parseSizeField(editSizeAfterMeta)

            if (sLaterHeader == null || sLaterTitle == null || sLaterSub == null ||
                sNextLabel == null || sNextTitle == null || sNextMeta == null ||
                sAfterLabel == null || sAfterTitle == null || sAfterMeta == null
            ) {
                Toast.makeText(
                    this,
                    "Введи числа от ${WidgetPrefs.MIN_TEXT_SIZE_SP} до ${WidgetPrefs.MAX_TEXT_SIZE_SP} во все поля",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            prefs.sizeLaterHeaderSp = sLaterHeader
            prefs.sizeLaterTitleSp = sLaterTitle
            prefs.sizeLaterSubSp = sLaterSub
            prefs.sizeNextLabelSp = sNextLabel
            prefs.sizeNextTitleSp = sNextTitle
            prefs.sizeNextMetaSp = sNextMeta
            prefs.sizeAfterLabelSp = sAfterLabel
            prefs.sizeAfterTitleSp = sAfterTitle
            prefs.sizeAfterMetaSp = sAfterMeta

            ScheduleWidgetProvider.updateAllWidgets(this)
            Toast.makeText(this, "Размеры текста обновлены", Toast.LENGTH_SHORT).show()
        }

        btnResetTextSizes.setOnClickListener {
            prefs.resetTextSizes()
            populateTextSizeInputs()
            ScheduleWidgetProvider.updateAllWidgets(this)
            Toast.makeText(this, "Размеры сброшены по умолчанию", Toast.LENGTH_SHORT).show()
        }

        spinnerRoomSubject.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position in subjectKeys.indices) {
                    editRoomNumber.setText(prefs.getRoom(subjectKeys[position]).orEmpty())
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        btnSaveRoom.setOnClickListener {
            val pos = spinnerRoomSubject.selectedItemPosition
            if (pos !in subjectKeys.indices) return@setOnClickListener
            val key = subjectKeys[pos]
            val value = editRoomNumber.text.toString().trim()
            prefs.setRoom(key, value)
            refreshRoomSpinner(key)
            ScheduleWidgetProvider.updateAllWidgets(this)
            val msg = if (value.isEmpty()) "Кабинет для «$key» очищен" else "Сохранено: $key — каб. $value"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        spinnerDayOverride.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (isInitializing) return
                val nextDay = ScheduleData.nextSchoolDate(LocalDate.now())
                prefs.dayOverrideDateIso = nextDay.toString()
                prefs.dayOverrideMode = RusLitMode.entries[position]
                ScheduleWidgetProvider.updateAllWidgets(this@MainActivity)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        radioWeekTarget.setOnCheckedChangeListener { _, _ ->
            if (isInitializing) return@setOnCheckedChangeListener
            saveWeekOverride()
        }

        spinnerWeekOverride.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (isInitializing) return
                saveWeekOverride()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        btnApplyTest.setOnClickListener {
            val hour = editTestHour.text.toString().toIntOrNull()
            val minute = editTestMinute.text.toString().toIntOrNull()
            if (hour == null || minute == null || hour !in 0..23 || minute !in 0..59) {
                Toast.makeText(this, "Введи корректное время (00–23 и 00–59)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.testDayOfWeek = spinnerTestDay.selectedItemPosition + 1
            prefs.testHour = hour
            prefs.testMinute = minute
            prefs.testModeEnabled = true
            refreshTestStatusLabel()
            ScheduleWidgetProvider.updateAllWidgets(this)
            Toast.makeText(this, "Тестовое время применено к виджету", Toast.LENGTH_SHORT).show()
        }

        btnResetTest.setOnClickListener {
            prefs.testModeEnabled = false
            refreshTestStatusLabel()
            ScheduleWidgetProvider.updateAllWidgets(this)
            AlarmScheduler.scheduleNextUpdate(this)
            Toast.makeText(this, "Возвращено реальное время", Toast.LENGTH_SHORT).show()
        }

        btnBatterySettings.setOnClickListener {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
            startActivity(intent)
        }

        btnExactAlarm.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
        }
    }

    private fun saveWeekOverride() {
        val today = LocalDate.now()
        val targetMonday = if (radioWeekTarget.checkedRadioButtonId == R.id.radio_this_week) {
            ScheduleData.mondayOfWeek(today)
        } else {
            ScheduleData.mondayOfNextWeek(today)
        }
        prefs.weekOverrideMondayIso = targetMonday.toString()
        prefs.weekOverrideMode = RusLitMode.entries[spinnerWeekOverride.selectedItemPosition]
        ScheduleWidgetProvider.updateAllWidgets(this)
    }

    private fun refreshTestStatusLabel() {
        if (prefs.testModeEnabled) {
            val dayNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
            val d = dayNames[(prefs.testDayOfWeek - 1).coerceIn(0, 6)]
            val hh = prefs.testHour.toString().padStart(2, '0')
            val mm = prefs.testMinute.toString().padStart(2, '0')
            textTestStatus.text = "Активен тест: $d, $hh:$mm"
        } else {
            textTestStatus.text = "Сейчас используется реальное время"
        }
    }

    private fun updateExactAlarmButtonState() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (alarmManager.canScheduleExactAlarms()) {
                btnExactAlarm.text = "Точные звонки: разрешено"
                btnExactAlarm.isEnabled = false
            } else {
                btnExactAlarm.text = "Разрешить точные звонки"
                btnExactAlarm.isEnabled = true
            }
        } else {
            btnExactAlarm.visibility = View.GONE
        }
    }

    private fun russianDayShort(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "Пн"
        DayOfWeek.TUESDAY -> "Вт"
        DayOfWeek.WEDNESDAY -> "Ср"
        DayOfWeek.THURSDAY -> "Чт"
        DayOfWeek.FRIDAY -> "Пт"
        DayOfWeek.SATURDAY -> "Сб"
        DayOfWeek.SUNDAY -> "Вс"
    }
}