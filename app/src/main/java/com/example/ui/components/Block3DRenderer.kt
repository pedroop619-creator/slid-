package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.example.engine.Orientation
import com.example.ui.theme.Block3DPalette
import com.example.ui.theme.BlockTextureType
import com.example.ui.theme.BoardTheme
import kotlin.math.sin

/**
 * Shared sculptural 3D extruded block renderer with procedural material textures.
 * Used both on the live 6x6 interactive game board and inside Theme Studio preview cards.
 */
fun DrawScope.drawSculpted3DBlock(
    palette: Block3DPalette,
    texture: BlockTextureType,
    orientation: Orientation,
    isHero: Boolean,
    theme: BoardTheme,
    topLeftX: Float,
    topLeftY: Float,
    deckW: Float,
    deckH: Float,
    extrudeX: Float,
    extrudeY: Float,
    corner: Float,
    liftPx: Float = 0f,
    isDragging: Boolean = false,
    isHinted: Boolean = false,
    pulseAlpha: Float = 1f,
    seed: Int = 0
) {
    // 1. Multi-layered Soft 3D Cast Drop Shadow (broad ambient + tight contact shadow)
    drawRoundRect(
        color = Color.Black.copy(alpha = if (isDragging) 0.28f else 0.22f),
        topLeft = Offset(
            topLeftX + extrudeX + 3.dp.toPx() + liftPx * 0.7f,
            topLeftY + extrudeY + 4.dp.toPx() + liftPx * 0.85f
        ),
        size = Size(deckW, deckH),
        cornerRadius = CornerRadius(corner + 1.dp.toPx(), corner + 1.dp.toPx())
    )
    drawRoundRect(
        color = Color.Black.copy(alpha = if (isDragging) 0.48f else 0.40f),
        topLeft = Offset(
            topLeftX + extrudeX * 0.85f + 1.2.dp.toPx() + liftPx * 0.35f,
            topLeftY + extrudeY + 1.6.dp.toPx() + liftPx * 0.45f
        ),
        size = Size(deckW, deckH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // 2. Smooth Continuous Extruded 3D Volume Base (thick glossy bottom & right bevel walls)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(palette.rightWall, palette.bottomWall, palette.deepShadow),
            start = Offset(topLeftX + deckW * 0.9f, topLeftY),
            end = Offset(topLeftX, topLeftY + deckH + extrudeY)
        ),
        topLeft = Offset(topLeftX + extrudeX, topLeftY + extrudeY),
        size = Size(deckW, deckH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Intermediate extruded lip step for seamless curved 3D corners
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(palette.rightWall, palette.bottomWall),
            start = Offset(topLeftX + deckW, topLeftY),
            end = Offset(topLeftX, topLeftY + deckH + extrudeY * 0.55f)
        ),
        topLeft = Offset(topLeftX + extrudeX * 0.5f, topLeftY + extrudeY * 0.52f),
        size = Size(deckW, deckH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Subtle dark base seam stroke separating extruded side from top cushion
    drawRoundRect(
        color = palette.deepShadow.copy(alpha = 0.55f),
        topLeft = Offset(topLeftX + extrudeX, topLeftY + extrudeY),
        size = Size(deckW, deckH),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 1.dp.toPx())
    )

    // 3. Elevated 3D Sculpted Cushion Top Face
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = if (texture == BlockTextureType.NEON_CIRCUIT && !isHero) {
                listOf(palette.deepShadow, palette.bottomWall.copy(alpha = 0.94f), palette.deepShadow)
            } else {
                listOf(palette.faceLight, palette.faceBase, palette.rightWall)
            },
            start = Offset(topLeftX, topLeftY),
            end = Offset(topLeftX + deckW * 0.92f, topLeftY + deckH)
        ),
        topLeft = Offset(topLeftX, topLeftY),
        size = Size(deckW, deckH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Inner 3D Chamfered Bevel Frame (bright top-left catchlight + shaded bottom-right rim)
    val chamferInset = 2.2.dp.toPx()
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isHero) 0.58f else 0.36f),
                Color.Transparent,
                palette.deepShadow.copy(alpha = 0.32f)
            ),
            start = Offset(topLeftX, topLeftY),
            end = Offset(topLeftX + deckW, topLeftY + deckH)
        ),
        topLeft = Offset(topLeftX + chamferInset, topLeftY + chamferInset),
        size = Size((deckW - chamferInset * 2).coerceAtLeast(4f), (deckH - chamferInset * 2).coerceAtLeast(4f)),
        cornerRadius = CornerRadius((corner - chamferInset).coerceAtLeast(4f), (corner - chamferInset).coerceAtLeast(4f)),
        style = Stroke(width = 1.6.dp.toPx())
    )

    // 4. Procedural Material Texture Clipped via Fast Hardware-Accelerated clipRect
    val texPad = (corner * 0.28f).coerceAtMost(3.5.dp.toPx())
    clipRect(
        left = topLeftX + texPad,
        top = topLeftY + texPad,
        right = (topLeftX + deckW - texPad).coerceAtLeast(topLeftX + texPad + 1f),
        bottom = (topLeftY + deckH - texPad).coerceAtLeast(topLeftY + texPad + 1f)
    ) {
        when (texture) {
            BlockTextureType.CRYSTAL_BEVEL -> drawCrystalTexture(
                palette = palette,
                isHero = isHero,
                topLeftX = topLeftX,
                topLeftY = topLeftY,
                deckW = deckW,
                deckH = deckH,
                corner = corner
            )

            BlockTextureType.WOOD_GRAIN -> drawWoodGrainTexture(
                palette = palette,
                orientation = orientation,
                isHero = isHero,
                topLeftX = topLeftX,
                topLeftY = topLeftY,
                deckW = deckW,
                deckH = deckH,
                seed = seed
            )

            BlockTextureType.NEON_CIRCUIT -> drawNeonCircuitTexture(
                palette = palette,
                orientation = orientation,
                isHero = isHero,
                pulseAlpha = pulseAlpha,
                topLeftX = topLeftX,
                topLeftY = topLeftY,
                deckW = deckW,
                deckH = deckH,
                corner = corner
            )

            BlockTextureType.CYBER_HEX -> drawCyberpunkTexture(
                palette = palette,
                orientation = orientation,
                isHero = isHero,
                topLeftX = topLeftX,
                topLeftY = topLeftY,
                deckW = deckW,
                deckH = deckH
            )

            BlockTextureType.FROST_CRYSTAL -> drawArcticFrostTexture(
                palette = palette,
                isHero = isHero,
                topLeftX = topLeftX,
                topLeftY = topLeftY,
                deckW = deckW,
                deckH = deckH,
                seed = seed
            )

            BlockTextureType.MAGMA_VEIN -> drawVolcanicMagmaTexture(
                palette = palette,
                orientation = orientation,
                isHero = isHero,
                pulseAlpha = pulseAlpha,
                topLeftX = topLeftX,
                topLeftY = topLeftY,
                deckW = deckW,
                deckH = deckH,
                seed = seed
            )
        }
    }

    // 5. Sculpted Center Emblem (Hero Crystal Prism + Arrow or Tactile Grip Ridges)
    val cx = topLeftX + deckW / 2f
    val cy = topLeftY + deckH / 2f

    if (isHero) {
        drawHeroPrismEmblem(
            palette = palette,
            texture = texture,
            topLeftX = topLeftX,
            deckW = deckW,
            deckH = deckH,
            cy = cy
        )
    } else if (texture == BlockTextureType.CRYSTAL_BEVEL || texture == BlockTextureType.WOOD_GRAIN) {
        drawEmbossedGripRidges(
            palette = palette,
            orientation = orientation,
            cx = cx,
            cy = cy,
            deckW = deckW,
            deckH = deckH
        )
    }

    // 6. Outer 3D Rim Border & Active Hint Glow
    val rimColor = when {
        isHinted -> theme.hintLight.copy(alpha = pulseAlpha)
        texture == BlockTextureType.NEON_CIRCUIT -> palette.faceLight.copy(alpha = 0.95f)
        texture == BlockTextureType.CYBER_HEX && isHero -> Color(0xFFFFFFB8)
        texture == BlockTextureType.FROST_CRYSTAL -> Color.White.copy(alpha = 0.72f)
        isHero -> palette.specularTop.copy(alpha = 0.95f)
        else -> Color.White.copy(alpha = 0.36f)
    }
    val rimStroke = when {
        isHinted -> 3.dp.toPx()
        texture == BlockTextureType.NEON_CIRCUIT -> 2.1.dp.toPx()
        else -> 1.4.dp.toPx()
    }
    drawRoundRect(
        color = rimColor,
        topLeft = Offset(topLeftX, topLeftY),
        size = Size(deckW, deckH),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = rimStroke)
    )
}

private fun DrawScope.drawCrystalTexture(
    palette: Block3DPalette,
    isHero: Boolean,
    topLeftX: Float,
    topLeftY: Float,
    deckW: Float,
    deckH: Float,
    corner: Float
) {
    val bevelInset = 3.8.dp.toPx()
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.specularTop.copy(alpha = if (isHero) 0.65f else 0.46f),
                Color.Transparent,
                palette.bottomWall.copy(alpha = 0.30f)
            ),
            startY = topLeftY + bevelInset,
            endY = topLeftY + deckH - bevelInset
        ),
        topLeft = Offset(topLeftX + bevelInset, topLeftY + bevelInset),
        size = Size((deckW - bevelInset * 2).coerceAtLeast(4f), (deckH - bevelInset * 2).coerceAtLeast(4f)),
        cornerRadius = CornerRadius((corner - 3.dp.toPx()).coerceAtLeast(4f), (corner - 3.dp.toPx()).coerceAtLeast(4f))
    )

    // Glossy molded candy-glass top highlight capsule + pinpoint specular dot
    val pillH = (minOf(deckW, deckH) * 0.14f).coerceIn(3.dp.toPx(), 5.5.dp.toPx())
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isHero) 0.72f else 0.50f),
                Color.White.copy(alpha = if (isHero) 0.38f else 0.22f)
            ),
            startX = topLeftX + deckW * 0.10f,
            endX = topLeftX + deckW * 0.78f
        ),
        topLeft = Offset(topLeftX + deckW * 0.10f, topLeftY + 3.8.dp.toPx()),
        size = Size(deckW * 0.66f, pillH),
        cornerRadius = CornerRadius(pillH, pillH)
    )
    drawCircle(
        color = Color.White.copy(alpha = if (isHero) 0.85f else 0.60f),
        radius = pillH * 0.42f,
        center = Offset(topLeftX + deckW * 0.84f, topLeftY + 3.8.dp.toPx() + pillH * 0.5f)
    )
}

private fun DrawScope.drawWoodGrainTexture(
    palette: Block3DPalette,
    orientation: Orientation,
    isHero: Boolean,
    topLeftX: Float,
    topLeftY: Float,
    deckW: Float,
    deckH: Float,
    seed: Int
) {
    // Organic wood grain fibers running along the block's natural length
    val grainStroke = 1.2.dp.toPx()
    val grainColor = palette.detailAccent.copy(alpha = 0.34f)
    val lightGrainColor = palette.specularTop.copy(alpha = 0.16f)
    val phase = (seed % 7) * 0.9f

    if (orientation == Orientation.HORIZONTAL) {
        val bands = 7
        for (i in 1..bands) {
            val baseY = topLeftY + (deckH / (bands + 1)) * i
            val path = Path().apply {
                moveTo(topLeftX, baseY)
                val steps = 8
                for (s in 1..steps) {
                    val t = s.toFloat() / steps
                    val x = topLeftX + deckW * t
                    val wave = sin(t * 5.2f + i * 1.1f + phase) * 2.1.dp.toPx()
                    lineTo(x, baseY + wave)
                }
            }
            drawPath(
                path = path,
                color = if (i % 3 == 0) lightGrainColor else grainColor,
                style = Stroke(width = grainStroke, cap = StrokeCap.Round)
            )
        }
        // Subtle wood knot ring
        val knotX = topLeftX + deckW * (0.24f + (seed % 3) * 0.24f)
        val knotY = topLeftY + deckH * 0.55f
        drawOval(
            color = palette.deepShadow.copy(alpha = 0.18f),
            topLeft = Offset(knotX - 7.dp.toPx(), knotY - 3.dp.toPx()),
            size = Size(14.dp.toPx(), 6.dp.toPx()),
            style = Stroke(width = 1.1.dp.toPx())
        )
    } else {
        val bands = 7
        for (i in 1..bands) {
            val baseX = topLeftX + (deckW / (bands + 1)) * i
            val path = Path().apply {
                moveTo(baseX, topLeftY)
                val steps = 8
                for (s in 1..steps) {
                    val t = s.toFloat() / steps
                    val y = topLeftY + deckH * t
                    val wave = sin(t * 5.2f + i * 1.1f + phase) * 2.1.dp.toPx()
                    lineTo(baseX + wave, y)
                }
            }
            drawPath(
                path = path,
                color = if (i % 3 == 0) lightGrainColor else grainColor,
                style = Stroke(width = grainStroke, cap = StrokeCap.Round)
            )
        }
    }

    // Warm satin varnish bevel highlight
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.specularTop.copy(alpha = if (isHero) 0.42f else 0.24f),
                Color.Transparent,
                palette.deepShadow.copy(alpha = 0.22f)
            ),
            startY = topLeftY,
            endY = topLeftY + deckH
        ),
        topLeft = Offset(topLeftX, topLeftY),
        size = Size(deckW, deckH)
    )
}

private fun DrawScope.drawNeonCircuitTexture(
    palette: Block3DPalette,
    orientation: Orientation,
    isHero: Boolean,
    pulseAlpha: Float,
    topLeftX: Float,
    topLeftY: Float,
    deckW: Float,
    deckH: Float,
    corner: Float
) {
    val glowAlpha = 0.72f + 0.28f * pulseAlpha
    val neonColor = if (isHero) palette.specularTop else palette.faceLight

    // Glowing inner neon tube frame
    val inset = 4.5.dp.toPx()
    drawRoundRect(
        color = neonColor.copy(alpha = 0.24f * glowAlpha),
        topLeft = Offset(topLeftX + inset, topLeftY + inset),
        size = Size((deckW - inset * 2).coerceAtLeast(4f), (deckH - inset * 2).coerceAtLeast(4f)),
        cornerRadius = CornerRadius((corner - 4.dp.toPx()).coerceAtLeast(3f), (corner - 4.dp.toPx()).coerceAtLeast(3f)),
        style = Stroke(width = 4.dp.toPx())
    )
    drawRoundRect(
        color = neonColor.copy(alpha = 0.92f * glowAlpha),
        topLeft = Offset(topLeftX + inset, topLeftY + inset),
        size = Size((deckW - inset * 2).coerceAtLeast(4f), (deckH - inset * 2).coerceAtLeast(4f)),
        cornerRadius = CornerRadius((corner - 4.dp.toPx()).coerceAtLeast(3f), (corner - 4.dp.toPx()).coerceAtLeast(3f)),
        style = Stroke(width = 1.4.dp.toPx())
    )

    // Luminous PCB circuit traces & glowing energy nodes
    val cx = topLeftX + deckW / 2f
    val cy = topLeftY + deckH / 2f
    val nodeRadius = 2.6.dp.toPx()
    val traceStroke = 1.5.dp.toPx()

    if (!isHero) {
        if (orientation == Orientation.HORIZONTAL) {
            val leftNode = Offset(topLeftX + deckW * 0.24f, cy)
            val rightNode = Offset(topLeftX + deckW * 0.76f, cy)
            val trace = Path().apply {
                moveTo(leftNode.x, leftNode.y)
                lineTo(cx - deckW * 0.08f, cy)
                lineTo(cx, cy - deckH * 0.16f)
                lineTo(cx + deckW * 0.08f, cy)
                lineTo(rightNode.x, rightNode.y)
            }
            drawPath(trace, color = palette.detailAccent.copy(alpha = 0.85f), style = Stroke(width = traceStroke, cap = StrokeCap.Round))
            drawCircle(color = palette.specularTop, radius = nodeRadius, center = leftNode)
            drawCircle(color = palette.specularTop, radius = nodeRadius, center = rightNode)
        } else {
            val topNode = Offset(cx, topLeftY + deckH * 0.24f)
            val bottomNode = Offset(cx, topLeftY + deckH * 0.76f)
            val trace = Path().apply {
                moveTo(topNode.x, topNode.y)
                lineTo(cx, cy - deckH * 0.08f)
                lineTo(cx + deckW * 0.16f, cy)
                lineTo(cx, cy + deckH * 0.08f)
                lineTo(bottomNode.x, bottomNode.y)
            }
            drawPath(trace, color = palette.detailAccent.copy(alpha = 0.85f), style = Stroke(width = traceStroke, cap = StrokeCap.Round))
            drawCircle(color = palette.specularTop, radius = nodeRadius, center = topNode)
            drawCircle(color = palette.specularTop, radius = nodeRadius, center = bottomNode)
        }
    }
}

private fun DrawScope.drawCyberpunkTexture(
    palette: Block3DPalette,
    orientation: Orientation,
    isHero: Boolean,
    topLeftX: Float,
    topLeftY: Float,
    deckW: Float,
    deckH: Float
) {
    // 1. Subtle holographic horizontal scanlines
    val scanStep = 4.5.dp.toPx()
    var sy = topLeftY + 3.dp.toPx()
    while (sy < topLeftY + deckH) {
        drawLine(
            color = Color.Black.copy(alpha = 0.12f),
            start = Offset(topLeftX, sy),
            end = Offset(topLeftX + deckW, sy),
            strokeWidth = 1.dp.toPx()
        )
        sy += scanStep
    }

    // 2. Diagonal industrial hazard stripes along one edge
    val stripeColor = palette.detailAccent.copy(alpha = if (isHero) 0.42f else 0.36f)
    val stripeSpacing = 9.dp.toPx()
    val stripeBand = 9.dp.toPx()
    val count = ((deckW + deckH) / stripeSpacing).toInt().coerceIn(3, 18)
    for (i in 0 until count) {
        val offset = i * stripeSpacing
        if (orientation == Orientation.HORIZONTAL) {
            drawLine(
                color = stripeColor,
                start = Offset(topLeftX + offset, topLeftY + deckH),
                end = Offset(topLeftX + offset + stripeBand, topLeftY + deckH - stripeBand),
                strokeWidth = 3.dp.toPx()
            )
        } else {
            drawLine(
                color = stripeColor,
                start = Offset(topLeftX, topLeftY + offset),
                end = Offset(topLeftX + stripeBand, topLeftY + offset + stripeBand),
                strokeWidth = 3.dp.toPx()
            )
        }
    }

    // 3. Armored angular panel seam
    val inset = 6.dp.toPx()
    val seamPath = Path().apply {
        moveTo(topLeftX + inset, topLeftY + inset + 5.dp.toPx())
        lineTo(topLeftX + inset + 5.dp.toPx(), topLeftY + inset)
        lineTo(topLeftX + deckW - inset, topLeftY + inset)
        lineTo(topLeftX + deckW - inset, topLeftY + deckH - inset - 5.dp.toPx())
        lineTo(topLeftX + deckW - inset - 5.dp.toPx(), topLeftY + deckH - inset)
        lineTo(topLeftX + inset, topLeftY + deckH - inset)
        close()
    }
    drawPath(
        path = seamPath,
        color = Color.White.copy(alpha = 0.28f),
        style = Stroke(width = 1.2.dp.toPx())
    )

    // 4. Corner micro-rivets
    val rivetOffset = 5.5.dp.toPx()
    val rivetRadius = 1.6.dp.toPx()
    val rivets = listOf(
        Offset(topLeftX + rivetOffset, topLeftY + rivetOffset),
        Offset(topLeftX + deckW - rivetOffset, topLeftY + rivetOffset),
        Offset(topLeftX + rivetOffset, topLeftY + deckH - rivetOffset),
        Offset(topLeftX + deckW - rivetOffset, topLeftY + deckH - rivetOffset)
    )
    rivets.forEach { pos ->
        drawCircle(color = palette.deepShadow.copy(alpha = 0.65f), radius = rivetRadius, center = pos)
        drawCircle(color = Color.White.copy(alpha = 0.45f), radius = rivetRadius * 0.45f, center = Offset(pos.x - 0.5f, pos.y - 0.5f))
    }
}

private fun DrawScope.drawArcticFrostTexture(
    palette: Block3DPalette,
    isHero: Boolean,
    topLeftX: Float,
    topLeftY: Float,
    deckW: Float,
    deckH: Float,
    seed: Int
) {
    // Faceted diagonal crystal refraction shards
    val shard1 = Path().apply {
        moveTo(topLeftX, topLeftY)
        lineTo(topLeftX + deckW * 0.62f, topLeftY)
        lineTo(topLeftX + deckW * 0.34f, topLeftY + deckH)
        lineTo(topLeftX, topLeftY + deckH * 0.72f)
        close()
    }
    drawPath(shard1, color = Color.White.copy(alpha = if (isHero) 0.28f else 0.20f))

    val shard2 = Path().apply {
        moveTo(topLeftX + deckW * 0.68f, topLeftY)
        lineTo(topLeftX + deckW, topLeftY + deckH * 0.38f)
        lineTo(topLeftX + deckW * 0.55f, topLeftY + deckH)
        close()
    }
    drawPath(shard2, color = palette.specularTop.copy(alpha = 0.24f))

    // Crisp glacial fracture lines
    drawLine(
        color = Color.White.copy(alpha = 0.42f),
        start = Offset(topLeftX + deckW * 0.15f, topLeftY + deckH * 0.22f),
        end = Offset(topLeftX + deckW * 0.52f, topLeftY + deckH * 0.78f),
        strokeWidth = 1.dp.toPx()
    )
    drawLine(
        color = Color.White.copy(alpha = 0.32f),
        start = Offset(topLeftX + deckW * 0.42f, topLeftY + deckH * 0.15f),
        end = Offset(topLeftX + deckW * 0.82f, topLeftY + deckH * 0.68f),
        strokeWidth = 1.dp.toPx()
    )

    // 4-point ice sparkle glints
    val glintX = topLeftX + deckW * (0.24f + (seed % 3) * 0.22f)
    val glintY = topLeftY + deckH * 0.32f
    val glintR = 4.5.dp.toPx()
    drawLine(
        color = Color.White.copy(alpha = 0.85f),
        start = Offset(glintX - glintR, glintY),
        end = Offset(glintX + glintR, glintY),
        strokeWidth = 1.3.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White.copy(alpha = 0.85f),
        start = Offset(glintX, glintY - glintR),
        end = Offset(glintX, glintY + glintR),
        strokeWidth = 1.3.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawVolcanicMagmaTexture(
    palette: Block3DPalette,
    orientation: Orientation,
    isHero: Boolean,
    pulseAlpha: Float,
    topLeftX: Float,
    topLeftY: Float,
    deckW: Float,
    deckH: Float,
    seed: Int
) {
    val emberAlpha = 0.68f + 0.32f * pulseAlpha
    val veinPath = Path().apply {
        if (orientation == Orientation.HORIZONTAL) {
            val midY = topLeftY + deckH * (0.42f + (seed % 2) * 0.14f)
            moveTo(topLeftX + deckW * 0.08f, midY - 4.dp.toPx())
            lineTo(topLeftX + deckW * 0.32f, midY + 5.dp.toPx())
            lineTo(topLeftX + deckW * 0.56f, midY - 6.dp.toPx())
            lineTo(topLeftX + deckW * 0.78f, midY + 4.dp.toPx())
            lineTo(topLeftX + deckW * 0.92f, midY - 2.dp.toPx())
        } else {
            val midX = topLeftX + deckW * (0.42f + (seed % 2) * 0.14f)
            moveTo(midX - 4.dp.toPx(), topLeftY + deckH * 0.08f)
            lineTo(midX + 5.dp.toPx(), topLeftY + deckH * 0.32f)
            lineTo(midX - 6.dp.toPx(), topLeftY + deckH * 0.56f)
            lineTo(midX + 4.dp.toPx(), topLeftY + deckH * 0.78f)
            lineTo(midX - 2.dp.toPx(), topLeftY + deckH * 0.92f)
        }
    }

    // Outer molten glow
    drawPath(
        path = veinPath,
        color = palette.detailAccent.copy(alpha = 0.45f * emberAlpha),
        style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
    )
    // Bright incandescent lava core
    drawPath(
        path = veinPath,
        color = if (isHero) Color.White.copy(alpha = 0.9f) else palette.detailAccent.copy(alpha = 0.95f * emberAlpha),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
    )

    // Subtle hammered forge bevel sheen
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.specularTop.copy(alpha = 0.24f),
                Color.Transparent,
                Color.Black.copy(alpha = 0.28f)
            ),
            startY = topLeftY,
            endY = topLeftY + deckH
        ),
        topLeft = Offset(topLeftX, topLeftY),
        size = Size(deckW, deckH)
    )
}

private fun DrawScope.drawHeroPrismEmblem(
    palette: Block3DPalette,
    texture: BlockTextureType,
    topLeftX: Float,
    deckW: Float,
    deckH: Float,
    cy: Float
) {
    val diamondR = (minOf(deckW, deckH) * 0.33f).coerceAtMost(18.dp.toPx())
    val prismCenterX = topLeftX + deckW * 0.36f

    // Radiant golden aura behind faceted hero gem
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x99FFF8C4), Color.Transparent),
            center = Offset(prismCenterX, cy),
            radius = diamondR * 1.45f
        ),
        radius = diamondR * 1.45f,
        center = Offset(prismCenterX, cy)
    )

    // 4-facet beveled diamond gem + crown table
    val topFacet = Path().apply {
        moveTo(prismCenterX, cy - diamondR)
        lineTo(prismCenterX + diamondR * 0.92f, cy)
        lineTo(prismCenterX, cy)
        close()
    }
    val leftFacet = Path().apply {
        moveTo(prismCenterX, cy - diamondR)
        lineTo(prismCenterX - diamondR * 0.92f, cy)
        lineTo(prismCenterX, cy)
        close()
    }
    val bottomLeftFacet = Path().apply {
        moveTo(prismCenterX - diamondR * 0.92f, cy)
        lineTo(prismCenterX, cy + diamondR)
        lineTo(prismCenterX, cy)
        close()
    }
    val bottomRightFacet = Path().apply {
        moveTo(prismCenterX + diamondR * 0.92f, cy)
        lineTo(prismCenterX, cy + diamondR)
        lineTo(prismCenterX, cy)
        close()
    }
    val innerTable = Path().apply {
        moveTo(prismCenterX, cy - diamondR * 0.45f)
        lineTo(prismCenterX + diamondR * 0.42f, cy)
        lineTo(prismCenterX, cy + diamondR * 0.45f)
        lineTo(prismCenterX - diamondR * 0.42f, cy)
        close()
    }

    drawPath(leftFacet, color = Color.White.copy(alpha = 0.92f))
    drawPath(topFacet, color = palette.specularTop)
    drawPath(bottomLeftFacet, color = palette.rightWall)
    drawPath(bottomRightFacet, color = palette.bottomWall)
    drawPath(innerTable, color = Color(0xFFFFFCE0).copy(alpha = 0.72f))

    val gemOutline = Path().apply {
        moveTo(prismCenterX, cy - diamondR)
        lineTo(prismCenterX + diamondR * 0.92f, cy)
        lineTo(prismCenterX, cy + diamondR)
        lineTo(prismCenterX - diamondR * 0.92f, cy)
        close()
    }
    drawPath(gemOutline, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.2.dp.toPx()))

    // Crisp 4-point star sparkle on top-left facet
    val spX = prismCenterX - diamondR * 0.34f
    val spY = cy - diamondR * 0.36f
    val spR = (diamondR * 0.28f).coerceAtLeast(3.dp.toPx())
    drawLine(Color.White, Offset(spX - spR, spY), Offset(spX + spR, spY), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
    drawLine(Color.White, Offset(spX, spY - spR), Offset(spX, spY + spR), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)

    // Dual embossed exit directional chevron (> pointing to exit gate)
    val arrowX = topLeftX + deckW * 0.74f
    val chevSize = (minOf(deckW, deckH) * 0.21f).coerceAtMost(8.5.dp.toPx())
    val chevPath = Path().apply {
        moveTo(arrowX - chevSize * 0.45f, cy - chevSize)
        lineTo(arrowX + chevSize * 0.65f, cy)
        lineTo(arrowX - chevSize * 0.45f, cy + chevSize)
    }
    val chevronColor = if (texture == BlockTextureType.NEON_CIRCUIT) {
        palette.deepShadow
    } else {
        palette.deepShadow.copy(alpha = 0.92f)
    }
    drawPath(
        path = chevPath,
        color = Color.White.copy(alpha = 0.45f),
        style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
    )
    drawPath(
        path = chevPath,
        color = chevronColor,
        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawEmbossedGripRidges(
    palette: Block3DPalette,
    orientation: Orientation,
    cx: Float,
    cy: Float,
    deckW: Float,
    deckH: Float
) {
    if (orientation == Orientation.HORIZONTAL) {
        val ridgeW = (deckW * 0.28f).coerceAtMost(28.dp.toPx())
        for (i in -1..1) {
            val ry = cy + i * 5.5.dp.toPx()
            drawRoundRect(
                color = palette.deepShadow.copy(alpha = 0.35f),
                topLeft = Offset(cx - ridgeW / 2f, ry - 1.dp.toPx()),
                size = Size(ridgeW, 2.4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(cx - ridgeW / 2f, ry + 1.2.dp.toPx()),
                size = Size(ridgeW, 1.1.dp.toPx()),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
        }
    } else {
        val ridgeH = (deckH * 0.28f).coerceAtMost(28.dp.toPx())
        for (i in -1..1) {
            val rx = cx + i * 5.5.dp.toPx()
            drawRoundRect(
                color = palette.deepShadow.copy(alpha = 0.35f),
                topLeft = Offset(rx - 1.dp.toPx(), cy - ridgeH / 2f),
                size = Size(2.4.dp.toPx(), ridgeH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(rx + 1.2.dp.toPx(), cy - ridgeH / 2f),
                size = Size(1.1.dp.toPx(), ridgeH),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
        }
    }
}
