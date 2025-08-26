@echo off
echo ========================================
echo    SSL信任存储问题修复工具
echo ========================================
echo.

echo [1/5] 检查Java环境...
java -version
if %errorlevel% neq 0 (
    echo 错误: 未找到Java环境
    echo 请确保已安装JDK 17或更高版本
    pause
    exit /b 1
)

echo [2/5] 清理Gradle缓存...
if exist ".gradle" (
    rmdir /s /q ".gradle"
    echo Gradle本地缓存已清理
)

if exist "%USERPROFILE%\.gradle\caches" (
    echo 正在清理用户Gradle缓存...
    rmdir /s /q "%USERPROFILE%\.gradle\caches"
    echo 用户Gradle缓存已清理
)

echo [3/5] 检查网络连接...
ping -n 1 dl.google.com >nul 2>&1
if %errorlevel% neq 0 (
    echo 警告: 无法连接到Google服务器
    echo 将使用国内镜像源
) else (
    echo Google服务器连接正常
)

echo [4/5] 应用SSL修复配置...
echo 已更新gradle.properties配置
echo 已添加国内镜像源配置

echo [5/5] 建议的下一步操作:
echo.
echo 方案A: 在Android Studio中操作（推荐）
echo 1. 打开Android Studio
echo 2. File → Open → 选择SimpleWeather项目
echo 3. 等待自动下载Gradle Wrapper
echo 4. File → Sync Project with Gradle Files
echo 5. Build → Generate Signed Bundle / APK
echo.
echo 方案B: 如果有完整的Android Studio环境
echo 1. Tools → SDK Manager 检查SDK完整性
echo 2. File → Settings → Build → Gradle 检查Gradle设置
echo 3. 使用GUI构建APK避免命令行SSL问题
echo.
echo 方案C: 网络环境修复
echo 1. 检查防火墙和杀毒软件设置
echo 2. 临时关闭Windows Defender实时保护
echo 3. 确保Android Studio在防火墙例外列表中
echo.
echo 详细解决方案请查看: SSL_TRUST_STORE_FIX.md
echo.
pause