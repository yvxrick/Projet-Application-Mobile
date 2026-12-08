package com.example.weatherapp.viewmodels

import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.UserDao
import com.example.weatherapp.data.WeatherFavoritesDao
import com.example.weatherapp.models.User
import com.example.weatherapp.models.WeatherFavorites
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch

class DatabaseViewModel(
    private val userDao: UserDao,
    private val weatherFavoritesDao: WeatherFavoritesDao
) : ViewModel() {

    public fun createUser(user: User) {
        viewModelScope.launch {
            userDao.addUser(user)
        }
    }

    fun getVillesFavoritesUser(userId: Int): Flow<List<WeatherFavorites>> {
        return weatherFavoritesDao.getAllFavoritesFromUser(userId)
    }
}