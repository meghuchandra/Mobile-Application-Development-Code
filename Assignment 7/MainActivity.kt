
package com.example.waterme

// Import the Android and Jetpack Compose libraries
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --------------------------------------------------
// DATA CLASS
// Represents the information about an individual plant.
// --------------------------------------------------

data class Plant(
    val id: Int,
    val name: String,
    val emoji: String,
    val wateringFrequency: Int,
    val needsWater: Boolean
)

// --------------------------------------------------
// MAIN ACTIVITY
// This is the starting point of the Android application.
// --------------------------------------------------

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // setContent displays the Compose user interface.
        setContent {

            // Define the application's color theme.
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF2E7D32),
                    secondary = Color(0xFF66BB6A),
                    background = Color(0xFFF1F8E9)
                )
            ) {

                // Display the main application screen.
                WaterMeApp()
            }
        }
    }
}

// --------------------------------------------------
// MAIN APPLICATION SCREEN
// Displays the plant list and watering progress.
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterMeApp() {

    // Create a list containing our plants.
    // remember keeps the list during recomposition.
    // mutableStateOf allows the UI to update when
    // the list changes.

    var plants by remember {
        mutableStateOf(
            listOf(
                Plant(1, "Aloe Vera", "🌵", 7, true),
                Plant(2, "Rose", "🌹", 2, true),
                Plant(3, "Snake Plant", "🪴", 10, false),
                Plant(4, "Sunflower", "🌻", 3, true),
                Plant(5, "Bamboo", "🎋", 5, false)
            )
        )
    }

    // Count the plants that do not currently need water.
    val wateredPlants = plants.count {
        !it.needsWater
    }

    // Calculate the total number of plants.
    val totalPlants = plants.size

    // Calculate watering progress as a decimal.
    // Example: 2 out of 5 plants = 0.4 or 40%.
    val progress = if (totalPlants > 0) {
        wateredPlants.toFloat() / totalPlants
    } else {
        0f
    }

    // Scaffold provides the basic screen structure.
    Scaffold(

        // Create the top application bar.
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🌱 Water Me",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults
                    .topAppBarColors(
                        containerColor = Color(0xFF2E7D32),
                        titleContentColor = Color.White
                    )
            )
        },

        containerColor = Color(0xFFF1F8E9)

    ) { innerPadding ->

        // Column arranges elements vertically.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            // Display a welcome message.
            Text(
                text = "My Plants",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B5E20)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Keep your plants happy and healthy!",
                fontSize = 16.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Display the watering progress card.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Watering Progress",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    // Display the number of watered plants.
                    Text(
                        text = "$wateredPlants of " +
                                "$totalPlants plants watered"
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    // Display a visual progress bar.
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF2E7D32),
                        trackColor = Color(0xFFC8E6C9)
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    // Convert decimal progress to percentage.
                    Text(
                        text = "${(progress * 100).toInt()}% complete",
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // LazyColumn creates a scrollable list.
            // It efficiently displays plant cards.
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = plants,
                    key = { plant -> plant.id }
                ) { plant ->

                    // Display an individual plant card.
                    PlantCard(
                        plant = plant,

                        // This function executes when the
                        // user presses the Water Now button.
                        onWaterClick = {

                            // map creates an updated list.
                            plants = plants.map {

                                // Find the selected plant.
                                if (it.id == plant.id) {

                                    // copy creates an updated
                                    // Plant object.
                                    it.copy(
                                        needsWater = false
                                    )

                                } else {

                                    // Leave other plants
                                    // unchanged.
                                    it
                                }
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Reset button for demonstration purposes.
            // Marks every plant as needing water again.
            OutlinedButton(
                onClick = {
                    plants = plants.map {
                        it.copy(needsWater = true)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Watering Status")
            }
        }
    }
}

// --------------------------------------------------
// PLANT CARD
// Displays the information about one individual plant.
// --------------------------------------------------

@Composable
fun PlantCard(
    plant: Plant,
    onWaterClick: () -> Unit
) {

    // Choose the card color based on watering status.
    val cardColor = if (plant.needsWater) {
        Color(0xFFFFF3E0)
    } else {
        Color(0xFFE8F5E9)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // Row arranges elements horizontally.
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Display the plant emoji.
                Text(
                    text = plant.emoji,
                    fontSize = 48.sp
                )

                Spacer(
                    modifier = Modifier.width(16.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    // Display the plant name.
                    Text(
                        text = plant.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Display the watering frequency.
                    Text(
                        text = "Water every " +
                                "${plant.wateringFrequency} days",
                        fontSize = 14.sp
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    // Check whether the plant needs water.
                    if (plant.needsWater) {

                        Text(
                            text = "💧 Needs Water",
                            color = Color(0xFFE65100),
                            fontWeight = FontWeight.Bold
                        )

                    } else {

                        Text(
                            text = "✓ Watered",
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // The button is enabled only when the
            // plant needs water.
            Button(
                onClick = onWaterClick,
                enabled = plant.needsWater,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32)
                )
            ) {

                // Change the button text depending
                // on the current watering status.
                Text(
                    text = if (plant.needsWater) {
                        "Water Now"
                    } else {
                        "Already Watered"
                    }
                )
            }
        }
    }
}
