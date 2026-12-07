package com.example.weatherapp.data

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.weatherapp.viewmodels.DatabaseViewModel

class AppViewModelFactory(
    private val userDAO: UserDao,
    private val weatherFavoritesDAO: WeatherFavoritesDao,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(DatabaseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DatabaseViewModel(
                userDAO,
                weatherFavoritesDAO,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}