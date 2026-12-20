package com.schedule.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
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

        private val laterItemIds = intArrayOf(
            R.id.later_item_1,
            R.id.later_item_2,
            R.id.later_item_3
        )

        private val laterTitleIds = intArrayOf(
            R.id.later_title_1,
            R.id.later_title_2,
            R.id.later_title_3
        )

        private val laterSubIds = intArrayOf(
            R.id.later_sub_1,
            R.id.later_sub_2,
            R.id.later_sub_3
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
            val palette = WidgetThemes.resolve(context, prefs.widgetTheme)

            val views = RemoteViews(context.packageName, R.layout.widget_schedule)

            // Применяем цвета выбранной темы к фону и плашкам
            views.setInt(R.id.bg_border, "setColorFilter", palette.borderColor)
            views.setInt(R.id.bg_fill, "setColorFilter", palette.bgColor)
            views.setInt(R.id.left_card_border, "setColorFilter", palette.cardBorderColor)
            views.setInt(R.id.left_card_fill, "setColorFilter", palette.leftCardColor)
            views.setInt(R.id.after_card_border, "setColorFilter", palette.cardBorderColor)
            views.setInt(R.id.after_card_fill, "setColorFilter", palette.afterCardColor)

            // Цвета текстов
            views.setTextColor(R.id.later_header, palette.accentColor)
            views.setTextColor(R.id.later_empty, palette.textSecondary)
            for (id in laterSubIds) {
                views.setTextColor(id, palette.textSecondary)
            }
            views.setTextColor(R.id.next_label, palette.accentColor)
            views.setTextColor(R.id.next_title, palette.textTitle)
            views.setTextColor(R.id.next_meta, palette.textMeta)
            views.setTextColor(R.id.after_label, palette.accentColor)
            views.setTextColor(R.id.after_title, palette.textPrimary)
            views.setTextColor(R.id.after_meta, palette.textSecondary)

            // Применяем индивидуальные размеры шрифта
            views.setTextViewTextSize(R.id.later_header, TypedValue.COMPLEX_UNIT_SP, prefs.sizeLaterHeaderSp.toFloat())
            views.setTextViewTextSize(R.id.later_empty, TypedValue.COMPLEX_UNIT_SP, prefs.sizeLaterSubSp.toFloat())
            for (i in laterTitleIds.indices) {
                views.setTextViewTextSize(laterTitleIds[i], TypedValue.COMPLEX_UNIT_SP, prefs.sizeLaterTitleSp.toFloat())
                views.setTextViewTextSize(laterSubIds[i], TypedValue.COMPLEX_UNIT_SP, prefs.sizeLaterSubSp.toFloat())
            }

            views.setTextViewTextSize(R.id.next_label, TypedValue.COMPLEX_UNIT_SP, prefs.sizeNextLabelSp.toFloat())
            views.setTextViewTextSize(R.id.next_title, TypedValue.COMPLEX_UNIT_SP, prefs.sizeNextTitleSp.toFloat())
            views.setTextViewTextSize(R.id.next_meta, TypedValue.COMPLEX_UNIT_SP, prefs.sizeNextMetaSp.toFloat())

            views.setTextViewTextSize(R.id.after_label, TypedValue.COMPLEX_UNIT_SP, prefs.sizeAfterLabelSp.toFloat())
            views.setTextViewTextSize(R.id.after_title, TypedValue.COMPLEX_UNIT_SP, prefs.sizeAfterTitleSp.toFloat())
            views.setTextViewTextSize(R.id.after_meta, TypedValue.COMPLEX_UNIT_SP, prefs.sizeAfterMetaSp.toFloat())

            // Левая колонка: 3 урока (номер + предмет сверху, время + кабинет снизу)
            if (state.laterItems.isEmpty()) {
                for (id in laterItemIds) {
                    views.setViewVisibility(id, View.GONE)
                }
                views.setTextViewText(R.id.later_empty, state.laterEmptyText)
                views.setViewVisibility(R.id.later_empty, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.later_empty, View.GONE)
                for (i in laterItemIds.indices) {
                    if (i < state.laterItems.size) {
                        val item = state.laterItems[i]

                        val numPrefix = "${item.number}. "
                        val titleSb = SpannableStringBuilder()
                        titleSb.append(numPrefix)
                        titleSb.setSpan(
                            ForegroundColorSpan(palette.accentColor),
                            0,
                            numPrefix.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        val nameStart = titleSb.length
                        titleSb.append(item.shortName)
                        titleSb.setSpan(
                            ForegroundColorSpan(palette.textPrimary),
                            nameStart,
                            titleSb.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )

                        val subText = if (!item.room.isNullOrBlank()) {
                            "${item.startFormatted} · каб. ${item.room}"
                        } else {
                            item.startFormatted
                        }

                        views.setTextViewText(laterTitleIds[i], titleSb)
                        views.setTextViewText(laterSubIds[i], subText)
                        views.setViewVisibility(laterItemIds[i], View.VISIBLE)
                    } else {
                        views.setViewVisibility(laterItemIds[i], View.GONE)
                    }
                }
            }

            // Правая верхняя часть: заголовок + следующий урок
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