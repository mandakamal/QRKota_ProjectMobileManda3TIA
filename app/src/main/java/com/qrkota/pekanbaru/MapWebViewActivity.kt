package com.qrkota.pekanbaru

import android.os.Bundle
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.qrkota.pekanbaru.databinding.ActivityMapWebViewBinding
import android.net.Uri

/** Materi pertemuan 5: WebView dengan Toolbar dan tombol kembali. */
class MapWebViewActivity : AppCompatActivity() {
    override fun onDestroy() {
        binding.webView.apply {
            stopLoading()
            (parent as? android.view.ViewGroup)?.removeView(this)
            destroy()
        }
        super.onDestroy()
    }

    private lateinit var binding: ActivityMapWebViewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapWebViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Lokasi Fasilitas"
        binding.toolbar.setNavigationOnClickListener { finish() }

        val lokasi = intent.getStringExtra("lokasi").orEmpty()
        val url = "https://www.openstreetmap.org/search?query=" + Uri.encode(lokasi)
        binding.webView.webViewClient = object : WebViewClient() {
            private fun block(uri: Uri) = uri.scheme != "https" || uri.host !in setOf("www.openstreetmap.org","openstreetmap.org")
            @Deprecated("API 23")
            override fun shouldOverrideUrlLoading(view: android.webkit.WebView, target: String) = block(Uri.parse(target))
            override fun shouldOverrideUrlLoading(view: android.webkit.WebView, request: android.webkit.WebResourceRequest) = block(request.url)
            override fun onReceivedError(view: android.webkit.WebView, request: android.webkit.WebResourceRequest, error: android.webkit.WebResourceError) {
                if (request.isForMainFrame) retry()
            }
            override fun onReceivedHttpError(view: android.webkit.WebView, request: android.webkit.WebResourceRequest, error: android.webkit.WebResourceResponse) {
                if (request.isForMainFrame) retry()
            }
            private fun retry() {
                if (isFinishing || isDestroyed) return
                androidx.appcompat.app.AlertDialog.Builder(this@MapWebViewActivity)
                    .setTitle("Peta tidak dapat dimuat").setMessage(lokasi)
                    .setPositiveButton("Coba lagi") { _,_ -> binding.webView.loadUrl(url) }
                    .setNegativeButton("Kembali") { _,_ -> finish() }.show()
            }
        }
        binding.webView.settings.apply {
            allowFileAccess = false
            allowContentAccess = false
            // Peta interaktif OpenStreetMap memerlukan JavaScript.
            javaScriptEnabled = true
        }
        binding.webView.loadUrl(url)

        binding.webView.setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
            binding.appBar.setExpanded(scrollY <= oldScrollY, true)
        }
    }
}
