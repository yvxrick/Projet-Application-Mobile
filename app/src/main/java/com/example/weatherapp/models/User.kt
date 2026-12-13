package com.example.weatherapp.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.weatherapp.api.GeocodingResults

@Entity(tableName = "User")
data class User (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val prenom: String,
    val nom: String,
    val profile_pic_path: String,
    val last_location: GeocodingResults? = null
)