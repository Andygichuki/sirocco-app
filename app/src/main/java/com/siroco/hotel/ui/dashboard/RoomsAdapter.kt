package com.siroco.hotel.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ItemRoomBinding
import com.siroco.hotel.models.Room

class RoomsAdapter(
    private val rooms: List<Room>,
    private val onBookClicked: (Room) -> Unit
) : RecyclerView.Adapter<RoomsAdapter.RoomViewHolder>() {

    class RoomViewHolder(val binding: ItemRoomBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val binding = ItemRoomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RoomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = rooms[position]
        with(holder.binding) {
            tvRoomType.text = room.type.name
            tvRoomNumber.text = "Room ${room.roomNumber}"
            tvPrice.text = "Ksh ${String.format("%,.0f", room.pricePerNight)} / night"
            tvDescription.text = room.description
            tvCapacity.text = "Max ${room.capacity} Guests"
            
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

            btnBookRoom.setOnClickListener {
                onBookClicked(room)
            }
        }
    }

    override fun getItemCount(): Int = rooms.size
}