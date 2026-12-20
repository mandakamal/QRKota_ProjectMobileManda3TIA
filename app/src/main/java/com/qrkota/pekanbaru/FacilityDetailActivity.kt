package com.qrkota.pekanbaru

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.qrkota.pekanbaru.data.FacilityRepository
import com.qrkota.pekanbaru.data.QRKotaDatabase
import com.qrkota.pekanbaru.data.entity.FavoriteFacilityEntity
import kotlinx.coroutines.*
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle

/** Menampilkan detail satu fasilitas berdasarkan ID dari Intent. */
class FacilityDetailActivity : AppCompatActivity() {

    private lateinit var facilityId: String
    private lateinit var database: QRKotaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Mengatur tombol kembali pada Toolbar
        val toolbar = findViewById<MaterialToolbar>(R.id.detailToolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        // Mengambil ID fasilitas dari Intent
        facilityId = intent.getStringExtra(EXTRA_FACILITY_ID).orEmpty()

        // Mencari data fasilitas berdasarkan ID
        val facility = FacilityRepository.find(facilityId)

        if (facility == null) {
            Toast.makeText(
                this,
                "Data fasilitas tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        // Menampilkan informasi detail fasilitas
        val photo = findViewById<ImageView>(R.id.imgDetail)
        val creditView = findViewById<TextView>(R.id.tvPhotoCredit)
        val credit = com.qrkota.pekanbaru.data.FacilityPhotoCredits.find(facility.id)
        creditView.visibility = android.view.View.VISIBLE
        if (credit == null) {
            photo.scaleType = ImageView.ScaleType.FIT_CENTER
            creditView.text = "Ilustrasi fasilitas"
        } else {
            creditView.text = "Foto: ${credit.author} • ${credit.license}"
            creditView.setOnClickListener {
                fun browse(url: String) {
                    try { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
                    catch (_: android.content.ActivityNotFoundException) {
                        Toast.makeText(this, "Tidak ada aplikasi untuk membuka tautan.", Toast.LENGTH_SHORT).show()
                    }
                }
                com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Sumber foto")
                    .setMessage("${credit.note}\n${credit.author}, ${credit.license}. Foto diperkecil untuk aplikasi; tampilan kartu dapat memotong tepi foto.")
                    .setPositiveButton("Buka sumber") { _, _ -> browse(credit.sourceUrl) }
                    .setNeutralButton("Lisensi") { _, _ -> browse(credit.licenseUrl) }
                    .setNegativeButton("Tutup", null).show()
            }
        }
        com.bumptech.glide.Glide.with(this).load(facility.imageRes).into(photo)
        findViewById<TextView>(R.id.tvDetailName).text = facility.name
        findViewById<TextView>(R.id.tvDetailCategory).text = facility.category
        findViewById<TextView>(R.id.tvDetailDescription).text = facility.shortDescription
        findViewById<TextView>(R.id.tvDetailAddress).text = facility.address
        findViewById<TextView>(R.id.tvDetailHours).text = facility.operationalHours
        findViewById<TextView>(R.id.tvDetailFacilities).text = facility.facilities

        // PERTEMUAN 12: ROOM DATABASE
        // Menghubungkan Activity dengan database
        database = QRKotaDatabase.getInstance(this)

        val favoriteButton = findViewById<Button>(R.id.btnDetailFavorite)

        // Membaca status Favorit dari Room
        val dao = database.favoriteDao()
        favoriteButton.isEnabled = false
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    dao.observeState(facilityId).collect { saved ->
                        favoriteButton.text = if (saved) "Hapus Favorit" else "Simpan Favorit"
                        favoriteButton.isEnabled = true
                    }
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { report(e) }
            }
        }
        favoriteButton.setOnClickListener {
            favoriteButton.isEnabled = false
            lifecycleScope.launch {
                try {
                    val added = dao.toggle(facility)
                    Toast.makeText(this@FacilityDetailActivity,
                        if (added) "Ditambahkan ke favorit" else "Dihapus dari favorit",
                        Toast.LENGTH_SHORT).show()
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { report(e) }
                finally { favoriteButton.isEnabled = true }
            }
        }

        // Membuka lokasi fasilitas melalui WebView
        findViewById<Button>(R.id.btnDetailMap).setOnClickListener {
            val lokasi = "${facility.name}, ${facility.address}"
            val intentPeta = Intent(this, MapWebViewActivity::class.java)
            intentPeta.putExtra("lokasi", lokasi)
            startActivity(intentPeta)
        }
    }

    private fun report(error: Exception) {
        android.util.Log.e("QRKota","Room",error)
        Toast.makeText(this,"Gagal mengakses favorit",Toast.LENGTH_LONG).show()
    }

    companion object {
        const val EXTRA_FACILITY_ID = "facilityId"
    }
}
