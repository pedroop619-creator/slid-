package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.LevelProgressEntity
import com.example.engine.DifficultyTier
import com.example.engine.PuzzleLevel
import com.example.engine.PuzzleWorld
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.AdMobUnitIds
import com.example.monetization.ShopCatalog
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.CartoonWorldBackdrop
import com.example.ui.components.FloatingWorldDioramaCard
import com.example.ui.components.Icon3DCoin
import com.example.ui.components.cartoonPaletteForWorld
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.GameStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepSpaceSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RadiantGoldDark
import com.example.ui.theme.RadiantGoldLight
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.SunsetTangerine
import com.example.viewmodel.LocalProgressState
import kotlinx.coroutines.launch
import java.util.Locale

private fun difficultyBadgeColor(tier: DifficultyTier): Color = when (tier) {
    DifficultyTier.EASY -> EmeraldMint
    DifficultyTier.MEDIUM -> ElectricCyan
    DifficultyTier.HARD -> SunsetTangerine
    DifficultyTier.LEGENDARY -> CoralFlame
}

/**
 * Dedicated Worlds & 300 Levels screen — shown ONLY after pressing Play on HomeScreen!
 * Features per-world dynamic 3D cartoon backgrounds, 10-Level Milestone Chest tracker,
 * and a non-intrusive bottom AdMob Banner (hidden forever once ads are removed).
 */
@Composable
fun WorldsScreen(
    language: AppLanguage,
    localProgress: LocalProgressState,
    selectedWorldId: Int,
    highestUnlockedLevel: Int,
    milestoneTarget: Int,
    milestoneReady: Boolean,
    topHudClearance: Dp = 70.dp,
    onBack: () -> Unit,
    onSelectWorld: (Int) -> Unit,
    onOpenLevel: (Int) -> Unit,
    onOpenRemoveAds: () -> Unit,
    onOpenMilestoneChest: () -> Unit
) {
    BackHandler { onBack() }

    val strings = stringsFor(language)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val levelsMap = localProgress.levels
    val completedCount = levelsMap.size
    val selectedWorld = SlidePuzzleLevels.getWorld(selectedWorldId)
    val worldLevels = remember(selectedWorldId) { SlidePuzzleLevels.levelsInWorld(selectedWorldId) }
    val worldPalette = cartoonPaletteForWorld(selectedWorld.id)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NightIndigoBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!localProgress.settings.adsRemoved) {
                AdMobWorldsBanner(
                    strings = strings,
                    onRemoveAdsClick = onOpenRemoveAds
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Dynamic Per-World 3D Cartoon Backdrop!
            CartoonWorldBackdrop(
                worldId = selectedWorld.id,
                scrimAlpha = 0.18f,
                modifier = Modifier.fillMaxSize()
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val gridColumns = if (maxWidth >= 560.dp) 6 else 3
                val levelRows = remember(worldLevels, gridColumns) { worldLevels.chunked(gridColumns) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = topHudClearance + 6.dp,
                        bottom = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Compact Progress Summary + Quick-Continue CTA (Hearts & Coins stay anchored above!)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.ARABIC) selectedWorld.nameAr else selectedWorld.nameEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrispWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${strings.worldsHeader} • $completedCount/${SlidePuzzleLevels.TOTAL_LEVELS}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button3D(
                                topColor = Color(0xFFFFE578),
                                bottomColor = Color(0xFFFFAD1A),
                                lipColor = Color(0xFF995A00),
                                borderColor = Color(0xFFFFF5C2),
                                onClick = { onOpenLevel(highestUnlockedLevel) },
                                cornerRadius = 15.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.testTag("worlds_continue_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFF2B1C00), modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "#$highestUnlockedLevel",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF2B1C00),
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    // 2. 10-Level Milestone Treasure Chest Progress Bar
                    item {
                        MilestoneChestProgressCard(
                            strings = strings,
                            completedCount = completedCount,
                            milestoneTarget = milestoneTarget,
                            ready = milestoneReady,
                            onClick = onOpenMilestoneChest
                        )
                    }

                    // 3. 10-World Cartoon Selector Ribbon + World Banner
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                SlidePuzzleLevels.worlds.forEach { world ->
                                    val worldStars = (world.startLevel..world.endLevel).sumOf { lvl ->
                                        levelsMap[lvl]?.stars ?: 0
                                    }
                                    WorldCartoonTabPill(
                                        world = world,
                                        language = language,
                                        selected = world.id == selectedWorldId,
                                        earnedStars = worldStars,
                                        onClick = { onSelectWorld(world.id) }
                                    )
                                }
                            }

                            // Interactive Floating Multi-Island Diorama + Glowing Light Gate Portal
                            val nextInWorld = highestUnlockedLevel.coerceIn(selectedWorld.startLevel, selectedWorld.endLevel)
                            FloatingWorldDioramaCard(
                                world = selectedWorld,
                                language = language,
                                nextPlayableLevelInWorld = nextInWorld,
                                onEnterPortalLevel = onOpenLevel
                            )
                        }
                    }

                    // 4. 30-Level 3D Cartoon Grid (with 5/10/15 coin reward tags)
                    items(
                        items = levelRows,
                        key = { row -> "world_${selectedWorld.id}_row_${row.first().number}" }
                    ) { rowLevels ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowLevels.forEach { level ->
                                val record = levelsMap[level.number]
                                val isUnlocked = level.number <= highestUnlockedLevel || record != null
                                val isCurrent = level.number == highestUnlockedLevel
                                WorldLevelTile3D(
                                    level = level,
                                    progress = record,
                                    isUnlocked = isUnlocked,
                                    isCurrent = isCurrent,
                                    worldAccent = worldPalette.accentGlow,
                                    difficultyLabel = strings.difficultyLabel(level.difficulty),
                                    onClick = {
                                        if (isUnlocked) {
                                            onOpenLevel(level.number)
                                        } else {
                                            scope.launch {
                                                snackbarHostState.showSnackbar(strings.lockedLevelMessage)
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(gridColumns - rowLevels.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun MilestoneChestProgressCard(
    strings: GameStrings,
    completedCount: Int,
    milestoneTarget: Int,
    ready: Boolean,
    onClick: () -> Unit
) {
    val prevMilestone = (milestoneTarget - ShopCatalog.MILESTONE_INTERVAL_LEVELS).coerceAtLeast(0)
    val inStep = (completedCount - prevMilestone).coerceIn(0, ShopCatalog.MILESTONE_INTERVAL_LEVELS)
    val progress = (inStep.toFloat() / ShopCatalog.MILESTONE_INTERVAL_LEVELS.toFloat()).coerceIn(0f, 1f)

    Card3D(
        topColor = if (ready) Color(0xFF6B480C) else Color(0xFF28225A),
        bottomColor = if (ready) Color(0xFF3D2705) else Color(0xFF17143B),
        lipColor = Color(0xFF0B0920),
        borderColor = if (ready) RadiantGold else ElectricCyan.copy(alpha = 0.55f),
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        onClick = if (ready) onClick else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("milestone_chest_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (ready) RadiantGold.copy(alpha = 0.25f) else ElectricCyan.copy(alpha = 0.16f))
                    .border(1.2.dp, if (ready) RadiantGold else ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = if (ready) RadiantGold else ElectricCyan,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = if (ready) {
                        strings.milestoneReadyTapLabel
                    } else {
                        String.format(Locale.getDefault(), strings.milestoneProgressFormat, completedCount.coerceAtMost(milestoneTarget), milestoneTarget)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (ready) RadiantGold else CrispWhite,
                    fontWeight = FontWeight.ExtraBold
                )
                LinearProgressIndicator(
                    progress = { if (ready) 1f else progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (ready) EmeraldMint else RadiantGold,
                    trackColor = Color(0xFF100E2B)
                )
            }
        }
    }
}

@Composable
private fun WorldCartoonTabPill(
    world: PuzzleWorld,
    language: AppLanguage,
    selected: Boolean,
    earnedStars: Int,
    onClick: () -> Unit
) {
    val palette = cartoonPaletteForWorld(world.id)
    Card3D(
        topColor = if (selected) palette.skyTop else Color(0xFF282359),
        bottomColor = if (selected) palette.skyMid else Color(0xFF19163D),
        lipColor = Color(0xFF0B0920),
        borderColor = if (selected) palette.accentGlow else SubtleOutline,
        cornerRadius = 16.dp,
        lipHeight = if (selected) 5.dp else 3.dp,
        borderWidth = if (selected) 2.dp else 1.dp,
        onClick = onClick,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("world_tab_${world.id}")
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(palette.accentGlow)
            )
            Text(
                text = if (language == AppLanguage.ARABIC) world.nameAr else world.nameEn,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) CrispWhite else MutedLavender,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "★$earnedStars",
                style = MaterialTheme.typography.labelMedium,
                color = RadiantGold
            )
        }
    }
}

@Composable
private fun WorldLevelTile3D(
    level: PuzzleLevel,
    progress: LevelProgressEntity?,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    worldAccent: Color,
    difficultyLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stars = progress?.stars ?: 0
    val diffColor = difficultyBadgeColor(level.difficulty)
    val rewardCoins = ShopCatalog.computeBaseLevelCoins(level.difficulty, isFirstSolve = progress == null)
    val tileShape = RoundedCornerShape(20.dp)
    val lipColor = when {
        isCurrent -> RadiantGoldDark
        isUnlocked -> worldAccent.copy(alpha = 0.50f)
        else -> Color(0xFF0E1026)
    }
    val topBrush = when {
        isCurrent -> Brush.verticalGradient(listOf(Color(0xFF4D3B0A), Color(0xFF2B2006)))
        isUnlocked -> Brush.verticalGradient(listOf(Color(0xFF2E2966), Color(0xFF1A1642)))
        else -> Brush.verticalGradient(listOf(Color(0xFF181A38), Color(0xFF11132B)))
    }
    val borderColor = when {
        isCurrent -> RadiantGold
        stars > 0 -> worldAccent.copy(alpha = 0.78f)
        isUnlocked -> SubtleOutline
        else -> Color(0xFF222548)
    }

    Box(
        modifier = modifier
            .heightIn(min = 122.dp)
            .clip(tileShape)
            .background(lipColor)
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(topBrush)
            .border(width = if (isCurrent) 2.dp else 1.2.dp, color = borderColor, shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("level_tile_${level.number}")
            .padding(vertical = 8.dp, horizontal = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = diffColor.copy(alpha = if (isUnlocked) 0.22f else 0.10f)
                ) {
                    Text(
                        text = difficultyLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) diffColor else diffColor.copy(alpha = 0.45f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }

                if (level.isTimed) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = if (isUnlocked) CoralFlame else CoralFlame.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp)
                    )
                } else if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MutedLavender.copy(alpha = 0.5f),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Text(
                text = level.number.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = when {
                    isCurrent -> RadiantGoldLight
                    isUnlocked -> CrispWhite
                    else -> MutedLavender.copy(alpha = 0.45f)
                },
                fontWeight = FontWeight.ExtraBold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..3) {
                    Icon(
                        imageVector = if (i <= stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = if (i <= stars) RadiantGold else MutedLavender.copy(alpha = 0.3f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Coin reward preview (+5 / +10 / +15)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon3DCoin(modifier = Modifier.size(13.dp))
                Text(
                    text = "+$rewardCoins",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) RadiantGold else MutedLavender.copy(alpha = 0.45f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Non-intrusive AdMob Banner placement pinned at bottom of WorldsScreen only (never over gameplay).
 * Disappears permanently once adsRemoved == true.
 */
@Composable
private fun AdMobWorldsBanner(
    strings: GameStrings,
    onRemoveAdsClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("admob_worlds_banner"),
        color = Color(0xF0100E2B),
        border = BorderStroke(1.dp, SubtleOutline.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RadiantGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "AD",
                        style = MaterialTheme.typography.labelSmall,
                        color = RadiantGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Column {
                    Text(
                        text = strings.bannerAdLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AdMobUnitIds.BANNER_WORLDS.takeLast(14),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedLavender.copy(alpha = 0.65f),
                        maxLines = 1
                    )
                }
            }

            Surface(
                onClick = onRemoveAdsClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("banner_remove_ads_button"),
                shape = RoundedCornerShape(12.dp),
                color = EmeraldMint.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, EmeraldMint)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.bannerRemoveAdsChip,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldMint,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
