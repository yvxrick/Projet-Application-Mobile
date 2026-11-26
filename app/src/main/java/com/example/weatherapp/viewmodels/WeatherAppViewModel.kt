package com.example.weatherapp.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.MeteoResponse
import com.example.weatherapp.api.OpenMetoObject
import com.example.weatherapp.data.WeatherEmojisDescription
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class WeatherAppViewModel : ViewModel() {
    var items: MutableStateFlow<MeteoResponse> = MutableStateFlow<MeteoResponse>(MeteoResponse())
    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()

    suspend fun getWeather(): MeteoResponse {
        Log.d("myTag", OpenMetoObject.api.getWeather(45.50884, -73.58781).toString())
        return OpenMetoObject.api.getWeather(45.50884, -73.58781)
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
            items.value = getWeather()
            _loading.value = false
        }
    }
}