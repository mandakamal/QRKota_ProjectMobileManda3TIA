package com.qrkota.pekanbaru.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_facilities")
data class FavoriteFacilityEntity(

    @PrimaryKey
    val facilityId: String,

    val name: String,

    val category: String,

    val imageRes: Int,

    val savedAt: Long = System.currentTimeMillis()
)
