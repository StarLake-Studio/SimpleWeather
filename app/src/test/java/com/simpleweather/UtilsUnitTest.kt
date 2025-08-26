package com.simpleweather

import com.simpleweather.utils.TemperatureUtils
import com.simpleweather.utils.DateTimeUtils
import org.junit.Test
import org.junit.Assert.*
import java.util.*

/**
 * 工具类单元测试
 */
class UtilsUnitTest {
    
    @Test
    fun temperatureConversion_isCorrect() {
        // 测试摄氏度转华氏度
        val celsius = 25.0
        val fahrenheit = TemperatureUtils.celsiusToFahrenheit(celsius)
        assertEquals(77.0, fahrenheit, 0.1)
        
        // 测试华氏度转摄氏度
        val convertedBack = TemperatureUtils.fahrenheitToCelsius(fahrenheit)
        assertEquals(celsius, convertedBack, 0.1)
    }
    
    @Test
    fun temperatureFormatting_isCorrect() {
        val temperature = 23.7
        
        // 测试摄氏度格式化
        val celsiusFormat = TemperatureUtils.formatTemperature(temperature, true)
        assertEquals("23°C", celsiusFormat)
        
        // 测试华氏度格式化
        val fahrenheitFormat = TemperatureUtils.formatTemperature(temperature, false)
        assertEquals("74°F", fahrenheitFormat)
        
        // 测试简单格式化
        val simpleFormat = TemperatureUtils.formatTemperatureSimple(temperature)
        assertEquals("23°", simpleFormat)
    }
    
    @Test
    fun temperatureColorHint_isCorrect() {
        assertEquals("极热", TemperatureUtils.getTemperatureColorHint(36.0))
        assertEquals("炎热", TemperatureUtils.getTemperatureColorHint(32.0))
        assertEquals("舒适", TemperatureUtils.getTemperatureColorHint(22.0))
        assertEquals("严寒", TemperatureUtils.getTemperatureColorHint(-5.0))
    }
    
    @Test
    fun dateTimeFormatting_isCorrect() {
        val testDate = Calendar.getInstance().apply {
            set(2024, Calendar.JANUARY, 15, 14, 30, 0)
        }.time
        
        val timeFormat = DateTimeUtils.formatTime(testDate)
        assertEquals("14:30", timeFormat)
        
        val dateFormat = DateTimeUtils.formatDate(testDate)
        assertEquals("01/15", dateFormat)
    }
    
    @Test
    fun relativeDateDescription_isCorrect() {
        val today = Date()
        val tomorrow = Calendar.getInstance().apply {
            time = today
            add(Calendar.DAY_OF_YEAR, 1)
        }.time
        
        assertEquals("今天", DateTimeUtils.getRelativeDateDescription(today))
        assertEquals("明天", DateTimeUtils.getRelativeDateDescription(tomorrow))
    }
    
    @Test
    fun isoDateParsing_isCorrect() {
        val isoDateTime = "2024-01-15T14:30:00+08:00"
        val parsedDate = DateTimeUtils.parseISODateTime(isoDateTime)
        assertNotNull(parsedDate)
        
        val isoDate = "2024-01-15"
        val parsedDate2 = DateTimeUtils.parseISODate(isoDate)
        assertNotNull(parsedDate2)
    }
}