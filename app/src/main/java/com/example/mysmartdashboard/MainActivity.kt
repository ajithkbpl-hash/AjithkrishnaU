package com.example.mysmartdashboard

import android.app.Activity
import android.os.Bundle
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.view.Gravity
import android.widget.*
import java.net.URL
import kotlin.concurrent.thread
import org.json.JSONObject

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("dashboard", Context.MODE_PRIVATE) }
    private lateinit var taskInput: EditText
    private lateinit var taskList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dark = (resources.configuration.uiMode and 0x30) == 0x20
        val bg = if (dark) 0xFF101827.toInt() else 0xFFF2F4F8.toInt()
        val fg = if (dark) 0xFFFFFFFF.toInt() else 0xFF172033.toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(28, 36, 28, 24); setBackgroundColor(bg)
        }
        fun label(text: String, size: Float): TextView = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(fg); setPadding(0, 8, 0, 8)
        }
        root.addView(label("My Smart Dashboard", 26f))
        val clock = TextClock(this).apply { format12Hour = "h:mm a"; format24Hour = "HH:mm"; textSize = 42f; setTextColor(fg) }
        root.addView(clock)
        root.addView(label("Gmail and Calendar", 17f))
        val links = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val gmail = Button(this).apply { text = "Open Gmail"; setOnClickListener { open("https://mail.google.com/") } }
        val cal = Button(this).apply { text = "Open Calendar"; setOnClickListener { open("https://calendar.google.com/") } }
        links.addView(gmail, LinearLayout.LayoutParams(0, -2, 1f)); links.addView(cal, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(links)
        root.addView(label("Weather", 19f))
        val weatherLabel = label(prefs.getString("weather", "Fetching local weather…") ?: "Weather unavailable", 15f)
        root.addView(weatherLabel)
        root.addView(label("To-do list", 20f))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        taskInput = EditText(this).apply { hint = "Add a task"; setTextColor(fg); setSingleLine(true) }
        val add = Button(this).apply { text = "Add"; setOnClickListener { addTask() } }
        row.addView(taskInput, LinearLayout.LayoutParams(0, -2, 1f)); row.addView(add)
        root.addView(row)
        taskList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(taskList)
        setContentView(ScrollView(this).apply { addView(root) })
        renderTasks()
        fetchWeather(weatherLabel)
    }

    private fun open(url: String) { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) }

    private fun readTasks(): MutableList<String> =
        prefs.getString("tasks", "")!!.split("\n").filter { it.isNotBlank() }.toMutableList()

    private fun addTask() {
        val value = taskInput.text.toString().trim()
        if (value.isEmpty()) return
        val tasks = readTasks(); tasks.add(value)
        prefs.edit().putString("tasks", tasks.joinToString("\n")).apply()
        taskInput.setText(""); renderTasks()
    }

    private fun renderTasks() {
        taskList.removeAllViews()
        val tasks = readTasks()
        tasks.forEachIndexed { index, task ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val text = TextView(this).apply { this.text = task; textSize = 15f; setTextColor(0xFF53627A.toInt()); setPadding(4, 8, 4, 8) }
            val delete = Button(this).apply { text = "×"; setOnClickListener {
                val updated = readTasks(); updated.removeAt(index)
                prefs.edit().putString("tasks", updated.joinToString("\n")).apply(); renderTasks()
            } }
            row.addView(text, LinearLayout.LayoutParams(0, -2, 1f)); row.addView(delete)
            taskList.addView(row)
        }
        val summary = if (tasks.isEmpty()) "TO-DO  •  No tasks yet" else "TO-DO  •  ${tasks.size} tasks"
        prefs.edit().putString("tasks_summary", summary).apply()
        refreshWidget()
    }

    private fun fetchWeather(label: TextView) {
        thread {
            try {
                val json = URL("https://api.open-meteo.com/v1/forecast?latitude=10.06&longitude=76.63&current=temperature_2m,weather_code&timezone=Asia%2FKolkata").readText()
                val current = JSONObject(json).getJSONObject("current")
                val temp = current.getDouble("temperature_2m").toInt()
                val code = current.getInt("weather_code")
                val desc = when (code) { 0 -> "Clear"; 1,2 -> "Partly cloudy"; 3 -> "Cloudy"; in 51..67 -> "Rain"; in 80..82 -> "Showers"; in 95..99 -> "Thunderstorm"; else -> "Current conditions" }
                val text = "Kotamangalam: $temp°C · $desc"
                prefs.edit().putString("weather", text).apply()
                runOnUiThread { label.text = text; refreshWidget() }
            } catch (_: Exception) { runOnUiThread { label.text = "Weather unavailable. Check internet." } }
        }
    }

    private fun refreshWidget() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, DashboardWidgetProvider::class.java))
        ids.forEach { DashboardWidgetProvider.updateWidget(this, manager, it) }
    }
}
