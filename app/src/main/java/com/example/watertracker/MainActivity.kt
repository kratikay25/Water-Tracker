package com.example.watertracker

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.*
import me.itangqi.waveloadingview.WaveLoadingView
import java.util.*

class MainActivity : AppCompatActivity() {

    private var count = 0
    private var goal = 8
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val waveView = findViewById<WaveLoadingView>(R.id.waveView)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnDashboard = findViewById<Button>(R.id.btnDashboard)
        val chart = findViewById<LineChart>(R.id.lineChart)

        prefs = getSharedPreferences("waterApp", MODE_PRIVATE)

        requestNotificationPermission()

        count = prefs.getInt("count", 0)
        goal = prefs.getInt("goal", 8)

        updateWave(waveView)
        loadGraph(chart)

        btnAdd.setOnClickListener {
            if (count < goal) {
                count++
                saveTodayData()
                updateWave(waveView)
                loadGraph(chart)

                if (count == goal) {
                    Toast.makeText(this, "🎉 Goal Completed!", Toast.LENGTH_LONG).show()
                }
            }
        }

        btnReset.setOnClickListener {
            count = 0
            saveTodayData()
            updateWave(waveView)
            loadGraph(chart)
        }

        btnDashboard.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        startReminder()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1
                )
            }
        }
    }

    private fun updateWave(wave: WaveLoadingView) {
        val percent = if (goal == 0) 0 else (count * 100) / goal

        wave.progressValue = percent.toFloat()
        wave.centerTitle = "$count / $goal"

        wave.setWaveColor(
            android.graphics.Color.parseColor("#4facfe"),
            android.graphics.Color.parseColor("#00f2fe")
        )
    }

    private fun saveTodayData() {
        val editor = prefs.edit()
        editor.putInt("count", count)

        val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        editor.putInt("day_$day", count)

        editor.apply()
    }

    private fun loadGraph(chart: LineChart) {
        val entries = ArrayList<Entry>()
        for (i in 1..7) {
            val value = prefs.getInt("day_$i", 0)
            entries.add(Entry(i.toFloat(), value.toFloat()))
        }

        val dataSet = LineDataSet(entries, "Weekly Intake")
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawFilled(true)

        chart.data = LineData(dataSet)
        chart.invalidate()
    }

    private fun startReminder() {
        val intent = Intent(this, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager

        val interval = 2 * 60 * 60 * 1000L

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis(),
            interval,
            pendingIntent
        )
    }
}