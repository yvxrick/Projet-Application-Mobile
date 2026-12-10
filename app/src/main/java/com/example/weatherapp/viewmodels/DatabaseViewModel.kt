package com.example.weatherapp.viewmodels

import android.content.Context
import android.text.BoringLayout
import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.GeocodingResults
import com.example.weatherapp.data.UserDao
import com.example.weatherapp.data.WeatherFavoritesDao
import com.example.weatherapp.models.User
import com.example.weatherapp.models.WeatherFavorites
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter

class DatabaseViewModel(
    private val userDao: UserDao,
    private val weatherFavoritesDao: WeatherFavoritesDao
) : ViewModel() {

    private val userID = 1

    private val _user = MutableStateFlow(User(1, "Yverick", "Riratse", ""))
    val user = _user.asStateFlow()

    val latestUserID = userDao.getLatestUserID().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0
    )

    fun createUser(user: User) {
        viewModelScope.launch {
            userDao.addUser(user)
        }
        _user.update { currentUser ->
            currentUser.copy(id = user.id, prenom = user.prenom, nom = user.nom, profile_pic_path = user.profile_pic_path)
        }
    }

    suspend fun getMaxID(): Int {
        var num = userDao.getLatestUserID().first()
        if (num == null) {
            num = 0
        }
        return num
    }

    fun writeLastUserUsed(context: Context, user: User) {
        val file = File(context.filesDir, "lastUserUsed.txt")
        val fileWriter = FileWriter(file)
        fileWriter.write(user.id.toString())
        fileWriter.close()
        Log.d("myTag", user.id.toString())
    }

    fun setLastUserUsed(context: Context) {
        val file = File(context.filesDir, "lastUserUsed.txt")
        Log.d("myTag", file.readText())
    }

    suspend fun userHasAnAccount(): Boolean {
        val row: Int? = userDao.getNumberOfUserAccounts().first()
        return if (row == null) false
        else row > 0
    }



    fun getVillesFavoritesUser(userId: Int): Flow<List<WeatherFavorites>> {
        return weatherFavoritesDao.getAllFavoritesFromUser(userId)
    }

    public fun addFavorite(geocoding: GeocodingResults) {
        val row = WeatherFavorites(userID = userID, geocoding = geocoding)
        viewModelScope.launch {
            weatherFavoritesDao.insertFavorite(row)
        }
    }

    public suspend fun removeFavorite(geocoding: GeocodingResults) {
        val favorites = weatherFavoritesDao.getAllFavoritesFromUser(userID).first()
        val favorite = favorites.first { it.geocoding == geocoding }
        val row = WeatherFavorites(id = favorite.id, userID = userID, geocoding = geocoding)

        viewModelScope.launch {
            weatherFavoritesDao.deleteFavorite(row)
        }
    }

    public suspend fun isFavorited(geocoding: GeocodingResults): Boolean {
        val favorites = weatherFavoritesDao.getAllFavoritesFromUser(userID).first()

        return favorites.any { favorite ->
            favorite.geocoding == geocoding
        }

    }
}