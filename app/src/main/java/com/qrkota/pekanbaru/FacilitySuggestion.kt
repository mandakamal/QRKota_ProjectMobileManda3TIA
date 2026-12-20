package com.qrkota.pekanbaru

/** Hanya informasi tempat publik, bukan data identitas pengguna. */
data class FacilitySuggestion(val id: String, val name: String, val location: String) {
    companion object {
        fun validName(value: String) = value.trim().length in 2..100
        fun validLocation(value: String) = value.trim().length in 3..200
    }
}
