package com.example.weatherapp.screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.R
import com.example.weatherapp.api.GeocodingResponse
import com.example.weatherapp.api.GeocodingResults
import com.example.weatherapp.composables.Screen
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.models.User
import com.example.weatherapp.viewmodels.DatabaseViewModel
import com.example.weatherapp.viewmodels.GeocodingAppViewModel
import com.example.weatherapp.viewmodels.WeatherAppViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun SearchScreen(
    viewModel: WeatherAppViewModel,
    geocodingAppViewModel: GeocodingAppViewModel = viewModel(),
    navController: NavController,
    databaseViewModel: DatabaseViewModel,
    windowSize: WindowSizeClass,
    theme: AppTheme
) {
    val onClick = {
        navController.navigate(Screen.MAIN_MENU.name)
    }

    val geocodingUiState by geocodingAppViewModel.items.collectAsState()

    val backgroundImage = when (theme) {
        AppTheme.DAY -> {
            R.drawable.background_image_day
        }

        AppTheme.AFTERNOON -> {
            R.drawable.background_image_afternoon
        }

        else -> {
            R.drawable.background_image_night
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(backgroundImage),
                contentScale = ContentScale.Crop
            ),

        containerColor = Color.Black.copy(alpha = 0.4f),

        topBar = {
            TopSearchBar(geocodingAppViewModel, onClick)
        }

    ) { innerPadding ->

        LazyColumnGeocoding(
            viewModel,
            geocodingUiState,
            onClick,
            windowSize,
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color.Transparent),
            databaseViewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopSearchBar(
    geocodingAppViewModel: GeocodingAppViewModel,
    onExitClick: () -> Unit
) {
    val coroutine = rememberCoroutineScope()
    val geocodingUiState =
        geocodingAppViewModel.uiState.collectAsState().value

    val controllerKeyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current

    Column(Modifier.padding(top = 30.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Back button
            IconButton(
                onClick = onExitClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Search bar
            SearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = geocodingUiState.strRechercher,
                        onQueryChange = { nouvelleRecherche ->
                            coroutine.launch {
                                geocodingAppViewModel.rechercher(
                                    nouvelleRecherche, 4
                                )
                            }
                        },
                        onSearch = { recherche ->
                            coroutine.launch {
                                geocodingAppViewModel.rechercher(recherche, 4)
                                controllerKeyboard?.hide()
                                focus.clearFocus()
                            }
                        },
                        expanded = false,
                        onExpandedChange = {},
                        placeholder = {
                            Text("Entrez une ville")
                        }
                    )
                },
                expanded = false,
                onExpandedChange = {},
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = SearchBarDefaults.colors(),
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
                windowInsets = WindowInsets(0, 0, 0, 0),
                content = {}
            )
        }
    }
}

@Composable
fun LazyColumnGeocoding(
    viewModel: WeatherAppViewModel,
    geocodingUiState: GeocodingResponse?,
    onClick: () -> Unit,
    windowSize: WindowSizeClass,
    modifier: Modifier,
    databaseViewModel: DatabaseViewModel
) {

    LazyVerticalGrid(
        columns = if (windowSize.widthSizeClass > WindowWidthSizeClass.Medium) GridCells.Fixed(2) else GridCells.Fixed(1)
        ,
        modifier = modifier
            .fillMaxSize()
            .padding(5.dp)

    ) {
        items(geocodingUiState?.results ?: listOf()) { ville ->
            CardVilles(
                viewModel,
                onClick,
                ville,
                onFavoriteClick = { databaseViewModel.addFavorite(ville) },
                databaseViewModel = databaseViewModel
            )
        }
    }
}

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun CardVilles(
    viewModel: WeatherAppViewModel,
    onClick: () -> Unit,
    ville: GeocodingResults,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    databaseViewModel: DatabaseViewModel
) {
    val user by databaseViewModel.user.collectAsStateWithLifecycle()
    var isFavorited by remember { mutableStateOf(false) }
    var isLoading = true
    val coroutine = rememberCoroutineScope()

    coroutine.launch {
        isLoading = true
        isFavorited = databaseViewModel.isFavorited(ville)
        isLoading = false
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
            containerColor = MaterialTheme.colorScheme.surface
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
                    text = "View weather forecast",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
            // Favorite button
            IconButton(
                enabled = user.id != -999, // Bouton actif seulement si l'utilisateur a un profil
                onClick = {
                    if (!isFavorited) {
                        onFavoriteClick();
                    } else {
                        coroutine.launch {
                            databaseViewModel.removeFavorite(ville)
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

