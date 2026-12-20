package com.qrkota.pekanbaru.data

data class PhotoCredit(val author: String, val license: String, val sourceUrl: String, val licenseUrl: String, val note: String)

object FacilityPhotoCredits {
    fun find(id: String): PhotoCredit? = when (id) {
        "taman-kota" -> PhotoCredit("D.W. Fisher-Freberg", "CC BY-SA 3.0",
            "https://commons.wikimedia.org/wiki/File:Pekanbaru_city_park.JPG",
            "https://creativecommons.org/licenses/by-sa/3.0/", "Pekanbaru city park, 2013.")
        "museum-sang-nila" -> PhotoCredit("Harditaher", "CC BY-SA 4.0",
            "https://commons.wikimedia.org/wiki/File:Museum_Sang_Nila_Utama.jpg",
            "https://creativecommons.org/licenses/by-sa/4.0/", "Museum Sang Nila Utama, 2019.")
        "jembatan-siak" -> PhotoCredit("Firzafp", "CC BY-SA 4.0",
            "https://commons.wikimedia.org/wiki/File:Siak_IV_Bridge_-_Pekanbaru,_RI_(28_June_2021).jpg",
            "https://creativecommons.org/licenses/by-sa/4.0/", "Jembatan Siak IV, 2021.")
        else -> null
    }
}
