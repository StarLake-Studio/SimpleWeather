package com.simpleweather

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.simpleweather.utils.CrashReporter

/**
 * 简化版MainActivity用于诊断启动问题
 * 如果主MainActivity无法启动，可以在AndroidManifest.xml中暂时替换为这个类
 */
class SimpleMainActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "SimpleMainActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        Log.d(TAG, "简化版Activity启动")
        
        try {
            // 初始化崩溃报告器
            CrashReporter.init(this)
            
            // 创建一个简单的TextView
            val textView = TextView(this).apply {
                text = "简化版天气应用\n\n正在诊断启动问题...\n\n如果您看到这个界面，说明基础框架是正常的。\n\n请检查崩溃日志文件获取详细信息。"
                textSize = 16f
                setPadding(40, 40, 40, 40)
            }
            
            setContentView(textView)
            
            // 添加崩溃日志路径信息
            val logPath = CrashReporter.getCrashLogPath(this)
            if (logPath != null) {
                textView.append("\n\n崩溃日志位置:\n$logPath")
            }
            
            Log.d(TAG, "简化版Activity启动成功")
            
        } catch (e: Exception) {
            Log.e(TAG, "简化版Activity启动失败", e)
            // 最基本的错误处理
            finish()
        }
    }
}