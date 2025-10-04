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
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.MoodRepository
import com.sliit.wellness.databinding.FragmentMoodTrendBinding
import com.sliit.wellness.domain.GetMoodTrendWeek

class MoodTrendFragment : Fragment() {
    private var _binding: FragmentMoodTrendBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMoodTrendBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val repo = MoodRepository(PrefStore(requireContext()))
        val trend = GetMoodTrendWeek(repo).invoke() // Map<Int, Int>
        val hasData = trend.values.any { it > 0 }
        if (!hasData) {
            binding.trendEmpty.visibility = View.VISIBLE
            binding.barChart.visibility = View.GONE
            return
        }
        binding.trendEmpty.visibility = View.GONE
        binding.barChart.visibility = View.VISIBLE

        val entries = trend.entries.map { (day, value) -> BarEntry(day.toFloat(), value.toFloat()) }
        val dataSet = BarDataSet(entries, "Mood Score").apply {
            color = Color.parseColor("#FF7EAA")
            valueTextSize = 10f
            valueTextColor = Color.DKGRAY
        }
        binding.barChart.apply {
            data = BarData(dataSet).apply {
                barWidth = 0.6f
            }
            description.isEnabled = false
            axisRight.isEnabled = false
            setDrawGridBackground(false)
            legend.isEnabled = false
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            xAxis.setDrawGridLines(false)
            xAxis.valueFormatter = object : ValueFormatter() {
                private val days = arrayOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
                override fun getFormattedValue(value: Float): String {
                    val idx = (value.toInt() - 1).coerceIn(0,6)
                    return days[idx]
                }
            }
            axisLeft.axisMinimum = 0f
            axisLeft.granularity = 1f
            axisLeft.setDrawGridLines(true)
            setFitBars(true)
            animateY(700)
            invalidate()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
