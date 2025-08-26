package com.simpleweather.utils

/**
 * 温度单位转换工具类
 */
object TemperatureUtils {
    
    /**
     * 摄氏度转华氏度
     */
    fun celsiusToFahrenheit(celsius: Double): Double {
        return celsius * 9 / 5 + 32
    }
    
    /**
     * 华氏度转摄氏度
     */
    fun fahrenheitToCelsius(fahrenheit: Double): Double {
        return (fahrenheit - 32) * 5 / 9
    }
    
    /**
     * 格式化温度显示（带单位）
     */
    fun formatTemperature(temperature: Double, useCelsius: Boolean = true): String {
        return if (useCelsius) {
            "${temperature.toInt()}°C"
        } else {
            "${celsiusToFahrenheit(temperature).toInt()}°F"
        }
    }
    
    /**
     * 简单格式化温度显示（只有度数符号）
     */
    fun formatTemperatureSimple(temperature: Double): String {
        return "${temperature.toInt()}°"
    }
    
    /**
     * 根据温度获取颜色提示
     */
    fun getTemperatureColorHint(temperature: Double): String {
        return when {
            temperature >= 35 -> "极热"
            temperature >= 30 -> "炎热"  
            temperature >= 25 -> "温暖"
            temperature >= 20 -> "舒适"
            temperature >= 15 -> "凉爽"
            temperature >= 10 -> "较冷"
            temperature >= 0 -> "寒冷"
            else -> "严寒"
        }
    }
    
    /**
     * 获取体感温度描述
     */
    fun getFeelsLikeDescription(actualTemp: Double, feelsLike: Double): String {
        val diff = feelsLike - actualTemp
        return when {
            diff > 3 -> "感觉比实际温度热"
            diff < -3 -> "感觉比实际温度冷"
            else -> "体感温度与实际温度接近"
        }
    }
}