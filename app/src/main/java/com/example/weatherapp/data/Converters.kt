package com.example.weatherapp.data

import androidx.room.TypeConverter
import com.example.weatherapp.api.GeocodingResults
import com.google.gson.Gson

class Converters {

    @TypeConverter
    fun fromGeocodingResults(value: GeocodingResults): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toGeocodingResults(value: String): GeocodingResults {
        return Gson().fromJson(value, GeocodingResults::class.java)
    }
}