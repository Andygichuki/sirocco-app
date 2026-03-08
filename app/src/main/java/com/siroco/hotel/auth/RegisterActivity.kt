package com.siroco.hotel.auth

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityRegisterBinding
import com.siroco.hotel.ui.dashboard.AdminDashboardActivity
import com.siroco.hotel.ui.dashboard.UserDashboardActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            attemptRegistration()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }

    private fun attemptRegistration() {
        binding.tilFullName.error = null
        binding.tilUsername.error = null
        binding.tilEmail.error = null
        binding.tilPhone.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        val fullName = binding.etFullName.text.toString().trim()
        val username = binding.etUsername.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        var cancel = false
        var focusView: View? = null

        if (TextUtils.isEmpty(fullName)) {
            binding.tilFullName.error = "Full name required"
            focusView = binding.etFullName
            cancel = true
        }

        if (TextUtils.isEmpty(username)) {
            binding.tilUsername.error = "Username required"
            focusView = binding.etUsername
            cancel = true
        } else if (username.length < 3) {
            binding.tilUsername.error = "Username must be at least 3 characters"
            focusView = binding.etUsername
            cancel = true
        }

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.error = "Email required"
            focusView = binding.etEmail
            cancel = true
        } else if (!isEmailValid(email)) {
            binding.tilEmail.error = "Invalid email format"
            focusView = binding.etEmail
            cancel = true
        }

        if (TextUtils.isEmpty(phone)) {
            binding.tilPhone.error = "Phone number required"
            focusView = binding.etPhone
            cancel = true
        }

        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.error = "Password required"
            focusView = binding.etPassword
            cancel = true
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            focusView = binding.etPassword
            cancel = true
        }

        if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            focusView = binding.etConfirmPassword
            cancel = true
        }

        if (cancel) {
            focusView?.requestFocus()
        } else {
            // Check if username already exists
            checkUsernameAndRegister(fullName, username, email, phone, password)
        }
    }

    private fun isEmailValid(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun checkUsernameAndRegister(fullName: String, username: String, email: String, phone: String, password: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        db.collection("users")
            .whereEqualTo("username", username)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    performFirebaseRegistration(fullName, username, email, phone, password)
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    binding.tilUsername.error = "Username already taken"
                    binding.etUsername.requestFocus()
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.btnRegister.isEnabled = true
                Toast.makeText(this, "Error checking username", Toast.LENGTH_SHORT).show()
            }
    }

    private fun performFirebaseRegistration(fullName: String, username: String, email: String, phone: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: ""
                    saveUserToFirestore(userId, fullName, username, email, phone)
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", 
                        Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveUserToFirestore(userId: String, fullName: String, username: String, email: String, phone: String) {
        val isAdmin = email.contains("admin", ignoreCase = true)
        val userMap = hashMapOf(
            "id" to userId,
            "fullName" to fullName,
            "username" to username,
            "email" to email,
            "phoneNumber" to phone,
            "isAdmin" to isAdmin,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("users").document(userId)
            .set(userMap)
            .addOnSuccessListener {
                binding.progressBar.visibility = View.GONE
                
                // Save session in Preferences
                HotelApplication.prefs.saveUserSession(userId, isAdmin)
                
                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                
                // Redirect to Home (Dashboard)
                val intent = if (isAdmin) {
                    Intent(this, AdminDashboardActivity::class.java)
                } else {
                    Intent(this, UserDashboardActivity::class.java)
                }
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                binding.btnRegister.isEnabled = true
                Toast.makeText(this, "Failed to save user details: ${e.message}", 
                    Toast.LENGTH_LONG).show()
            }
    }
}