package com.siroco.hotel.ui.food

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.siroco.hotel.databinding.ItemFoodBinding
import com.siroco.hotel.models.FoodItem
import com.siroco.hotel.utils.toPrice

class FoodMenuAdapter(
    private val onItemClick: (FoodItem) -> Unit,
    private val onAddToCart: (FoodItem) -> Unit
) : RecyclerView.Adapter<FoodMenuAdapter.FoodViewHolder>() {

    private var foodItems = listOf<FoodItem>()

    fun submitList(newItems: List<FoodItem>) {
        foodItems = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FoodViewHolder(binding, onItemClick, onAddToCart)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        holder.bind(foodItems[position])
    }

    override fun getItemCount() = foodItems.size

    class FoodViewHolder(
        private val binding: ItemFoodBinding,
        private val onItemClick: (FoodItem) -> Unit,
        private val onAddToCart: (FoodItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(foodItem: FoodItem) {
            binding.apply {
                tvFoodName.text = foodItem.name
                tvFoodDescription.text = foodItem.description
                tvFoodPrice.text = foodItem.price.toPrice()
                tvPrepTime.text = "Prep time: ${foodItem.preparationTime}"
                tvCategory.text = foodItem.category.name

                Glide.with(root.context)
                    .load(foodItem.imageUrl)
                    .into(ivFoodImage)

                root.setOnClickListener {
                    onItemClick(foodItem)
                }

                btnOrderNow.setOnClickListener {
                    onAddToCart(foodItem)
                }
            }
        }
    }
}
