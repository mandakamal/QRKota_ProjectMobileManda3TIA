package com.qrkota.pekanbaru

import android.content.Context
import java.util.UUID

/** Menyimpan satu draf secara lokal. ID tetap sama saat usulan yang sama dicoba kembali. */
class SuggestionDraftStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("facility_suggestion", Context.MODE_PRIVATE)
    fun load(): FacilitySuggestion? {
        val id = prefs.getString("id", null) ?: return null
        return FacilitySuggestion(id, prefs.getString("name", "").orEmpty(), prefs.getString("location", "").orEmpty())
    }
    fun save(name: String, location: String): FacilitySuggestion {
        val trimmedName = name.trim()
        val trimmedLocation = location.trim()
        require(FacilitySuggestion.validName(trimmedName) && FacilitySuggestion.validLocation(trimmedLocation))
        val old = load()
        val id = if (old != null && old.name == trimmedName && old.location == trimmedLocation) old.id else UUID.randomUUID().toString()
        val draft = FacilitySuggestion(id, trimmedName, trimmedLocation)
        prefs.edit().putString("id", id).putString("name", trimmedName).putString("location", trimmedLocation).apply()
        return draft
    }
    fun confirmSent(id: String, demo: Boolean) {
        if (load()?.id == id) {
            prefs.edit().remove("id").remove("name").remove("location").apply()
        }
        prefs.edit().putBoolean("sentBefore", true).putBoolean("lastWasDemo", demo).apply()
    }
    fun subtitle(): String = when {
        load() != null -> "Draf tersimpan di perangkat"
        prefs.getBoolean("sentBefore", false) -> if (prefs.getBoolean("lastWasDemo", false)) "Usulan diterima server uji" else "Usulan terkirim; menunggu peninjauan"
        else -> "Sarankan tempat yang belum tercantum"
    }
}
