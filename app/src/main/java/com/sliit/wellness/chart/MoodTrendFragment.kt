package com.sliit.wellness.chart

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.sliit.wellness.R
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.MoodRepository
import com.sliit.wellness.databinding.FragmentMoodTrendBinding
import com.sliit.wellness.domain.GetMoodTrendDay
import com.sliit.wellness.domain.GetMoodTrendWeek

class MoodTrendFragment : Fragment() {
    private var _binding: FragmentMoodTrendBinding? = null
    private val binding get() = _binding!!

    private lateinit var repo: MoodRepository

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMoodTrendBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        repo = MoodRepository(PrefStore(requireContext()))

        // Setup toggle
        binding.trendToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            when (checkedId) {
                R.id.btnWeeklyTrend -> loadWeekly()
                R.id.btnDailyTrend -> loadDaily()
            }
        }
        // Default selection
        binding.trendToggleGroup.check(R.id.btnWeeklyTrend)
    }

    private fun loadWeekly() {
        binding.chartTitle.text = getString(R.string.weekly_mood_trend)
        val trend = GetMoodTrendWeek(repo).invoke() // Map<Int, Int>
        renderChart(
            entries = trend.entries.map { (day, value) -> BarEntry(day.toFloat(), value.toFloat()) },
            labelsProvider = object : ValueFormatter() {
                private val days = arrayOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
                override fun getFormattedValue(value: Float): String {
                    val idx = (value.toInt() - 1).coerceIn(0,6)
                    return days[idx]
                }
            },
            xGranularity = 1f,
            maxX = 7f,
            hasData = trend.values.any { it > 0 }
        )
    }

    private fun loadDaily() {
        binding.chartTitle.text = getString(R.string.daily_mood_segments)
        val trend = GetMoodTrendDay(repo).invoke() // Map<Int, Int>
        renderChart(
            entries = trend.entries.map { (seg, value) -> BarEntry(seg.toFloat(), value.toFloat()) },
            labelsProvider = object : ValueFormatter() {
                private val segs = arrayOf("0-5","6-11","12-15","16-19","20-23")
                override fun getFormattedValue(value: Float): String {
                    val idx = (value.toInt() - 1).coerceIn(0,4)
                    return segs[idx]
                }
            },
            xGranularity = 1f,
            maxX = 5f,
            hasData = trend.values.any { it > 0 }
        )
    }

    private fun renderChart(
        entries: List<BarEntry>,
        labelsProvider: ValueFormatter,
        xGranularity: Float,
        maxX: Float,
        hasData: Boolean
    ) {
        if (!hasData) {
            binding.trendEmptyLayout.visibility = View.VISIBLE
            binding.barChart.visibility = View.GONE
            return
        } else {
            binding.trendEmptyLayout.visibility = View.GONE
            binding.barChart.visibility = View.VISIBLE
        }
        val dataSet = BarDataSet(entries, "Mood Score").apply {
            color = Color.parseColor("#FF7EAA")
            valueTextSize = 10f
            valueTextColor = Color.DKGRAY
        }
        binding.barChart.apply {
            data = BarData(dataSet).apply { barWidth = 0.6f }
            description.isEnabled = false
            axisRight.isEnabled = false
            setDrawGridBackground(false)
            legend.isEnabled = false
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = xGranularity
            xAxis.axisMinimum = 1f
            xAxis.axisMaximum = maxX
            xAxis.setDrawGridLines(false)
            xAxis.valueFormatter = labelsProvider
            axisLeft.axisMinimum = 0f
            axisLeft.granularity = 1f
            axisLeft.setDrawGridLines(true)
            setFitBars(true)
            animateY(600)
            invalidate()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
