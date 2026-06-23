package com.example.a212396_drrimaniza_project2.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a212396_drrimaniza_project2.data.PlantComment
import com.example.a212396_drrimaniza_project2.data.PlantCommentRepository

@Composable
fun PlantCommunityPage(
    plantName: String
) {

    val repo = remember { PlantCommentRepository() }

    var comments by remember { mutableStateOf(listOf<PlantComment>()) }

    var name by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    // LOAD COMMENTS FOR THIS PLANT
    LaunchedEffect(plantName) {
        repo.getCommentsByPlant(plantName) {
            comments = it
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text(
            text = "Community: $plantName",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Comment") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (name.isNotBlank() && message.isNotBlank()) {

                    repo.addComment(
                        PlantComment(
                            plantName = plantName,
                            name = name,
                            message = message,
                            timestamp = System.currentTimeMillis()
                        )
                    )

                    message = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Post Comment")
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn {
            items(comments) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        Text(item.message)
                    }
                }
            }
        }
    }
}