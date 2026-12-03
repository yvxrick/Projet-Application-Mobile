package com.example.weatherapp.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.MeteoDailyItem
import com.example.weatherapp.api.MeteoResponse
import com.example.weatherapp.api.OpenMetoObject
import com.example.weatherapp.data.WeatherEmojisDescription
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class WeatherAppViewModel : ViewModel() {
    private val _location = MutableStateFlow("")
    val location = _location.asStateFlow()
    private val _items: MutableStateFlow<MeteoResponse> = MutableStateFlow<MeteoResponse>(MeteoResponse())
    val items = _items.asStateFlow()
    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()
    private val _weatherDayList: MutableStateFlow<MeteoDailyItem> = MutableStateFlow(MeteoDailyItem(
        time = emptyList(),
        temperature_2m_max = emptyList(),
        temperature_2m_min = emptyList(),
        uv_index_max = emptyList(),
        sunrise = emptyList(),
        sunset = emptyList(),
        moonrise = emptyList(),
        precipitation_probability_max = emptyList()
    ))
    val weatherDayList = _weatherDayList.asStateFlow()
    private val _weatherDayDate = MutableStateFlow("")
    val weatherDayDate = _weatherDayDate.asStateFlow()
    private val _weatherDayIndex = MutableStateFlow(0)
    val weatherDayIndex = _weatherDayIndex.asStateFlow()

    suspend fun getWeather(latitude: Double = 45.50884, longitude: Double = -73.58781, location: String = "Montréal"): MeteoResponse {
        _location.value = location
        return OpenMetoObject.api.getWeather(latitude, longitude)
    }

    fun setWeatherDayListAndDate(weather: MeteoDailyItem, date: String, index: Int) {
        _weatherDayList.value = weather
        _weatherDayDate.value = date
        _weatherDayIndex.value = index
    }
    fun getTemperatureEmojiDescription(temp: Double): WeatherEmojisDescription {
        return when {
            temp <= -10 -> WeatherEmojisDescription.GEL
            temp <= 0 -> WeatherEmojisDescription.FROID
            temp <= 10 -> WeatherEmojisDescription.FROID
            temp <= 20 -> WeatherEmojisDescription.PARTIELLEMENT_NUAGEUX
            temp <= 30 -> WeatherEmojisDescription.CHAUD
            else -> WeatherEmojisDescription.ENSOLEILLE
        }
    }

    init {
        viewModelScope.launch {
            _items.value = getWeather()
            _loading.value = false
        }
    }
}