package com.example.weatherapp.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoAPIService {
    @GET("forecast")
    suspend fun getWeather(@Query("latitude") latitude: Double, @Query("longitude") longitude: Double, @Query("daily") daily: String = OpenMetoObject.daily, @Query("current") current: String = OpenMetoObject.current, @Query("timezone") timezone: String = "America/New_York"): MeteoResponse

}

data class MeteoResponse (
    val current: MeteoCurrentItem? = null,
    val daily: MeteoDailyItem? = null
)

data class MeteoCurrentItem(
    val time: String,
    val temperature_2m: Double,
    val precipitation: Double,
    val rain: Double,
    val wind_speed_10m: Double,
    val wind_direction_10m: Double,
    val is_day: Int,
    val apparent_temperature: Double,
    val relative_humidity_2m: Double
)

data class MeteoDailyItem(
    val time: List<String>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    val uv_index_max: List<Double>,
    val sunrise: List<String>,
    val sunset: List<String>,
    val moonrise: List<String>,
    val precipitation_probability_max: List<Double>
)


object OpenMetoObject {
    val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    // Informations qu'on souhaite que l'api nous retorune
    val daily = "temperature_2m_max,temperature_2m_min,uv_index_max,sunrise,sunset,moonrise,precipitation_probability_max"

    val current = "temperature_2m,precipitation,rain,wind_speed_10m,wind_direction_10m,is_day,apparent_temperature,relative_humidity_2m"
    val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/v1/")
        .client(
            OkHttpClient.Builder()
                .addInterceptor(logging)
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val api = retrofit.create(OpenMeteoAPIService::class.java)
}