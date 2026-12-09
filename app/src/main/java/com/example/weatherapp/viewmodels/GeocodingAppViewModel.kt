package com.example.weatherapp.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.GeocodingObject
import com.example.weatherapp.api.GeocodingResponse
import com.example.weatherapp.api.MeteoResponse
import com.example.weatherapp.api.OpenMetoObject
import com.example.weatherapp.data.GeocodingUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GeocodingAppViewModel : ViewModel() {
    val items: MutableStateFlow<GeocodingResponse?> = MutableStateFlow<GeocodingResponse?>(null)
    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()

    private val _uiState = MutableStateFlow(GeocodingUiState())
    val uiState: StateFlow<GeocodingUiState> = _uiState.asStateFlow()

    suspend fun rechercher(villeRechercher: String, nbRecherches: Int = 3) {
        _loading.value = true
        _uiState.update { stateActuel ->
            stateActuel.copy(
                strRechercher = villeRechercher
            )
        }

        items.update {
            get(uiState.value.strRechercher, nbRecherches)
        }
        _loading.value = false
    }


    fun isEtendu(etendu: Boolean) {
        _uiState.update { stateActuel ->
            stateActuel.copy(
                etendu = etendu
            )
        }
    }

    suspend fun get(name: String, nbRecherches: Int): GeocodingResponse {
        val resp = GeocodingObject.api.getGeoPosFromName(name, nbRecherches)
        return resp
    }
}