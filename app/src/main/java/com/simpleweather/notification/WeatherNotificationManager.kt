package com.simpleweather.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.simpleweather.MainActivity
import com.simpleweather.R
import com.simpleweather.data.model.WeatherData

/**
 * 天气通知管理器
 */
class WeatherNotificationManager(private val context: Context) {

    companion object {
        private const val CHANNEL_ID_DAILY = "weather_daily"
        private const val CHANNEL_ID_SEVERE = "weather_severe"
        private const val NOTIFICATION_ID_DAILY = 1001
        private const val NOTIFICATION_ID_SEVERE = 1002
        
        @Volatile
        private var INSTANCE: WeatherNotificationManager? = null
        
        fun getInstance(context: Context): WeatherNotificationManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: WeatherNotificationManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    init {
        createNotificationChannels()
    }

    /**
     * 创建通知渠道
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 每日天气通知渠道
            val dailyChannel = NotificationChannel(
                CHANNEL_ID_DAILY,
                "每日天气",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "每日天气推送通知"
                enableLights(true)
                enableVibration(false)
            }

            // 恶劣天气预警渠道
            val severeChannel = NotificationChannel(
                CHANNEL_ID_SEVERE,
                "恶劣天气预警",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "恶劣天气预警通知"
                enableLights(true)
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(dailyChannel)
            notificationManager.createNotificationChannel(severeChannel)
        }
    }

    /**
     * 发送每日天气通知
     */
    fun sendDailyWeatherNotification(weatherData: WeatherData) {
        try {
            val temperature = weatherData.main.temp.toInt()
            val description = weatherData.weather.firstOrNull()?.description ?: "未知"
            val cityName = weatherData.name

            val title = "今日天气 - $cityName"
            val content = "$temperature°C，$description\n体感温度 ${weatherData.main.feelsLike.toInt()}°C"

            val notification = createBaseNotification(
                channelId = CHANNEL_ID_DAILY,
                title = title,
                content = content,
                iconRes = getWeatherIcon(weatherData.weather.firstOrNull()?.icon),
                priority = NotificationCompat.PRIORITY_DEFAULT
            )

            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DAILY, notification.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 发送恶劣天气预警通知
     */
    fun sendSevereWeatherAlert(weatherData: WeatherData) {
        try {
            val severeConditions = listOf("thunderstorm", "snow", "rain", "tornado", "squalls")
            val weatherCondition = weatherData.weather.firstOrNull()?.main?.lowercase() ?: ""
            
            if (severeConditions.any { weatherCondition.contains(it) }) {
                val cityName = weatherData.name
                val description = weatherData.weather.firstOrNull()?.description ?: "恶劣天气"
                
                val title = "⚠️ 恶劣天气预警 - $cityName"
                val content = "当前天气：$description\n请注意安全，减少外出"

                val notification = createBaseNotification(
                    channelId = CHANNEL_ID_SEVERE,
                    title = title,
                    content = content,
                    iconRes = R.drawable.ic_warning,
                    priority = NotificationCompat.PRIORITY_HIGH
                ).apply {
                    setVibrate(longArrayOf(0, 500, 200, 500))
                }

                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_SEVERE, notification.build())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 检查温度变化并发送通知
     */
    fun checkTemperatureChangeAlert(currentTemp: Double, previousTemp: Double?, cityName: String) {
        try {
            if (previousTemp != null) {
                val tempDiff = Math.abs(currentTemp - previousTemp)
                if (tempDiff >= 10) { // 温度变化超过10度
                    val direction = if (currentTemp > previousTemp) "升高" else "降低"
                    val title = "温度变化提醒 - $cityName"
                    val content = "温度${direction}了${tempDiff.toInt()}°C\n当前温度：${currentTemp.toInt()}°C"

                    val notification = createBaseNotification(
                        channelId = CHANNEL_ID_DAILY,
                        title = title,
                        content = content,
                        iconRes = R.drawable.ic_temperature,
                        priority = NotificationCompat.PRIORITY_DEFAULT
                    )

                    NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DAILY + 100, notification.build())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 创建基础通知
     */
    private fun createBaseNotification(
        channelId: String,
        title: String,
        content: String,
        iconRes: Int,
        priority: Int
    ): NotificationCompat.Builder {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(priority)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
    }

    /**
     * 根据天气图标代码获取对应的图标资源
     */
    private fun getWeatherIcon(iconCode: String?): Int {
        return when (iconCode?.substring(0, 2)) {
            "01" -> R.drawable.ic_sunny
            "02", "03", "04" -> R.drawable.ic_cloudy
            "09", "10" -> R.drawable.ic_rainy
            "11" -> R.drawable.ic_thunderstorm
            "13" -> R.drawable.ic_snowy
            "50" -> R.drawable.ic_fog
            else -> R.drawable.ic_weather_default
        }
    }

    /**
     * 取消所有通知
     */
    fun cancelAllNotifications() {
        try {
            NotificationManagerCompat.from(context).cancelAll()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 取消特定类型的通知
     */
    fun cancelNotification(notificationId: Int) {
        try {
            NotificationManagerCompat.from(context).cancel(notificationId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}