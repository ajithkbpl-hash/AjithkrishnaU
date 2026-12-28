package com.example.mysmartdashboard

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context, DashboardWidgetProvider::class.java))
                .forEach { updateWidget(context, manager, it) }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.example.mysmartdashboard.REFRESH"

        fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.dashboard_widget)
            val date = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
            views.setTextViewText(R.id.widget_date, date)
            val prefs = context.getSharedPreferences("dashboard", Context.MODE_PRIVATE)
            val weather = prefs.getString("weather", "Weather: open app to refresh") ?: "Weather: open app to refresh"
            views.setTextViewText(R.id.widget_weather, weather)
            val tasks = prefs.getString("tasks_summary", "TO-DO  •  Open app to manage tasks") ?: "TO-DO  •  Open app to manage tasks"
            views.setTextViewText(R.id.widget_tasks, tasks)

            val appIntent = PendingIntent.getActivity(context, 1, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, appIntent)

            val gmailIntent = PendingIntent.getActivity(context, 2,
                Intent(Intent.ACTION_VIEW, Uri.parse("https://mail.google.com/")),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_gmail, gmailIntent)

            val calIntent = PendingIntent.getActivity(context, 3,
                Intent(Intent.ACTION_VIEW, Uri.parse("https://calendar.google.com/")),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_calendar, calIntent)
            manager.updateAppWidget(id, views)
        }
    }
}
