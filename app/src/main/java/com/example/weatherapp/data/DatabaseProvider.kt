package com.example.weatherapp.data

import androidx.room.Room
import com.example.weatherapp.MainActivity

object DatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: MainActivity): AppDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "items_database"
            ).build()

            INSTANCE = instance
            instance
        }
    }
}