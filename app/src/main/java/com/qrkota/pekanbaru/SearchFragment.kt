package com.qrkota.pekanbaru

import android.os.Bundle
import com.qrkota.pekanbaru.data.QRKotaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.appcompat.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.qrkota.pekanbaru.data.FacilityRepository
import com.google.android.material.chip.Chip

/** Halaman Cari memakai SimpleAdapter dengan layout dua baris bawaan Android. */
class SearchFragment : Fragment() {
    private val queryOnOpen get() = arguments?.getString("query").orEmpty()
    private var category: String = "Semua"
    fun setInitialQuery(value: String) { arguments = Bundle().apply { putString("query",value) } }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_search, container, false)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("category",category)
        outState.putString("query",view?.findViewById<EditText>(R.id.etSearch)?.text?.toString())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val search = view.findViewById<EditText>(R.id.etSearch)
        val list = view.findViewById<ListView>(R.id.listSearch)
        category = savedInstanceState?.getString("category") ?: "Semua"
        search.setText(savedInstanceState?.getString("query") ?: queryOnOpen)
        val app = requireContext().applicationContext
        val model = runCatching { app.assets.open("intent.tsv").bufferedReader().use { IntentModel(it) } }.getOrNull()
        val chipGroup = view.findViewById<com.google.android.material.chip.ChipGroup>(R.id.chipGroupFilter)
        fun render() {
            val q = search.text.toString().trim().lowercase()
            val exact = FacilityRepository.all.filter { facility ->
                val matchQuery = q.isBlank() || facility.name.lowercase().contains(q) || facility.category.lowercase().contains(q) || facility.address.lowercase().contains(q)
                val matchCategory = category == "Semua" || facility.category.equals(category, true) || (category == "Museum" && facility.name.contains("Museum", true))
                matchQuery && matchCategory
            }
            val suggestion = if (exact.isEmpty() && q.isNotBlank() && category == "Semua") model?.predict(q)?.first?.let(FacilityRepository::find) else null
            val results = if (suggestion != null) listOf(suggestion) else exact
            val rows = results.map { facility ->
                hashMapOf<String, String>("title" to facility.name, "desc" to "${if (suggestion != null) "Saran berdasarkan kebutuhan · " else ""}${facility.category} · ${facility.shortDescription}")
            }
            val displayRows = if (rows.isEmpty()) {
                listOf(hashMapOf<String, String>("title" to "Tidak ada hasil", "desc" to "Coba kata kunci atau kategori lain."))
            } else rows
            list.adapter = SimpleAdapter(requireContext(), displayRows, android.R.layout.simple_list_item_2, arrayOf("title", "desc"), intArrayOf(android.R.id.text1, android.R.id.text2))
            list.setOnItemClickListener { _, _, position, _ ->
                if (position < results.size) (activity as? MainActivity)?.showFacilityDetail(results[position].id)
            }
            list.setOnItemLongClickListener { _, _, position, _ ->
                if (position < results.size) {
                    task("Gagal mengubah favorit") {
                        val added = QRKotaDatabase.getInstance(app).favoriteDao().toggle(results[position])
                        Toast.makeText(app, if (added) "Ditambahkan ke favorit" else "Dihapus dari favorit", Toast.LENGTH_SHORT).show()
                    }
                }
                true
            }
        }
        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedId = checkedIds.firstOrNull()
            if (selectedId != null) {
                category = group.findViewById<Chip>(selectedId).text.toString()
                render()
            }
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        render()
    }
}
