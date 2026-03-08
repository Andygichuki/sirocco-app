package com.siroco.hotel.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.siroco.hotel.databinding.FragmentActivitiesBinding
import com.siroco.hotel.models.Activity

class ActivitiesFragment : Fragment() {

    private var _binding: FragmentActivitiesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActivitiesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupActivitiesList()
    }

    private fun setupActivitiesList() {
        val activities = listOf(
            Activity(
                "1", "Morning Game Drive", "Explore the savanna at dawn when predators are most active.",
                5000.0, "3 Hours", "Main Entrance", "", emptyList(), true, 10
            ),
            Activity(
                "2", "Hot Air Balloon Safari", "A breathtaking view of the Serengeti from above followed by a champagne breakfast.",
                45000.0, "4 Hours", "Balloon Launch Pad", "", emptyList(), true, 12
            ),
            Activity(
                "3", "Maasai Village Visit", "Immerse yourself in the rich culture and traditions of the Maasai people.",
                3000.0, "2 Hours", "Village Gate", "", emptyList(), false, 20
            )
        )

        binding.rvActivities.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = ActivitiesAdapter(activities) { activity ->
                Toast.makeText(requireContext(), "Booking request for ${activity.name} sent to admin!", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}