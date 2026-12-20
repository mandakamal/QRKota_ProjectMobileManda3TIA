package pertemuan_10

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.qrkota.pekanbaru.FacilityDetailActivity
import com.qrkota.pekanbaru.data.FacilityRepository
import com.qrkota.pekanbaru.databinding.FragmentTabCBinding

class TabCFragment : Fragment() {

    private var _binding: FragmentTabCBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentTabCBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Mengambil data fasilitas dari proyek QRKota
        val adapter = FacilityRecyclerAdapter(
            FacilityRepository.all
        ) { facility ->

            // Menampilkan Toast saat fasilitas dipilih
            Toast.makeText(
                requireContext(),
                "Kamu memilih ${facility.name}",
                Toast.LENGTH_SHORT
            ).show()

            // Membuka halaman detail fasilitas
            val intent = Intent(
                requireContext(),
                FacilityDetailActivity::class.java
            )

            intent.putExtra(
                FacilityDetailActivity.EXTRA_FACILITY_ID,
                facility.id
            )

            startActivity(intent)
        }

        // Menampilkan daftar dalam dua kolom
        binding.rvFacilities.layoutManager =
            GridLayoutManager(requireContext(), 2)

        // Menghubungkan adapter dengan RecyclerView
        binding.rvFacilities.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
