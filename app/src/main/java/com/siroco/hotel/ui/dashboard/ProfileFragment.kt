package com.siroco.hotel.ui.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.R
import com.siroco.hotel.databinding.FragmentProfileBinding
import com.siroco.hotel.services.FirestoreService
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val firestoreService = FirestoreService()

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            updateProfileImage(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserProfile()
        setupClickListeners()
    }

    private fun loadUserProfile() {
        val userId = HotelApplication.prefs.getUserId() ?: return
        
        lifecycleScope.launch {
            val user = firestoreService.getUserDetails(userId)
            user?.let {
                binding.tvFullName.text = it.fullName
                binding.tvEmail.text = it.email
                binding.tvPhone.text = it.phoneNumber
                
                // You can add logic for member since date if stored in Firestore
                // binding.tvMemberSince.text = "Member since: ${it.createdAt}"
                
                Glide.with(this@ProfileFragment)
                    .load(it.profileImageUrl ?: R.drawable.ic_profile)
                    .circleCrop()
                    .placeholder(R.drawable.ic_profile)
                    .into(binding.ivProfilePicture)
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabEditPhoto.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnMyHistory.setOnClickListener {
            startActivity(Intent(requireContext(), MyHistoryActivity::class.java))
        }

        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(requireContext(), "Edit Profile clicked", Toast.LENGTH_SHORT).show()
        }

        binding.btnChangePassword.setOnClickListener {
            Toast.makeText(requireContext(), "Change Password clicked", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateProfileImage(uri: Uri) {
        Glide.with(this)
            .load(uri)
            .circleCrop()
            .placeholder(R.drawable.ic_profile)
            .into(binding.ivProfilePicture)
            
        Toast.makeText(requireContext(), "Profile picture updated!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
