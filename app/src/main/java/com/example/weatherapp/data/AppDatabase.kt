package com.example.weatherapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.weatherapp.models.WeatherFavorites
import com.example.weatherapp.models.User

@Database(
    entities = [User::class, WeatherFavorites::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDAO(): UserDao
    abstract fun weatherFavoritesDAO(): WeatherFavoritesDao
}