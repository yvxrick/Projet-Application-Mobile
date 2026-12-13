package com.example.weatherapp.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import kotlin.collections.listOf
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.weatherapp.api.GeocodingResults
import com.example.weatherapp.composables.Screen
import com.example.weatherapp.composables.WeatherMainMenuTopBar
import com.example.weatherapp.models.User
import com.example.weatherapp.models.WeatherFavorites
import com.example.weatherapp.viewmodels.DatabaseViewModel
import com.example.weatherapp.viewmodels.WeatherAppViewModel
import kotlinx.coroutines.launch

@Composable
fun FavorisScreen(
    viewModel: WeatherAppViewModel,
    databaseViewModel: DatabaseViewModel?,
    navController: NavController,
    windowSize: WindowSizeClass
) {
    val user by databaseViewModel!!.user.collectAsStateWithLifecycle()
    val onClick = { navController.navigate(Screen.MAIN_MENU.name) }
    val favoris = databaseViewModel.getVillesFavoritesUser(user.id).collectAsStateWithLifecycle(initialValue = emptyList())
    Scaffold(
        topBar = {
            WeatherMainMenuTopBar(
                { navController.navigate(Screen.SEARCH.name) },
                { navController.navigate(Screen.FAVORIS.name) },
                renderBackButton = true,
                { navController.popBackStack() },
                {
                    navController.navigate(
                        Screen.PROFILE.name
                    )
                },
                databaseViewModel)
        }
    ) { innerPadding ->
        LazyGridFavoris(
            viewModel,
            villesFavorites = favoris.value,
            databaseViewModel,
            onClick,
            windowSize,
            Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun LazyGridFavoris(
    viewModel: WeatherAppViewModel,
    villesFavorites: List<WeatherFavorites>?,
    databaseViewModel: DatabaseViewModel,
    onClick: () -> Unit,
    windowSize: WindowSizeClass,
    modifier: Modifier
) {
    LazyVerticalGrid(
        columns = if (windowSize.widthSizeClass > WindowWidthSizeClass.Medium && villesFavorites?.count() != 0) GridCells.Fixed(
            2
        ) else GridCells.Fixed(1),
        modifier = modifier
            .fillMaxSize()
            .padding(5.dp)

    ) {
        if (villesFavorites?.count() == 0) {
            item {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {


                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "Vous n'avez aucune villes favorites.",
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Veuillez en ajouter dans l'écran de recherche.",
                        fontSize = 10.sp
                    )
                }
            }
        } else {
            items(villesFavorites ?: listOf()) { ville ->
                CardVilleFavorite(viewModel, onClick, ville.geocoding, databaseViewModel)
            }
        }

    }
}

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun CardVilleFavorite(
    viewModel: WeatherAppViewModel,
    onClick: () -> Unit,
    ville: GeocodingResults,
    databaseViewModel: DatabaseViewModel,
    onFavoriteClick: () -> Unit = {}
) {
    val coroutine = rememberCoroutineScope()
    var isFavorited by remember { mutableStateOf(false) }
    val user by databaseViewModel.user.collectAsStateWithLifecycle()

    coroutine.launch {
        isFavorited =
            databaseViewModel?.isFavorited(ville) != null && databaseViewModel?.isFavorited(ville) == true
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .clickable {
                coroutine.launch {
                    viewModel.getWeather(
                        ville.latitude,
                        ville.longitude,
                        ville.name
                    )
                    val userUpdated = User(user.id, user.prenom, user.nom, user.profile_pic_path,GeocodingResults(ville.name, ville.latitude, ville.longitude, ville.country_code, ville.timezone, ville.admin1))
                    databaseViewModel.updateUserLastLocation(userUpdated)
                    onClick()
                }
            },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            // City information
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = ville.name,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = listOfNotNull(
                            ville.admin1?.takeIf { it.isNotBlank() },
                            ville.country_code?.takeIf { it.isNotBlank() }
                        ).joinToString(", "),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Voir les prévisions météo",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            // Favorite button
            IconButton(
                onClick = {
                    if (!isFavorited) {
                        onFavoriteClick();
                    } else {
                        coroutine.launch {
                            databaseViewModel?.removeFavorite(ville)
                        }
                    }
                    isFavorited = !isFavorited
                },
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = if (isFavorited)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = if (isFavorited)
                        Icons.Default.Star
                    else
                        Icons.Default.StarBorder,
                    contentDescription = if (isFavorited)
                        "Remove from favorites"
                    else
                        "Add to favorites",
                    tint = if (isFavorited)
                        Color(0xFFFFB300)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}