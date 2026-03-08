package com.siroco.hotel.models

import android.net.Uri

data class FeedPost(
    val id: String = System.currentTimeMillis().toString(),
    val authorName: String,
    val authorImage: Int? = null,
    val imageUrl: String? = null, // For local URI or URL
    val imageResId: Int? = null,  // For backward compatibility with res IDs
    val description: String,
    val likesCount: Int = 0,
    val timeAgo: String = "Just now",
    val isLiked: Boolean = false
)