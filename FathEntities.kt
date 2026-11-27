package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: Int,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val starsEarned: Int,
    val bestScore: Int
)

@Entity(tableName = "saved_blueprints")
data class SavedBlueprintEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val slotsData: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val credits: Int,
    val unlockedPartsCsv: String,
    val hasStartedGame: Boolean,
    val lastMissionId: Int
)
