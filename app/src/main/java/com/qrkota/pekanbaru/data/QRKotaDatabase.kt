package com.qrkota.pekanbaru.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.qrkota.pekanbaru.data.dao.FavoriteDao
import com.qrkota.pekanbaru.data.entity.FavoriteFacilityEntity

@Database(
    entities = [FavoriteFacilityEntity::class],
    version = 1,
    exportSchema = false
)
abstract class QRKotaDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao

    companion object {

        @Volatile
        private var INSTANCE: QRKotaDatabase? = null

        fun getInstance(context: Context): QRKotaDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QRKotaDatabase::class.java,
                    "qrkota_database"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
