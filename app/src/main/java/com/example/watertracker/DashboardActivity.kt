package com.example.watertracker

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.*

class DashboardActivity : AppCompatActivity() {

    lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val tvToday = findViewById<TextView>(R.id.tvToday)
        val tvGoal = findViewById<TextView>(R.id.tvGoal)
        val chart = findViewById<LineChart>(R.id.lineChart)

        prefs = getSharedPreferences("waterApp", MODE_PRIVATE)

        val today = prefs.getInt("count", 0)
        val goal = prefs.getInt("goal", 8)

        tvToday.text = "Today: $today glasses"
        tvGoal.text = "Goal: $goal glasses"

        loadGraph(chart)
    }

    private fun loadGraph(chart: LineChart) {
        val entries = ArrayList<Entry>()

        for (i in 1..7) {
            val value = prefs.getInt("day_$i", 0)
            entries.add(Entry(i.toFloat(), value.toFloat()))
        }

        val dataSet = LineDataSet(entries, "Weekly Intake")
        dataSet.lineWidth = 3f
        dataSet.setDrawCircles(true)
        dataSet.circleRadius = 5f
        dataSet.setDrawValues(false)
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawFilled(true)

        val lineData = LineData(dataSet)

        chart.data = lineData
        chart.description.isEnabled = false
        chart.axisRight.isEnabled = false
        chart.animateY(1200)
        chart.invalidate()
    }
}