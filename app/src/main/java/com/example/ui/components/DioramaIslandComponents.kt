package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.PuzzleWorld
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RadiantGoldLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The selected island and its next playable stage. */
@Composable
fun FloatingWorldDioramaCard(
    world: PuzzleWorld,
    language: AppLanguage,
    nextPlayableLevelInWorld: Int,
    onEnterPortalLevel: (Int) -> Unit,
    modifier: Modifier = Modifier,
    artModifier: Modifier = Modifier
) {
    val palette = worldIslandStyle(world.id)
    Card3D(
        topColor = palette.surface,
        bottomColor = palette.night,
        lipColor = Color(0xFF0B0A24),
        borderColor = palette.accent.copy(alpha = 0.78f),
        cornerRadius = 24.dp,
        lipHeight = 5.dp,
        onClick = { onEnterPortalLevel(nextPlayableLevelInWorld) },
        modifier = modifier
            .fillMaxWidth()
            .height(186.dp)
            .testTag("world_diorama_portal_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WorldIslandArt(
                worldId = world.id,
                modifier = Modifier.fillMaxSize().then(artModifier),
                contentScale = ContentScale.Fit
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(
                        0f to palette.night.copy(alpha = 0.72f),
                        0.38f to Color.Transparent
                    )
                )
            )
            // World Title & Level Range Badge (top-start)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NightIndigoBg.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = if (language == AppLanguage.ARABIC) {
                            "العالم ${world.id}: ${world.nameAr}"
                        } else {
                            "World ${world.id}: ${world.nameEn}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = RadiantGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = if (language == AppLanguage.ARABIC) world.subtitleAr else world.subtitleEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispWhite.copy(alpha = 0.9f)
                )
            }

            // Interactive Glowing Level Node Pill on the Island (launches next playable level)
            Surface(
                shape = CircleShape,
                color = EmeraldMint,
                border = BorderStroke(2.dp, CrispWhite),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .clickable { onEnterPortalLevel(nextPlayableLevelInWorld) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFF042619),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (language == AppLanguage.ARABIC) "المرحلة $nextPlayableLevelInWorld" else "Lv $nextPlayableLevelInWorld",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF042619),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Full-screen PowerPoint-style Light Gate Portal burst overlay played briefly
 * when entering a level from the Worlds Map into the 6x6 Game Board.
 */
@Composable
fun LightGatePortalOverlay(
    triggerNonce: Int,
    modifier: Modifier = Modifier
) {
    if (triggerNonce <= 0) return

    val progress = remember(triggerNonce) { Animatable(0f) }
    LaunchedEffect(triggerNonce) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    if (p >= 0.99f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val alpha = if (p < 0.35f) (p / 0.35f) else (1f - (p - 0.35f) / 0.65f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = maxOf(size.width, size.height) * 0.85f
        val radius = maxR * (0.12f + p * 0.95f)

        // Glowing portal energy ring
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CrispWhite.copy(alpha = 0.65f * alpha),
                    ElectricCyan.copy(alpha = 0.45f * alpha),
                    RadiantGold.copy(alpha = 0.25f * alpha),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = radius
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        // Radiant sunbeams bursting from the Light Gate
        val rayCount = 12
        for (i in 0 until rayCount) {
            val angle = (i * (360f / rayCount) + p * 28f) * (PI / 180.0)
            val startR = radius * 0.22f
            val endR = radius * 0.92f
            drawLine(
                color = RadiantGoldLight.copy(alpha = 0.55f * alpha),
                start = Offset(cx + (cos(angle) * startR).toFloat(), cy + (sin(angle) * startR).toFloat()),
                end = Offset(cx + (cos(angle) * endR).toFloat(), cy + (sin(angle) * endR).toFloat()),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
