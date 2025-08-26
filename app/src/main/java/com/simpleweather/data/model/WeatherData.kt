package com.simpleweather.data.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * 位置信息
 */
data class Location(
    val latitude: Double,
    val longitude: Double,
    val cityName: String? = null,
    val countryName: String? = null
)

/**
 * 天气响应状态
 */
sealed class WeatherResponse<T> {
    data class Success<T>(val data: T) : WeatherResponse<T>()
    data class Error<T>(val message: String, val exception: Exception? = null) : WeatherResponse<T>()
    class Loading<T> : WeatherResponse<T>()
}

/**
 * 网络错误类型
 */
enum class NetworkError {
    NO_INTERNET,
    TIMEOUT,
    SERVER_ERROR,
    API_KEY_INVALID,
    LOCATION_NOT_FOUND,
    UNKNOWN
}

/**
 * 天气图标映射 - 适配和风天气
 */
object WeatherIcons {
    // 和风天气图标编号到emoji的映射
    private val qweatherIconMap = mapOf(
        // 晴天
        "100" to "☀️", // 晴
        "101" to "🌤️", // 多云
        "102" to "⛅", // 少云
        "103" to "☁️", // 晴间多云
        "104" to "☁️", // 阴
        
        // 夜间
        "150" to "🌙", // 晴(夜间)
        "151" to "🌙", // 多云(夜间)
        "152" to "🌙", // 少云(夜间)
        "153" to "🌙", // 晴间多云(夜间)
        
        // 降水天气
        "300" to "🌦️", // 阵雨
        "301" to "🌦️", // 强阵雨
        "302" to "⛈️", // 雷阵雨
        "303" to "⛈️", // 强雷阵雨
        "304" to "⛈️", // 雷阵雨伴有冰雹
        "305" to "🌧️", // 小雨
        "306" to "🌧️", // 中雨
        "307" to "🌧️", // 大雨
        "308" to "☔", // 暴雨
        "309" to "☔", // 小雨转中雨
        "310" to "☔", // 中雨转大雨
        "311" to "☔", // 大雨转暴雨
        "312" to "☔", // 暴雨转大暴雨
        "313" to "❄️", // 冻雨
        
        // 雪天
        "400" to "❄️", // 小雪
        "401" to "❄️", // 中雪
        "402" to "🌨️", // 大雪
        "403" to "🌨️", // 暴雪
        "404" to "❄️", // 雨夹雪
        "405" to "❄️", // 雨雪天气
        "406" to "❄️", // 阵雨夹雪
        "407" to "❄️", // 阵雪
        "408" to "❄️", // 小雪转中雪
        "409" to "❄️", // 中雪转大雪
        "410" to "🌨️", // 大雪转暴雪
        
        // 雾霾天气
        "500" to "🌫️", // 薄雾
        "501" to "🌫️", // 雾
        "502" to "🌫️", // 霾
        "503" to "🌫️", // 沙尘
        "504" to "🌫️", // 浮尘
        "507" to "🌫️", // 沙尘暴
        "508" to "🌫️", // 强沙尘暴
        
        // 其他
        "900" to "🌡️", // 热
        "901" to "🧊", // 寒
        "999" to "❓" // 未知
    )
    
    /**
     * 获取天气图标的emoji表示
     */
    fun getWeatherEmoji(iconCode: String): String {
        return qweatherIconMap[iconCode] ?: "🌤️"
    }
    
    /**
     * 获取天气适合的背景颜色
     */
    fun getWeatherThemeColor(iconCode: String): String {
        return when (iconCode) {
            "100", "150" -> "#FFD60A" // 晴天 - 金黄色
            "101", "102", "103", "151", "152", "153" -> "#87CEEB" // 多云 - 天蓝色
            "104" -> "#778899" // 阴天 - 灰色
            in listOf("300", "301", "305", "306", "307", "308", "309", "310", "311", "312") -> "#4A90E2" // 雨天 - 蓝色
            in listOf("302", "303", "304") -> "#8A2BE2" // 雷电 - 紫色
            in listOf("400", "401", "402", "403", "404", "405", "406", "407", "408", "409", "410") -> "#E6E6FA" // 雪天 - 浅紫色
            in listOf("500", "501", "502", "503", "504", "507", "508") -> "#696969" // 雾霾 - 暗灰色
            "900" -> "#FF4500" // 热 - 红色
            "901" -> "#00CED1" // 寒 - 青色
            else -> "#87CEEB" // 默认 - 天蓝色
        }
    }
    
    /**
     * 判断是否是夜间
     */
    fun isNightWeather(iconCode: String): Boolean {
        return iconCode.startsWith("15")
    }
}

/**
 * 温度单位
 */
enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT
}

/**
 * 应用配置
 */
data class AppConfig(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val isLocationEnabled: Boolean = false,
    val lastKnownLocation: Location? = null,
    val selectedCity: String? = null
)

// ====== 和风天气API数据模型 ======

/**
 * 和风天气当前天气响应
 */
data class QWeatherCurrentResponse(
    @SerializedName("code") val code: String,
    @SerializedName("updateTime") val updateTime: String,
    @SerializedName("fxLink") val fxLink: String,
    @SerializedName("now") val now: QWeatherCurrent,
    @SerializedName("refer") val refer: QWeatherRefer
)

/**
 * 和风天气当前天气数据
 */
data class QWeatherCurrent(
    @SerializedName("obsTime") val obsTime: String,
    @SerializedName("temp") val temp: String,
    @SerializedName("feelsLike") val feelsLike: String,
    @SerializedName("icon") val icon: String,
    @SerializedName("text") val text: String,
    @SerializedName("wind360") val wind360: String,
    @SerializedName("windDir") val windDir: String,
    @SerializedName("windScale") val windScale: String,
    @SerializedName("windSpeed") val windSpeed: String,
    @SerializedName("humidity") val humidity: String,
    @SerializedName("precip") val precip: String,
    @SerializedName("pressure") val pressure: String,
    @SerializedName("vis") val vis: String,
    @SerializedName("cloud") val cloud: String? = null,
    @SerializedName("dew") val dew: String? = null
)

/**
 * 和风天气预报响应
 */
data class QWeatherForecastResponse(
    @SerializedName("code") val code: String,
    @SerializedName("updateTime") val updateTime: String,
    @SerializedName("fxLink") val fxLink: String,
    @SerializedName("daily") val daily: List<QWeatherDaily>,
    @SerializedName("refer") val refer: QWeatherRefer
)

/**
 * 和风天气24小时预报响应
 */
data class QWeatherHourlyResponse(
    @SerializedName("code") val code: String,
    @SerializedName("updateTime") val updateTime: String,
    @SerializedName("fxLink") val fxLink: String,
    @SerializedName("hourly") val hourly: List<QWeatherHourly>,
    @SerializedName("refer") val refer: QWeatherRefer
)

/**
 * 和风天气日预报数据
 */
data class QWeatherDaily(
    @SerializedName("fxDate") val fxDate: String,
    @SerializedName("tempMax") val tempMax: String,
    @SerializedName("tempMin") val tempMin: String,
    @SerializedName("iconDay") val iconDay: String,
    @SerializedName("textDay") val textDay: String,
    @SerializedName("iconNight") val iconNight: String,
    @SerializedName("textNight") val textNight: String,
    @SerializedName("windSpeedDay") val windSpeedDay: String,
    @SerializedName("wind360Day") val wind360Day: String,
    @SerializedName("humidity") val humidity: String,
    @SerializedName("precip") val precip: String,
    @SerializedName("pressure") val pressure: String,
    @SerializedName("vis") val vis: String
)

/**
 * 和风天气小时预报数据
 */
data class QWeatherHourly(
    @SerializedName("fxTime") val fxTime: String,
    @SerializedName("temp") val temp: String,
    @SerializedName("icon") val icon: String,
    @SerializedName("text") val text: String,
    @SerializedName("wind360") val wind360: String,
    @SerializedName("windSpeed") val windSpeed: String,
    @SerializedName("humidity") val humidity: String,
    @SerializedName("pop") val pop: String,
    @SerializedName("precip") val precip: String,
    @SerializedName("pressure") val pressure: String
)

/**
 * 和风天气参考信息
 */
data class QWeatherRefer(
    @SerializedName("sources") val sources: List<String>,
    @SerializedName("license") val license: List<String>
)

/**
 * 城市搜索响应
 */
data class QWeatherGeoResponse(
    @SerializedName("code") val code: String,
    @SerializedName("location") val location: List<QWeatherLocation>,
    @SerializedName("refer") val refer: QWeatherRefer
)

/**
 * 城市位置信息
 */
data class QWeatherLocation(
    @SerializedName("name") val name: String,
    @SerializedName("id") val id: String,
    @SerializedName("lat") val lat: String,
    @SerializedName("lon") val lon: String,
    @SerializedName("adm2") val adm2: String,
    @SerializedName("adm1") val adm1: String,
    @SerializedName("country") val country: String,
    @SerializedName("tz") val tz: String,
    @SerializedName("utcOffset") val utcOffset: String,
    @SerializedName("isDst") val isDst: String,
    @SerializedName("type") val type: String,
    @SerializedName("rank") val rank: String,
    @SerializedName("fxLink") val fxLink: String
) : Serializable

// ====== 兼容层数据模型 ======

/**
 * 兼容原有WeatherData的适配类
 */
data class WeatherData(
    val coord: Coordinates,
    val weather: List<WeatherCondition>,
    val base: String,
    val main: MainWeatherData,
    val visibility: Int,
    val wind: WindData,
    val clouds: CloudData? = null,
    val rain: RainData? = null,
    val snow: SnowData? = null,
    val dt: Long,
    val sys: SystemData,
    val timezone: Int,
    val id: Int,
    val name: String,
    val cod: Int
) {
    companion object {
        fun fromQWeather(current: QWeatherCurrentResponse, location: QWeatherLocation): WeatherData {
            return WeatherData(
                coord = Coordinates(location.lon.toDouble(), location.lat.toDouble()),
                weather = listOf(WeatherCondition(
                    id = current.now.icon.toIntOrNull() ?: 100,
                    main = current.now.text,
                    description = current.now.text,
                    icon = current.now.icon
                )),
                base = "stations",
                main = MainWeatherData(
                    temp = current.now.temp.toDouble(),
                    feelsLike = current.now.feelsLike.toDouble(),
                    tempMin = current.now.temp.toDouble(),
                    tempMax = current.now.temp.toDouble(),
                    pressure = current.now.pressure.toIntOrNull() ?: 1013,
                    humidity = current.now.humidity.toInt(),
                    seaLevel = null,
                    grndLevel = null
                ),
                visibility = (current.now.vis.toDoubleOrNull() ?: 10.0).times(1000).toInt(),
                wind = WindData(
                    speed = current.now.windSpeed.toDoubleOrNull() ?: 0.0,
                    deg = current.now.wind360.toIntOrNull() ?: 0,
                    gust = null
                ),
                clouds = CloudData(current.now.cloud?.toIntOrNull() ?: 0),
                rain = null,
                snow = null,
                dt = System.currentTimeMillis() / 1000,
                sys = SystemData(
                    type = 1,
                    id = 0,
                    country = location.country,
                    sunrise = 0L,
                    sunset = 0L
                ),
                timezone = 0,
                id = location.id.toIntOrNull() ?: 0,
                name = location.name,
                cod = 200
            )
        }
    }
}

/**
 * 坐标信息
 */
data class Coordinates(
    val lon: Double,
    val lat: Double
)

/**
 * 天气状况
 */
data class WeatherCondition(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

/**
 * 主要天气参数
 */
data class MainWeatherData(
    val temp: Double,
    val feelsLike: Double,
    val tempMin: Double,
    val tempMax: Double,
    val pressure: Int,
    val humidity: Int,
    val seaLevel: Int? = null,
    val grndLevel: Int? = null
)

/**
 * 风力信息
 */
data class WindData(
    val speed: Double,
    val deg: Int,
    val gust: Double? = null
)

/**
 * 云层信息
 */
data class CloudData(
    val all: Int
)

/**
 * 降雨信息
 */
data class RainData(
    val oneHour: Double? = null,
    val threeHour: Double? = null
)

/**
 * 降雪信息
 */
data class SnowData(
    val oneHour: Double? = null,
    val threeHour: Double? = null
)

/**
 * 系统信息
 */
data class SystemData(
    val type: Int,
    val id: Int,
    val country: String,
    val sunrise: Long,
    val sunset: Long
)

// ====== 预报数据模型 ======

/**
 * 预报数据
 */
data class ForecastData(
    val cod: String,
    val message: Int,
    val cnt: Int,
    val list: List<ForecastItem>,
    val city: CityInfo
) {
    companion object {
        fun fromQWeatherHourly(hourlyResponse: QWeatherHourlyResponse, location: QWeatherLocation): ForecastData {
            val items = hourlyResponse.hourly.map { hourly ->
                ForecastItem(
                    dt = 0L,
                    main = MainWeatherData(
                        temp = hourly.temp.toDouble(),
                        feelsLike = hourly.temp.toDouble(),
                        tempMin = hourly.temp.toDouble(),
                        tempMax = hourly.temp.toDouble(),
                        pressure = hourly.pressure.toIntOrNull() ?: 1013,
                        humidity = hourly.humidity.toInt()
                    ),
                    weather = listOf(WeatherCondition(
                        id = hourly.icon.toIntOrNull() ?: 100,
                        main = hourly.text,
                        description = hourly.text,
                        icon = hourly.icon
                    )),
                    clouds = CloudData(0),
                    wind = WindData(
                        speed = hourly.windSpeed.toDoubleOrNull() ?: 0.0,
                        deg = hourly.wind360.toIntOrNull() ?: 0
                    ),
                    visibility = 10000,
                    pop = hourly.pop.toDoubleOrNull() ?: 0.0,
                    rain = if (hourly.precip.toDoubleOrNull() ?: 0.0 > 0) RainData(threeHour = hourly.precip.toDouble()) else null,
                    snow = null,
                    sys = ForecastSystemData("d"),
                    dtTxt = hourly.fxTime
                )
            }
            
            return ForecastData(
                cod = "200",
                message = 0,
                cnt = items.size,
                list = items,
                city = CityInfo(
                    id = location.id.toIntOrNull() ?: 0,
                    name = location.name,
                    coord = Coordinates(location.lon.toDouble(), location.lat.toDouble()),
                    country = location.country,
                    population = 0,
                    timezone = 0,
                    sunrise = 0L,
                    sunset = 0L
                )
            )
        }
        
        fun fromQWeatherDaily(dailyResponse: QWeatherForecastResponse, location: QWeatherLocation): ForecastData {
            val items = dailyResponse.daily.map { daily ->
                ForecastItem(
                    dt = 0L,
                    main = MainWeatherData(
                        temp = daily.tempMax.toDouble(),
                        feelsLike = daily.tempMax.toDouble(),
                        tempMin = daily.tempMin.toDouble(),
                        tempMax = daily.tempMax.toDouble(),
                        pressure = daily.pressure.toIntOrNull() ?: 1013,
                        humidity = daily.humidity.toInt()
                    ),
                    weather = listOf(WeatherCondition(
                        id = daily.iconDay.toIntOrNull() ?: 100,
                        main = daily.textDay,
                        description = daily.textDay,
                        icon = daily.iconDay
                    )),
                    clouds = CloudData(0),
                    wind = WindData(
                        speed = daily.windSpeedDay.toDoubleOrNull() ?: 0.0,
                        deg = daily.wind360Day.toIntOrNull() ?: 0
                    ),
                    visibility = (daily.vis.toDoubleOrNull() ?: 10.0).times(1000).toInt(),
                    pop = 0.0,
                    rain = if (daily.precip.toDoubleOrNull() ?: 0.0 > 0) RainData(threeHour = daily.precip.toDouble()) else null,
                    snow = null,
                    sys = ForecastSystemData("d"),
                    dtTxt = daily.fxDate
                )
            }
            
            return ForecastData(
                cod = "200",
                message = 0,
                cnt = items.size,
                list = items,
                city = CityInfo(
                    id = location.id.toIntOrNull() ?: 0,
                    name = location.name,
                    coord = Coordinates(location.lon.toDouble(), location.lat.toDouble()),
                    country = location.country,
                    population = 0,
                    timezone = 0,
                    sunrise = 0L,
                    sunset = 0L
                )
            )
        }
    }
}

/**
 * 预报项目
 */
data class ForecastItem(
    val dt: Long,
    val main: MainWeatherData,
    val weather: List<WeatherCondition>,
    val clouds: CloudData,
    val wind: WindData,
    val visibility: Int,
    val pop: Double,
    val rain: RainData? = null,
    val snow: SnowData? = null,
    val sys: ForecastSystemData,
    val dtTxt: String
)

/**
 * 城市信息
 */
data class CityInfo(
    val id: Int,
    val name: String,
    val coord: Coordinates,
    val country: String,
    val population: Int,
    val timezone: Int,
    val sunrise: Long,
    val sunset: Long
)

/**
 * 预报系统信息
 */
data class ForecastSystemData(
    val pod: String
)

// ====== UI显示用数据模型 ======

/**
 * 小时预报数据 (用于UI显示)
 */
data class HourlyForecast(
    val time: String,
    val temperature: Int,
    val weatherIcon: String,
    val weatherDescription: String,
    val precipitation: Int
)

/**
 * 日预报数据 (用于UI显示)
 */
data class DailyForecast(
    val date: String,
    val dayOfWeek: String,
    val maxTemp: Int,
    val minTemp: Int,
    val weatherIcon: String,
    val weatherDescription: String,
    val precipitation: Int
)