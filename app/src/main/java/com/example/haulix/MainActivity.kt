package com.example.haulix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark status bar icons on a light background
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(0, 0))
        setContent { HaulixTheme { HaulixApp() } }
    }
}

@Composable
fun HaulixApp() {
    val context = LocalContext.current
    val trucks = remember { mutableStateListOf<Truck>().apply { addAll(startTrucks(context)) } }
    val trips = remember { mutableStateListOf<Trip>().apply { addAll(loadTrips(context)) } }
    var role by remember { mutableStateOf(loadRole(context)) }
    var screen by remember { mutableStateOf(if (role == "Driver") "Trips" else "Home") }

    // Save the demo trucks on the first launch
    LaunchedEffect(Unit) { saveData(context, trucks, trips) }

    if (role == "") {
        LoginScreen {
            role = it
            saveRole(context, it)
            screen = if (it == "Owner") "Home" else "Trips"
        }
        return
    }

    // Back button returns to Home
    BackHandler(role == "Owner" && screen != "Home") { screen = "Home" }

    Scaffold(
        bottomBar = {
            if (role == "Owner") NavigationBar {
                listOf("Home", "Trucks", "Trips", "Finance").forEach { name ->
                    NavigationBarItem(
                        selected = screen == name,
                        onClick = { screen = name },
                        icon = {
                            val image = when (name) {
                                "Home" -> Icons.Default.Home
                                "Trucks" -> Icons.Default.LocalShipping
                                "Trips" -> Icons.Default.Map
                                else -> Icons.Default.AccountBalanceWallet
                            }
                            Icon(image, contentDescription = name)
                        },
                        label = { Text(name) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (screen) {
                "Home" -> Page("Haulix") {
                    val active = trips.count { !it.delivered }
                    HeroCard("${trucks.size} trucks", "Your fleet today")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Available", trucks.size - active, Color(0xFF15803D), Modifier.weight(1f))
                        StatCard("On trip", active, Color(0xFFB45309), Modifier.weight(1f))
                    }
                    BigButton("Add truck") { screen = "AddTruck" }
                    BigButton("New trip") { screen = "AddTrip" }
                    TextButton(onClick = { role = ""; saveRole(context, "") }) { Text("Log out") }
                }

                "Trucks" -> Page("My trucks") {
                    var query by remember { mutableStateOf("") }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Search by truck number") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val shown = trucks.filter { clean(it.number).contains(clean(query)) }
                    Text("${shown.size} of ${trucks.size} trucks")
                    if (trucks.isEmpty()) BigButton("Add 15 demo trucks") {
                        trucks.addAll(sampleTrucks())
                        saveData(context, trucks, trips)
                    }
                    if (trucks.isNotEmpty() && shown.isEmpty()) Text("No truck found")
                    shown.forEach { truck ->
                        InfoCard(truck.number, "${truck.model}\nDriver: ${truck.driver}")
                        val busy = trips.any { it.truck == truck.number && !it.delivered }
                        if (!busy) TextButton(onClick = {
                            trucks.remove(truck)
                            saveData(context, trucks, trips)
                        }) { Text("Delete ${truck.number}") }
                    }
                }

                "Trips" -> Page("Trips") {
                    if (trips.isEmpty()) Text("No trips yet")
                    trips.forEach { trip ->
                        val status = if (trip.delivered) "Delivered" else "In transit"
                        InfoCard(trip.route, "${trip.truck}\n$status")
                        if (!trip.delivered) BigButton("Mark delivered") {
                            trips[trips.indexOf(trip)] = trip.copy(delivered = true)
                            saveData(context, trucks, trips)
                        }
                    }
                    if (role == "Driver") TextButton(onClick = { role = ""; saveRole(context, "") }) { Text("Log out") }
                }

                "Finance" -> Page("Finance") {
                    val done = trips.filter { it.delivered }
                    val income = done.sumOf { it.freight }
                    val spent = done.sumOf { it.expense }
                    InfoCard("Profit: ₹${income - spent}", "Freight: ₹$income\nExpense: ₹$spent")
                }

                "AddTruck" -> AddTruckScreen(trucks) {
                    trucks.add(it)
                    saveData(context, trucks, trips)
                    screen = "Trucks"
                }

                "AddTrip" -> AddTripScreen(trucks, trips) {
                    trips.add(it)
                    saveData(context, trucks, trips)
                    screen = "Trips"
                }
            }
        }
    }
}
