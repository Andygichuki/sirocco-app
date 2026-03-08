package com.siroco.hotel.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.siroco.hotel.databinding.ItemManageRoomBinding
import com.siroco.hotel.models.Room
import com.siroco.hotel.utils.toPrice

class ManageRoomsAdapter(
    private val onAvailabilityChanged: (Room, Boolean) -> Unit,
    private val onDeleteClicked: (Room) -> Unit
) : ListAdapter<Room, ManageRoomsAdapter.RoomViewHolder>(RoomDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val binding = ItemManageRoomBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RoomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RoomViewHolder(private val binding: ItemManageRoomBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(room: Room) {
            binding.apply {
                tvRoomNumber.text = "Room ${room.roomNumber}"
                tvRoomType.text = room.type.name
                tvPrice.text = "${room.pricePerNight.toPrice()} / night"
                
                // Set initial switch state without triggering listener
                switchAvailability.setOnCheckedChangeListener(null)
                switchAvailability.isChecked = room.isAvailable
                
                updateStatusText(room.isAvailable)

                switchAvailability.setOnCheckedChangeListener { _, isChecked ->
                    updateStatusText(isChecked)
                    onAvailabilityChanged(room, isChecked)
                }

                btnDeleteRoom.setOnClickListener {
                    onDeleteClicked(room)
                }
            }
        }

        private fun updateStatusText(isAvailable: Boolean) {
            binding.tvStatus.apply {
                text = if (isAvailable) "AVAILABLE" else "BOOKED"
                setTextColor(if (isAvailable) 
                    context.getColor(android.R.color.holo_green_dark) 
                    else context.getColor(android.R.color.holo_red_dark))
            }
        }
    }

    class RoomDiffCallback : DiffUtil.ItemCallback<Room>() {
        override fun areItemsTheSame(oldItem: Room, newItem: Room): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Room, newItem: Room): Boolean = oldItem == newItem
    }
}