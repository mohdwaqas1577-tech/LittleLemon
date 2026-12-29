package com.example.littlelemon

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

private val categories = linkedMapOf(
    "Lunch" to listOf(1, 3),
    "Mains" to listOf(4, 5, 6),
    "Desserts" to listOf(2),
    "A La Carte" to listOf(1, 2, 3, 4, 5, 6),
    "Specials" to listOf(4)
)

@Composable
fun LowerPanel(navController: NavHostController, dishes: List<Dish> = listOf()) {
    var selected by remember { mutableStateOf("") }
    val ids = categories[selected]
    val shown = if (ids == null) dishes else dishes.filter { it.id in ids }
    Column {
        Text("ORDER FOR DELIVERY!", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(12.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.keys.forEach { name ->
                val active = name == selected
                Text(
                    name,
                    color = if (active) Color.White else LemonGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) LemonGreen else Color(0xFFEDEFEE))
                        .clickable { selected = if (active) "" else name }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
        Divider(modifier = Modifier.padding(12.dp))
        LazyColumn {
            itemsIndexed(shown) { _, dish ->
                MenuDish(navController, dish)
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun MenuDish(navController: NavHostController? = null, dish: Dish) {
    Card(onClick = { navController?.navigate(DishDetails.route + "/${dish.id}") }, elevation = 0.dp) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(dish.name, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(dish.description, fontSize = 14.sp, color = Color.Gray, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(vertical = 5.dp))
                Text("$${dish.price}", fontWeight = FontWeight.Bold, color = LemonGreen)
            }
            Image(
                painter = painterResource(id = dish.imageResource),
                contentDescription = dish.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(80.dp)
            )
        }
    }
    Divider(modifier = Modifier.padding(horizontal = 12.dp))
}
