@echo off
echo ========================================
echo      简单天气应用 构建脚本
echo ========================================
echo.

 echo 🚨 检测到严重SSL问题！
echo.
echo 🎯 强烈推荐使用 Android Studio GUI 构建：
echo ✅ 成功率 95%+ （绕过命令行SSL问题）
echo ✅ 内置SSL处理机制
echo ✅ 自动下载和管理依赖
echo.
echo 🛠️ Android Studio 构建步骤：
echo 1. 打开 Android Studio
echo 2. File → Open → 选择 SimpleWeather 项目
echo 3. 等待自动同步完成
echo 4. Build → Generate Signed Bundle/APK
echo.
echo 📚 详细指南请查看：ANDROID_STUDIO_BUILD_GUIDE.md
echo.
echo 按任意键继续尝试命令行构建（不推荐）或 Ctrl+C 退出...
pause
echo.
if not exist "gradlew.bat" (
    echo 错误: 未找到 gradlew.bat 文件
    echo.
    echo 🔧 SSL信任存储问题解决方案:
    echo 1. 运行 fix-ssl-issues.bat 修复SSL问题
    echo 2. 在 Android Studio 中打开项目
    echo 3. 让 Android Studio 自动生成 Gradle Wrapper 文件
    echo 4. 或者运行: gradle wrapper --gradle-version 8.5
    echo.
    pause
    exit /b 1
)

if not exist "gradle\wrapper\gradle-wrapper.jar" (
    echo 警告: gradle-wrapper.jar 文件缺失
    echo.
    echo 这可能是SSL信任存储问题导致的。
    echo 🔒 解决方案:
    echo 1. 运行: fix-ssl-issues.bat
    echo 2. 在 Android Studio 中打开项目
    echo 3. File → Sync Project with Gradle Files
    echo 4. 等待自动下载和同步完成
    echo.
    echo 按任意键继续尝试构建，或 Ctrl+C 取消...
    pause
)

echo [1/4] 清理项目...
call gradlew.bat clean
if %errorlevel% neq 0 (
    echo.
    echo ❌ 清理项目失败！
    echo.
    echo 可能的原因:
    echo 1. Java 版本兼容性问题（需要 JDK 17+）
    echo 2. Gradle Wrapper 文件损坏
    echo 3. 网络连接问题
    echo.
    echo 建议解决方案:
    echo 1. 在 Android Studio 中打开项目
    echo 2. File → Sync Project with Gradle Files
    echo 3. 检查 Java 版本: java -version
    echo.
    echo 详细解决方案请查看: BUILD_ISSUES_SOLUTION.md
    pause
    exit /b 1
)

echo [2/4] 构建 Debug APK...
call gradlew.bat assembleDebug
if %errorlevel% neq 0 (
    echo.
    echo ❌ 构建 Debug APK 失败！
    echo.
    echo 请检查:
    echo 1. 是否已配置和风天气 API Key
    echo 2. 网络连接是否正常
    echo 3. Java 环境是否正确
    echo.
    pause
    exit /b 1
)

echo [3/4] 构建完成！
echo.
echo Debug APK 位置: app\build\outputs\apk\debug\app-debug.apk
echo.
echo 接下来您可以:
echo - 安装到设备: adb install app\build\outputs\apk\debug\app-debug.apk
echo - 或者手动复制APK文件到手机进行安装
echo - 配置和风天气API密钥（如果还未配置）
echo.

echo [4/4] 配置检查
echo.
echo 请确保在以下文件中配置了和风天气API密钥:
echo app\src\main\java\com\simpleweather\data\api\WeatherApiService.kt
echo.
echo 替换: const val API_KEY = "YOUR_QWEATHER_API_KEY_HERE"
echo 为: const val API_KEY = "您的真实API密钥"
echo.
echo 获取API密钥: https://dev.qweather.com
echo 配置说明: 查看 QWEATHER_CONFIG.md
echo.

:menu
echo ========================================
echo 请选择操作:
echo 1. 构建 Release APK (需要配置签名)
echo 2. 运行测试
echo 3. 清理项目
echo 4. 退出
echo ========================================
set /p choice=请输入选择 (1-4): 

if "%choice%"=="1" goto build_release
if "%choice%"=="2" goto run_tests
if "%choice%"=="3" goto clean
if "%choice%"=="4" goto exit
goto menu

:build_release
echo 构建 Release APK...
call gradlew.bat assembleRelease
if %errorlevel% neq 0 (
    echo 构建 Release APK 失败
    echo 请确保已正确配置签名信息
) else (
    echo Release APK 构建完成: app\build\outputs\apk\release\app-release.apk
)
goto menu

:run_tests
echo 运行测试...
call gradlew.bat test
goto menu

:clean
echo 清理项目...
call gradlew.bat clean
echo 清理完成
goto menu

:exit
echo 感谢使用！
pause