package com.example.weatherapp.viewmodels

import android.annotation.SuppressLint
import android.content.Context
import android.text.BoringLayout
import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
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

    // L'utilisateur qui a un ID de -999 veut dire qu'il est déconnecté
    private val userID = 1

    private val _user = MutableStateFlow(User(-999, "", "", ""))
    val user = _user.asStateFlow()


    fun createUser(user: User) {
        viewModelScope.launch {
            userDao.addUser(user)
        }
        _user.update { currentUser ->
            currentUser.copy(id = user.id, prenom = user.prenom, nom = user.nom, profile_pic_path = user.profile_pic_path)
        }
    }

    suspend fun getAllUsers(): List<User> {
        return userDao.getAllUsers().first()
    }

    suspend fun getMaxID(): Int {
        var num = userDao.getLatestUserID().first()
        if (num == null) {
            num = 0
        }
        return num
    }

    fun setUser(user: User) {
        _user.update { currentUser ->
            currentUser.copy(
                id = user.id,
                nom = user.nom,
                prenom = user.prenom,
                profile_pic_path = user.profile_pic_path
            )
        }
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)

        _user.update { currentUser ->
            currentUser.copy(
                id = user.id,
                nom = user.nom,
                prenom = user.prenom,
                profile_pic_path = user.profile_pic_path
            )
        }
    }

    // Écris dans un fichier texte le ID du dernier utilisateur connecté / utilisé
    fun writeLastUserUsed(context: Context, user: User) {
        val file = File(context.filesDir, "lastUserUsed.txt")
        val fileWriter = FileWriter(file)
        fileWriter.write(user.id.toString())
        fileWriter.close()
    }

    // On va chercher le fichier qui contient le ID du dernier utilisateur connecté.
    // S'il existe, l'application le connecte. Fait en sorte que l'utilisateur est
    // automatiquement connecter quand l'application commence
    fun setLastUserUsed(context: Context) {
        val file = File(context.filesDir, "lastUserUsed.txt")
        if (!file.exists()) return
        viewModelScope.launch {
            val id = file.readText().toIntOrNull() ?: return@launch
            val user = userDao.getUser(id).first()
            if (user != null) {
                _user.update { currentUser ->
                    currentUser.copy(
                        id = user.id,
                        nom = user.nom,
                        prenom = user.prenom,
                        profile_pic_path = user.profile_pic_path
                    )
                }
            }
        }
    }

    suspend fun userHasAnAccount(): Boolean {
        val row: Int? = userDao.getNumberOfUserAccounts().first()
        return if (row == null) false
        else row > 0
    }

    fun userIsLoggedIn(): Boolean {
        return _user.value.id != -999
    }

    // L'utilisateur est déconnecté quand son ID est -999
    fun signOutUser(context: Context) {
        _user.update { currentUser ->
            currentUser.copy(
                id = -999,
                nom = "",
                prenom = "",
                profile_pic_path = ""
            )
        }
        writeLastUserUsed(context, User(id = -999, "", "", ""))
    }

    suspend fun deleteUser(user: User, context: Context) {
        userDao.deleteUser(user)
        _user.update { currentUser ->
            currentUser.copy(
                id = -999,
                nom = "",
                prenom = "",
                profile_pic_path = ""
            )
        }
        writeLastUserUsed(context, User(id = -999, "", "", ""))
    }



    fun getVillesFavoritesUser(userId: Int): Flow<List<WeatherFavorites>> {
        return weatherFavoritesDao.getAllFavoritesFromUser(userId)
    }

    public fun addFavorite(geocoding: GeocodingResults) {
        val row = WeatherFavorites(userID = user.value.id, geocoding = geocoding)
        viewModelScope.launch {
            weatherFavoritesDao.insertFavorite(row)
        }
    }

    public suspend fun removeFavorite(geocoding: GeocodingResults) {
        val favorites = weatherFavoritesDao.getAllFavoritesFromUser(user.value.id).first()
        val favorite = favorites.first { it.geocoding == geocoding }
        val row = WeatherFavorites(id = favorite.id, userID = user.value.id, geocoding = geocoding)

        viewModelScope.launch {
            weatherFavoritesDao.deleteFavorite(row)
        }
    }

    public suspend fun isFavorited(geocoding: GeocodingResults): Boolean {
        val favorites = weatherFavoritesDao.getAllFavoritesFromUser(user.value.id).first()

        return favorites.any { favorite ->
            favorite.geocoding == geocoding
        }

    }
}