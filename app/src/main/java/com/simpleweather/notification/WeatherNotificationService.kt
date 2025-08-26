package com.simpleweather.notification

import android.content.Context
import androidx.work.*
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.simpleweather.data.model.*
import com.simpleweather.data.repository.WeatherRepository
import com.simpleweather.ui.activity.SettingsActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * 天气通知服务 - 使用WorkManager实现后台定期通知
 */
class WeatherNotificationService(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    companion object {
        private const val WORK_NAME = "WeatherNotificationWork"
        private const val SEVERE_WEATHER_WORK_NAME = "SevereWeatherNotificationWork"
        private const val TAG = "WeatherNotificationService"
        
        /**
         * 启动天气通知定期任务
         */
        fun startNotifications(context: Context) {
            // 检查用户是否启用了通知
            if (!SettingsActivity().isWeatherNotificationEnabled(context)) {
                return
            }
            
            val workManager = WorkManager.getInstance(context)
            
            // 创建定期工作请求 - 每天上午8点
            val dailyNotificationRequest = PeriodicWorkRequestBuilder<WeatherNotificationService>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .setRequiresBatteryNotLow(true)
                        .build()
                )
                .addTag("daily_weather")
                .build()

            // 启动工作
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.REPLACE,
                dailyNotificationRequest
            )
        }
        
        /**
         * 停止天气通知
         */
        fun stopNotifications(context: Context) {
            val workManager = WorkManager.getInstance(context)
            workManager.cancelUniqueWork(WORK_NAME)
            workManager.cancelUniqueWork(SEVERE_WEATHER_WORK_NAME)
        }
        
        /**
         * 计算到明天上午8点的延迟时间
         */
        private fun calculateInitialDelay(): Long {
            val calendar = java.util.Calendar.getInstance()
            val now = calendar.timeInMillis
            
            // 设置为明天上午8点
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 8)
            calendar.set(java.util.Calendar.MINUTE, 0)
            calendar.set(java.util.Calendar.SECOND, 0)
            
            return calendar.timeInMillis - now
        }
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                // 获取当前位置的天气数据
                val repository = WeatherRepository(applicationContext)
                val notificationManager = WeatherNotificationManager.getInstance(applicationContext)
                
                // 尝试获取保存的城市或使用默认城市
                val cityName = getSelectedCity() ?: "北京"
                
                // 获取天气数据
                val weatherResult = repository.getCurrentWeatherByCity(cityName)
                
                when (weatherResult) {
                    is WeatherResponse.Success -> {
                        val weatherData = weatherResult.data
                        
                        // 发送每日天气通知
                        if (SettingsActivity().isWeatherNotificationEnabled(applicationContext)) {
                            notificationManager.sendDailyWeatherNotification(weatherData)
                        }
                        
                        // 检查是否需要发送恶劣天气预警
                        if (SettingsActivity().isSevereWeatherAlertEnabled(applicationContext)) {
                            notificationManager.sendSevereWeatherAlert(weatherData)
                        }
                        
                        Result.success()
                    }
                    is WeatherResponse.Error -> {
                        // 网络错误或API错误，重试
                        Result.retry()
                    }
                    is WeatherResponse.Loading -> {
                        // 这种情况不应该在suspend函数中出现
                        Result.retry()
                    }
                }
            } catch (e: Exception) {
                // 记录错误并重试
                e.printStackTrace()
                Result.retry()
            }
        }
    }
    
    /**
     * 获取用户选择的城市
     */
    private fun getSelectedCity(): String? {
        return try {
            val sharedPrefs = applicationContext.getSharedPreferences("weather_settings", Context.MODE_PRIVATE)
            sharedPrefs.getString("selected_city", null)
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * 实时天气监控服务 - 监控恶劣天气并及时预警
 */
class SevereWeatherMonitorService(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    
    companion object {
        /**
         * 启动恶劣天气监控 - 每2小时检查一次
         */
        fun startSevereWeatherMonitoring(context: Context) {
            val workManager = WorkManager.getInstance(context)
            
            val severeWeatherRequest = PeriodicWorkRequestBuilder<SevereWeatherMonitorService>(
                2, TimeUnit.HOURS
            )
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .addTag("severe_weather_monitor")
                .build()

            workManager.enqueueUniquePeriodicWork(
                "SevereWeatherMonitor",
                ExistingPeriodicWorkPolicy.KEEP,
                severeWeatherRequest
            )
        }
    }

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                if (!SettingsActivity().isSevereWeatherAlertEnabled(applicationContext)) {
                    return@withContext Result.success()
                }
                
                val repository = WeatherRepository(applicationContext)
                val notificationManager = WeatherNotificationManager.getInstance(applicationContext)
                
                // 获取当前天气
                val cityName = getSelectedCity() ?: "北京"
                val weatherResult = repository.getCurrentWeatherByCity(cityName)
                
                when (weatherResult) {
                    is WeatherResponse.Success -> {
                        val weatherData = weatherResult.data
                        
                        // 检查恶劣天气
                        notificationManager.sendSevereWeatherAlert(weatherData)
                        
                        Result.success()
                    }
                    is WeatherResponse.Error -> {
                        Result.retry()
                    }
                    is WeatherResponse.Loading -> {
                        Result.retry()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure()
            }
        }
    }
    
    private fun getSelectedCity(): String? {
        return try {
            val sharedPrefs = applicationContext.getSharedPreferences("weather_settings", Context.MODE_PRIVATE)
            sharedPrefs.getString("selected_city", null)
        } catch (e: Exception) {
            null
        }
    }
}