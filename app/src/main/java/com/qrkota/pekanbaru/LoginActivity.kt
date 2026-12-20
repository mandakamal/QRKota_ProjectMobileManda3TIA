package com.qrkota.pekanbaru


import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.qrkota.pekanbaru.databinding.ActivityLoginBinding
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.btnMasuk.isEnabled = false
        lifecycleScope.launch {
            try {
                val state = session.data.first()
                val create = state[Session.proof] == null
                if (create) {
                    b.btnMasuk.text = "Buat profil & masuk"
                    b.tvLoginHint.text = "Buat satu profil lokal. Gunakan kata sandi minimal 8 karakter."
                    if (savedInstanceState == null) b.etUsername.setText(state[Session.name].orEmpty())
                }
                b.btnMasuk.isEnabled = true
                b.btnMasuk.setOnClickListener {
                    val name = b.etUsername.text.toString().trim()
                    val pass = b.etPassword.text.toString()
                    if (name.length !in 1..60) b.etUsername.error = "Isi nama atau email (maks. 60 karakter)"
                    else if (pass.isBlank() || pass.length !in 8..128) b.etPassword.error = "Gunakan 8–128 karakter"
                    else lifecycleScope.launch {
                        b.btnMasuk.isEnabled = false
                        try {
                            if (Session.enter(this@LoginActivity,name,pass,create)) {
                                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                finish()
                            } else b.etPassword.error = "Nama atau kata sandi salah"
                        } catch (e: CancellationException) { throw e }
                        catch (e: Exception) { failure(e) }
                        finally { b.btnMasuk.isEnabled = true }
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { failure(e) }
        }
    }
    private fun failure(e: Exception) {
        android.util.Log.e("QRKota","Profil lokal",e)
        androidx.appcompat.app.AlertDialog.Builder(this).setMessage("Gagal mengakses profil lokal.")
            .setPositiveButton("Coba lagi") { _,_ -> recreate() }.setNegativeButton("Tutup") { _,_ -> finish() }.show()
    }
}
