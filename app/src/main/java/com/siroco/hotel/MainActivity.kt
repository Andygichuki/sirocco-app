package com.siroco.hotel

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.siroco.hotel.auth.LoginActivity
import com.siroco.hotel.auth.RegisterActivity
import com.siroco.hotel.databinding.ActivityMainBinding
import com.siroco.hotel.services.FirestoreService
import com.siroco.hotel.ui.dashboard.AdminDashboardActivity
import com.siroco.hotel.ui.dashboard.UserDashboardActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val firestoreService = FirestoreService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupAnimations()
        setupClickListeners()
        
        // Detailed Firebase Diagnostic
        runFirebaseDiagnostics()

        checkUserSession()
        
        // Seed data if needed
        lifecycleScope.launch {
            try {
                firestoreService.seedFirestoreData()
            } catch (e: Exception) {
                Log.e("FirebaseTest", "Seed failed: ${e.message}")
            }
        }
    }

    private fun runFirebaseDiagnostics() {
        val app = FirebaseApp.getInstance()
        val options = app.options
        Log.d("FirebaseTest", "--- Firebase Diagnostic ---")
        Log.d("FirebaseTest", "Project ID: ${options.projectId}")
        Log.d("FirebaseTest", "Application ID: ${options.applicationId}")
        Log.d("FirebaseTest", "GCM Sender ID: ${options.gcmSenderId}")
        
        val db = FirebaseFirestore.getInstance()
        Log.d("FirebaseTest", "Attempting connection to Firestore...")
        
        db.collection("_diagnostics_").document("test").set(mapOf("time" to System.currentTimeMillis()))
            .addOnSuccessListener {
                Log.d("FirebaseTest", "✅ Firestore connection successful!")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseTest", "❌ Firestore connection failed: ${e.message}")
                if (e.message?.contains("NOT_FOUND") == true) {
                    Log.e("FirebaseTest", "FATAL: Database (default) not found. This usually means Firestore is not created in the console for project ${options.projectId}")
                }
            }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Siroco Hotel"
    }

    private fun setupAnimations() {
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        binding.logo.startAnimation(fadeIn)
        binding.welcomeText.startAnimation(slideUp)
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun checkUserSession() {
        if (HotelApplication.prefs.isLoggedIn()) {
            val intent = if (HotelApplication.prefs.isAdmin()) {
                Intent(this, AdminDashboardActivity::class.java)
            } else {
                Intent(this, UserDashboardActivity::class.java)
            }
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        @Suppress("DEPRECATION")
        super.onBackPressed()
        moveTaskToBack(true)
    }
}
