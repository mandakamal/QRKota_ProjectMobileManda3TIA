package com.qrkota.pekanbaru.pertemuan_10

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.tabs.TabLayoutMediator
import com.qrkota.pekanbaru.R
import com.qrkota.pekanbaru.data.FacilityRepository
import com.qrkota.pekanbaru.databinding.ActivityTenthBinding

class TenthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTenthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTenthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mengatur Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Panduan & fasilitas"

        // Tombol kembali
        binding.toolbar.setNavigationIcon(R.drawable.ic_back)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Memasang adapter ke ViewPager2
        binding.viewPager.adapter = TenthTabsAdapter(this)

        // Menghubungkan TabLayout dengan ViewPager2
        TabLayoutMediator(
            binding.tabLayout,
            binding.viewPager
        ) { tab, position ->

            when (position) {

                0 -> {
                    tab.text = "Panduan"

                    tab.icon = ContextCompat.getDrawable(
                        this,
                        R.drawable.ic_scan
                    )
                }

                1 -> {
                    tab.text = "Fasilitas"

                    tab.icon = ContextCompat.getDrawable(
                        this,
                        R.drawable.ic_location
                    )

                    // Badge menampilkan jumlah fasilitas
                    tab.getOrCreateBadge().apply {
                        number = FacilityRepository.all.size
                        isVisible = true
                    }
                }
            }

        }.attach()
    }
}
