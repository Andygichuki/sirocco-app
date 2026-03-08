package com.siroco.hotel.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ItemActivityBinding
import com.siroco.hotel.models.Activity

class ActivitiesAdapter(
    private val activities: List<Activity>,
    private val onBookClicked: (Activity) -> Unit
) : RecyclerView.Adapter<ActivitiesAdapter.ActivityViewHolder>() {

    class ActivityViewHolder(val binding: ItemActivityBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val binding = ItemActivityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ActivityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        val activity = activities[position]
        with(holder.binding) {
            tvActivityName.text = activity.name
            tvActivityLocation.text = activity.location
            tvActivityDescription.text = activity.description
            tvActivityDuration.text = "Duration: ${activity.duration}"
            tvActivityPrice.text = "Ksh ${activity.price}"
            
            ivActivityImage.setImageResource(R.drawable.safari_bg)

            btnBookActivity.setOnClickListener {
                onBookClicked(activity)
            }
        }
    }

    override fun getItemCount(): Int = activities.size
}