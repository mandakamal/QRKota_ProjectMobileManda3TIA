package com.qrkota.pekanbaru

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qrkota.pekanbaru.data.entity.FavoriteFacilityEntity
import com.qrkota.pekanbaru.databinding.ItemFavoriteBinding

class FavoriteAdapter(
    private val onItemClick: (FavoriteFacilityEntity) -> Unit,
    private val onDeleteClick: (FavoriteFacilityEntity) -> Unit
) : androidx.recyclerview.widget.ListAdapter<FavoriteFacilityEntity, FavoriteAdapter.FavoriteViewHolder>(
    object : androidx.recyclerview.widget.DiffUtil.ItemCallback<FavoriteFacilityEntity>() {
        override fun areItemsTheSame(a: FavoriteFacilityEntity,b: FavoriteFacilityEntity) = a.facilityId == b.facilityId
        override fun areContentsTheSame(a: FavoriteFacilityEntity,b: FavoriteFacilityEntity) = a == b
    }
) {
    class FavoriteViewHolder(
        val binding: ItemFavoriteBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FavoriteViewHolder {

        val binding = ItemFavoriteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return FavoriteViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: FavoriteViewHolder,
        position: Int
    ) {

        val item = getItem(position)

        val facility = com.qrkota.pekanbaru.data.FacilityRepository.find(item.facilityId)
        holder.binding.tvFacilityName.text = facility?.name ?: item.name
        holder.binding.tvFacilityCategory.text = item.category
        com.bumptech.glide.Glide.with(holder.itemView).load(facility?.imageRes ?: R.drawable.ic_location).into(holder.binding.imgFacility)

        holder.binding.root.setOnClickListener {
            onItemClick(item)
        }

        holder.binding.btnDeleteFavorite.setOnClickListener {

            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Hapus Favorit")
                .setMessage(
                    "Apakah kamu yakin ingin menghapus ${facility?.name ?: item.name}?"
                )
                .setPositiveButton("Ya") { _, _ ->
                    onDeleteClick(item)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }


}
