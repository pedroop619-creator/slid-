package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class WorldCartoonPalette(
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val hillBack: Color,
    val hillFront: Color,
    val cloudTint: Color,
    val accentGlow: Color,
    val particleColor: Color,
    val motif: WorldMotif
)

enum class WorldMotif {
    SUNBEAMS,
    CRYSTALS,
    STARS,
    TOWERS,
    LEAVES,
    EMBERS,
    CLOUDS,
    BUBBLES,
    RINGS,
    CROWN_STARS
}

fun cartoonPaletteForWorld(worldId: Int): WorldCartoonPalette = when (worldId) {
    1 -> WorldCartoonPalette(
        skyTop = Color(0xFF1F6FEB),
        skyMid = Color(0xFF3E359B),
        skyBottom = Color(0xFF191645),
        hillBack = Color(0xFF2B246D),
        hillFront = Color(0xFF1D184E),
        cloudTint = Color(0xFFFFF4D6),
        accentGlow = Color(0xFF36E2FF),
        particleColor = Color(0xFFFFDC5E),
        motif = WorldMotif.SUNBEAMS
    )
    2 -> WorldCartoonPalette(
        skyTop = Color(0xFF0099D6),
        skyMid = Color(0xFF0E5A94),
        skyBottom = Color(0xFF0B2B54),
        hillBack = Color(0xFF127A9E),
        hillFront = Color(0xFF0C486B),
        cloudTint = Color(0xFFE0FAFF),
        accentGlow = Color(0xFF32F5C8),
        particleColor = Color(0xFF9EFFF0),
        motif = WorldMotif.CRYSTALS
    )
    3 -> WorldCartoonPalette(
        skyTop = Color(0xFF3B1D8F),
        skyMid = Color(0xFF251A6E),
        skyBottom = Color(0xFF120F3D),
        hillBack = Color(0xFF472599),
        hillFront = Color(0xFF271561),
        cloudTint = Color(0xFFFFD6FA),
        accentGlow = Color(0xFFD06BFF),
        particleColor = Color(0xFFFFEA8A),
        motif = WorldMotif.STARS
    )
    4 -> WorldCartoonPalette(
        skyTop = Color(0xFFD94A38),
        skyMid = Color(0xFF7B2466),
        skyBottom = Color(0xFF2B1345),
        hillBack = Color(0xFF692059),
        hillFront = Color(0xFF3C1442),
        cloudTint = Color(0xFFFFDFB8),
        accentGlow = Color(0xFFFF9F1C),
        particleColor = Color(0xFFFFD166),
        motif = WorldMotif.TOWERS
    )
    5 -> WorldCartoonPalette(
        skyTop = Color(0xFF0F9E6E),
        skyMid = Color(0xFF0D6654),
        skyBottom = Color(0xFF0A3333),
        hillBack = Color(0xFF16805B),
        hillFront = Color(0xFF0C4F3E),
        cloudTint = Color(0xFFE3FFE8),
        accentGlow = Color(0xFF4BFF9E),
        particleColor = Color(0xFFFFEE85),
        motif = WorldMotif.LEAVES
    )
    6 -> WorldCartoonPalette(
        skyTop = Color(0xFFC92A3E),
        skyMid = Color(0xFF731936),
        skyBottom = Color(0xFF290C24),
        hillBack = Color(0xFF5C152B),
        hillFront = Color(0xFF360D1E),
        cloudTint = Color(0xFFFFC5B3),
        accentGlow = Color(0xFFFF6D3B),
        particleColor = Color(0xFFFFCC4D),
        motif = WorldMotif.EMBERS
    )
    7 -> WorldCartoonPalette(
        skyTop = Color(0xFF2E9BFF),
        skyMid = Color(0xFF2D65C9),
        skyBottom = Color(0xFF1A2D73),
        hillBack = Color(0xFF3A7CE0),
        hillFront = Color(0xFF224B9E),
        cloudTint = Color(0xFFFFFFFF),
        accentGlow = Color(0xFFFFDC5E),
        particleColor = Color(0xFFFFFFFF),
        motif = WorldMotif.CLOUDS
    )
    8 -> WorldCartoonPalette(
        skyTop = Color(0xFF008CA8),
        skyMid = Color(0xFF0A527A),
        skyBottom = Color(0xFF09244A),
        hillBack = Color(0xFF14708C),
        hillFront = Color(0xFF0C3E5E),
        cloudTint = Color(0xFFC4FAFF),
        accentGlow = Color(0xFF4CE8D0),
        particleColor = Color(0xFFA3FFF4),
        motif = WorldMotif.BUBBLES
    )
    9 -> WorldCartoonPalette(
        skyTop = Color(0xFF6B24B8),
        skyMid = Color(0xFF361C87),
        skyBottom = Color(0xFF150E47),
        hillBack = Color(0xFF4F2196),
        hillFront = Color(0xFF27135E),
        cloudTint = Color(0xFFFFC2EE),
        accentGlow = Color(0xFFFF66B2),
        particleColor = Color(0xFF59E8FF),
        motif = WorldMotif.RINGS
    )
    else -> WorldCartoonPalette(
        skyTop = Color(0xFF7A38D4),
        skyMid = Color(0xFF3C1F82),
        skyBottom = Color(0xFF170D40),
        hillBack = Color(0xFF592AA6),
        hillFront = Color(0xFF2B1563),
        cloudTint = Color(0xFFFFF3BA),
        accentGlow = Color(0xFFFFD147),
        particleColor = Color(0xFFFFEB85),
        motif = WorldMotif.CROWN_STARS
    )
}

/**
 * Rich, colorful 3D stylized cartoon background that smoothly transitions its sky,
 * puffy 3D clouds, rolling layered cartoon hills, and signature motif for each of the 10 Worlds.
 * Pure DrawScope rendering — zero allocations or recomposition overhead!
 */
@Composable
fun CartoonWorldBackdrop(
    worldId: Int,
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.16f
) {
    if (worldId == 1) {
        Box(modifier = modifier) {
            Image(
                painter = painterResource(com.example.R.drawable.slide_twilight_vista),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.fillMaxSize().background(Color(0xFF131133).copy(alpha = scrimAlpha)))
        }
        return
    }

    val target = cartoonPaletteForWorld(worldId)
    val animSpec = tween<Color>(durationMillis = 480)
    val skyTop by animateColorAsState(target.skyTop, animSpec, label = "sky_top")
    val skyMid by animateColorAsState(target.skyMid, animSpec, label = "sky_mid")
    val skyBottom by animateColorAsState(target.skyBottom, animSpec, label = "sky_bot")
    val hillBack by animateColorAsState(target.hillBack, animSpec, label = "hill_back")
    val hillFront by animateColorAsState(target.hillFront, animSpec, label = "hill_front")
    val accentGlow by animateColorAsState(target.accentGlow, animSpec, label = "accent_glow")

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Vibrant Multi-Stop Cartoon Sky
        drawRect(
            brush = Brush.verticalGradient(
                0f to skyTop,
                0.52f to skyMid,
                1f to skyBottom
            )
        )

        // 2. Radiant Upper Cartoon Halo / Sunbeam Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentGlow.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(w * 0.78f, h * 0.14f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.78f, h * 0.14f)
        )

        // 3. Soft Fluffy 3D Cartoon Clouds (top-left & upper-right)
        drawCartoonCloud3D(
            cx = w * 0.18f,
            cy = h * 0.14f,
            scale = w * 0.16f,
            cloudColor = target.cloudTint
        )
        drawCartoonCloud3D(
            cx = w * 0.84f,
            cy = h * 0.24f,
            scale = w * 0.13f,
            cloudColor = target.cloudTint
        )
        if (target.motif == WorldMotif.CLOUDS) {
            drawCartoonCloud3D(
                cx = w * 0.50f,
                cy = h * 0.32f,
                scale = w * 0.18f,
                cloudColor = Color.White
            )
        }

        // 4. World-Specific Cartoon Scenery Motif
        when (target.motif) {
            WorldMotif.CRYSTALS -> {
                drawCrystalSpire(w * 0.12f, h * 0.74f, w * 0.14f, h * 0.22f, accentGlow)
                drawCrystalSpire(w * 0.86f, h * 0.70f, w * 0.16f, h * 0.25f, Color(0xFF42F0FF))
            }
            WorldMotif.TOWERS -> {
                drawCartoonCastleTower(w * 0.80f, h * 0.66f, w * 0.11f, h * 0.18f, hillBack, accentGlow)
                drawCartoonCastleTower(w * 0.14f, h * 0.72f, w * 0.09f, h * 0.15f, hillBack, accentGlow)
            }
            WorldMotif.RINGS -> {
                drawOval(
                    color = accentGlow.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.08f, h * 0.20f),
                    size = Size(w * 0.84f, h * 0.18f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                )
            }
            WorldMotif.BUBBLES -> {
                val bubbles = listOf(
                    Triple(0.16f, 0.38f, 18f),
                    Triple(0.84f, 0.44f, 24f),
                    Triple(0.28f, 0.60f, 14f),
                    Triple(0.74f, 0.64f, 20f)
                )
                bubbles.forEach { (bx, by, br) ->
                    drawCircle(color = target.particleColor.copy(alpha = 0.22f), radius = br, center = Offset(w * bx, h * by))
                    drawCircle(color = Color.White.copy(alpha = 0.55f), radius = br * 0.28f, center = Offset(w * bx - br * 0.3f, h * by - br * 0.3f))
                }
            }
            else -> Unit
        }

        // 5. Rolling Layered 3D Cartoon Hills along the bottom
        val backHill = Path().apply {
            moveTo(0f, h * 0.80f)
            cubicTo(w * 0.28f, h * 0.68f, w * 0.62f, h * 0.86f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backHill, color = hillBack.copy(alpha = 0.75f))

        val frontHill = Path().apply {
            moveTo(0f, h * 0.87f)
            cubicTo(w * 0.34f, h * 0.94f, w * 0.68f, h * 0.78f, w, h * 0.88f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontHill, color = hillFront.copy(alpha = 0.88f))

        // 6. Twinkling Cartoon Sparkle Stars / Embers
        val sparkles = listOf(
            Triple(0.14f, 0.26f, 9f),
            Triple(0.46f, 0.10f, 11f),
            Triple(0.68f, 0.18f, 8f),
            Triple(0.90f, 0.36f, 10f),
            Triple(0.24f, 0.48f, 7f),
            Triple(0.78f, 0.56f, 9f)
        )
        sparkles.forEach { (sx, sy, sr) ->
            drawFourPointSparkle(
                center = Offset(w * sx, h * sy),
                radius = sr,
                color = target.particleColor.copy(alpha = 0.65f)
            )
        }

        // 7. Gentle readability scrim so foreground 3D UI cards always pop cleanly
        if (scrimAlpha > 0f) {
            drawRect(color = Color(0xFF0A0B24).copy(alpha = scrimAlpha))
        }
    }
}

private fun DrawScope.drawCartoonCloud3D(cx: Float, cy: Float, scale: Float, cloudColor: Color) {
    val shadow = Color(0x280A0C2A)
    // Soft underside shadow puff
    drawOval(
        color = shadow,
        topLeft = Offset(cx - scale * 1.02f, cy - scale * 0.12f),
        size = Size(scale * 2.04f, scale * 0.70f)
    )
    // Main glossy puffs
    drawCircle(color = cloudColor.copy(alpha = 0.28f), radius = scale * 0.54f, center = Offset(cx - scale * 0.48f, cy + scale * 0.04f))
    drawCircle(color = cloudColor.copy(alpha = 0.34f), radius = scale * 0.68f, center = Offset(cx, cy - scale * 0.12f))
    drawCircle(color = cloudColor.copy(alpha = 0.28f), radius = scale * 0.48f, center = Offset(cx + scale * 0.54f, cy + scale * 0.08f))
    drawRoundRect(
        color = cloudColor.copy(alpha = 0.26f),
        topLeft = Offset(cx - scale * 0.90f, cy - scale * 0.06f),
        size = Size(scale * 1.80f, scale * 0.52f),
        cornerRadius = CornerRadius(scale * 0.28f, scale * 0.28f)
    )
}

private fun DrawScope.drawCrystalSpire(cx: Float, baseY: Float, w: Float, h: Float, glow: Color) {
    val p = Path().apply {
        moveTo(cx, baseY - h)
        lineTo(cx + w * 0.5f, baseY - h * 0.25f)
        lineTo(cx + w * 0.35f, baseY)
        lineTo(cx - w * 0.35f, baseY)
        lineTo(cx - w * 0.5f, baseY - h * 0.25f)
        close()
    }
    drawPath(p, color = glow.copy(alpha = 0.26f))
    val leftFacet = Path().apply {
        moveTo(cx, baseY - h)
        lineTo(cx, baseY)
        lineTo(cx - w * 0.35f, baseY)
        lineTo(cx - w * 0.5f, baseY - h * 0.25f)
        close()
    }
    drawPath(leftFacet, color = Color.White.copy(alpha = 0.18f))
}

private fun DrawScope.drawCartoonCastleTower(cx: Float, baseY: Float, w: Float, h: Float, body: Color, roof: Color) {
    drawRoundRect(
        color = body.copy(alpha = 0.72f),
        topLeft = Offset(cx - w * 0.5f, baseY - h),
        size = Size(w, h),
        cornerRadius = CornerRadius(8f, 8f)
    )
    val cone = Path().apply {
        moveTo(cx, baseY - h * 1.48f)
        lineTo(cx + w * 0.72f, baseY - h * 0.94f)
        lineTo(cx - w * 0.72f, baseY - h * 0.94f)
        close()
    }
    drawPath(cone, color = roof.copy(alpha = 0.55f))
}

private fun DrawScope.drawFourPointSparkle(center: Offset, radius: Float, color: Color) {
    val p = Path().apply {
        val inner = radius * 0.28f
        for (i in 0 until 8) {
            val r = if (i % 2 == 0) radius else inner
            val angle = i * (PI / 4.0)
            val x = center.x + (cos(angle) * r).toFloat()
            val y = center.y + (sin(angle) * r).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(p, color = color)
}
