package com.qrkota.pekanbaru

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.qrkota.pekanbaru.data.QRKotaDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.first

class ProfileFragment : Fragment(R.layout.fragment_profile) {
    private var sending = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val app = requireContext().applicationContext
        val drafts = SuggestionDraftStore(app)
        val status = view.findViewById<TextView>(R.id.tvSuggestionStatus)
        val suggest = view.findViewById<View>(R.id.btnSuggestFacility)
        status.text = drafts.subtitle()
        task {
            view.findViewById<TextView>(R.id.tvProfileName).text =
                app.session.data.first()[Session.name].orEmpty().ifBlank { "Pengguna" }
        }
        val scans = app.getSharedPreferences("QRKotaPrefs", 0).getStringSet("scanHistory", emptySet()).orEmpty().size
        view.findViewById<TextView>(R.id.tvHistoryCount).text = scans.toString()
        task("Gagal memuat jumlah favorit") {
            QRKotaDatabase.getInstance(app).favoriteDao().observe()
                .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
                .collect { view.findViewById<TextView>(R.id.tvSavedCount).text = it.size.toString() }
        }
        view.findViewById<View>(R.id.btnProfileHistory).setOnClickListener { (activity as? MainActivity)?.openHistory() }
        view.findViewById<View>(R.id.btnProfileFavorites).setOnClickListener { (activity as? MainActivity)?.selectTab(R.id.nav_favorites) }
        view.findViewById<View>(R.id.btnProfileHelp).setOnClickListener { startActivity(Intent(requireContext(), TutorialActivity::class.java)) }
        suggest.setOnClickListener {
            if (!sending) showSuggestion(drafts, suggest, status)
        }
        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            MaterialAlertDialogBuilder(requireContext()).setTitle("Keluar dari QRKota?")
                .setMessage("Kamu akan kembali ke halaman login. Favorit dan riwayat tetap tersimpan.")
                .setPositiveButton("Keluar") { _, _ -> (activity as? MainActivity)?.logout() }
                .setNegativeButton("Batal", null).show()
        }
    }

    private fun showSuggestion(drafts: SuggestionDraftStore, action: View, status: TextView) {
        val ctx = requireContext()
        val app = ctx.applicationContext
        val form = layoutInflater.inflate(R.layout.dialog_suggest_facility, null)
        val name = form.findViewById<EditText>(R.id.etSuggestionName)
        val location = form.findViewById<EditText>(R.id.etSuggestionLocation)
        drafts.load()?.let {
            name.setText(it.name)
            location.setText(it.location)
        }
        val online = FirebaseSuggestions.configured
        form.findViewById<TextView>(R.id.tvSuggestionInfo).text = when {
            !online -> "Layanan pengiriman belum aktif. Kamu bisa menyimpan usulan di HP sebagai draf."
            BuildConfig.FIREBASE_LOCAL -> "Mode demo: usulan dikirim ke server uji di komputer, bukan layanan publik."
            else -> "Nama dan lokasi fasilitas dikirim ke pengelola untuk ditinjau sebelum masuk katalog."
        }
        val builder = MaterialAlertDialogBuilder(ctx).setTitle("Usulkan fasilitas")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton(if (online) "Kirim usulan" else "Simpan draf", null)
        if (online) builder.setNeutralButton("Simpan draf", null)
        val dialog = builder.create()
        fun save(): FacilitySuggestion? {
            val enteredName = name.text.toString()
            val enteredLocation = location.text.toString()
            if (!FacilitySuggestion.validName(enteredName)) { name.error = "Isi nama fasilitas (2–100 karakter)"; return null }
            if (!FacilitySuggestion.validLocation(enteredLocation)) { location.error = "Isi alamat atau lokasi (3–200 karakter)"; return null }
            return drafts.save(enteredName, enteredLocation)
        }
        fun finishDraft() {
            if (save() == null) return
            status.text = drafts.subtitle()
            dialog.dismiss()
            Toast.makeText(app, "Draf tersimpan di HP, belum dikirim.", Toast.LENGTH_LONG).show()
        }
        dialog.setOnShowListener {
            dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                if (!online) { finishDraft(); return@setOnClickListener }
                val draft = save() ?: return@setOnClickListener
                dialog.dismiss()
                sending = true
                action.isEnabled = false
                status.text = "Mengirim usulan…"
                task {
                    try {
                        FirebaseSuggestions.send(app, draft)
                        drafts.confirmSent(draft.id, BuildConfig.FIREBASE_LOCAL)
                        status.text = drafts.subtitle()
                        Toast.makeText(app, if (BuildConfig.FIREBASE_LOCAL) "Usulan diterima server uji." else "Usulan terkirim. Terima kasih!", Toast.LENGTH_LONG).show()
                    } catch (e: TimeoutCancellationException) {
                        status.text = drafts.subtitle()
                        Toast.makeText(app, "Belum ada konfirmasi server. Draf tetap tersimpan; coba lagi.", Toast.LENGTH_LONG).show()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.w("QRKota", "Usulan belum terkirim", e)
                        status.text = drafts.subtitle()
                        Toast.makeText(app, "Usulan belum terkonfirmasi. Draf tetap tersimpan di HP.", Toast.LENGTH_LONG).show()
                    } finally {
                        sending = false
                        if (isAdded && view != null) action.isEnabled = true
                    }
                }
            }
            if (online) dialog.getButton(android.content.DialogInterface.BUTTON_NEUTRAL).setOnClickListener { finishDraft() }
        }
        dialog.show()
    }
}
