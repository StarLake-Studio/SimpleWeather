package com.simpleweather.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * 崩溃报告工具类
 * 用于捕获和记录应用崩溃信息
 */
object CrashReporter {
    
    private const val TAG = "CrashReporter"
    private const val CRASH_LOG_FILE = "crash_log.txt"
    
    /**
     * 初始化崩溃报告器
     */
    fun init(context: Context) {
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            Log.e(TAG, "应用发生未捕获异常", exception)
            writeCrashReport(context, exception)
            
            // 调用系统默认处理器
            System.exit(1)
        }
    }
    
    /**
     * 记录启动错误
     */
    fun logStartupError(context: Context, step: String, error: Throwable) {
        Log.e(TAG, "启动错误 - $step", error)
        val report = buildStartupErrorReport(step, error)
        writeToFile(context, report)
    }
    
    /**
     * 记录一般错误
     */
    fun logError(context: Context, tag: String, message: String, error: Throwable? = null) {
        Log.e(TAG, "错误记录 - $tag: $message", error)
        val report = buildErrorReport(tag, message, error)
        writeToFile(context, report)
    }
    
    /**
     * 构建崩溃报告
     */
    private fun writeCrashReport(context: Context, exception: Throwable) {
        try {
            val report = buildCrashReport(exception)
            writeToFile(context, report)
        } catch (e: Exception) {
            Log.e(TAG, "写入崩溃报告失败", e)
        }
    }
    
    /**
     * 构建崩溃报告内容
     */
    private fun buildCrashReport(exception: Throwable): String {
        val sb = StringBuilder()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        
        sb.append("========== 崩溃报告 ==========\n")
        sb.append("时间: ${dateFormat.format(Date())}\n")
        sb.append("异常类型: ${exception.javaClass.simpleName}\n")
        sb.append("异常消息: ${exception.message}\n")
        sb.append("堆栈跟踪:\n")
        sb.append(getStackTraceString(exception))
        sb.append("\n================================\n\n")
        
        return sb.toString()
    }
    
    /**
     * 构建启动错误报告
     */
    private fun buildStartupErrorReport(step: String, error: Throwable): String {
        val sb = StringBuilder()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        
        sb.append("========== 启动错误 ==========\n")
        sb.append("时间: ${dateFormat.format(Date())}\n")
        sb.append("失败步骤: $step\n")
        sb.append("错误类型: ${error.javaClass.simpleName}\n")
        sb.append("错误消息: ${error.message}\n")
        sb.append("堆栈跟踪:\n")
        sb.append(getStackTraceString(error))
        sb.append("\n================================\n\n")
        
        return sb.toString()
    }
    
    /**
     * 构建一般错误报告
     */
    private fun buildErrorReport(tag: String, message: String, error: Throwable?): String {
        val sb = StringBuilder()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        
        sb.append("========== 错误记录 ==========\n")
        sb.append("时间: ${dateFormat.format(Date())}\n")
        sb.append("标签: $tag\n")
        sb.append("消息: $message\n")
        if (error != null) {
            sb.append("异常类型: ${error.javaClass.simpleName}\n")
            sb.append("异常消息: ${error.message}\n")
            sb.append("堆栈跟踪:\n")
            sb.append(getStackTraceString(error))
        }
        sb.append("\n================================\n\n")
        
        return sb.toString()
    }
    
    /**
     * 写入文件
     */
    private fun writeToFile(context: Context, content: String) {
        try {
            val file = File(context.getExternalFilesDir(null), CRASH_LOG_FILE)
            val writer = FileWriter(file, true) // append mode
            writer.append(content)
            writer.close()
            
            Log.d(TAG, "崩溃报告已写入: ${file.absolutePath}")
        } catch (e: Exception) {
            Log.e(TAG, "写入文件失败", e)
        }
    }
    
    /**
     * 获取异常堆栈跟踪字符串
     */
    private fun getStackTraceString(throwable: Throwable): String {
        return try {
            val sw = java.io.StringWriter()
            val pw = PrintWriter(sw)
            throwable.printStackTrace(pw)
            sw.toString()
        } catch (e: Exception) {
            "获取堆栈跟踪失败: ${e.message}"
        }
    }
    
    /**
     * 获取崩溃日志文件路径
     */
    fun getCrashLogPath(context: Context): String? {
        return try {
            val file = File(context.getExternalFilesDir(null), CRASH_LOG_FILE)
            if (file.exists()) file.absolutePath else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 清理旧的崩溃日志
     */
    fun clearOldLogs(context: Context) {
        try {
            val file = File(context.getExternalFilesDir(null), CRASH_LOG_FILE)
            if (file.exists()) {
                file.delete()
                Log.d(TAG, "已清理旧的崩溃日志")
            }
        } catch (e: Exception) {
            Log.e(TAG, "清理崩溃日志失败", e)
        }
    }
}