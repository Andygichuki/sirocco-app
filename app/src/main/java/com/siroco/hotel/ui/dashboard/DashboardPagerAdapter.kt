package com.siroco.hotel.ui.dashboard

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class DashboardPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DashboardOverviewFragment()
            1 -> BookingsFragment()
            2 -> ActivitiesFragment()
            3 -> FoodOrdersFragment()
            4 -> ProfileFragment()
            else -> DashboardOverviewFragment()
        }
    }
}