package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.audio.SoundEffectsManager
import com.example.data.CampaignCatalog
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
import com.example.ui.theme.SpaceNavyDark
import com.example.ui.theme.SpaceNavySurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextIcePrimary
import com.example.ui.theme.TextSlateSecondary
import com.example.ui.theme.TitaniumPanel
import com.example.ui.theme.toPersianDigits
import com.example.ui.workshop.drawSpacecraft3D
import com.example.viewmodel.FathUiState
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class ScienceNode(
    val id: Int,
    val xFrac: Float,
    val yFrac: Float,
    val collected: Boolean = false
)

@Composable
fun MissionSimulationScreen(
    uiState: FathUiState,
    soundManager: SoundEffectsManager,
    onSimulationFinished: (missionId: Int, operationsScore: Int) -> Unit,
    onRetry: () -> Unit,
    onNextMission: (Int) -> Unit,
    onReturnToWorkshop: () -> Unit,
    onReturnToCampaign: () -> Unit
) {
    val mission = uiState.selectedMission
    val chapter = CampaignCatalog.chapterById(mission.chapterId)
    val readiness = uiState.selectedMissionReadiness
    val result = uiState.lastSimulationResult

    var runKey by remember { mutableIntStateOf(0) }
    var progress by remember(runKey) { mutableFloatStateOf(0f) }
    var operationsScore by remember(runKey) { mutableIntStateOf(46) }
    var scanBeamAlpha by remember(runKey) { mutableFloatStateOf(0f) }
    var alignRingAlpha by remember(runKey) { mutableFloatStateOf(0f) }
    var scanCooldownMs by remember(runKey) { mutableLongStateOf(0L) }
    var alignCooldownMs by remember(runKey) { mutableLongStateOf(0L) }
    var collectedNodesCount by remember(runKey) { mutableIntStateOf(0) }
    var simulationDone by remember(runKey) { mutableStateOf(false) }

    val scienceNodes = remember(runKey) {
        val rng = Random(mission.id * 97 + runKey)
        mutableStateListOf<ScienceNode>().apply {
            for (i in 0 until 5) {
                add(
                    ScienceNode(
                        id = i,
                        xFrac = 0.18f + rng.nextFloat() * 0.64f,
                        yFrac = 0.20f + rng.nextFloat() * 0.44f
                    )
                )
            }
        }
    }

    val phaseIndex = when {
        progress < 0.25f -> 0
        progress < 0.50f -> 1
        progress < 0.80f -> 2
        else -> 3
    }
    val phaseLabel = when (phaseIndex) {
        0 -> "مرحله ۱: استقرار در مدار هدف"
        1 -> "مرحله ۲: کالیبراسیون پنل‌ها و حسگرها"
        2 -> "مرحله ۳: جمع‌آوری داده‌های علمی (نقاط درخشان را لمس کنید!)"
        else -> "مرحله ۴: ارسال داده‌ها به ایستگاه زمین"
    }

    // Play launch sound when simulation starts
    LaunchedEffect(runKey, mission.id) {
        soundManager.play(SoundEffect.LAUNCH)
        val totalDurationMs = 11000L
        val tickMs = 50L
        var elapsed = 0L

        while (elapsed < totalDurationMs) {
            delay(tickMs)
            elapsed += tickMs
            progress = (elapsed.toFloat() / totalDurationMs).coerceIn(0f, 1f)
            if (scanBeamAlpha > 0f) scanBeamAlpha = (scanBeamAlpha - 0.045f).coerceAtLeast(0f)
            if (alignRingAlpha > 0f) alignRingAlpha = (alignRingAlpha - 0.045f).coerceAtLeast(0f)
            if (scanCooldownMs > 0L) scanCooldownMs = (scanCooldownMs - tickMs).coerceAtLeast(0L)
            if (alignCooldownMs > 0L) alignCooldownMs = (alignCooldownMs - tickMs).coerceAtLeast(0L)
        }

        simulationDone = true
        onSimulationFinished(mission.id, operationsScore.coerceIn(0, 100))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SpaceLabBackdrop(quality = uiState.settings.graphicsQuality)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 700.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Telemetry Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = onReturnToWorkshop,
                        modifier = Modifier.testTag("sim_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = TextIcePrimary
                        )
                    }
                    Column {
                        Text(
                            text = "ماموریت ${mission.id.toPersianDigits()}: ${mission.titleFa}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextIcePrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${mission.targetNameFa}  •  ${mission.altitudeLabelFa}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TelemetryCyan
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(TitaniumPanel)
                        .border(1.dp, TelemetryCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "داده: ${operationsScore.toPersianDigits()}٪",
                        style = MaterialTheme.typography.labelMedium,
                        color = TelemetryCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Phase Progress Card
            LabPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = phaseLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextIcePrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${(progress * 100).toInt().toPersianDigits()}٪",
                        style = MaterialTheme.typography.labelLarge,
                        color = SolarGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = if (readiness.isReady) TelemetryCyan else SolarGold,
                    trackColor = SpaceNavyDark
                )
            }

            // Interactive Orbital Flight Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(DeepSpaceVoid.copy(alpha = 0.82f))
                    .border(1.2.dp, PanelBorder, RoundedCornerShape(22.dp))
                    .testTag("simulation_canvas")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(runKey, simulationDone) {
                            detectTapGestures { tapOffset ->
                                if (simulationDone) return@detectTapGestures
                                for (i in scienceNodes.indices) {
                                    val node = scienceNodes[i]
                                    if (node.collected) continue
                                    val nx = node.xFrac * size.width
                                    val ny = node.yFrac * size.height
                                    if (hypot(tapOffset.x - nx, tapOffset.y - ny) < 62f) {
                                        scienceNodes[i] = node.copy(collected = true)
                                        collectedNodesCount++
                                        operationsScore = (operationsScore + 9).coerceAtMost(100)
                                        soundManager.play(SoundEffect.SCIENCE_PING)
                                        break
                                    }
                                }
                            }
                        }
                ) {
                    val planetCenter = Offset(size.width * 0.5f, size.height * 0.92f)
                    val planetRadius = size.minDimension * 0.44f

                    // Planet Atmospheric Glow
                    if (uiState.settings.graphicsQuality.enableGlowEffects) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(chapter.atmosphereGlowHex).copy(alpha = 0.40f),
                                    Color.Transparent
                                ),
                                center = planetCenter,
                                radius = planetRadius * 1.48f
                            ),
                            radius = planetRadius * 1.48f,
                            center = planetCenter
                        )
                    }

                    // Target Planet Sphere
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(chapter.planetPrimaryHex),
                                Color(chapter.planetSecondaryHex)
                            ),
                            start = Offset(planetCenter.x - planetRadius, planetCenter.y - planetRadius),
                            end = Offset(planetCenter.x + planetRadius, planetCenter.y + planetRadius)
                        ),
                        radius = planetRadius,
                        center = planetCenter
                    )

                    if (chapter.hasRings) {
                        drawOval(
                            color = Color(chapter.atmosphereGlowHex).copy(alpha = 0.58f),
                            topLeft = Offset(planetCenter.x - planetRadius * 1.65f, planetCenter.y - planetRadius * 0.35f),
                            size = Size(planetRadius * 3.3f, planetRadius * 0.65f),
                            style = Stroke(width = 6f)
                        )
                    }

                    // Orbital Trajectory Arc
                    val orbitRx = size.width * 0.42f
                    val orbitRy = size.height * 0.44f
                    val orbitOrigin = Offset(size.width * 0.5f, size.height * 0.68f)

                    if (uiState.settings.graphicsQuality.enableOrbitalTrails) {
                        val arcPath = Path()
                        for (step in 0..40) {
                            val a = PI + (step / 40.0) * PI
                            val x = orbitOrigin.x + cos(a).toFloat() * orbitRx
                            val y = orbitOrigin.y + sin(a).toFloat() * orbitRy
                            if (step == 0) arcPath.moveTo(x, y) else arcPath.lineTo(x, y)
                        }
                        drawPath(
                            path = arcPath,
                            color = TelemetryCyan.copy(alpha = 0.32f),
                            style = Stroke(width = 2.2f, cap = StrokeCap.Round)
                        )
                    }

                    // Compute spacecraft orbital position along arc
                    val angle = PI + (0.08 + progress * 0.84) * PI
                    val craftPos = Offset(
                        x = orbitOrigin.x + cos(angle).toFloat() * orbitRx,
                        y = orbitOrigin.y + sin(angle).toFloat() * orbitRy
                    )

                    // Spectral Scan Cone Beam toward planet
                    if (scanBeamAlpha > 0.01f) {
                        val cone = Path().apply {
                            moveTo(craftPos.x, craftPos.y)
                            lineTo(planetCenter.x - planetRadius * 0.35f, planetCenter.y - planetRadius * 0.72f)
                            lineTo(planetCenter.x + planetRadius * 0.35f, planetCenter.y - planetRadius * 0.72f)
                            close()
                        }
                        drawPath(
                            path = cone,
                            color = TelemetryCyan.copy(alpha = 0.28f * scanBeamAlpha)
                        )
                    }

                    // Antenna Alignment Telemetry Ring
                    if (alignRingAlpha > 0.01f) {
                        val ringR = (1.15f - alignRingAlpha) * 140f + 35f
                        drawCircle(
                            color = NominalEmerald.copy(alpha = alignRingAlpha * 0.8f),
                            radius = ringR,
                            center = craftPos,
                            style = Stroke(width = 3.2f)
                        )
                    }

                    // Interactive Science Data Nodes (visible after 15% progress)
                    val pulse = 0.65f + 0.35f * sin(progress * 26f)
                    if (progress >= 0.12f) {
                        scienceNodes.forEach { node ->
                            if (!node.collected) {
                                val pos = Offset(node.xFrac * size.width, node.yFrac * size.height)
                                drawCircle(
                                    color = SolarGold.copy(alpha = 0.22f * pulse),
                                    radius = 28f + pulse * 6f,
                                    center = pos
                                )
                                drawCircle(
                                    color = SolarGold,
                                    radius = 12f,
                                    center = pos,
                                    style = Stroke(width = 2.4f)
                                )
                                drawCircle(
                                    color = TextIcePrimary,
                                    radius = 5f,
                                    center = pos
                                )
                            }
                        }
                    }

                    // Render Player's Actual 3D Spacecraft flying in orbit!
                    drawSpacecraft3D(
                        design = uiState.activeDesign,
                        center = craftPos,
                        scale = size.minDimension * 0.095f,
                        yawDeg = (progress * 320f) % 360f,
                        pitchDeg = 18f,
                        pulse = pulse,
                        showThrusterPlume = !simulationDone,
                        quality = uiState.settings.graphicsQuality
                    )
                }

                // Telemetry badge at top-end of canvas
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SpaceNavySurface.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "نقاط علمی ثبت‌شده: ${collectedNodesCount.toPersianDigits()} از ۵",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Interactive Flight Operations Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpacePrimaryButton(
                    text = if (scanCooldownMs > 0L) "آماده‌سازی اسکن..." else "اسکن طیفی (+علمی)",
                    icon = Icons.Filled.Radar,
                    enabled = !simulationDone && scanCooldownMs == 0L,
                    accentColor = TelemetryCyan,
                    onClick = {
                        scanBeamAlpha = 1f
                        scanCooldownMs = 2400L
                        operationsScore = (operationsScore + 8).coerceAtMost(100)
                        soundManager.play(SoundEffect.BOOST_PULSE)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sim_spectral_scan_button")
                )

                SpacePrimaryButton(
                    text = if (alignCooldownMs > 0L) "در حال هم‌ترازی..." else "تنظیم آنتن (+سیگنال)",
                    icon = Icons.Filled.SatelliteAlt,
                    enabled = !simulationDone && alignCooldownMs == 0L,
                    accentColor = NominalEmerald,
                    onClick = {
                        alignRingAlpha = 1f
                        alignCooldownMs = 2600L
                        operationsScore = (operationsScore + 7).coerceAtMost(100)
                        soundManager.play(SoundEffect.SCIENCE_PING)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sim_align_dish_button")
                )
            }
        }

        // Mission Results Overlay
        AnimatedVisibility(
            visible = result != null && simulationDone,
            enter = fadeIn()
        ) {
            result?.let { res ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepSpaceVoid.copy(alpha = 0.86f))
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LabPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .verticalScroll(rememberScrollState()),
                        borderColor = if (res.succeeded) NominalEmerald else AlertCoral,
                        containerColor = SpaceNavySurface.copy(alpha = 0.96f),
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (res.succeeded) NominalEmerald.copy(alpha = 0.2f)
                                        else AlertCoral.copy(alpha = 0.2f)
                                    )
                            ) {
                                Icon(
                                    imageVector = if (res.succeeded) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = if (res.succeeded) NominalEmerald else AlertCoral,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (res.succeeded) "ماموریت با موفقیت انجام شد!" else "نیاز به بهینه‌سازی فضاپیما",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextIcePrimary,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            StarRatingRow(starsEarned = res.starsEarned, starSize = 34.dp)

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = res.summaryFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSlateSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Score & Reward Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ResultMetricBox("امتیاز کل", "${res.totalScore.toPersianDigits()}٪", TelemetryCyan, Modifier.weight(1f))
                                ResultMetricBox("مهندسی", "${res.engineeringScore.toPersianDigits()}٪", NominalEmerald, Modifier.weight(1f))
                                ResultMetricBox("پاداش پژوهش", "+${res.creditsAwarded.toPersianDigits()}", SolarGold, Modifier.weight(1f))
                            }

                            res.newlyUnlockedMissionId?.let { nextId ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NominalEmerald.copy(alpha = 0.16f))
                                        .border(1.dp, NominalEmerald.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "ماموریت جدید باز شد: ماموریت ${nextId.toPersianDigits()}!",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NominalEmerald,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            // Educational Science Discovery Card
                            if (res.succeeded) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(TitaniumPanel.copy(alpha = 0.8f))
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Science,
                                            contentDescription = null,
                                            tint = TelemetryCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "یافته علمی ماموریت",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TelemetryCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = mission.educationalDiscoveryFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextIcePrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (res.succeeded && mission.id < 50) {
                                SpacePrimaryButton(
                                    text = "ماموریت بعدی (${(mission.id + 1).toPersianDigits()})",
                                    icon = Icons.Filled.RocketLaunch,
                                    accentColor = NominalEmerald,
                                    onClick = { onNextMission(mission.id + 1) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("result_next_mission_button")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SpaceSecondaryButton(
                                    text = "کارگاه فضایی",
                                    icon = Icons.Filled.Build,
                                    onClick = onReturnToWorkshop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("result_workshop_button")
                                )
                                SpaceSecondaryButton(
                                    text = "تکرار پرواز",
                                    icon = Icons.Filled.Replay,
                                    onClick = {
                                        onRetry()
                                        runKey++
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("result_retry_button")
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            SpaceSecondaryButton(
                                text = "نقشه ماموریت‌ها",
                                icon = Icons.Filled.Explore,
                                onClick = onReturnToCampaign,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TitaniumPanel.copy(alpha = 0.85f))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSlateSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
