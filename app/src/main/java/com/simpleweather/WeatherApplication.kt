package com.simpleweather

import android.app.Application
import android.util.Log

/**
 * 简化版应用程序Application类
 * 处理基础的全局初始化
 */
class WeatherApplication : Application() {
    
    companion object {
        private const val TAG = "WeatherApplication"
    }
    
    override fun onCreate() {
        super.onCreate()
        
        Log.d(TAG, "简化版应用启动")
        
        try {
            // 基础初始化
            Log.d(TAG, "应用初始化完成")
            
        } catch (e: Exception) {
            Log.e(TAG, "Application初始化失败", e)
            // 即使这里失败也不要崩溃
        }
    }
}