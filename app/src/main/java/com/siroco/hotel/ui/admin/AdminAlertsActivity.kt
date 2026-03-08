package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.siroco.hotel.databinding.ActivityAdminAlertsBinding
import com.siroco.hotel.databinding.ItemAdminAlertBinding
import com.siroco.hotel.utils.AdminAlert
import com.siroco.hotel.utils.DatabaseMock
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AdminAlertsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAlertsBinding
    private lateinit var alertsAdapter: AlertsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminAlertsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        observeAlerts()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "System Alerts"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        alertsAdapter = AlertsAdapter()
        binding.recyclerViewAlerts.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewAlerts.adapter = alertsAdapter
    }

    private fun observeAlerts() {
        lifecycleScope.launch {
            DatabaseMock.alerts.collectLatest { alerts ->
                if (alerts.isEmpty()) {
                    binding.tvNoAlerts.visibility = View.VISIBLE
                    binding.recyclerViewAlerts.visibility = View.GONE
                } else {
                    binding.tvNoAlerts.visibility = View.GONE
                    binding.recyclerViewAlerts.visibility = View.VISIBLE
                    alertsAdapter.submitList(alerts)
                }
            }
        }
        
        // Mark as read when viewing
        DatabaseMock.markAlertsAsRead()
    }

    class AlertsAdapter : ListAdapter<AdminAlert, AlertsAdapter.AlertViewHolder>(AlertDiffCallback()) {

        class AlertViewHolder(private val binding: ItemAdminAlertBinding) :
            RecyclerView.ViewHolder(binding.root) {
            
            private val sdf = SimpleDateFormat("HH:mm:ss dd MMM", Locale.getDefault())

            fun bind(alert: AdminAlert) {
                binding.tvAlertMessage.text = alert.message
                binding.tvAlertTime.text = sdf.format(Date(alert.timestamp))
                
                // Visual indicator for unread (though we mark all as read in this screen)
                binding.root.alpha = if (alert.isRead) 0.8f else 1.0f
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
            val binding = ItemAdminAlertBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return AlertViewHolder(binding)
        }

        override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class AlertDiffCallback : DiffUtil.ItemCallback<AdminAlert>() {
        override fun areItemsTheSame(oldItem: AdminAlert, newItem: AdminAlert): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AdminAlert, newItem: AdminAlert): Boolean {
            return oldItem == newItem
        }
    }
}