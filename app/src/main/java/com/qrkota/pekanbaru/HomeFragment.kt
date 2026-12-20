package com.qrkota.pekanbaru

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import kotlinx.coroutines.flow.first
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.qrkota.pekanbaru.data.FacilityAdapter
import com.qrkota.pekanbaru.data.FacilityRepository
import com.qrkota.pekanbaru.pertemuan_10.TenthActivity

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_home,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.homeProfile).setOnClickListener { (activity as? MainActivity)?.selectTab(R.id.nav_profile) }
        // Menampilkan nama pengguna
        task {
            val user = requireContext().session.data.first()[Session.name].orEmpty()
            view.findViewById<TextView>(R.id.tvGreeting).text = getString(R.string.greeting,user)
        }
        val popular = FacilityRepository.all.take(3)
        val list = view.findViewById<LinearLayout>(R.id.listPopular)
        val adapter = FacilityAdapter(requireContext(), popular)
        popular.forEachIndexed { i, item ->
            list.addView(adapter.getView(i,null,list).apply {
                setOnClickListener { (activity as? MainActivity)?.showFacilityDetail(item.id) }
            })
        }

        view.findViewById<MaterialCardView>(
            R.id.cardScan
        ).setOnClickListener {
            (activity as? MainActivity)?.selectTab(R.id.nav_scan)
        }

        // Menu Cari Fasilitas
        view.findViewById<MaterialCardView>(
            R.id.cardSearch
        ).setOnClickListener {
            (activity as? MainActivity)?.selectTab(R.id.nav_search)
        }

        // Menu Riwayat
        view.findViewById<MaterialCardView>(
            R.id.cardHistory
        ).setOnClickListener {
            (activity as? MainActivity)?.openHistory()
        }

        // Menu Favorit
        view.findViewById<MaterialCardView>(
            R.id.cardFavorites
        ).setOnClickListener {
            (activity as? MainActivity)?.selectTab(R.id.nav_favorites)
        }

        // Pencarian fasilitas dari Beranda
        view.findViewById<EditText>(
            R.id.etHomeSearch
        ).setOnEditorActionListener { textView, _, _ ->

            (activity as? MainActivity)?.openSearch(
                textView.text.toString()
            )

            true
        }

        // PERTEMUAN 10
        // Membuka halaman TabLayout dan RecyclerView
        val btnJelajahi = view.findViewById<MaterialButton>(
            R.id.btnExploreFacilities
        )

        btnJelajahi.setOnClickListener {

            Toast.makeText(
                requireContext(),
                "Membuka Jelajahi QRKota",
                Toast.LENGTH_SHORT
            ).show()

            val intent = Intent(
                requireContext(),
                TenthActivity::class.java
            )

            startActivity(intent)
        }
    }
}
