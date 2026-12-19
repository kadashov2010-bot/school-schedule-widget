package com.schedule.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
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

        private val rowViewIds = intArrayOf(
            R.id.lesson_row_1,
            R.id.lesson_row_2,
            R.id.lesson_row_3,
            R.id.lesson_row_4,
            R.id.lesson_row_5,
            R.id.lesson_row_6,
            R.id.lesson_row_7,
            R.id.lesson_row_8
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
            val theme = GlassBackgroundRenderer.render(context, prefs)

            val views = RemoteViews(context.packageName, R.layout.widget_schedule)

            // Фон и разделитель
            views.setImageViewBitmap(R.id.widget_bg_image, theme.backgroundBitmap)
            views.setInt(R.id.widget_divider, "setBackgroundColor", theme.dividerColor)

            // Левая часть: список всех уроков дня (номер + время начала + название)
            for (i in rowViewIds.indices) {
                val viewId = rowViewIds[i]
                if (i < state.lessons.size) {
                    val item = state.lessons[i]
                    val line = "${item.number}  ${item.startFormatted}  ${item.shortName}"
                    val styled = SpannableString(line)
                    if (item.isCurrent) {
                        styled.setSpan(
                            StyleSpan(Typeface.BOLD),
                            0,
                            line.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        views.setTextColor(viewId, theme.primaryTextColor)
                    } else {
                        views.setTextColor(viewId, theme.secondaryTextColor)
                    }
                    views.setTextViewText(viewId, styled)
                    views.setViewVisibility(viewId, View.VISIBLE)
                } else {
                    views.setViewVisibility(viewId, View.GONE)
                }
            }

            // Правая часть: заголовок, следующий урок / обед, подпись
            views.setTextViewText(R.id.right_label, state.rightLabel)
            views.setTextColor(R.id.right_label, theme.secondaryTextColor)

            views.setTextViewText(R.id.right_main, state.rightMain)
            views.setTextColor(R.id.right_main, theme.primaryTextColor)

            if (!state.rightSub.isNullOrBlank()) {
                views.setTextViewText(R.id.right_sub, state.rightSub)
                views.setTextColor(R.id.right_sub, theme.secondaryTextColor)
                views.setViewVisibility(R.id.right_sub, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.right_sub, View.GONE)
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