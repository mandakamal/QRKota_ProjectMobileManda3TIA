package com.qrkota.pekanbaru.pertemuan_10

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import pertemuan_10.TabAFragment
import pertemuan_10.TabBFragment
import pertemuan_10.TabCFragment

class TenthTabsAdapter(
    activity: FragmentActivity
) : FragmentStateAdapter(activity) {

    // Jumlah tab
    override fun getItemCount(): Int {
        return 2
    }

    // Menentukan Fragment berdasarkan tab
    override fun createFragment(position: Int): Fragment {

        return when (position) {

            0 -> TabAFragment()

            1 -> TabCFragment()

            else -> throw IllegalStateException(
                "Tab tidak ditemukan"
            )
        }
    }
}
