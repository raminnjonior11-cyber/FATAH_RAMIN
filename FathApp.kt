package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.CampaignScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MissionSimulationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorkshopScreen
import com.example.ui.theme.FathTheme
import com.example.ui.theme.SpaceNavySurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextIcePrimary
import com.example.viewmodel.FathViewModel

object FathRoutes {
    const val MAIN_MENU = "main_menu"
    const val CAMPAIGN = "campaign"
    const val WORKSHOP = "workshop"
    const val SIMULATION = "simulation"
    const val SETTINGS = "settings"
}

@Composable
fun FathApp(
    viewModel: FathViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessageFa) {
        val msg = uiState.toastMessageFa ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    FathTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = FathRoutes.MAIN_MENU
            ) {
                composable(FathRoutes.MAIN_MENU) {
                    MainMenuScreen(
                        uiState = uiState,
                        onContinueClick = {
                            viewModel.continueGame()
                            navController.navigate(FathRoutes.CAMPAIGN)
                        },
                        onNewGameConfirmed = {
                            viewModel.startNewGame()
                            navController.navigate(FathRoutes.CAMPAIGN)
                        },
                        onOpenWorkshop = {
                            viewModel.playUiClick()
                            navController.navigate(FathRoutes.WORKSHOP)
                        },
                        onOpenCampaign = {
                            viewModel.playUiClick()
                            navController.navigate(FathRoutes.CAMPAIGN)
                        },
                        onOpenSettings = {
                            viewModel.playUiClick()
                            navController.navigate(FathRoutes.SETTINGS)
                        }
                    )
                }

                composable(FathRoutes.CAMPAIGN) {
                    CampaignScreen(
                        uiState = uiState,
                        onBack = {
                            viewModel.playUiClick()
                            navController.popBackStack()
                        },
                        onSelectChapter = { chapterId ->
                            viewModel.selectChapter(chapterId)
                        },
                        onPrepareInWorkshop = { missionId ->
                            viewModel.selectMission(missionId)
                            navController.navigate(FathRoutes.WORKSHOP)
                        },
                        onLaunchMission = { missionId ->
                            viewModel.selectMission(missionId)
                            navController.navigate(FathRoutes.SIMULATION)
                        }
                    )
                }

                composable(FathRoutes.WORKSHOP) {
                    WorkshopScreen(
                        uiState = uiState,
                        onBack = {
                            viewModel.playUiClick()
                            navController.popBackStack()
                        },
                        onSelectSlot = { slot -> viewModel.selectSlot(slot) },
                        onAttachPart = { slot, partId -> viewModel.attachPart(slot, partId) },
                        onRemovePart = { slot -> viewModel.removePartFromSlot(slot) },
                        onUnlockPart = { partId -> viewModel.unlockPart(partId) },
                        onApplyRecommended = { viewModel.applyRecommendedBuild() },
                        onRenameSpacecraft = { name -> viewModel.renameSpacecraft(name) },
                        onLaunchMission = {
                            viewModel.clearLastResult()
                            navController.navigate(FathRoutes.SIMULATION)
                        }
                    )
                }

                composable(FathRoutes.SIMULATION) {
                    MissionSimulationScreen(
                        uiState = uiState,
                        soundManager = viewModel.soundManager,
                        onSimulationFinished = { missionId, opsScore ->
                            viewModel.completeSimulation(missionId, opsScore)
                        },
                        onRetry = {
                            viewModel.clearLastResult()
                        },
                        onNextMission = { nextMissionId ->
                            viewModel.selectMission(nextMissionId)
                            navController.navigate(FathRoutes.WORKSHOP) {
                                popUpTo(FathRoutes.CAMPAIGN) { inclusive = false }
                            }
                        },
                        onReturnToWorkshop = {
                            viewModel.clearLastResult()
                            navController.navigate(FathRoutes.WORKSHOP) {
                                popUpTo(FathRoutes.CAMPAIGN) { inclusive = false }
                            }
                        },
                        onReturnToCampaign = {
                            viewModel.clearLastResult()
                            navController.popBackStack(FathRoutes.CAMPAIGN, inclusive = false)
                        }
                    )
                }

                composable(FathRoutes.SETTINGS) {
                    SettingsScreen(
                        uiState = uiState,
                        onBack = {
                            viewModel.playUiClick()
                            navController.popBackStack()
                        },
                        onSelectGraphicsQuality = { quality ->
                            viewModel.setGraphicsQuality(quality)
                        },
                        onToggleSound = { enabled ->
                            viewModel.setSoundEnabled(enabled)
                        },
                        onVolumeChange = { vol ->
                            viewModel.setSoundVolume(vol)
                        },
                        onTestSound = {
                            viewModel.playTestSound()
                        },
                        onResetProgressConfirmed = {
                            viewModel.startNewGame()
                        }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(bottom = 68.dp, start = 16.dp, end = 16.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SpaceNavySurface,
                    contentColor = TextIcePrimary,
                    actionColor = TelemetryCyan
                )
            }
        }
    }
}
