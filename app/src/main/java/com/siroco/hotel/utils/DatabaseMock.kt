package com.siroco.hotel.utils

import com.siroco.hotel.R
import com.siroco.hotel.models.Booking
import com.siroco.hotel.models.User
import com.siroco.hotel.models.FeedPost
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdminAlert(
    val id: String = System.currentTimeMillis().toString(),
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    var isRead: Boolean = false
)

/**
 * A mock database to persist data during a single session.
 * In a real app, this would be replaced by Room or Firebase.
 */
object DatabaseMock {
    val users = mutableListOf<User>()
    
    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private val _alerts = MutableStateFlow<List<AdminAlert>>(emptyList())
    val alerts: StateFlow<List<AdminAlert>> = _alerts.asStateFlow()
    
    private val _feedPosts = MutableStateFlow<List<FeedPost>>(emptyList())
    val feedPosts: StateFlow<List<FeedPost>> = _feedPosts.asStateFlow()
    
    init {
        users.add(User(id = "user_001", fullName = "John Doe", email = "john@example.com", phoneNumber = "+1234567890"))
        users.add(User(id = "user_002", fullName = "Jane Smith", email = "jane@example.com", phoneNumber = "+0987654321"))
        
        addAlert("System started - Admin Dashboard active")

        val initialPosts = listOf(
            FeedPost(
                id = "1",
                authorName = "Siroco Hotel",
                authorImage = R.drawable.logo,
                imageResId = R.drawable.safari_bg,
                description = "Experience luxury in the heart of the savanna. Our newly renovated pool is now open!",
                likesCount = 1240,
                timeAgo = "2 HOURS AGO"
            ),
            FeedPost(
                id = "2",
                authorName = "Siroco Hotel",
                authorImage = R.drawable.logo,
                imageResId = R.drawable.safari_bg,
                description = "Our presidential suites offer the best sunset views you've ever seen.",
                likesCount = 856,
                timeAgo = "5 HOURS AGO"
            ),
            FeedPost(
                id = "3",
                authorName = "Siroco Hotel",
                authorImage = R.drawable.logo,
                imageResId = R.drawable.safari_bg,
                description = "Join us for a special dinner tonight at the Sunset Restaurant.",
                likesCount = 2100,
                timeAgo = "1 DAY AGO"
            )
        )
        _feedPosts.value = initialPosts
    }

    fun addBooking(booking: Booking, userName: String) {
        val current = _bookings.value.toMutableList()
        current.add(0, booking)
        _bookings.value = current
        addAlert("New Room Booking: $userName reserved room ${booking.roomId}")
    }

    fun addFoodOrder(userName: String, itemsCount: Int, total: Double) {
        addAlert("New Food Order: $userName ordered $itemsCount items (Total: $$total)")
    }

    fun addActivityBooking(userName: String, activityName: String) {
        addAlert("New Activity: $userName booked $activityName")
    }

    fun addFeedPost(post: FeedPost) {
        val current = _feedPosts.value.toMutableList()
        current.add(0, post)
        _feedPosts.value = current
    }

    private fun addAlert(message: String) {
        val current = _alerts.value.toMutableList()
        current.add(0, AdminAlert(message = message))
        _alerts.value = current
    }

    fun markAlertsAsRead() {
        val current = _alerts.value.map { it.copy(isRead = true) }
        _alerts.value = current
    }
}
