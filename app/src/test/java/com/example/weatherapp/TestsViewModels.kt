package com.example.weatherapp

import com.example.weatherapp.data.WeatherEmojisDescription
import com.example.weatherapp.viewmodels.GeocodingAppViewModel
import com.example.weatherapp.viewmodels.WeatherAppViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Test

import org.junit.Assert.*
import org.junit.Rule

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class TestsViewModels {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    private val viewModel = WeatherAppViewModel()
    private val geoViewModel = GeocodingAppViewModel()

    @Test
    fun WeatherAppViewModel_ChangementEmoji_EmojieRetournerParChaleur() {
        runTest {
            assertEquals(WeatherEmojisDescription.GEL,viewModel.getTemperatureEmojiDescription(-15.0))
            assertEquals(WeatherEmojisDescription.FROID,viewModel.getTemperatureEmojiDescription(-5.0))
            assertEquals(WeatherEmojisDescription.NORMAL,viewModel.getTemperatureEmojiDescription(5.0))
            assertEquals(WeatherEmojisDescription.PARTIELLEMENT_NUAGEUX,viewModel.getTemperatureEmojiDescription(15.0))
            assertEquals(WeatherEmojisDescription.CHAUD,viewModel.getTemperatureEmojiDescription(25.0))
        }
    }

    @Test
    fun GeocodingAppViewModel_ChangementRecherche_UpdatedStrRechercheEtGeocodingResults() {
        runTest {
            var currentGeoUiState = geoViewModel.uiState.value
            assertEquals("", currentGeoUiState.strRechercher)

            geoViewModel.rechercher("Montreal")

            currentGeoUiState = geoViewModel.uiState.value
            assertEquals("Montreal", currentGeoUiState.strRechercher)
            assertNotEquals(null, geoViewModel.items)
        }
    }



}