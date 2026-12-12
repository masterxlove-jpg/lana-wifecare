package com.lana.wifecare.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.lana.wifecare.MainActivity
import com.lana.wifecare.R
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.AnniversaryItem
import java.time.LocalDate

class AnniversaryWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateAppWidget(context, appWidgetManager, it) }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, AnniversaryWidgetProvider::class.java))
            ids.forEach { updateAppWidget(context, manager, it) }
        }

        private fun updateAppWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val items = runCatching { DataManager(context).getAnniversaries() }.getOrDefault(emptyList())
            val today = LocalDate.now()
            val nearest = items.mapNotNull { item ->
                runCatching { LocalDate.parse(item.date.trim()) }.getOrNull()?.let { date ->
                    var next = date
                    if (next.isBefore(today)) next = next.withYear(today.year)
                    if (next.isBefore(today)) next = next.plusYears(1)
                    item to java.time.temporal.ChronoUnit.DAYS.between(today, next)
                }
            }.minByOrNull { it.second }

            val views = RemoteViews(context.packageName, R.layout.widget_anniversary)
            val launch = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, launch)
            if (nearest == null) {
                views.setTextViewText(R.id.widget_title, "Chưa có kỷ niệm")
                views.setTextViewText(R.id.widget_days, "—")
            } else {
                views.setTextViewText(R.id.widget_title, nearest.first.title)
                views.setTextViewText(R.id.widget_days, "${nearest.second} ngày")
            }
            manager.updateAppWidget(widgetId, views)
        }
    }
}
