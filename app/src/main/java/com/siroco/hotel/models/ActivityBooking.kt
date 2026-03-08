package com.siroco.hotel.models

data class ActivityBooking(
    val id: String = "",
    val userId: String = "",
    val activityId: String = "",
    val activityName: String = "",
    val bookingDate: Long = 0L,
    val timeSlot: String = "",
    val participants: Int = 1,
    val totalPrice: Double = 0.0,
    val status: String = "PENDING",
    val createdAt: Long = System.currentTimeMillis()
)
