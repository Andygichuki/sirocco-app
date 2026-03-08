package com.siroco.hotel.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ItemFoodBinding
import com.siroco.hotel.models.FoodItem

class QuizineAdapter(
    private val foodItems: List<FoodItem>,
    private val onOrderClicked: (FoodItem) -> Unit
) : RecyclerView.Adapter<QuizineAdapter.FoodViewHolder>() {

    class FoodViewHolder(val binding: ItemFoodBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val item = foodItems[position]
        with(holder.binding) {
            tvFoodName.text = item.name
            tvFoodPrice.text = "Ksh ${item.price}"
            tvFoodDescription.text = item.description
            tvPrepTime.text = item.preparationTime
            tvCategory.text = item.category.name
            
            ivFoodImage.setImageResource(R.drawable.safari_bg)

            btnOrderNow.setOnClickListener {
                onOrderClicked(item)
            }
        }
    }

    override fun getItemCount(): Int = foodItems.size
}