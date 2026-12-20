package com.qrkota.pekanbaru

import android.widget.EditText
import android.widget.ListView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlowTest {
    @Test fun searchHistoryAndTabs() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { a ->
                val fm = a.supportFragmentManager
                fm.executePendingTransactions()
                a.openSearch("museum")
                fm.executePendingTransactions()
                assertEquals("museum",a.findViewById<EditText>(R.id.etSearch).text.toString())
                assertEquals(1,a.findViewById<ListView>(R.id.listSearch).count)
                a.selectTab(R.id.nav_profile)
                fm.executePendingTransactions()
                a.openHistory()
                fm.executePendingTransactions()
                assertEquals(1,fm.backStackEntryCount)
                a.selectTab(R.id.nav_scan)
                fm.executePendingTransactions()
                assertEquals(0,fm.backStackEntryCount)
                assertTrue(fm.findFragmentById(R.id.fragmentContainer) is ScanFragment)
                a.selectTab(R.id.nav_favorites)
                fm.executePendingTransactions()
                assertTrue(fm.findFragmentById(R.id.fragmentContainer) is FavoritesFragment)
            }
        }
    }
}
