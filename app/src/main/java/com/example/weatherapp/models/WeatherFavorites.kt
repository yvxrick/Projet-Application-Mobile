package com.example.weatherapp.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.weatherapp.api.GeocodingResults

@Entity(tableName = "WeatherFavorites")
data class WeatherFavorites (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userID: Int,
    val geocoding: GeocodingResults
)