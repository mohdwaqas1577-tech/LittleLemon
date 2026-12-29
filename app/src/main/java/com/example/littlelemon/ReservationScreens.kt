package com.example.littlelemon

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Little Lemon brand colours
private val LemonGreen = Color(0xFF495E57)
private val LemonYellow = Color(0xFFF4CE14)

// ---------- Common pieces ----------

@Composable
private fun ScreenFrame(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LemonGreen)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Little Lemon", color = LemonYellow, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Text("Chicago", color = Color.White, fontSize = 22.sp)
        Spacer(Modifier.height(24.dp))
        content()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun YellowButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            backgroundColor = LemonYellow,
            contentColor = Color.Black,
            disabledBackgroundColor = LemonYellow.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth().height(50.dp)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PickerField(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier.padding(vertical = 4.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .clickable { open = true }
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(if (selected.isEmpty()) label else selected, color = Color.Black)
            Text("▾", color = Color.Black)
        }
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
        Modifier.fillMaxWidth().clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, color = Color.White)
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = LemonYellow,
                unselectedColor = Color.White
            )
        )
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    required: Boolean,
    showError: Boolean,
    errorText: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    var hidden by remember { mutableStateOf(true) }
    val isError = showError && required && value.isBlank()
    Column(modifier.padding(vertical = 4.dp)) {
        TextField(
            value = value,
            onValueChange = onChange,
            label = { Text(if (required) "* $label" else label) },
            singleLine = singleLine,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation =
                if (isPassword && hidden) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                if (isPassword) {
                    Text(
                        if (hidden) "Show" else "Hide",
                        modifier = Modifier.clickable { hidden = !hidden }.padding(8.dp),
                        color = LemonGreen
                    )
                }
            },
            colors = TextFieldDefaults.textFieldColors(backgroundColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        )
        if (isError) {
            Text(errorText, color = LemonYellow, fontSize = 13.sp)
        }
    }
}

private fun nextSevenDays(): List<String> {
    val format = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
    val cal = Calendar.getInstance()
    return (0 until 7).map {
        val label = format.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        label
    }
}

// ---------- Screen 2: Table reservation ----------

@Composable
fun ReservationScreen(
    onNext: (date: String, time: String, diners: String, seating: String) -> Unit
) {
    val dates = remember { nextSevenDays() }
    val times = listOf("12:00 PM", "1:00 PM", "2:00 PM", "6:00 PM", "7:00 PM", "8:00 PM", "9:00 PM")
    val dinerOptions = (1..10).map { if (it == 1) "1 diner" else "$it diners" }
    val occasions = listOf("Birthday", "Anniversary", "Date night", "Business", "Other")

    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var diners by remember { mutableStateOf("") }
    var occasion by remember { mutableStateOf("") }
    var seating by remember { mutableStateOf("Standard") }

    ScreenFrame {
        SectionTitle("Find a table for any occasion")
        Row(Modifier.fillMaxWidth()) {
            PickerField("Date", dates, date, { date = it }, Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            PickerField("Time", times, time, { time = it }, Modifier.weight(1f))
        }
        PickerField("Number of Diners", dinerOptions, diners, { diners = it })
        PickerField("Occasion", occasions, occasion, { occasion = it })

        Spacer(Modifier.height(8.dp))
        SectionTitle("Seating options")
        RadioRow("Standard", seating == "Standard") { seating = "Standard" }
        RadioRow("Outside", seating == "Outside") { seating = "Outside" }

        Spacer(Modifier.height(24.dp))
        YellowButton(
            text = "Lets go",
            enabled = date.isNotEmpty() && time.isNotEmpty() && diners.isNotEmpty()
        ) { onNext(date, time, diners, seating) }
    }
}

// ---------- Screen 3: Customer details ----------

@Composable
fun CustomerDetailsScreen(onContinue: () -> Unit) {
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var request by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }

    val passwordShort = password.length < 6

    ScreenFrame {
        SectionTitle("Sign in to collect points")
        FormField("First name", first, { first = it }, true, tried, "First name is required")
        FormField("Last name", last, { last = it }, true, tried, "Last name is required")
        FormField(
            "Phone Number", phone, { phone = it }, true, tried,
            "Phone number is required", KeyboardType.Phone
        )
        FormField(
            "Email", email, { email = it }, true, tried,
            "Email is required", KeyboardType.Email
        )
        FormField(
            "Password", password, { password = it }, true, tried,
            "6-character password is all you need", KeyboardType.Password, isPassword = true
        )
        if (tried && password.isNotBlank() && passwordShort) {
            Text("Password must be at least 6 characters", color = LemonYellow, fontSize = 13.sp)
        }
        FormField(
            "Add a special request (optional)", request, { request = it }, false, false, "",
            singleLine = false, modifier = Modifier.height(110.dp)
        )

        Spacer(Modifier.height(24.dp))
        YellowButton("Continue") {
            tried = true
            val ok = first.isNotBlank() && last.isNotBlank() && phone.isNotBlank() &&
                email.isNotBlank() && !passwordShort
            if (ok) onContinue()
        }
    }
}

// ---------- Screen 4: Payment (optional) ----------

@Composable
fun PaymentScreen(bookingSummary: String, onBook: () -> Unit) {
    var card by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var byText by remember { mutableStateOf(false) }
    var byEmail by remember { mutableStateOf(true) }
    var tried by remember { mutableStateOf(false) }

    ScreenFrame {
        SectionTitle("Booking details")
        Text(bookingSummary, color = Color.White, modifier = Modifier.padding(bottom = 8.dp))

        SectionTitle("Credit Card details")
        FormField(
            "Card Number", card, { card = it }, true, tried,
            "Card number is required", KeyboardType.Number
        )
        FormField("First Name / Last Name", name, { name = it }, true, tried, "Name is required")
        Row(Modifier.fillMaxWidth()) {
            FormField(
                "Exp Date (MM/YYYY)", expiry, { expiry = it }, true, tried,
                "Required", KeyboardType.Number, modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FormField(
                "CVV", cvv, { cvv = it }, true, tried,
                "Required", KeyboardType.NumberPassword, modifier = Modifier.weight(0.6f)
            )
        }
        Text(
            "CVV is the 3 digits on the back of your card",
            color = Color.White,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(12.dp))
        RadioRow("Send me booking confirmation via text", byText) { byText = !byText }
        RadioRow("Send me booking confirmation via email", byEmail) { byEmail = !byEmail }

        Spacer(Modifier.height(24.dp))
        YellowButton("Book") {
            tried = true
            if (card.isNotBlank() && name.isNotBlank() && expiry.isNotBlank() && cvv.isNotBlank()) {
                onBook()
            }
        }
    }
}
