package com.example.littlelemon

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import java.util.Calendar

val LemonGreen = Color(0xFF495E57)
val LemonYellow = Color(0xFFF4CE14)

var bookingSummary by mutableStateOf("Date - Time - Number of diners")

@Composable
fun BrandTitle() {
    Text("Little Lemon", color = LemonYellow, fontSize = 40.sp,
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
    Text("Chicago", color = Color.White, fontSize = 24.sp, fontFamily = FontFamily.Serif)
}

@Composable
fun YellowButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(backgroundColor = LemonYellow, contentColor = Color.Black)
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
private fun FormScreen(heading: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        TopAppBar()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LemonGreen)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrandTitle()
            Text(heading, color = Color.White, fontSize = 22.sp)
            content()
        }
    }
}

@Composable
private fun SelectBox(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, color = Color.Black)
        Text("▾", color = Color.Black)
    }
}

@Composable
private fun Dropdown(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        SelectBox(if (selected.isEmpty()) label else selected, Modifier.fillMaxWidth()) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(onClick = { onSelect(option); open = false }) { Text(option) }
            }
        }
    }
}

@Composable
private fun RadioRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = Color.White)
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = LemonYellow, unselectedColor = Color.White)
        )
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    error: String? = null,
    keyboard: KeyboardType = KeyboardType.Text,
    hidden: Boolean = false,
    trailing: @Composable (() -> Unit)? = null
) {
    Column(modifier) {
        TextField(
            value = value,
            onValueChange = onChange,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = trailing,
            colors = TextFieldDefaults.textFieldColors(
                textColor = Color.Black,
                backgroundColor = Color.White,
                cursorColor = LemonGreen,
                focusedLabelColor = LemonGreen,
                focusedIndicatorColor = LemonYellow
            )
        )
        if (error != null) Text(error, color = LemonYellow, fontSize = 12.sp)
    }
}

@Composable
fun ReservationScreen(navController: NavHostController) {
    val context = LocalContext.current
    var date by rememberSaveable { mutableStateOf("") }
    var time by rememberSaveable { mutableStateOf("") }
    var diners by rememberSaveable { mutableStateOf("") }
    var occasion by rememberSaveable { mutableStateOf("") }
    var seating by rememberSaveable { mutableStateOf("Standard") }

    FormScreen("Find a table for any occasion") {
        PhotoRow()
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectBox(if (date.isEmpty()) "Date" else date, Modifier.weight(1f)) {
                val now = Calendar.getInstance()
                val dialog = DatePickerDialog(context, { _, y, m, d -> date = "$d/${m + 1}/$y" },
                    now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH))
                dialog.datePicker.minDate = now.timeInMillis - 1000
                dialog.show()
            }
            SelectBox(if (time.isEmpty()) "Time" else time, Modifier.weight(1f)) {
                TimePickerDialog(context, { _, h, min ->
                    time = h.toString() + ":" + min.toString().padStart(2, '0')
                }, 19, 0, true).show()
            }
        }
        Dropdown("Number of Diners", (1..10).map { "$it" }, diners) { diners = it }
        Dropdown("Occasion", listOf("Birthday", "Anniversary", "Business", "Other"), occasion) { occasion = it }
        Text("Seating options", color = Color.White, fontSize = 18.sp)
        RadioRow("Standard", seating == "Standard") { seating = "Standard" }
        RadioRow("Outside", seating == "Outside") { seating = "Outside" }
        YellowButton("Lets go", Modifier.fillMaxWidth()) {
            if (date.isEmpty() || time.isEmpty() || diners.isEmpty()) {
                Toast.makeText(context, "Select date, time and diners", Toast.LENGTH_SHORT).show()
            } else {
                bookingSummary = "$date - $time - $diners diners"
                navController.navigate(Customer.route)
            }
        }
    }
}

@Composable
fun CustomerScreen(navController: NavHostController) {
    var first by rememberSaveable { mutableStateOf("") }
    var last by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var request by rememberSaveable { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var tried by rememberSaveable { mutableStateOf(false) }

    FormScreen("Sign in to collect points") {
        Field("* First name", first, { first = it },
            error = if (tried && first.isBlank()) "First name is required" else null)
        Field("* Last name", last, { last = it },
            error = if (tried && last.isBlank()) "Last name is required" else null)
        Field("* Phone Number", phone, { phone = it }, keyboard = KeyboardType.Phone,
            error = if (tried && phone.isBlank()) "Phone number is required" else null)
        Field("* Email", email, { email = it }, keyboard = KeyboardType.Email,
            error = if (tried && !email.contains("@")) "Valid email is required" else null)
        Field("* Password", password, { password = it }, keyboard = KeyboardType.Password, hidden = !show,
            error = if (tried && password.length < 6) "6-character password is all you need" else null,
            trailing = { TextButton(onClick = { show = !show }) { Text(if (show) "Hide" else "Show") } })
        Field("Add a special request (optional)", request, { request = it })
        YellowButton("Continue", Modifier.fillMaxWidth()) {
            tried = true
            if (first.isNotBlank() && last.isNotBlank() && phone.isNotBlank() &&
                email.contains("@") && password.length >= 6
            ) navController.navigate(Payment.route)
        }
    }
}

@Composable
fun PaymentScreen(navController: NavHostController) {
    val context = LocalContext.current
    var card by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var byText by remember { mutableStateOf(false) }
    var byEmail by remember { mutableStateOf(true) }
    var tried by remember { mutableStateOf(false) }

    FormScreen("Booking details") {
        SelectBox(bookingSummary, Modifier.fillMaxWidth()) { navController.popBackStack(Reservation.route, false) }
        Text("Credit Card details", color = Color.White, fontSize = 20.sp)
        Field("* Card Number", card, { card = it }, keyboard = KeyboardType.Number,
            error = if (tried && card.isBlank()) "Card number is required" else null)
        Field("* First Name / Last Name", name, { name = it },
            error = if (tried && name.isBlank()) "Name is required" else null)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Field("* MM/YYYY", expiry, { expiry = it }, Modifier.weight(1f),
                error = if (tried && expiry.isBlank()) "Required" else null)
            Field("* CVV", cvv, { cvv = it }, Modifier.weight(1f), keyboard = KeyboardType.NumberPassword,
                hidden = true, error = if (tried && cvv.isBlank()) "Required" else null)
        }
        Text("CVV: the 3 digits on the back of your card", color = Color.White, fontSize = 12.sp)
        RadioRow("Send me booking confirmation via text", byText) { byText = !byText }
        RadioRow("Send me booking confirmation via email", byEmail) { byEmail = !byEmail }
        YellowButton("Book", Modifier.fillMaxWidth()) {
            tried = true
            if (card.isNotBlank() && name.isNotBlank() && expiry.isNotBlank() && cvv.isNotBlank()) {
                Toast.makeText(context, "Table booked: $bookingSummary", Toast.LENGTH_LONG).show()
                navController.popBackStack(Home.route, false)
            }
        }
    }
}
