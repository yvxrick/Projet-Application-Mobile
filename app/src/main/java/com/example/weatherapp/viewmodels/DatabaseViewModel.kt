package com.example.weatherapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.GeocodingResults
import com.example.weatherapp.data.UserDao
import com.example.weatherapp.data.WeatherFavoritesDao
import com.example.weatherapp.models.User
import com.example.weatherapp.models.WeatherFavorites
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DatabaseViewModel(
    private val userDao: UserDao,
    private val weatherFavoritesDao: WeatherFavoritesDao
) : ViewModel() {

    private val userID = 1

    public fun createUser(user: User) {
        viewModelScope.launch {
            userDao.addUser(user)
        }
    }


    fun getVillesFavoritesUser(userId: Int): Flow<List<WeatherFavorites>> {
        return weatherFavoritesDao.getAllFavoritesFromUser(userId)
    }

    public fun addFavorite(geocoding: GeocodingResults) {
        val row = WeatherFavorites(userID = userID, geocoding = geocoding)
        viewModelScope.launch {
            weatherFavoritesDao.insertFavorite(row)
        }
    }

    public suspend fun removeFavorite(geocoding: GeocodingResults) {
        val favorites = weatherFavoritesDao.getAllFavoritesFromUser(userID).first()
        val favorite = favorites.first { it.geocoding == geocoding }
        val row = WeatherFavorites(id = favorite.id, userID = userID, geocoding = geocoding)

        viewModelScope.launch {
            weatherFavoritesDao.deleteFavorite(row)
        }
    }

    public suspend fun isFavorited(geocoding: GeocodingResults): Boolean {
        val favorites = weatherFavoritesDao.getAllFavoritesFromUser(userID).first()

        return favorites.any { favorite ->
            favorite.geocoding == geocoding
        }

    }
}