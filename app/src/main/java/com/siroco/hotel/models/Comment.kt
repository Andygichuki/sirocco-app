package com.siroco.hotel.models

data class Comment(
    val id: String = System.currentTimeMillis().toString(),
    val postId: String,
    val userId: String,
    val userName: String,
    val userProfileImage: String? = null,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)