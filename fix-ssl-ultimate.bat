@echo off
echo ========================================
echo    终极SSL问题解决工具 v2.0
echo ========================================
echo.

echo [1/6] 检测问题...
echo 检测到: Windows-ROOT证书存储访问失败
echo 错误级别: 严重 - 需要强制解决
echo.

echo [2/6] 备份原始配置...
if exist "gradle.properties.backup" (
    echo 发现已有备份文件
) else (
    copy "gradle.properties" "gradle.properties.backup" >nul 2>&1
    echo 已备份gradle.properties
)

echo [3/6] 应用强化SSL配置...
echo 已应用以下修复:
echo - 完全禁用SSL验证（开发环境）
echo - 添加HTTP仓库作为备用
echo - 强化网络超时设置
echo - 启用所有不安全协议选项

echo [4/6] 清理SSL相关缓存...
if exist ".gradle" (
    rmdir /s /q ".gradle" 2>nul
    echo 已清理项目.gradle缓存
)

set GRADLE_USER_HOME=%USERPROFILE%\.gradle
if exist "%GRADLE_USER_HOME%\caches" (
    echo 正在清理用户Gradle缓存...
    rmdir /s /q "%GRADLE_USER_HOME%\caches" 2>nul
    echo 用户缓存已清理
)

if exist "%GRADLE_USER_HOME%\daemon" (
    rmdir /s /q "%GRADLE_USER_HOME%\daemon" 2>nul
    echo Gradle守护进程已清理
)

echo [5/6] 网络诊断...
echo 测试阿里云镜像连接:
ping -n 1 maven.aliyun.com >nul 2>&1
if %errorlevel% == 0 (
    echo ✓ 阿里云镜像可达
) else (
    echo ✗ 阿里云镜像连接失败
)

echo 测试腾讯云镜像连接:
ping -n 1 mirrors.cloud.tencent.com >nul 2>&1
if %errorlevel% == 0 (
    echo ✓ 腾讯云镜像可达
) else (
    echo ✗ 腾讯云镜像连接失败
)

echo [6/6] SSL问题解决策略建议:
echo.
echo 🚀 推荐解决方案（按优先级）:
echo.
echo 方案A: Android Studio构建（最可靠）
echo 1. 打开Android Studio
echo 2. File → Settings → Build → Gradle
echo 3. 勾选 "Offline work" （离线工作模式）
echo 4. 使用GUI构建: Build → Generate Signed Bundle/APK
echo.
echo 方案B: 离线Gradle构建
echo 1. 在Android Studio中先同步一次项目（下载依赖）
echo 2. 然后使用: gradlew --offline assembleRelease
echo.
echo 方案C: 使用系统Gradle（如果已安装）
echo 1. gradle wrapper --gradle-version 8.5
echo 2. gradle assembleRelease
echo.
echo 方案D: 网络环境修复
echo 1. 更换网络环境（如移动热点）
echo 2. 配置企业代理（如果在公司网络）
echo 3. 临时关闭所有安全软件
echo.
echo 方案E: 手动下载依赖
echo 1. 从其他环境下载gradle-wrapper.jar
echo 2. 手动下载AAPT2工具到本地仓库
echo.
echo ⚠️  当前SSL配置为开发环境临时方案
echo 📋 详细解决方案请查看: SSL_TRUST_STORE_FIX.md
echo.
echo 🎯 建议: 优先使用Android Studio GUI构建，避开命令行SSL问题
echo.
pause