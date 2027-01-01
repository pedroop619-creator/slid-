package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tactile 3D extruded card container with deep shadow lip, glossy vertical gradient deck,
 * bright inner top rim highlight, and colored bevel border — matching the 3D puzzle aesthetic.
 */
@Composable
fun Card3D(
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    lipHeight: Dp = 5.dp,
    borderWidth: Dp = 1.4.dp,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val outerShape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(8.dp))
    val clickMod = if (onClick != null) {
        Modifier.clickable(enabled = enabled, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(outerShape)
            .background(lipColor)
            .padding(bottom = lipHeight)
            .clip(innerShape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(borderWidth, borderColor, innerShape)
            .then(clickMod)
    ) {
        // Subtle glossy top specular streak
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.11f),
                        0.28f to Color.White.copy(alpha = 0.02f),
                        1f to Color.Transparent
                    )
                )
        )
        content()
    }
}

/**
 * Tactile 3D beveled button with >= 48.dp touch height and extruded 3D lip.
 */
@Composable
fun Button3D(
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 15.dp,
    lipHeight: Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val effTop = if (enabled) topColor else Color(0xFF282B4E)
    val effBottom = if (enabled) bottomColor else Color(0xFF1C1F3B)
    val effLip = if (enabled) lipColor else Color(0xFF111328)
    val effBorder = if (enabled) borderColor else Color(0xFF393E6A)

    Card3D(
        topColor = effTop,
        bottomColor = effBottom,
        lipColor = effLip,
        borderColor = effBorder,
        modifier = modifier.heightIn(min = 48.dp),
        cornerRadius = cornerRadius,
        lipHeight = lipHeight,
        borderWidth = 1.4.dp,
        onClick = onClick,
        enabled = enabled,
        content = {
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center,
                content = content
            )
        }
    )
}

/**
 * Sculpted 3D faceted ruby heart crystal (filled or carved empty crystal).
 */
@Composable
fun Icon3DHeart(
    filled: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val extY = h * 0.11f

        val shadowPath = buildHeartPath(w, h - extY, offsetY = extY)
        val topPath = buildHeartPath(w, h - extY, offsetY = 0f)

        if (filled) {
            // Soft outer ruby glow
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FF3366), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.52f),
                    radius = w * 0.62f
                ),
                topLeft = Offset(-w * 0.1f, -h * 0.05f),
                size = Size(w * 1.2f, h * 1.1f)
            )
            // Extruded 3D ruby underside
            drawPath(
                path = shadowPath,
                color = Color(0xFF7D0A2E)
            )
            // Main faceted ruby top face
            drawPath(
                path = topPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFF88A8),
                        Color(0xFFFF2A63),
                        Color(0xFFC40E45)
                    ),
                    start = Offset(w * 0.18f, h * 0.05f),
                    end = Offset(w * 0.85f, h * 0.92f)
                )
            )
            // Inner crystalline facet highlight (left lobe)
            val facetPath = Path().apply {
                moveTo(w * 0.50f, h * 0.30f)
                lineTo(w * 0.25f, h * 0.14f)
                lineTo(w * 0.12f, h * 0.38f)
                lineTo(w * 0.50f, h * 0.72f)
                close()
            }
            drawPath(
                path = facetPath,
                color = Color.White.copy(alpha = 0.20f)
            )
            // Glossy top-left specular gleam
            drawOval(
                color = Color.White.copy(alpha = 0.68f),
                topLeft = Offset(w * 0.21f, h * 0.17f),
                size = Size(w * 0.18f, h * 0.11f)
            )
            // Bright rim bevel
            drawPath(
                path = topPath,
                color = Color(0xFFFFC1D3).copy(alpha = 0.75f),
                style = Stroke(width = (w * 0.045f).coerceAtLeast(1f))
            )
        } else {
            // Carved empty 3D crystal socket
            drawPath(
                path = shadowPath,
                color = Color(0xFF0E1026)
            )
            drawPath(
                path = topPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2B2F58), Color(0xFF1A1D3D))
                )
            )
            drawPath(
                path = topPath,
                color = Color(0xFF5D65A3).copy(alpha = 0.6f),
                style = Stroke(width = (w * 0.055f).coerceAtLeast(1f))
            )
        }
    }
}

private fun buildHeartPath(w: Float, h: Float, offsetY: Float): Path = Path().apply {
    val cx = w * 0.5f
    moveTo(cx, offsetY + h * 0.88f)
    cubicTo(
        w * 0.10f, offsetY + h * 0.62f,
        w * 0.02f, offsetY + h * 0.24f,
        w * 0.26f, offsetY + h * 0.12f
    )
    cubicTo(
        w * 0.39f, offsetY + h * 0.05f,
        w * 0.48f, offsetY + h * 0.18f,
        cx, offsetY + h * 0.27f
    )
    cubicTo(
        w * 0.52f, offsetY + h * 0.18f,
        w * 0.61f, offsetY + h * 0.05f,
        w * 0.74f, offsetY + h * 0.12f
    )
    cubicTo(
        w * 0.98f, offsetY + h * 0.24f,
        w * 0.90f, offsetY + h * 0.62f,
        cx, offsetY + h * 0.88f
    )
    close()
}

/**
 * Sculpted 3D gleaming gold medallion coin with extruded bronze rim and embossed star.
 */
@Composable
fun Icon3DCoin(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val extY = h * 0.12f
        val discH = h - extY

        // Soft warm gold halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x44FFD046), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Extruded 3D metallic edge
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF8C4E00), Color(0xFFD98400), Color(0xFF7A4100))
            ),
            topLeft = Offset(w * 0.06f, extY + h * 0.02f),
            size = Size(w * 0.88f, discH * 0.94f)
        )

        // Outer gold bevel face
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF3A8), Color(0xFFFFC124), Color(0xFFE08700)),
                start = Offset(w * 0.15f, 0f),
                end = Offset(w * 0.85f, discH)
            ),
            topLeft = Offset(w * 0.06f, h * 0.02f),
            size = Size(w * 0.88f, discH * 0.94f)
        )

        // Recessed inner gold ring
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFD98200), Color(0xFFFFCA3A), Color(0xFFFFE57F)),
                start = Offset(w * 0.2f, h * 0.12f),
                end = Offset(w * 0.8f, discH * 0.85f)
            ),
            topLeft = Offset(w * 0.18f, h * 0.13f),
            size = Size(w * 0.64f, discH * 0.72f)
        )

        // Embossed 4-point star center
        val cx = w * 0.5f
        val cy = h * 0.02f + discH * 0.47f
        val rOut = w * 0.21f
        val rIn = w * 0.08f
        val star = Path().apply {
            moveTo(cx, cy - rOut)
            lineTo(cx + rIn, cy - rIn)
            lineTo(cx + rOut, cy)
            lineTo(cx + rIn, cy + rIn)
            lineTo(cx, cy + rOut)
            lineTo(cx - rIn, cy + rIn)
            lineTo(cx - rOut, cy)
            lineTo(cx - rIn, cy - rIn)
            close()
        }
        drawPath(star, color = Color(0xFFFFF9CC))

        // Glossy top-left glint
        drawOval(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.20f, h * 0.10f),
            size = Size(w * 0.20f, h * 0.09f)
        )
    }
}

/**
 * Sculpted 3D glowing cyan crystal prism lightbulb for Smart Hints.
 */
@Composable
fun Icon3DHintCrystal(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Cyan energy aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5536E2FF), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.42f),
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = Offset(w * 0.5f, h * 0.42f)
        )

        // Metallic screw base (3D extruded cylinder)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF516085), Color(0xFFB4C5E8), Color(0xFF435070))
            ),
            topLeft = Offset(w * 0.34f, h * 0.72f),
            size = Size(w * 0.32f, h * 0.21f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawLine(
            color = Color(0xFF28324D),
            start = Offset(w * 0.35f, h * 0.80f),
            end = Offset(w * 0.65f, h * 0.80f),
            strokeWidth = (h * 0.035f).coerceAtLeast(1f)
        )
        drawLine(
            color = Color(0xFF28324D),
            start = Offset(w * 0.37f, h * 0.87f),
            end = Offset(w * 0.63f, h * 0.87f),
            strokeWidth = (h * 0.035f).coerceAtLeast(1f)
        )

        // Faceted cyan crystal diamond bulb
        val bulb = Path().apply {
            moveTo(w * 0.50f, h * 0.06f)
            lineTo(w * 0.82f, h * 0.36f)
            lineTo(w * 0.68f, h * 0.74f)
            lineTo(w * 0.32f, h * 0.74f)
            lineTo(w * 0.18f, h * 0.36f)
            close()
        }
        drawPath(
            path = bulb,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFE0FCFF), Color(0xFF2CE3FF), Color(0xFF0078C8)),
                start = Offset(w * 0.22f, h * 0.08f),
                end = Offset(w * 0.80f, h * 0.76f)
            )
        )

        // Inner sunlit left facet
        val leftFacet = Path().apply {
            moveTo(w * 0.50f, h * 0.06f)
            lineTo(w * 0.18f, h * 0.36f)
            lineTo(w * 0.48f, h * 0.44f)
            close()
        }
        drawPath(leftFacet, color = Color.White.copy(alpha = 0.40f))

        // Inner radiant core diamond
        val core = Path().apply {
            moveTo(w * 0.50f, h * 0.25f)
            lineTo(w * 0.62f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.62f)
            lineTo(w * 0.38f, h * 0.44f)
            close()
        }
        drawPath(core, color = Color(0xFFFFF8D6).copy(alpha = 0.88f))

        // Rim edge highlight
        drawPath(
            path = bulb,
            color = Color(0xFFB3FAFF),
            style = Stroke(width = (w * 0.04f).coerceAtLeast(1f), join = StrokeJoin.Round)
        )
    }
}

/**
 * Sculpted 3D golden hourglass booster icon (+20s Extra Time).
 */
@Composable
fun Icon3DChronoCube(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Warm tangerine glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x44FF9F1C), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Glass bulbs
        val upperBulb = Path().apply {
            moveTo(w * 0.24f, h * 0.20f)
            lineTo(w * 0.76f, h * 0.20f)
            lineTo(w * 0.55f, h * 0.50f)
            lineTo(w * 0.45f, h * 0.50f)
            close()
        }
        val lowerBulb = Path().apply {
            moveTo(w * 0.45f, h * 0.50f)
            lineTo(w * 0.55f, h * 0.50f)
            lineTo(w * 0.76f, h * 0.80f)
            lineTo(w * 0.24f, h * 0.80f)
            close()
        }
        drawPath(upperBulb, color = Color(0x55B8ECFF))
        drawPath(lowerBulb, color = Color(0x55B8ECFF))

        // Glowing golden sand inside
        val topSand = Path().apply {
            moveTo(w * 0.34f, h * 0.30f)
            lineTo(w * 0.66f, h * 0.30f)
            lineTo(w * 0.53f, h * 0.48f)
            lineTo(w * 0.47f, h * 0.48f)
            close()
        }
        val bottomSand = Path().apply {
            moveTo(w * 0.50f, h * 0.62f)
            lineTo(w * 0.70f, h * 0.79f)
            lineTo(w * 0.30f, h * 0.79f)
            close()
        }
        drawPath(topSand, color = Color(0xFFFFCA3A))
        drawPath(bottomSand, color = Color(0xFFFF9F1C))

        // Falling sand stream
        drawLine(
            color = Color(0xFFFFEA8A),
            start = Offset(w * 0.50f, h * 0.49f),
            end = Offset(w * 0.50f, h * 0.64f),
            strokeWidth = (w * 0.05f).coerceAtLeast(1.2f),
            cap = StrokeCap.Round
        )

        // Side golden pillars
        drawLine(
            color = Color(0xFFD98718),
            start = Offset(w * 0.24f, h * 0.20f),
            end = Offset(w * 0.24f, h * 0.80f),
            strokeWidth = (w * 0.055f).coerceAtLeast(1.5f)
        )
        drawLine(
            color = Color(0xFFFFC94D),
            start = Offset(w * 0.76f, h * 0.20f),
            end = Offset(w * 0.76f, h * 0.80f),
            strokeWidth = (w * 0.055f).coerceAtLeast(1.5f)
        )

        // Top & Bottom 3D metallic caps
        drawCap3D(w, h * 0.08f, h * 0.14f)
        drawCap3D(w, h * 0.78f, h * 0.14f)
    }
}

private fun DrawScope.drawCap3D(w: Float, topY: Float, capH: Float) {
    drawRoundRect(
        color = Color(0xFF7D4300),
        topLeft = Offset(w * 0.16f, topY + capH * 0.28f),
        size = Size(w * 0.68f, capH),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFFFC03D), Color(0xFFFFF1A6), Color(0xFFDF8500))
        ),
        topLeft = Offset(w * 0.16f, topY),
        size = Size(w * 0.68f, capH),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
}

/**
 * Sculpted 3D isometric treasure block for the Shop icon.
 */
@Composable
fun Icon3DShopVault(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Isometric chest/cube top face (gold)
        val topFace = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.90f, h * 0.30f)
            lineTo(cx, h * 0.52f)
            lineTo(w * 0.10f, h * 0.30f)
            close()
        }
        // Left face (indigo-violet)
        val leftFace = Path().apply {
            moveTo(w * 0.10f, h * 0.30f)
            lineTo(cx, h * 0.52f)
            lineTo(cx, h * 0.92f)
            lineTo(w * 0.10f, h * 0.70f)
            close()
        }
        // Right face (deep royal indigo)
        val rightFace = Path().apply {
            moveTo(w * 0.90f, h * 0.30f)
            lineTo(cx, h * 0.52f)
            lineTo(cx, h * 0.92f)
            lineTo(w * 0.90f, h * 0.70f)
            close()
        }

        drawPath(
            leftFace,
            brush = Brush.verticalGradient(listOf(Color(0xFF5D54E8), Color(0xFF2D258A)))
        )
        drawPath(
            rightFace,
            brush = Brush.verticalGradient(listOf(Color(0xFF3E35B8), Color(0xFF1D185C)))
        )
        drawPath(
            topFace,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF3A8), Color(0xFFFFC124), Color(0xFFE08800)),
                start = Offset(w * 0.2f, h * 0.08f),
                end = Offset(w * 0.8f, h * 0.52f)
            )
        )
        // Bright cyan gem clasp on front corner
        val gem = Path().apply {
            moveTo(cx, h * 0.44f)
            lineTo(cx + w * 0.12f, h * 0.54f)
            lineTo(cx, h * 0.65f)
            lineTo(cx - w * 0.12f, h * 0.54f)
            close()
        }
        drawPath(gem, color = Color(0xFF36E8FF))
        drawPath(
            topFace,
            color = Color(0xFFFFF7CC).copy(alpha = 0.75f),
            style = Stroke(width = (w * 0.035f).coerceAtLeast(1f))
        )
    }
}

/**
 * Sculpted 3D colorful stacked puzzle cubes for the 3D Themes tab & button.
 */
@Composable
fun Icon3DPaletteCubes(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = w * 0.44f
        val r = CornerRadius(w * 0.10f, w * 0.10f)

        // Back-left cyan cube
        drawMiniCube3D(w * 0.06f, h * 0.10f, s, r, Color(0xFF42F0FF), Color(0xFF008EC4), Color(0xFF004F78))
        // Back-right coral-pink cube
        drawMiniCube3D(w * 0.48f, h * 0.14f, s, r, Color(0xFFFF7AA8), Color(0xFFE62B6A), Color(0xFF7D0E36))
        // Front-center golden hero cube
        drawMiniCube3D(w * 0.26f, h * 0.44f, s * 1.06f, r, Color(0xFFFFEC85), Color(0xFFFFAE19), Color(0xFF9E5A00))
    }
}

private fun DrawScope.drawMiniCube3D(
    x: Float,
    y: Float,
    sizePx: Float,
    r: CornerRadius,
    topC: Color,
    midC: Color,
    lipC: Color
) {
    val lip = sizePx * 0.20f
    drawRoundRect(color = lipC, topLeft = Offset(x, y + lip), size = Size(sizePx, sizePx * 0.86f), cornerRadius = r)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(topC, midC)),
        topLeft = Offset(x, y),
        size = Size(sizePx, sizePx * 0.86f),
        cornerRadius = r
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(x + sizePx * 0.14f, y + sizePx * 0.10f),
        size = Size(sizePx * 0.72f, sizePx * 0.14f),
        cornerRadius = CornerRadius(sizePx * 0.08f, sizePx * 0.08f)
    )
}

/**
 * Sculpted 3D emerald video play badge for free Rewarded Ads.
 */
@Composable
fun Icon3DPlayReward(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val lip = h * 0.14f
        val r = CornerRadius(w * 0.24f, w * 0.24f)

        drawRoundRect(
            color = Color(0xFF0A6642),
            topLeft = Offset(w * 0.05f, lip),
            size = Size(w * 0.90f, h - lip),
            cornerRadius = r
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF6AFFB8), Color(0xFF14C97B))),
            topLeft = Offset(w * 0.05f, 0f),
            size = Size(w * 0.90f, h - lip),
            cornerRadius = r
        )
        // White glossy play triangle
        val play = Path().apply {
            moveTo(w * 0.39f, h * 0.24f)
            lineTo(w * 0.72f, h * 0.43f)
            lineTo(w * 0.39f, h * 0.63f)
            close()
        }
        drawPath(play, color = Color.White)
    }
}
