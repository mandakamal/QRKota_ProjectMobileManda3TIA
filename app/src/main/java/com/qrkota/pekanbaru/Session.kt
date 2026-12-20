package com.qrkota.pekanbaru


import android.content.Context
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.qrkota.pekanbaru.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

val Context.session by preferencesDataStore("session", produceMigrations = {
    listOf(SharedPreferencesMigration(it, "QRKotaPrefs", keysToMigrate = setOf("username","isLogin")))
})

object Session {
    val active = booleanPreferencesKey("isLogin")
    val name = stringPreferencesKey("username")
    val salt = stringPreferencesKey("salt")
    val proof = stringPreferencesKey("proof")

    suspend fun prepare(context: Context): Boolean = withContext(Dispatchers.IO) {
        val old = context.getSharedPreferences("QRKotaPrefs", Context.MODE_PRIVATE)
        val ids = old.getStringSet("favoriteIds", null)?.toSet()
        if (ids != null) {
            QRKotaDatabase.getInstance(context).favoriteDao().merge(ids)
            check(old.edit().remove("favoriteIds").commit())
        }
        val prefs = context.session.data.first()
        prefs[active] == true && prefs[proof] != null
    }

    // Satu profil lokal per instalasi. Password tidak disimpan.
    suspend fun enter(context: Context, user: String, password: String, create: Boolean): Boolean {
        var ok = false
        context.session.edit { prefs ->
            if (create != (prefs[proof] == null)) return@edit
            if (!create && !user.equals(prefs[name], true)) return@edit
            val bytes = prefs[salt]?.let { Base64.decode(it, Base64.NO_WRAP) }
                ?: ByteArray(16).also { SecureRandom().nextBytes(it) }
            val key = withContext(Dispatchers.Default) {
                val spec = PBEKeySpec(password.toCharArray(), bytes, 210000, 256)
                try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded }
                finally { spec.clearPassword() }
            }
            if (create) {
                prefs[salt] = Base64.encodeToString(bytes, Base64.NO_WRAP)
                prefs[proof] = Base64.encodeToString(key, Base64.NO_WRAP)
                prefs[name] = user
            } else if (!MessageDigest.isEqual(key, Base64.decode(prefs[proof],Base64.NO_WRAP))) return@edit
            prefs[active] = true
            ok = true
        }
        return ok
    }
}

fun Fragment.task(message: String = "Gagal memuat data", action: suspend () -> Unit) =
    viewLifecycleOwner.lifecycleScope.launch {
        try { action() }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            Log.e("QRKota", message, e)
            context?.let { Toast.makeText(it,message,Toast.LENGTH_LONG).show() }
        }
    }
