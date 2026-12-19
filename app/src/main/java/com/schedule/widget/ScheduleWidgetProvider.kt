package com.schedule.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews

class ScheduleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
        AlarmScheduler.scheduleNextUpdate(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        AlarmScheduler.scheduleNextUpdate(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        AlarmScheduler.cancelUpdates(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateSingleWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_UPDATE_WIDGET) {
            updateAllWidgets(context)
            AlarmScheduler.scheduleNextUpdate(context)
        }
    }

    companion object {
        const val ACTION_UPDATE_WIDGET = "com.schedule.widget.ACTION_UPDATE_WIDGET"

        private val COLOR_SUBJECT = Color.parseColor("#F5EFE8")
        private val COLOR_ROOM = Color.parseColor("#B5A89B")

        private val laterRowIds = intArrayOf(
            R.id.later_row_1,
            R.id.later_row_2,
            R.id.later_row_3
        )

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, ScheduleWidgetProvider::class.java)
            )
            for (id in ids) {
                updateSingleWidget(context, manager, id)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = WidgetPrefs(context)
            val now = prefs.getEffectiveNow()
            val state = ScheduleData.buildDisplayState(now, prefs)
            val scale = prefs.textScalePercent / 100f

            val views = RemoteViews(context.packageName, R.layout.widget_schedule)

            // Применяем выбранный пользователем масштаб шрифта
            views.setTextViewTextSize(R.id.later_header, TypedValue.COMPLEX_UNIT_SP, 13f * scale)
            views.setTextViewTextSize(R.id.later_empty, TypedValue.COMPLEX_UNIT_SP, 13f * scale)
            for (id in laterRowIds) {
                views.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, 14f * scale)
            }
            views.setTextViewTextSize(R.id.next_label, TypedValue.COMPLEX_UNIT_SP, 12f * scale)
            views.setTextViewTextSize(R.id.next_title, TypedValue.COMPLEX_UNIT_SP, 18f * scale)
            views.setTextViewTextSize(R.id.next_meta, TypedValue.COMPLEX_UNIT_SP, 12f * scale)
            views.setTextViewTextSize(R.id.after_label, TypedValue.COMPLEX_UNIT_SP, 11f * scale)
            views.setTextViewTextSize(R.id.after_title, TypedValue.COMPLEX_UNIT_SP, 14f * scale)
            views.setTextViewTextSize(R.id.after_meta, TypedValue.COMPLEX_UNIT_SP, 11f * scale)

            // Левая колонка: 3 урока после следующего
            if (state.laterItems.isEmpty()) {
                for (id in laterRowIds) {
                    views.setViewVisibility(id, View.GONE)
                }
                views.setTextViewText(R.id.later_empty, state.laterEmptyText)
                views.setViewVisibility(R.id.later_empty, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.later_empty, View.GONE)
                for (i in laterRowIds.indices) {
                    val viewId = laterRowIds[i]
                    if (i < state.laterItems.size) {
                        val item = state.laterItems[i]
                        val sb = SpannableStringBuilder()
                        sb.append(item.shortName)
                        sb.setSpan(
                            ForegroundColorSpan(COLOR_SUBJECT),
                            0,
                            sb.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        if (!item.room.isNullOrBlank()) {
                            val roomStart = sb.length
                            sb.append(" каб.${item.room}")
                            sb.setSpan(
                                ForegroundColorSpan(COLOR_ROOM),
                                roomStart,
                                sb.length,
                                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                            )
                            sb.setSpan(
                                RelativeSizeSpan(0.88f),
                                roomStart,
                                sb.length,
                                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                            )
                        }
                        views.setTextViewText(viewId, sb)
                        views.setViewVisibility(viewId, View.VISIBLE)
                    } else {
                        views.setViewVisibility(viewId, View.GONE)
                    }
                }
            }

            // Правая верхняя часть: следующий урок
            views.setTextViewText(R.id.next_label, state.nextLabel)
            views.setTextViewText(R.id.next_title, state.nextTitle)
            if (!state.nextMeta.isNullOrBlank()) {
                views.setTextViewText(R.id.next_meta, state.nextMeta)
                views.setViewVisibility(R.id.next_meta, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.next_meta, View.GONE)
            }

            // Правая нижняя плашка: урок "После"
            views.setTextViewText(R.id.after_label, state.afterLabel)
            views.setTextViewText(R.id.after_title, state.afterTitle)
            if (!state.afterMeta.isNullOrBlank()) {
                views.setTextViewText(R.id.after_meta, state.afterMeta)
                views.setViewVisibility(R.id.after_meta, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.after_meta, View.GONE)
            }

            // Клик по виджету открывает настройки
            val openAppIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}