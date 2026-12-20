package com.qrkota.pekanbaru

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qrkota.pekanbaru.databinding.ActivityTutorialBinding

/** Materi pertemuan 9: ViewPager2 dan DotsIndicator. */
class TutorialActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTutorialBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = androidx.core.content.ContextCompat.getColor(this, R.color.onboarding_surface)
        window.navigationBarColor = androidx.core.content.ContextCompat.getColor(this, R.color.onboarding_surface)
        val onboarding = intent.getBooleanExtra("onboarding", false)
        fun complete() {
            if (onboarding) startActivity(android.content.Intent(this, LoginActivity::class.java))
            finish()
        }
        binding.toolbar.setNavigationOnClickListener { complete() }
        binding.btnSkip.setOnClickListener { complete() }
        binding.btnNext.setOnClickListener {
            if (binding.tutorialViewPager.currentItem == 2) complete()
            else binding.tutorialViewPager.currentItem += 1
        }
        binding.tutorialViewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.btnNext.text = if (position == 2) (if (onboarding) "Mulai" else "Selesai") else "Lanjut"
            }
        })
        binding.tutorialViewPager.adapter = TutorialFragmentAdapter(this)
        binding.dotIndicator.attachTo(binding.tutorialViewPager)
    }
}
