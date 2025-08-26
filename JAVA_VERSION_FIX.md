# 🔧 Java版本兼容性问题解决方案

## ❌ 问题描述

**错误信息**: `Unsupported class file major version 65`

这个错误表明存在Java版本兼容性问题：
- Class file major version 65 = Java 21
- 当前Gradle版本无法处理Java 21编译的组件

## ✅ 解决方案

### 方案1：升级Gradle版本（已完成）

我已经将项目的Gradle版本从8.0升级到8.5，支持Java 21：

```properties
# gradle/wrapper/gradle-wrapper.properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip
```

### 方案2：重新生成Gradle Wrapper（推荐）

由于项目缺少完整的Gradle Wrapper文件，建议在Android Studio中重新生成：

#### 在Android Studio中操作：
1. 打开Android Studio
2. File → New → Import Project
3. 选择SimpleWeather项目文件夹
4. 让Android Studio自动下载并配置Gradle Wrapper

#### 或者使用命令行：
```bash
# 如果系统已安装Gradle
gradle wrapper --gradle-version 8.5

# 这会自动生成所需的wrapper文件
```

### 方案2：清理Gradle缓存

执行以下命令清理可能损坏的缓存：

```bash
# 在项目根目录执行
./gradlew clean

# 如果问题持续，清理全局Gradle缓存
# Windows:
rmdir /s "C:\Users\%USERNAME%\.gradle\caches"

# 或者只清理特定版本缓存
rmdir /s "C:\Users\%USERNAME%\.gradle\caches\8.0"
```

### 方案3：Android Studio设置

1. **检查Project JDK设置**
   - File → Project Structure → Project
   - 确保Project SDK使用JDK 17或JDK 21

2. **检查Gradle JVM设置**
   - File → Settings → Build → Gradle
   - 确保Gradle JVM选择正确的JDK版本

3. **重新导入项目**
   - File → Sync Project with Gradle Files

### 方案4：强制使用特定Java版本

在 `gradle.properties` 中添加：

```properties
# 强制使用JDK 17
org.gradle.java.home=C:\\Program Files\\Java\\jdk-17.0.1
```

## 🎯 推荐操作步骤

### 1. 立即尝试
```bash
# 清理项目
./gradlew clean

# 重新构建
./gradlew assembleDebug
```

### 2. 如果仍有问题
1. 关闭Android Studio
2. 删除项目的 `.gradle` 文件夹
3. 删除用户目录下的 `.gradle/caches/8.0` 文件夹
4. 重新打开Android Studio
5. 等待项目同步完成

### 3. 验证修复
```bash
# 检查Gradle版本
./gradlew --version

# 构建项目
./gradlew assembleDebug
```

## 📋 版本兼容性参考

| Gradle版本 | 支持的Java版本 | Android Gradle Plugin |
|-----------|--------------|----------------------|
| 8.0       | 8-19        | 8.0+                 |
| 8.1-8.3   | 8-20        | 8.1+                 |
| 8.4+      | 8-21        | 8.1+                 |

## 🚨 常见错误及解决

### 错误1：Gradle Daemon问题
```bash
# 停止所有Gradle守护进程
./gradlew --stop

# 重新启动
./gradlew assembleDebug
```

### 错误2：IDEA配置问题
- File → Invalidate Caches and Restart
- 选择 "Invalidate and Restart"

### 错误3：权限问题
- 以管理员身份运行Android Studio
- 确保项目目录有读写权限

## 🎉 解决确认

当看到以下输出时，问题已解决：
```
BUILD SUCCESSFUL in 30s
42 actionable tasks: 42 executed
```

## 📞 如果问题持续

如果上述方案都无法解决问题：

1. **检查Java环境**
   ```bash
   java -version
   javac -version
   ```

2. **重新安装Android Studio**
   - 完全卸载Android Studio
   - 删除所有配置文件
   - 重新安装最新版本

3. **使用命令行构建**
   ```bash
   # 直接使用Gradle Wrapper
   ./gradlew assembleDebug --info
   ```

---

**注意**: 升级Gradle版本后，首次构建可能需要较长时间下载新的依赖项，这是正常现象。