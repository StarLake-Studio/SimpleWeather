package com.simpleweather.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.simpleweather.data.model.*
import com.simpleweather.data.repository.CityRepository
import kotlinx.coroutines.launch

/**
 * 城市搜索ViewModel
 */
class CitySearchViewModel : ViewModel() {
    
    private val repository = CityRepository()
    
    private val _searchResults = MutableLiveData<WeatherResponse<List<QWeatherLocation>>>()
    val searchResults: LiveData<WeatherResponse<List<QWeatherLocation>>> = _searchResults
    
    private val _popularCities = MutableLiveData<List<String>>()
    val popularCities: LiveData<List<String>> = _popularCities
    
    /**
     * 搜索城市
     */
    fun searchCities(query: String) {
        if (query.isBlank()) return
        
        _searchResults.value = WeatherResponse.Loading()
        
        viewModelScope.launch {
            try {
                val result = repository.searchCities(query)
                _searchResults.value = result
            } catch (e: Exception) {
                _searchResults.value = WeatherResponse.Error("搜索失败", e)
            }
        }
    }
    
    /**
     * 加载热门城市
     */
    fun loadPopularCities() {
        viewModelScope.launch {
            try {
                val cities = repository.getPopularCities()
                _popularCities.value = cities
            } catch (e: Exception) {
                // 使用默认热门城市列表
                _popularCities.value = getDefaultPopularCities()
            }
        }
    }
    
    /**
     * 获取默认热门城市列表
     */
    private fun getDefaultPopularCities(): List<String> {
        return listOf(
            "北京", "上海", "广州", "深圳",
            "杭州", "南京", "武汉", "成都",
            "西安", "重庆", "天津", "苏州",
            "青岛", "长沙", "大连", "厦门"
        )
    }
}