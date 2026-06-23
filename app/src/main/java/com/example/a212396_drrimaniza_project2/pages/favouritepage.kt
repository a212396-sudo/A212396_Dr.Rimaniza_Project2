package com.example.a212396_drrimaniza_project2.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

data class FavouritePlant(
    val id: Int,
    val name: String,
    val category: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritePage(
    navController: NavHostController,
    onClickPlant: (Int) -> Unit
) {

    val favouriteList = listOf(
        FavouritePlant(1, "Monstera", "Indoor Plant"),
        FavouritePlant(2, "Aloe Vera", "Medicinal Plant"),
        FavouritePlant(3, "Rose", "Flowering Plant")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favourite Plants") },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "Your Favourite Collection",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Plants you saved for quick access",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favouriteList) { plant ->
                    FavouriteCard(
                        plant = plant,
                        onClick = { onClickPlant(plant.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun FavouriteCard(
    plant: FavouritePlant,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {

        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {

            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = plant.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = plant.category,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            TextButton(onClick = { onClick() }) {
                Text("View")
            }
        }
    }
}