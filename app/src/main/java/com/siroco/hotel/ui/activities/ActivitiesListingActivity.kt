package com.siroco.hotel.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.siroco.hotel.databinding.ActivityActivitiesListingBinding
import com.siroco.hotel.models.Activity

class ActivitiesListingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActivitiesListingBinding
    private lateinit var activitiesAdapter: ActivitiesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActivitiesListingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        loadActivities()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Hotel Activities"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        activitiesAdapter = ActivitiesAdapter { activity ->
            val intent = Intent(this, ActivityScheduleActivity::class.java).apply {
                putExtra("activity_id", activity.id)
                putExtra("activity_name", activity.name)
                putExtra("activity_price", activity.price)
                putExtra("activity_duration", activity.duration)
                putExtra("activity_location", activity.location)
                putExtra("activity_description", activity.description)
                putStringArrayListExtra("available_times", ArrayList(activity.availableTimes))
                putExtra("includes_pickup", activity.includesPickup)
            }
            startActivity(intent)
        }

        binding.recyclerViewActivities.apply {
            layoutManager = LinearLayoutManager(this@ActivitiesListingActivity)
            adapter = activitiesAdapter
        }
    }

    private fun loadActivities() {
        val activities = getSampleActivities()
        activitiesAdapter.submitList(activities)
        binding.tvNoResults.visibility = if (activities.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun getSampleActivities(): List<Activity> {
        return listOf(
            Activity(
                id = "1",
                name = "Snorkeling Adventure",
                description = "Explore the beautiful coral reefs with our expert guides. All equipment provided.",
                price = 75.0,
                duration = "3 hours",
                location = "North Beach",
                imageUrl = "snorkeling.jpg",
                availableTimes = listOf("9:00 AM", "1:00 PM"),
                includesPickup = true,
                maxParticipants = 10
            ),
            Activity(
                id = "2",
                name = "Sunset Cruise",
                description = "Enjoy a romantic sunset cruise with drinks and appetizers included.",
                price = 120.0,
                duration = "2 hours",
                location = "Marina",
                imageUrl = "sunset.jpg",
                availableTimes = listOf("5:30 PM"),
                includesPickup = true,
                maxParticipants = 20
            ),
            Activity(
                id = "3",
                name = "Cooking Class",
                description = "Learn to cook local dishes with our master chef. Includes lunch.",
                price = 65.0,
                duration = "4 hours",
                location = "Hotel Kitchen",
                imageUrl = "cooking.jpg",
                availableTimes = listOf("10:00 AM", "3:00 PM"),
                includesPickup = false,
                maxParticipants = 8
            ),
            Activity(
                id = "4",
                name = "Yoga on the Beach",
                description = "Morning yoga session on the beach. All levels welcome.",
                price = 25.0,
                duration = "1 hour",
                location = "South Beach",
                imageUrl = "yoga.jpg",
                availableTimes = listOf("7:00 AM", "8:30 AM"),
                includesPickup = false,
                maxParticipants = 15
            )
        )
    }
}