package com.example.weatherapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.weatherapp.api.GeocodingResults
import com.example.weatherapp.models.User
import com.example.weatherapp.models.WeatherFavorites
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user WHERE id = :id")
    fun getUser(id: Int): Flow<User?>

    @Query("SELECT COUNT(*) FROM user")
    fun getNumberOfUserAccounts(): Flow<Int?>

    @Query("SELECT MAX(id) FROM user")
    fun getLatestUserID(): Flow<Int?>

    @Query("SELECT * FROM user")
    fun getAllUsers(): Flow<List<User>>
    @Insert
    suspend fun addUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)


    @Query("SELECT last_location FROM user WHERE id = :id")
    fun getUserLastLocation(id: Int): Flow<GeocodingResults?>

    @Insert
    suspend fun insertUserLastLocation(user: User)

    @Update
    suspend fun updateUserLastLocation(user: User)


}

@Dao
interface WeatherFavoritesDao {
    @Query("SELECT * FROM WeatherFavorites WHERE userID = :userID")
    fun getAllFavoritesFromUser(userID: Int): Flow<List<WeatherFavorites>>

    @Insert
    suspend fun insertFavorite(geocoding: WeatherFavorites)

    @Delete
    suspend fun deleteFavorite(geocoding: WeatherFavorites)
}

