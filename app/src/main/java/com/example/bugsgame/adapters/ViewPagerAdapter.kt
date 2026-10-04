package com.example.bugsgame.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.bugsgame.fragments.AuthorsFragment
import com.example.bugsgame.fragments.GameFragment
import com.example.bugsgame.fragments.RegistrationFragment
import com.example.bugsgame.fragments.RulesFragment
import com.example.bugsgame.fragments.SettingsFragment

class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> RegistrationFragment()
            1 -> GameFragment()
            2 -> RulesFragment()
            3 -> AuthorsFragment()
            4 -> SettingsFragment()
            else -> RegistrationFragment()
        }
    }
}