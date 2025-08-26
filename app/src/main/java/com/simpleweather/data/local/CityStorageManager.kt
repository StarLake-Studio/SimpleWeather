package com.simpleweather.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simpleweather.data.model.QWeatherLocation

/**
 * 城市数据本地存储管理器
 */
class CityStorageManager(context: Context) {
    
    companion object {
        private const val PREF_NAME = "city_storage"
        private const val KEY_SAVED_CITIES = "saved_cities"
        private const val KEY_CURRENT_CITY = "current_city"
        private const val KEY_USE_GPS = "use_gps"
        private const val KEY_GPS_LATITUDE = "gps_latitude"
        private const val KEY_GPS_LONGITUDE = "gps_longitude"
        
        @Volatile
        private var INSTANCE: CityStorageManager? = null
        
        fun getInstance(context: Context): CityStorageManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CityStorageManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    
    /**
     * 保存城市到收藏列表
     */
    fun saveCityToFavorites(city: QWeatherLocation) {
        val savedCities = getSavedCities().toMutableList()
        
        // 检查是否已存在，避免重复
        if (savedCities.none { it.id == city.id }) {
            savedCities.add(city)
            saveCitiesToPrefs(savedCities)
        }
    }
    
    /**
     * 从收藏列表删除城市
     */
    fun removeCityFromFavorites(cityId: String) {
        val savedCities = getSavedCities().toMutableList()
        savedCities.removeAll { it.id == cityId }
        saveCitiesToPrefs(savedCities)
    }
    
    /**
     * 获取收藏的城市列表
     */
    fun getSavedCities(): List<QWeatherLocation> {
        val citiesJson = sharedPrefs.getString(KEY_SAVED_CITIES, "[]")
        return try {
            val type = object : TypeToken<List<QWeatherLocation>>() {}.type
            gson.fromJson(citiesJson, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * 保存当前选中的城市
     */
    fun setCurrentCity(city: QWeatherLocation) {
        val cityJson = gson.toJson(city)
        sharedPrefs.edit()
            .putString(KEY_CURRENT_CITY, cityJson)
            .putBoolean(KEY_USE_GPS, false)
            .apply()
    }
    
    /**
     * 获取当前选中的城市
     */
    fun getCurrentCity(): QWeatherLocation? {
        val cityJson = sharedPrefs.getString(KEY_CURRENT_CITY, null)
        return try {
            if (cityJson != null) {
                gson.fromJson(cityJson, QWeatherLocation::class.java)
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 设置使用GPS定位
     */
    fun setUseGPS(useGps: Boolean) {
        sharedPrefs.edit()
            .putBoolean(KEY_USE_GPS, useGps)
            .apply()
        
        if (useGps) {
            // 如果启用GPS，清除当前城市设置
            sharedPrefs.edit().remove(KEY_CURRENT_CITY).apply()
        }
    }
    
    /**
     * 是否使用GPS定位
     */
    fun isUsingGPS(): Boolean {
        return sharedPrefs.getBoolean(KEY_USE_GPS, true)
    }
    
    /**
     * 检查城市是否已收藏
     */
    fun isCityFavorited(cityId: String): Boolean {
        return getSavedCities().any { it.id == cityId }
    }
    
    /**
     * 获取默认城市（如果没有设置）
     */
    fun getDefaultCity(): QWeatherLocation {
        return QWeatherLocation(
            name = "北京",
            id = "101010100",
            lat = "39.90498",
            lon = "116.40528",
            adm2 = "北京",
            adm1 = "北京",
            country = "中国",
            tz = "Asia/Shanghai",
            utcOffset = "+08:00",
            isDst = "0",
            type = "city",
            rank = "10",
            fxLink = "https://www.qweather.com/weather/beijing-101010100.html"
        )
    }
    
    /**
     * 清除所有数据
     */
    fun clearAll() {
        sharedPrefs.edit().clear().apply()
    }
    
    /**
     * 保存GPS位置
     */
    fun saveGPSLocation(latitude: Double, longitude: Double) {
        sharedPrefs.edit()
            .putString(KEY_GPS_LATITUDE, latitude.toString())
            .putString(KEY_GPS_LONGITUDE, longitude.toString())
            .apply()
    }
    
    /**
     * 获取保存的GPS位置
     */
    fun getSavedGPSLocation(): Pair<Double, Double>? {
        return try {
            val latStr = sharedPrefs.getString(KEY_GPS_LATITUDE, null)
            val lonStr = sharedPrefs.getString(KEY_GPS_LONGITUDE, null)
            if (latStr != null && lonStr != null) {
                Pair(latStr.toDouble(), lonStr.toDouble())
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 清除GPS位置
     */
    fun clearGPSLocation() {
        sharedPrefs.edit()
            .remove(KEY_GPS_LATITUDE)
            .remove(KEY_GPS_LONGITUDE)
            .apply()
    }
    
    /**
     * 私有方法：保存城市列表到SharedPreferences
     */
    private fun saveCitiesToPrefs(cities: List<QWeatherLocation>) {
        val citiesJson = gson.toJson(cities)
        sharedPrefs.edit()
            .putString(KEY_SAVED_CITIES, citiesJson)
            .apply()
    }
}