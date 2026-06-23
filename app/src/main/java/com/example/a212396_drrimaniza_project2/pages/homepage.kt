package com.example.a212396_drrimaniza_project2.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a212396_drrimaniza_project2.R
import com.example.compose.AppTheme


data class EndangeredPlant(
    val name: String,
    val status: String,
    val origin: String,
    val image: Int
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage() {
    var searchQuery by remember { mutableStateOf("") }

    
    val endangeredPlants = listOf(
        EndangeredPlant("Rafflesia Arnoldii", "Critically Endangered", "Indonesia / Malaysia", R.drawable.mop),
        EndangeredPlant("Pitcher Plant (Nepenthes)", "Endangered", "Southeast Asia", R.drawable.mop),
        EndangeredPlant("Baobab Tree", "Endangered", "Madagascar / Africa", R.drawable.mop),
        EndangeredPlant("Dragon's Blood Tree", "Vulnerable", "Socotra Archipelago", R.drawable.mop),
        EndangeredPlant("Venus Flytrap", "Vulnerable", "United States", R.drawable.mop)
    )




    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
        )
    ) {

        // ================= 1. HEADER & SEARCH =================
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "AboutGreen",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = "The Plant Encyclopedia",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search plants, species, or status...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        // ================= 2. ARTIKEL UTAMA (GAYA WIKIPEDIA - GAMBAR BESAR + AYAT) =================
        item {
            Text(
                text = "Featured Article",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground, // Ikut warna teks utama tema kau
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column {
                    Image(
                        painter = painterResource(R.drawable.mop),
                        contentDescription = "Featured Plant Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Crop
                    )

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "The Amazon Rainforest Ecosystem",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant // Warna teks atas surface variant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Hutan hujan Amazon merupakan rumah kepada lebih 40,000 spesies tumbuhan. " +
                                    "Setiap lapisan kanopi menampung kehidupan unik yang menyumbang kepada " +
                                    "kitaran oksigen dunia. Bagaimanapun, perubahan iklim dan aktiviti " +
                                    "penebangan hutan secara haram kini mengancam kelangsungan ribuan spesies flora yang belum sempat dikaji.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f), // Ganti Color.DarkGray
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        // ================= 3. SEKSYEN HORIZONTAL =================
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Explore Categories",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(3) { index ->
                    Card(
                        modifier = Modifier
                            .width(260.dp)
                            .height(130.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box {
                            Image(
                                painter = painterResource(R.drawable.mop),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.3f))
                                    .padding(12.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Text(
                                    text = "Topic ${index + 1}: Flora Evolution",
                                    color = Color.White, // Teks atas gambar gelap kekal putih tak apa
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // ================= 4. LIST TUMBUHAN YANG SEMAKIN PUPUS =================
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Endangered Species Watchlist",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.error, // Automatik ambil warna 'Error' (biasanya merah) dari Theme Builder kau
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
            Text(
                text = "List of plants worldwide facing high risk of extinction.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), // Ganti baris 218 yang error tu!
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp)
            )
        }

        items(endangeredPlants) { plant ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = plant.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SuggestionChip(
                                onClick = { },
                                label = { Text(plant.status, fontSize = 11.sp) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    labelColor = MaterialTheme.colorScheme.error // Guna warna error tema
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = plant.origin,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Read more",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    AppTheme {
        HomePage()
    }
}