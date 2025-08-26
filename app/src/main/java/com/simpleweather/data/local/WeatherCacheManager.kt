package com.simpleweather.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simpleweather.data.model.*
import java.util.concurrent.TimeUnit

/**
 * 天气数据缓存管理器
 * 负责本地存储和读取天气数据，提供离线支持
 */
class WeatherCacheManager(context: Context) {
    
    companion object {
        private const val PREF_NAME = "weather_cache"
        private const val KEY_CURRENT_WEATHER = "current_weather_"
        private const val KEY_FORECAST_DATA = "forecast_data_"
        private const val KEY_DAILY_FORECAST = "daily_forecast_"
        private const val KEY_LAST_UPDATE = "last_update_"
        private const val CACHE_EXPIRE_HOURS = 2L // 缓存过期时间：2小时
        
        @Volatile
        private var INSTANCE: WeatherCacheManager? = null
        
        fun getInstance(context: Context): WeatherCacheManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: WeatherCacheManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    
    /**
     * 缓存当前天气数据
     */
    fun cacheCurrentWeather(locationKey: String, weatherData: WeatherData) {
        val weatherJson = gson.toJson(weatherData)
        val currentTime = System.currentTimeMillis()
        
        sharedPrefs.edit()
            .putString(KEY_CURRENT_WEATHER + locationKey, weatherJson)
            .putLong(KEY_LAST_UPDATE + locationKey, currentTime)
            .apply()
    }
    
    /**
     * 获取缓存的当前天气数据
     */
    fun getCachedCurrentWeather(locationKey: String): WeatherData? {
        return try {
            val weatherJson = sharedPrefs.getString(KEY_CURRENT_WEATHER + locationKey, null)
            if (weatherJson != null) {
                gson.fromJson(weatherJson, WeatherData::class.java)
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 缓存预报数据
     */
    fun cacheForecastData(locationKey: String, forecastData: ForecastData) {
        val forecastJson = gson.toJson(forecastData)
        val currentTime = System.currentTimeMillis()
        
        sharedPrefs.edit()
            .putString(KEY_FORECAST_DATA + locationKey, forecastJson)
            .putLong(KEY_LAST_UPDATE + locationKey + "_forecast", currentTime)
            .apply()
    }
    
    /**
     * 获取缓存的预报数据
     */
    fun getCachedForecastData(locationKey: String): ForecastData? {
        return try {
            val forecastJson = sharedPrefs.getString(KEY_FORECAST_DATA + locationKey, null)
            if (forecastJson != null) {
                gson.fromJson(forecastJson, ForecastData::class.java)
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 缓存日预报数据
     */
    fun cacheDailyForecast(locationKey: String, dailyForecast: ForecastData) {
        val dailyJson = gson.toJson(dailyForecast)
        val currentTime = System.currentTimeMillis()
        
        sharedPrefs.edit()
            .putString(KEY_DAILY_FORECAST + locationKey, dailyJson)
            .putLong(KEY_LAST_UPDATE + locationKey + "_daily", currentTime)
            .apply()
    }
    
    /**
     * 获取缓存的日预报数据
     */
    fun getCachedDailyForecast(locationKey: String): ForecastData? {
        return try {
            val dailyJson = sharedPrefs.getString(KEY_DAILY_FORECAST + locationKey, null)
            if (dailyJson != null) {
                gson.fromJson(dailyJson, ForecastData::class.java)
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 检查当前天气缓存是否有效
     */
    fun isCurrentWeatherCacheValid(locationKey: String): Boolean {
        val lastUpdate = sharedPrefs.getLong(KEY_LAST_UPDATE + locationKey, 0L)
        if (lastUpdate == 0L) return false
        
        val currentTime = System.currentTimeMillis()
        val timeDiff = currentTime - lastUpdate
        val expireTime = TimeUnit.HOURS.toMillis(CACHE_EXPIRE_HOURS)
        
        return timeDiff < expireTime
    }
    
    /**
     * 检查预报数据缓存是否有效
     */
    fun isForecastCacheValid(locationKey: String): Boolean {
        val lastUpdate = sharedPrefs.getLong(KEY_LAST_UPDATE + locationKey + "_forecast", 0L)
        if (lastUpdate == 0L) return false
        
        val currentTime = System.currentTimeMillis()
        val timeDiff = currentTime - lastUpdate
        val expireTime = TimeUnit.HOURS.toMillis(CACHE_EXPIRE_HOURS)
        
        return timeDiff < expireTime
    }
    
    /**
     * 检查日预报缓存是否有效
     */
    fun isDailyCacheValid(locationKey: String): Boolean {
        val lastUpdate = sharedPrefs.getLong(KEY_LAST_UPDATE + locationKey + "_daily", 0L)
        if (lastUpdate == 0L) return false
        
        val currentTime = System.currentTimeMillis()
        val timeDiff = currentTime - lastUpdate
        val expireTime = TimeUnit.HOURS.toMillis(CACHE_EXPIRE_HOURS)
        
        return timeDiff < expireTime
    }
    
    /**
     * 获取缓存的最后更新时间
     */
    fun getLastUpdateTime(locationKey: String): Long {
        return sharedPrefs.getLong(KEY_LAST_UPDATE + locationKey, 0L)
    }
    
    /**
     * 清除指定位置的缓存
     */
    fun clearCache(locationKey: String) {
        sharedPrefs.edit()
            .remove(KEY_CURRENT_WEATHER + locationKey)
            .remove(KEY_FORECAST_DATA + locationKey)
            .remove(KEY_DAILY_FORECAST + locationKey)
            .remove(KEY_LAST_UPDATE + locationKey)
            .remove(KEY_LAST_UPDATE + locationKey + "_forecast")
            .remove(KEY_LAST_UPDATE + locationKey + "_daily")
            .apply()
    }
    
    /**
     * 清除所有缓存
     */
    fun clearAllCache() {
        sharedPrefs.edit().clear().apply()
    }
    
    /**
     * 生成位置缓存键
     */
    fun generateLocationKey(latitude: Double, longitude: Double): String {
        return "${latitude.toInt()}_${longitude.toInt()}"
    }
    
    /**
     * 生成城市缓存键
     */
    fun generateCityKey(cityName: String): String {
        return cityName.replace(" ", "_").toLowerCase()
    }
    
    /**
     * 获取缓存信息
     */
    data class CacheInfo(
        val hasCurrentWeather: Boolean,
        val hasForecast: Boolean,
        val hasDailyForecast: Boolean,
        val lastUpdateTime: Long,
        val isValid: Boolean
    )
    
    /**
     * 获取指定位置的缓存信息
     */
    fun getCacheInfo(locationKey: String): CacheInfo {
        val hasCurrentWeather = sharedPrefs.contains(KEY_CURRENT_WEATHER + locationKey)
        val hasForecast = sharedPrefs.contains(KEY_FORECAST_DATA + locationKey)
        val hasDailyForecast = sharedPrefs.contains(KEY_DAILY_FORECAST + locationKey)
        val lastUpdateTime = getLastUpdateTime(locationKey)
        val isValid = isCurrentWeatherCacheValid(locationKey)
        
        return CacheInfo(
            hasCurrentWeather = hasCurrentWeather,
            hasForecast = hasForecast,
            hasDailyForecast = hasDailyForecast,
            lastUpdateTime = lastUpdateTime,
            isValid = isValid
        )
    }
}