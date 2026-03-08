package com.siroco.hotel.ui.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.MainActivity
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityAdminDashboardBinding
import com.siroco.hotel.models.FeedPost
import com.siroco.hotel.ui.admin.*
import com.siroco.hotel.services.FirestoreService
import com.siroco.hotel.utils.DatabaseMock
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private val firestoreService = FirestoreService()
    private var photoUri: Uri? = null
    private var tempPhotoFile: File? = null

    // For picking from gallery
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { 
            photoUri = it
            showPostUpdateDialog() 
        }
    }

    // For taking from camera
    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success) {
            showPostUpdateDialog() 
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupClickListeners()
        observeStats()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Admin Portal"
    }

    private fun setupClickListeners() {
        binding.cardManageUsers.setOnClickListener {
            startActivity(Intent(this, ManageUsersActivity::class.java))
        }

        binding.cardOnlineUsers.setOnClickListener {
            startActivity(Intent(this, ManageUsersActivity::class.java))
        }

        binding.cardManageRooms.setOnClickListener {
            startActivity(Intent(this, ManageRoomsActivity::class.java))
        }

        binding.cardManageActivities.setOnClickListener {
            startActivity(Intent(this, ManageActivitiesActivity::class.java))
        }

        binding.cardManageMenu.setOnClickListener {
            startActivity(Intent(this, ManageFoodMenuActivity::class.java))
        }

        binding.cardPostUpdate.setOnClickListener {
            showPostUpdateDialog()
        }
        
        binding.cardManagePosts.setOnClickListener {
            startActivity(Intent(this, ManagePostsActivity::class.java))
        }

        binding.cardManageBookings.setOnClickListener {
            startActivity(Intent(this, AdminMenuActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun observeStats() {
        lifecycleScope.launch {
            firestoreService.getAllUsersRealtime().collectLatest { users ->
                binding.tvRegisteredCount.text = users.size.toString()
                val onlineMock = if (users.isNotEmpty()) (users.size * 0.3).toInt().coerceAtLeast(1) else 0
                binding.tvOnlineCount.text = onlineMock.toString()
                
                binding.tvRegisteredCount.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100)
                    .withEndAction { binding.tvRegisteredCount.animate().scaleX(1.0f).scaleY(1.0f).start() }
                    .start()
            }
        }
    }

    private fun showPostUpdateDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_post_update, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val ivSelectedImage = dialogView.findViewById<android.widget.ImageView>(R.id.ivSelectedImage)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etDescription)
        val btnPost = dialogView.findViewById<MaterialButton>(R.id.btnPost)
        val cardSelectImage = dialogView.findViewById<View>(R.id.cardSelectImage)
        val tvPlaceholder = dialogView.findViewById<View>(R.id.tvPlaceholder)

        photoUri?.let {
            tvPlaceholder.visibility = View.GONE
            Glide.with(this).load(it).into(ivSelectedImage)
        }

        cardSelectImage.setOnClickListener {
            dialog.dismiss()
            showImagePickerOptions()
        }

        btnPost.setOnClickListener {
            val description = etDescription.text.toString()
            if (description.isBlank()) {
                etDescription.error = "Please add a description"
                return@setOnClickListener
            }

            if (photoUri == null) {
                Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newPost = FeedPost(
                authorName = "Hotel Admin",
                imageUrl = photoUri.toString(),
                description = description
            )
            DatabaseMock.addFeedPost(newPost)
            
            Toast.makeText(this, "Update posted successfully!", Toast.LENGTH_SHORT).show()
            photoUri = null
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showImagePickerOptions() {
        val options = arrayOf("Take Photo", "Choose from Gallery")
        AlertDialog.Builder(this)
            .setTitle("Select Image")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> startCamera()
                    1 -> pickImageLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun startCamera() {
        val photoFile = File(externalCacheDir, "temp_photo_${System.currentTimeMillis()}.jpg")
        tempPhotoFile = photoFile
        val uri: Uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", photoFile)
        photoUri = uri
        takePhotoLauncher.launch(uri)
    }

    private fun logout() {
        HotelApplication.prefs.clearUserSession()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
