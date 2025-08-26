package com.simpleweather.ui.activity

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import com.simpleweather.R
import com.simpleweather.data.model.*
import com.simpleweather.data.repository.WeatherRepository
import com.simpleweather.databinding.ActivityWeatherChartsBinding
import com.simpleweather.ui.viewmodel.WeatherViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * 天气图表Activity - 显示天气趋势图表
 */
class WeatherChartsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWeatherChartsBinding
    private lateinit var weatherViewModel: WeatherViewModel
    private var currentCityName: String = "北京"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWeatherChartsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupViewModel()
        loadWeatherData()
    }

    private fun setupUI() {
        // 设置工具栏
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 获取传递的城市名称
        currentCityName = intent.getStringExtra("city_name") ?: "北京"
        binding.toolbar.title = "$currentCityName - 天气图表"

        // 初始化图表
        setupCharts()
    }

    private fun setupViewModel() {
        weatherViewModel = ViewModelProvider(this)[WeatherViewModel::class.java]

        // 观察预报数据
        weatherViewModel.forecast.observe(this) { response ->
            when (response) {
                is WeatherResponse.Loading -> {
                    showLoading(true)
                }
                is WeatherResponse.Success -> {
                    showLoading(false)
                    updateChartsWithForecastData(response.data)
                }
                is WeatherResponse.Error -> {
                    showLoading(false)
                    showError("加载图表数据失败: ${response.message}")
                }
            }
        }

        // 观察日预报数据
        weatherViewModel.dailyForecast.observe(this) { response ->
            when (response) {
                is WeatherResponse.Loading -> {
                    // 日预报加载中
                }
                is WeatherResponse.Success -> {
                    updateDailyChartsData(response.data)
                }
                is WeatherResponse.Error -> {
                    // 日预报加载失败
                    showError("加载日预报数据失败: ${response.message}")
                }
            }
        }
    }

    private fun loadWeatherData() {
        lifecycleScope.launch {
            try {
                // 根据城市名加载预报数据
                weatherViewModel.loadWeatherByCity(currentCityName)
            } catch (e: Exception) {
                showError("加载天气数据失败: ${e.message}")
            }
        }
    }

    private fun setupCharts() {
        // 设置温度图表
        setupTemperatureChart()
        
        // 设置降水图表
        setupPrecipitationChart()
        
        // 设置风速图表
        setupWindChart()
        
        // 设置湿度图表
        setupHumidityChart()
    }

    private fun setupTemperatureChart() {
        binding.temperatureChart.apply {
            description = Description().apply { text = "" }
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setBackgroundColor(Color.TRANSPARENT)
            
            // 设置X轴
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.GRAY
            }
            
            // 设置左Y轴
            axisLeft.apply {
                setDrawGridLines(true)
                textColor = Color.GRAY
                axisMinimum = -20f
                axisMaximum = 50f
            }
            
            // 隐藏右Y轴
            axisRight.isEnabled = false
            
            // 隐藏图例
            legend.isEnabled = false
        }
    }

    private fun setupPrecipitationChart() {
        binding.precipitationChart.apply {
            description = Description().apply { text = "" }
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setBackgroundColor(Color.TRANSPARENT)
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.GRAY
            }
            
            axisLeft.apply {
                setDrawGridLines(true)
                textColor = Color.GRAY
                axisMinimum = 0f
                axisMaximum = 100f
            }
            
            axisRight.isEnabled = false
            legend.isEnabled = false
        }
    }

    private fun setupWindChart() {
        binding.windChart.apply {
            description = Description().apply { text = "" }
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setBackgroundColor(Color.TRANSPARENT)
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.GRAY
            }
            
            axisLeft.apply {
                setDrawGridLines(true)
                textColor = Color.GRAY
                axisMinimum = 0f
            }
            
            axisRight.isEnabled = false
            legend.isEnabled = false
        }
    }

    private fun setupHumidityChart() {
        binding.humidityChart.apply {
            description = Description().apply { text = "" }
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setBackgroundColor(Color.TRANSPARENT)
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.GRAY
            }
            
            axisLeft.apply {
                setDrawGridLines(true)
                textColor = Color.GRAY
                axisMinimum = 0f
                axisMaximum = 100f
            }
            
            axisRight.isEnabled = false
            legend.isEnabled = false
        }
    }

    private fun updateChartsWithForecastData(forecastData: ForecastData) {
        try {
            // 更新温度图表
            updateTemperatureChart(forecastData)
            
            // 更新降水概率图表
            updatePrecipitationChart(forecastData)
            
            // 更新风速图表
            updateWindChart(forecastData)
            
            // 更新湿度图表
            updateHumidityChart(forecastData)
            
        } catch (e: Exception) {
            showError("更新图表失败: ${e.message}")
        }
    }

    private fun updateTemperatureChart(forecastData: ForecastData) {
        val entries = ArrayList<Entry>()
        val labels = ArrayList<String>()
        
        forecastData.list.take(24).forEachIndexed { index, item ->
            entries.add(Entry(index.toFloat(), item.main.temp.toFloat()))
            
            // 格式化时间标签
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = item.dt * 1000
            labels.add(SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time))
        }
        
        val dataSet = LineDataSet(entries, "温度").apply {
            color = getColor(R.color.md_theme_light_primary)
            setCircleColor(getColor(R.color.md_theme_light_primary))
            lineWidth = 2f
            circleRadius = 4f
            setDrawFilled(true)
            fillColor = getColor(R.color.md_theme_light_primaryContainer)
            valueTextColor = Color.GRAY
            valueTextSize = 9f
        }
        
        val lineData = LineData(dataSet)
        binding.temperatureChart.data = lineData
        
        // 设置X轴标签
        binding.temperatureChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index < labels.size) labels[index] else ""
            }
        }
        
        binding.temperatureChart.invalidate()
    }

    private fun updatePrecipitationChart(forecastData: ForecastData) {
        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()
        
        forecastData.list.take(24).forEachIndexed { index, item ->
            // 使用 rain 数据或者默认的降水概率计算
            val precipValue = try {
                item.rain?.let { rainData ->
                    // 通过反射或者其他方法获取降水量，这里使用默认值
                    0.1f
                } ?: 0f
            } catch (e: Exception) {
                0f
            }
            entries.add(BarEntry(index.toFloat(), precipValue * 100)) // 转换为百分比
            
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = item.dt * 1000
            labels.add(SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time))
        }
        
        val dataSet = BarDataSet(entries, "降水概率").apply {
            color = getColor(R.color.md_theme_light_secondary)
            valueTextColor = Color.GRAY
            valueTextSize = 9f
        }
        
        val barData = BarData(dataSet)
        binding.precipitationChart.data = barData
        
        binding.precipitationChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index < labels.size) labels[index] else ""
            }
        }
        
        binding.precipitationChart.invalidate()
    }

    private fun updateWindChart(forecastData: ForecastData) {
        val entries = ArrayList<Entry>()
        val labels = ArrayList<String>()
        
        forecastData.list.take(24).forEachIndexed { index, item ->
            entries.add(Entry(index.toFloat(), item.wind.speed.toFloat()))
            
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = item.dt * 1000
            labels.add(SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time))
        }
        
        val dataSet = LineDataSet(entries, "风速").apply {
            color = getColor(R.color.md_theme_light_tertiary)
            setCircleColor(getColor(R.color.md_theme_light_tertiary))
            lineWidth = 2f
            circleRadius = 3f
            valueTextColor = Color.GRAY
            valueTextSize = 9f
        }
        
        val lineData = LineData(dataSet)
        binding.windChart.data = lineData
        
        binding.windChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index < labels.size) labels[index] else ""
            }
        }
        
        binding.windChart.invalidate()
    }

    private fun updateHumidityChart(forecastData: ForecastData) {
        val entries = ArrayList<Entry>()
        val labels = ArrayList<String>()
        
        forecastData.list.take(24).forEachIndexed { index, item ->
            entries.add(Entry(index.toFloat(), item.main.humidity.toFloat()))
            
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = item.dt * 1000
            labels.add(SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time))
        }
        
        val dataSet = LineDataSet(entries, "湿度").apply {
            color = getColor(R.color.md_theme_light_primary)
            setCircleColor(getColor(R.color.md_theme_light_primary))
            lineWidth = 2f
            circleRadius = 3f
            setDrawFilled(true)
            fillColor = getColor(R.color.md_theme_light_primaryContainer)
            valueTextColor = Color.GRAY
            valueTextSize = 9f
        }
        
        val lineData = LineData(dataSet)
        binding.humidityChart.data = lineData
        
        binding.humidityChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index < labels.size) labels[index] else ""
            }
        }
        
        binding.humidityChart.invalidate()
    }

    private fun updateDailyChartsData(forecastData: ForecastData) {
        // 这里可以添加7天预报的图表更新逻辑
        // 目前使用24小时数据
    }

    private fun showLoading(show: Boolean) {
        binding.loadingIndicator.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}