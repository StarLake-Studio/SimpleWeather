package com.simpleweather.ui.activity

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simpleweather.R
import com.simpleweather.databinding.ActivitySettingsBinding
import com.simpleweather.notification.WeatherNotificationService
import com.simpleweather.data.local.WeatherCacheManager

/**
 * 应用设置页面
 */
class SettingsActivity : AppCompatActivity() {

    companion object {
        // SharedPreferences keys
        private const val PREF_NAME = "weather_settings"
        private const val KEY_TEMPERATURE_UNIT = "temperature_unit"
        private const val KEY_AUTO_REFRESH = "auto_refresh"
        private const val KEY_REFRESH_INTERVAL = "refresh_interval"
        private const val KEY_WEATHER_NOTIFICATION = "weather_notification"
        private const val KEY_SEVERE_WEATHER_ALERT = "severe_weather_alert"
        
        // 温度单位
        const val UNIT_CELSIUS = "celsius"
        const val UNIT_FAHRENHEIT = "fahrenheit"
        
        // 刷新间隔（分钟）
        const val INTERVAL_30_MIN = 30
        const val INTERVAL_1_HOUR = 60
        const val INTERVAL_2_HOUR = 120
        const val INTERVAL_6_HOUR = 360
    }

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var sharedPrefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadSettings()
        setupListeners()
    }

    private fun setupUI() {
        // 设置工具栏
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 初始化SharedPreferences
        sharedPrefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    private fun loadSettings() {
        // 加载温度单位设置
        val temperatureUnit = sharedPrefs.getString(KEY_TEMPERATURE_UNIT, UNIT_CELSIUS) ?: UNIT_CELSIUS
        updateTemperatureUnitSummary(temperatureUnit)

        // 加载自动刷新设置
        val autoRefresh = sharedPrefs.getBoolean(KEY_AUTO_REFRESH, true)
        binding.autoRefreshSwitch.isChecked = autoRefresh
        updateRefreshIntervalVisibility(autoRefresh)

        // 加载刷新间隔设置
        val refreshInterval = sharedPrefs.getInt(KEY_REFRESH_INTERVAL, INTERVAL_1_HOUR)
        updateRefreshIntervalSummary(refreshInterval)

        // 加载通知设置
        val weatherNotification = sharedPrefs.getBoolean(KEY_WEATHER_NOTIFICATION, false)
        binding.weatherNotificationSwitch.isChecked = weatherNotification

        val severeWeatherAlert = sharedPrefs.getBoolean(KEY_SEVERE_WEATHER_ALERT, true)
        binding.severeWeatherSwitch.isChecked = severeWeatherAlert
    }

    private fun setupListeners() {
        // 温度单位选择
        binding.temperatureUnitCard.setOnClickListener {
            showTemperatureUnitDialog()
        }

        // 自动刷新开关
        binding.autoRefreshSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit()
                .putBoolean(KEY_AUTO_REFRESH, isChecked)
                .apply()
            updateRefreshIntervalVisibility(isChecked)
        }

        // 刷新间隔选择
        binding.refreshIntervalCard.setOnClickListener {
            if (binding.autoRefreshSwitch.isChecked) {
                showRefreshIntervalDialog()
            }
        }

        // 天气通知开关
        binding.weatherNotificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit()
                .putBoolean(KEY_WEATHER_NOTIFICATION, isChecked)
                .apply()
            
            if (isChecked) {
                WeatherNotificationService.startNotifications(this@SettingsActivity)
                Toast.makeText(this@SettingsActivity, "天气通知已开启", Toast.LENGTH_SHORT).show()
            } else {
                WeatherNotificationService.stopNotifications(this@SettingsActivity)
                Toast.makeText(this@SettingsActivity, "天气通知已关闭", Toast.LENGTH_SHORT).show()
            }
        }

        // 恶劣天气预警开关
        binding.severeWeatherSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit()
                .putBoolean(KEY_SEVERE_WEATHER_ALERT, isChecked)
                .apply()
        }

        // 清除缓存
        binding.clearCacheCard.setOnClickListener {
            showClearCacheDialog()
        }

        // 关于应用
        binding.aboutCard.setOnClickListener {
            showAboutDialog()
        }
    }

    private fun showTemperatureUnitDialog() {
        val currentUnit = sharedPrefs.getString(KEY_TEMPERATURE_UNIT, UNIT_CELSIUS)
        val options = arrayOf("摄氏度 (°C)", "华氏度 (°F)")
        val selectedIndex = if (currentUnit == UNIT_FAHRENHEIT) 1 else 0

        AlertDialog.Builder(this)
            .setTitle("选择温度单位")
            .setSingleChoiceItems(options, selectedIndex) { dialog, which ->
                val newUnit = if (which == 0) UNIT_CELSIUS else UNIT_FAHRENHEIT
                sharedPrefs.edit()
                    .putString(KEY_TEMPERATURE_UNIT, newUnit)
                    .apply()
                updateTemperatureUnitSummary(newUnit)
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showRefreshIntervalDialog() {
        val currentInterval = sharedPrefs.getInt(KEY_REFRESH_INTERVAL, INTERVAL_1_HOUR)
        val options = arrayOf("30分钟", "1小时", "2小时", "6小时")
        val intervals = arrayOf(INTERVAL_30_MIN, INTERVAL_1_HOUR, INTERVAL_2_HOUR, INTERVAL_6_HOUR)
        val selectedIndex = intervals.indexOf(currentInterval).takeIf { it >= 0 } ?: 1

        AlertDialog.Builder(this)
            .setTitle("选择刷新频率")
            .setSingleChoiceItems(options, selectedIndex) { dialog, which ->
                val newInterval = intervals[which]
                sharedPrefs.edit()
                    .putInt(KEY_REFRESH_INTERVAL, newInterval)
                    .apply()
                updateRefreshIntervalSummary(newInterval)
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showClearCacheDialog() {
        AlertDialog.Builder(this)
            .setTitle("清除缓存")
            .setMessage("确定要清除所有缓存数据吗？这将删除已保存的天气数据。")
            .setPositiveButton("确定") { _, _ ->
                clearCache()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("关于简易天气")
            .setMessage("""
                简易天气 v1.0
                
                一款简洁美观的天气应用，提供准确的天气信息和预报。
                
                功能特色：
                • 实时天气信息
                • 24小时和7天预报
                • 多城市管理
                • 离线缓存
                • Material Design 3 设计
                
                数据来源：和风天气API
                
                © 2024 StarLake Studio
            """.trimIndent())
            .setPositiveButton("确定", null)
            .show()
    }

    private fun clearCache() {
        try {
            val cacheManager = WeatherCacheManager.getInstance(this)
            cacheManager.clearAllCache()
            Toast.makeText(this, "缓存已清除", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "清除缓存失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTemperatureUnitSummary(unit: String) {
        val summary = when (unit) {
            UNIT_FAHRENHEIT -> "华氏度 (°F)"
            else -> "摄氏度 (°C)"
        }
        binding.temperatureUnitSummary.text = summary
    }

    private fun updateRefreshIntervalSummary(interval: Int) {
        val summary = when (interval) {
            INTERVAL_30_MIN -> "每30分钟"
            INTERVAL_2_HOUR -> "每2小时"
            INTERVAL_6_HOUR -> "每6小时"
            else -> "每1小时"
        }
        binding.refreshIntervalSummary.text = summary
    }

    private fun updateRefreshIntervalVisibility(enabled: Boolean) {
        binding.refreshIntervalCard.alpha = if (enabled) 1.0f else 0.5f
        binding.refreshIntervalCard.isEnabled = enabled
    }

    /**
     * 获取温度单位设置
     */
    fun getTemperatureUnit(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_TEMPERATURE_UNIT, UNIT_CELSIUS) ?: UNIT_CELSIUS
    }

    /**
     * 获取自动刷新设置
     */
    fun isAutoRefreshEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_AUTO_REFRESH, true)
    }

    /**
     * 获取刷新间隔设置
     */
    fun getRefreshInterval(context: Context): Int {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_REFRESH_INTERVAL, INTERVAL_1_HOUR)
    }

    /**
     * 获取通知设置
     */
    fun isWeatherNotificationEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_WEATHER_NOTIFICATION, false)
    }

    /**
     * 获取恶劣天气预警设置
     */
    fun isSevereWeatherAlertEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_SEVERE_WEATHER_ALERT, true)
    }
}