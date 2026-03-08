package com.siroco.hotel.models

data class User(
    val id: String,
    val fullName: String,
    val username: String = "",
    val email: String,
    val phoneNumber: String,
    val profileImageUrl: String? = null,
    val isAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)