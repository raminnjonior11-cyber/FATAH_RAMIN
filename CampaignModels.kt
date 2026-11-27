package com.example.model

data class Chapter(
    val id: Int,
    val titleFa: String,
    val subtitleFa: String,
    val planetPrimaryHex: Long,
    val planetSecondaryHex: Long,
    val atmosphereGlowHex: Long,
    val hasRings: Boolean = false
)

data class Mission(
    val id: Int,
    val chapterId: Int,
    val indexInChapter: Int,
    val titleFa: String,
    val targetNameFa: String,
    val briefingFa: String,
    val educationalDiscoveryFa: String,
    val altitudeLabelFa: String,
    val difficulty: Int, // 1..5
    val minNetPower: Int,
    val minComms: Int,
    val minScience: Int,
    val minStability: Int,
    val minThermal: Int,
    val maxMassKg: Int,
    val requiredCategory: PartCategory? = null,
    val rewardCredits: Int
)

data class RequirementCheck(
    val labelFa: String,
    val currentValueFa: String,
    val targetValueFa: String,
    val isMet: Boolean,
    val adviceFa: String
)

data class MissionReadiness(
    val isReady: Boolean,
    val checks: List<RequirementCheck>,
    val engineeringScore: Int // 0..100
)

data class MissionProgress(
    val missionId: Int,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val starsEarned: Int,
    val bestScore: Int
)

data class MissionSimulationResult(
    val missionId: Int,
    val succeeded: Boolean,
    val totalScore: Int,
    val engineeringScore: Int,
    val operationsScore: Int,
    val starsEarned: Int,
    val creditsAwarded: Int,
    val newlyUnlockedMissionId: Int?,
    val summaryFa: String
)
