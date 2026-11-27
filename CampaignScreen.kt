package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CampaignCatalog
import com.example.model.Chapter
import com.example.model.Mission
import com.example.model.MissionProgress
import com.example.ui.components.LabPanelCard
import com.example.ui.components.SpaceLabBackdrop
import com.example.ui.components.SpacePrimaryButton
import com.example.ui.components.SpaceSecondaryButton
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.NominalEmerald
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SpaceNavySurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextIcePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSlateSecondary
import com.example.ui.theme.TitaniumPanel
import com.example.ui.theme.toPersianDigits
import com.example.viewmodel.FathUiState

@Composable
fun CampaignScreen(
    uiState: FathUiState,
    onBack: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    onPrepareInWorkshop: (Int) -> Unit,
    onLaunchMission: (Int) -> Unit
) {
    val activeChapter = CampaignCatalog.chapterById(uiState.selectedChapterId)
    val chapterMissions = CampaignCatalog.missionsInChapter(activeChapter.id)

    Box(modifier = Modifier.fillMaxSize()) {
        SpaceLabBackdrop(quality = uiState.settings.graphicsQuality)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 700.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("campaign_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = TextIcePrimary
                        )
                    }
                    Column {
                        Text(
                            text = "نقشه ماموریت‌های فضایی",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextIcePrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "۱۰ فصل پژوهشی  •  ${uiState.completedMissionsCount.toPersianDigits()} از ۵۰ تکمیل‌شده",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSlateSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TitaniumPanel)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "ستاره‌ها",
                            tint = SolarGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = uiState.totalStarsEarned.toPersianDigits(),
                            style = MaterialTheme.typography.labelLarge,
                            color = SolarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Chapter Selector Row (10 Chapters)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(CampaignCatalog.chapters, key = { it.id }) { chapter ->
                    val missions = CampaignCatalog.missionsInChapter(chapter.id)
                    val unlockedAny = missions.any { uiState.missionProgress[it.id]?.isUnlocked == true }
                    val starsInChapter = missions.sumOf { uiState.missionProgress[it.id]?.starsEarned ?: 0 }
                    val selected = chapter.id == activeChapter.id

                    ChapterPillChip(
                        chapter = chapter,
                        isSelected = selected,
                        isUnlocked = unlockedAny,
                        stars = starsInChapter,
                        onClick = { onSelectChapter(chapter.id) }
                    )
                }
            }

            // Active Chapter Orbital Banner + 5 Mission Cards
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "chapter_header_${activeChapter.id}") {
                    ChapterBannerCard(
                        chapter = activeChapter,
                        starsEarned = chapterMissions.sumOf { uiState.missionProgress[it.id]?.starsEarned ?: 0 },
                        completedCount = chapterMissions.count { uiState.missionProgress[it.id]?.isCompleted == true }
                    )
                }

                items(chapterMissions, key = { it.id }) { mission ->
                    val progress = uiState.missionProgress[mission.id] ?: MissionProgress(
                        missionId = mission.id,
                        isUnlocked = mission.id <= 5,
                        isCompleted = false,
                        starsEarned = 0,
                        bestScore = 0
                    )
                    val readiness = CampaignCatalog.evaluateReadiness(uiState.activeDesign, mission)

                    MissionCard(
                        mission = mission,
                        progress = progress,
                        isSpacecraftReady = readiness.isReady,
                        onOpenWorkshop = { onPrepareInWorkshop(mission.id) },
                        onLaunch = { onLaunchMission(mission.id) }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun ChapterPillChip(
    chapter: Chapter,
    isSelected: Boolean,
    isUnlocked: Boolean,
    stars: Int,
    onClick: () -> Unit
) {
    val bgColor = when {
        isSelected -> TelemetryCyan.copy(alpha = 0.22f)
        isUnlocked -> TitaniumPanel.copy(alpha = 0.85f)
        else -> SpaceNavySurface.copy(alpha = 0.65f)
    }
    val borderColor = when {
        isSelected -> TelemetryCyan
        isUnlocked -> PanelBorder
        else -> PanelBorder.copy(alpha = 0.35f)
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.2.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("chapter_chip_${chapter.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(Color(chapter.planetPrimaryHex))
        )
        Text(
            text = "فصل ${chapter.id.toPersianDigits()}",
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) TelemetryCyan else if (isUnlocked) TextIcePrimary else TextMuted,
            fontWeight = FontWeight.Bold
        )
        if (!isUnlocked) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "قفل",
                tint = TextMuted,
                modifier = Modifier.size(13.dp)
            )
        } else if (stars > 0) {
            Text(
                text = "★${stars.toPersianDigits()}",
                style = MaterialTheme.typography.labelSmall,
                color = SolarGold
            )
        }
    }
}

@Composable
private fun ChapterBannerCard(
    chapter: Chapter,
    starsEarned: Int,
    completedCount: Int
) {
    LabPanelCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = Color(chapter.atmosphereGlowHex).copy(alpha = 0.65f),
        containerColor = SpaceNavySurface.copy(alpha = 0.92f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Procedural Planet Orb
            Canvas(modifier = Modifier.size(64.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.36f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(chapter.atmosphereGlowHex).copy(alpha = 0.38f),
                            Color.Transparent
                        ),
                        center = c,
                        radius = size.minDimension * 0.50f
                    ),
                    radius = size.minDimension * 0.50f,
                    center = c
                )
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(chapter.planetPrimaryHex), Color(chapter.planetSecondaryHex)),
                        start = Offset(c.x - r, c.y - r),
                        end = Offset(c.x + r, c.y + r)
                    ),
                    radius = r,
                    center = c
                )
                if (chapter.hasRings) {
                    drawOval(
                        color = Color(chapter.atmosphereGlowHex).copy(alpha = 0.72f),
                        topLeft = Offset(c.x - r * 1.45f, c.y - r * 0.35f),
                        size = androidx.compose.ui.geometry.Size(r * 2.9f, r * 0.7f),
                        style = Stroke(width = 3f)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.titleFa,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextIcePrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = chapter.subtitleFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSlateSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تکمیل: ${completedCount.toPersianDigits()} از ۵",
                        style = MaterialTheme.typography.labelMedium,
                        color = TelemetryCyan
                    )
                    Text(
                        text = "ستاره: ${starsEarned.toPersianDigits()} از ۱۵",
                        style = MaterialTheme.typography.labelMedium,
                        color = SolarGold
                    )
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: Mission,
    progress: MissionProgress,
    isSpacecraftReady: Boolean,
    onOpenWorkshop: () -> Unit,
    onLaunch: () -> Unit
) {
    val locked = !progress.isUnlocked
    val borderColor = when {
        locked -> PanelBorder.copy(alpha = 0.35f)
        progress.isCompleted -> NominalEmerald.copy(alpha = 0.65f)
        isSpacecraftReady -> TelemetryCyan.copy(alpha = 0.75f)
        else -> SolarGold.copy(alpha = 0.55f)
    }

    LabPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_card_${mission.id}"),
        borderColor = borderColor,
        containerColor = if (locked) SpaceNavySurface.copy(alpha = 0.55f) else SpaceNavySurface.copy(alpha = 0.90f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (locked) TitaniumPanel.copy(alpha = 0.5f)
                            else if (progress.isCompleted) NominalEmerald.copy(alpha = 0.2f)
                            else TelemetryCyan.copy(alpha = 0.2f)
                        )
                ) {
                    if (locked) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "قفل",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    } else if (progress.isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "تکمیل‌شده",
                            tint = NominalEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = mission.id.toPersianDigits(),
                            style = MaterialTheme.typography.titleMedium,
                            color = TelemetryCyan,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ماموریت ${mission.id.toPersianDigits()}: ${mission.titleFa}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (locked) TextMuted else TextIcePrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${mission.targetNameFa}  •  ${mission.altitudeLabelFa}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (locked) TextMuted else TelemetryCyan
                    )
                }
            }

            if (!locked) {
                StarRatingRow(starsEarned = progress.starsEarned, starSize = 18.dp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = mission.briefingFa,
            style = MaterialTheme.typography.bodySmall,
            color = if (locked) TextMuted else TextSlateSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Quick engineering requirement summary pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MiniReqPill("توان ${mission.minNetPower.toPersianDigits()}+", locked)
            MiniReqPill("علمی ${mission.minScience.toPersianDigits()}+", locked)
            MiniReqPill("مخابرات ${mission.minComms.toPersianDigits()}+", locked)
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Science,
                    contentDescription = "پاداش",
                    tint = if (locked) TextMuted else SolarGold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "+${mission.rewardCredits.toPersianDigits()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (locked) TextMuted else SolarGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (!locked) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpaceSecondaryButton(
                    text = "طراحی در کارگاه",
                    icon = Icons.Filled.Build,
                    onClick = onOpenWorkshop,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mission_workshop_button_${mission.id}")
                )
                SpacePrimaryButton(
                    text = if (isSpacecraftReady) "پرتاب ماموریت" else "آزمایش پرواز",
                    icon = Icons.Filled.RocketLaunch,
                    onClick = onLaunch,
                    accentColor = if (isSpacecraftReady) NominalEmerald else SolarGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mission_launch_button_${mission.id}")
                )
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "برای بازگشایی، ماموریت ${(mission.id - 1).toPersianDigits()} را با موفقیت تکمیل کنید.",
                style = MaterialTheme.typography.labelSmall,
                color = AlertCoral.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun MiniReqPill(text: String, locked: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(TitaniumPanel.copy(alpha = if (locked) 0.45f else 0.9f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (locked) TextMuted else TextIcePrimary
        )
    }
}
