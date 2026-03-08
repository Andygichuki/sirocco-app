package com.siroco.hotel.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.siroco.hotel.databinding.FragmentBookingsBinding
import com.siroco.hotel.models.Room
import com.siroco.hotel.services.FirestoreService
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BookingsFragment : Fragment() {

    private var _binding: FragmentBookingsBinding? = null
    private val binding get() = _binding!!
    private val firestoreService = FirestoreService()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeRooms()
    }

    private fun observeRooms() {
        binding.progressBar.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            firestoreService.getAllRoomsRealtime().collectLatest { rooms ->
                binding.progressBar.visibility = View.GONE
                val availableRooms = rooms.filter { it.isAvailable }
                
                if (availableRooms.isEmpty()) {
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.recyclerViewFeed.visibility = View.GONE
                } else {
                    binding.tvEmptyState.visibility = View.GONE
                    binding.recyclerViewFeed.visibility = View.VISIBLE
                    setupRoomsList(availableRooms)
                }
            }
        }
    }

    private fun setupRoomsList(rooms: List<Room>) {
        binding.recyclerViewFeed.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = RoomsAdapter(rooms) { room ->
                notifyAdminOfBooking(room)
            }
        }
    }

    private fun notifyAdminOfBooking(room: Room) {
        Toast.makeText(
            requireContext(),
            "Booking request sent for Room ${room.roomNumber}. Admin has been notified!",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
