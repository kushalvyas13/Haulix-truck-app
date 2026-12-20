package com.example.haulix

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

// A scrollable page with a title
@Composable
fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        content()
    }
}

@Composable
fun Input(label: String, value: String, isPassword: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.replace("|", "").replace("\n", "")) },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun BigButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp)) { Text(text) }
}

@Composable
fun InfoCard(title: String, detail: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail)
        }
    }
}

// Big blue card at the top of Home
@Composable
fun HeroCard(title: String, detail: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Navy, contentColor = Color.White)
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Text(detail)
            }
            Icon(Icons.Default.LocalShipping, null, Modifier.size(56.dp))
        }
    }
}

// Small card with a number, used two in a row
@Composable
fun StatCard(label: String, value: Int, color: Color, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text("$value", style = MaterialTheme.typography.headlineSmall, color = color)
            Text(label)
        }
    }
}

@Composable
fun LoginScreen(onLogin: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    fun login(role: String) {
        if (email.contains("@") && password.length >= 6) onLogin(role)
        else error = "Enter a valid email and a 6 character password"
    }

    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.systemBarsPadding()) {
            Page("Log in to Haulix") {
                HeroCard("Haulix", "Manage trucks and trips")
                Input("Email", email) { email = it }
                Input("Password", password, isPassword = true) { password = it }
                Text(error, color = MaterialTheme.colorScheme.error)
                BigButton("Log in as Owner") { login("Owner") }
                BigButton("Log in as Driver") { login("Driver") }
            }
        }
    }
}

@Composable
fun AddTruckScreen(trucks: List<Truck>, onSave: (Truck) -> Unit) {
    var number by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var driver by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Page("Add truck") {
        Input("Truck number", number) { number = it.uppercase() }
        Input("Model", model) { model = it }
        Input("Driver name", driver) { driver = it }
        Text(error, color = MaterialTheme.colorScheme.error)
        BigButton("Save truck") {
            if (number.isBlank() || model.isBlank() || driver.isBlank()) error = "Fill all fields"
            else if (trucks.any { it.number == number.trim() }) error = "This truck is already added"
            else onSave(Truck(number.trim(), model.trim(), driver.trim()))
        }
    }
}

@Composable
fun AddTripScreen(trucks: List<Truck>, trips: List<Trip>, onSave: (Trip) -> Unit) {
    var number by remember { mutableStateOf("") }
    var route by remember { mutableStateOf("") }
    var freight by remember { mutableStateOf("") }
    var expense by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Page("New trip") {
        Input("Truck number", number) { number = it.uppercase() }
        Input("Route", route) { route = it }
        Input("Freight amount", freight) { freight = it }
        Input("Expense amount", expense) { expense = it }
        Text(error, color = MaterialTheme.colorScheme.error)
        BigButton("Save trip") {
            val f = freight.toIntOrNull()
            val e = expense.toIntOrNull()
            if (trucks.none { it.number == number.trim() }) error = "Truck not found"
            else if (trips.any { it.truck == number.trim() && !it.delivered }) error = "This truck is already on a trip"
            else if (route.isBlank()) error = "Enter the route"
            else if (f == null || e == null || f <= 0 || e < 0) error = "Enter valid amounts"
            else onSave(Trip(number.trim(), route.trim(), f, e, false))
        }
    }
}
