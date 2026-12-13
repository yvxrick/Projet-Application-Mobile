package com.example.weatherapp.composables

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.R
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.models.User
import com.example.weatherapp.screens.FavorisScreen
import com.example.weatherapp.screens.SearchScreen
import com.example.weatherapp.viewmodels.DatabaseViewModel
import com.example.weatherapp.viewmodels.WeatherAppViewModel
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.launch


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Navigation(
    theme: AppTheme,
    viewModel: WeatherAppViewModel = viewModel(),
    databaseViewModel: DatabaseViewModel,
    navController: NavHostController = rememberNavController(),
    windowSize: WindowSizeClass
) {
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

    val animationDuration = 400
    val fadeDuration = 250

    val animationEasing = FastOutSlowInEasing

    val notificationHostState = remember { SnackbarHostState() }
    val coroutine = rememberCoroutineScope()

    val showNotification: (String) -> Unit = { message ->
        coroutine.launch {
            notificationHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
                withDismissAction = false
            )
        }
    }


    Box(Modifier.fillMaxSize()) {
        NavHost(
            startDestination = Screen.MAIN_MENU.name,
            navController = navController,
            modifier = Modifier
                .fillMaxSize()
                .paint(
                    painter = painterResource(backgroundImage),
                    contentScale = ContentScale.Crop
                )
                .background(Color.Black.copy(alpha = 0.4f))
        ) {
            composable(
                route = Screen.MAIN_MENU.name,
                enterTransition = {
                    fadeIn(
                        animationSpec = tween(
                            durationMillis = fadeDuration
                        )
                    ) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    )
                },

                exitTransition = {
                    fadeOut(
                        animationSpec = tween(
                            durationMillis = fadeDuration
                        )
                    ) + scaleOut(
                        targetScale = 0.98f,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    )
                },

                popEnterTransition = {
                    fadeIn(
                        animationSpec = tween(fadeDuration)
                    ) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    )
                },

                popExitTransition = {
                    fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                }

            ) {
                var loaded by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    databaseViewModel.setUserLastLocation(viewModel)
                    loaded = true
                }

                if (loaded) {
                    WeatherMainScreen(
                        theme,
                        navController = navController,
                        viewModel = viewModel,
                        windowSize = windowSize,
                        databaseViewModel = databaseViewModel
                    )
                } else {
                    WeatherSkeletonScreen(theme, windowSize)
                }
            }

            composable(
                route = Screen.WEATHER_DAY.name,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeIn(
                        animationSpec = tween(fadeDuration)
                    )
                },

                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                },

                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeIn(
                        animationSpec = tween(fadeDuration)
                    )
                },

                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                }

            ) {

                WeatherForDay(
                    theme,
                    viewModel = viewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.SEARCH.name,

                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                },

                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeIn(
                        animationSpec = tween(fadeDuration)
                    )
                },

                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                }

            ) {

                SearchScreen(
                    viewModel,
                    navController = navController,
                    databaseViewModel = databaseViewModel,
                    windowSize = windowSize,
                    theme = theme
                )
            }

            composable(
                route = Screen.FAVORIS.name,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeIn(
                        animationSpec = tween(fadeDuration)
                    )
                },

                exitTransition = {
                    fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                },

                popEnterTransition = {
                    fadeIn(
                        animationSpec = tween(fadeDuration)
                    ) + slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    )
                },

                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                }

            ) {

                FavorisScreen(
                    viewModel = viewModel,
                    navController = navController,
                    databaseViewModel = databaseViewModel,
                    windowSize = windowSize
                )
            }

            composable(
                route = Screen.PROFILE.name,
                enterTransition = {
                    fadeIn(
                        animationSpec = tween(
                            durationMillis = animationDuration
                        )
                    ) + scaleIn(
                        initialScale = 0.94f,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    )
                },

                exitTransition = {
                    fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                },

                popEnterTransition = {
                    fadeIn(
                        animationSpec = tween(animationDuration)
                    ) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    )
                },

                popExitTransition = {
                    fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                }

            ) {

                val userIsLoggedIn = databaseViewModel.userIsLoggedIn()

                if (userIsLoggedIn) {

                    ProfileScreen(
                        {
                            navController.navigate(Screen.MAIN_MENU.name)
                        },
                        databaseViewModel,
                        theme,
                        navController,
                        showNotification
                    )

                } else {

                    ProfileScreenCreate(
                        {
                            navController.navigate(Screen.MAIN_MENU.name)
                        },
                        databaseViewModel,
                        theme,
                        navController,
                        showNotification
                    )
                }
            }

            composable(
                route = Screen.ALL_PROFILES.name,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeIn(
                        animationSpec = tween(fadeDuration)
                    )
                },

                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                },

                popEnterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeIn(
                        animationSpec = tween(fadeDuration)
                    )
                },

                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(
                            durationMillis = animationDuration,
                            easing = animationEasing
                        )
                    ) + fadeOut(
                        animationSpec = tween(fadeDuration)
                    )
                }

            ) {
                var userHasAnAccount by remember { mutableStateOf(false) }
                var usersAccountsList by remember { mutableStateOf(emptyList<User>()) }
                var loaded by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    userHasAnAccount = databaseViewModel.userHasAnAccount()
                    if (userHasAnAccount) {
                        usersAccountsList = databaseViewModel.getAllUsers()
                    }

                    loaded = true
                }

                if (loaded) {
                    AllProfilesScreen(
                        {
                            navController.popBackStack()

                        },
                        databaseViewModel,
                        theme,
                        usersAccountsList,
                        navController,
                        showNotification
                    )
                }
            }
        }

        AppNotificationHost(
            hostState = notificationHostState,
        )

    }

}


enum class Screen {
    MAIN_MENU, WEATHER_DAY, SEARCH, FAVORIS, PROFILE, ALL_PROFILES
}