package com.example.weatherapp.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.GeocodingResults
import com.example.weatherapp.data.UserDao
import com.example.weatherapp.data.WeatherFavoritesDao
import com.example.weatherapp.models.User
import com.example.weatherapp.models.WeatherFavorites
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileWriter
import java.time.LocalTime
import java.util.UUID

class DatabaseViewModel(
    private val userDao: UserDao,
    private val weatherFavoritesDao: WeatherFavoritesDao
) : ViewModel() {

    // L'utilisateur qui a un ID de -999 veut dire qu'il est déconnecté
    private val userID = 1

    private val _user = MutableStateFlow(User(-999, "", "", ""))
    val user = _user.asStateFlow()

    private val _userLoaded = MutableStateFlow(false)
    val userLoaded = _userLoaded.asStateFlow()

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
                profile_pic_path = user.profile_pic_path,
                last_location = user.last_location
            )
        }
    }

    // Insère la photo de profil d'un utilisateur.
    // Si le dossier n'existe pas, il est créer
    // On crée le fichier .png et on prends les bytes de la URI et on les mets dans le fichier

    suspend fun updateUserProfileImg(context: Context, uri: Uri?) {
        val imgDir = File(context.filesDir, "saved_images").apply { mkdirs() }
        val imgFile = File(imgDir, "${_user.value.id}.png")

        // Écris les bytes dans le fichier
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use {inputStream ->
                imgFile.outputStream().use {outputStream ->
                    inputStream.copyTo(outputStream)
                }
                imgFile
        }

        }

        _user.update { currentUser ->
            currentUser.copy(
                profile_pic_path = imgFile.absolutePath
            )
        }
        userDao.updateUser(user.value)
    }


    // Mets a jour la dernière localisation de l'utilisateur.
    suspend fun updateUserLastLocation(user: User) {
        _user.update { currentUser ->
            currentUser.copy(
                last_location = user.last_location
            )
        }
        userDao.updateUserLastLocation(user)
    }

    suspend fun setUserLastLocation(weatherAppViewModel: WeatherAppViewModel) {
        userDao.getNumberOfUserAccounts().first()?.let { it ->
            if (it > 0)
                userLoaded.first { it } // Attend que l'utilisateur soit charger avant de continuer, comme un await en js
                                        // Attend que userLoaded devient true pour continuer
        }
        weatherAppViewModel.getWeather(
            _user.value.last_location?.latitude ?: 45.50884,
            _user.value.last_location?.longitude ?: -73.58781,
            _user.value.last_location?.name ?: "Montréal"
        )
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)

        _user.update { currentUser ->
            currentUser.copy(
                id = user.id,
                nom = user.nom,
                prenom = user.prenom,
                profile_pic_path = user.profile_pic_path,
                last_location = user.last_location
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
        if (!file.exists()) {return}
        viewModelScope.launch {
            val id = file.readText().toIntOrNull() ?: return@launch
            val user = userDao.getUser(id).first()
            if (user != null) {
                _user.update { currentUser ->
                    currentUser.copy(
                        id = user.id,
                        nom = user.nom,
                        prenom = user.prenom,
                        profile_pic_path = user.profile_pic_path,
                        last_location = user.last_location
                    )
                }
                _userLoaded.value = true
            }
            _userLoaded.value = true;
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