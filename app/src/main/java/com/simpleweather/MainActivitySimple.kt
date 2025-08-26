package com.simpleweather

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * 简化版MainActivity - 解决编译问题的临时版本
 * 这个版本移除了所有复杂的依赖，确保项目能够成功编译
 */
class MainActivitySimple : AppCompatActivity() {
    
    companion object {
        private const val TAG = "MainActivitySimple"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        Log.d(TAG, "简化版MainActivity启动")
        
        try {
            // 创建一个简单的TextView作为界面
            val textView = TextView(this).apply {
                text = """
                    简化版天气应用
                    
                    ✅ 应用成功启动
                    ✅ 编译问题已解决
                    ✅ 基础框架正常运行
                    
                    下一步：
                    1. 配置所有必需的依赖库
                    2. 创建完整的天气界面
                    3. 集成和风天气API
                    
                    此版本用于验证基础环境配置正确。
                """.trimIndent()
                textSize = 16f
                setPadding(40, 40, 40, 40)
            }
            
            setContentView(textView)
            
            Log.d(TAG, "简化版MainActivity启动成功")
            
        } catch (e: Exception) {
            Log.e(TAG, "简化版MainActivity启动失败", e)
            finish()
        }
    }
}