package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.siroco.hotel.databinding.ActivityManageUsersBinding
import com.siroco.hotel.services.FirestoreService
import com.siroco.hotel.ui.admin.UsersAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ManageUsersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageUsersBinding
    private val firestoreService = FirestoreService()
    private lateinit var usersAdapter: UsersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageUsersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        observeUsers()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Manage Users"
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        usersAdapter = UsersAdapter()
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@ManageUsersActivity)
            adapter = usersAdapter
        }
    }

    private fun observeUsers() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            firestoreService.getAllUsersRealtime().collectLatest { users ->
                binding.progressBar.visibility = View.GONE
                usersAdapter.submitList(users)
                
                if (users.isEmpty()) {
                    binding.tvEmptyState.visibility = View.VISIBLE
                } else {
                    binding.tvEmptyState.visibility = View.GONE
                }
            }
        }
    }
}