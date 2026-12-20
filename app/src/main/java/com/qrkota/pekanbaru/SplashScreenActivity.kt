package com.qrkota.pekanbaru

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.qrkota.pekanbaru.databinding.ActivitySplashScreenBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Splash menunggu sebentar lalu membaca status login dari DataStore. */
class SplashScreenActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawableResource(R.color.ice_blue)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            delay(1800)
            val loggedIn = try { Session.prepare(applicationContext) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) {
                android.util.Log.e("QRKota","Inisialisasi",e)
                android.widget.Toast.makeText(this@SplashScreenActivity,"Gagal memuat sesi. Buka ulang aplikasi.",android.widget.Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }
            if (loggedIn) intent.getStringExtra("scanId")?.let { pending ->
                startActivity(Intent(this@SplashScreenActivity, MainActivity::class.java)
                    .putExtra("scanId",pending).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                finish()
                return@launch
            }
            val tujuan = if (loggedIn) {
                MainActivity::class.java
            } else {
                TutorialActivity::class.java
            }
            startActivity(Intent(this@SplashScreenActivity, tujuan).putExtra("onboarding", !loggedIn))
            finish()
        }
    }
}
