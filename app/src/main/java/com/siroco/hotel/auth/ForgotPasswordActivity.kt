package com.siroco.hotel.auth

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.siroco.hotel.databinding.ActivityForgotPasswordBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnReset.setOnClickListener {
            attemptReset()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun attemptReset() {
        binding.tilEmail.error = null

        val email = binding.etEmail.text.toString().trim()

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.error = "Email required"
            binding.etEmail.requestFocus()
        } else if (!isEmailValid(email)) {
            binding.tilEmail.error = "Invalid email format"
            binding.etEmail.requestFocus()
        } else {
            performReset(email)
        }
    }

    private fun isEmailValid(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun performReset(email: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnReset.isEnabled = false

        lifecycleScope.launch {
            delay(1500)
            Toast.makeText(this@ForgotPasswordActivity,
                "Password reset link sent to $email", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}