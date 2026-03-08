package com.siroco.hotel.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.MainActivity
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityUserDashboardBinding
import com.siroco.hotel.services.FirestoreService
import kotlinx.coroutines.launch

class UserDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserDashboardBinding
    private lateinit var dashboardAdapter: DashboardPagerAdapter
    private val firestoreService = FirestoreService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupViewPager()
        setupBottomNavigation()
        loadUserData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Siroco Hotel"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_arrow_back)
    }

    private fun setupViewPager() {
        dashboardAdapter = DashboardPagerAdapter(this)
        binding.viewPager.adapter = dashboardAdapter
        binding.viewPager.isUserInputEnabled = false // Disable swiping to sync better with BottomNav

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNavigation.menu.getItem(position).isChecked = true
                updateToolbarTitle(position)
            }
        })
    }

    private fun updateToolbarTitle(position: Int) {
        val title = when (position) {
            0 -> "Home"
            1 -> "My Bookings"
            2 -> "Activities"
            3 -> "Quizine"
            4 -> "My Profile"
            else -> "Siroco Hotel"
        }
        supportActionBar?.title = title
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    binding.viewPager.currentItem = 0
                    true
                }
                R.id.nav_bookings -> {
                    binding.viewPager.currentItem = 1
                    true
                }
                R.id.nav_activities -> {
                    binding.viewPager.currentItem = 2
                    true
                }
                R.id.nav_quizine -> {
                    binding.viewPager.currentItem = 3
                    true
                }
                R.id.nav_profile -> {
                    binding.viewPager.currentItem = 4
                    true
                }
                else -> false
            }
        }
    }

    private fun loadUserData() {
        val userId = HotelApplication.prefs.getUserId() ?: return
        
        lifecycleScope.launch {
            val user = firestoreService.getUserDetails(userId)
            user?.let {
                binding.tvUserDisplayName.text = it.fullName
                binding.tvUserName.text = "Welcome back,"
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun logout() {
        HotelApplication.prefs.clearUserSession()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
    }
}