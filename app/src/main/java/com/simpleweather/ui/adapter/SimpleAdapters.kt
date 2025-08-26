package com.simpleweather.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.google.android.material.chip.Chip
import com.simpleweather.R
import com.simpleweather.data.model.HourlyForecast
import com.simpleweather.data.model.DailyForecast
import com.simpleweather.data.model.QWeatherLocation

/**
 * 基础适配器类 - 简化版本用于解决编译问题
 */

/**
 * 小时预报适配器
 */
class HourlyForecastAdapter : ListAdapter<HourlyForecast, HourlyForecastAdapter.HourlyViewHolder>(HourlyDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyViewHolder {
        val view = TextView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(16, 16, 16, 16)
        }
        return HourlyViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: HourlyViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }
    
    class HourlyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(forecast: HourlyForecast) {
            (itemView as TextView).text = "${forecast.time}\n${forecast.temperature}°\n${forecast.weatherDescription}"
        }
    }
}

class HourlyDiffCallback : DiffUtil.ItemCallback<HourlyForecast>() {
    override fun areItemsTheSame(oldItem: HourlyForecast, newItem: HourlyForecast): Boolean {
        return oldItem.time == newItem.time
    }
    
    override fun areContentsTheSame(oldItem: HourlyForecast, newItem: HourlyForecast): Boolean {
        return oldItem == newItem
    }
}

/**
 * 日预报适配器
 */
class DailyForecastAdapter : ListAdapter<DailyForecast, DailyForecastAdapter.DailyViewHolder>(DailyDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyViewHolder {
        val view = TextView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(16, 16, 16, 16)
        }
        return DailyViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: DailyViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }
    
    class DailyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(forecast: DailyForecast) {
            (itemView as TextView).text = "${forecast.dayOfWeek}\n${forecast.maxTemp}°/${forecast.minTemp}°\n${forecast.weatherDescription}"
        }
    }
}

class DailyDiffCallback : DiffUtil.ItemCallback<DailyForecast>() {
    override fun areItemsTheSame(oldItem: DailyForecast, newItem: DailyForecast): Boolean {
        return oldItem.date == newItem.date
    }
    
    override fun areContentsTheSame(oldItem: DailyForecast, newItem: DailyForecast): Boolean {
        return oldItem == newItem
    }
}

/**
 * 城市搜索结果适配器
 */
class CitySearchResultAdapter(
    private val onCityClick: (QWeatherLocation) -> Unit
) : ListAdapter<QWeatherLocation, CitySearchResultAdapter.CityViewHolder>(CitySearchDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_city_search_result, parent, false)
        return CityViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, onCityClick)
    }
    
    class CityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cityNameText: TextView = itemView.findViewById(R.id.cityNameText)
        private val regionText: TextView = itemView.findViewById(R.id.regionText)
        
        fun bind(city: QWeatherLocation, onCityClick: (QWeatherLocation) -> Unit) {
            cityNameText.text = city.name
            regionText.text = "${city.adm1}, ${city.country}"
            
            itemView.setOnClickListener {
                onCityClick(city)
            }
        }
    }
}

class CitySearchDiffCallback : DiffUtil.ItemCallback<QWeatherLocation>() {
    override fun areItemsTheSame(oldItem: QWeatherLocation, newItem: QWeatherLocation): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: QWeatherLocation, newItem: QWeatherLocation): Boolean {
        return oldItem == newItem
    }
}

/**
 * 热门城市适配器
 */
class PopularCityAdapter(
    private val onCityClick: (String) -> Unit
) : ListAdapter<String, PopularCityAdapter.PopularCityViewHolder>(PopularCityDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularCityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_popular_city, parent, false)
        return PopularCityViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: PopularCityViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, onCityClick)
    }
    
    class PopularCityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(cityName: String, onCityClick: (String) -> Unit) {
            (itemView as Chip).apply {
                text = cityName
                setOnClickListener {
                    onCityClick(cityName)
                }
            }
        }
    }
}

class PopularCityDiffCallback : DiffUtil.ItemCallback<String>() {
    override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
        return oldItem == newItem
    }

    override fun areContentsTheSame(oldItem: String, newItem: String): Boolean {
        return oldItem == newItem
    }
}

/**
 * 城市管理适配器
 */
class CityManagementAdapter(
    private val onCityClick: (QWeatherLocation) -> Unit,
    private val onDeleteClick: (QWeatherLocation) -> Unit
) : RecyclerView.Adapter<CityManagementAdapter.CityManagementViewHolder>() {
    
    private var cities = listOf<QWeatherLocation>()
    private var currentCityId: String? = null
    private var isUsingGPS = false
    
    fun updateCities(newCities: List<QWeatherLocation>, selectedCityId: String?, usingGPS: Boolean) {
        cities = newCities
        currentCityId = selectedCityId
        isUsingGPS = usingGPS
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityManagementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_city_management, parent, false)
        return CityManagementViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: CityManagementViewHolder, position: Int) {
        val city = cities[position]
        val isSelected = !isUsingGPS && city.id == currentCityId
        holder.bind(city, isSelected, onCityClick, onDeleteClick)
    }
    
    override fun getItemCount(): Int = cities.size
    
    class CityManagementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cityNameText: TextView = itemView.findViewById(R.id.cityNameText)
        private val regionText: TextView = itemView.findViewById(R.id.regionText)
        private val currentIndicator: View = itemView.findViewById(R.id.currentIndicator)
        private val deleteButton: View = itemView.findViewById(R.id.deleteButton)
        
        fun bind(
            city: QWeatherLocation, 
            isSelected: Boolean,
            onCityClick: (QWeatherLocation) -> Unit,
            onDeleteClick: (QWeatherLocation) -> Unit
        ) {
            cityNameText.text = city.name
            regionText.text = "${city.adm1}, ${city.country}"
            
            currentIndicator.visibility = if (isSelected) View.VISIBLE else View.GONE
            
            itemView.setOnClickListener {
                onCityClick(city)
            }
            
            deleteButton.setOnClickListener {
                onDeleteClick(city)
            }
        }
    }
}