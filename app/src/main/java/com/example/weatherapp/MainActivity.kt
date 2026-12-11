package com.example.weatherapp

import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import com.example.weatherapp.composables.Navigation
import com.example.weatherapp.composables.WeatherMainScreen
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.data.AppViewModelFactory
import com.example.weatherapp.data.DatabaseProvider
import com.example.weatherapp.ui.theme.WeatherAppTheme
import com.example.weatherapp.viewmodels.DatabaseViewModel
import java.time.LocalTime
import java.time.ZoneId

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = DatabaseProvider.getDatabase(this)

        val userDao = database.userDAO()
        val weatherFavoritesDao = database.weatherFavoritesDAO()
        val factory = AppViewModelFactory(userDao, weatherFavoritesDao)


        val databaseViewModel = ViewModelProvider(
            this,
            factory
        )[DatabaseViewModel::class.java]

        var theme: AppTheme
        val hour = LocalTime.now(ZoneId.of("America/Montreal")).hour
        when (hour) {
            in 6..14 -> {theme = AppTheme.DAY}
            in 15..17 -> {theme = AppTheme.AFTERNOON}
            else -> {theme = AppTheme.NIGHT}
        }
        theme = AppTheme.NIGHT
        setContent {
            val windowsSize = calculateWindowSizeClass(this)
            val context = LocalContext.current
            databaseViewModel.setLastUserUsed(context)

            WeatherAppTheme(colorScheme = theme) {
                Navigation(theme, databaseViewModel = databaseViewModel, windowSize = windowsSize)
            }
        }
    }
}


