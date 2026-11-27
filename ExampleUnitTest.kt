package com.example

import com.example.data.CampaignCatalog
import com.example.data.PartsCatalog
import com.example.model.SpacecraftDesign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun campaignHasTenChaptersAndFiftyMissions() {
        assertEquals(10, CampaignCatalog.chapters.size)
        assertEquals(50, CampaignCatalog.missions.size)
        assertEquals((1..50).toList(), CampaignCatalog.missions.map { it.id })
        for (chapterId in 1..10) {
            assertEquals(5, CampaignCatalog.missionsInChapter(chapterId).size)
        }
    }

    @Test
    fun partsCatalogHasAtLeastFifteenComponents() {
        assertTrue(PartsCatalog.allParts.size >= 15)
        assertEquals(PartsCatalog.allParts.size, PartsCatalog.partsById.size)
    }

    @Test
    fun starterBlueprintPassesFirstMissionReadiness() {
        val starter = PartsCatalog.starterBlueprint()
        val mission1 = CampaignCatalog.missionsById.getValue(1)
        val readiness = CampaignCatalog.evaluateReadiness(starter, mission1)
        assertTrue(readiness.isReady)
        assertTrue(readiness.engineeringScore >= 60)
    }

    @Test
    fun blueprintSerializationRoundTrip() {
        val starter = PartsCatalog.starterBlueprint()
        val serialized = starter.serializeSlots()
        val restored = SpacecraftDesign.deserializeSlots(serialized)
        assertEquals(starter.slots, restored)
    }

    @Test
    fun recommendedDesignSatisfiesMissionFiveWithUnlockedStarterParts() {
        val mission5 = CampaignCatalog.missionsById.getValue(5)
        val suggested = PartsCatalog.suggestDesignForMission(
            mission = mission5,
            unlockedPartIds = PartsCatalog.initialUnlockedPartIds,
            currentName = "کاوشگر فتح-۱"
        )
        val readiness = CampaignCatalog.evaluateReadiness(suggested, mission5)
        assertTrue(
            "Expected suggested design to satisfy mission 5 checks: ${readiness.checks.filter { !it.isMet }}",
            readiness.isReady
        )
    }
}
