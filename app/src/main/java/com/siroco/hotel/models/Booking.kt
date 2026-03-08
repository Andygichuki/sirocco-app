package com.siroco.hotel.models

enum class BookingStatus {
    PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED
}

data class Booking(
    val id: String,
    val userId: String,
    val roomId: String,
    val checkInDate: Long,
    val checkOutDate: Long,
    val guests: Int,
    val totalPrice: Double,
    val status: BookingStatus,
    val specialRequests: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)