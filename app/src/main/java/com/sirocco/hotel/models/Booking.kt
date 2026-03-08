package com.sirocco.hotel.models

data class Booking(
    val id: String = "",
    val userId: String = "",
    val roomId: String = "",
    val checkInDate: Long = 0L,
    val checkOutDate: Long = 0L,
    val totalPrice: Double = 0.0,
    val status: String = "PENDING"
)