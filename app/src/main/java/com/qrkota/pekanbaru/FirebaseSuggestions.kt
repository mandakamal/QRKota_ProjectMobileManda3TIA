package com.qrkota.pekanbaru

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/** Simpan usulan ke Firebase; hanya setelah server mengonfirmasi, UI menampilkan status terkirim. */
object FirebaseSuggestions {
    val configured: Boolean
        get() = !BuildConfig.FIREBASE_LOCAL || (BuildConfig.DEBUG && BuildConfig.FIREBASE_EMULATOR_HOST.isNotBlank())

    private var client: Pair<FirebaseAuth, FirebaseDatabase>? = null

    @Synchronized
    private fun connect(context: Context): Pair<FirebaseAuth, FirebaseDatabase> {
        client?.let { return it }
        check(configured) { "Layanan pengiriman belum dikonfigurasi" }
        val app = if (!BuildConfig.FIREBASE_LOCAL) FirebaseApp.getInstance() else
            FirebaseApp.initializeApp(context.applicationContext, FirebaseOptions.Builder()
                .setProjectId("demo-qrkota")
                .setApplicationId("1:1234567890:android:abcdef123456")
                .setApiKey("demo-qrkota")
                .setDatabaseUrl("https://demo-qrkota-default-rtdb.firebaseio.com")
                .build(), "QRLocalSuggestions")
        val auth = FirebaseAuth.getInstance(app)
        val db = FirebaseDatabase.getInstance(app)
        if (BuildConfig.FIREBASE_LOCAL) {
            val host = BuildConfig.FIREBASE_EMULATOR_HOST
            auth.useEmulator(host, 9099)
            db.useEmulator(host, 9000)
        }
        return (auth to db).also { client = it }
    }

    suspend fun send(context: Context, draft: FacilitySuggestion) = withTimeout(12000L) {
        require(FacilitySuggestion.validName(draft.name) && FacilitySuggestion.validLocation(draft.location))
        val (auth, db) = connect(context)
        val uid = auth.currentUser?.uid ?: requireNotNull(auth.signInAnonymously().await().user).uid
        val payload = mapOf<String, Any>(
            "name" to draft.name,
            "location" to draft.location,
            "createdAt" to ServerValue.TIMESTAMP
        )
        // ID stabil menjaga retry dari membuat catatan baru yang identik.
        db.getReference("facility_suggestions").child(uid).child(draft.id).setValue(payload).await()
    }
}
