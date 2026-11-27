package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FathDao {

    @Query("SELECT * FROM mission_progress ORDER BY missionId ASC")
    fun observeAllMissionProgress(): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE missionId = :missionId")
    suspend fun getMissionProgress(missionId: Int): MissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissionProgress(entity: MissionProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllMissionProgress(entities: List<MissionProgressEntity>)

    @Query("DELETE FROM mission_progress")
    suspend fun clearMissionProgress()

    @Query("SELECT * FROM saved_blueprints ORDER BY id ASC")
    fun observeAllBlueprints(): Flow<List<SavedBlueprintEntity>>

    @Query("SELECT * FROM saved_blueprints WHERE id = :id")
    suspend fun getBlueprint(id: Int): SavedBlueprintEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlueprint(entity: SavedBlueprintEntity)

    @Query("DELETE FROM saved_blueprints")
    suspend fun clearBlueprints()

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(entity: PlayerProfileEntity)
}
