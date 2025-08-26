package com.simpleweather.data.api

import com.simpleweather.data.model.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 和风天气 API 服务接口
 */
interface WeatherApiService {
    
    companion object {
        // 和风天气API基础URL
        const val BASE_URL = "https://devapi.qweather.com/v7/"
        // Geo API URL
        const val GEO_BASE_URL = "https://geoapi.qweather.com/v2/"
        // 请替换为你的和风天气API密钥
        const val API_KEY = "YOUR_QWEATHER_API_KEY_HERE"
    }
    
    /**
     * 根据坐标获取当前天气
     */
    @GET("weather/now")
    suspend fun getCurrentWeatherByCoordinates(
        @Query("location") location: String, // 经度,纬度 格式：116.41,39.92
        @Query("key") apiKey: String = API_KEY
    ): Response<QWeatherCurrentResponse>
    
    /**
     * 根据城市ID获取当前天气
     */
    @GET("weather/now")
    suspend fun getCurrentWeatherByLocationId(
        @Query("location") locationId: String, // 和风天气城市ID
        @Query("key") apiKey: String = API_KEY
    ): Response<QWeatherCurrentResponse>
    
    /**
     * 根据坐标获取7天天气预报
     */
    @GET("weather/7d")
    suspend fun get7DaysForecastByCoordinates(
        @Query("location") location: String,
        @Query("key") apiKey: String = API_KEY
    ): Response<QWeatherForecastResponse>
    
    /**
     * 根据城市ID获取7天天气预报
     */
    @GET("weather/7d")
    suspend fun get7DaysForecastByLocationId(
        @Query("location") locationId: String,
        @Query("key") apiKey: String = API_KEY
    ): Response<QWeatherForecastResponse>
    
    /**
     * 根据坐标获取24小时天气预报
     */
    @GET("weather/24h")
    suspend fun get24HoursForecastByCoordinates(
        @Query("location") location: String,
        @Query("key") apiKey: String = API_KEY
    ): Response<QWeatherHourlyResponse>
    
    /**
     * 根据城市ID获取24小时天气预报
     */
    @GET("weather/24h")
    suspend fun get24HoursForecastByLocationId(
        @Query("location") locationId: String,
        @Query("key") apiKey: String = API_KEY
    ): Response<QWeatherHourlyResponse>
}

/**
 * 和风天气 Geo API 服务接口
 */
interface QWeatherGeoApiService {
    
    /**
     * 城市搜索
     */
    @GET("city/lookup")
    suspend fun searchCity(
        @Query("location") location: String, // 城市名称或坐标
        @Query("key") apiKey: String = WeatherApiService.API_KEY,
        @Query("range") range: String = "world", // 搜索范围，world=全球
        @Query("number") number: Int = 10 // 返回数量
    ): Response<QWeatherGeoResponse>
    
    /**
     * 获取热门城市
     */
    @GET("city/top")
    suspend fun getTopCities(
        @Query("key") apiKey: String = WeatherApiService.API_KEY,
        @Query("range") range: String = "cn",
        @Query("number") number: Int = 20 // 返回数量
    ): Response<QWeatherGeoResponse>
}