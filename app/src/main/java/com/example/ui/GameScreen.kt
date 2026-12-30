package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.LevelProgressEntity
import com.example.engine.DifficultyTier
import com.example.engine.SlidePuzzleEngine
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.RewardedAdUiState
import com.example.ui.components.SlideBoardCanvas
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.GameStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepSpaceSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.SunsetTangerine
import com.example.viewmodel.ActivePuzzleState
import java.util.Locale

private fun difficultyAccentColor(tier: DifficultyTier): Color = when (tier) {
    DifficultyTier.EASY -> EmeraldMint
    DifficultyTier.MEDIUM -> ElectricCyan
    DifficultyTier.HARD -> SunsetTangerine
    DifficultyTier.LEGENDARY -> CoralFlame
}

private fun formatTimer(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

@Composable
fun GameScreen(
    language: AppLanguage,
    puzzleState: ActivePuzzleState,
    rewardedAdState: RewardedAdUiState,
    boardTheme: BoardTheme,
    isThemeStudioOpen: Boolean,
    bestRecord: LevelProgressEntity?,
    onBack: () -> Unit,
    onBlockMoved: (blockId: String, targetPos: Int) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onClaimAdHint: () -> Unit,
    onDismissAd: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onOpenThemes: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    BackHandler { onBack() }

    val strings = stringsFor(language)
    val world = SlidePuzzleLevels.getWorld(puzzleState.level.worldId)
    val projectedStars = SlidePuzzleEngine.computeStars(
        moves = puzzleState.moves.coerceAtLeast(1),
        parMoves = puzzleState.level.parMoves
    )
    val boardLocked = puzzleState.isTimeExpired || rewardedAdState.isVisible || isThemeStudioOpen

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = boardTheme.screenBgMid,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            boardTheme.screenBgTop,
                            boardTheme.screenBgMid,
                            boardTheme.screenBgBottom
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val isWideLandscape = maxWidth > maxHeight + 120.dp

                if (isWideLandscape) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.42f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            GameTopHeader(
                                language = language,
                                strings = strings,
                                levelNumber = puzzleState.level.number,
                                worldName = if (language == AppLanguage.ARABIC) world.nameAr else world.nameEn,
                                difficulty = puzzleState.level.difficulty,
                                themeAccent = boardTheme.exitAccent,
                                onBack = onBack,
                                onOpenThemes = onOpenThemes,
                                onToggleLanguage = onToggleLanguage
                            )
                            StatsScoreBar(
                                strings = strings,
                                moves = puzzleState.moves,
                                parMoves = puzzleState.level.parMoves,
                                bestMoves = bestRecord?.bestMoves,
                                projectedStars = projectedStars,
                                remainingSeconds = puzzleState.remainingSeconds,
                                totalTimeLimitSeconds = puzzleState.level.timeLimitSeconds
                            )
                            GuidanceBanner(
                                strings = strings,
                                levelNumber = puzzleState.level.number,
                                hasActiveHint = puzzleState.activeHint != null
                            )
                            GameActionRow(
                                strings = strings,
                                canUndo = puzzleState.undoStack.isNotEmpty() && !puzzleState.isSolved && !puzzleState.isTimeExpired,
                                isComputingHint = puzzleState.isComputingHint,
                                freeHintAvailable = puzzleState.freeHintAvailable,
                                isSolved = puzzleState.isSolved,
                                isTimeExpired = puzzleState.isTimeExpired,
                                onUndo = onUndo,
                                onHint = onHint,
                                onRestart = onRestart
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.58f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            SlideBoardCanvas(
                                blocks = puzzleState.blocks,
                                activeHint = puzzleState.activeHint,
                                isSolved = puzzleState.isSolved,
                                isLocked = boardLocked,
                                exitLabel = strings.exitGateLabel,
                                boardTheme = boardTheme,
                                onBlockMoved = onBlockMoved,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp)
                            .align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GameTopHeader(
                                language = language,
                                strings = strings,
                                levelNumber = puzzleState.level.number,
                                worldName = if (language == AppLanguage.ARABIC) world.nameAr else world.nameEn,
                                difficulty = puzzleState.level.difficulty,
                                themeAccent = boardTheme.exitAccent,
                                onBack = onBack,
                                onOpenThemes = onOpenThemes,
                                onToggleLanguage = onToggleLanguage
                            )
                            StatsScoreBar(
                                strings = strings,
                                moves = puzzleState.moves,
                                parMoves = puzzleState.level.parMoves,
                                bestMoves = bestRecord?.bestMoves,
                                projectedStars = projectedStars,
                                remainingSeconds = puzzleState.remainingSeconds,
                                totalTimeLimitSeconds = puzzleState.level.timeLimitSeconds
                            )
                        }

                        // Center Interactive 3D Board
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            SlideBoardCanvas(
                                blocks = puzzleState.blocks,
                                activeHint = puzzleState.activeHint,
                                isSolved = puzzleState.isSolved,
                                isLocked = boardLocked,
                                exitLabel = strings.exitGateLabel,
                                boardTheme = boardTheme,
                                onBlockMoved = onBlockMoved,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GuidanceBanner(
                                strings = strings,
                                levelNumber = puzzleState.level.number,
                                hasActiveHint = puzzleState.activeHint != null
                            )
                            GameActionRow(
                                strings = strings,
                                canUndo = puzzleState.undoStack.isNotEmpty() && !puzzleState.isSolved && !puzzleState.isTimeExpired,
                                isComputingHint = puzzleState.isComputingHint,
                                freeHintAvailable = puzzleState.freeHintAvailable,
                                isSolved = puzzleState.isSolved,
                                isTimeExpired = puzzleState.isTimeExpired,
                                onUndo = onUndo,
                                onHint = onHint,
                                onRestart = onRestart
                            )
                        }
                    }
                }
            }
        }
    }

    if (puzzleState.isSolved) {
        VictoryDialog(
            strings = strings,
            puzzleState = puzzleState,
            hasNextLevel = puzzleState.level.number < SlidePuzzleLevels.TOTAL_LEVELS,
            onNextLevel = onNextLevel,
            onReplay = onRestart,
            onAllLevels = onBack
        )
    } else if (puzzleState.isTimeExpired) {
        TimeUpDialog(
            strings = strings,
            onTryAgain = onRestart,
            onAllLevels = onBack
        )
    }

    if (rewardedAdState.isVisible) {
        RewardedAdDialog(
            strings = strings,
            adState = rewardedAdState,
            onClaimHint = onClaimAdHint,
            onDismiss = onDismissAd
        )
    }
}

@Composable
private fun GameTopHeader(
    language: AppLanguage,
    strings: GameStrings,
    levelNumber: Int,
    worldName: String,
    difficulty: DifficultyTier,
    themeAccent: Color,
    onBack: () -> Unit,
    onOpenThemes: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val diffColor = difficultyAccentColor(difficulty)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("game_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = strings.backContentDescription,
                tint = CrispWhite,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${strings.levelLabel} $levelNumber",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RadiantGold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = diffColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, diffColor.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = strings.difficultyLabel(difficulty),
                        style = MaterialTheme.typography.labelSmall,
                        color = diffColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = worldName,
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenThemes,
                modifier = Modifier.testTag("game_themes_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = strings.themesButtonLabel,
                    tint = themeAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onToggleLanguage,
                modifier = Modifier.testTag("game_language_toggle")
            ) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = if (language == AppLanguage.ARABIC) "Switch to English" else "التبديل للعربية",
                    tint = ElectricCyan,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun StatsScoreBar(
    strings: GameStrings,
    moves: Int,
    parMoves: Int,
    bestMoves: Int?,
    projectedStars: Int,
    remainingSeconds: Int?,
    totalTimeLimitSeconds: Int?
) {
    val isUrgent = remainingSeconds != null && remainingSeconds <= 10
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = DeepSpaceSurface,
        border = BorderStroke(
            width = if (isUrgent) 1.5.dp else 1.dp,
            color = if (isUrgent) CoralFlame else SubtleOutline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricColumn(label = strings.movesLabel, value = moves.toString(), accent = CrispWhite)
                MetricColumn(label = strings.parLabel, value = parMoves.toString(), accent = ElectricCyan)
                MetricColumn(
                    label = strings.bestLabel,
                    value = bestMoves?.takeIf { it > 0 }?.toString() ?: "—",
                    accent = EmeraldMint
                )

                if (remainingSeconds != null) {
                    val timerAccent = if (isUrgent) CoralFlame else SunsetTangerine
                    Surface(
                        modifier = Modifier.testTag("level_timer_badge"),
                        shape = RoundedCornerShape(12.dp),
                        color = timerAccent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, timerAccent.copy(alpha = 0.75f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = strings.timedChallengeTag,
                                tint = timerAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = formatTimer(remainingSeconds),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isUrgent) CoralFlame else CrispWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = if (i <= projectedStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = null,
                                tint = if (i <= projectedStars) RadiantGold else MutedLavender.copy(alpha = 0.35f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (remainingSeconds != null && totalTimeLimitSeconds != null && totalTimeLimitSeconds > 0) {
                val fraction = (remainingSeconds.toFloat() / totalTimeLimitSeconds.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isUrgent) CoralFlame else SunsetTangerine,
                    trackColor = ElevatedCardSurface
                )
            }
        }
    }
}

@Composable
private fun MetricColumn(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedLavender
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GuidanceBanner(
    strings: GameStrings,
    levelNumber: Int,
    hasActiveHint: Boolean
) {
    val showBanner = hasActiveHint || levelNumber == 1
    AnimatedVisibility(visible = showBanner, enter = fadeIn(), exit = fadeOut()) {
        val accent = if (hasActiveHint) ElectricCyan else RadiantGold
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = accent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
        ) {
            Text(
                text = if (hasActiveHint) strings.hintActiveMessage else strings.tutorialBanner,
                style = MaterialTheme.typography.bodySmall,
                color = CrispWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun GameActionRow(
    strings: GameStrings,
    canUndo: Boolean,
    isComputingHint: Boolean,
    freeHintAvailable: Boolean,
    isSolved: Boolean,
    isTimeExpired: Boolean,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TactileActionButton(
            icon = Icons.AutoMirrored.Filled.Undo,
            label = strings.undoLabel,
            accent = AmethystGlow,
            enabled = canUndo,
            onClick = onUndo,
            modifier = Modifier
                .weight(0.82f)
                .testTag("undo_button")
        )
        TactileActionButton(
            icon = if (freeHintAvailable) Icons.Filled.Lightbulb else Icons.Filled.OndemandVideo,
            label = if (freeHintAvailable) strings.hintFreeLabel else strings.hintWatchAdLabel,
            accent = if (freeHintAvailable) ElectricCyan else RadiantGold,
            enabled = !isSolved && !isTimeExpired && !isComputingHint,
            isLoading = isComputingHint,
            emphasized = !freeHintAvailable,
            onClick = onHint,
            modifier = Modifier
                .weight(1.36f)
                .testTag("hint_button")
        )
        TactileActionButton(
            icon = Icons.Filled.Refresh,
            label = strings.restartLabel,
            accent = CoralFlame,
            enabled = true,
            onClick = onRestart,
            modifier = Modifier
                .weight(0.82f)
                .testTag("restart_button")
        )
    }
}

@Composable
private fun TactileActionButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    enabled: Boolean,
    isLoading: Boolean = false,
    emphasized: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = when {
        !enabled -> DeepSpaceSurface.copy(alpha = 0.55f)
        emphasized -> accent.copy(alpha = 0.16f)
        else -> ElevatedCardSurface
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 58.dp),
        shape = RoundedCornerShape(18.dp),
        color = container,
        border = BorderStroke(
            width = if (emphasized && enabled) 2.dp else 1.5.dp,
            color = if (enabled) accent.copy(alpha = 0.72f) else SubtleOutline.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = accent,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) accent else MutedLavender.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) CrispWhite else MutedLavender.copy(alpha = 0.4f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TimeUpDialog(
    strings: GameStrings,
    onTryAgain: () -> Unit,
    onAllLevels: () -> Unit
) {
    Dialog(
        onDismissRequest = onAllLevels,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("time_up_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = DeepSpaceSurface,
            border = BorderStroke(2.dp, CoralFlame.copy(alpha = 0.85f)),
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.HourglassEmpty,
                    contentDescription = null,
                    tint = CoralFlame,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.timeUpTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.timeUpSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onTryAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("time_up_retry_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralFlame,
                        contentColor = CrispWhite
                    )
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.tryAgainButton,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onAllLevels,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("time_up_levels_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SubtleOutline)
                ) {
                    Icon(Icons.Filled.GridView, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.allLevelsButton, color = CrispWhite)
                }
            }
        }
    }
}

@Composable
private fun RewardedAdDialog(
    strings: GameStrings,
    adState: RewardedAdUiState,
    onClaimHint: () -> Unit,
    onDismiss: () -> Unit
) {
    val total = adState.totalSeconds.coerceAtLeast(1)
    val progress = ((total - adState.remainingSeconds).toFloat() / total.toFloat()).coerceIn(0f, 1f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rewarded_ad_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = DeepSpaceSurface,
            border = BorderStroke(2.dp, RadiantGold.copy(alpha = 0.85f)),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RadiantGold.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = strings.adBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = RadiantGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Icon(
                    imageVector = Icons.Filled.OndemandVideo,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(54.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.adDialogTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = strings.adDialogSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = if (adState.canClaimReward) EmeraldMint else RadiantGold,
                    trackColor = ElevatedCardSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (adState.canClaimReward) {
                        strings.adClaimHintButton
                    } else {
                        String.format(Locale.getDefault(), strings.adSecondsLeftFormat, adState.remainingSeconds)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (adState.canClaimReward) EmeraldMint else RadiantGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onClaimHint,
                    enabled = adState.canClaimReward,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("claim_ad_hint_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldMint,
                        contentColor = Color(0xFF042619),
                        disabledContainerColor = ElevatedCardSurface,
                        disabledContentColor = MutedLavender.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.adClaimHintButton,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cancel_ad_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SubtleOutline)
                ) {
                    Text(strings.adCancelButton, color = MutedLavender)
                }
            }
        }
    }
}

@Composable
private fun VictoryDialog(
    strings: GameStrings,
    puzzleState: ActivePuzzleState,
    hasNextLevel: Boolean,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onAllLevels: () -> Unit
) {
    Dialog(
        onDismissRequest = onAllLevels,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("victory_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = DeepSpaceSurface,
            border = BorderStroke(2.dp, RadiantGold.copy(alpha = 0.8f)),
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!hasNextLevel) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = RadiantGold,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Animated Star Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..3) {
                        val earned = i <= puzzleState.earnedStars
                        Icon(
                            imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = if (earned) RadiantGold else MutedLavender.copy(alpha = 0.35f),
                            modifier = Modifier.size(if (i == 2) 48.dp else 38.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (hasNextLevel) strings.victoryTitle else strings.grandVictoryTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )

                if (puzzleState.isNewBest) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldMint.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, EmeraldMint)
                    ) {
                        Text(
                            text = strings.newRecordBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldMint,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val subtitle = if (!hasNextLevel) {
                    strings.grandVictorySubtitle
                } else {
                    when (puzzleState.earnedStars) {
                        3 -> strings.victorySubtitle3
                        2 -> strings.victorySubtitle2
                        else -> strings.victorySubtitle1
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Score summary pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedCardSurface
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(strings.movesLabel, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                            Text(
                                text = puzzleState.moves.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = RadiantGold
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedCardSurface
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(strings.parLabel, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                            Text(
                                text = puzzleState.level.parMoves.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = ElectricCyan
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (hasNextLevel) {
                    Button(
                        onClick = onNextLevel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("next_level_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RadiantGold,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = strings.nextLevelButton,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReplay,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("victory_replay_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SubtleOutline)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.replayButton, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onAllLevels,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("victory_levels_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            Icons.Filled.GridView,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.allLevelsButton, color = CrispWhite, maxLines = 1)
                    }
                }
            }
        }
    }
}
