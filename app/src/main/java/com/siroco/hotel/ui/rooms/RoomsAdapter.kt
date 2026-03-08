package com.siroco.hotel.ui.rooms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ItemRoomBinding
import com.siroco.hotel.models.Room
import com.siroco.hotel.utils.toPrice

class RoomsAdapter(
    private val onItemClick: (Room) -> Unit
) : RecyclerView.Adapter<RoomsAdapter.RoomViewHolder>() {

    private var rooms = listOf<Room>()

    fun submitList(newRooms: List<Room>) {
        rooms = newRooms
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val binding = ItemRoomBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RoomViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        holder.bind(rooms[position])
    }

    override fun getItemCount() = rooms.size

    class RoomViewHolder(
        private val binding: ItemRoomBinding,
        private val onItemClick: (Room) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(room: Room) {
            binding.apply {
                tvRoomType.text = room.type.name
                tvRoomNumber.text = "Room ${room.roomNumber}"
                tvPrice.text = "${room.pricePerNight.toPrice()} / night"
                tvDescription.text = room.description
                tvCapacity.text = "Max ${room.capacity} guests"

                // Load image using Glide
                val imageUrl = room.imageUrls.firstOrNull()
                if (!imageUrl.isNullOrEmpty()) {
                    Glide.with(ivRoomImage.context)
                        .load(imageUrl)
                        .placeholder(R.drawable.safari_bg)
                        .error(R.drawable.safari_bg)
                        .into(ivRoomImage)
                } else {
                    ivRoomImage.setImageResource(R.drawable.safari_bg)
                }

                // Set availability badge
                if (room.isAvailable) {
                    tvAvailability.text = "Available"
                    tvAvailability.setBackgroundColor(
                        root.context.getColor(android.R.color.holo_green_light)
                    )
                } else {
                    tvAvailability.text = "Booked"
                    tvAvailability.setBackgroundColor(
                        root.context.getColor(android.R.color.holo_red_light)
                    )
                }
                tvAvailability.visibility = View.VISIBLE

                root.setOnClickListener {
                    onItemClick(room)
                }
            }
        }
    }
}