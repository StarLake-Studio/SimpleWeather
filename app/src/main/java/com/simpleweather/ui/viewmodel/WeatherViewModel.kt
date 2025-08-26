package com.simpleweather.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.simpleweather.data.model.*
import com.simpleweather.data.repository.WeatherRepository
import kotlinx.coroutines.launch

/**
 * WeatherViewModel - 天气数据管理的ViewModel
 */
class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    
    val repository = WeatherRepository(application)
    
    private val _currentWeather = MutableLiveData<WeatherResponse<WeatherData>>()
    val currentWeather: LiveData<WeatherResponse<WeatherData>> = _currentWeather
    
    private val _forecast = MutableLiveData<WeatherResponse<ForecastData>>()
    val forecast: LiveData<WeatherResponse<ForecastData>> = _forecast
    
    private val _dailyForecast = MutableLiveData<WeatherResponse<ForecastData>>()
    val dailyForecast: LiveData<WeatherResponse<ForecastData>> = _dailyForecast
    
    /**
     * 根据坐标加载天气数据
     */
    suspend fun loadWeatherByCoordinates(latitude: Double, longitude: Double) {
        _currentWeather.value = WeatherResponse.Loading()
        
        viewModelScope.launch {
            try {
                // 加载当前天气
                val weatherResult = repository.getCurrentWeatherByCoordinates(latitude, longitude)
                _currentWeather.value = weatherResult
                
                // 加载小时预报
                val forecastResult = repository.getForecastByCoordinates(latitude, longitude)
                _forecast.value = forecastResult
                
                // 加载日预报
                val dailyResult = repository.getDailyForecastByCoordinates(latitude, longitude)
                _dailyForecast.value = dailyResult
                
            } catch (e: Exception) {
                _currentWeather.value = WeatherResponse.Error("加载天气数据失败", e)
            }
        }
    }
    
    /**
     * 根据城市名加载天气数据
     */
    suspend fun loadWeatherByCity(cityName: String) {
        _currentWeather.value = WeatherResponse.Loading()
        
        viewModelScope.launch {
            try {
                // 加载当前天气
                val weatherResult = repository.getCurrentWeatherByCity(cityName)
                _currentWeather.value = weatherResult
                
                // 加载小时预报
                val forecastResult = repository.getForecastByCity(cityName)
                _forecast.value = forecastResult
                
                // 加载7天预报 - 使用正确的API
                val dailyResult = repository.getDailyForecastByCity(cityName)
                _dailyForecast.value = dailyResult
                
            } catch (e: Exception) {
                _currentWeather.value = WeatherResponse.Error("加载天气数据失败", e)
            }
        }
    }
}