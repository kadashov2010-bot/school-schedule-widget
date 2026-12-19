package com.schedule.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object AlarmScheduler {

    private const val ALARM_REQUEST_CODE = 1042

    fun scheduleNextUpdate(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ScheduleWidgetProvider::class.java).apply {
            action = ScheduleWidgetProvider.ACTION_UPDATE_WIDGET
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextTriggerMillis = computeNextTriggerMillis(LocalDateTime.now())

        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        try {
            if (canScheduleExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTriggerMillis,
                pendingIntent
            )
        }
    }

    fun cancelUpdates(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ScheduleWidgetProvider::class.java).apply {
            action = ScheduleWidgetProvider.ACTION_UPDATE_WIDGET
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun computeNextTriggerMillis(now: LocalDateTime): Long {
        val today = now.toLocalDate()
        val time = now.toLocalTime()
        val isWeekday = today.dayOfWeek != DayOfWeek.SATURDAY && today.dayOfWeek != DayOfWeek.SUNDAY

        // В учебное время (будни 08:00–16:21) обновляем виджет каждую минуту, чтобы точно тикало "через X минут"
        val schoolStart = LocalTime.of(8, 0)
        val schoolEnd = LocalTime.of(16, 21)
        if (isWeekday && !time.isBefore(schoolStart) && time.isBefore(schoolEnd)) {
            val nextMinute = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)
            return nextMinute.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + 500L
        }

        // Если сегодня будний день и ещё до 08:00 — просыпаемся ровно в 08:00
        if (isWeekday && time.isBefore(schoolStart)) {
            val target = LocalDateTime.of(today, schoolStart)
            return target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + 500L
        }

        // В остальных случаях просыпаемся в 00:01 следующего дня
        val tomorrow = LocalDateTime.of(today.plusDays(1), LocalTime.of(0, 1))
        return tomorrow.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + 500L
    }
}