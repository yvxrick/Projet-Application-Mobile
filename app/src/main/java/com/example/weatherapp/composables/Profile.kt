package com.example.weatherapp.composables

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.weatherapp.R
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.models.User
import com.example.weatherapp.viewmodels.DatabaseViewModel
import kotlinx.coroutines.launch


@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun ProfileScreenCreate(
    onBackClick: () -> Unit,
    databaseViewModel: DatabaseViewModel,
    theme: AppTheme,
    navController: NavController,
) {
    val coroutine = rememberCoroutineScope()
    var latestUserID by remember { mutableStateOf(0) }

    coroutine.launch {
        latestUserID = databaseViewModel.getMaxID()
    }

    var prenom by remember { mutableStateOf("") }
    var nom by remember { mutableStateOf("") }

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(painter = painterResource(backgroundImage), contentScale = ContentScale.Crop)
            .background(Color.Black.copy(alpha = 0.4f))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "Retour")
            }

            Text(
                "Mon profil",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(35.dp))

        // Icone de profile
        Column(
            Modifier
                .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(15.dp))
                .clip(RoundedCornerShape(15.dp))
                .background(MaterialTheme.colorScheme.secondary)
                .padding(15.dp)
                ,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AddAPhoto,
                    contentDescription = null,
                    Modifier
                        .size(65.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {

                    },
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Bienvenue !",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (theme == AppTheme.NIGHT) Color.White else Color.Black
            )

            Text(
                "Entrez les informations de votre compte",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(35.dp))

            OutlinedTextField(
                value = prenom,
                onValueChange = { prenom = it },
                Modifier.fillMaxWidth(),
                label = { Text("Prénom") },
                placeholder = { Text("Entrez votre prénom") },
                singleLine = true
            )

            Spacer(Modifier.height(15.dp))

            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nom") },
                placeholder = { Text("Entrez votre nom") },
                singleLine = true
            )

            Spacer(Modifier.height(30.dp))

            Button(
                onClick = {
                    keyboardController?.hide()
                    val user = User(
                        id = latestUserID + 1,
                        prenom = prenom.trim(),
                        nom = nom.trim(),
                        profile_pic_path = ""
                    )

                    databaseViewModel.createUser(user)
                    databaseViewModel.writeLastUserUsed(context,user)
                    navController.navigate(Screen.PROFILE.name)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                enabled = prenom.isNotBlank() && nom.isNotBlank()
            ) {
                Text("Créer mon profil")
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Check, null)
            }
        }
    }
}




@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    databaseViewModel: DatabaseViewModel,
    theme: AppTheme,
    navController: NavController
) {
    val user by databaseViewModel.user.collectAsStateWithLifecycle()

    var prenom by remember(user?.id) {
        mutableStateOf(user?.prenom ?: "")
    }

    var nom by remember(user?.id) {
        mutableStateOf(user?.nom ?: "")
    }

    val keyboardController = LocalSoftwareKeyboardController.current

    val backgroundImage = when (theme) {
        AppTheme.DAY -> R.drawable.background_image_day
        AppTheme.AFTERNOON -> R.drawable.background_image_afternoon
        else -> R.drawable.background_image_night
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(backgroundImage),
                contentScale = ContentScale.Crop
            )
            .background(Color.Black.copy(alpha = 0.4f))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "Retour")
            }

            Text(
                "Mon profil",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(35.dp))

        Column(
            Modifier
                .border(
                    2.dp,
                    Color.White.copy(alpha = 0.8f),
                    RoundedCornerShape(15.dp)
                )
                .clip(RoundedCornerShape(15.dp))
                .background(MaterialTheme.colorScheme.secondary)
                .padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AddAPhoto,
                    contentDescription = "Modifier la photo",
                    modifier = Modifier
                        .size(65.dp)
                        .clickable {
                            // TODO: Change profile picture
                        },
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Mon profil",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (theme == AppTheme.NIGHT)
                    Color.White else Color.Black
            )

            Spacer(Modifier.height(35.dp))

            OutlinedTextField(
                value = prenom,
                onValueChange = { prenom = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Prénom") },
                placeholder = { Text("Entrez votre prénom") },
                singleLine = true
            )

            Spacer(Modifier.height(15.dp))

            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nom") },
                placeholder = { Text("Entrez votre nom") },
                singleLine = true
            )

            Spacer(Modifier.height(30.dp))

            Button(
                onClick = {
                    keyboardController?.hide()


                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                enabled = prenom.isNotBlank() &&
                        nom.isNotBlank()

            ) {
                Text("Enregistrer les modifications")
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Check, null)
            }
        }
    }
}

