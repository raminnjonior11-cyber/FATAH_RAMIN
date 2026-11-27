package com.example.data

import com.example.data.local.FathDao
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SavedBlueprintEntity
import com.example.model.MissionProgress
import com.example.model.SpacecraftDesign
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class PlayerProfile(
    val credits: Int = 160,
    val unlockedPartIds: Set<String> = PartsCatalog.initialUnlockedPartIds,
    val hasStartedGame: Boolean = false,
    val lastMissionId: Int = 1
)

class FathRepository(private val dao: FathDao) {

    val missionProgressFlow: Flow<Map<Int, MissionProgress>> =
        dao.observeAllMissionProgress().map { entities ->
            entities.associate { entity ->
                entity.missionId to MissionProgress(
                    missionId = entity.missionId,
                    isUnlocked = entity.isUnlocked,
                    isCompleted = entity.isCompleted,
                    starsEarned = entity.starsEarned,
                    bestScore = entity.bestScore
                )
            }
        }

    val profileFlow: Flow<PlayerProfile> =
        dao.observeProfile().map { entity ->
            if (entity == null) {
                PlayerProfile()
            } else {
                val parts = entity.unlockedPartsCsv
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .toSet()
                PlayerProfile(
                    credits = entity.credits,
                    unlockedPartIds = parts.ifEmpty { PartsCatalog.initialUnlockedPartIds },
                    hasStartedGame = entity.hasStartedGame,
                    lastMissionId = entity.lastMissionId.coerceIn(1, 50)
                )
            }
        }

    val blueprintsFlow: Flow<List<SpacecraftDesign>> =
        dao.observeAllBlueprints().map { list ->
            list.map { entity ->
                SpacecraftDesign(
                    id = entity.id,
                    name = entity.name,
                    slots = SpacecraftDesign.deserializeSlots(entity.slotsData)
                )
            }
        }

    suspend fun ensureInitialized() {
        val existingProfile = dao.getProfileOnce()
        if (existingProfile == null) {
            seedInitialState(hasStarted = false)
        }
    }

    suspend fun startNewGame() {
        seedInitialState(hasStarted = true)
    }

    suspend fun markGameStarted() {
        val current = dao.getProfileOnce()
        if (current != null && !current.hasStartedGame) {
            dao.upsertProfile(current.copy(hasStartedGame = true))
        }
    }

    suspend fun saveBlueprint(design: SpacecraftDesign) {
        dao.upsertBlueprint(
            SavedBlueprintEntity(
                id = design.id,
                name = design.name.ifBlank { "کاوشگر فتح-۱" },
                slotsData = design.serializeSlots(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun unlockPart(partId: String, cost: Int): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val unlocked = profile.unlockedPartsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()

        if (partId in unlocked) return true
        if (profile.credits < cost) return false

        unlocked.add(partId)
        dao.upsertProfile(
            profile.copy(
                credits = profile.credits - cost,
                unlockedPartsCsv = unlocked.joinToString(",")
            )
        )
        return true
    }

    suspend fun recordMissionOutcome(
        missionId: Int,
        succeeded: Boolean,
        starsEarned: Int,
        score: Int,
        baseRewardCredits: Int
    ): Pair<Int, Int?> {
        val existing = dao.getMissionProgress(missionId) ?: MissionProgressEntity(
            missionId = missionId,
            isUnlocked = true,
            isCompleted = false,
            starsEarned = 0,
            bestScore = 0
        )

        var creditsAwarded = 0
        var newlyUnlockedId: Int? = null

        if (succeeded) {
            val previousStars = existing.starsEarned
            val newBestStars = maxOf(previousStars, starsEarned)
            val newBestScore = maxOf(existing.bestScore, score)

            // Full reward on first completion, star-improvement bonus on replay, plus small research stipend
            creditsAwarded = if (!existing.isCompleted) {
                baseRewardCredits + (starsEarned * 15)
            } else if (starsEarned > previousStars) {
                ((starsEarned - previousStars) * 25) + 15
            } else {
                20
            }

            dao.upsertMissionProgress(
                existing.copy(
                    isUnlocked = true,
                    isCompleted = true,
                    starsEarned = newBestStars,
                    bestScore = newBestScore
                )
            )

            // Unlock next mission if locked
            val nextId = missionId + 1
            if (nextId <= 50) {
                val nextProgress = dao.getMissionProgress(nextId)
                if (nextProgress != null && !nextProgress.isUnlocked) {
                    dao.upsertMissionProgress(nextProgress.copy(isUnlocked = true))
                    newlyUnlockedId = nextId
                }
            }

            val profile = dao.getProfileOnce()
            if (profile != null) {
                dao.upsertProfile(
                    profile.copy(
                        credits = profile.credits + creditsAwarded,
                        hasStartedGame = true,
                        lastMissionId = (newlyUnlockedId ?: missionId).coerceIn(1, 50)
                    )
                )
            }
        } else {
            // Even a failed test flight grants a tiny telemetry analysis bonus if score > 30
            if (score > 30) {
                creditsAwarded = 10
                val profile = dao.getProfileOnce()
                if (profile != null) {
                    dao.upsertProfile(
                        profile.copy(
                            credits = profile.credits + creditsAwarded,
                            hasStartedGame = true,
                            lastMissionId = missionId
                        )
                    )
                }
            }
        }

        return creditsAwarded to newlyUnlockedId
    }

    private suspend fun seedInitialState(hasStarted: Boolean) {
        dao.clearMissionProgress()
        dao.clearBlueprints()

        // Initially unlock the first 5 missions (Chapter 1) out of 50!
        val initialMissions = (1..50).map { id ->
            MissionProgressEntity(
                missionId = id,
                isUnlocked = id <= 5,
                isCompleted = false,
                starsEarned = 0,
                bestScore = 0
            )
        }
        dao.upsertAllMissionProgress(initialMissions)

        val starter = PartsCatalog.starterBlueprint()
        dao.upsertBlueprint(
            SavedBlueprintEntity(
                id = 1,
                name = starter.name,
                slotsData = starter.serializeSlots(),
                updatedAt = System.currentTimeMillis()
            )
        )

        dao.upsertProfile(
            PlayerProfileEntity(
                id = 1,
                credits = 160,
                unlockedPartsCsv = PartsCatalog.initialUnlockedPartIds.joinToString(","),
                hasStartedGame = hasStarted,
                lastMissionId = 1
            )
        )
    }
}
