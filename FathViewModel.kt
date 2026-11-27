package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffect
import com.example.audio.SoundEffectsManager
import com.example.data.CampaignCatalog
import com.example.data.FathRepository
import com.example.data.PartsCatalog
import com.example.data.PlayerProfile
import com.example.data.local.FathDatabase
import com.example.data.local.SettingsRepository
import com.example.model.AttachmentSlot
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
import com.example.model.Mission
import com.example.model.MissionProgress
import com.example.model.MissionReadiness
import com.example.model.MissionSimulationResult
import com.example.model.SpacecraftDesign
import com.example.model.SpacecraftStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FathUiState(
    val isLoaded: Boolean = false,
    val profile: PlayerProfile = PlayerProfile(),
    val missionProgress: Map<Int, MissionProgress> = emptyMap(),
    val settings: GameSettings = GameSettings(),
    val activeDesign: SpacecraftDesign = PartsCatalog.starterBlueprint(),
    val activeStats: SpacecraftStats = PartsCatalog.starterBlueprint().computeStats(PartsCatalog.partsById),
    val selectedMissionId: Int = 1,
    val selectedSlot: AttachmentSlot = AttachmentSlot.CORE,
    val selectedChapterId: Int = 1,
    val lastSimulationResult: MissionSimulationResult? = null,
    val toastMessageFa: String? = null
) {
    val selectedMission: Mission
        get() = CampaignCatalog.missionsById[selectedMissionId] ?: CampaignCatalog.missions.first()

    val selectedMissionReadiness: MissionReadiness
        get() = CampaignCatalog.evaluateReadiness(activeDesign, selectedMission)

    val totalStarsEarned: Int
        get() = missionProgress.values.sumOf { it.starsEarned }

    val completedMissionsCount: Int
        get() = missionProgress.values.count { it.isCompleted }

    val unlockedMissionsCount: Int
        get() = missionProgress.values.count { it.isUnlocked }
}

class FathViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FathDatabase.getInstance(application)
    private val repository = FathRepository(database.fathDao())
    private val settingsRepository = SettingsRepository(application)
    val soundManager = SoundEffectsManager()

    private val activeDesignFlow = MutableStateFlow(PartsCatalog.starterBlueprint())
    private val selectedMissionIdFlow = MutableStateFlow(1)
    private val selectedSlotFlow = MutableStateFlow(AttachmentSlot.CORE)
    private val selectedChapterIdFlow = MutableStateFlow(1)
    private val lastResultFlow = MutableStateFlow<MissionSimulationResult?>(null)
    private val toastMessageFlow = MutableStateFlow<String?>(null)
    private val isLoadedFlow = MutableStateFlow(false)

    private data class SelectionSlice(
        val design: SpacecraftDesign,
        val missionId: Int,
        val slot: AttachmentSlot,
        val chapterId: Int,
        val result: MissionSimulationResult?,
        val toast: String?,
        val isLoaded: Boolean
    )

    private val selectionSliceFlow = combine(
        activeDesignFlow,
        selectedMissionIdFlow,
        selectedSlotFlow,
        selectedChapterIdFlow,
        lastResultFlow
    ) { design, missionId, slot, chapterId, result ->
        SelectionSlice(design, missionId, slot, chapterId, result, null, false)
    }.combine(toastMessageFlow) { slice, toast ->
        slice.copy(toast = toast)
    }.combine(isLoadedFlow) { slice, loaded ->
        slice.copy(isLoaded = loaded)
    }

    val uiState: StateFlow<FathUiState> = combine(
        repository.profileFlow,
        repository.missionProgressFlow,
        settingsRepository.settingsFlow,
        selectionSliceFlow
    ) { profile, progress, settings, slice ->
        soundManager.isEnabled = settings.soundEnabled
        soundManager.volume = settings.soundVolume
        FathUiState(
            isLoaded = slice.isLoaded,
            profile = profile,
            missionProgress = progress,
            settings = settings,
            activeDesign = slice.design,
            activeStats = slice.design.computeStats(PartsCatalog.partsById),
            selectedMissionId = slice.missionId,
            selectedSlot = slice.slot,
            selectedChapterId = slice.chapterId,
            lastSimulationResult = slice.result,
            toastMessageFa = slice.toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FathUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            repository.blueprintsFlow.collect { blueprints ->
                val first = blueprints.firstOrNull()
                if (first != null && !isLoadedFlow.value) {
                    activeDesignFlow.value = first
                }
                isLoadedFlow.value = true
            }
        }
    }

    fun startNewGame() {
        soundManager.play(SoundEffect.LAUNCH)
        viewModelScope.launch {
            repository.startNewGame()
            activeDesignFlow.value = PartsCatalog.starterBlueprint()
            selectedMissionIdFlow.value = 1
            selectedChapterIdFlow.value = 1
            selectedSlotFlow.value = AttachmentSlot.CORE
            lastResultFlow.value = null
            showToast("ماموریت جدید آزمایشگاه فتح آغاز شد")
        }
    }

    fun continueGame() {
        soundManager.play(SoundEffect.UI_CLICK)
        viewModelScope.launch {
            repository.markGameStarted()
            val lastMissionId = uiState.value.profile.lastMissionId
            val mission = CampaignCatalog.missionsById[lastMissionId] ?: CampaignCatalog.missions.first()
            selectedMissionIdFlow.value = mission.id
            selectedChapterIdFlow.value = mission.chapterId
        }
    }

    fun selectChapter(chapterId: Int) {
        soundManager.play(SoundEffect.UI_CLICK)
        selectedChapterIdFlow.value = chapterId.coerceIn(1, 10)
    }

    fun selectMission(missionId: Int) {
        soundManager.play(SoundEffect.UI_CLICK)
        val mission = CampaignCatalog.missionsById[missionId] ?: return
        selectedMissionIdFlow.value = mission.id
        selectedChapterIdFlow.value = mission.chapterId
        lastResultFlow.value = null
    }

    fun selectSlot(slot: AttachmentSlot) {
        soundManager.play(SoundEffect.UI_CLICK)
        selectedSlotFlow.value = slot
    }

    fun attachPart(slot: AttachmentSlot, partId: String) {
        val part = PartsCatalog.partsById[partId] ?: return
        if (slot !in part.compatibleSlots) return

        val unlocked = uiState.value.profile.unlockedPartIds
        if (partId !in unlocked) {
            showToast("ابتدا این قطعه را با امتیاز پژوهش آزاد کنید")
            return
        }

        val current = activeDesignFlow.value
        val updated = current.copy(slots = current.slots + (slot to partId))
        activeDesignFlow.value = updated
        soundManager.play(SoundEffect.ATTACH_PART)
        viewModelScope.launch {
            repository.saveBlueprint(updated)
            repository.markGameStarted()
        }
    }

    fun removePartFromSlot(slot: AttachmentSlot) {
        val current = activeDesignFlow.value
        if (!current.slots.containsKey(slot)) return
        val updated = current.copy(slots = current.slots - slot)
        activeDesignFlow.value = updated
        soundManager.play(SoundEffect.REMOVE_PART)
        viewModelScope.launch {
            repository.saveBlueprint(updated)
        }
    }

    fun renameSpacecraft(newName: String) {
        val trimmed = newName.trim().take(24)
        if (trimmed.isEmpty()) return
        val updated = activeDesignFlow.value.copy(name = trimmed)
        activeDesignFlow.value = updated
        viewModelScope.launch {
            repository.saveBlueprint(updated)
        }
    }

    fun applyRecommendedBuild() {
        val mission = uiState.value.selectedMission
        val unlocked = uiState.value.profile.unlockedPartIds
        val suggested = PartsCatalog.suggestDesignForMission(
            mission = mission,
            unlockedPartIds = unlocked,
            currentName = activeDesignFlow.value.name
        )
        activeDesignFlow.value = suggested
        soundManager.play(SoundEffect.ATTACH_PART)
        viewModelScope.launch {
            repository.saveBlueprint(suggested)
            repository.markGameStarted()
        }
        showToast("چیدمان پیشنهادی برای «${mission.titleFa}» اعمال شد")
    }

    fun resetDesignToStarter() {
        val starter = PartsCatalog.starterBlueprint()
        activeDesignFlow.value = starter
        soundManager.play(SoundEffect.REMOVE_PART)
        viewModelScope.launch {
            repository.saveBlueprint(starter)
        }
        showToast("طراحی فضاپیما به حالت پایه بازگشت")
    }

    fun unlockPart(partId: String) {
        val part = PartsCatalog.partsById[partId] ?: return
        viewModelScope.launch {
            val success = repository.unlockPart(part.id, part.unlockCost)
            if (success) {
                soundManager.play(SoundEffect.SCIENCE_PING)
                showToast("قطعه «${part.nameFa}» آزاد شد!")
            } else {
                soundManager.play(SoundEffect.MISSION_ALERT)
                showToast("امتیاز پژوهش کافی نیست")
            }
        }
    }

    fun completeSimulation(
        missionId: Int,
        operationsScore: Int
    ) {
        val mission = CampaignCatalog.missionsById[missionId] ?: return
        val readiness = CampaignCatalog.evaluateReadiness(activeDesignFlow.value, mission)
        val clampedOps = operationsScore.coerceIn(0, 100)
        val totalScore = ((readiness.engineeringScore * 0.65f) + (clampedOps * 0.35f)).toInt().coerceIn(0, 100)
        val succeeded = readiness.isReady && totalScore >= 55

        val stars = when {
            !succeeded -> 0
            totalScore >= 88 -> 3
            totalScore >= 72 -> 2
            else -> 1
        }

        viewModelScope.launch {
            val (creditsAwarded, newlyUnlockedId) = repository.recordMissionOutcome(
                missionId = mission.id,
                succeeded = succeeded,
                starsEarned = stars,
                score = totalScore,
                baseRewardCredits = mission.rewardCredits
            )

            val summary = if (succeeded) {
                when (stars) {
                    3 -> "عملکرد بی‌نقص! تمام داده‌های علمی با کیفیت عالی به مرکز کنترل رسیدند."
                    2 -> "ماموریت با موفقیت کامل شد و تله‌متری علمی پایدار ثبت گردید."
                    else -> "ماموریت انجام شد؛ با ارتقای ابزارها می‌توانید ۳ ستاره کامل بگیرید."
                }
            } else {
                val firstMissing = readiness.checks.firstOrNull { !it.isMet }
                firstMissing?.adviceFa ?: "توان عملیاتی فضاپیما برای تکمیل اسکن کافی نبود. به کارگاه بازگردید."
            }

            if (succeeded) {
                soundManager.play(SoundEffect.MISSION_SUCCESS)
            } else {
                soundManager.play(SoundEffect.MISSION_ALERT)
            }

            lastResultFlow.value = MissionSimulationResult(
                missionId = mission.id,
                succeeded = succeeded,
                totalScore = totalScore,
                engineeringScore = readiness.engineeringScore,
                operationsScore = clampedOps,
                starsEarned = stars,
                creditsAwarded = creditsAwarded,
                newlyUnlockedMissionId = newlyUnlockedId,
                summaryFa = summary
            )
        }
    }

    fun clearLastResult() {
        lastResultFlow.value = null
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        soundManager.play(SoundEffect.UI_CLICK)
        viewModelScope.launch {
            settingsRepository.setGraphicsQuality(quality)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setSoundEnabled(enabled)
            if (enabled) {
                soundManager.isEnabled = true
                soundManager.play(SoundEffect.UI_CLICK)
            }
        }
    }

    fun setSoundVolume(volume: Float) {
        viewModelScope.launch {
            settingsRepository.setSoundVolume(volume)
        }
    }

    fun playTestSound() {
        soundManager.play(SoundEffect.SCIENCE_PING)
    }

    fun playUiClick() {
        soundManager.play(SoundEffect.UI_CLICK)
    }

    fun clearToast() {
        toastMessageFlow.value = null
    }

    private fun showToast(message: String) {
        toastMessageFlow.value = message
    }
}
