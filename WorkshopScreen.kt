package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PartsCatalog
import com.example.model.AttachmentSlot
import com.example.model.PartCategory
import com.example.model.SpacecraftPart
import com.example.ui.components.LabPanelCard
import com.example.ui.components.SpaceLabBackdrop
import com.example.ui.components.SpacePrimaryButton
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.NominalEmerald
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SpaceNavyDark
import com.example.ui.theme.SpaceNavySurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextIcePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSlateSecondary
import com.example.ui.theme.TitaniumPanel
import com.example.ui.theme.toPersianDigits
import com.example.ui.workshop.Spacecraft3DViewport
import com.example.viewmodel.FathUiState

@Composable
fun WorkshopScreen(
    uiState: FathUiState,
    onBack: () -> Unit,
    onSelectSlot: (AttachmentSlot) -> Unit,
    onAttachPart: (AttachmentSlot, String) -> Unit,
    onRemovePart: (AttachmentSlot) -> Unit,
    onUnlockPart: (String) -> Unit,
    onApplyRecommended: () -> Unit,
    onRenameSpacecraft: (String) -> Unit,
    onLaunchMission: () -> Unit
) {
    var yawDegrees by remember { mutableFloatStateOf(28f) }
    var pitchDegrees by remember { mutableFloatStateOf(22f) }
    var zoom by remember { mutableFloatStateOf(1.08f) }
    var autoRotate by remember { mutableStateOf(false) }

    var selectedCategory by remember { mutableStateOf<PartCategory?>(null) }
    var filterBySelectedSlot by remember { mutableStateOf(true) }
    var showMissionChecklist by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var inspectedPart by remember { mutableStateOf<SpacecraftPart?>(null) }

    val mission = uiState.selectedMission
    val readiness = uiState.selectedMissionReadiness
    val stats = uiState.activeStats
    val selectedSlot = uiState.selectedSlot
    val installedInSelectedSlot = uiState.activeDesign.slots[selectedSlot]?.let { PartsCatalog.partsById[it] }

    val filteredParts = remember(selectedSlot, selectedCategory, filterBySelectedSlot) {
        PartsCatalog.allParts.filter { part ->
            val slotMatch = !filterBySelectedSlot || selectedSlot in part.compatibleSlots
            val catMatch = selectedCategory == null || part.category == selectedCategory
            slotMatch && catMatch
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SpaceLabBackdrop(quality = uiState.settings.graphicsQuality)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("workshop_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = TextIcePrimary
                        )
                    }
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showRenameDialog = true }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = uiState.activeDesign.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextIcePrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "تغییر نام فضاپیما",
                                tint = TelemetryCyan,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "ماموریت ${mission.id.toPersianDigits()}: ${mission.titleFa}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSlateSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Credits + Readiness Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TitaniumPanel)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = "امتیاز پژوهش",
                            tint = SolarGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = uiState.profile.credits.toPersianDigits(),
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (readiness.isReady) NominalEmerald.copy(alpha = 0.2f)
                                else SolarGold.copy(alpha = 0.2f)
                            )
                            .border(
                                1.dp,
                                if (readiness.isReady) NominalEmerald else SolarGold,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { showMissionChecklist = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("workshop_readiness_pill")
                    ) {
                        Icon(
                            imageVector = if (readiness.isReady) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = "وضعیت ماموریت",
                            tint = if (readiness.isReady) NominalEmerald else SolarGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (readiness.isReady) "آماده" else "نیازمندی",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (readiness.isReady) NominalEmerald else SolarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Responsive Body: Side-by-side on wide tablets, vertical split on phones (Galaxy A16)
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val isWide = maxWidth >= 720.dp

                val viewportSection: @Composable (Modifier) -> Unit = { mod ->
                    Column(modifier = mod) {
                        // Compact Live Telemetry Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatMiniPill("توان", stats.netPower, mission.minNetPower, Modifier.weight(1f))
                            StatMiniPill("علمی", stats.scienceScore, mission.minScience, Modifier.weight(1f))
                            StatMiniPill("مخابرات", stats.commsScore, mission.minComms, Modifier.weight(1f))
                            StatMiniPill("پایداری", stats.stabilityScore, mission.minStability, Modifier.weight(1f))
                            StatMiniPill("حرارت", stats.thermalProtection, mission.minThermal, Modifier.weight(1f))
                            StatMiniPill("جرم", stats.totalMassKg, mission.maxMassKg, Modifier.weight(1f), isMaxLimit = true)
                        }

                        // 3D Rotatable Preview Container
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(SpaceNavyDark.copy(alpha = 0.78f))
                                .border(1.2.dp, PanelBorder, RoundedCornerShape(20.dp))
                                .testTag("workshop_3d_viewport")
                        ) {
                            Spacecraft3DViewport(
                                design = uiState.activeDesign,
                                selectedSlot = selectedSlot,
                                yawDegrees = yawDegrees,
                                pitchDegrees = pitchDegrees,
                                zoom = zoom,
                                autoRotate = autoRotate,
                                quality = uiState.settings.graphicsQuality,
                                onRotateDelta = { dYaw, dPitch ->
                                    autoRotate = false
                                    yawDegrees = (yawDegrees + dYaw) % 360f
                                    pitchDegrees = (pitchDegrees + dPitch).coerceIn(-75f, 75f)
                                },
                                onZoomChange = { factor ->
                                    zoom = (zoom * factor).coerceIn(0.65f, 2.0f)
                                },
                                onSlotTapped = { tapped ->
                                    onSelectSlot(tapped)
                                    filterBySelectedSlot = true
                                }
                            )

                            // Touch Hint Badge (top-start)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DeepSpaceVoid.copy(alpha = 0.65f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "چرخش با لمس  •  بزرگ‌نمایی دو انگشتی",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSlateSecondary
                                )
                            }

                            // Active Slot Info Pill (bottom-start)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SpaceNavySurface.copy(alpha = 0.88f))
                                    .border(1.dp, TelemetryCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${selectedSlot.titleFa}: ${installedInSelectedSlot?.nameFa ?: "خالی"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextIcePrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (installedInSelectedSlot != null && selectedSlot != AttachmentSlot.CORE) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "حذف قطعه",
                                        tint = AlertCoral,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { onRemovePart(selectedSlot) }
                                            .testTag("remove_part_button")
                                    )
                                }
                            }

                            // Floating 3D Camera Controls (bottom-end)
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                            ) {
                                ViewportSmallControlButton(
                                    icon = Icons.Filled.Add,
                                    contentDescription = "بزرگ‌نمایی",
                                    active = false,
                                    onClick = { zoom = (zoom + 0.18f).coerceAtMost(2.0f) }
                                )
                                ViewportSmallControlButton(
                                    icon = Icons.Filled.Remove,
                                    contentDescription = "کوچک‌نمایی",
                                    active = false,
                                    onClick = { zoom = (zoom - 0.18f).coerceAtLeast(0.65f) }
                                )
                                ViewportSmallControlButton(
                                    icon = Icons.Filled.Autorenew,
                                    contentDescription = "چرخش خودکار",
                                    active = autoRotate,
                                    onClick = { autoRotate = !autoRotate }
                                )
                                ViewportSmallControlButton(
                                    icon = Icons.Filled.Refresh,
                                    contentDescription = "بازنشانی زاویه",
                                    active = false,
                                    onClick = {
                                        autoRotate = false
                                        yawDegrees = 28f
                                        pitchDegrees = 22f
                                        zoom = 1.08f
                                    }
                                )
                            }

                            // Smart Auto-Fit Button (top-end)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SolarGold.copy(alpha = 0.22f))
                                    .border(1.dp, SolarGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                    .clickable(onClick = onApplyRecommended)
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                                    .testTag("auto_fit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoFixHigh,
                                    contentDescription = "چیدمان پیشنهادی",
                                    tint = SolarGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "چیدمان هوشمند",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                val partsLibrarySection: @Composable (Modifier) -> Unit = { mod ->
                    Column(modifier = mod) {
                        // 9 Attachment Slots Strip
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(AttachmentSlot.entries) { slot ->
                                val isSelected = slot == selectedSlot
                                val hasPart = uiState.activeDesign.slots.containsKey(slot)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) TelemetryCyan.copy(alpha = 0.24f)
                                            else TitaniumPanel.copy(alpha = 0.75f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) TelemetryCyan else if (hasPart) NominalEmerald.copy(alpha = 0.5f) else PanelBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            onSelectSlot(slot)
                                            filterBySelectedSlot = true
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("slot_chip_${slot.name}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (hasPart) NominalEmerald else SolarGold.copy(alpha = 0.7f))
                                    )
                                    Text(
                                        text = slot.shortTitleFa,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) TelemetryCyan else TextIcePrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        // Filter Row: Compatible Only toggle + 5 Part Categories
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                FilterChipPill(
                                    label = if (filterBySelectedSlot) "سازگار با ${selectedSlot.shortTitleFa}" else "همه ۲۰ قطعه",
                                    selected = filterBySelectedSlot,
                                    accent = SolarGold,
                                    onClick = { filterBySelectedSlot = !filterBySelectedSlot }
                                )
                            }
                            item {
                                FilterChipPill(
                                    label = "همه دسته‌ها",
                                    selected = selectedCategory == null,
                                    accent = TelemetryCyan,
                                    onClick = { selectedCategory = null }
                                )
                            }
                            items(PartCategory.entries) { cat ->
                                FilterChipPill(
                                    label = cat.titleFa,
                                    selected = selectedCategory == cat,
                                    accent = TelemetryCyan,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == cat) null else cat
                                    }
                                )
                            }
                        }

                        // Parts List
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (filteredParts.isEmpty()) {
                                item {
                                    LabPanelCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "قطعه‌ای با این فیلتر برای بخش «${selectedSlot.titleFa}» یافت نشد. فیلتر دسته را به «همه دسته‌ها» تغییر دهید.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSlateSecondary
                                        )
                                    }
                                }
                            } else {
                                items(filteredParts, key = { it.id }) { part ->
                                    val isUnlocked = part.id in uiState.profile.unlockedPartIds
                                    val isCompatible = selectedSlot in part.compatibleSlots
                                    val isInstalledHere = uiState.activeDesign.slots[selectedSlot] == part.id

                                    PartLibraryCard(
                                        part = part,
                                        isUnlocked = isUnlocked,
                                        isCompatibleWithSlot = isCompatible,
                                        isInstalledHere = isInstalledHere,
                                        canAfford = uiState.profile.credits >= part.unlockCost,
                                        onInspect = { inspectedPart = part },
                                        onPrimaryAction = {
                                            if (!isUnlocked) {
                                                onUnlockPart(part.id)
                                            } else if (isCompatible) {
                                                if (isInstalledHere && selectedSlot != AttachmentSlot.CORE) {
                                                    onRemovePart(selectedSlot)
                                                } else {
                                                    onAttachPart(selectedSlot, part.id)
                                                }
                                            } else {
                                                // Auto-switch to part's first compatible slot and attach!
                                                val targetSlot = part.compatibleSlots.first()
                                                onSelectSlot(targetSlot)
                                                onAttachPart(targetSlot, part.id)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (isWide) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        viewportSection(Modifier.weight(1.1f).fillMaxHeight())
                        partsLibrarySection(Modifier.weight(0.9f).fillMaxHeight())
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        viewportSection(Modifier.fillMaxWidth().weight(0.49f))
                        partsLibrarySection(Modifier.fillMaxWidth().weight(0.51f))
                    }
                }
            }

            // Bottom Launch CTA Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SpaceNavySurface.copy(alpha = 0.94f))
                    .border(1.dp, PanelBorder.copy(alpha = 0.6f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "امتیاز مهندسی: ${readiness.engineeringScore.toPersianDigits()}٪",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (readiness.isReady) NominalEmerald else SolarGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (readiness.isReady) {
                            "فضاپیما آماده ماموریت ${mission.id.toPersianDigits()} است"
                        } else {
                            readiness.checks.firstOrNull { !it.isMet }?.adviceFa ?: "تجهیزات را تکمیل کنید"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSlateSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                SpacePrimaryButton(
                    text = "آغاز ماموریت",
                    icon = Icons.Filled.RocketLaunch,
                    onClick = onLaunchMission,
                    accentColor = if (readiness.isReady) NominalEmerald else SolarGold,
                    modifier = Modifier.testTag("workshop_launch_button")
                )
            }
        }
    }

    // Mission Requirements Checklist Dialog
    if (showMissionChecklist) {
        AlertDialog(
            onDismissRequest = { showMissionChecklist = false },
            containerColor = SpaceNavySurface,
            titleContentColor = TextIcePrimary,
            title = {
                Text(
                    text = "نیازمندی‌های ماموریت ${mission.id.toPersianDigits()}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = mission.briefingFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSlateSecondary
                    )
                    readiness.checks.forEach { check ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(TitaniumPanel.copy(alpha = 0.7f))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = check.labelFa,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextIcePrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "فعلی: ${check.currentValueFa}  |  هدف: ${check.targetValueFa}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (check.isMet) NominalEmerald else SolarGold
                                )
                            }
                            Icon(
                                imageVector = if (check.isMet) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (check.isMet) NominalEmerald else AlertCoral,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMissionChecklist = false }) {
                    Text("بستن", color = TelemetryCyan, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Educational Part Inspector Dialog
    inspectedPart?.let { part ->
        AlertDialog(
            onDismissRequest = { inspectedPart = null },
            containerColor = SpaceNavySurface,
            titleContentColor = TextIcePrimary,
            title = {
                Text(
                    text = part.nameFa,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "دسته: ${part.category.titleFa}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TelemetryCyan
                    )
                    Text(
                        text = part.descriptionFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextIcePrimary
                    )
                    Text(
                        text = "محل نصب مجاز: ${part.compatibleSlots.joinToString("، ") { it.titleFa }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarGold
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedPart = null }) {
                    Text("متوجه شدم", color = TelemetryCyan)
                }
            }
        )
    }

    // Spacecraft Rename Dialog
    if (showRenameDialog) {
        var draftName by remember(uiState.activeDesign.name) { mutableStateOf(uiState.activeDesign.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = SpaceNavySurface,
            titleContentColor = TextIcePrimary,
            title = { Text("نام‌گذاری فضاپیما", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(24) },
                    singleLine = true,
                    label = { Text("نام کاوشگر") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameSpacecraft(draftName)
                        showRenameDialog = false
                    }
                ) {
                    Text("ذخیره", color = TelemetryCyan, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("انصراف", color = TextSlateSecondary)
                }
            }
        )
    }
}

@Composable
private fun StatMiniPill(
    label: String,
    current: Int,
    target: Int,
    modifier: Modifier = Modifier,
    isMaxLimit: Boolean = false
) {
    val met = if (isMaxLimit) current in 1..target else current >= target
    val color = if (met) NominalEmerald else AlertCoral
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SpaceNavySurface.copy(alpha = 0.85f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSlateSecondary,
            maxLines = 1
        )
        Text(
            text = current.toPersianDigits(),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun ViewportSmallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (active) TelemetryCyan.copy(alpha = 0.28f) else SpaceNavySurface.copy(alpha = 0.84f))
            .border(1.dp, if (active) TelemetryCyan else PanelBorder, CircleShape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) TelemetryCyan else TextIcePrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else SpaceNavySurface.copy(alpha = 0.78f))
            .border(1.dp, if (selected) accent else PanelBorder.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else TextSlateSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun PartLibraryCard(
    part: SpacecraftPart,
    isUnlocked: Boolean,
    isCompatibleWithSlot: Boolean,
    isInstalledHere: Boolean,
    canAfford: Boolean,
    onInspect: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val borderColor = when {
        isInstalledHere -> NominalEmerald
        !isUnlocked -> SolarGold.copy(alpha = 0.45f)
        else -> PanelBorder
    }

    LabPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("part_card_${part.id}"),
        borderColor = borderColor,
        containerColor = if (isInstalledHere) TitaniumPanel.copy(alpha = 0.92f) else SpaceNavySurface.copy(alpha = 0.88f),
        contentPadding = PaddingValues(11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Color Swatch Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(part.primaryColorHex).copy(alpha = 0.25f))
                    .border(1.5.dp, Color(part.accentColorHex), RoundedCornerShape(10.dp))
                    .clickable(onClick = onInspect)
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.Info else Icons.Filled.Lock,
                    contentDescription = "توضیح علمی ${part.nameFa}",
                    tint = Color(part.accentColorHex),
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = part.nameFa,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextIcePrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val statsLine = buildList {
                    add("جرم ${part.massKg.toPersianDigits()}")
                    if (part.powerDelta != 0) {
                        val sign = if (part.powerDelta > 0) "+" else ""
                        add("توان $sign${part.powerDelta.toPersianDigits()}")
                    }
                    if (part.scienceScore > 0) add("علمی +${part.scienceScore.toPersianDigits()}")
                    if (part.commsScore > 0) add("مخابرات +${part.commsScore.toPersianDigits()}")
                    if (part.stabilityScore > 0) add("پایداری +${part.stabilityScore.toPersianDigits()}")
                    if (part.thermalProtection > 0) add("حرارت +${part.thermalProtection.toPersianDigits()}")
                }.take(4).joinToString("  •  ")
                Text(
                    text = statsLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSlateSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Action button: Unlock / Install / Remove
            val actionLabel = when {
                !isUnlocked -> "${part.unlockCost.toPersianDigits()} پژوهش"
                isInstalledHere -> "نصب‌شده"
                isCompatibleWithSlot -> "نصب"
                else -> "نصب خودکار"
            }
            val actionColor = when {
                !isUnlocked && canAfford -> SolarGold
                !isUnlocked -> TextMuted
                isInstalledHere -> NominalEmerald
                else -> TelemetryCyan
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(actionColor.copy(alpha = 0.2f))
                    .border(1.dp, actionColor, RoundedCornerShape(10.dp))
                    .clickable(enabled = isUnlocked || canAfford, onClick = onPrimaryAction)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("part_action_${part.id}")
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = actionColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
