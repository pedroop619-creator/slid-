package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.LevelProgressEntity
import com.example.engine.DifficultyTier
import com.example.engine.SlidePuzzleEngine
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.HeartsRegenStatus
import com.example.ui.components.AudioQuickControls
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.CartoonWorldBackdrop
import com.example.ui.components.CoinsStatusPill
import com.example.ui.components.HeartsStatusPill
import com.example.ui.components.Icon3DChronoCube
import com.example.ui.components.Icon3DCoin
import com.example.ui.components.Icon3DPlayReward
import com.example.ui.components.Icon3DShopVault
import com.example.ui.components.SlideBoardCanvas
import com.example.ui.components.formatCountdownMMSS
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

@Composable
fun GameScreen(
    language: AppLanguage,
    puzzleState: ActivePuzzleState,
    heartsStatus: HeartsRegenStatus,
    winStreak: Int,
    bonusHints: Int,
    extraTimeBoosters: Int,
    isShopOpen: Boolean,
    isAdVisible: Boolean,
    boardTheme: BoardTheme,
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    bestRecord: LevelProgressEntity?,
    topHudClearance: Dp = 70.dp,
    onShowTutorial: () -> Unit,
    onBack: () -> Unit,
    onBlockMoved: (blockId: String, targetPos: Int) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onUseExtraTime: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onDoubleVictoryCoinsAd: () -> Unit,
    onRescueTwoMovesAd: () -> Unit,
    onProtectStreakAd: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenThemes: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit
) {
    BackHandler { onBack() }

    val strings = stringsFor(language)
    val world = SlidePuzzleLevels.getWorld(puzzleState.level.worldId)
    val projectedStars = SlidePuzzleEngine.computeStars(
        moves = puzzleState.moves.coerceAtLeast(1),
        parMoves = puzzleState.level.parMoves
    )
    val boardLocked = puzzleState.isTimeExpired || isAdVisible || isShopOpen

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = boardTheme.screenBgMid,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Dynamic Per-World 3D Cartoon Backdrop behind the 3D puzzle board!
            CartoonWorldBackdrop(
                worldId = puzzleState.level.worldId,
                scrimAlpha = 0.48f,
                modifier = Modifier.fillMaxSize()
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(start = 14.dp, end = 14.dp, top = topHudClearance + 2.dp, bottom = 8.dp)
            ) {
                val isWideLandscape = maxWidth > maxHeight + 120.dp

                if (isWideLandscape) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.43f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            GameControlStrip(
                                strings = strings,
                                worldName = if (language == AppLanguage.ARABIC) world.nameAr else world.nameEn,
                                difficulty = puzzleState.level.difficulty,
                                themeAccent = boardTheme.exitAccent,
                                musicEnabled = musicEnabled,
                                sfxEnabled = sfxEnabled,
                                isTimed = puzzleState.remainingSeconds != null && !puzzleState.isSolved && !puzzleState.isTimeExpired,
                                extraTimeBoosters = extraTimeBoosters,
                                onOpenThemes = onOpenThemes,
                                onOpenShop = onOpenShop,
                                onUseExtraTime = onUseExtraTime,
                                onToggleMusic = onToggleMusic,
                                onToggleSfx = onToggleSfx
                            )
                            StatsScoreBar(
                                strings = strings,
                                moves = puzzleState.moves,
                                parMoves = puzzleState.level.parMoves,
                                bestMoves = bestRecord?.bestMoves,
                                projectedStars = projectedStars,
                                remainingSeconds = puzzleState.remainingSeconds,
                                totalTimeLimitSeconds = puzzleState.totalTimeSeconds ?: puzzleState.level.timeLimitSeconds
                            )
                            GuidanceBanner(
                                strings = strings,
                                onShowTutorial = onShowTutorial,
                                language = language,
                                levelNumber = puzzleState.level.number,
                                hasActiveHint = puzzleState.activeHint != null
                            )
                            GameActionRow(
                                strings = strings,
                                canUndo = puzzleState.undoStack.isNotEmpty() && !puzzleState.isSolved && !puzzleState.isTimeExpired,
                                isComputingHint = puzzleState.isComputingHint,
                                freeHintAvailable = puzzleState.freeHintAvailable,
                                bonusHints = bonusHints,
                                isSolved = puzzleState.isSolved,
                                isTimeExpired = puzzleState.isTimeExpired,
                                onUndo = onUndo,
                                onHint = onHint,
                                onRestart = onRestart
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.57f)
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GameControlStrip(
                                strings = strings,
                                worldName = if (language == AppLanguage.ARABIC) world.nameAr else world.nameEn,
                                difficulty = puzzleState.level.difficulty,
                                themeAccent = boardTheme.exitAccent,
                                musicEnabled = musicEnabled,
                                sfxEnabled = sfxEnabled,
                                isTimed = puzzleState.remainingSeconds != null && !puzzleState.isSolved && !puzzleState.isTimeExpired,
                                extraTimeBoosters = extraTimeBoosters,
                                onOpenThemes = onOpenThemes,
                                onOpenShop = onOpenShop,
                                onUseExtraTime = onUseExtraTime,
                                onToggleMusic = onToggleMusic,
                                onToggleSfx = onToggleSfx
                            )
                            StatsScoreBar(
                                strings = strings,
                                moves = puzzleState.moves,
                                parMoves = puzzleState.level.parMoves,
                                bestMoves = bestRecord?.bestMoves,
                                projectedStars = projectedStars,
                                remainingSeconds = puzzleState.remainingSeconds,
                                totalTimeLimitSeconds = puzzleState.totalTimeSeconds ?: puzzleState.level.timeLimitSeconds
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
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
                                onShowTutorial = onShowTutorial,
                                language = language,
                                levelNumber = puzzleState.level.number,
                                hasActiveHint = puzzleState.activeHint != null
                            )
                            GameActionRow(
                                strings = strings,
                                canUndo = puzzleState.undoStack.isNotEmpty() && !puzzleState.isSolved && !puzzleState.isTimeExpired,
                                isComputingHint = puzzleState.isComputingHint,
                                freeHintAvailable = puzzleState.freeHintAvailable,
                                bonusHints = bonusHints,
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

    if (puzzleState.isSolved && puzzleState.isRewardFinalized) {
        VictoryDialog(
            strings = strings,
            puzzleState = puzzleState,
            hasNextLevel = puzzleState.level.number < SlidePuzzleLevels.TOTAL_LEVELS,
            onDoubleCoinsAd = onDoubleVictoryCoinsAd,
            onNextLevel = onNextLevel,
            onReplay = onRestart,
            onAllLevels = onBack
        )
    } else if (puzzleState.isTimeExpired) {
        TimeUpDialog(
            strings = strings,
            heartsStatus = heartsStatus,
            winStreak = winStreak,
            lostHeart = puzzleState.lostHeartOnTimeUp,
            streakProtected = puzzleState.streakProtected,
            onRescueTwoMovesAd = onRescueTwoMovesAd,
            onProtectStreakAd = onProtectStreakAd,
            onTryAgain = onRestart,
            onOpenShop = onOpenShop,
            onAllLevels = onBack
        )
    }
}

@Composable
private fun GameControlStrip(
    strings: GameStrings,
    worldName: String,
    difficulty: DifficultyTier,
    themeAccent: Color,
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    isTimed: Boolean,
    extraTimeBoosters: Int,
    onOpenThemes: () -> Unit,
    onOpenShop: () -> Unit,
    onUseExtraTime: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit
) {
    val diffColor = difficultyAccentColor(difficulty)
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Start: World Name + Difficulty Pill (clean, never overlaps anchored HUD!)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = diffColor.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, diffColor.copy(alpha = 0.72f))
            ) {
                Text(
                    text = strings.difficultyLabel(difficulty),
                    style = MaterialTheme.typography.labelSmall,
                    color = diffColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            Text(
                text = worldName,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan,
                fontWeight = FontWeight.Bold
            )
        }

        // End: Audio + Skins + Timed Booster / Shop Quick Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            AudioQuickControls(
                strings = strings,
                musicEnabled = musicEnabled,
                sfxEnabled = sfxEnabled,
                onToggleMusic = onToggleMusic,
                onToggleSfx = onToggleSfx
            )
            IconButton(
                onClick = onOpenThemes,
                modifier = Modifier.testTag("game_themes_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = strings.themesButtonLabel,
                    tint = themeAccent,
                    modifier = Modifier.size(21.dp)
                )
            }
            if (isTimed) {
                Card3D(
                    topColor = Color(0xFF4F301B),
                    bottomColor = Color(0xFF2E1B0E),
                    lipColor = Color(0xFF170D06),
                    borderColor = SunsetTangerine.copy(alpha = 0.85f),
                    cornerRadius = 13.dp,
                    lipHeight = 3.dp,
                    onClick = onUseExtraTime,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("extra_time_booster_button")
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon3DChronoCube(modifier = Modifier.size(18.dp))
                        Text(
                            text = String.format(Locale.US, strings.extraTimeButtonFormat, extraTimeBoosters),
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            } else {
                Card3D(
                    topColor = Color(0xFF3E3068),
                    bottomColor = Color(0xFF231B45),
                    lipColor = Color(0xFF110D26),
                    borderColor = RadiantGold.copy(alpha = 0.72f),
                    cornerRadius = 13.dp,
                    lipHeight = 3.dp,
                    onClick = onOpenShop,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("game_shop_button")
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon3DShopVault(modifier = Modifier.size(18.dp))
                        Text(
                            text = strings.shopButtonLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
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
        shape = RoundedCornerShape(18.dp),
        color = Color(0xDD141236),
        border = BorderStroke(
            width = if (isUrgent) 1.6.dp else 1.dp,
            color = if (isUrgent) CoralFlame else SubtleOutline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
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
                        color = timerAccent.copy(alpha = 0.20f),
                        border = BorderStroke(1.dp, timerAccent.copy(alpha = 0.8f))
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
                                text = formatCountdownMMSS(remainingSeconds),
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
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GuidanceBanner(
    strings: GameStrings,
    onShowTutorial: () -> Unit,
    language: AppLanguage,
    levelNumber: Int,
    hasActiveHint: Boolean
) {
    val showBanner = hasActiveHint || levelNumber == 1
    AnimatedVisibility(visible = showBanner, enter = fadeIn(), exit = fadeOut()) {
        val accent = if (hasActiveHint) ElectricCyan else RadiantGold
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = accent.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (hasActiveHint) strings.hintActiveMessage else strings.tutorialBanner,
                    style = MaterialTheme.typography.bodySmall,
                    color = CrispWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 7.dp)
                )
                if (levelNumber == 1) {
                    TextButton(onClick = onShowTutorial) {
                        Text(if (language == AppLanguage.ARABIC) "الشرح" else "Tutorial", color = RadiantGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GameActionRow(
    strings: GameStrings,
    canUndo: Boolean,
    isComputingHint: Boolean,
    freeHintAvailable: Boolean,
    bonusHints: Int,
    isSolved: Boolean,
    isTimeExpired: Boolean,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit
) {
    val (hintIcon, hintLabel, hintAccent, hintEmphasized) = when {
        freeHintAvailable -> Quad(Icons.Filled.Lightbulb, strings.hintFreeLabel, ElectricCyan, false)
        bonusHints > 0 -> Quad(
            Icons.Filled.Lightbulb,
            String.format(Locale.US, strings.hintTokenFormat, bonusHints),
            EmeraldMint,
            false
        )
        else -> Quad(Icons.Filled.OndemandVideo, strings.hintWatchAdLabel, RadiantGold, true)
    }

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
            icon = hintIcon,
            label = hintLabel,
            accent = hintAccent,
            enabled = !isSolved && !isTimeExpired && !isComputingHint,
            isLoading = isComputingHint,
            emphasized = hintEmphasized,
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

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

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
    Card3D(
        topColor = if (!enabled) Color(0xFF1D1B3B) else if (emphasized) Color(0xFF473714) else Color(0xFF2B2561),
        bottomColor = if (!enabled) Color(0xFF14122B) else if (emphasized) Color(0xFF2C2109) else Color(0xFF1A1640),
        lipColor = Color(0xFF0A081E),
        borderColor = if (enabled) accent.copy(alpha = if (emphasized) 0.92f else 0.7f) else SubtleOutline.copy(alpha = 0.35f),
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 58.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 8.dp, vertical = 7.dp),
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
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) CrispWhite else MutedLavender.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TimeUpDialog(
    strings: GameStrings,
    heartsStatus: HeartsRegenStatus,
    winStreak: Int,
    lostHeart: Boolean,
    streakProtected: Boolean,
    onRescueTwoMovesAd: () -> Unit,
    onProtectStreakAd: () -> Unit,
    onTryAgain: () -> Unit,
    onOpenShop: () -> Unit,
    onAllLevels: () -> Unit
) {
    Dialog(
        onDismissRequest = onAllLevels,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Card3D(
            topColor = Color(0xFF28205A),
            bottomColor = DeepSpaceSurface,
            lipColor = Color(0xFF0A081E),
            borderColor = ElectricCyan.copy(alpha = 0.60f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("time_up_dialog")
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.slide_hourglass),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.timeUpTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (lostHeart) CoralFlame.copy(alpha = 0.18f) else EmeraldMint.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, if (lostHeart) CoralFlame else EmeraldMint)
                ) {
                    Text(
                        text = if (lostHeart) strings.heartLostBadge else strings.unlimitedProtectedBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (lostHeart) CoralFlame else EmeraldMint,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                HeartsStatusPill(strings = strings, heartsStatus = heartsStatus, onClick = onOpenShop)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.timeUpSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Contextual Smart AdMob Offer 1: Rescue with +2 Smart Moves + 15s!
                Button3D(
                    topColor = Color(0xFF4BFFAC),
                    bottomColor = Color(0xFF10BD73),
                    lipColor = Color(0xFF07633C),
                    borderColor = Color(0xFFB3FFDC),
                    onClick = onRescueTwoMovesAd,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("rescue_two_moves_ad_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon3DPlayReward(modifier = Modifier.size(22.dp))
                        Text(
                            text = strings.rescueTwoMovesAdButton,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF042619),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Contextual Smart AdMob Offer 2: Win Streak Shield when streak >= 2
                if (winStreak >= 2) {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (streakProtected) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldMint.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, EmeraldMint)
                        ) {
                            Text(
                                text = strings.streakProtectedBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldMint,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    } else {
                        Button3D(
                            topColor = Color(0xFFFFD866),
                            bottomColor = Color(0xFFFF981A),
                            lipColor = Color(0xFF994D00),
                            borderColor = Color(0xFFFFF2B8),
                            onClick = onProtectStreakAd,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("protect_streak_ad_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = Color(0xFF2B1C00), modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${strings.protectStreakAdButton} (×$winStreak)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF2B1C00),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(9.dp))

                Button3D(
                    topColor = if (heartsStatus.hearts > 0 || heartsStatus.isUnlimited) Color(0xFF54FF9E) else Color(0xFFFFE578),
                    bottomColor = if (heartsStatus.hearts > 0 || heartsStatus.isUnlimited) EmeraldMint else Color(0xFFFFAD1A),
                    lipColor = if (heartsStatus.hearts > 0 || heartsStatus.isUnlimited) Color(0xFF008542) else Color(0xFF995A00),
                    borderColor = CrispWhite.copy(alpha = 0.6f),
                    onClick = if (heartsStatus.hearts > 0 || heartsStatus.isUnlimited) onTryAgain else onOpenShop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("time_up_retry_button")
                ) {
                    Text(
                        text = if (heartsStatus.hearts > 0 || heartsStatus.isUnlimited) strings.tryAgainButton else strings.openShopButton,
                        style = MaterialTheme.typography.labelLarge,
                        color = NightIndigoBg,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onAllLevels,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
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
private fun VictoryDialog(
    strings: GameStrings,
    puzzleState: ActivePuzzleState,
    hasNextLevel: Boolean,
    onDoubleCoinsAd: () -> Unit,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onAllLevels: () -> Unit
) {
    Dialog(
        onDismissRequest = onAllLevels,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Card3D(
            topColor = Color(0xFF2A2363),
            bottomColor = DeepSpaceSurface,
            lipColor = Color(0xFF0A081E),
            borderColor = RadiantGold.copy(alpha = 0.88f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("victory_dialog")
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!hasNextLevel) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = RadiantGold,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..3) {
                        val earned = i <= puzzleState.earnedStars
                        val size = if (i == 2) 58.dp else 46.dp
                        if (earned) {
                            Image(
                                painter = painterResource(R.drawable.slide_victory_star),
                                contentDescription = null,
                                modifier = Modifier.size(size)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.StarOutline,
                                contentDescription = null,
                                tint = MutedLavender.copy(alpha = 0.45f),
                                modifier = Modifier.size(size)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (hasNextLevel) strings.victoryTitle else strings.grandVictoryTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Coins Earned + Piggy Bank Copy + Win Streak Badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (puzzleState.earnedCoins > 0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RadiantGold.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, RadiantGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon3DCoin(modifier = Modifier.size(16.dp))
                                Text(
                                    text = String.format(Locale.US, strings.coinsEarnedFormat, puzzleState.earnedCoins),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    if (puzzleState.piggyDeposited > 0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0x33FF85B3),
                            border = BorderStroke(1.dp, Color(0xFFFF85B3))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Filled.Savings, contentDescription = null, tint = Color(0xFFFF85B3), modifier = Modifier.size(14.dp))
                                Text(
                                    text = String.format(Locale.US, strings.piggyAddedFormat, puzzleState.piggyDeposited),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (puzzleState.winStreakAfterSolve >= 2) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SunsetTangerine.copy(alpha = 0.20f),
                        border = BorderStroke(1.dp, SunsetTangerine)
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.winStreakBadgeFormat, puzzleState.winStreakAfterSolve),
                            style = MaterialTheme.typography.labelMedium,
                            color = RadiantGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2× Coins Rewarded Ad CTA
                if (puzzleState.earnedCoins > 0) {
                    if (puzzleState.coinsDoubled) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldMint.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, EmeraldMint)
                        ) {
                            Text(
                                text = strings.coinsDoubledBadge,
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldMint,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    } else {
                        Button3D(
                            topColor = Color(0xFF4BFFAC),
                            bottomColor = Color(0xFF10BD73),
                            lipColor = Color(0xFF07633C),
                            borderColor = Color(0xFFB5FFDF),
                            onClick = onDoubleCoinsAd,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("double_coins_ad_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon3DPlayReward(modifier = Modifier.size(20.dp))
                                Text(
                                    text = strings.doubleCoinsAdButton,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF042619),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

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
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(strings.movesLabel, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                            Text(puzzleState.moves.toString(), style = MaterialTheme.typography.titleLarge, color = RadiantGold)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedCardSurface
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(strings.parLabel, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                            Text(puzzleState.level.parMoves.toString(), style = MaterialTheme.typography.titleLarge, color = ElectricCyan)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (hasNextLevel) {
                    Button3D(
                        topColor = Color(0xFF54FF9E),
                        bottomColor = EmeraldMint,
                        lipColor = Color(0xFF008542),
                        borderColor = Color(0xFFB8FFDA),
                        onClick = onNextLevel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("next_level_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (puzzleState.level.number % SlidePuzzleLevels.LEVELS_PER_WORLD == 0) {
                                    strings.worldMapTitle
                                } else strings.nextLevelButton,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF2B1C00),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF2B1C00),
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
                            .heightIn(min = 48.dp)
                            .testTag("replay_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SubtleOutline)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = CoralFlame, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.replayButton, color = CrispWhite)
                    }
                    OutlinedButton(
                        onClick = onAllLevels,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("all_levels_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SubtleOutline)
                    ) {
                        Icon(Icons.Filled.GridView, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.allLevelsButton, color = CrispWhite)
                    }
                }
            }
        }
    }
}
