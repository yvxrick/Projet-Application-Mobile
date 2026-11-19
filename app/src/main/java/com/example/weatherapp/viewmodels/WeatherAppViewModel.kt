package com.example.weatherapp.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.MeteoResponse
import com.example.weatherapp.api.OpenMetoObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class WeatherAppViewModel : ViewModel() {
    var items: MutableStateFlow<MeteoResponse?> = MutableStateFlow<MeteoResponse?>(null)
    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()

    suspend fun get(): MeteoResponse {
        val resp = OpenMetoObject.api.getWeather(45.50884, -73.58781)
        return resp
    }

    init {
        viewModelScope.launch {
            items.value = get()
            _loading.value = false
        }
    }
}