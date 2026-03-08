package com.siroco.hotel.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.siroco.hotel.databinding.FragmentFoodOrdersBinding
import com.siroco.hotel.models.FoodCategory
import com.siroco.hotel.models.FoodItem

class FoodOrdersFragment : Fragment() {

    private var _binding: FragmentFoodOrdersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFoodOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupQuizineList()
    }

    private fun setupQuizineList() {
        val menuItems = listOf(
            FoodItem(
                "1", "Savanna Beef Fillet", "Prime aged beef served with seasonal vegetables and red wine reduction.",
                2500.0, FoodCategory.MAIN_COURSE, "", false, false, "25 mins"
            ),
            FoodItem(
                "2", "Truffle Mushroom Risotto", "Creamy arborio rice with wild mushrooms and truffle oil.",
                1800.0, FoodCategory.MAIN_COURSE, "", true, false, "20 mins"
            ),
            FoodItem(
                "3", "Classic Caesar Salad", "Fresh romaine lettuce, croutons, and parmesan with Caesar dressing.",
                1200.0, FoodCategory.APPETIZER, "", false, false, "10 mins"
            ),
            FoodItem(
                "4", "Chocolate Lava Cake", "Warm chocolate cake with a molten center, served with vanilla gelato.",
                950.0, FoodCategory.DESSERT, "", true, false, "15 mins"
            )
        )

        binding.rvQuizine.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = QuizineAdapter(menuItems) { item ->
                Toast.makeText(requireContext(), "Your order for ${item.name} has been sent to the Quizine!", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}