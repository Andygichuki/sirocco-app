package com.siroco.hotel.auth

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityLoginBinding
import com.siroco.hotel.ui.dashboard.AdminDashboardActivity
import com.siroco.hotel.ui.dashboard.UserDashboardActivity
import com.siroco.hotel.utils.bounceClick
import com.siroco.hotel.utils.fadeIn

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        setupClickListeners()
        applyAnimations()
    }

    private fun setupClickListeners() {
        binding.btnLogin.bounceClick {
            attemptLogin()
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun applyAnimations() {
        binding.tilEmail.fadeIn(600)
        binding.tilPassword.fadeIn(800)
        binding.btnLogin.fadeIn(1000)
    }

    private fun attemptLogin() {
        binding.tilEmail.error = null
        binding.tilPassword.error = null

        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        var cancel = false
        var focusView: View? = null

        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.error = "Password required"
            focusView = binding.etPassword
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

        if (cancel) {
            focusView?.requestFocus()
        } else {
            performFirebaseLogin(email, password)
        }
    }

    private fun isEmailValid(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun performFirebaseLogin(email: String, password: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true

                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val isAdmin = email.contains("admin", ignoreCase = true)
                    
                    user?.let {
                        HotelApplication.prefs.saveUserSession(it.uid, isAdmin)
                        
                        val intent = if (isAdmin) {
                            Intent(this, AdminDashboardActivity::class.java)
                        } else {
                            Intent(this, UserDashboardActivity::class.java)
                        }
                        
                        Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show()
                        startActivity(intent)
                        finish()
                    }
                } else {
                    Toast.makeText(this, "Authentication failed: ${task.exception?.message}", 
                        Toast.LENGTH_LONG).show()
                }
            }
    }
}
