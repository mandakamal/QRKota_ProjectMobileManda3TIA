package com.qrkota.pekanbaru


import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.appcompat.app.AlertDialog
import androidx.core.app.NotificationCompat
import androidx.fragment.app.Fragment
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.qrkota.pekanbaru.data.*
import com.qrkota.pekanbaru.databinding.FragmentScanBinding

class ScanFragment : Fragment(R.layout.fragment_scan) {
    private val scan = registerForActivityResult(ScanContract()) { result ->
        if (view != null) result.contents?.let { cekKode(it) }
    }
    private val permission = registerForActivityResult(RequestPermission()) { granted ->
        if (view != null) {
            if (granted) openCamera() else message("Kamera tidak diizinkan. Gunakan kode manual.")
        }
    }
    private val notifications = registerForActivityResult(RequestPermission()) { granted ->
        view?.let { FragmentScanBinding.bind(it).cbNotify.isChecked = granted }
        if (!granted) message("Notifikasi tidak diizinkan. Scan tetap tersedia.")
    }
    private fun message(text: String) = context?.let { Toast.makeText(it,text,Toast.LENGTH_LONG).show() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentScanBinding.bind(view)
        b.btnStartScan.setOnClickListener {
            val ctx = requireContext()
            when {
                !ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) -> message("Kamera tidak tersedia. Gunakan kode manual.")
                ctx.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> openCamera()
                else -> permission.launch(Manifest.permission.CAMERA)
            }
        }
        b.btnDemoScan.setOnClickListener {
            val field = EditText(requireContext()).apply { hint = "Contoh: taman-kota"; setSingleLine(true) }
            AlertDialog.Builder(requireContext()).setTitle("Kode fasilitas").setView(field)
                .setPositiveButton("Cari") { _,_ -> if (this.view === view) cekKode(field.text.toString()) }
                .setNegativeButton("Batal",null).show()
        }
        val prefs = requireContext().getSharedPreferences("QRKotaPrefs",0)
        b.cbNotify.isSaveEnabled = false
        b.cbNotify.isChecked = prefs.getBoolean("notify",false) && allowed()
        b.cbNotify.setOnCheckedChangeListener { box,on ->
            if (on && !allowed() && Build.VERSION.SDK_INT >= 33) {
                box.isChecked = false
                notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else prefs.edit().putBoolean("notify",on).apply()
        }
    }

    private fun allowed() = Build.VERSION.SDK_INT < 33 ||
        requireContext().checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun openCamera() {
        scan.launch(ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE, ScanOptions.CODE_128, ScanOptions.CODE_39)
            .setOrientationLocked(false).setBeepEnabled(false).setPrompt("Arahkan kamera ke QR atau barcode fasilitas"))
    }

    private fun cekKode(raw: String) {
        val f = FacilityRepository.resolve(raw)
        if (f == null) { message("Kode fasilitas tidak ditemukan"); return }
        val host = activity as? MainActivity ?: return
        host.saveScanHistory(f.name)
        if (host.getSharedPreferences("QRKotaPrefs",0).getBoolean("notify",false) && allowed()) {
            val manager = host.getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
                NotificationChannel("scans","Hasil scan", NotificationManager.IMPORTANCE_DEFAULT))
            val intent = Intent(host,SplashScreenActivity::class.java).putExtra("scanId",f.id)
            val click = PendingIntent.getActivity(host,f.id.hashCode(),intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val notification = NotificationCompat.Builder(host,"scans").setSmallIcon(R.drawable.ic_scan)
                .setContentTitle("Fasilitas ditemukan").setContentText(f.name).setContentIntent(click)
                .setAutoCancel(true).build()
            try { manager.notify(f.id.hashCode(),notification) }
            catch (e: SecurityException) { android.util.Log.w("QRKota","Izin notifikasi",e) }
        }
        AlertDialog.Builder(host).setTitle("Kode ditemukan").setMessage(f.name)
            .setPositiveButton("Lihat Detail") { _,_ -> host.showFacilityDetail(f.id) }
            .setNegativeButton("Tutup",null).show()
    }
}
