
package com.example.flightsearchapp

// Android activity classes.
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

// Jetpack Compose UI components.
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/*
 * FLIGHT SEARCH APPLICATION
 *
 * Purpose:
 * This application allows users to search for flights
 * using a departure city and destination city.
 *
 * Main features:
 * 1. Enter departure and destination cities.
 * 2. Search a list of available flights.
 * 3. Display matching flight information.
 * 4. View detailed information about a flight.
 * 5. Return to the search screen.
 *
 * Flight information is stored locally as sample data.
 * No internet connection or airline API is required.
 */

// ---------------------------------------------------------
// STEP 1: CREATE THE FLIGHT DATA MODEL
// ---------------------------------------------------------

/*
 * Flight is a Kotlin data class.
 *
 * Each Flight object stores information about
 * one flight, including:
 *
 * - Flight number
 * - Airline name
 * - Departure city
 * - Destination city
 * - Departure time
 * - Arrival time
 * - Ticket price
 *
 * Using a data class keeps related information organized.
 */
data class Flight(
    val flightNumber: String,
    val airline: String,
    val origin: String,
    val destination: String,
    val departure: String,
    val arrival: String,
    val price: Double
)

// ---------------------------------------------------------
// STEP 2: CREATE SAMPLE FLIGHT INFORMATION
// ---------------------------------------------------------

/*
 * sampleFlights acts as our flight database.
 *
 * The list contains five sample flights.
 *
 * The search feature filters this list according
 * to the cities entered by the user.
 *
 * In a real application, this information could
 * be retrieved from an airline or travel API.
 */
val sampleFlights = listOf(

    Flight(
        flightNumber = "DL101",
        airline = "Delta",
        origin = "Tampa",
        destination = "Atlanta",
        departure = "8:00 AM",
        arrival = "9:30 AM",
        price = 150.0
    ),

    Flight(
        flightNumber = "AA202",
        airline = "American Airlines",
        origin = "Tampa",
        destination = "Charlotte",
        departure = "10:00 AM",
        arrival = "11:45 AM",
        price = 180.0
    ),

    Flight(
        flightNumber = "UA303",
        airline = "United Airlines",
        origin = "Orlando",
        destination = "New York",
        departure = "12:00 PM",
        arrival = "2:45 PM",
        price = 220.0
    ),

    Flight(
        flightNumber = "DL404",
        airline = "Delta",
        origin = "Atlanta",
        destination = "Tampa",
        departure = "3:00 PM",
        arrival = "4:30 PM",
        price = 160.0
    ),

    Flight(
        flightNumber = "AA505",
        airline = "American Airlines",
        origin = "Charlotte",
        destination = "Miami",
        departure = "5:00 PM",
        arrival = "7:00 PM",
        price = 195.0
    )
)

// ---------------------------------------------------------
// STEP 3: CREATE THE MAIN ACTIVITY
// ---------------------------------------------------------

/*
 * MainActivity is the application's entry point.
 *
 * onCreate() is called when the activity starts.
 *
 * setContent() displays the Jetpack Compose UI.
 *
 * MaterialTheme provides consistent Material 3 styling.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                FlightSearchScreen()
            }
        }
    }
}

// ---------------------------------------------------------
// STEP 4: CREATE THE FLIGHT SEARCH SCREEN
// ---------------------------------------------------------

/*
 * FlightSearchScreen is responsible for displaying
 * the search fields, flight results, and flight details.
 *
 * It uses Compose state variables to remember
 * user input and control which information is shown.
 */
@Composable
fun FlightSearchScreen() {

    /*
     * origin stores the departure city.
     *
     * destination stores the arrival city.
     *
     * Both values change as the user types.
     */
    var origin by remember {
        mutableStateOf("")
    }

    var destination by remember {
        mutableStateOf("")
    }

    /*
     * results stores the flights currently displayed.
     *
     * Initially, all sample flights are included.
     * After a search, the list contains only matches.
     */
    var results by remember {
        mutableStateOf(sampleFlights)
    }

    /*
     * searched tracks whether the user has
     * pressed the Search Flights button.
     *
     * This helps display the number of results.
     */
    var searched by remember {
        mutableStateOf(false)
    }

    /*
     * selectedFlight stores the flight selected
     * by the user.
     *
     * null means the search screen is displayed.
     * A Flight object means the details are displayed.
     */
    var selectedFlight by remember {
        mutableStateOf<Flight?>(null)
    }

    // Arrange the screen elements vertically.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        // Display the application's main heading.
        Text(
            text = "Flight Search",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        /*
         * Display the search screen when the
         * user has not selected a specific flight.
         */
        if (selectedFlight == null) {

            /*
             * First text field:
             * Allows the user to enter a departure city.
             */
            OutlinedTextField(
                value = origin,
                onValueChange = {
                    origin = it
                },
                label = {
                    Text("Departure City")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            /*
             * Second text field:
             * Allows the user to enter a destination city.
             */
            OutlinedTextField(
                value = destination,
                onValueChange = {
                    destination = it
                },
                label = {
                    Text("Destination City")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            /*
             * SEARCH BUTTON
             *
             * When clicked:
             *
             * 1. Read the departure city.
             * 2. Read the destination city.
             * 3. Search the sampleFlights list.
             * 4. Keep flights matching both cities.
             * 5. Update the displayed results.
             *
             * trim() removes extra spaces.
             * ignoreCase allows uppercase/lowercase input.
             */
            Button(
                onClick = {

                    results = sampleFlights.filter { flight ->

                        flight.origin.contains(
                            origin.trim(),
                            ignoreCase = true
                        ) &&

                        flight.destination.contains(
                            destination.trim(),
                            ignoreCase = true
                        )
                    }

                    // Record that a search was performed.
                    searched = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Search Flights")
            }

            Spacer(Modifier.height(16.dp))

            /*
             * Display search feedback.
             *
             * If a search was performed, show
             * how many matching flights were found.
             */
            if (searched) {

                Text(
                    text = "${results.size} flights found",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                /*
                 * If no flights match the search,
                 * display a helpful message.
                 */
                if (results.isEmpty()) {
                    Text("No matching flights found.")
                }

            } else {

                // Instructions shown before the first search.
                Text("Enter cities and tap Search Flights.")
            }

            /*
             * LazyColumn displays flight results
             * in a vertically scrolling list.
             *
             * Each flight is displayed inside a Card.
             */
            LazyColumn(
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(results) { flight ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            // Display the airline name.
                            Text(
                                text = flight.airline,
                                style =
                                    MaterialTheme.typography.titleLarge
                            )

                            // Display the flight number.
                            Text(
                                text = "Flight: ${flight.flightNumber}"
                            )

                            // Display departure and destination cities.
                            Text(
                                text =
                                    "${flight.origin} to ${flight.destination}"
                            )

                            // Display departure time.
                            Text(
                                text = "Departure: ${flight.departure}"
                            )

                            // Display arrival time.
                            Text(
                                text = "Arrival: ${flight.arrival}"
                            )

                            // Display ticket price.
                            Text(
                                text = "Price: $${flight.price}"
                            )

                            Spacer(Modifier.height(8.dp))

                            /*
                             * When clicked, store the selected
                             * flight in selectedFlight.
                             *
                             * Compose then displays its details.
                             */
                            Button(
                                onClick = {
                                    selectedFlight = flight
                                }
                            ) {
                                Text("View Details")
                            }
                        }
                    }
                }
            }

        } else {

            /*
             * FLIGHT DETAILS SCREEN
             *
             * This section runs when the user
             * selects a flight from the results.
             */
            val flight = selectedFlight!!

            Text(
                text = "Flight Details",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(16.dp))

            /*
             * Display the complete information
             * for the selected flight.
             */
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = flight.airline,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Flight Number: ${flight.flightNumber}"
                    )

                    Text(
                        text = "From: ${flight.origin}"
                    )

                    Text(
                        text = "To: ${flight.destination}"
                    )

                    Text(
                        text = "Departure: ${flight.departure}"
                    )

                    Text(
                        text = "Arrival: ${flight.arrival}"
                    )

                    Text(
                        text = "Ticket Price: $${flight.price}"
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            /*
             * BACK BUTTON
             *
             * Setting selectedFlight to null returns
             * the user to the flight search screen.
             *
             * The previous search results remain available.
             */
            Button(
                onClick = {
                    selectedFlight = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to Search")
            }
        }
    }
}
