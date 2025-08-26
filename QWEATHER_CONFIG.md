# 和风天气API配置说明

本项目已经成功从OpenWeatherMap API更换为和风天气API，以提供更准确的中国天气数据。

## 🌦️ 为什么选择和风天气？

1. **更准确的国内数据** - 和风天气专门服务中文用户，提供更精准的中国地区天气数据
2. **中文友好** - 完整的中文天气描述和地名支持
3. **丰富的API** - 提供实时天气、小时预报、日预报等多种API
4. **免费额度充足** - 个人开发者可获得足够的免费调用次数

## 🔧 API配置步骤

### 1. 注册和风天气账号

1. 访问 [和风天气开发平台](https://dev.qweather.com/)
2. 点击右上角"注册"按钮创建账号
3. 登录后进入控制台

### 2. 创建应用获取API Key

1. 在控制台中点击"创建应用"
2. 填写应用信息：
   - 应用名称：SimpleWeather（或你喜欢的名称）
   - 应用类型：选择"移动应用"
   - 平台：选择"Android"
   - 包名：com.simpleweather
3. 创建成功后，复制生成的API Key

### 3. 配置API Key到项目

打开 `app/src/main/java/com/simpleweather/data/api/WeatherApiService.kt` 文件：

```kotlin
companion object {
    // 和风天气API基础URL
    const val BASE_URL = "https://devapi.qweather.com/v7/"
    // Geo API URL  
    const val GEO_BASE_URL = "https://geoapi.qweather.com/v2/"
    // 替换为你的和风天气API密钥
    const val API_KEY = "your_qweather_api_key_here"  // 🔴 在这里替换你的API Key
}
```

将 `your_qweather_api_key_here` 替换为第2步中获取的API Key。

## 🆕 和风天气API特性

### API接口变化

| 功能 | 和风天气API | 原OpenWeatherMap |
|------|------------|------------------|
| 实时天气 | `/weather/now` | `/weather` |
| 24小时预报 | `/weather/24h` | `/forecast` (3小时) |
| 7天预报 | `/weather/7d` | `/forecast` (5天) |
| 城市搜索 | `/city/lookup` | 直接城市名 |

### 数据格式优势

1. **中文天气描述** - "晴"、"多云"、"小雨"等中文描述
2. **详细的天气指标** - 包含空气湿度、能见度、气压等
3. **精确的地理位置** - 支持中国行政区划的精确定位
4. **丰富的预报数据** - 真正的24小时预报和7天预报

### 图标编码

和风天气使用数字编码表示天气状况：
- `100` - 晴天 ☀️
- `101` - 多云 🌤️  
- `305` - 小雨 🌧️
- `400` - 小雪 ❄️
- 等等...

## 📱 功能增强

使用和风天气后，应用新增了以下功能：

1. **智能城市搜索** - 支持拼音、中文城市名搜索
2. **更准确的GPS定位** - 基于坐标获取精确的本地天气
3. **分离的小时和日预报** - 独立的24小时预报和7天预报
4. **中文地名显示** - 完整的中文城市、区县名显示

## 🔍 测试验证

配置完成后，你可以：

1. 构建并运行应用
2. 授权位置权限，查看本地天气
3. 检查网络请求日志确认API调用成功
4. 验证天气数据的准确性和中文显示

## 📞 技术支持

- 和风天气开发文档：https://dev.qweather.com/docs/
- API状态页面：https://status.qweather.com/
- 开发者社区：https://bbs.qweather.com/

## ⚠️ 注意事项

1. **免费版限制** - 和风天气免费版有每日调用次数限制，超出需升级套餐
2. **网络环境** - 确保设备能正常访问和风天气API服务器
3. **API Key保护** - 不要将API Key提交到公开的代码仓库中

---

配置完成后，你的天气应用将获得更准确的中国天气数据和更好的中文用户体验！🎉