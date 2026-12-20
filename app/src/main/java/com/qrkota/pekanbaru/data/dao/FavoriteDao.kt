package com.qrkota.pekanbaru.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.qrkota.pekanbaru.data.entity.FavoriteFacilityEntity

import com.qrkota.pekanbaru.data.Facility
import com.qrkota.pekanbaru.data.FacilityRepository
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_facilities ORDER BY savedAt DESC")
    fun observe(): Flow<List<FavoriteFacilityEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_facilities WHERE facilityId = :id)")
    fun observeState(id: String): Flow<Boolean>

    @Transaction
    suspend fun toggle(f: Facility): Boolean {
        val add = !isFavorite(f.id)
        if (add) insert(FavoriteFacilityEntity(f.id, f.name, f.category, f.imageRes))
        else deleteById(f.id)
        return add
    }

    @Transaction
    suspend fun merge(ids: Set<String>) {
        for (id in ids) {
            val f = FacilityRepository.find(id) ?: continue
            insert(FavoriteFacilityEntity(id, f.name, f.category, f.imageRes))
        }
    }


    // Membaca seluruh data Favorit
    @Query(
        "SELECT * FROM favorite_facilities ORDER BY savedAt DESC"
    )
    suspend fun getAll(): List<FavoriteFacilityEntity>

    // Menambahkan data Favorit
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteFacilityEntity)

    // Menghapus data berdasarkan ID
    @Query(
        "DELETE FROM favorite_facilities WHERE facilityId = :facilityId"
    )
    suspend fun deleteById(facilityId: String)

    // Memeriksa apakah fasilitas sudah disimpan
    @Query(
        "SELECT EXISTS(SELECT 1 FROM favorite_facilities WHERE facilityId = :facilityId)"
    )
    suspend fun isFavorite(facilityId: String): Boolean
}
