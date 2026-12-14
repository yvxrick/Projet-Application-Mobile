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
import java.time.LocalTime
import kotlin.collections.emptyList
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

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

    @OptIn(ExperimentalTime::class)
    suspend fun getWeather(latitude: Double = 45.50884, longitude: Double = -73.58781, location: String = "Montréal") {
        var time = Clock.System.now().toEpochMilliseconds()
        Log.d("weatherAPI", "Retrieving weather details for ${location}...")
        _location.value = location
        _items.value =  OpenMetoObject.api.getWeather(latitude, longitude)
        _loading.value = false
        time = Clock.System.now().toEpochMilliseconds() - time
        Log.d("weatherAPI", "Time taken: $time milliseconds")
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
            temp <= 10 -> WeatherEmojisDescription.NORMAL
            temp <= 20 -> WeatherEmojisDescription.PARTIELLEMENT_NUAGEUX
            temp <= 30 -> WeatherEmojisDescription.CHAUD
            else -> WeatherEmojisDescription.ENSOLEILLE
        }
    }

}