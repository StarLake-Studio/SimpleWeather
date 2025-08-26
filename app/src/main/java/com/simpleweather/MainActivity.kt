package com.simpleweather

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowInsetsController
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.simpleweather.data.model.*
import com.simpleweather.databinding.ActivityMainBinding
import com.simpleweather.data.local.CityStorageManager
import com.simpleweather.data.local.WeatherCacheManager
import com.simpleweather.ui.activity.CitySearchActivity
import com.simpleweather.ui.activity.CityManagementActivity
import com.simpleweather.ui.activity.SettingsActivity
import com.simpleweather.ui.adapter.DailyForecastAdapter
import com.simpleweather.ui.adapter.HourlyForecastAdapter
import com.simpleweather.ui.viewmodel.WeatherViewModel
import com.simpleweather.utils.NetworkUtils
import com.simpleweather.utils.CrashReporter
import kotlinx.coroutines.launch
import java.io.PrintWriter
import java.io.StringWriter

/**
 * 完整版MainActivity - 天气应用主界面
 * 包含完整的天气应用功能
 */
class MainActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "MainActivity"
    }
    
    private var binding: ActivityMainBinding? = null
    private var weatherViewModel: WeatherViewModel? = null
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var hourlyAdapter: HourlyForecastAdapter? = null
    private var dailyAdapter: DailyForecastAdapter? = null
    private var cityStorage: CityStorageManager? = null
    private var isDestroyed = false
    
    // 位置权限请求launcher
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (fineLocationGranted || coarseLocationGranted) {
            getCurrentLocation()
        } else {
            // 权限被拒绝，使用默认城市
            loadWeatherData("北京")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 设置沉浸式状态栏
        setupImmersiveStatusBar()
        
        // 初始化崩溃报告器
        CrashReporter.init(this)
        
        Log.d(TAG, "onCreate开始")
        
        try {
            // 步骤1: 初始化ViewBinding
            Log.d(TAG, "初始化ViewBinding")
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding!!.root)
            Log.d(TAG, "ViewBinding初始化成功")
            
            // 初始化城市存储管理器
            cityStorage = CityStorageManager.getInstance(this)
            
            // 步骤2: 设置UI
            Log.d(TAG, "设置UI")
            setupUI()
            
            // 步骤3: 初始化ViewModel
            Log.d(TAG, "初始化ViewModel")
            setupViewModel()
            
            // 步骤4: 设置RecyclerView
            Log.d(TAG, "设置RecyclerView")
            setupRecyclerViews()
            
            // 步骤5: 设置监听器
            Log.d(TAG, "设置监听器")
            setupListeners()
            
            // 步骤6: 检查权限并加载数据
            Log.d(TAG, "检查权限并加载天气数据")
            loadInitialWeatherData()
            
            // 步骤7: 显示初始提示
            showInitialTips()
            
            Log.d(TAG, "onCreate完成")
        } catch (e: Exception) {
            Log.e(TAG, "onCreate发生异常", e)
            val stackTrace = getStackTraceString(e)
            Log.e(TAG, "详细错误信息: $stackTrace")
            
            // 记录启动错误
            CrashReporter.logStartupError(this, "MainActivity.onCreate", e)
            
            // 显示错误信息给用户
            showErrorToUser("应用初始化失败: ${e.message}")
            
            // 尝试显示基本错误界面
            showBasicErrorUI()
        }
    }
    
    private fun setupUI() {
        try {
            Log.d(TAG, "setupUI开始")
            val currentBinding = binding ?: throw IllegalStateException("binding为null")
            
            // 设置工具栏
            Log.d(TAG, "设置工具栏")
            setSupportActionBar(currentBinding.toolbar)
            
            // 配置下拉刷新
            Log.d(TAG, "配置下拉刷新")
            currentBinding.swipeRefreshLayout.setColorSchemeColors(
                ContextCompat.getColor(this, R.color.md_theme_light_primary)
            )
            
            Log.d(TAG, "setupUI完成")
        } catch (e: Exception) {
            Log.e(TAG, "setupUI异常", e)
            CrashReporter.logError(this, "MainActivity", "setupUI失败", e)
            throw e
        }
    }
    
    private fun setupViewModel() {
        try {
            Log.d(TAG, "setupViewModel开始")
            val currentBinding = binding ?: throw IllegalStateException("binding为null")
            
            Log.d(TAG, "创建WeatherViewModel")
            weatherViewModel = ViewModelProvider(this)[WeatherViewModel::class.java]
            
            Log.d(TAG, "创建FusedLocationProviderClient")
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            
            Log.d(TAG, "设置观察者")
        
        // 观察天气数据
        weatherViewModel?.currentWeather?.observe(this) { response ->
            when (response) {
                is WeatherResponse.Loading -> {
                    Log.d(TAG, "天气数据加载中")
                    showLoading(true)
                }
                is WeatherResponse.Success -> {
                    Log.d(TAG, "天气数据加载成功")
                    showLoading(false)
                    updateCurrentWeatherUI(response.data)
                }
                is WeatherResponse.Error -> {
                    Log.e(TAG, "天气数据加载失败: ${response.message}")
                    showLoading(false)
                    showError(response.message)
                }
            }
        }
        
        // 观察预报数据
        weatherViewModel?.forecast?.observe(this) { response ->
            when (response) {
                is WeatherResponse.Loading -> {
                    // 预报加载中
                }
                is WeatherResponse.Success -> {
                    updateHourlyForecastUI(response.data)
                }
                is WeatherResponse.Error -> {
                    // 预报数据加载失败，但不影响当前天气显示
                }
            }
        }
        
        // 观察日预报数据
        weatherViewModel?.dailyForecast?.observe(this) { response ->
            when (response) {
                is WeatherResponse.Loading -> {
                    // 日预报加载中
                }
                is WeatherResponse.Success -> {
                    updateDailyForecastUI(response.data)
                }
                is WeatherResponse.Error -> {
                    // 日预报数据加载失败，但不影响其他显示
                }
            }
        }
        
        Log.d(TAG, "setupViewModel完成")
        } catch (e: Exception) {
            Log.e(TAG, "setupViewModel异常", e)
            CrashReporter.logError(this, "MainActivity", "setupViewModel失败", e)
            throw e
        }
    }
    
    private fun setupRecyclerViews() {
        try {
            Log.d(TAG, "setupRecyclerViews开始")
            val currentBinding = binding ?: throw IllegalStateException("binding为null")
            
            // 设置小时预报RecyclerView
            Log.d(TAG, "创建HourlyForecastAdapter")
            hourlyAdapter = HourlyForecastAdapter()
            currentBinding.hourlyForecastRecyclerView.apply {
                layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
                adapter = hourlyAdapter
            }
            
            // 设置日预报RecyclerView
            Log.d(TAG, "创建DailyForecastAdapter")
            dailyAdapter = DailyForecastAdapter()
            currentBinding.dailyForecastRecyclerView.apply {
                layoutManager = LinearLayoutManager(this@MainActivity)
                adapter = dailyAdapter
            }
            
            Log.d(TAG, "setupRecyclerViews完成")
        } catch (e: Exception) {
            Log.e(TAG, "setupRecyclerViews异常", e)
            CrashReporter.logError(this, "MainActivity", "setupRecyclerViews失败", e)
            throw e
        }
    }
    
    private fun setupListeners() {
        try {
            Log.d(TAG, "setupListeners开始")
            val currentBinding = binding ?: throw IllegalStateException("binding为null")
            
            // 下拉刷新监听
            Log.d(TAG, "设置下拉刷新监听")
            currentBinding.swipeRefreshLayout.setOnRefreshListener {
                Log.d(TAG, "用户触发下拉刷新")
                checkLocationPermissionAndLoadData()
            }
            
            // 重试按钮监听
            Log.d(TAG, "设置重试按钮监听")
            currentBinding.retryButton.setOnClickListener {
                Log.d(TAG, "用户点击重试按钮")
                checkLocationPermissionAndLoadData()
            }
            
            // 位置文字点击监听 - 打开城市管理
            Log.d(TAG, "设置位置文字点击监听")
            currentBinding.locationText.setOnClickListener {
                Log.d(TAG, "用户点击位置文字，打开城市管理")
                openCityManagement()
            }
            
            // 温度趋势图表按钮点击监听
            Log.d(TAG, "设置图表按钮点击监听")
            currentBinding.temperatureChartButton.setOnClickListener {
                Log.d(TAG, "用户点击图表按钮，打开天气图表")
                openWeatherCharts()
            }
            
            Log.d(TAG, "setupListeners完成")
        } catch (e: Exception) {
            Log.e(TAG, "setupListeners异常", e)
            CrashReporter.logError(this, "MainActivity", "setupListeners失败", e)
            throw e
        }
    }
    
    private fun checkLocationPermissionAndLoadData() {
        val storage = cityStorage ?: return
        
        // 检查用户是否设置使用GPS
        if (storage.isUsingGPS() && hasLocationPermission()) {
            getCurrentLocation()
        } else if (storage.isUsingGPS() && !hasLocationPermission()) {
            requestLocationPermission()
        } else {
            // 用户使用固定城市，刷新当前选择的城市天气
            val currentCity = storage.getCurrentCity()
            if (currentCity != null) {
                Log.d(TAG, "刷新当前城市天气: ${currentCity.name}")
                loadWeatherData(currentCity.name)
            } else {
                // 如果没有保存的城市，使用默认城市
                val defaultCity = storage.getDefaultCity()
                loadWeatherData(defaultCity.name)
            }
        }
    }
    
    /**
     * 智能加载初始天气数据
     */
    private fun loadInitialWeatherData() {
        val storage = cityStorage ?: return
        
        if (storage.isUsingGPS()) {
            Log.d(TAG, "使用GPS定位加载天气")
            checkLocationPermissionAndLoadData()
        } else {
            val currentCity = storage.getCurrentCity()
            if (currentCity != null) {
                Log.d(TAG, "使用保存的城市: ${currentCity.name}")
                loadWeatherData(currentCity.name)
            } else {
                // 如果没有保存的城市，使用默认城市
                Log.d(TAG, "没有保存的城市，使用默认城市")
                val defaultCity = storage.getDefaultCity()
                loadWeatherData(defaultCity.name)
            }
        }
    }
    
    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
    
    private fun getCurrentLocation() {
        Log.d(TAG, "getCurrentLocation开始")
        
        if (!hasLocationPermission()) {
            Log.d(TAG, "没有位置权限，使用默认城市")
            val storage = cityStorage
            val defaultCity = storage?.getDefaultCity()?.name ?: "北京"
            loadWeatherData(defaultCity)
            return
        }
        
        try {
            val client = fusedLocationClient ?: throw IllegalStateException("fusedLocationClient为null")
            
            // 先尝试获取上次位置（快速）
            client.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (location != null && isRecentLocation(location)) {
                        Log.d(TAG, "使用缓存位置: ${location.latitude}, ${location.longitude}")
                        saveGPSLocation(location.latitude, location.longitude)
                        loadWeatherData(location.latitude, location.longitude)
                    } else {
                        Log.d(TAG, "缓存位置无效，请求新位置")
                        requestFastLocation()
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "获取缓存位置失败", e)
                    requestFastLocation()
                }
        } catch (e: SecurityException) {
            Log.e(TAG, "位置权限异常", e)
            val storage = cityStorage
            val defaultCity = storage?.getDefaultCity()?.name ?: "北京"
            loadWeatherData(defaultCity)
        } catch (e: Exception) {
            Log.e(TAG, "获取位置异常", e)
            val storage = cityStorage
            val defaultCity = storage?.getDefaultCity()?.name ?: "北京"
            loadWeatherData(defaultCity)
        }
    }
    
    /**
     * 判断位置是否近期有效（放宽条件）
     */
    private fun isRecentLocation(location: Location): Boolean {
        val age = System.currentTimeMillis() - location.time
        // 放宽到15分钟内的位置都可以使用
        return age < 15 * 60 * 1000
    }
    
    /**
     * 快速定位请求（网络优先）
     */
    private fun requestFastLocation() {
        try {
            val client = fusedLocationClient ?: return
            
            // 使用平衡精度的定位请求，优先网络定位
            val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
                com.google.android.gms.location.Priority.PRIORITY_BALANCED_POWER_ACCURACY, 3000
            ).apply {
                setMaxUpdates(1)
                setMaxUpdateDelayMillis(5000) // 减少到5秒超时
            }.build()
            
            val locationCallback = object : com.google.android.gms.location.LocationCallback() {
                override fun onLocationResult(locationResult: com.google.android.gms.location.LocationResult) {
                    val location = locationResult.lastLocation
                    if (location != null) {
                        Log.d(TAG, "快速定位成功: ${location.latitude}, ${location.longitude}")
                        saveGPSLocation(location.latitude, location.longitude)
                        loadWeatherData(location.latitude, location.longitude)
                        client.removeLocationUpdates(this)
                    } else {
                        Log.d(TAG, "快速定位失败，使用默认城市")
                        useDefaultLocation()
                    }
                }
            }
            
            client.requestLocationUpdates(locationRequest, locationCallback, null)
            
            // 5秒超时（减少等待时间）
            android.os.Handler().postDelayed({
                client.removeLocationUpdates(locationCallback)
                Log.d(TAG, "快速定位超时，使用默认城市")
                useDefaultLocation()
            }, 5000)
            
        } catch (e: SecurityException) {
            Log.e(TAG, "快速定位权限异常", e)
            useDefaultLocation()
        }
    }
    
    /**
     * 使用默认城市
     */
    private fun useDefaultLocation() {
        val storage = cityStorage
        val defaultCity = storage?.getDefaultCity()?.name ?: "北京"
        loadWeatherData(defaultCity)
    }
    
    /**
     * 保存GPS位置
     */
    private fun saveGPSLocation(latitude: Double, longitude: Double) {
        try {
            cityStorage?.saveGPSLocation(latitude, longitude)
        } catch (e: Exception) {
            Log.e(TAG, "保存GPS位置失败", e)
        }
    }
    
    private fun loadWeatherData(latitude: Double, longitude: Double) {
        Log.d(TAG, "loadWeatherData by coordinates: $latitude, $longitude")
        
        try {
            // 检查网络状态
            if (!NetworkUtils.isNetworkAvailable(this)) {
                Log.w(TAG, "网络不可用")
                showError("网络连接不可用，请检查网络设置")
                return
            }
            
            val viewModel = weatherViewModel ?: throw IllegalStateException("weatherViewModel为null")
            
            lifecycleScope.launch {
                try {
                    Log.d(TAG, "开始加载坐标天气数据")
                    viewModel.loadWeatherByCoordinates(latitude, longitude)
                } catch (e: Exception) {
                    Log.e(TAG, "加载坐标天气数据异常", e)
                    showError("加载天气数据失败: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "loadWeatherData异常", e)
            showError("加载天气数据时发生错误: ${e.message}")
        }
    }
    
    private fun loadWeatherData(cityName: String) {
        Log.d(TAG, "loadWeatherData by city: $cityName")
        
        try {
            // 检查网络状态
            if (!NetworkUtils.isNetworkAvailable(this)) {
                Log.w(TAG, "网络不可用")
                showError("网络连接不可用，请检查网络设置")
                return
            }
            
            val viewModel = weatherViewModel ?: throw IllegalStateException("weatherViewModel为null")
            
            lifecycleScope.launch {
                try {
                    Log.d(TAG, "开始加载城市天气数据")
                    viewModel.loadWeatherByCity(cityName)
                } catch (e: Exception) {
                    Log.e(TAG, "加载城市天气数据异常", e)
                    showError("加载天气数据失败: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "loadWeatherData异常", e)
            showError("加载天气数据时发生错误: ${e.message}")
        }
    }
    
    private fun updateCurrentWeatherUI(weatherData: WeatherData) {
        try {
            Log.d(TAG, "updateCurrentWeatherUI开始")
            val currentBinding = binding ?: throw IllegalStateException("binding为null")
            
            with(currentBinding) {
            // 位置信息
            locationText.text = weatherData.name
            
            // 主要温度信息
            temperatureText.text = "${weatherData.main.temp.toInt()}°"
            weatherDescriptionText.text = weatherData.weather.firstOrNull()?.description ?: ""
            feelsLikeText.text = "体感温度 ${weatherData.main.feelsLike.toInt()}°"
            
            // 天气图标
            val iconCode = weatherData.weather.firstOrNull()?.icon ?: ""
            weatherIconText.text = WeatherIcons.getWeatherEmoji(iconCode)
            
            // 添加长按分享功能
            weatherIconText.setOnLongClickListener {
                shareWeatherInfo(weatherData)
                true
            }
            
            // 详细信息
            humidityText.text = "${weatherData.main.humidity}%"
            windSpeedText.text = "${(weatherData.wind.speed * 3.6).toInt()} km/h" // m/s转换为km/h
            pressureText.text = "${weatherData.main.pressure} hPa"
            visibilityText.text = "${weatherData.visibility / 1000} km"
            
            // 检查是否为缓存数据
            showCacheStatus(weatherData)
        }
        
            // 停止刷新动画
            currentBinding.swipeRefreshLayout.isRefreshing = false
            
            // 更新动态主题
            updateDynamicTheme(weatherData)
            
            Log.d(TAG, "updateCurrentWeatherUI完成")
        } catch (e: Exception) {
            Log.e(TAG, "updateCurrentWeatherUI异常", e)
            showError("更新天气界面失败: ${e.message}")
        }
    }
    
    private fun updateHourlyForecastUI(forecastData: ForecastData) {
        try {
            Log.d(TAG, "updateHourlyForecastUI开始")
            val viewModel = weatherViewModel ?: throw IllegalStateException("weatherViewModel为null")
            val adapter = hourlyAdapter ?: throw IllegalStateException("hourlyAdapter为null")
            
            // 更新小时预报
            val hourlyForecasts = viewModel.repository.convertToHourlyForecast(forecastData)
            adapter.submitList(hourlyForecasts)
            
            Log.d(TAG, "updateHourlyForecastUI完成")
        } catch (e: Exception) {
            Log.e(TAG, "updateHourlyForecastUI异常", e)
        }
    }
    
    private fun updateDailyForecastUI(forecastData: ForecastData) {
        try {
            Log.d(TAG, "updateDailyForecastUI开始")
            val viewModel = weatherViewModel ?: throw IllegalStateException("weatherViewModel为null")
            val adapter = dailyAdapter ?: throw IllegalStateException("dailyAdapter为null")
            
            // 更新日预报
            val dailyForecasts = viewModel.repository.convertToDailyForecast(forecastData)
            adapter.submitList(dailyForecasts)
            
            Log.d(TAG, "updateDailyForecastUI完成")
        } catch (e: Exception) {
            Log.e(TAG, "updateDailyForecastUI异常", e)
        }
    }
    
    private fun showLoading(isLoading: Boolean) {
        try {
            val currentBinding = binding ?: return
            
            with(currentBinding) {
                if (isLoading) {
                    loadingIndicator.visibility = View.VISIBLE
                    errorLayout.visibility = View.GONE
                    currentWeatherCard.visibility = View.GONE
                } else {
                    loadingIndicator.visibility = View.GONE
                    currentWeatherCard.visibility = View.VISIBLE
                }
                swipeRefreshLayout.isRefreshing = false
            }
        } catch (e: Exception) {
            Log.e(TAG, "showLoading异常", e)
        }
    }
    
    private fun showError(message: String) {
        try {
            Log.d(TAG, "showError: $message")
            val currentBinding = binding ?: return
            
            with(currentBinding) {
                loadingIndicator.visibility = View.GONE
                errorLayout.visibility = View.VISIBLE
                currentWeatherCard.visibility = View.GONE
                errorMessage.text = message
                swipeRefreshLayout.isRefreshing = false
            }
            
            // 同时显示Toast消息
            showErrorToUser(message)
        } catch (e: Exception) {
            Log.e(TAG, "showError异常", e)
        }
    }
    
    /**
     * 显示基本错误界面，防止闪退
     */
    private fun showBasicErrorUI() {
        try {
            Log.e(TAG, "显示基本错误界面")
            setContentView(android.R.layout.simple_list_item_1)
            showErrorToUser("应用启动失败，请重新启动")
        } catch (e: Exception) {
            Log.e(TAG, "连基本错误界面都无法显示", e)
            finish()
        }
    }
    
    /**
     * 显示错误消息给用户
     */
    private fun showErrorToUser(message: String) {
        try {
            if (!isDestroyed && !isFinishing) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "显示Toast失败", e)
        }
    }
    
    /**
     * 获取异常的堆栈跟踪字符串
     */
    private fun getStackTraceString(e: Throwable): String {
        return try {
            val sw = StringWriter()
            val pw = PrintWriter(sw)
            e.printStackTrace(pw)
            sw.toString()
        } catch (ex: Exception) {
            "获取堆栈跟踪失败: ${ex.message}"
        }
    }

    // 菜单相关方法
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search_city -> {
                openCitySearch()
                true
            }
            R.id.action_manage_cities -> {
                openCityManagement()
                true
            }
            R.id.action_weather_charts -> {
                openWeatherCharts()
                true
            }
            R.id.action_settings -> {
                openSettings()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * 打开城市搜索页面
     */
    private fun openCitySearch() {
        val intent = Intent(this, CitySearchActivity::class.java)
        startActivityForResult(intent, CitySearchActivity.REQUEST_CODE_CITY_SEARCH)
    }

    /**
     * 打开城市管理页面
     */
    private fun openCityManagement() {
        val intent = Intent(this, CityManagementActivity::class.java)
        startActivityForResult(intent, CityManagementActivity.REQUEST_CODE_CITY_MANAGEMENT)
    }

    /**
     * 打开天气图表页面
     */
    private fun openWeatherCharts() {
        try {
            val currentCityName = cityStorage?.getCurrentCity()?.name ?: "北京"
            val intent = Intent(this, com.simpleweather.ui.activity.WeatherChartsActivity::class.java)
            intent.putExtra("city_name", currentCityName)
            startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "打开天气图表失败", e)
            showErrorToUser("打开天气图表失败: ${e.message}")
        }
    }

    /**
     * 打开设置页面
     */
    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        when (requestCode) {
            CitySearchActivity.REQUEST_CODE_CITY_SEARCH -> {
                if (resultCode == Activity.RESULT_OK) {
                    val selectedCity = data?.getSerializableExtra(CitySearchActivity.EXTRA_SELECTED_CITY) as? QWeatherLocation
                    selectedCity?.let { city ->
                        Log.d(TAG, "用户选择了城市: ${city.name}")
                        loadWeatherData(city.name)
                    }
                }
            }
            CityManagementActivity.REQUEST_CODE_CITY_MANAGEMENT -> {
                if (resultCode == Activity.RESULT_OK) {
                    val selectedCity = data?.getSerializableExtra(CityManagementActivity.EXTRA_SELECTED_CITY) as? QWeatherLocation
                    val useGPS = data?.getBooleanExtra(CityManagementActivity.EXTRA_USE_GPS, false) ?: false
                    
                    if (useGPS) {
                        Log.d(TAG, "用户选择使用GPS定位")
                        checkLocationPermissionAndLoadData()
                    } else if (selectedCity != null) {
                        Log.d(TAG, "用户选择了城市: ${selectedCity.name}")
                        loadWeatherData(selectedCity.name)
                    }
                }
            }
        }
    }
    
    override fun onDestroy() {
        Log.d(TAG, "onDestroy")
        isDestroyed = true
        
        // 清理资源
        binding = null
        weatherViewModel = null
        fusedLocationClient = null
        hourlyAdapter = null
        dailyAdapter = null
        cityStorage = null
        
        super.onDestroy()
    }
    
    /**
     * 显示缓存状态
     */
    private fun showCacheStatus(weatherData: WeatherData) {
        try {
            val storage = cityStorage ?: return
            val cacheManager = WeatherCacheManager.getInstance(this)
            
            // 生成位置键
            val locationKey = if (storage.isUsingGPS()) {
                // TODO: 获取实际GPS坐标，这里使用默认值
                cacheManager.generateLocationKey(39.9, 116.4)
            } else {
                val currentCity = storage.getCurrentCity()
                if (currentCity != null) {
                    cacheManager.generateCityKey(currentCity.name)
                } else {
                    cacheManager.generateCityKey("北京")
                }
            }
            
            val lastUpdate = cacheManager.getLastUpdateTime(locationKey)
            if (lastUpdate > 0 && !NetworkUtils.isNetworkAvailable(this)) {
                // 显示缓存提示
                showErrorToUser("当前显示的是缓存数据")
            }
        } catch (e: Exception) {
            Log.e(TAG, "显示缓存状态异常", e)
        }
    }
    
    /**
     * 设置沉浸式状态栏
     */
    private fun setupImmersiveStatusBar() {
        try {
            // 启用edge-to-edge模式
            WindowCompat.setDecorFitsSystemWindows(window, false)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // Android 11+
                window.insetsController?.let { controller ->
                    controller.setSystemBarsAppearance(
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Android 6.0+
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
            
            // 设置状态栏背景为透明
            window.statusBarColor = ContextCompat.getColor(this, android.R.color.transparent)
            
        } catch (e: Exception) {
            Log.e(TAG, "设置沉浸式状态栏失败", e)
        }
    }
    
    /**
     * 更新动态主题 - 根据天气和时间
     */
    private fun updateDynamicTheme(weatherData: WeatherData) {
        try {
            val iconCode = weatherData.weather.firstOrNull()?.icon ?: "100"
            val themeColor = WeatherIcons.getWeatherThemeColor(iconCode)
            val isNight = WeatherIcons.isNightWeather(iconCode) || isNightTime()
            
            Log.d(TAG, "更新动态主题: 天气码=$iconCode, 主题色=$themeColor, 夜间=$isNight")
            
            binding?.let { currentBinding ->
                val backgroundColor = android.graphics.Color.parseColor(themeColor)
                val alpha = if (isNight) 0.15f else 0.08f
                
                // 创建渐变背景
                val gradientDrawable = android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(
                        android.graphics.Color.argb(
                            (255 * alpha).toInt(),
                            android.graphics.Color.red(backgroundColor),
                            android.graphics.Color.green(backgroundColor),
                            android.graphics.Color.blue(backgroundColor)
                        ),
                        android.graphics.Color.argb(
                            (255 * alpha * 0.3f).toInt(),
                            android.graphics.Color.red(backgroundColor),
                            android.graphics.Color.green(backgroundColor),
                            android.graphics.Color.blue(backgroundColor)
                        )
                    )
                )
                
                // 应用背景
                currentBinding.root.background = gradientDrawable
                
                // 更新应用栏颜色
                val appBarColor = if (isNight) {
                    android.graphics.Color.argb(100, 0, 0, 0)
                } else {
                    android.graphics.Color.argb(50, 255, 255, 255)
                }
                currentBinding.toolbar.setBackgroundColor(appBarColor)
            }
            
            // 更新状态栏颜色
            updateStatusBarForWeather(isNight)
            
        } catch (e: Exception) {
            Log.e(TAG, "更新动态主题失败", e)
        }
    }
    
    /**
     * 更新状态栏以适应天气主题
     */
    private fun updateStatusBarForWeather(isNight: Boolean) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.insetsController?.let { controller ->
                    if (isNight) {
                        // 夜间模式 - 深色状态栏
                        controller.setSystemBarsAppearance(
                            0,
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        )
                    } else {
                        // 日间模式 - 浅色状态栏
                        controller.setSystemBarsAppearance(
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        )
                    }
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = if (isNight) {
                    0 // 清除浅色状态栏标志
                } else {
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR // 设置浅色状态栏
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "更新状态栏主题失败", e)
        }
    }
    
    /**
     * 判断是否是夜间时间
     */
    private fun isNightTime(): Boolean {
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        // 简单判断：18:00-6:00为夜间
        return hour >= 18 || hour < 6
    }
    
    /**
     * 分享天气信息
     */
    private fun shareWeatherInfo(weatherData: WeatherData) {
        try {
            val iconEmoji = WeatherIcons.getWeatherEmoji(weatherData.weather.firstOrNull()?.icon ?: "")
            val weatherDesc = weatherData.weather.firstOrNull()?.description ?: "未知"
            val temperature = "${weatherData.main.temp.toInt()}°"
            val feelsLike = "${weatherData.main.feelsLike.toInt()}°"
            val humidity = "${weatherData.main.humidity}%"
            val windSpeed = "${(weatherData.wind.speed * 3.6).toInt()} km/h"
            
            val shareText = """
                $iconEmoji 天气分享 $iconEmoji
                
                📍 位置：${weatherData.name}
                🌡️ 温度：$temperature
                🤗 体感：$feelsLike
                ☁️ 天气：$weatherDesc
                💧 湿度：$humidity
                🌬️ 风速：$windSpeed
                
                📱 来自简单天气应用
            """.trimIndent()
            
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            
            val chooser = Intent.createChooser(shareIntent, "分享天气信息")
            startActivity(chooser)
            
        } catch (e: Exception) {
            Log.e(TAG, "分享天气信息失败", e)
            showErrorToUser("分享失败：${e.message}")
        }
    }
    
    /**
     * 显示快速提示信息
     */
    private fun showQuickTip(message: String) {
        try {
            binding?.let { currentBinding ->
                // 可以在这里添加Snackbar或其他提示方式
                showErrorToUser(message)
            }
        } catch (e: Exception) {
            Log.e(TAG, "显示快速提示失败", e)
        }
    }
    
    /**
     * 初始化快速动作提示
     */
    private fun showInitialTips() {
        try {
            // 第一次使用提示
            val sharedPrefs = getSharedPreferences("app_tips", MODE_PRIVATE)
            val isFirstTime = sharedPrefs.getBoolean("is_first_time", true)
            
            if (isFirstTime) {
                android.os.Handler().postDelayed({
                    showQuickTip("👋 欢迎使用！点击位置名可选择城市，长按图标分享天气")
                    
                    // 标记为非第一次使用
                    sharedPrefs.edit().putBoolean("is_first_time", false).apply()
                }, 2000)
            }
        } catch (e: Exception) {
            Log.e(TAG, "显示初始提示失败", e)
        }
    }
}