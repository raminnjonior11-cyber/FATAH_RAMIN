package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.LabPanelCard
import com.example.ui.components.SpacePrimaryButton
import com.example.ui.components.SpaceSecondaryButton
import com.example.ui.components.TelemetryChip
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.NominalEmerald
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SpaceNavyDark
import com.example.ui.theme.SpaceNavySurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextIcePrimary
import com.example.ui.theme.TextSlateSecondary
import com.example.ui.theme.TitaniumPanel
import com.example.ui.theme.toPersianDigits
import com.example.viewmodel.FathUiState

@Composable
fun MainMenuScreen(
    uiState: FathUiState,
    onContinueClick: () -> Unit,
    onNewGameConfirmed: () -> Unit,
    onOpenWorkshop: () -> Unit,
    onOpenCampaign: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var showNewGameDialog by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "menu_glow")
    val emblemGlow by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_glow"
    )

    val canContinue = uiState.profile.hasStartedGame || uiState.completedMissionsCount > 0

    Box(modifier = Modifier.fillMaxSize()) {
        // Space Laboratory observation deck hero image
        Image(
            painter = painterResource(id = R.drawable.img_space_lab_hero_1795769041950),
            contentDescription = "آزمایشگاه فضایی فَتح",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic dark-blue aerospace vignette overlay so Persian text pops cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to DeepSpaceVoid.copy(alpha = 0.72f),
                            0.38f to SpaceNavyDark.copy(alpha = 0.45f),
                            0.70f to SpaceNavyDark.copy(alpha = 0.86f),
                            1.0f to DeepSpaceVoid.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SpaceNavySurface.copy(alpha = 0.82f))
                        .border(1.dp, TelemetryCyan.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(NominalEmerald.copy(alpha = emblemGlow))
                    )
                    Text(
                        text = "آزمایشگاه مداری آماده است",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextIcePrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SpaceNavySurface.copy(alpha = 0.82f))
                        .border(1.dp, SolarGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = "امتیاز پژوهش",
                            tint = SolarGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${uiState.profile.credits.toPersianDigits()} پژوهش",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Glowing Center Emblem & Title "فَتح"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    TelemetryCyan.copy(alpha = 0.25f * emblemGlow),
                                    SpaceNavySurface.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(TelemetryCyan, SolarGold)),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Filled.RocketLaunch,
                        contentDescription = "نشان فَتح",
                        tint = TelemetryCyan,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "فَتح",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = TextIcePrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("main_title_fath")
                )

                Text(
                    text = "آزمایشگاه طراحی فضاپیمای پژوهشی و کاوش کیهانی",
                    style = MaterialTheme.typography.titleMedium,
                    color = TelemetryCyan,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "۱۰ فصل  •  ۵۰ ماموریت علمی  •  کارگاه سه‌بعدی",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSlateSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Player Progress Summary Card
            LabPanelCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SpaceNavySurface.copy(alpha = 0.84f),
                borderColor = PanelBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TelemetryChip(
                        label = "ستاره‌ها",
                        value = "${uiState.totalStarsEarned.toPersianDigits()} / ۱۵۰",
                        icon = Icons.Filled.Star,
                        tint = SolarGold,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryChip(
                        label = "ماموریت‌ها",
                        value = "${uiState.completedMissionsCount.toPersianDigits()} / ۵۰",
                        icon = Icons.Filled.Explore,
                        tint = TelemetryCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Action Deck: Continue, New Game, Workshop, Campaign, Settings
            LabPanelCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SpaceNavySurface.copy(alpha = 0.90f),
                borderColor = TelemetryCyan.copy(alpha = 0.45f),
                contentPadding = PaddingValues(16.dp)
            ) {
                SpacePrimaryButton(
                    text = if (canContinue) {
                        "ادامه بازی (ماموریت ${uiState.profile.lastMissionId.toPersianDigits()})"
                    } else {
                        "ادامه بازی"
                    },
                    icon = Icons.Filled.PlayArrow,
                    enabled = canContinue,
                    onClick = onContinueClick,
                    accentColor = TelemetryCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("continue_game_button")
                )

                Spacer(modifier = Modifier.height(10.dp))

                SpacePrimaryButton(
                    text = "بازی جدید",
                    icon = Icons.Filled.RocketLaunch,
                    onClick = {
                        if (canContinue) {
                            showNewGameDialog = true
                        } else {
                            onNewGameConfirmed()
                        }
                    },
                    accentColor = SolarGold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_game_button")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpaceSecondaryButton(
                        text = "کارگاه فضایی",
                        icon = Icons.Filled.Build,
                        onClick = onOpenWorkshop,
                        borderColor = TelemetryCyan.copy(alpha = 0.65f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_workshop_button")
                    )
                    SpaceSecondaryButton(
                        text = "نقشه فصل‌ها",
                        icon = Icons.Filled.Explore,
                        onClick = onOpenCampaign,
                        borderColor = SolarGold.copy(alpha = 0.65f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_campaign_button")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SpaceSecondaryButton(
                    text = "تنظیمات گرافیک و صدا",
                    icon = Icons.Filled.Settings,
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_settings_button")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "نسخه ۱.۰  •  کیفیت گرافیک: ${uiState.settings.graphicsQuality.titleFa}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSlateSecondary,
                modifier = Modifier.alpha(0.8f)
            )
        }
    }

    if (showNewGameDialog) {
        AlertDialog(
            onDismissRequest = { showNewGameDialog = false },
            containerColor = SpaceNavySurface,
            titleContentColor = TextIcePrimary,
            textContentColor = TextSlateSecondary,
            title = {
                Text(
                    text = "شروع بازی جدید",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "با شروع بازی جدید، پیشرفت ماموریت‌ها و امتیاز پژوهش فعلی بازنشانی می‌شود و ۵ ماموریت اول آزاد خواهند شد. ادامه می‌دهید؟",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showNewGameDialog = false
                        onNewGameConfirmed()
                    },
                    modifier = Modifier.testTag("confirm_new_game_button")
                ) {
                    Text(text = "شروع مجدد", color = AlertCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewGameDialog = false }) {
                    Text(text = "انصراف", color = TelemetryCyan)
                }
            }
        )
    }
}
