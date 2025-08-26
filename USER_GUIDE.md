# 🚀 应用使用指南

## 📋 目录
- [快速开始](#快速开始)
- [和风天气API配置](#和风天气api配置)
- [功能介绍](#功能介绍)
- [常见问题](#常见问题)
- [开发指南](#开发指南)

## 🔧 快速开始

### 前置条件
- Android Studio Arctic Fox (2020.3.1) 或更高版本
- JDK 8 或更高版本
- Android SDK API 24 (Android 7.0) 或更高版本

### 安装步骤

1. **克隆项目**
   ```bash
   git clone [项目地址]
   cd SimpleWeather
   ```

2. **配置和风天气API**
   - 注册和风天气账号: https://dev.qweather.com
   - 获取免费API Key
   - 在 `WeatherApiService.kt` 中替换 `API_KEY` 值

3. **构建应用**
   ```bash
   # 使用提供的构建脚本 (Windows)
   build.bat
   
   # 或者使用 Gradle 命令
   ./gradlew assembleDebug
   ```

4. **安装应用**
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

## 🌤️ 和风天气API配置

### 获取API Key

1. 访问 [和风天气开发者平台](https://dev.qweather.com)
2. 注册并登录账号
3. 创建应用获取API Key
4. 选择免费订阅计划（每天1000次调用）

### 配置API Key

在 `app/src/main/java/com/simpleweather/data/api/WeatherApiService.kt` 文件中：

```kotlin
companion object {
    const val BASE_URL = "https://devapi.qweather.com/v7/"
    const val GEO_BASE_URL = "https://geoapi.qweather.com/v2/"
    const val API_KEY = "YOUR_API_KEY_HERE" // 在这里替换您的API Key
}
```

### API 限制说明

- 免费计划：每天1000次调用
- 支持全球天气数据
- 实时天气 + 7天预报 + 24小时预报
- 详细配置请参考 `QWEATHER_CONFIG.md`

## ✨ 功能介绍

### 🏠 主要功能

- **实时天气显示**
  - 当前温度和体感温度
  - 天气描述和图标
  - 湿度、风速、气压、能见度

- **智能定位**
  - 自动获取GPS位置
  - 权限友好处理
  - 默认北京天气

- **天气预报**
  - 24小时逐小时预报
  - 7天天气趋势
  - 温度变化图表

### 🎨 界面特色

- **Material Design 3** 设计规范
- **深色/浅色主题** 自动适配
- **流畅动画** 和过渡效果
- **下拉刷新** 实时更新数据

### 🔧 技术特性

- **MVVM架构** 清晰的代码结构
- **Kotlin协程** 异步数据处理
- **LiveData** 响应式UI更新
- **ViewBinding** 类型安全的视图绑定

## ❓ 常见问题

### Q: 应用显示"网络请求失败"
**A:** 检查以下几点：
- 确认已配置有效的和风天气API Key
- 检查网络连接状态
- 确认API调用次数未超限

### Q: 无法获取位置信息
**A:** 解决方案：
- 在设置中授予应用位置权限
- 确认GPS已开启
- 应用会自动使用北京作为默认位置

### Q: API Key在哪里配置？
**A:** 在 `WeatherApiService.kt` 文件的 `API_KEY` 常量中配置

### Q: 如何切换温度单位？
**A:** 当前默认显示摄氏度，可在 `TemperatureUtils.kt` 中修改

### Q: 如何自定义城市？
**A:** 应用支持通过搜索功能添加城市（功能正在开发中）

## 🛠️ 开发指南

### 项目结构
```
app/src/main/java/com/simpleweather/
├── data/                   # 数据层
│   ├── api/               # API接口
│   ├── model/             # 数据模型
│   └── repository/        # 数据仓库
├── ui/                    # UI层
│   ├── adapter/           # RecyclerView适配器
│   └── viewmodel/         # ViewModel
├── utils/                 # 工具类
└── MainActivity.kt        # 主活动
```

### 添加新功能

1. **数据模型**: 在 `data/model/` 中添加新的数据类
2. **API接口**: 在 `data/api/` 中扩展API接口
3. **UI组件**: 在 `ui/` 中添加新的界面组件
4. **业务逻辑**: 在 Repository 和 ViewModel 中处理

### 测试

```bash
# 运行单元测试
./gradlew test

# 运行UI测试
./gradlew connectedAndroidTest
```

### 代码规范

- 遵循 Kotlin 编码规范
- 使用 Material Design 3 组件
- 保持 MVVM 架构清晰
- 添加适当的注释和文档

## 📱 系统要求

- **最低版本**: Android 7.0 (API 24)
- **目标版本**: Android 14 (API 34)
- **权限需求**:
  - 网络访问权限
  - 位置权限（可选）
  - 网络状态权限

## 🎯 性能优化

- 网络请求缓存
- 图片懒加载
- 内存优化
- 电池使用优化

## 🔄 版本更新

当前版本: **1.0.0**

### 更新历程
- v1.0.0: 初始发布版本，支持基本天气功能

### 后续计划
- 城市搜索功能
- 天气预警通知
- 桌面小部件
- 更多天气数据

## 📞 支持与反馈

如有问题或建议，请通过以下方式联系：

- 提交 Issue 到项目仓库
- 发送邮件到开发者邮箱
- 在应用商店评价反馈

---

**祝您使用愉快！🌈**