package com.siroco.hotel.ui.activities

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.siroco.hotel.databinding.ItemActivityBinding
import com.siroco.hotel.models.Activity
import com.siroco.hotel.utils.loadImage
import com.siroco.hotel.utils.toPrice

class ActivitiesAdapter(
    private val onItemClick: (Activity) -> Unit
) : RecyclerView.Adapter<ActivitiesAdapter.ActivityViewHolder>() {

    private var activities = listOf<Activity>()

    fun submitList(newActivities: List<Activity>) {
        activities = newActivities
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val binding = ItemActivityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ActivityViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        holder.bind(activities[position])
    }

    override fun getItemCount() = activities.size

    class ActivityViewHolder(
        private val binding: ItemActivityBinding,
        private val onItemClick: (Activity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(activity: Activity) {
            binding.apply {
                tvActivityName.text = activity.name
                tvActivityDescription.text = activity.description
                tvActivityDuration.text = "Duration: ${activity.duration}"
                tvActivityLocation.text = "Location: ${activity.location}"
                tvActivityPrice.text = activity.price.toPrice()
                ivActivityImage.loadImage(activity.imageUrl)

                if (activity.includesPickup) {
                    tvPickup.text = "✓ Pickup Included"
                    tvPickup.visibility = ViewGroup.VISIBLE
                } else {
                    tvPickup.visibility = ViewGroup.GONE
                }

                root.setOnClickListener {
                    onItemClick(activity)
                }
            }
        }
    }
}
