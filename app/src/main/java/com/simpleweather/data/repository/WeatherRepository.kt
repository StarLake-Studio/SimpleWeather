package com.simpleweather.data.repository

import android.content.Context
import com.simpleweather.data.api.NetworkClient
import com.simpleweather.data.local.WeatherCacheManager
import com.simpleweather.data.model.*
import com.simpleweather.utils.DateTimeUtils
import com.simpleweather.utils.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

/**
 * 天气数据仓库 - 适配和风天气API
 */
class WeatherRepository(private val context: Context) {
    
    private val weatherApiService = NetworkClient.weatherApiService
    private val geoApiService = NetworkClient.geoApiService
    private val cacheManager = WeatherCacheManager.getInstance(context)
    
    /**
     * 根据坐标获取当前天气（支持缓存）
     */
    suspend fun getCurrentWeatherByCoordinates(
        latitude: Double,
        longitude: Double
    ): WeatherResponse<WeatherData> {
        return withContext(Dispatchers.IO) {
            val locationKey = cacheManager.generateLocationKey(latitude, longitude)
            
            // 检查网络状态
            if (!NetworkUtils.isNetworkAvailable(context)) {
                // 无网络，尝试使用缓存
                val cachedWeather = cacheManager.getCachedCurrentWeather(locationKey)
                return@withContext if (cachedWeather != null) {
                    WeatherResponse.Success(cachedWeather)
                } else {
                    WeatherResponse.Error("无网络连接，且无缓存数据")
                }
            }
            
            // 有网络，检查缓存是否有效
            if (cacheManager.isCurrentWeatherCacheValid(locationKey)) {
                val cachedWeather = cacheManager.getCachedCurrentWeather(locationKey)
                if (cachedWeather != null) {
                    return@withContext WeatherResponse.Success(cachedWeather)
                }
            }
            
            // 缓存无效或不存在，从网络获取
            try {
                // 使用坐标格式: 经度,纬度
                val location = "$longitude,$latitude"
                val response = weatherApiService.getCurrentWeatherByCoordinates(location)
                
                if (response.isSuccessful && response.body() != null) {
                    val qWeatherResponse = response.body()!!
                    if (qWeatherResponse.code == "200") {
                        // 创建一个虚拟的位置对象
                        val locationObj = QWeatherLocation(
                            name = "当前位置",
                            id = "0",
                            lat = latitude.toString(),
                            lon = longitude.toString(),
                            adm2 = "",
                            adm1 = "",
                            country = "中国",
                            tz = "",
                            utcOffset = "",
                            isDst = "",
                            type = "",
                            rank = "",
                            fxLink = ""
                        )
                        val weatherData = WeatherData.fromQWeather(qWeatherResponse, locationObj)
                        
                        // 缓存数据
                        cacheManager.cacheCurrentWeather(locationKey, weatherData)
                        
                        WeatherResponse.Success(weatherData)
                    } else {
                        WeatherResponse.Error("获取天气数据失败: ${qWeatherResponse.code}")
                    }
                } else {
                    WeatherResponse.Error("获取天气数据失败: ${response.code()}")
                }
            } catch (e: Exception) {
                // 网络请求失败，尝试返回缓存
                val cachedWeather = cacheManager.getCachedCurrentWeather(locationKey)
                if (cachedWeather != null) {
                    WeatherResponse.Success(cachedWeather)
                } else {
                    WeatherResponse.Error("网络请求失败", e)
                }
            }
        }
    }
    
    /**
     * 根据城市名获取当前天气
     */
    suspend fun getCurrentWeatherByCity(cityName: String): WeatherResponse<WeatherData> {
        return withContext(Dispatchers.IO) {
            try {
                // 先搜索城市获取位置ID
                val geoResponse = geoApiService.searchCity(cityName)
                
                if (geoResponse.isSuccessful && geoResponse.body() != null) {
                    val geoData = geoResponse.body()!!
                    if (geoData.code == "200" && geoData.location.isNotEmpty()) {
                        val location = geoData.location.first()
                        
                        // 使用位置ID获取天气
                        val weatherResponse = weatherApiService.getCurrentWeatherByLocationId(location.id)
                        
                        if (weatherResponse.isSuccessful && weatherResponse.body() != null) {
                            val qWeatherResponse = weatherResponse.body()!!
                            if (qWeatherResponse.code == "200") {
                                val weatherData = WeatherData.fromQWeather(qWeatherResponse, location)
                                WeatherResponse.Success(weatherData)
                            } else {
                                WeatherResponse.Error("获取天气数据失败: ${qWeatherResponse.code}")
                            }
                        } else {
                            WeatherResponse.Error("获取天气数据失败: ${weatherResponse.code()}")
                        }
                    } else {
                        WeatherResponse.Error("找不到城市: $cityName")
                    }
                } else {
                    WeatherResponse.Error("城市搜索失败: ${geoResponse.code()}")
                }
            } catch (e: Exception) {
                WeatherResponse.Error("网络请求失败", e)
            }
        }
    }
    
    /**
     * 根据坐标获取天气预报
     */
    suspend fun getForecastByCoordinates(
        latitude: Double,
        longitude: Double
    ): WeatherResponse<ForecastData> {
        return withContext(Dispatchers.IO) {
            try {
                val location = "$longitude,$latitude"
                
                // 获取24小时预报
                val hourlyResponse = weatherApiService.get24HoursForecastByCoordinates(location)
                
                if (hourlyResponse.isSuccessful && hourlyResponse.body() != null) {
                    val hourlyData = hourlyResponse.body()!!
                    if (hourlyData.code == "200") {
                        val virtualLocation = QWeatherLocation(
                            name = "当前位置",
                            id = "0",
                            lat = latitude.toString(),
                            lon = longitude.toString(),
                            adm2 = "", adm1 = "", country = "中国",
                            tz = "", utcOffset = "", isDst = "", type = "", rank = "", fxLink = ""
                        )
                        val forecastData = ForecastData.fromQWeatherHourly(hourlyData, virtualLocation)
                        WeatherResponse.Success(forecastData)
                    } else {
                        WeatherResponse.Error("获取预报数据失败: ${hourlyData.code}")
                    }
                } else {
                    WeatherResponse.Error("获取预报数据失败: ${hourlyResponse.code()}")
                }
            } catch (e: Exception) {
                WeatherResponse.Error("网络请求失败", e)
            }
        }
    }
    
    /**
     * 根据城市名获取天气预报
     */
    suspend fun getForecastByCity(cityName: String): WeatherResponse<ForecastData> {
        return withContext(Dispatchers.IO) {
            try {
                // 先搜索城市
                val geoResponse = geoApiService.searchCity(cityName)
                
                if (geoResponse.isSuccessful && geoResponse.body() != null) {
                    val geoData = geoResponse.body()!!
                    if (geoData.code == "200" && geoData.location.isNotEmpty()) {
                        val location = geoData.location.first()
                        
                        // 获取24小时预报
                        val hourlyResponse = weatherApiService.get24HoursForecastByLocationId(location.id)
                        
                        if (hourlyResponse.isSuccessful && hourlyResponse.body() != null) {
                            val hourlyData = hourlyResponse.body()!!
                            if (hourlyData.code == "200") {
                                val forecastData = ForecastData.fromQWeatherHourly(hourlyData, location)
                                WeatherResponse.Success(forecastData)
                            } else {
                                WeatherResponse.Error("获取预报数据失败: ${hourlyData.code}")
                            }
                        } else {
                            WeatherResponse.Error("获取预报数据失败: ${hourlyResponse.code()}")
                        }
                    } else {
                        WeatherResponse.Error("找不到城市: $cityName")
                    }
                } else {
                    WeatherResponse.Error("城市搜索失败: ${geoResponse.code()}")
                }
            } catch (e: Exception) {
                WeatherResponse.Error("网络请求失败", e)
            }
        }
    }
    
    /**
     * 根据城市名获取7天预报
     */
    suspend fun getDailyForecastByCity(cityName: String): WeatherResponse<ForecastData> {
        return withContext(Dispatchers.IO) {
            try {
                // 先搜索城市
                val geoResponse = geoApiService.searchCity(cityName)
                
                if (geoResponse.isSuccessful && geoResponse.body() != null) {
                    val geoData = geoResponse.body()!!
                    if (geoData.code == "200" && geoData.location.isNotEmpty()) {
                        val location = geoData.location.first()
                        
                        // 获取7天预报
                        val dailyResponse = weatherApiService.get7DaysForecastByLocationId(location.id)
                        
                        if (dailyResponse.isSuccessful && dailyResponse.body() != null) {
                            val dailyData = dailyResponse.body()!!
                            if (dailyData.code == "200") {
                                val forecastData = ForecastData.fromQWeatherDaily(dailyData, location)
                                WeatherResponse.Success(forecastData)
                            } else {
                                WeatherResponse.Error("获取日预报数据失败: ${dailyData.code}")
                            }
                        } else {
                            WeatherResponse.Error("获取日预报数据失败: ${dailyResponse.code()}")
                        }
                    } else {
                        WeatherResponse.Error("找不到城市: $cityName")
                    }
                } else {
                    WeatherResponse.Error("城市搜索失败: ${geoResponse.code()}")
                }
            } catch (e: Exception) {
                WeatherResponse.Error("网络请求失败", e)
            }
        }
    }
    
    /**
     * 根据坐标获取7天预报
     */
    suspend fun getDailyForecastByCoordinates(
        latitude: Double,
        longitude: Double
    ): WeatherResponse<ForecastData> {
        return withContext(Dispatchers.IO) {
            try {
                val location = "$longitude,$latitude"
                val dailyResponse = weatherApiService.get7DaysForecastByCoordinates(location)
                
                if (dailyResponse.isSuccessful && dailyResponse.body() != null) {
                    val dailyData = dailyResponse.body()!!
                    if (dailyData.code == "200") {
                        val virtualLocation = QWeatherLocation(
                            name = "当前位置",
                            id = "0",
                            lat = latitude.toString(),
                            lon = longitude.toString(),
                            adm2 = "", adm1 = "", country = "中国",
                            tz = "", utcOffset = "", isDst = "", type = "", rank = "", fxLink = ""
                        )
                        val forecastData = ForecastData.fromQWeatherDaily(dailyData, virtualLocation)
                        WeatherResponse.Success(forecastData)
                    } else {
                        WeatherResponse.Error("获取日预报数据失败: ${dailyData.code}")
                    }
                } else {
                    WeatherResponse.Error("获取日预报数据失败: ${dailyResponse.code()}")
                }
            } catch (e: Exception) {
                WeatherResponse.Error("网络请求失败", e)
            }
        }
    }
    
    /**
     * 将24小时预报数据转换为小时预报列表 - 确保有24个数据点
     */
    fun convertToHourlyForecast(forecastData: ForecastData): List<HourlyForecast> {
        return forecastData.list.take(24).mapIndexed { index, item -> // 取完整的24个预报
            val time = try {
                // 尝试解析ISO时间格式
                val date = DateTimeUtils.parseISODateTime(item.dtTxt)
                if (date != null) {
                    DateTimeUtils.formatTime(date)
                } else {
                    // 如果解析失败，根据索引生成时间
                    val calendar = java.util.Calendar.getInstance()
                    calendar.add(java.util.Calendar.HOUR_OF_DAY, index)
                    val timeFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                    timeFormat.format(calendar.time)
                }
            } catch (e: Exception) {
                // 如果所有解析都失败，使用索引生成时间
                val calendar = java.util.Calendar.getInstance()
                calendar.add(java.util.Calendar.HOUR_OF_DAY, index)
                val timeFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                timeFormat.format(calendar.time)
            }
            
            HourlyForecast(
                time = time,
                temperature = item.main.temp.toInt(),
                weatherIcon = item.weather.firstOrNull()?.icon ?: "",
                weatherDescription = item.weather.firstOrNull()?.description ?: "",
                precipitation = (item.pop * 100).toInt()
            )
        }
    }
    
    /**
     * 将预报数据转换为日预报列表
     */
    fun convertToDailyForecast(forecastData: ForecastData): List<DailyForecast> {
        val dayFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
        val weekFormat = SimpleDateFormat("EEEE", Locale.getDefault())
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        // 按日期分组
        val groupedByDate = forecastData.list.groupBy { item ->
            try {
                // 如果是日预报格式（yyyy-MM-dd）直接使用
                if (item.dtTxt.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                    item.dtTxt
                } else {
                    // 如果是小时预报格式，提取日期部分
                    item.dtTxt.substring(0, 10)
                }
            } catch (e: Exception) {
                item.dtTxt.substring(0, 10)
            }
        }
        
        return groupedByDate.map { (dateString, items) ->
            val firstItem = items.first()
            
            val date = try {
                DateTimeUtils.parseISODate(dateString) ?: Date()
            } catch (e: Exception) {
                Date()
            }
            
            val maxTemp = items.maxOfOrNull { it.main.tempMax }?.toInt() ?: items.first().main.temp.toInt()
            val minTemp = items.minOfOrNull { it.main.tempMin }?.toInt() ?: items.first().main.temp.toInt()
            
            DailyForecast(
                date = DateTimeUtils.formatDate(date),
                dayOfWeek = DateTimeUtils.getRelativeDateDescription(date),
                maxTemp = maxTemp,
                minTemp = minTemp,
                weatherIcon = firstItem.weather.firstOrNull()?.icon ?: "",
                weatherDescription = firstItem.weather.firstOrNull()?.description ?: "",
                precipitation = (items.maxOfOrNull { it.pop }?.times(100))?.toInt() ?: 0
            )
        }.take(7) // 只取7天
    }
}