package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import com.example.ui.i18n.AppLanguage
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.engine.Orientation
import com.example.engine.PuzzleBlock
import com.example.engine.PuzzleMove
import com.example.engine.SlideBounds
import com.example.engine.SlidePuzzleEngine
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldMintDark
import com.example.ui.theme.EmeraldMintLight
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SlideBoardCanvas(
    blocks: List<PuzzleBlock>,
    activeHint: PuzzleMove?,
    isSolved: Boolean,
    isLocked: Boolean,
    exitLabel: String,
    language: AppLanguage,
    onBlockMoved: (blockId: String, targetPos: Int) -> Unit,
    modifier: Modifier = Modifier,
    boardTheme: BoardTheme = BoardThemes.RoyalGem
) {
    val latestBlocks by rememberUpdatedState(blocks)
    val exitRows = blocks.filter { it.isHero }.map { it.row }
    val latestOnMoved by rememberUpdatedState(onBlockMoved)
    val haptic = LocalHapticFeedback.current

    // Defer reading pulseAlpha strictly to draw phase (zero recompositions per frame!)
    val infiniteTransition = rememberInfiniteTransition(label = "board_3d_pulse")
    val pulseAlphaState = infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val animatedCelebrationState = animateFloatAsState(
        targetValue = if (isSolved) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "celebration"
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier.testTag("slide_puzzle_board"),
            contentAlignment = Alignment.Center
        ) {
            val boardOuterSize = minOf(maxWidth, maxHeight)
            val framePadding = 8.dp
            val exitTabWidth = 20.dp
            val innerGridSize = (boardOuterSize - framePadding * 2 - exitTabWidth).coerceAtLeast(1.dp)
            val density = LocalDensity.current
            val cellSizeDp = innerGridSize / SlidePuzzleEngine.GRID_SIZE
            val cellSizePx = with(density) { cellSizeDp.toPx() }

            Box(
                modifier = Modifier.size(
                    width = innerGridSize + framePadding * 2 + exitTabWidth,
                    height = innerGridSize + framePadding * 2 + 8.dp
                ),
                contentAlignment = Alignment.TopStart
            ) {
                // 3D Extruded Board Base Chassis (static composition, lightweight elevation)
                Box(
                    modifier = Modifier
                        .size(
                            width = innerGridSize + framePadding * 2,
                            height = innerGridSize + framePadding * 2 + 8.dp
                        )
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = boardTheme.chassisGlowAmbient,
                            spotColor = boardTheme.chassisGlowSpot
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    boardTheme.chassisPedestalTop,
                                    boardTheme.chassisPedestalBottom
                                )
                            )
                        )
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    boardTheme.chassisFrameLight,
                                    boardTheme.chassisFrameMid,
                                    boardTheme.chassisFrameDark
                                )
                            )
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    boardTheme.chassisBorderStart,
                                    boardTheme.chassisBorderMid,
                                    boardTheme.chassisBorderEnd
                                )
                            ),
                            shape = RoundedCornerShape(26.dp)
                        )
                )

                // 3D Glowing Exit Tunnel (animated strictly in drawBehind without recomposition)
                for (exitRow in exitRows) {
                    Box(
                        modifier = Modifier
                            .offset(
                                x = innerGridSize + framePadding - 4.dp,
                                y = framePadding + cellSizeDp * exitRow
                            )
                            .size(width = framePadding + exitTabWidth + 4.dp, height = cellSizeDp)
                            .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                            .drawWithCache {
                                val rail = Path().apply {
                                    moveTo(8.dp.toPx(), 4.dp.toPx())
                                    lineTo(size.width - 5.dp.toPx(), 4.dp.toPx())
                                    lineTo(size.width - 5.dp.toPx(), size.height - 4.dp.toPx())
                                    lineTo(8.dp.toPx(), size.height - 4.dp.toPx())
                                }
                                val rim = Stroke(
                                    width = 4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                                val tunnel = Brush.verticalGradient(
                                    listOf(Color(0xFF063D2C), EmeraldMintDark.copy(alpha = 0.28f), Color(0xFF063D2C))
                                )
                                onDrawBehind {
                                    drawRect(brush = tunnel)
                                    drawPath(
                                        path = rail,
                                        color = EmeraldMint.copy(alpha = 0.72f + 0.28f * pulseAlphaState.value),
                                        style = rim
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = exitLabel,
                            tint = EmeraldMintLight,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // 3D Recessed Inner Play Chamber
                Box(
                    modifier = Modifier
                        .offset(x = framePadding, y = framePadding)
                        .size(innerGridSize)
                        .clip(RoundedCornerShape(16.dp))
                        .background(boardTheme.wellBg)
                ) {
                    // Static 3D Recessed Chamber Walls + 3D Sunken Cell Sockets (drawn once, zero pulse redraw!)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cellW = size.width / SlidePuzzleEngine.GRID_SIZE
                        val cellH = size.height / SlidePuzzleEngine.GRID_SIZE
                        val gap = 3.5.dp.toPx()
                        val corner = 8.dp.toPx()
                        val socketDepth = 3.dp.toPx()

                        // Top & Left deep inner wall shadow
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent),
                                startY = 0f,
                                endY = 14.dp.toPx()
                            ),
                            topLeft = Offset.Zero,
                            size = Size(size.width, 14.dp.toPx())
                        )
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent),
                                startX = 0f,
                                endX = 12.dp.toPx()
                            ),
                            topLeft = Offset.Zero,
                            size = Size(12.dp.toPx(), size.height)
                        )

                        // Energy guide strip on Exit Row
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    EmeraldMint.copy(alpha = 0.12f),
                                    EmeraldMint.copy(alpha = 0.28f)
                                )
                            ),
                            topLeft = Offset(0f, cellH * SlidePuzzleEngine.EXIT_ROW),
                            size = Size(size.width, cellH * exitRows.size)
                        )

                        // 3D Sunken Cell Tiles
                        for (r in 0 until SlidePuzzleEngine.GRID_SIZE) {
                            for (c in 0 until SlidePuzzleEngine.GRID_SIZE) {
                                val isExitRow = r in exitRows
                                val x = c * cellW + gap
                                val y = r * cellH + gap
                                val w = cellW - gap * 2
                                val h = cellH - gap * 2

                                drawRoundRect(
                                    color = boardTheme.socketShadow,
                                    topLeft = Offset(x, y),
                                    size = Size(w, h),
                                    cornerRadius = CornerRadius(corner, corner)
                                )
                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        colors = if (isExitRow) {
                                            listOf(boardTheme.socketExitStart, boardTheme.socketExitEnd)
                                        } else {
                                            listOf(boardTheme.socketNormalStart, boardTheme.socketNormalEnd)
                                        },
                                        start = Offset(x, y),
                                        end = Offset(x + w, y + h)
                                    ),
                                    topLeft = Offset(x + socketDepth * 0.6f, y + socketDepth),
                                    size = Size(w - socketDepth * 0.6f, h - socketDepth),
                                    cornerRadius = CornerRadius(corner - 1f, corner - 1f)
                                )
                                drawRoundRect(
                                    color = if (isExitRow) {
                                        EmeraldMint.copy(alpha = 0.28f)
                                    } else {
                                        boardTheme.socketRimNormal.copy(alpha = 0.36f)
                                    },
                                    topLeft = Offset(x, y),
                                    size = Size(w, h),
                                    cornerRadius = CornerRadius(corner, corner),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                        }
                    }

                    // Active Hint Target Overlay (only active when a hint is displayed; animates in draw phase)
                    if (activeHint != null && !isSolved && !isLocked) {
                        val hintedBlock = blocks.firstOrNull { it.id == activeHint.blockId }
                        if (hintedBlock != null) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val pulse = pulseAlphaState.value
                                val cellW = size.width / SlidePuzzleEngine.GRID_SIZE
                                val cellH = size.height / SlidePuzzleEngine.GRID_SIZE
                                val wCells = if (hintedBlock.orientation == Orientation.HORIZONTAL) hintedBlock.length else 1
                                val hCells = if (hintedBlock.orientation == Orientation.VERTICAL) hintedBlock.length else 1
                                val inset = 5.dp.toPx()
                                val targetLeft = activeHint.toCol * cellW + inset
                                val targetTop = activeHint.toRow * cellH + inset
                                val targetW = wCells * cellW - inset * 2
                                val targetH = hCells * cellH - inset * 2

                                drawRoundRect(
                                    color = boardTheme.hintColor.copy(alpha = 0.24f * pulse),
                                    topLeft = Offset(targetLeft, targetTop),
                                    size = Size(targetW, targetH),
                                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                                )
                                drawRoundRect(
                                    color = boardTheme.hintLight.copy(alpha = 0.95f * pulse),
                                    topLeft = Offset(targetLeft, targetTop),
                                    size = Size(targetW, targetH),
                                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                                    style = Stroke(
                                        width = 2.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                    )
                                )
                            }
                        }
                    }

                    // 3D Textured Sculpted Draggable Blocks (only hinted block reads pulseAlphaState!)
                    blocks.forEach { block ->
                        key(block.id) {
                            val isHinted = activeHint?.blockId == block.id && !isSolved && !isLocked
                            Draggable3DSlideBlock(
                                block = block,
                                language = language,
                                boardTheme = boardTheme,
                                cellSizePx = cellSizePx,
                                isHinted = isHinted,
                                pulseAlphaProvider = if (isHinted) {
                                    { pulseAlphaState.value }
                                } else {
                                    { 1f }
                                },
                                isSolved = isSolved,
                                isLocked = isLocked,
                                getLatestBlocks = { latestBlocks },
                                onCommittedMove = { targetPos ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    latestOnMoved(block.id, targetPos)
                                }
                            )
                        }
                    }

                    // 3D Celebration Starburst Particles (draw phase only when solved)
                    if (isSolved) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val progress = animatedCelebrationState.value
                            if (progress > 0.01f && progress < 0.99f) {
                                val center = Offset(size.width * 0.85f, size.height * (2.5f / 6f))
                                val confettiColors = listOf(
                                    boardTheme.heroPalette.faceBase,
                                    boardTheme.cyanPalette.faceBase,
                                    boardTheme.coralPalette.faceBase,
                                    boardTheme.emeraldPalette.faceBase,
                                    boardTheme.amethystPalette.faceBase
                                )
                                val count = 20
                                for (i in 0 until count) {
                                    val angle = (i.toFloat() / count) * 2f * Math.PI.toFloat()
                                    val radius = (size.minDimension * 0.50f) * progress * (0.55f + (i % 3) * 0.24f)
                                    val px = center.x + cos(angle) * radius
                                    val py = center.y + sin(angle) * radius
                                    val alpha = (1f - progress).coerceIn(0f, 1f)
                                    drawCircle(
                                        color = confettiColors[i % confettiColors.size].copy(alpha = alpha),
                                        radius = 7.5.dp.toPx() * (1f - progress * 0.45f),
                                        center = Offset(px, py)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Draggable3DSlideBlock(
    block: PuzzleBlock,
    language: AppLanguage,
    boardTheme: BoardTheme,
    cellSizePx: Float,
    isHinted: Boolean,
    pulseAlphaProvider: () -> Float,
    isSolved: Boolean,
    isLocked: Boolean,
    getLatestBlocks: () -> List<PuzzleBlock>,
    onCommittedMove: (targetPos: Int) -> Unit
) {
    val density = LocalDensity.current
    val latestBlock by rememberUpdatedState(block)
    val latestOnCommit by rememberUpdatedState(onCommittedMove)

    var isDragging by remember { mutableStateOf(false) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var activeBounds by remember { mutableStateOf(SlideBounds(0, 0)) }

    val basePos = if (block.orientation == Orientation.HORIZONTAL) block.col else block.row
    val targetAnimatedPos = if (isSolved && block.isHero) {
        basePos.toFloat() + 0.45f
    } else {
        basePos.toFloat()
    }

    val animatedGridPosState = animateFloatAsState(
        targetValue = targetAnimatedPos,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "block_3d_pos_${block.id}"
    )

    val liftDpState = animateDpAsState(
        targetValue = if (isDragging) 3.5.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "block_3d_lift_${block.id}"
    )

    val blockWidthDp = with(density) {
        ((if (block.orientation == Orientation.HORIZONTAL) block.length else 1) * cellSizePx).toDp()
    }
    val blockHeightDp = with(density) {
        ((if (block.orientation == Orientation.VERTICAL) block.length else 1) * cellSizePx).toDp()
    }

    val palette = boardTheme.paletteFor(block.style)
    val blockSeed = remember(block.id) { block.id.hashCode().let { if (it < 0) -it else it } }

    Box(
        modifier = Modifier
            .offset {
                val effectiveX = if (block.orientation == Orientation.HORIZONTAL) {
                    if (isDragging) basePos * cellSizePx + dragOffsetPx else animatedGridPosState.value * cellSizePx
                } else {
                    block.col * cellSizePx
                }
                val effectiveY = if (block.orientation == Orientation.VERTICAL) {
                    if (isDragging) basePos * cellSizePx + dragOffsetPx else animatedGridPosState.value * cellSizePx
                } else {
                    block.row * cellSizePx
                }
                IntOffset(effectiveX.roundToInt(), effectiveY.roundToInt())
            }
            .size(width = blockWidthDp, height = blockHeightDp)
            .padding(2.dp)
            .testTag("puzzle_block_${block.id}")
            .semantics {
                val ar = language == AppLanguage.ARABIC
                val horizontal = block.orientation == Orientation.HORIZONTAL
                val piece = when {
                    block.isHero -> if (ar) "القطعة الذهبية" else "Gold block"
                    horizontal -> if (ar) "قطعة أفقية" else "Horizontal block"
                    else -> if (ar) "قطعة عمودية" else "Vertical block"
                }
                contentDescription = if (ar) {
                    "$piece، الصف ${block.row + 1}، العمود ${block.col + 1}، الطول ${block.length}"
                } else {
                    "$piece, row ${block.row + 1}, column ${block.col + 1}, length ${block.length}"
                }
                if (isSolved || isLocked) {
                    disabled()
                } else {
                    val bounds = SlidePuzzleEngine.computeSlideBounds(getLatestBlocks(), block.id)
                    customActions = buildList {
                        if (basePos > bounds.minPos) {
                            val label = if (horizontal) {
                                if (ar) "يسارًا" else "Left"
                            } else if (ar) "أعلى" else "Up"
                            add(CustomAccessibilityAction(label) {
                                latestOnCommit(basePos - 1)
                                true
                            })
                        }
                        if (basePos < bounds.maxPos) {
                            val label = if (horizontal) {
                                if (ar) "يمينًا" else "Right"
                            } else if (ar) "أسفل" else "Down"
                            add(CustomAccessibilityAction(label) {
                                latestOnCommit(basePos + 1)
                                true
                            })
                        }
                    }
                }
            }
            .pointerInput(block.id, cellSizePx, isSolved, isLocked) {
                if (isSolved || isLocked) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        activeBounds = SlidePuzzleEngine.computeSlideBounds(getLatestBlocks(), latestBlock.id)
                        dragOffsetPx = 0f
                        isDragging = true
                    },
                    onDragEnd = {
                        val b = latestBlock
                        val startPos = if (b.orientation == Orientation.HORIZONTAL) b.col else b.row
                        val deltaCells = if (cellSizePx > 0f) (dragOffsetPx / cellSizePx).roundToInt() else 0
                        val target = (startPos + deltaCells).coerceIn(activeBounds.minPos, activeBounds.maxPos)
                        isDragging = false
                        dragOffsetPx = 0f
                        if (target != startPos) {
                            latestOnCommit(target)
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                        dragOffsetPx = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val b = latestBlock
                        val startPos = if (b.orientation == Orientation.HORIZONTAL) b.col else b.row
                        val minPx = (activeBounds.minPos - startPos) * cellSizePx
                        val maxPx = (activeBounds.maxPos - startPos) * cellSizePx
                        val axisDelta = if (b.orientation == Orientation.HORIZONTAL) dragAmount.x else dragAmount.y
                        dragOffsetPx = (dragOffsetPx + axisDelta).coerceIn(minPx, maxPx)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val liftPx = liftDpState.value.toPx()
            val extrudeX = 5.dp.toPx()
            val extrudeY = 7.dp.toPx()
            val margin = 1.5.dp.toPx()
            val corner = 13.dp.toPx()

            val deckW = (size.width - extrudeX - margin * 2).coerceAtLeast(12f)
            val deckH = (size.height - extrudeY - margin * 2).coerceAtLeast(12f)

            drawSculpted3DBlock(
                palette = palette,
                texture = boardTheme.texture,
                orientation = block.orientation,
                isHero = block.isHero,
                theme = boardTheme,
                topLeftX = margin - liftPx * 0.4f,
                topLeftY = margin - liftPx,
                deckW = deckW,
                deckH = deckH,
                extrudeX = extrudeX,
                extrudeY = extrudeY,
                corner = corner,
                liftPx = liftPx,
                isDragging = isDragging,
                isHinted = isHinted,
                pulseAlpha = pulseAlphaProvider(),
                seed = blockSeed
            )
        }
    }
}
