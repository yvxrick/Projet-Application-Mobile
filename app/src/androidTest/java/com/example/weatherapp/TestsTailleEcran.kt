package com.example.weatherapp

import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.room.Room
import com.example.weatherapp.composables.Navigation
import com.example.weatherapp.data.AppDatabase
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.data.AppViewModelFactory
import com.example.weatherapp.viewmodels.DatabaseViewModel
import org.junit.Rule
import org.junit.Test

enum class taille {
    EXPANDED, COMPACT, MEDIUM
}

class TestsTailleEcran {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController
    private lateinit var databaseViewModel: DatabaseViewModel
    private lateinit var database: AppDatabase

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    fun initAvecTypeEcran(tailleEcran: taille) {
        var windowSize: WindowSizeClass
        when(tailleEcran){
            taille.EXPANDED -> windowSize = WindowSizeClass.calculateFromSize(
                DpSize(1280.dp, 800.dp) //expanded width
            )
            taille.COMPACT -> windowSize = WindowSizeClass.calculateFromSize(
                DpSize(500.dp, 800.dp) //compact width
            )
            taille.MEDIUM -> windowSize = WindowSizeClass.calculateFromSize(
                DpSize(700.dp, 800.dp) //medium width
            )
        }
        val context = composeTestRule.activity
        //création d'une fausse base de données qui ne modifie pas la vrai et ferme a la fin des tests
        database = Room.inMemoryDatabaseBuilder<AppDatabase>(
            context
        )
            .allowMainThreadQueries()
            .build()


        val userDao = database.userDAO()
        val weatherFavoritesDao = database.weatherFavoritesDAO()


        val factory = AppViewModelFactory(
            userDao,
            weatherFavoritesDao
        )


        databaseViewModel = ViewModelProvider(
            composeTestRule.activity,
            factory
        )[DatabaseViewModel::class.java]

        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            Navigation(AppTheme.DAY, viewModel(), navController = navController, databaseViewModel = databaseViewModel, windowSize = windowSize)
        }
    }

    @Test
    fun compact_verifyGridEstNonExpended() {
        initAvecTypeEcran(taille.COMPACT)
        composeTestRule.waitUntil(10_000) { //attend que on reçois les données de l'API et que la page soit loaded pendant max 10 sec
            composeTestRule.onAllNodesWithTag("search_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("non_Expended").assertExists()
        composeTestRule.onNodeWithTag("oui_Expended").assertDoesNotExist()
    }

    @Test
    fun medium_verifyGridEstNonExpended() {
        initAvecTypeEcran(taille.MEDIUM)
        composeTestRule.waitUntil(10_000) {
            composeTestRule.onAllNodesWithTag("search_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("non_Expended").assertExists()
        composeTestRule.onNodeWithTag("oui_Expended").assertDoesNotExist()
    }

    @Test
    fun expended_verifyGridEstOuiExpended() {
        initAvecTypeEcran(taille.EXPANDED)
        composeTestRule.waitUntil(10_000) {
            composeTestRule.onAllNodesWithTag("search_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("oui_Expended").assertExists()
        composeTestRule.onNodeWithTag("non_Expended").assertDoesNotExist()
    }




}