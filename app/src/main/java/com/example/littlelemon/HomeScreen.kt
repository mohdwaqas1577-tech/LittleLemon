package com.example.littlelemon

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController

@Composable
fun HomeScreen(navController: NavHostController) {
    val context = LocalContext.current
    Column {
        TopAppBar()
        UpperPanel(onOrderClick = {
            Toast.makeText(context, "Order Take Away selected", Toast.LENGTH_SHORT).show()
        })
        LowerPanel(navController, DishRepository.dishes)
    }
}
