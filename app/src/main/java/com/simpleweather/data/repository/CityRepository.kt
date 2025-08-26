package com.simpleweather.data.repository

import com.simpleweather.data.api.NetworkClient
import com.simpleweather.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 城市数据仓库
 */
class CityRepository {
    
    private val geoApiService = NetworkClient.geoApiService
    
    /**
     * 搜索城市
     */
    suspend fun searchCities(query: String): WeatherResponse<List<QWeatherLocation>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = geoApiService.searchCity(query)
                
                if (response.isSuccessful && response.body() != null) {
                    val geoResponse = response.body()!!
                    if (geoResponse.code == "200") {
                        WeatherResponse.Success(geoResponse.location)
                    } else {
                        WeatherResponse.Error("搜索失败: ${geoResponse.code}")
                    }
                } else {
                    WeatherResponse.Error("搜索失败: ${response.code()}")
                }
            } catch (e: Exception) {
                WeatherResponse.Error("网络请求失败", e)
            }
        }
    }
    
    /**
     * 获取热门城市（从API或本地缓存）
     */
    suspend fun getPopularCities(): List<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = geoApiService.getTopCities()
                
                if (response.isSuccessful && response.body() != null) {
                    val geoResponse = response.body()!!
                    if (geoResponse.code == "200") {
                        geoResponse.location.map { it.name }
                    } else {
                        getDefaultPopularCities()
                    }
                } else {
                    getDefaultPopularCities()
                }
            } catch (e: Exception) {
                getDefaultPopularCities()
            }
        }
    }
    
    /**
     * 默认热门城市列表
     */
    private fun getDefaultPopularCities(): List<String> {
        return listOf(
            "北京", "上海", "广州", "深圳",
            "杭州", "南京", "武汉", "成都", 
            "西安", "重庆", "天津", "苏州",
            "青岛", "长沙", "大连", "厦门",
            "济南", "福州", "昆明", "沈阳"
        )
    }
}