package com.qrkota.pekanbaru


import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.qrkota.pekanbaru.data.QRKotaDatabase
import com.qrkota.pekanbaru.databinding.FragmentFavoritesBinding

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentFavoritesBinding.bind(view)
        val dao = QRKotaDatabase.getInstance(requireContext()).favoriteDao()
        val adapter = FavoriteAdapter(
            onItemClick = { (activity as? MainActivity)?.showFacilityDetail(it.facilityId) },
            onDeleteClick = { item ->
                if (this.view === view) task("Gagal menghapus favorit") { dao.deleteById(item.facilityId) }
            }
        )
        b.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        b.rvFavorites.adapter = adapter
        task("Gagal memuat favorit") {
            dao.observe().flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED).collect { items ->
                    adapter.submitList(items)
                    b.tvFavoriteCount.text = if (items.isEmpty()) "Simpan tempat yang ingin kamu kunjungi." else "${items.size} fasilitas tersimpan"
                    b.rvFavorites.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
                    b.tvEmptyFavorites.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }
    override fun onDestroyView() {
        view?.let { FragmentFavoritesBinding.bind(it).rvFavorites.adapter = null }
        super.onDestroyView()
    }
}
