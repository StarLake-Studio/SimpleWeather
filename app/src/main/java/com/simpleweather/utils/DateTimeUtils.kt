package com.simpleweather.utils

import java.text.SimpleDateFormat
import java.util.*

/**
 * 日期时间工具类
 */
object DateTimeUtils {
    
    private const val ISO_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ssXXX"
    private const val ISO_DATE_FORMAT = "yyyy-MM-dd"
    private const val TIME_FORMAT = "HH:mm"
    private const val DATE_FORMAT = "MM/dd"
    private const val WEEK_FORMAT = "EEEE"
    private const val FULL_DATE_FORMAT = "yyyy年MM月dd日"
    
    /**
     * 解析ISO时间字符串为Date对象
     */
    fun parseISODateTime(dateTimeString: String): Date? {
        return try {
            val format = SimpleDateFormat(ISO_DATE_TIME_FORMAT, Locale.getDefault())
            format.parse(dateTimeString)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 解析ISO日期字符串为Date对象
     */
    fun parseISODate(dateString: String): Date? {
        return try {
            val format = SimpleDateFormat(ISO_DATE_FORMAT, Locale.getDefault())
            format.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 格式化时间为HH:mm格式
     */
    fun formatTime(date: Date): String {
        val format = SimpleDateFormat(TIME_FORMAT, Locale.getDefault())
        return format.format(date)
    }
    
    /**
     * 格式化日期为MM/dd格式
     */
    fun formatDate(date: Date): String {
        val format = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return format.format(date)
    }
    
    /**
     * 格式化星期
     */
    fun formatWeekday(date: Date): String {
        val format = SimpleDateFormat(WEEK_FORMAT, Locale.getDefault())
        return format.format(date)
    }
    
    /**
     * 格式化完整日期
     */
    fun formatFullDate(date: Date): String {
        val format = SimpleDateFormat(FULL_DATE_FORMAT, Locale.getDefault())
        return format.format(date)
    }
    
    /**
     * 判断是否为今天
     */
    fun isToday(date: Date): Boolean {
        val today = Calendar.getInstance()
        val target = Calendar.getInstance()
        target.time = date
        
        return today.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    }
    
    /**
     * 判断是否为明天
     */
    fun isTomorrow(date: Date): Boolean {
        val tomorrow = Calendar.getInstance()
        tomorrow.add(Calendar.DAY_OF_YEAR, 1)
        val target = Calendar.getInstance()
        target.time = date
        
        return tomorrow.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                tomorrow.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    }
    
    /**
     * 获取相对日期描述（今天、明天、后天或星期）
     */
    fun getRelativeDateDescription(date: Date): String {
        return when {
            isToday(date) -> "今天"
            isTomorrow(date) -> "明天"
            else -> {
                val daysDiff = getDaysDifference(Date(), date)
                if (daysDiff == 2) "后天" else formatWeekday(date)
            }
        }
    }
    
    /**
     * 计算两个日期之间的天数差
     */
    private fun getDaysDifference(date1: Date, date2: Date): Int {
        val calendar1 = Calendar.getInstance()
        val calendar2 = Calendar.getInstance()
        calendar1.time = date1
        calendar2.time = date2
        
        val diffInMillis = calendar2.timeInMillis - calendar1.timeInMillis
        return (diffInMillis / (24 * 60 * 60 * 1000)).toInt()
    }
}