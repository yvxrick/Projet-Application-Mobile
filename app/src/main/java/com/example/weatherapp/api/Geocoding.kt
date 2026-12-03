package com.example.weatherapp.api


import com.google.gson.Gson
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingAPISerivce {
    @GET("search")
    suspend fun getGeoPosFromName(@Query("name") name: String, @Query("count") count: Int, @Query("language") language: String = "fr", @Query("format") format: String = "json"): GeocodingResponse
}


data class GeocodingResponse(
    val results: List<GeocodingResults>
)

data class GeocodingResults (
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country_code: String,
    val timezone: String,
    val admin1: String
)

object GeocodingObject {
    val retrofit = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/v1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api = retrofit.create(GeocodingAPISerivce::class.java)
}