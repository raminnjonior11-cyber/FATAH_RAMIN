package com.example.ui.workshop

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.PartsCatalog
import com.example.model.AttachmentSlot
import com.example.model.GraphicsQuality
import com.example.model.PartVisualShape
import com.example.model.SpacecraftDesign
import com.example.model.SpacecraftPart
import com.example.ui.theme.NominalEmerald
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextIcePrimary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float)

private data class Face3D(
    val points: List<Vec3>,
    val fillColor: Color,
    val strokeColor: Color,
    val strokeWidth: Float = 1.2f,
    val emissive: Boolean = false
)

private data class ProjectedFace(
    val screenPoints: List<Offset>,
    val avgDepth: Float,
    val shadedColor: Color,
    val strokeColor: Color,
    val strokeWidth: Float
)

/**
 * Interactive 3D-projected spacecraft viewport for the Workshop.
 * Supports 1-finger drag rotation, 2-finger pinch zoom, and direct tap on 3D attachment slots.
 */
@Composable
fun Spacecraft3DViewport(
    design: SpacecraftDesign,
    selectedSlot: AttachmentSlot,
    yawDegrees: Float,
    pitchDegrees: Float,
    zoom: Float,
    autoRotate: Boolean,
    quality: GraphicsQuality,
    onRotateDelta: (deltaYaw: Float, deltaPitch: Float) -> Unit,
    onZoomChange: (newZoom: Float) -> Unit,
    onSlotTapped: (AttachmentSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "workshop_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val autoSpinOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_spin"
    )

    val effectiveYaw = if (autoRotate) (yawDegrees + autoSpinOffset) % 360f else yawDegrees
    var projectedAnchors by remember { mutableStateOf<Map<AttachmentSlot, Offset>>(emptyMap()) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    if (gestureZoom != 1f) {
                        onZoomChange(gestureZoom)
                    }
                    if (pan.x != 0f || pan.y != 0f) {
                        onRotateDelta(pan.x * 0.45f, -pan.y * 0.35f)
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    var nearestSlot: AttachmentSlot? = null
                    var nearestDist = Float.MAX_VALUE
                    projectedAnchors.forEach { (slot, pos) ->
                        val d = hypot(tapOffset.x - pos.x, tapOffset.y - pos.y)
                        if (d < nearestDist && d < 66f) {
                            nearestDist = d
                            nearestSlot = slot
                        }
                    }
                    nearestSlot?.let { onSlotTapped(it) }
                }
            }
    ) {
        val center = Offset(size.width * 0.5f, size.height * 0.50f)
        val baseScale = min(size.width, size.height) * 0.165f * zoom.coerceIn(0.6f, 2.2f)

        // Draw holographic space laboratory turntable base
        drawLaboratoryHolodeck(
            center = center,
            scale = baseScale,
            yawDeg = effectiveYaw,
            pitchDeg = pitchDegrees,
            quality = quality,
            pulse = pulse
        )

        // Render full 3D shaded spacecraft
        drawSpacecraft3D(
            design = design,
            center = center,
            scale = baseScale,
            yawDeg = effectiveYaw,
            pitchDeg = pitchDegrees,
            pulse = pulse,
            showThrusterPlume = false,
            quality = quality
        )

        // Compute & draw interactive 3D attachment slot indicators
        val anchorMap = mutableMapOf<AttachmentSlot, Offset>()
        AttachmentSlot.entries.forEach { slot ->
            val p = projectPoint(
                point = Vec3(slot.anchorX, slot.anchorY, slot.anchorZ),
                yawDeg = effectiveYaw,
                pitchDeg = pitchDegrees,
                center = center,
                scale = baseScale
            )
            anchorMap[slot] = p.first

            val isSelected = slot == selectedSlot
            val isOccupied = design.slots.containsKey(slot)
            val ringRadius = if (isSelected) 16f + pulse * 4f else 9f
            val ringColor = when {
                isSelected -> TelemetryCyan
                isOccupied -> NominalEmerald.copy(alpha = 0.55f)
                else -> SolarGold.copy(alpha = 0.65f)
            }

            if (isSelected && quality.enableGlowEffects) {
                drawCircle(
                    color = TelemetryCyan.copy(alpha = 0.18f * pulse),
                    radius = ringRadius * 1.55f,
                    center = p.first
                )
            }
            drawCircle(
                color = ringColor,
                radius = ringRadius,
                center = p.first,
                style = Stroke(width = if (isSelected) 2.6f else 1.4f)
            )
            if (isSelected) {
                drawCircle(
                    color = TelemetryCyan,
                    radius = 3.5f,
                    center = p.first
                )
            }
        }
        projectedAnchors = anchorMap
    }
}

private fun DrawScope.drawLaboratoryHolodeck(
    center: Offset,
    scale: Float,
    yawDeg: Float,
    pitchDeg: Float,
    quality: GraphicsQuality,
    pulse: Float
) {
    val gridY = 1.95f
    val ringSegments = if (quality == GraphicsQuality.LOW) 20 else 36
    val outerR = 2.6f
    val innerR = 1.45f

    // Subtle radial lab spotlight behind spacecraft
    if (quality.enableGlowEffects) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(TelemetryCyan.copy(alpha = 0.13f * pulse), Color.Transparent),
                center = center,
                radius = scale * 3.1f
            ),
            radius = scale * 3.1f,
            center = center
        )
    }

    // Concentric holodeck rings projected onto floor plane (y = gridY in model space -> actually z = -1.65)
    for (r in listOf(innerR, outerR)) {
        val path = Path()
        for (i in 0..ringSegments) {
            val a = (i.toFloat() / ringSegments) * 2f * PI.toFloat()
            val pt = projectPoint(
                Vec3(cos(a) * r, sin(a) * r, -1.65f),
                yawDeg,
                pitchDeg,
                center,
                scale
            ).first
            if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = path,
            color = TelemetryCyan.copy(alpha = if (r == outerR) 0.25f else 0.16f),
            style = Stroke(width = if (r == outerR) 1.5f else 1f)
        )
    }

    // Radial spokes on turntable
    val spokeCount = quality.gridDensity
    for (i in 0 until spokeCount) {
        val a = (i.toFloat() / spokeCount) * 2f * PI.toFloat()
        val p1 = projectPoint(Vec3(cos(a) * 0.45f, sin(a) * 0.45f, -1.65f), yawDeg, pitchDeg, center, scale).first
        val p2 = projectPoint(Vec3(cos(a) * outerR, sin(a) * outerR, -1.65f), yawDeg, pitchDeg, center, scale).first
        drawLine(
            color = TelemetryCyan.copy(alpha = 0.12f),
            start = p1,
            end = p2,
            strokeWidth = 1f
        )
    }

    // Tiny reference axis cross at bottom
    val pCenter = projectPoint(Vec3(0f, 0f, -1.65f), yawDeg, pitchDeg, center, scale).first
    drawCircle(
        color = TelemetryCyan.copy(alpha = 0.28f),
        radius = 3.5f,
        center = pCenter
    )
    val _unused = gridY
}

/**
 * Reusable 3D projected spacecraft renderer used by both the Workshop and the live Mission Simulation!
 */
fun DrawScope.drawSpacecraft3D(
    design: SpacecraftDesign,
    center: Offset,
    scale: Float,
    yawDeg: Float,
    pitchDeg: Float,
    pulse: Float,
    showThrusterPlume: Boolean,
    quality: GraphicsQuality
) {
    val faces = mutableListOf<Face3D>()
    val catalog = PartsCatalog.partsById

    design.slots.forEach { (slot, partId) ->
        val part = catalog[partId] ?: return@forEach
        buildPartGeometry(
            faces = faces,
            part = part,
            slot = slot,
            pulse = pulse,
            showThrusterPlume = showThrusterPlume
        )
    }

    // Light vector in camera space (top-front-right)
    val lightDir = normalize(Vec3(0.45f, -0.55f, 0.72f))

    val projected = faces.mapNotNull { face ->
        val transformed = face.points.map { rotatePoint(it, yawDeg, pitchDeg) }
        if (transformed.size < 3) return@mapNotNull null

        // Compute face normal for shading
        val e1 = Vec3(
            transformed[1].x - transformed[0].x,
            transformed[1].y - transformed[0].y,
            transformed[1].z - transformed[0].z
        )
        val e2 = Vec3(
            transformed[2].x - transformed[0].x,
            transformed[2].y - transformed[0].y,
            transformed[2].z - transformed[0].z
        )
        val normal = normalize(
            Vec3(
                e1.y * e2.z - e1.z * e2.y,
                e1.z * e2.x - e1.x * e2.z,
                e1.x * e2.y - e1.y * e2.x
            )
        )

        val avgDepth = transformed.map { it.z }.average().toFloat()
        val screenPts = transformed.map { pt ->
            val perspective = 7.5f / (7.5f - pt.z).coerceAtLeast(1.8f)
            Offset(
                x = center.x + pt.x * scale * perspective,
                y = center.y + pt.y * scale * perspective
            )
        }

        val brightness = if (face.emissive) {
            1.0f
        } else {
            val ndl = kotlin.math.abs(normal.x * lightDir.x + normal.y * lightDir.y + normal.z * lightDir.z)
            0.46f + ndl * 0.62f
        }

        val shaded = Color(
            red = (face.fillColor.red * brightness).coerceIn(0f, 1f),
            green = (face.fillColor.green * brightness).coerceIn(0f, 1f),
            blue = (face.fillColor.blue * brightness).coerceIn(0f, 1f),
            alpha = face.fillColor.alpha
        )

        ProjectedFace(
            screenPoints = screenPts,
            avgDepth = avgDepth,
            shadedColor = shaded,
            strokeColor = face.strokeColor,
            strokeWidth = face.strokeWidth
        )
    }.sortedBy { it.avgDepth } // Painter's algorithm: far -> near

    projected.forEach { pf ->
        val path = Path().apply {
            pf.screenPoints.forEachIndexed { idx, pt ->
                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
            close()
        }
        drawPath(path = path, color = pf.shadedColor)
        if (quality != GraphicsQuality.LOW || pf.strokeWidth >= 1.3f) {
            drawPath(
                path = path,
                color = pf.strokeColor,
                style = Stroke(width = pf.strokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}

private fun buildPartGeometry(
    faces: MutableList<Face3D>,
    part: SpacecraftPart,
    slot: AttachmentSlot,
    pulse: Float,
    showThrusterPlume: Boolean
) {
    val primary = Color(part.primaryColorHex)
    val accent = Color(part.accentColorHex)
    val stroke = Color(0xFF0A1428).copy(alpha = 0.72f)
    val ox = slot.anchorX
    val oy = slot.anchorY
    val oz = slot.anchorZ
    val isLeft = slot == AttachmentSlot.LEFT_WING || slot == AttachmentSlot.SIDE_PORT
    val sideSign = if (isLeft) -1f else 1f

    when (part.visualShape) {
        PartVisualShape.HEX_BUS -> {
            addPrism(faces, ox, oy, oz, 0.76f, 1.55f, 6, primary, stroke)
            addPrism(faces, ox, oy - 0.1f, oz, 0.80f, 0.28f, 6, accent, stroke)
        }
        PartVisualShape.OCTAGON_CHASSIS -> {
            addPrism(faces, ox, oy, oz, 0.86f, 1.65f, 8, primary, stroke)
            addPrism(faces, ox, oy - 0.45f, oz, 0.90f, 0.22f, 8, accent, stroke)
            addPrism(faces, ox, oy + 0.45f, oz, 0.90f, 0.22f, 8, accent, stroke)
        }
        PartVisualShape.BIO_LAB_CYLINDER -> {
            addPrism(faces, ox, oy, oz, 0.84f, 1.72f, 10, primary, stroke)
            addBox(faces, ox, oy, oz + 0.72f, 0.48f, 0.92f, 0.24f, accent.copy(alpha = 0.85f), TelemetryCyan, emissive = true)
        }
        PartVisualShape.THERMAL_SHIELD -> {
            val zOff = if (slot == AttachmentSlot.BOTTOM_VENTRAL) oz else oz
            val yOff = if (slot == AttachmentSlot.NOSE) oy - 0.1f else oy
            addCone(faces, ox, yOff, zOff, 0.88f, 0.48f, 8, primary, accent, pointUp = slot == AttachmentSlot.NOSE)
        }
        PartVisualShape.GYRO_RING -> {
            addPrism(faces, ox, oy, oz, 0.68f, 0.34f, 8, primary, stroke)
            addPrism(faces, ox, oy, oz, 0.42f, 0.48f, 8, accent, TelemetryCyan.copy(alpha = 0.8f), emissive = true)
        }
        PartVisualShape.SOLAR_WING_STD -> {
            // Mounting strut
            addBox(faces, sideSign * 0.92f, oy, oz, 0.45f, 0.12f, 0.12f, Color(0xFFB8C7DE), stroke)
            // Twin solar panels with cyan grid frame
            addBox(faces, sideSign * 1.95f, oy, oz, 1.72f, 0.86f, 0.06f, primary, accent)
            addBox(faces, sideSign * 1.95f, oy, oz + 0.04f, 1.56f, 0.72f, 0.02f, Color(0xFF143D7A), accent.copy(alpha = 0.85f))
        }
        PartVisualShape.SOLAR_WING_ADV -> {
            addBox(faces, sideSign * 0.92f, oy, oz, 0.48f, 0.14f, 0.14f, SolarGold, stroke)
            addBox(faces, sideSign * 2.15f, oy, oz, 2.15f, 1.02f, 0.07f, primary, accent)
            addBox(faces, sideSign * 2.15f, oy - 0.25f, oz + 0.045f, 1.95f, 0.34f, 0.02f, Color(0xFF1D4EA8), SolarGold)
            addBox(faces, sideSign * 2.15f, oy + 0.25f, oz + 0.045f, 1.95f, 0.34f, 0.02f, Color(0xFF1D4EA8), SolarGold)
        }
        PartVisualShape.ION_THRUSTER -> {
            addCone(faces, ox, oy + 0.05f, oz, 0.48f, 0.62f, 8, primary, stroke, pointUp = false)
            val glowAlpha = if (showThrusterPlume) (0.72f + 0.25f * pulse) else (0.35f + 0.25f * pulse)
            val plumeLen = if (showThrusterPlume) 1.15f else 0.48f
            addCone(
                faces,
                ox,
                oy + 0.42f,
                oz,
                0.32f,
                plumeLen,
                6,
                accent.copy(alpha = glowAlpha),
                TelemetryCyan.copy(alpha = glowAlpha),
                pointUp = false,
                emissive = true
            )
        }
        PartVisualShape.BATTERY_PACK -> {
            addBox(faces, ox, oy, oz, 0.34f, 0.68f, 0.34f, primary, stroke)
            addBox(faces, ox, oy, oz + 0.18f, 0.18f, 0.46f, 0.06f, accent, NominalEmerald, emissive = true)
        }
        PartVisualShape.SPECTROMETER -> {
            addBox(faces, ox, oy, oz, 0.56f, 0.54f, 0.48f, primary, stroke)
            addPrism(faces, ox, oy - 0.36f, oz, 0.22f, 0.34f, 6, accent, TelemetryCyan, emissive = true)
        }
        PartVisualShape.UV_TELESCOPE -> {
            addPrism(faces, ox, oy - 0.15f, oz, 0.36f, 0.92f, 8, primary, stroke)
            addPrism(faces, ox, oy - 0.62f, oz, 0.30f, 0.12f, 8, accent, TelemetryCyan, emissive = true)
        }
        PartVisualShape.DUST_COLLECTOR -> {
            addBox(faces, ox, oy, oz, 0.68f, 0.52f, 0.16f, primary, accent)
            addBox(faces, ox, oy, oz - 0.12f, 0.54f, 0.38f, 0.08f, accent.copy(alpha = 0.72f), NominalEmerald, emissive = true)
        }
        PartVisualShape.PARABOLIC_DISH -> {
            // Dish pedestal + wide parabolic bowl + feed horn
            addBox(faces, ox, oy, oz - 0.22f, 0.16f, 0.16f, 0.36f, Color(0xFF9EB0CC), stroke)
            addDish(faces, ox, oy, oz + 0.18f, 0.72f, 0.32f, 8, primary, accent)
        }
        PartVisualShape.MAGNETOMETER_BOOM -> {
            addBox(faces, ox + sideSign * 0.42f, oy, oz, 0.92f, 0.08f, 0.08f, primary, stroke)
            addBox(faces, ox + sideSign * 0.90f, oy, oz, 0.22f, 0.22f, 0.22f, accent, TelemetryCyan, emissive = true)
        }
        PartVisualShape.STAR_TRACKER -> {
            addBox(faces, ox, oy, oz, 0.34f, 0.38f, 0.34f, primary, stroke)
            addCone(faces, ox + sideSign * 0.18f, oy - 0.24f, oz + 0.12f, 0.18f, 0.28f, 6, accent, TelemetryCyan, pointUp = true)
        }
        PartVisualShape.SURFACE_RADAR -> {
            addBox(faces, ox, oy, oz, 0.95f, 0.62f, 0.16f, primary, accent)
            addBox(faces, ox, oy, oz - 0.10f, 0.78f, 0.44f, 0.05f, accent.copy(alpha = 0.68f), SolarGold)
        }
        PartVisualShape.NAV_BEACON -> {
            addBox(faces, ox, oy, oz, 0.16f, 0.16f, 0.32f, primary, stroke)
            addBox(
                faces,
                ox,
                oy,
                oz + 0.22f,
                0.20f,
                0.20f,
                0.20f,
                accent.copy(alpha = 0.55f + 0.45f * pulse),
                TextIcePrimary,
                emissive = true
            )
        }
        PartVisualShape.GOLD_PLAQUE -> {
            addBox(faces, ox, oy, oz, 0.12f, 0.54f, 0.42f, primary, accent)
        }
        PartVisualShape.AZURE_FIN -> {
            addBox(faces, sideSign * 1.48f, oy + 0.15f, oz, 1.15f, 0.62f, 0.08f, primary, accent)
            addBox(faces, sideSign * 1.65f, oy + 0.15f, oz + 0.05f, 0.82f, 0.22f, 0.03f, accent, TelemetryCyan, emissive = true)
        }
        PartVisualShape.GLASS_DOME -> {
            addCone(
                faces,
                ox,
                oy - 0.08f,
                oz,
                0.56f,
                0.56f,
                8,
                primary.copy(alpha = 0.78f),
                accent,
                pointUp = true,
                emissive = true
            )
        }
    }
}

private fun addBox(
    faces: MutableList<Face3D>,
    cx: Float,
    cy: Float,
    cz: Float,
    w: Float,
    h: Float,
    d: Float,
    fill: Color,
    stroke: Color,
    emissive: Boolean = false
) {
    val hw = w * 0.5f
    val hh = h * 0.5f
    val hd = d * 0.5f
    val v = arrayOf(
        Vec3(cx - hw, cy - hh, cz - hd),
        Vec3(cx + hw, cy - hh, cz - hd),
        Vec3(cx + hw, cy + hh, cz - hd),
        Vec3(cx - hw, cy + hh, cz - hd),
        Vec3(cx - hw, cy - hh, cz + hd),
        Vec3(cx + hw, cy - hh, cz + hd),
        Vec3(cx + hw, cy + hh, cz + hd),
        Vec3(cx - hw, cy + hh, cz + hd)
    )
    val quads = arrayOf(
        intArrayOf(0, 1, 2, 3),
        intArrayOf(4, 5, 6, 7),
        intArrayOf(0, 1, 5, 4),
        intArrayOf(2, 3, 7, 6),
        intArrayOf(1, 2, 6, 5),
        intArrayOf(0, 3, 7, 4)
    )
    quads.forEach { q ->
        faces += Face3D(
            points = q.map { v[it] },
            fillColor = fill,
            strokeColor = stroke,
            emissive = emissive
        )
    }
}

private fun addPrism(
    faces: MutableList<Face3D>,
    cx: Float,
    cy: Float,
    cz: Float,
    radius: Float,
    height: Float,
    sides: Int,
    fill: Color,
    stroke: Color,
    emissive: Boolean = false
) {
    val hh = height * 0.5f
    val top = List(sides) { i ->
        val a = (i.toFloat() / sides) * 2f * PI.toFloat()
        Vec3(cx + cos(a) * radius, cy - hh, cz + sin(a) * radius)
    }
    val bottom = List(sides) { i ->
        val a = (i.toFloat() / sides) * 2f * PI.toFloat()
        Vec3(cx + cos(a) * radius, cy + hh, cz + sin(a) * radius)
    }
    faces += Face3D(top, fill, stroke, emissive = emissive)
    faces += Face3D(bottom, fill, stroke, emissive = emissive)
    for (i in 0 until sides) {
        val next = (i + 1) % sides
        faces += Face3D(
            points = listOf(top[i], top[next], bottom[next], bottom[i]),
            fillColor = fill,
            strokeColor = stroke,
            emissive = emissive
        )
    }
}

private fun addCone(
    faces: MutableList<Face3D>,
    cx: Float,
    cy: Float,
    cz: Float,
    radius: Float,
    height: Float,
    sides: Int,
    fill: Color,
    stroke: Color,
    pointUp: Boolean,
    emissive: Boolean = false
) {
    val baseY = if (pointUp) cy + height * 0.45f else cy - height * 0.45f
    val tipY = if (pointUp) cy - height * 0.55f else cy + height * 0.55f
    val tip = Vec3(cx, tipY, cz)
    val ring = List(sides) { i ->
        val a = (i.toFloat() / sides) * 2f * PI.toFloat()
        Vec3(cx + cos(a) * radius, baseY, cz + sin(a) * radius)
    }
    faces += Face3D(ring, fill, stroke, emissive = emissive)
    for (i in 0 until sides) {
        val next = (i + 1) % sides
        faces += Face3D(
            points = listOf(ring[i], ring[next], tip),
            fillColor = fill,
            strokeColor = stroke,
            emissive = emissive
        )
    }
}

private fun addDish(
    faces: MutableList<Face3D>,
    cx: Float,
    cy: Float,
    cz: Float,
    radius: Float,
    depth: Float,
    sides: Int,
    fill: Color,
    accent: Color
) {
    val centerBack = Vec3(cx, cy, cz - depth)
    val rim = List(sides) { i ->
        val a = (i.toFloat() / sides) * 2f * PI.toFloat()
        Vec3(cx + cos(a) * radius, cy + sin(a) * radius, cz)
    }
    for (i in 0 until sides) {
        val next = (i + 1) % sides
        faces += Face3D(
            points = listOf(centerBack, rim[i], rim[next]),
            fillColor = fill,
            strokeColor = accent.copy(alpha = 0.7f)
        )
    }
    // Feed horn tip
    addBox(faces, cx, cy, cz + 0.16f, 0.14f, 0.14f, 0.24f, accent, TelemetryCyan, emissive = true)
}

private fun rotatePoint(p: Vec3, yawDeg: Float, pitchDeg: Float): Vec3 {
    val yaw = (yawDeg * PI / 180.0).toFloat()
    val pitch = (pitchDeg * PI / 180.0).toFloat()

    // Rotate around Y axis (yaw)
    val cosY = cos(yaw)
    val sinY = sin(yaw)
    val x1 = p.x * cosY + p.z * sinY
    val z1 = -p.x * sinY + p.z * cosY

    // Rotate around X axis (pitch)
    val cosP = cos(pitch)
    val sinP = sin(pitch)
    val y2 = p.y * cosP - z1 * sinP
    val z2 = p.y * sinP + z1 * cosP

    return Vec3(x1, y2, z2)
}

private fun projectPoint(
    point: Vec3,
    yawDeg: Float,
    pitchDeg: Float,
    center: Offset,
    scale: Float
): Pair<Offset, Float> {
    val r = rotatePoint(point, yawDeg, pitchDeg)
    val perspective = 7.5f / (7.5f - r.z).coerceAtLeast(1.8f)
    val offset = Offset(
        x = center.x + r.x * scale * perspective,
        y = center.y + r.y * scale * perspective
    )
    return offset to r.z
}

private fun normalize(v: Vec3): Vec3 {
    val len = max(0.0001f, sqrt(v.x * v.x + v.y * v.y + v.z * v.z))
    return Vec3(v.x / len, v.y / len, v.z / len)
}
