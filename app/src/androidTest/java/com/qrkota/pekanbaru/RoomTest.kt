package com.qrkota.pekanbaru

import androidx.test.platform.app.InstrumentationRegistry
import androidx.room.Room
import com.qrkota.pekanbaru.data.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

class RoomTest {
    @Test fun toggleMergeDelete() = runBlocking {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(app,QRKotaDatabase::class.java).build()
        try {
            val dao = db.favoriteDao()
            val park = FacilityRepository.all.first()
            assertTrue(dao.toggle(park))
            assertTrue(dao.observeState(park.id).first())
            assertFalse(dao.toggle(park))
            repeat(2) { dao.merge(setOf(park.id,"unknown")) }
            assertEquals(1,dao.observe().first().size)
            dao.deleteById(park.id)
            assertTrue(dao.getAll().isEmpty())
        } finally { db.close() }
    }
}
