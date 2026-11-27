package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.GraphicsQuality
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SpaceNavyDark
import com.example.ui.theme.SpaceNavySurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextIcePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSlateSecondary
import com.example.ui.theme.TitaniumPanel
import kotlin.random.Random

private data class StarSeed(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val alpha: Float,
    val tintCyan: Boolean
)

@Composable
fun SpaceLabBackdrop(
    quality: GraphicsQuality,
    modifier: Modifier = Modifier
) {
    val stars = remember(quality) {
        val rng = Random(4207)
        List(quality.starCount) {
            StarSeed(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radius = 0.8f + rng.nextFloat() * 1.9f,
                alpha = 0.25f + rng.nextFloat() * 0.72f,
                tintCyan = rng.nextFloat() > 0.72f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(DeepSpaceVoid, SpaceNavyDark, Color(0xFF0B1833))
            )
        )

        if (quality.enableGlowEffects) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TelemetryCyan.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.18f),
                    radius = size.minDimension * 0.75f
                ),
                radius = size.minDimension * 0.75f,
                center = Offset(size.width * 0.82f, size.height * 0.18f)
            )
            if (quality == GraphicsQuality.HIGH) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NebulaViolet.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.72f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.15f, size.height * 0.72f)
                )
            }
        }

        stars.forEach { star ->
            val color = if (star.tintCyan) TelemetryCyan else TextIcePrimary
            drawCircle(
                color = color.copy(alpha = star.alpha),
                radius = star.radius,
                center = Offset(star.xFrac * size.width, star.yFrac * size.height)
            )
        }
    }
}

@Composable
fun LabPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = PanelBorder,
    containerColor: Color = SpaceNavySurface.copy(alpha = 0.90f),
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.75f)),
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SpacePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accentColor: Color = TelemetryCyan
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = DeepSpaceVoid,
            disabledContainerColor = TitaniumPanel,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SpaceSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    borderColor: Color = PanelBorder,
    contentColor: Color = TextIcePrimary
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, if (enabled) borderColor else PanelBorder.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = TitaniumPanel.copy(alpha = 0.65f),
            contentColor = contentColor,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StarRatingRow(
    starsEarned: Int,
    maxStars: Int = 3,
    starSize: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val filled = i <= starsEarned
            Icon(
                imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (filled) SolarGold else TextMuted.copy(alpha = 0.55f),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun TelemetryChip(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TitaniumPanel.copy(alpha = 0.85f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSlateSecondary,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = TextIcePrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MetricProgressBar(
    label: String,
    valueText: String,
    progress: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSlateSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SpaceNavyDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(fraction = 1f)
            ) {
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accentColor)
                        .fillMaxSize(fraction = progress.coerceIn(0.03f, 1f))
                )
            }
        }
    }
}
