
package com.example.dessertclicker

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// --------------------------------------------------
// SECTION 1: DESSERT DATA CLASS
// --------------------------------------------------

// This class stores information about each dessert.
// Every dessert has a name, price, unlock requirement,
// and an emoji representing its image.

data class Dessert(
    val name: String,
    val price: Int,
    val unlockAt: Int,
    val emoji: String
)

// --------------------------------------------------
// SECTION 2: DESSERT LIST
// --------------------------------------------------

// The list defines the order in which desserts appear.
// More expensive desserts unlock as sales increase.

val dessertMenu = listOf(
    Dessert("Cupcake", 5, 0, "🧁"),
    Dessert("Donut", 10, 5, "🍩"),
    Dessert("Cookie", 15, 10, "🍪"),
    Dessert("Ice Cream", 25, 20, "🍨"),
    Dessert("Cake", 50, 35, "🍰"),
    Dessert("Birthday Cake", 100, 50, "🎂")
)

// --------------------------------------------------
// SECTION 3: MAIN ACTIVITY
// --------------------------------------------------

class MainActivity : ComponentActivity() {

    // Tag helps us identify messages in Logcat.
    private val logTag = "DessertClicker"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(logTag, "onCreate: Activity created")

        setContent {
            MaterialTheme {
                DessertClickerScreen(
                    onShare = { sales, revenue ->
                        shareResults(sales, revenue)
                    }
                )
            }
        }
    }

    // --------------------------------------------------
    // SECTION 4: SHARE FUNCTION
    // --------------------------------------------------

    // This function lets the user share their sales
    // results through another Android application.

    private fun shareResults(
        sales: Int,
        revenue: Int
    ) {
        val message =
            "I sold $sales desserts and earned $$revenue!"

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }

        startActivity(
            Intent.createChooser(
                shareIntent,
                "Share Dessert Clicker Results"
            )
        )
    }

    // --------------------------------------------------
    // SECTION 5: ACTIVITY LIFECYCLE
    // --------------------------------------------------

    // These methods help us observe activity events
    // when the app opens, pauses, resumes, or closes.

    override fun onStart() {
        super.onStart()
        Log.d(logTag, "onStart: Activity is visible")
    }

    override fun onResume() {
        super.onResume()
        Log.d(logTag, "onResume: Activity is interactive")
    }

    override fun onPause() {
        super.onPause()
        Log.d(logTag, "onPause: Activity is paused")
    }

    override fun onStop() {
        super.onStop()
        Log.d(logTag, "onStop: Activity is not visible")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(logTag, "onRestart: Activity is restarting")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(logTag, "onDestroy: Activity is destroyed")
    }
}

// --------------------------------------------------
// SECTION 6: MAIN COMPOSE SCREEN
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DessertClickerScreen(
    onShare: (Int, Int) -> Unit
) {

    // rememberSaveable stores values during
    // configuration changes such as screen rotation.

    var dessertsSold by rememberSaveable {
        mutableIntStateOf(0)
    }

    var totalRevenue by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Determine which dessert is currently unlocked.
    // The last eligible dessert becomes the active one.

    val currentDessert = dessertMenu.last {
        dessertsSold >= it.unlockAt
    }

    // --------------------------------------------------
    // SECTION 7: CLICK FUNCTION
    // --------------------------------------------------

    // Each click represents one dessert sale.
    // Revenue increases by the current dessert price.

    fun sellDessert() {
        totalRevenue += currentDessert.price
        dessertsSold += 1
    }

    // --------------------------------------------------
    // SECTION 8: USER INTERFACE
    // --------------------------------------------------

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Dessert Clicker")
                },
                actions = {
                    Button(
                        onClick = {
                            onShare(dessertsSold, totalRevenue)
                        }
                    ) {
                        Text("Share")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Display the current dessert name.

            Text(
                text = currentDessert.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Dessert card acts as the click target.

            Card(
                modifier = Modifier
                    .size(230.dp)
                    .clickable {
                        sellDessert()
                    },
                shape = RoundedCornerShape(24.dp)
            ) {

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = currentDessert.emoji,
                        style = MaterialTheme.typography.displayLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Tap to sell!",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Display the selling price.

            Text(
                text = "Price: $${currentDessert.price}",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Show the number of desserts sold.

            SalesInformation(
                label = "Desserts Sold",
                value = dessertsSold.toString()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Show the total money earned.

            SalesInformation(
                label = "Total Revenue",
                value = "$$totalRevenue"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Keep tapping to unlock more desserts!",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// --------------------------------------------------
// SECTION 9: REUSABLE SALES INFORMATION
// --------------------------------------------------

// This composable displays a label and its value.
// It is reused for both sales and revenue.

@Composable
fun SalesInformation(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
