package com.example.weatherapp

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import com.example.weatherapp.composables.Navigation
import com.example.weatherapp.composables.WeatherMainScreen
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.ui.theme.WeatherAppTheme
import java.time.LocalTime
import java.time.ZoneId

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val theme: AppTheme
            val hour = LocalTime.now(ZoneId.of("America/Montreal")).hour
            when (hour) {
                in 6..14 -> {theme = AppTheme.DAY}
                in 15..17 -> {theme = AppTheme.AFTERNOON}
                else -> {theme = AppTheme.NIGHT}
            }
            WeatherAppTheme(colorScheme = AppTheme.NIGHT) {
                Navigation(AppTheme.NIGHT)
            }
        }
    }
}


