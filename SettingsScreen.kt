package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GraphicsQuality
import com.example.ui.components.LabPanelCard
import com.example.ui.components.SpaceLabBackdrop
import com.example.ui.components.SpaceSecondaryButton
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.NominalEmerald
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SpaceNavySurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextIcePrimary
import com.example.ui.theme.TextSlateSecondary
import com.example.ui.theme.TitaniumPanel
import com.example.ui.theme.toPersianDigits
import com.example.viewmodel.FathUiState

@Composable
fun SettingsScreen(
    uiState: FathUiState,
    onBack: () -> Unit,
    onSelectGraphicsQuality: (GraphicsQuality) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTestSound: () -> Unit,
    onResetProgressConfirmed: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }
    val settings = uiState.settings

    Box(modifier = Modifier.fillMaxSize()) {
        SpaceLabBackdrop(quality = settings.graphicsQuality)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = TextIcePrimary
                    )
                }
                Column {
                    Text(
                        text = "تنظیمات آزمایشگاه",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextIcePrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "بهینه‌سازی گرافیک، باتری و جلوه‌های صوتی",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSlateSecondary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Graphics Quality Section
                LabPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = TelemetryCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "کیفیت گرافیک و عملکرد",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextIcePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "حالت «متوسط» برای گوشی‌های میان‌رده مانند گلکسی A16 بهترین تعادل میان روانی و مصرف باتری را ارائه می‌دهد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSlateSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    GraphicsQuality.entries.forEach { quality ->
                        val selected = settings.graphicsQuality == quality
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) TelemetryCyan.copy(alpha = 0.20f)
                                    else TitaniumPanel.copy(alpha = 0.72f)
                                )
                                .border(
                                    width = 1.2.dp,
                                    color = if (selected) TelemetryCyan else PanelBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectGraphicsQuality(quality) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("graphics_option_${quality.name}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quality.titleFa,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) TelemetryCyan else TextIcePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = quality.descriptionFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSlateSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "انتخاب‌شده",
                                    tint = TelemetryCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Sound Settings Section
                LabPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = SolarGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "جلوه‌های صوتی آزمایشگاه",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextIcePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (settings.soundEnabled) "فعال" else "بی‌صدا",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (settings.soundEnabled) NominalEmerald else TextSlateSecondary
                                )
                            }
                        }

                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onToggleSound,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepSpaceVoid,
                                checkedTrackColor = TelemetryCyan
                            ),
                            modifier = Modifier.testTag("sound_toggle_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "بلندی صدا",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSlateSecondary
                        )
                        Text(
                            text = "${(settings.soundVolume * 100).toInt().toPersianDigits()}٪",
                            style = MaterialTheme.typography.labelLarge,
                            color = TelemetryCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = settings.soundVolume,
                        onValueChange = onVolumeChange,
                        enabled = settings.soundEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = TelemetryCyan,
                            activeTrackColor = TelemetryCyan,
                            inactiveTrackColor = TitaniumPanel
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sound_volume_slider")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    SpaceSecondaryButton(
                        text = "آزمایش صدای سامانه",
                        icon = Icons.Filled.GraphicEq,
                        enabled = settings.soundEnabled,
                        onClick = onTestSound,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_sound_button")
                    )
                }

                // Local Data & Reset Section
                LabPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = AlertCoral.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "مدیریت حافظه محلی",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextIcePrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "تمام طرح‌های فضاپیما، ستاره‌ها و پیشرفت ۵۰ ماموریت به صورت محلی روی دستگاه ذخیره می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSlateSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SpaceSecondaryButton(
                        text = "بازنشانی کل پیشرفت بازی",
                        icon = Icons.Filled.RestartAlt,
                        borderColor = AlertCoral.copy(alpha = 0.7f),
                        contentColor = AlertCoral,
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_progress_button")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = SpaceNavySurface,
            titleContentColor = TextIcePrimary,
            textContentColor = TextSlateSecondary,
            title = { Text("بازنشانی پیشرفت", fontWeight = FontWeight.Bold) },
            text = {
                Text("آیا مطمئن هستید؟ تمام ستاره‌ها و قطعات آزادشده به حالت اولیه بازمی‌گردند و ۵ ماموریت اول باز خواهند ماند.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgressConfirmed()
                    }
                ) {
                    Text("بازنشانی", color = AlertCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("انصراف", color = TelemetryCyan)
                }
            }
        )
    }
}
