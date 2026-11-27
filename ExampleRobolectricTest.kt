package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CampaignCatalog
import com.example.data.PartsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Fath in Persian`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("فَتح", appName)
    }

    @Test
    fun `campaign has 10 chapters and 50 missions and at least 15 parts`() {
        assertEquals(10, CampaignCatalog.chapters.size)
        assertEquals(50, CampaignCatalog.missions.size)
        assertTrue(PartsCatalog.allParts.size >= 15)
        assertEquals((1..50).toList(), CampaignCatalog.missions.map { it.id })
    }

    @Test
    fun `starter spacecraft passes mission 1 readiness`() {
        val starter = PartsCatalog.starterBlueprint()
        val mission1 = CampaignCatalog.missionsById.getValue(1)
        val readiness = CampaignCatalog.evaluateReadiness(starter, mission1)
        assertTrue(readiness.isReady)
    }
}
