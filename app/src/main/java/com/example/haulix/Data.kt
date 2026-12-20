package com.example.haulix

import android.content.Context

data class Truck(val number: String, val model: String, val driver: String)
data class Trip(val truck: String, val route: String, val freight: Int, val expense: Int, val delivered: Boolean)

// Each truck or trip is saved as one line of text, with | between values
fun saveData(context: Context, trucks: List<Truck>, trips: List<Trip>) {
    val truckText = trucks.joinToString("\n") { "${it.number}|${it.model}|${it.driver}" }
    val tripText = trips.joinToString("\n") {
        "${it.truck}|${it.route}|${it.freight}|${it.expense}|${it.delivered}"
    }
    context.getSharedPreferences("haulix_simple", Context.MODE_PRIVATE).edit()
        .putString("trucks", truckText)
        .putString("trips", tripText)
        .apply()
}

fun loadTrucks(context: Context): List<Truck> {
    val text = context.getSharedPreferences("haulix_simple", Context.MODE_PRIVATE).getString("trucks", "") ?: ""
    return text.lines().filter { it.isNotEmpty() }.map {
        val p = it.split("|")
        Truck(p[0], p[1], p[2])
    }
}

fun loadTrips(context: Context): List<Trip> {
    val text = context.getSharedPreferences("haulix_simple", Context.MODE_PRIVATE).getString("trips", "") ?: ""
    return text.lines().filter { it.isNotEmpty() }.map {
        val p = it.split("|")
        Trip(p[0], p[1], p[2].toInt(), p[3].toInt(), p[4].toBoolean())
    }
}

// Load saved trucks. On the very first launch, start with the demo trucks.
fun startTrucks(context: Context): List<Truck> {
    val prefs = context.getSharedPreferences("haulix_simple", Context.MODE_PRIVATE)
    return if (prefs.contains("trucks")) loadTrucks(context) else sampleTrucks()
}

// Remove spaces and capital letters so "rj15ga4821" matches "RJ15 GA 4821"
fun clean(text: String) = text.replace(" ", "").lowercase()

// Remember who is logged in, so the user does not have to log in every time
fun saveRole(context: Context, role: String) {
    context.getSharedPreferences("haulix_simple", Context.MODE_PRIVATE).edit().putString("role", role).apply()
}

fun loadRole(context: Context): String =
    context.getSharedPreferences("haulix_simple", Context.MODE_PRIVATE).getString("role", "") ?: ""
