package com.example.littlelemon

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun PhotoRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(painterResource(R.drawable.restaurant), "Restaurant",
            Modifier.weight(1f).height(120.dp), contentScale = ContentScale.Crop)
        Image(painterResource(R.drawable.chef), "Chef",
            Modifier.weight(1f).height(120.dp), contentScale = ContentScale.Crop)
    }
}
