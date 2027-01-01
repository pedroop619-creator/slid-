package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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

/**
 * Interactive 3D Floating Multi-Island Diorama for the Worlds Map,
 * featuring wooden bridges, waterfall shimmer, glowing Light Gate portal,
 * and clickable milestone nodes matching the Slide Quest reference art.
 */
@Composable
fun FloatingWorldDioramaCard(
    world: PuzzleWorld,
    language: AppLanguage,
    nextPlayableLevelInWorld: Int,
    onEnterPortalLevel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = cartoonPaletteForWorld(world.id)
    val infinite = rememberInfiniteTransition(label = "diorama_float")
    val floatOffset by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "island_bob"
    )
    val portalPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "portal_glow"
    )

    Card3D(
        topColor = palette.skyMid.copy(alpha = 0.85f),
        bottomColor = NightIndigoBg.copy(alpha = 0.96f),
        lipColor = Color(0xFF0B0A24),
        borderColor = palette.accentGlow.copy(alpha = 0.78f),
        cornerRadius = 24.dp,
        lipHeight = 5.dp,
        onClick = { onEnterPortalLevel(nextPlayableLevelInWorld) },
        modifier = modifier
            .fillMaxWidth()
            .height(186.dp)
            .testTag("world_diorama_portal_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (world.id == 1) {
                Image(
                    painter = painterResource(com.example.R.drawable.slide_gate_island),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = floatOffset.dp)
            ) {
                val w = size.width
                val h = size.height

                // Soft fluffy clouds
                drawCircle(Color.White.copy(alpha = 0.16f), radius = w * 0.12f, center = Offset(w * 0.14f, h * 0.25f))
                drawCircle(Color.White.copy(alpha = 0.14f), radius = w * 0.10f, center = Offset(w * 0.86f, h * 0.22f))

                // Helper to draw a sculpted floating island (brown tapered rock bottom + bright grass/biome top)
                fun drawIsland(cx: Float, cy: Float, rx: Float, ry: Float, topColor: Color) {
                    val rockPath = Path().apply {
                        moveTo(cx - rx * 0.92f, cy)
                        lineTo(cx + rx * 0.92f, cy)
                        lineTo(cx + rx * 0.42f, cy + ry * 1.45f)
                        lineTo(cx - rx * 0.08f, cy + ry * 1.75f)
                        lineTo(cx - rx * 0.56f, cy + ry * 1.32f)
                        close()
                    }
                    drawPath(
                        path = rockPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF9E6B47), Color(0xFF5A3724)),
                            startY = cy,
                            endY = cy + ry * 1.75f
                        )
                    )
                    // Lush top deck
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(topColor.copy(alpha = 1f), topColor.copy(alpha = 0.78f)),
                            startY = cy - ry,
                            endY = cy + ry
                        ),
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 1.65f)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(cx - rx * 0.72f, cy - ry * 0.82f),
                        size = Size(rx * 1.44f, ry * 0.55f)
                    )
                }

                val biomeGrass = when (world.id) {
                    1 -> Color(0xFF5BE37D)
                    2 -> Color(0xFF39E8D2)
                    3 -> Color(0xFF9B6BFF)
                    4 -> Color(0xFFFF8F4C)
                    5 -> Color(0xFF28DB7B)
                    6 -> Color(0xFFFF594D)
                    7 -> Color(0xFF7BE8FF)
                    8 -> Color(0xFF26D9C7)
                    9 -> Color(0xFF8C7DFF)
                    else -> Color(0xFFFFCF40)
                }

                // Back-right summit island (Light Gate Portal island)
                val gateCx = w * 0.72f
                val gateCy = h * 0.44f
                drawIsland(gateCx, gateCy, rx = w * 0.20f, ry = h * 0.14f, topColor = biomeGrass)

                // Front-left starting island
                val startCx = w * 0.28f
                val startCy = h * 0.64f
                drawIsland(startCx, startCy, rx = w * 0.22f, ry = h * 0.15f, topColor = biomeGrass)

                // Wooden arch bridge connecting the two floating islands
                val bridgePath = Path().apply {
                    moveTo(startCx + w * 0.12f, startCy - h * 0.04f)
                    quadraticTo(w * 0.50f, h * 0.42f, gateCx - w * 0.12f, gateCy + h * 0.02f)
                }
                drawPath(
                    path = bridgePath,
                    color = Color(0xFF7C4621),
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
                drawPath(
                    path = bridgePath,
                    color = Color(0xFFD68D45),
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                )

                // Waterfall streaming off the front island
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(ElectricCyan.copy(alpha = 0.92f), ElectricCyan.copy(alpha = 0.22f))
                    ),
                    topLeft = Offset(startCx - w * 0.04f, startCy + h * 0.05f),
                    size = Size(w * 0.065f, h * 0.28f),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )

                // Glowing Stone Light Gate Portal on summit island
                val gateW = w * 0.13f
                val gateH = h * 0.34f
                val gateTop = gateCy - gateH + h * 0.02f
                // Portal outer aura
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            ElectricCyan.copy(alpha = 0.55f * portalPulse),
                            RadiantGold.copy(alpha = 0.26f * portalPulse),
                            Color.Transparent
                        ),
                        center = Offset(gateCx, gateTop + gateH * 0.45f),
                        radius = gateW * 1.35f
                    ),
                    radius = gateW * 1.35f,
                    center = Offset(gateCx, gateTop + gateH * 0.45f)
                )
                // Stone arch frame
                drawRoundRect(
                    color = Color(0xFF9EA8C9),
                    topLeft = Offset(gateCx - gateW / 2f, gateTop),
                    size = Size(gateW, gateH),
                    cornerRadius = CornerRadius(gateW / 2f, gateW / 2f)
                )
                // Inner glowing Light Gate energy core
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(CrispWhite, ElectricCyan, RadiantGoldLight)
                    ),
                    topLeft = Offset(gateCx - gateW * 0.34f, gateTop + 6.dp.toPx()),
                    size = Size(gateW * 0.68f, gateH - 8.dp.toPx()),
                    cornerRadius = CornerRadius(gateW * 0.34f, gateW * 0.34f)
                )
            }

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
                    border = BorderStroke(1.dp, palette.accentGlow.copy(alpha = 0.8f))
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
