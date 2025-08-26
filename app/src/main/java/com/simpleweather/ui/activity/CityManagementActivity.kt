package com.simpleweather.ui.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simpleweather.R
import com.simpleweather.data.local.CityStorageManager
import com.simpleweather.data.model.QWeatherLocation
import com.simpleweather.databinding.ActivityCityManagementBinding
import com.simpleweather.ui.adapter.CityManagementAdapter

/**
 * 城市管理Activity
 */
class CityManagementActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SELECTED_CITY = "selected_city"
        const val EXTRA_USE_GPS = "use_gps"
        const val REQUEST_CODE_CITY_MANAGEMENT = 1002
    }

    private lateinit var binding: ActivityCityManagementBinding
    private lateinit var cityStorage: CityStorageManager
    private lateinit var cityAdapter: CityManagementAdapter

    private var savedCities = mutableListOf<QWeatherLocation>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCityManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupRecyclerView()
        loadCities()
    }

    private fun setupUI() {
        // 设置工具栏
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 初始化存储管理器
        cityStorage = CityStorageManager.getInstance(this)

        // 设置GPS开关
        binding.gpsSwitch.isChecked = cityStorage.isUsingGPS()
        binding.gpsSwitch.setOnCheckedChangeListener { _, isChecked ->
            cityStorage.setUseGPS(isChecked)
            updateCurrentCityDisplay()
            
            if (isChecked) {
                // 返回使用GPS的结果
                returnResult(null, true)
            }
        }

        // 添加城市按钮
        binding.addCityButton.setOnClickListener {
            openCitySearch()
        }
    }

    private fun setupRecyclerView() {
        cityAdapter = CityManagementAdapter(
            onCityClick = { city ->
                // 选择城市
                selectCity(city)
            },
            onDeleteClick = { city ->
                // 删除城市
                deleteCity(city)
            }
        )

        binding.citiesRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@CityManagementActivity)
            adapter = cityAdapter
        }
    }

    private fun loadCities() {
        savedCities.clear()
        savedCities.addAll(cityStorage.getSavedCities())
        
        updateUI()
    }

    private fun updateUI() {
        if (savedCities.isEmpty()) {
            binding.citiesRecyclerView.visibility = View.GONE
            binding.emptyStateLayout.visibility = View.VISIBLE
        } else {
            binding.citiesRecyclerView.visibility = View.VISIBLE
            binding.emptyStateLayout.visibility = View.GONE
        }

        updateCurrentCityDisplay()
    }

    private fun updateCurrentCityDisplay() {
        val currentCity = cityStorage.getCurrentCity()
        val isUsingGPS = cityStorage.isUsingGPS()
        
        cityAdapter.updateCities(savedCities, currentCity?.id, isUsingGPS)
    }

    private fun selectCity(city: QWeatherLocation) {
        cityStorage.setCurrentCity(city)
        updateCurrentCityDisplay()
        
        // 返回选中的城市
        returnResult(city, false)
    }

    private fun deleteCity(city: QWeatherLocation) {
        cityStorage.removeCityFromFavorites(city.id)
        loadCities()
    }

    private fun openCitySearch() {
        val intent = Intent(this, CitySearchActivity::class.java)
        startActivityForResult(intent, CitySearchActivity.REQUEST_CODE_CITY_SEARCH)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == CitySearchActivity.REQUEST_CODE_CITY_SEARCH && resultCode == Activity.RESULT_OK) {
            val selectedCity = data?.getSerializableExtra(CitySearchActivity.EXTRA_SELECTED_CITY) as? QWeatherLocation
            selectedCity?.let { city ->
                // 添加到收藏列表
                cityStorage.saveCityToFavorites(city)
                loadCities()
                
                // 自动选择新添加的城市
                selectCity(city)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.city_management_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add_city -> {
                openCitySearch()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun returnResult(city: QWeatherLocation?, useGPS: Boolean) {
        val intent = Intent().apply {
            if (city != null) {
                putExtra(EXTRA_SELECTED_CITY, city)
            }
            putExtra(EXTRA_USE_GPS, useGPS)
        }
        setResult(Activity.RESULT_OK, intent)
        finish()
    }
}