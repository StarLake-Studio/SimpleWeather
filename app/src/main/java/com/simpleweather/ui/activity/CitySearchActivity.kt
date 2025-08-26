package com.simpleweather.ui.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.simpleweather.data.model.*
import com.simpleweather.databinding.ActivityCitySearchBinding
import com.simpleweather.ui.adapter.CitySearchResultAdapter
import com.simpleweather.ui.adapter.PopularCityAdapter
import com.simpleweather.ui.viewmodel.CitySearchViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 城市搜索Activity
 */
class CitySearchActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SELECTED_CITY = "selected_city"
        const val REQUEST_CODE_CITY_SEARCH = 1001
    }

    private lateinit var binding: ActivityCitySearchBinding
    private lateinit var viewModel: CitySearchViewModel
    private lateinit var searchResultAdapter: CitySearchResultAdapter
    private lateinit var popularCityAdapter: PopularCityAdapter

    private var searchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupViewModel()
        setupRecyclerViews()
        setupSearchInput()
        loadPopularCities()
    }

    private fun setupUI() {
        // 设置工具栏
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[CitySearchViewModel::class.java]

        // 观察搜索结果
        viewModel.searchResults.observe(this) { response ->
            when (response) {
                is WeatherResponse.Loading -> {
                    showLoading(true)
                }
                is WeatherResponse.Success -> {
                    showLoading(false)
                    showSearchResults(response.data)
                }
                is WeatherResponse.Error -> {
                    showLoading(false)
                    showEmptyState("搜索失败: ${response.message}")
                }
            }
        }

        // 观察热门城市
        viewModel.popularCities.observe(this) { cities ->
            popularCityAdapter.submitList(cities)
        }
    }

    private fun setupRecyclerViews() {
        // 搜索结果列表
        searchResultAdapter = CitySearchResultAdapter { city ->
            selectCity(city)
        }
        binding.searchResultsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@CitySearchActivity)
            adapter = searchResultAdapter
        }

        // 热门城市网格
        popularCityAdapter = PopularCityAdapter { cityName ->
            selectCityByName(cityName)
        }
        
        val flexLayoutManager = FlexboxLayoutManager(this).apply {
            flexDirection = FlexDirection.ROW
            justifyContent = JustifyContent.FLEX_START
        }
        
        binding.popularCitiesRecyclerView.apply {
            layoutManager = flexLayoutManager
            adapter = popularCityAdapter
        }
    }

    private fun setupSearchInput() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                searchQuery = query
                
                // 显示/隐藏清除按钮
                binding.clearButton.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                
                // 延迟搜索避免频繁调用
                lifecycleScope.launch {
                    delay(300)
                    if (searchQuery == query && query.isNotEmpty()) {
                        searchCity(query)
                    } else if (query.isEmpty()) {
                        showPopularCities()
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // 清除按钮
        binding.clearButton.setOnClickListener {
            binding.searchEditText.text?.clear()
        }

        // 键盘搜索按钮
        binding.searchEditText.setOnEditorActionListener { _, _, _ ->
            val query = binding.searchEditText.text?.toString()?.trim()
            if (!query.isNullOrEmpty()) {
                searchCity(query)
            }
            true
        }
    }

    private fun loadPopularCities() {
        viewModel.loadPopularCities()
        showPopularCities()
    }

    private fun searchCity(query: String) {
        if (query.isBlank()) return
        
        viewModel.searchCities(query)
    }

    private fun selectCity(city: QWeatherLocation) {
        val intent = Intent().apply {
            putExtra(EXTRA_SELECTED_CITY, city)
        }
        setResult(Activity.RESULT_OK, intent)
        finish()
    }

    private fun selectCityByName(cityName: String) {
        // 通过城市名称搜索并选择第一个结果
        lifecycleScope.launch {
            try {
                viewModel.searchCities(cityName)
                // 等待搜索结果，然后自动选择第一个
                viewModel.searchResults.observe(this@CitySearchActivity) { response ->
                    if (response is WeatherResponse.Success && response.data.isNotEmpty()) {
                        selectCity(response.data.first())
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@CitySearchActivity, "选择城市失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showSearchResults(cities: List<QWeatherLocation>) {
        if (cities.isEmpty()) {
            showEmptyState("未找到相关城市")
        } else {
            binding.searchResultsRecyclerView.visibility = View.VISIBLE
            binding.popularCitiesLayout.visibility = View.GONE
            binding.emptyStateLayout.visibility = View.GONE
            searchResultAdapter.submitList(cities)
        }
    }

    private fun showPopularCities() {
        binding.searchResultsRecyclerView.visibility = View.GONE
        binding.popularCitiesLayout.visibility = View.VISIBLE
        binding.emptyStateLayout.visibility = View.GONE
    }

    private fun showEmptyState(message: String) {
        binding.searchResultsRecyclerView.visibility = View.GONE
        binding.popularCitiesLayout.visibility = View.GONE
        binding.emptyStateLayout.visibility = View.VISIBLE
        binding.emptyStateText.text = message
    }

    private fun showLoading(isLoading: Boolean) {
        binding.loadingLayout.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            binding.searchResultsRecyclerView.visibility = View.GONE
            binding.popularCitiesLayout.visibility = View.GONE
            binding.emptyStateLayout.visibility = View.GONE
        }
    }
}