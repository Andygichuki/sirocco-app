package com.siroco.hotel.services

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.siroco.hotel.models.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreService {

    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "FirestoreService"

    // ============ USER OPERATIONS ============

    suspend fun getUserDetails(userId: String): User? {
        return try {
            val doc = firestore.collection("users").document(userId).get().await()
            if (doc.exists()) {
                User(
                    id = doc.id,
                    fullName = doc.getString("fullName") ?: "",
                    username = doc.getString("username") ?: "",
                    email = doc.getString("email") ?: "",
                    phoneNumber = doc.getString("phoneNumber") ?: "",
                    profileImageUrl = doc.getString("profileImageUrl"),
                    isAdmin = doc.getBoolean("isAdmin") ?: false,
                    createdAt = doc.getLong("createdAt") ?: 0L
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user details", e)
            null
        }
    }

    suspend fun getEmailByUsername(username: String): String? {
        return try {
            val snapshot = firestore.collection("users")
                .whereEqualTo("username", username)
                .limit(1)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                snapshot.documents[0].getString("email")
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting email by username", e)
            null
        }
    }

    fun getAllUsersRealtime(): Flow<List<User>> = callbackFlow {
        val subscription = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val users = snapshot.documents.mapNotNull { doc ->
                        try {
                            User(
                                id = doc.id,
                                fullName = doc.getString("fullName") ?: "",
                                username = doc.getString("username") ?: "",
                                email = doc.getString("email") ?: "",
                                phoneNumber = doc.getString("phoneNumber") ?: "",
                                profileImageUrl = doc.getString("profileImageUrl"),
                                isAdmin = doc.getBoolean("isAdmin") ?: false,
                                createdAt = doc.getLong("createdAt") ?: 0L
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing user document", e)
                            null
                        }
                    }
                    trySend(users)
                }
            }
        awaitClose { subscription.remove() }
    }

    // ============ ROOM OPERATIONS ============

    suspend fun addRoom(room: Room): Boolean {
        return try {
            val roomData = hashMapOf(
                "roomNumber" to room.roomNumber,
                "type" to room.type.name,
                "pricePerNight" to room.pricePerNight,
                "capacity" to room.capacity,
                "description" to room.description,
                "amenities" to room.amenities,
                "imageUrls" to room.imageUrls,
                "isAvailable" to room.isAvailable
            )
            firestore.collection("rooms").add(roomData).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error adding room", e)
            false
        }
    }

    suspend fun getAllRooms(): List<Room> {
        return try {
            val snapshot = firestore.collection("rooms")
                .orderBy("roomNumber")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                parseRoom(doc)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting rooms", e)
            emptyList()
        }
    }

    fun getAllRoomsRealtime(): Flow<List<Room>> = callbackFlow {
        val subscription = firestore.collection("rooms")
            .orderBy("roomNumber")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error in getAllRoomsRealtime listener", error)
                    trySend(emptyList()) // Emit empty list on error to stop progress bars etc.
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val rooms = snapshot.documents.mapNotNull { doc ->
                        parseRoom(doc)
                    }
                    trySend(rooms)
                }
            }
        awaitClose { subscription.remove() }
    }

    private fun parseRoom(doc: com.google.firebase.firestore.DocumentSnapshot): Room? {
        return try {
            Room(
                id = doc.id,
                roomNumber = doc.getString("roomNumber") ?: "",
                type = try {
                    RoomType.valueOf(doc.getString("type") ?: "STANDARD")
                } catch (e: Exception) {
                    RoomType.STANDARD
                },
                pricePerNight = doc.getDouble("pricePerNight") ?: 0.0,
                capacity = (doc.getLong("capacity") ?: 2).toInt(),
                description = doc.getString("description") ?: "",
                amenities = doc.get("amenities") as? List<String> ?: listOf(),
                imageUrls = doc.get("imageUrls") as? List<String> ?: listOf(),
                isAvailable = doc.getBoolean("isAvailable") ?: true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing room document ${doc.id}", e)
            null
        }
    }

    suspend fun updateRoomAvailability(roomId: String, isAvailable: Boolean): Boolean {
        return try {
            firestore.collection("rooms").document(roomId)
                .update("isAvailable", isAvailable)
                .await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error updating room availability", e)
            false
        }
    }

    suspend fun deleteRoom(roomId: String): Boolean {
        return try {
            firestore.collection("rooms").document(roomId).delete().await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting room", e)
            false
        }
    }

    suspend fun getAvailableRooms(): List<Room> {
        return try {
            val snapshot = firestore.collection("rooms")
                .whereEqualTo("isAvailable", true)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                parseRoom(doc)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting available rooms", e)
            emptyList()
        }
    }

    suspend fun getRoomById(roomId: String): Room? {
        return try {
            val doc = firestore.collection("rooms").document(roomId).get().await()

            if (doc.exists()) {
                parseRoom(doc)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting room", e)
            null
        }
    }

    // ============ BOOKING OPERATIONS ============

    suspend fun createBooking(
        userId: String,
        roomId: String,
        checkInDate: Long,
        checkOutDate: Long,
        guests: Int,
        totalPrice: Double,
        specialRequests: String = ""
    ): String? {
        return try {
            val booking = hashMapOf(
                "userId" to userId,
                "roomId" to roomId,
                "checkInDate" to com.google.firebase.Timestamp(java.util.Date(checkInDate)),
                "checkOutDate" to com.google.firebase.Timestamp(java.util.Date(checkOutDate)),
                "guests" to guests,
                "totalPrice" to totalPrice,
                "status" to "CONFIRMED",
                "specialRequests" to specialRequests,
                "createdAt" to com.google.firebase.Timestamp.now()
            )

            val docRef = firestore.collection("bookings").add(booking).await()

            // Update room availability
            firestore.collection("rooms").document(roomId)
                .update("isAvailable", false)
                .await()

            docRef.id
        } catch (e: Exception) {
            Log.e(TAG, "Error creating booking", e)
            null
        }
    }

    suspend fun getUserBookings(userId: String): List<Booking> {
        return try {
            val snapshot = firestore.collection("bookings")
                .whereEqualTo("userId", userId)
                .orderBy("checkInDate", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    Booking(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        roomId = doc.getString("roomId") ?: "",
                        checkInDate = (doc.getTimestamp("checkInDate")?.toDate()?.time ?: 0),
                        checkOutDate = (doc.getTimestamp("checkOutDate")?.toDate()?.time ?: 0),
                        guests = (doc.getLong("guests") ?: 1).toInt(),
                        totalPrice = doc.getDouble("totalPrice") ?: 0.0,
                        status = try {
                            BookingStatus.valueOf(doc.getString("status") ?: "PENDING")
                        } catch (e: Exception) {
                            BookingStatus.PENDING
                        },
                        specialRequests = doc.getString("specialRequests")
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing booking document", e)
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user bookings", e)
            emptyList()
        }
    }

    suspend fun cancelBooking(bookingId: String, roomId: String): Boolean {
        return try {
            // Update booking status
            firestore.collection("bookings").document(bookingId)
                .update("status", "CANCELLED")
                .await()

            // Make room available again
            firestore.collection("rooms").document(roomId)
                .update("isAvailable", true)
                .await()

            true
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling booking", e)
            false
        }
    }

    // ============ ACTIVITIES OPERATIONS ============

    suspend fun addActivity(activity: Activity): Boolean {
        return try {
            val activityData = hashMapOf(
                "name" to activity.name,
                "description" to activity.description,
                "price" to activity.price,
                "duration" to activity.duration,
                "location" to activity.location,
                "imageUrl" to activity.imageUrl,
                "availableTimes" to activity.availableTimes,
                "includesPickup" to activity.includesPickup,
                "maxParticipants" to activity.maxParticipants
            )
            firestore.collection("activities").add(activityData).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error adding activity", e)
            false
        }
    }

    suspend fun getAllActivities(): List<Activity> {
        return try {
            val snapshot = firestore.collection("activities")
                .orderBy("price")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    Activity(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        description = doc.getString("description") ?: "",
                        price = doc.getDouble("price") ?: 0.0,
                        duration = doc.getString("duration") ?: "",
                        location = doc.getString("location") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: "",
                        availableTimes = doc.get("availableTimes") as? List<String> ?: listOf(),
                        includesPickup = doc.getBoolean("includesPickup") ?: false,
                        maxParticipants = (doc.getLong("maxParticipants") ?: 10).toInt()
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing activity document", e)
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting activities", e)
            emptyList()
        }
    }

    suspend fun bookActivity(booking: ActivityBooking): String? {
        return try {
            val data = hashMapOf(
                "userId" to booking.userId,
                "activityId" to booking.activityId,
                "activityName" to booking.activityName,
                "bookingDate" to com.google.firebase.Timestamp(java.util.Date(booking.bookingDate)),
                "timeSlot" to booking.timeSlot,
                "participants" to booking.participants,
                "totalPrice" to booking.totalPrice,
                "status" to booking.status,
                "createdAt" to com.google.firebase.Timestamp.now()
            )
            val docRef = firestore.collection("activity_bookings").add(data).await()
            docRef.id
        } catch (e: Exception) {
            Log.e(TAG, "Error booking activity", e)
            null
        }
    }

    suspend fun getUserActivityBookings(userId: String): List<ActivityBooking> {
        return try {
            val snapshot = firestore.collection("activity_bookings")
                .whereEqualTo("userId", userId)
                .orderBy("bookingDate", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                ActivityBooking(
                    id = doc.id,
                    userId = doc.getString("userId") ?: "",
                    activityId = doc.getString("activityId") ?: "",
                    activityName = doc.getString("activityName") ?: "",
                    bookingDate = doc.getTimestamp("bookingDate")?.toDate()?.time ?: 0L,
                    timeSlot = doc.getString("timeSlot") ?: "",
                    participants = (doc.getLong("participants") ?: 1).toInt(),
                    totalPrice = doc.getDouble("totalPrice") ?: 0.0,
                    status = doc.getString("status") ?: "PENDING",
                    createdAt = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user activity bookings", e)
            emptyList()
        }
    }

    // ============ FOOD OPERATIONS ============

    suspend fun addFoodItem(foodItem: FoodItem): Boolean {
        return try {
            val foodData = hashMapOf(
                "name" to foodItem.name,
                "description" to foodItem.description,
                "price" to foodItem.price,
                "category" to foodItem.category.name,
                "imageUrl" to foodItem.imageUrl,
                "isVegetarian" to foodItem.isVegetarian,
                "isSpicy" to foodItem.isSpicy,
                "preparationTime" to foodItem.preparationTime
            )
            firestore.collection("food").add(foodData).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error adding food item", e)
            false
        }
    }

    suspend fun getAllFoodItems(): List<FoodItem> {
        return try {
            val snapshot = firestore.collection("food")
                .orderBy("price")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    FoodItem(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        description = doc.getString("description") ?: "",
                        price = doc.getDouble("price") ?: 0.0,
                        category = try {
                            FoodCategory.valueOf(doc.getString("category") ?: "MAIN_COURSE")
                        } catch (e: Exception) {
                            FoodCategory.MAIN_COURSE
                        },
                        imageUrl = doc.getString("imageUrl") ?: "",
                        isVegetarian = doc.getBoolean("isVegetarian") ?: false,
                        isSpicy = doc.getBoolean("isSpicy") ?: false,
                        preparationTime = doc.getString("preparationTime") ?: "15 mins"
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing food document", e)
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting food items", e)
            emptyList()
        }
    }

    suspend fun placeFoodOrder(order: FoodOrder): String? {
        return try {
            val data = hashMapOf(
                "userId" to order.userId,
                "items" to order.items.map {
                    mapOf(
                        "foodItemId" to it.foodItemId,
                        "foodName" to it.foodName,
                        "quantity" to it.quantity,
                        "price" to it.price
                    )
                },
                "totalPrice" to order.totalPrice,
                "status" to order.status,
                "deliveryRoom" to order.deliveryRoom,
                "createdAt" to com.google.firebase.Timestamp.now()
            )
            val docRef = firestore.collection("food_orders").add(data).await()
            docRef.id
        } catch (e: Exception) {
            Log.e(TAG, "Error placing food order", e)
            null
        }
    }

    suspend fun getUserFoodOrders(userId: String): List<FoodOrder> {
        return try {
            val snapshot = firestore.collection("food_orders")
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val itemsList = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
                val items = itemsList.map {
                    OrderItem(
                        foodItemId = it["foodItemId"] as? String ?: "",
                        foodName = it["foodName"] as? String ?: "",
                        quantity = (it["quantity"] as? Long ?: 1).toInt(),
                        price = (it["price"] as? Double ?: 0.0)
                    )
                }
                FoodOrder(
                    id = doc.id,
                    userId = doc.getString("userId") ?: "",
                    items = items,
                    totalPrice = doc.getDouble("totalPrice") ?: 0.0,
                    status = doc.getString("status") ?: "PENDING",
                    deliveryRoom = doc.getString("deliveryRoom") ?: "",
                    createdAt = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user food orders", e)
            emptyList()
        }
    }

    // ============ ADMIN OPERATIONS ============

    suspend fun getAllBookings(): List<Booking> {
        return try {
            val snapshot = firestore.collection("bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    Booking(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        roomId = doc.getString("roomId") ?: "",
                        checkInDate = (doc.getTimestamp("checkInDate")?.toDate()?.time ?: 0),
                        checkOutDate = (doc.getTimestamp("checkOutDate")?.toDate()?.time ?: 0),
                        guests = (doc.getLong("guests") ?: 1).toInt(),
                        totalPrice = doc.getDouble("totalPrice") ?: 0.0,
                        status = try {
                            BookingStatus.valueOf(doc.getString("status") ?: "PENDING")
                        } catch (e: Exception) {
                            BookingStatus.PENDING
                        },
                        specialRequests = doc.getString("specialRequests")
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllActivityBookings(): List<ActivityBooking> {
        return try {
            val snapshot = firestore.collection("activity_bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                ActivityBooking(
                    id = doc.id,
                    userId = doc.getString("userId") ?: "",
                    activityId = doc.getString("activityId") ?: "",
                    activityName = doc.getString("activityName") ?: "",
                    bookingDate = doc.getTimestamp("bookingDate")?.toDate()?.time ?: 0L,
                    timeSlot = doc.getString("timeSlot") ?: "",
                    participants = (doc.getLong("participants") ?: 1).toInt(),
                    totalPrice = doc.getDouble("totalPrice") ?: 0.0,
                    status = doc.getString("status") ?: "PENDING",
                    createdAt = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllFoodOrders(): List<FoodOrder> {
        return try {
            val snapshot = firestore.collection("food_orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val itemsList = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
                val items = itemsList.map {
                    OrderItem(
                        foodItemId = it["foodItemId"] as? String ?: "",
                        foodName = it["foodName"] as? String ?: "",
                        quantity = (it["quantity"] as? Long ?: 1).toInt(),
                        price = (it["price"] as? Double ?: 0.0)
                    )
                }
                FoodOrder(
                    id = doc.id,
                    userId = doc.getString("userId") ?: "",
                    items = items,
                    totalPrice = doc.getDouble("totalPrice") ?: 0.0,
                    status = doc.getString("status") ?: "PENDING",
                    deliveryRoom = doc.getString("deliveryRoom") ?: "",
                    createdAt = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ============ SEEDING DATA ============
    
    suspend fun seedFirestoreData() {
        try {
            // Check if rooms already exist
            val roomsSnapshot = firestore.collection("rooms").limit(1).get().await()
            if (!roomsSnapshot.isEmpty) {
                Log.d(TAG, "Data already exists, skipping seed")
                return
            }

            Log.d(TAG, "Seeding Firestore data...")

            // Sample Rooms
            val rooms = listOf(
                mapOf(
                    "roomNumber" to "101",
                    "type" to "STANDARD",
                    "pricePerNight" to 150.0,
                    "capacity" to 2,
                    "description" to "Cozy standard room with garden view. Perfect for couples.",
                    "amenities" to listOf("WiFi", "TV", "AC", "Mini Bar"),
                    "imageUrls" to listOf("https://images.unsplash.com/photo-1611892440504-42a792e24d32"),
                    "isAvailable" to true
                ),
                mapOf(
                    "roomNumber" to "201",
                    "type" to "DELUXE",
                    "pricePerNight" to 250.0,
                    "capacity" to 3,
                    "description" to "Spacious deluxe room with ocean view and private balcony.",
                    "amenities" to listOf("WiFi", "TV", "AC", "Mini Bar", "Jacuzzi"),
                    "imageUrls" to listOf("https://images.unsplash.com/photo-1582719478250-c89cae4dc85b"),
                    "isAvailable" to true
                ),
                mapOf(
                    "roomNumber" to "301",
                    "type" to "SUITE",
                    "pricePerNight" to 400.0,
                    "capacity" to 4,
                    "description" to "Luxury suite with separate living area and panoramic ocean view.",
                    "amenities" to listOf("WiFi", "TV", "AC", "Mini Bar", "Jacuzzi", "Butler Service"),
                    "imageUrls" to listOf("https://images.unsplash.com/photo-1591088398332-8a77d399c80d"),
                    "isAvailable" to true
                )
            )
            
            // Sample Activities
            val activities = listOf(
                mapOf(
                    "name" to "Snorkeling Adventure",
                    "description" to "Explore beautiful coral reefs",
                    "price" to 75.0,
                    "duration" to "3 hours",
                    "location" to "North Beach",
                    "imageUrl" to "https://images.unsplash.com/photo-1544551763-47a0159f963f",
                    "availableTimes" to listOf("9:00 AM", "1:00 PM"),
                    "includesPickup" to true,
                    "maxParticipants" to 10
                ),
                mapOf(
                    "name" to "Sunset Cruise",
                    "description" to "Romantic sunset cruise with drinks",
                    "price" to 120.0,
                    "duration" to "2 hours",
                    "location" to "Marina",
                    "imageUrl" to "https://images.unsplash.com/photo-1534447677768-be436bb09401",
                    "availableTimes" to listOf("5:30 PM"),
                    "includesPickup" to true,
                    "maxParticipants" to 20
                )
            )
            
            // Sample Food Items
            val foodItems = listOf(
                mapOf(
                    "name" to "Grilled Salmon",
                    "description" to "Fresh Atlantic salmon with lemon butter sauce",
                    "price" to 24.99,
                    "category" to "MAIN_COURSE",
                    "imageUrl" to "https://images.unsplash.com/photo-1485921325833-c519f76c4927",
                    "isVegetarian" to false,
                    "isSpicy" to false,
                    "preparationTime" to "20 mins"
                ),
                mapOf(
                    "name" to "Caesar Salad",
                    "description" to "Fresh romaine lettuce with Caesar dressing",
                    "price" to 12.99,
                    "category" to "APPETIZER",
                    "imageUrl" to "https://images.unsplash.com/photo-1550304943-4f24f54ddde9",
                    "isVegetarian" to true,
                    "isSpicy" to false,
                    "preparationTime" to "10 mins"
                )
            )
            
            // Add to Firestore
            rooms.forEach { room ->
                firestore.collection("rooms").add(room).await()
            }
            
            activities.forEach { activity ->
                firestore.collection("activities").add(activity).await()
            }
            
            foodItems.forEach { food ->
                firestore.collection("food").add(food).await()
            }
            
            Log.d(TAG, "Seeding completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error seeding data", e)
        }
    }
}
