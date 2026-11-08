
package com.example.busscheduleapp

// Android classes used to create and launch the application.
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

// Compose components used to build the user interface.
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/*
 * BUS SCHEDULE APPLICATION
 *
 * Purpose:
 * This application allows users to search for bus routes,
 * view available stops, and check scheduled arrival times.
 *
 * Main features:
 * 1. Display available bus routes.
 * 2. Search routes by number, destination, or stop name.
 * 3. View the stops and arrival times for a selected route.
 * 4. Return to the main route list.
 *
 * The application uses sample data, so an internet connection
 * or external database is not required.
 */

// ---------------------------------------------------------
// STEP 1: DEFINE THE DATA MODELS
// ---------------------------------------------------------

/*
 * BusStop represents one stop along a bus route.
 *
 * name: The location where the bus stops.
 * arrivalTime: The scheduled time the bus arrives.
 *
 * A data class stores related information in one object.
 */
data class BusStop(
    val name: String,
    val arrivalTime: String
)

/*
 * BusRoute represents a complete bus route.
 *
 * number: The bus route number.
 * destination: The final destination of the route.
 * stops: A list containing the stops along the route.
 */
data class BusRoute(
    val number: String,
    val destination: String,
    val stops: List<BusStop>
)

// ---------------------------------------------------------
// STEP 2: CREATE SAMPLE BUS ROUTES
// ---------------------------------------------------------

/*
 * This list acts as our application's data source.
 *
 * Each route contains a route number, destination,
 * and a list of stops with their arrival times.
 *
 * In a real-world application, this information could
 * come from a database or public transportation API.
 */
val sampleRoutes = listOf(
    BusRoute(
        number = "10",
        destination = "Downtown",
        stops = listOf(
            BusStop("University Station", "8:00 AM"),
            BusStop("Main Street", "8:15 AM"),
            BusStop("Central Park", "8:30 AM"),
            BusStop("Downtown Terminal", "8:45 AM")
        )
    ),

    BusRoute(
        number = "20",
        destination = "Airport",
        stops = listOf(
            BusStop("Downtown Terminal", "9:00 AM"),
            BusStop("City Mall", "9:20 AM"),
            BusStop("Airport Terminal", "9:50 AM")
        )
    ),

    BusRoute(
        number = "30",
        destination = "University",
        stops = listOf(
            BusStop("Central Station", "10:00 AM"),
            BusStop("Library", "10:15 AM"),
            BusStop("University Campus", "10:30 AM")
        )
    )
)

// ---------------------------------------------------------
// STEP 3: CREATE THE MAIN ACTIVITY
// ---------------------------------------------------------

/*
 * MainActivity is the starting point of the application.
 *
 * onCreate() runs when Android launches the activity.
 *
 * setContent() tells Android to display our interface
 * using Jetpack Compose instead of an XML layout.
 *
 * MaterialTheme applies Material Design styling.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                BusScheduleScreen()
            }
        }
    }
}

// ---------------------------------------------------------
// STEP 4: BUILD THE BUS SCHEDULE SCREEN
// ---------------------------------------------------------

/*
 * @Composable identifies a function that creates UI.
 *
 * This function manages two main screens:
 *
 * 1. Route List Screen:
 *    Displays routes and provides a search field.
 *
 * 2. Route Details Screen:
 *    Displays stops and arrival times for one route.
 *
 * Compose automatically updates the interface when
 * a state variable changes.
 */
@Composable
fun BusScheduleScreen() {

    /*
     * search stores whatever the user types.
     *
     * remember keeps the value during recomposition.
     * mutableStateOf makes Compose observe changes.
     */
    var search by remember {
        mutableStateOf("")
    }

    /*
     * selectedRoute stores the route the user selects.
     *
     * null means no route is selected, so the app
     * displays the main route list.
     */
    var selectedRoute by remember {
        mutableStateOf<BusRoute?>(null)
    }

    /*
     * Filter the available routes using the search text.
     *
     * A route matches when the user enters:
     * - Its route number
     * - Its destination
     * - Any stop name along that route
     *
     * ignoreCase allows uppercase and lowercase input.
     */
    val filteredRoutes = sampleRoutes.filter { route ->

        route.number.contains(
            search,
            ignoreCase = true
        ) ||

        route.destination.contains(
            search,
            ignoreCase = true
        ) ||

        route.stops.any { stop ->
            stop.name.contains(
                search,
                ignoreCase = true
            )
        }
    }

    /*
     * Column arranges UI elements vertically.
     *
     * fillMaxSize uses the available screen space.
     * safeDrawingPadding avoids system bars.
     * padding adds spacing around the content.
     */
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        // Display the application title.
        Text(
            text = "Bus Schedule",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        /*
         * Check whether a route has been selected.
         *
         * If no route is selected, display the
         * search field and available routes.
         */
        if (selectedRoute == null) {

            /*
             * OutlinedTextField allows the user to
             * enter a route number or location.
             *
             * onValueChange updates the search variable
             * whenever the user types.
             */
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = {
                    Text("Search route or stop")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            /*
             * LazyColumn creates a vertically scrolling list.
             *
             * Unlike a regular Column, LazyColumn only
             * composes the visible list items.
             */
            LazyColumn(
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // Create a card for each matching route.
                items(filteredRoutes) { route ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            // Display the bus route number.
                            Text(
                                text = "Route ${route.number}",
                                style =
                                    MaterialTheme.typography.titleLarge
                            )

                            // Display the route destination.
                            Text(
                                text = "Destination: ${route.destination}"
                            )

                            // Display the total number of stops.
                            Text(
                                text = "${route.stops.size} stops"
                            )

                            Spacer(Modifier.height(8.dp))

                            /*
                             * When clicked, save this route
                             * in selectedRoute.
                             *
                             * Compose then displays the
                             * route details instead of the list.
                             */
                            Button(
                                onClick = {
                                    selectedRoute = route
                                }
                            ) {
                                Text("View Schedule")
                            }
                        }
                    }
                }
            }

        } else {

            // A route has been selected by the user.
            val route = selectedRoute!!

            // Display the selected route information.
            Text(
                text = "Route ${route.number} - ${route.destination}",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(12.dp))

            /*
             * Display all stops for the selected route.
             *
             * weight(1f) allows the list to use the
             * remaining vertical space while keeping
             * the Back button visible.
             */
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                items(route.stops) { stop ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            // Show the bus stop name.
                            Text(
                                text = stop.name,
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            // Show the scheduled arrival time.
                            Text(
                                text = "Arrival: ${stop.arrivalTime}"
                            )
                        }
                    }
                }
            }

            /*
             * Return to the main route list.
             *
             * Setting selectedRoute to null tells
             * Compose to display the search screen.
             */
            Button(
                onClick = {
                    selectedRoute = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to Routes")
            }
        }
    }
}
