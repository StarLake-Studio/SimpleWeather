# SimpleWeather - 简洁天气 🌤️

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

一个简洁、美观、功能完整的Android天气应用，基于和风天气API开发，采用Material Design 3设计规范。

## 📱 应用特色

### 🌟 核心功能
- **🌡️ 实时天气** - 显示当前温度、湿度、风速、气压、能见度等详细信息
- **📊 24小时预报** - 逐小时天气趋势，精准掌握一天天气变化
- **📅 7天预报** - 一周天气趋势预报，提前规划出行
- **📍 智能定位** - GPS自动获取当前位置天气
- **🔍 城市搜索** - 支持中文城市名搜索，全球天气随时查看

### 🎨 界面设计
- **Material Design 3** - 采用最新设计规范，界面现代化美观
- **🌓 自适应主题** - 自动跟随系统深色/浅色模式
- **🔄 下拉刷新** - 手势操作更新天气数据
- **💫 流畅动画** - 优雅的加载动画和状态转换效果
- **📱 响应式布局** - 完美适配各种屏幕尺寸

### ⚡ 技术特性
- **MVVM架构** - 清晰的代码分层和职责分离
- **Kotlin 100%** - 纯Kotlin开发，代码简洁高效
- **协程异步** - 高性能的异步数据处理
- **ViewBinding** - 类型安全的视图绑定
- **完善错误处理** - 网络异常、权限管理、崩溃恢复

## 📸 应用截图

![Screenshot_20250826_215344_com simpleweather](https://github.com/user-attachments/assets/3664f9b2-b82a-443a-9bf3-304fb7d54a8c)
![Screenshot_20250826_215350_com simpleweather](https://github.com/user-attachments/assets/efab217d-7556-4b4c-86ca-39329c33d1da)
![Screenshot_20250826_215355_com simpleweather](https://github.com/user-attachments/assets/5b36075c-d5c6-4851-8dc2-e5b973a1ac50)
![Screenshot_20250826_215401_com simpleweather](https://github.com/user-attachments/assets/9c566181-13e9-4cdf-9f9a-243ea9ef6b09)
![Screenshot_20250826_215407_com simpleweather](https://github.com/user-attachments/assets/7af25c78-8864-4009-aa19-3e701c83f5b1)

## 🛠️ 技术栈

### 架构模式
- **MVVM** - Model-View-ViewModel架构
- **Repository模式** - 数据访问层抽象
- **LiveData + ViewModel** - 响应式UI更新

### 主要技术
- **Kotlin** - 主要开发语言
- **Android Jetpack** - 现代Android开发组件
- **Material Components** - Material Design 3组件库
- **Retrofit + OkHttp** - 网络请求框架
- **Gson** - JSON数据解析
- **Glide** - 图片加载框架

### 第三方服务
- **和风天气API** - 提供准确的天气数据服务

## 🚀 快速开始

### 环境要求
- Android Studio Arctic Fox (2020.3.1) 或更高版本
- JDK 8 或更高版本
- Android SDK API 24 (Android 7.0) 或更高版本

### 安装步骤

1. **克隆项目**
   ```bash
   git clone https://github.com/StarLake-Studio/SimpleWeather.git
   cd SimpleWeather
   ```

2. **配置和风天气API**
   
   a. 访问 [和风天气开发平台](https://dev.qweather.com/) 注册账号
   
   b. 创建应用并获取免费API Key（每日1000次调用）
   
   c. 在项目中配置API密钥：
   ```kotlin
   // app/src/main/java/com/simpleweather/data/api/WeatherApiService.kt
   const val API_KEY = "YOUR_QWEATHER_API_KEY_HERE"  // 替换为你的API密钥
   ```

3. **构建应用**
   ```bash
   # 构建调试版本
   ./gradlew assembleDebug
   
   # 构建发布版本
   ./gradlew assembleRelease
   ```

4. **安装到设备**
   ```bash
   # 使用ADB安装
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

## 📱 应用权限

应用需要以下权限：

- **网络访问权限** (`INTERNET`) - 获取天气数据
- **网络状态权限** (`ACCESS_NETWORK_STATE`) - 检查网络连接
- **粗略定位权限** (`ACCESS_COARSE_LOCATION`) - 获取大概位置
- **精确定位权限** (`ACCESS_FINE_LOCATION`) - 获取精确位置（可选）

## 🎯 主要功能模块

### 📍 定位服务
- GPS自动定位获取当前位置天气
- 支持手动搜索城市
- 智能权限管理

### 🌐 天气数据
- 实时天气信息展示
- 24小时逐时预报
- 7天天气趋势
- 中文天气描述

### 💾 数据管理
- 智能缓存策略
- 离线数据支持
- 自动数据更新

### 🔧 用户设置
- 主题模式切换
- 温度单位设置
- 通知推送配置

## 📂 项目结构

```
app/
├── src/main/java/com/simpleweather/
│   ├── data/                    # 数据层
│   │   ├── api/                # API接口定义
│   │   ├── local/              # 本地数据存储
│   │   ├── model/              # 数据模型
│   │   └── repository/         # 数据仓库
│   ├── ui/                     # 用户界面层
│   │   ├── activity/           # Activity
│   │   ├── adapter/            # RecyclerView适配器
│   │   └── viewmodel/          # ViewModel
│   ├── utils/                  # 工具类
│   └── notification/           # 通知服务
├── src/main/res/               # 资源文件
│   ├── layout/                 # 布局文件
│   ├── values/                 # 样式和字符串
│   └── drawable/               # 图标和图片
└── build.gradle                # 构建配置
```

## 🔧 开发指南

### 构建变体
- **debug** - 开发测试版本，包含调试信息
- **release** - 发布版本，代码混淆和优化

### 代码规范
- 遵循 [Kotlin编码规范](https://kotlinlang.org/docs/coding-conventions.html)
- 使用 [Android架构指南](https://developer.android.com/jetpack/guide)
- Material Design 3设计原则

### 测试
- 单元测试：JUnit
- UI测试：Espresso
- 网络测试：MockWebServer

## 🐛 问题反馈

遇到问题？请通过以下方式反馈：

1. 查看 [常见问题](./BUILD_ISSUES_SOLUTION.md)
2. 搜索 [现有Issues](https://github.com/StarLake-Studio/SimpleWeather/issues)
3. 创建 [新Issue](https://github.com/StarLake-Studio/SimpleWeather/issues/new)

## 🤝 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 📄 开源协议

本项目基于 [MIT License](LICENSE) 开源协议。

## 🙏 致谢

### 第三方服务
- [和风天气](https://www.qweather.com/) - 提供专业的天气数据服务
- [Material Design](https://material.io/) - Google的设计语言系统

### 开源库
- [Retrofit](https://square.github.io/retrofit/) - 网络请求框架
- [OkHttp](https://square.github.io/okhttp/) - HTTP客户端
- [Gson](https://github.com/google/gson) - JSON解析库
- [Glide](https://github.com/bumptech/glide) - 图片加载框架

## 📞 联系方式

- 项目主页：[https://github.com/StarLake-Studio/SimpleWeather](https://github.com/StarLake-Studio/SimpleWeather)
- 问题反馈：[Issues](https://github.com/StarLake-Studio/SimpleWeather/issues)

---

⭐ 如果这个项目对你有帮助，请给个Star支持一下！

---

**注意**: 本项目仅供学习交流使用，天气数据由和风天气API提供。
