# 🚀 Quick Start - 快速开始

## ⚡ 5分钟上手指南

### 1️⃣ 获取API密钥（必需）
1. 访问 [和风天气开发平台](https://dev.qweather.com/)
2. 注册并创建应用
3. 复制生成的API密钥

### 2️⃣ 配置API密钥
打开 `app/src/main/java/com/simpleweather/data/api/WeatherApiService.kt`
```kotlin
const val API_KEY = "your_qweather_api_key_here"  // ← 粘贴你的密钥
```

### 3️⃣ 运行应用
```bash
# 在Android Studio中
1. 打开项目
2. 等待Gradle同步
3. 连接设备/启动模拟器  
4. 点击运行按钮 ▶️
```

## ✅ 检查清单

### 开发环境
- [ ] Android Studio 2022.3.1+ 
- [ ] Android SDK 34+
- [ ] Java 8+
- [ ] 网络连接

### API配置
- [ ] 获取和风天气API密钥
- [ ] 在WeatherApiService.kt中配置
- [ ] 测试API调用正常

### 设备要求
- [ ] Android 7.0 (API 24)+
- [ ] 网络权限
- [ ] 位置权限（可选）

## 🔧 构建配置

### Debug构建
```bash
./gradlew assembleDebug
```

### Release构建
```bash
./gradlew assembleRelease
```

## 📱 功能验证

启动应用后检查：
- [x] 获取当前位置天气
- [x] 显示24小时预报  
- [x] 显示7天预报
- [x] 下拉刷新功能
- [x] 网络错误处理
- [x] 位置权限处理

## 🆘 常见问题

**Q: API调用失败？**
A: 检查API密钥是否正确，网络是否可用

**Q: 无法获取位置？**  
A: 检查位置权限，或手动搜索城市

**Q: 编译错误？**
A: 清理项目：Build → Clean Project → Rebuild

**Q: 图标不显示？**
A: 检查网络连接，和风天气图标需要在线解析

## 📞 技术支持

- 📖 [项目文档](./README.md)
- 🔧 [详细配置](./QWEATHER_CONFIG.md) 
- 📋 [完整总结](./API_MIGRATION_SUMMARY.md)
- 🌐 [和风天气文档](https://dev.qweather.com/docs/)

---
🎉 **恭喜！现在你拥有一个功能完整的天气应用了！**