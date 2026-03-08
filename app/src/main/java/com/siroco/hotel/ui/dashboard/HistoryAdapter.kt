package com.siroco.hotel.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ItemBookingHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

sealed class HistoryItem {
    data class RoomBooking(
        val title: String,
        val date: Long,
        val details: String,
        val price: Double,
        val status: String
    ) : HistoryItem()

    data class Activity(
        val title: String,
        val date: Long,
        val details: String,
        val price: Double,
        val status: String
    ) : HistoryItem()

    data class FoodOrder(
        val title: String,
        val date: Long,
        val details: String,
        val price: Double,
        val status: String
    ) : HistoryItem()
}

class HistoryAdapter(
    private val items: List<HistoryItem>
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(val binding: ItemBookingHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemBookingHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = items[position]
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        with(holder.binding) {
            when (item) {
                is HistoryItem.RoomBooking -> {
                    tvTitle.text = item.title
                    tvDate.text = "Booked on: ${dateFormat.format(Date(item.date))}"
                    tvDetails.text = item.details
                    tvPrice.text = "Total: Ksh ${String.format("%,.0f", item.price)}"
                    updateStatusUI(tvStatus, item.status)
                }
                is HistoryItem.Activity -> {
                    tvTitle.text = item.title
                    tvDate.text = "Date: ${dateFormat.format(Date(item.date))}"
                    tvDetails.text = item.details
                    tvPrice.text = "Total: Ksh ${String.format("%,.0f", item.price)}"
                    updateStatusUI(tvStatus, item.status)
                }
                is HistoryItem.FoodOrder -> {
                    tvTitle.text = item.title
                    tvDate.text = "Ordered on: ${dateFormat.format(Date(item.date))}"
                    tvDetails.text = item.details
                    tvPrice.text = "Total: Ksh ${String.format("%,.0f", item.price)}"
                    updateStatusUI(tvStatus, item.status)
                }
            }
        }
    }

    private fun updateStatusUI(view: android.widget.TextView, status: String) {
        view.text = status
        val background = when (status.uppercase()) {
            "CONFIRMED", "COMPLETED" -> R.drawable.bg_status_confirmed
            "CANCELLED" -> R.drawable.bg_status_cancelled
            else -> R.drawable.bg_status_pending
        }
        view.setBackgroundResource(background)
    }

    override fun getItemCount(): Int = items.size
}
