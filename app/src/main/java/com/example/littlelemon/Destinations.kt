package com.example.littlelemon

interface Destinations {
    val route: String
}

object Home : Destinations {
    override val route = "Home"
}

object DishDetails : Destinations {
    override val route = "Menu"
    const val argDishId = "dishId"
}

object Reservation : Destinations {
    override val route = "Reservation"
}

object Customer : Destinations {
    override val route = "Customer"
}

object Payment : Destinations {
    override val route = "Payment"
}
