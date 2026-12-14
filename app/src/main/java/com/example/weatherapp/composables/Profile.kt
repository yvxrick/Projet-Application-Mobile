package com.example.weatherapp.composables

import android.annotation.SuppressLint
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.weatherapp.R
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.models.User
import com.example.weatherapp.viewmodels.DatabaseViewModel
import kotlinx.coroutines.launch
import java.io.File
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun ProfileScreenCreate(
    onBackClick: () -> Unit,
    databaseViewModel: DatabaseViewModel,
    theme: AppTheme,
    navController: NavController,
    showNotification: (String) -> Unit
) {
    val user by databaseViewModel.user.collectAsStateWithLifecycle()
    val coroutine = rememberCoroutineScope()
    var latestUserID by remember { mutableIntStateOf(0) }

    var userHasAccounts by remember { mutableStateOf(false) }

    coroutine.launch {
        latestUserID = databaseViewModel.getMaxID()
        userHasAccounts = databaseViewModel.userHasAnAccount()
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

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUri = uri

        }
    }

    val img = rememberAsyncImagePainter(
        model = imageUri,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(painter = painterResource(backgroundImage), contentScale = ContentScale.Crop)
            .background(Color.Black.copy(alpha = 0.4f))
            .padding(20.dp),
    ) {
        Spacer(Modifier.height(20.dp))
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick, colors = IconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                disabledContainerColor = Color.Black,
                disabledContentColor = Color.Black
            )) {
                Icon(Icons.Default.ArrowBack, "Retour")
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                "Créer un profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(35.dp))

        // Icone de profile
        Column(
            Modifier
                .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(15.dp))
                .clip(RoundedCornerShape(15.dp))
                .background(MaterialTheme.colorScheme.secondary)
                .padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .paint(
                        img,
                        contentScale = ContentScale.Crop
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AddAPhoto,
                    contentDescription = null,
                    Modifier
                        .size(65.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            pickMedia.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .alpha(if (imageUri != null) 0f else 1f),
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
                        profile_pic_path = imageUri.toString()
                    )

                    databaseViewModel.createUser(user)
                    databaseViewModel.writeLastUserUsed(context, user)
                    showNotification("Votre profile a été crée")

                    coroutine.launch {
                        if (user.id != -999) {
                            databaseViewModel.updateUserProfileImg(
                                context,
                                imageUri,
                            )
                        }

                    }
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
        if (userHasAccounts) {
            Column(Modifier.align(Alignment.End)) {
                ClickableLink({ navController.navigate(Screen.ALL_PROFILES.name) }, "Mes comptes")
            }
        }
    }
}


@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    databaseViewModel: DatabaseViewModel,
    theme: AppTheme,
    navController: NavController,
    showNotification: (String) -> Unit
) {
    val context = LocalContext.current
    val user by databaseViewModel.user.collectAsStateWithLifecycle()
    val coroutine = rememberCoroutineScope()

    // Section pour obtenir l'image que l'utilisateur choisi
    // L'emplacement de l'image (URI)
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    imageUri = user.profile_pic_path.toUri()

    // Activity pour le choix d'une image. Quand l'utilisateur choisit une image,
    // l'image de l'utilisateur est mis sur l'appareil et est appliqué sur la BD
    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUri = uri
            coroutine.launch {
                databaseViewModel.updateUserProfileImg(
                    context,
                    uri,
                )
            }
        }
    }


    // Le image painter
    val img = rememberAsyncImagePainter(
        model = ImageRequest.Builder(context)
            .data(imageUri)
            .memoryCacheKey(imageUri.toString() + System.currentTimeMillis())
            .diskCacheKey(imageUri.toString() + System.currentTimeMillis())
            .build()
    )

    var prenom by remember(user.id) {
        mutableStateOf(user.prenom)
    }
    val prenomOld = user.prenom

    var nom by remember(user.id) {
        mutableStateOf(user.nom)
    }
    val nomOld = user.nom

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
        Spacer(Modifier.height(20.dp))
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick, colors = IconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                disabledContainerColor = Color.Black,
                disabledContentColor = Color.Black
            )) {
                Icon(Icons.Default.ArrowBack, "Retour")
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                "Mon profil",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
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
                    .clickable {
                        pickMedia.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .paint(
                        img,
                        contentScale = ContentScale.Crop
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AddAPhoto,
                    contentDescription = "Modifier la photo",
                    modifier = Modifier
                        .size(65.dp)
                        .alpha(if (user.profile_pic_path.isNotBlank()) 0f else 1f),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(20.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))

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
                    val userUpdated = User(user.id, prenom, nom, user.profile_pic_path, user.last_location)
                    keyboardController?.hide()
                    coroutine.launch {
                        databaseViewModel.updateUser(userUpdated)
                    }
                    showNotification("Votre profil a été mis a jour")

                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                enabled = prenomOld != prenom && nom.isNotBlank() && prenom.isNotBlank() || nomOld != nom && nom.isNotBlank() && prenom.isNotBlank()

            ) {
                Text("Enregistrer les modifications")
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Check, null)
            }
        }
        Column(Modifier
            .align(Alignment.End)
            .padding(top = 5.dp)) {
            ClickableLink(
                {
                    databaseViewModel.signOutUser(context);
                    showNotification("Vous êtes maintenant déconnecté")
                    navController.navigate(Screen.PROFILE.name)
                },
                "Me déconnecter"
            )
            ClickableLink(
                {
                    coroutine.launch {
                        databaseViewModel.deleteUser(user, context)
                    }
                    showNotification("Le profil de ${user.prenom} a été supprimé")
                    navController.navigate(Screen.MAIN_MENU.name)
                },
                "Supprimer mon profil"
            )
        }
    }


}


@Composable
fun AllProfilesScreen(
    onBackClick: () -> Unit,
    databaseViewModel: DatabaseViewModel,
    theme: AppTheme,
    userAccountsList: List<User>,
    navController: NavController,
    showNotification: (String) -> Unit
) {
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
            .padding(20.dp)
    ) {

        Spacer(Modifier.height(20.dp))
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick, colors = IconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                disabledContainerColor = Color.Black,
                disabledContentColor = Color.Black
            )) {
                Icon(Icons.Default.ArrowBack, "Retour")
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                "Tous les profils",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(25.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            items(userAccountsList) { user ->
                UserCard(
                    user = user,
                    theme = theme,
                    databaseViewModel,
                    navController,
                    showNotification
                )
            }
        }
    }
}


@Composable
fun ClickableLink(onClick: () -> Unit, text: String) {
    Text(
        text,
        Modifier.clickable {
            onClick()
        },
        color = MaterialTheme.colorScheme.tertiary,
        textDecoration = TextDecoration.Underline,
        textAlign = TextAlign.End
    )
}


@Composable
fun UserCard(user: User, theme: AppTheme, databaseViewModel: DatabaseViewModel, navController: NavController, showNotification: (String) -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                databaseViewModel.setUser(user)
                databaseViewModel.writeLastUserUsed(context, user)
                showNotification("Vous êtes maintenant connecté avec le profil de ${user.prenom}")
                navController.navigate(Screen.MAIN_MENU.name)
            }
            .border(
                2.dp,
                Color.White.copy(alpha = 0.8f),
                RoundedCornerShape(15.dp)
            )
            .clip(RoundedCornerShape(15.dp))
            .background(MaterialTheme.colorScheme.secondary)
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Profile picture
        Box(
            modifier = Modifier
                .size(75.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            val imageFile = File(user.profile_pic_path)

            if (imageFile.exists() && user.profile_pic_path.isNotBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(imageFile),
                    contentDescription = "Photo de profil",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(45.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.width(15.dp))

        // User information
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                "${user.prenom} ${user.nom}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (theme == AppTheme.NIGHT)
                    Color.White else Color.Black
            )

            Spacer(Modifier.height(5.dp))

            Text(
                "ID : ${user.id}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f)
            )
        }
    }
}


