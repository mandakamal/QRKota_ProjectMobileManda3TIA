package pertemuan_10

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qrkota.pekanbaru.data.Facility
import com.qrkota.pekanbaru.databinding.ItemFacilityGridBinding

class FacilityRecyclerAdapter(
    private val facilities: List<Facility>,
    private val onItemClick: (Facility) -> Unit
) : RecyclerView.Adapter<FacilityRecyclerAdapter.FacilityViewHolder>() {

    class FacilityViewHolder(
        val binding: ItemFacilityGridBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FacilityViewHolder {

        val binding = ItemFacilityGridBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return FacilityViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: FacilityViewHolder,
        position: Int
    ) {
        val facility = facilities[position]

        // Menampilkan nama dan kategori fasilitas
        holder.binding.tvFacilityName.text = facility.name
        holder.binding.tvFacilityCategory.text = facility.category

        // Menampilkan gambar fasilitas
        Glide.with(holder.itemView.context)
            .load(facility.imageRes)
            .into(holder.binding.imgFacility)

        // Aksi ketika fasilitas diklik
        holder.binding.root.setOnClickListener {
            onItemClick(facility)
        }
    }

    override fun getItemCount(): Int {
        return facilities.size
    }
}
