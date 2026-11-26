package com.example.weatherapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.GeocodingObject
import com.example.weatherapp.api.GeocodingResponse
import com.example.weatherapp.api.MeteoResponse
import com.example.weatherapp.api.OpenMetoObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GeocodingAppViewModel : ViewModel() {
    var items: MutableStateFlow<GeocodingResponse?> = MutableStateFlow<GeocodingResponse?>(null)
    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()

    suspend fun get(name: String): GeocodingResponse {
        val resp = GeocodingObject.api.getGeoPosFromName(name, 3)
        return resp
    }
}