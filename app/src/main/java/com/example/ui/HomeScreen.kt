package com.example.ui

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.LevelProgressEntity
import com.example.engine.DifficultyTier
import com.example.engine.PuzzleLevel
import com.example.engine.PuzzleWorld
import com.example.engine.SlidePuzzleLevels
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes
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
import com.example.ui.theme.SapphirePulse
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.SunsetTangerine
import com.example.viewmodel.LocalProgressState
import kotlinx.coroutines.launch

private fun worldAccentColor(worldId: Int): Color = when (worldId) {
    1 -> ElectricCyan
    2 -> EmeraldMint
    3 -> AmethystGlow
    4 -> SunsetTangerine
    5 -> SapphirePulse
    6 -> CoralFlame
    7 -> RadiantGold
    8 -> Color(0xFF4CE8D0)
    9 -> Color(0xFFFF66B2)
    else -> RadiantGoldLight
}

private fun difficultyBadgeColor(tier: DifficultyTier): Color = when (tier) {
    DifficultyTier.EASY -> EmeraldMint
    DifficultyTier.MEDIUM -> ElectricCyan
    DifficultyTier.HARD -> SunsetTangerine
    DifficultyTier.LEGENDARY -> CoralFlame
}

@Composable
fun HomeScreen(
    language: AppLanguage,
    localProgress: LocalProgressState,
    localMode: Boolean,
    selectedWorldId: Int,
    selectedTheme: BoardTheme,
    highestUnlockedLevel: Int,
    onSelectWorld: (Int) -> Unit,
    onOpenLevel: (Int) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenStore: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val strings = stringsFor(language)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val levelsMap = localProgress.levels
    val totalStars = levelsMap.values.sumOf { it.stars }
    val completedCount = levelsMap.size
    val selectedWorld = SlidePuzzleLevels.getWorld(selectedWorldId)
    val worldLevels = remember(selectedWorldId) { SlidePuzzleLevels.levelsInWorld(selectedWorldId) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_slide_hero_1798645584601)
    } else {
        null
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NightIndigoBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A1647), NightIndigoBg, Color(0xFF0A0B20))
                    )
                )
                .padding(innerPadding)
        ) {
            val gridColumns = if (maxWidth >= 560.dp) 6 else 3
            val levelRows = remember(worldLevels, gridColumns) { worldLevels.chunked(gridColumns) }
            val worldAccent = worldAccentColor(selectedWorld.id)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Sleek Top Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = RadiantGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OfflinePin,
                                    contentDescription = null,
                                    tint = EmeraldMint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = when {
                                        !localProgress.isLoaded -> if (language == AppLanguage.ARABIC) "جارٍ تحميل التقدّم" else "Loading progress"
                                        localMode -> if (language == AppLanguage.ARABIC) "الحفظ على هذا الهاتف" else "Saved on this phone"
                                        else -> if (language == AppLanguage.ARABIC) "متصل بالحفظ السحابي" else "Cloud connected"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedLavender
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = onOpenStore,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("open_store"),
                                shape = RoundedCornerShape(14.dp),
                                color = ElevatedCardSurface,
                                border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = if (language == AppLanguage.ARABIC) "المتجر" else "Store",
                                    color = RadiantGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                                )
                            }
                            Surface(
                                onClick = onOpenThemes,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("open_themes_button"),
                                shape = RoundedCornerShape(14.dp),
                                color = ElevatedCardSurface,
                                border = BorderStroke(1.2.dp, selectedTheme.exitAccent.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Palette,
                                        contentDescription = strings.themesButtonLabel,
                                        tint = selectedTheme.exitAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${strings.themesButtonLabel} ${BoardThemes.unlockedCount(totalStars)}/${BoardThemes.all.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CrispWhite,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                onClick = onToggleLanguage,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("language_toggle_button"),
                                shape = RoundedCornerShape(14.dp),
                                color = ElevatedCardSurface,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Language,
                                        contentDescription = strings.languageSwitchLabel,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.languageSwitchLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CrispWhite
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Hero Continue Banner Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = DeepSpaceSurface,
                        border = BorderStroke(1.5.dp, RadiantGold.copy(alpha = 0.45f)),
                        tonalElevation = 6.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_slide_hero_1798645584601,
                                contentDescription = strings.heroBannerDescription,
                                placeholder = previewPainter,
                                error = previewPainter,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                NightIndigoBg.copy(alpha = 0.25f),
                                                NightIndigoBg.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Stats Row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatChip(
                                        icon = Icons.Filled.Star,
                                        iconTint = RadiantGold,
                                        value = "$totalStars / ${SlidePuzzleLevels.MAX_TOTAL_STARS}"
                                    )
                                    StatChip(
                                        icon = Icons.Filled.EmojiEvents,
                                        iconTint = ElectricCyan,
                                        value = "$completedCount / ${SlidePuzzleLevels.TOTAL_LEVELS}"
                                    )
                                }

                                // Continue Play CTA
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.appTagline,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CrispWhite,
                                            maxLines = 2
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Button(
                                        onClick = { onOpenLevel(highestUnlockedLevel) },
                                        modifier = Modifier
                                            .height(50.dp)
                                            .testTag("continue_play_button"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = RadiantGold,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 18.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${strings.continuePlaying} ${highestUnlockedLevel}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. World Selector Tabs
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = strings.worldsHeader,
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SlidePuzzleLevels.worlds.forEach { world ->
                                val worldStars = (world.startLevel..world.endLevel).sumOf { lvl ->
                                    levelsMap[lvl]?.stars ?: 0
                                }
                                WorldTabPill(
                                    world = world,
                                    language = language,
                                    selected = world.id == selectedWorldId,
                                    earnedStars = worldStars,
                                    onClick = { onSelectWorld(world.id) }
                                )
                            }
                        }

                        // World Subtitle Banner
                        val accent = worldAccentColor(selectedWorld.id)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = ElevatedCardSurface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == AppLanguage.ARABIC) {
                                            selectedWorld.nameAr
                                        } else {
                                            selectedWorld.nameEn
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accent
                                    )
                                    Text(
                                        text = if (language == AppLanguage.ARABIC) {
                                            selectedWorld.subtitleAr
                                        } else {
                                            selectedWorld.subtitleEn
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedLavender
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accent.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "${selectedWorld.startLevel}-${selectedWorld.endLevel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Adaptive Virtualized 3D Level Grid (30 levels per world)
                items(
                    items = levelRows,
                    key = { row -> "world_${selectedWorld.id}_row_${row.first().number}" }
                ) { rowLevels ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowLevels.forEach { level ->
                            val record = levelsMap[level.number]
                            val isUnlocked = level.number <= highestUnlockedLevel || record != null
                            val isCurrent = level.number == highestUnlockedLevel
                            LevelTileCard(
                                level = level,
                                progress = record,
                                isUnlocked = isUnlocked,
                                isCurrent = isCurrent,
                                worldAccent = worldAccent,
                                difficultyLabel = strings.difficultyLabel(level.difficulty),
                                bestLabel = strings.bestLabel,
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

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NightIndigoBg.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, iconTint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = CrispWhite
            )
        }
    }
}

@Composable
private fun WorldTabPill(
    world: PuzzleWorld,
    language: AppLanguage,
    selected: Boolean,
    earnedStars: Int,
    onClick: () -> Unit
) {
    val accent = worldAccentColor(world.id)
    val bgColor = if (selected) accent.copy(alpha = 0.22f) else ElevatedCardSurface
    val borderColor = if (selected) accent else SubtleOutline

    Surface(
        onClick = onClick,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("world_tab_${world.id}"),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = if (language == AppLanguage.ARABIC) world.nameAr else world.nameEn,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) CrispWhite else MutedLavender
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
private fun LevelTileCard(
    level: PuzzleLevel,
    progress: LevelProgressEntity?,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    worldAccent: Color,
    difficultyLabel: String,
    bestLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stars = progress?.stars ?: 0
    val diffColor = difficultyBadgeColor(level.difficulty)
    val tileShape = RoundedCornerShape(20.dp)
    val lipColor = when {
        isCurrent -> RadiantGoldDark
        isUnlocked -> worldAccent.copy(alpha = 0.45f)
        else -> Color(0xFF10122A)
    }
    val topBrush = when {
        isCurrent -> Brush.verticalGradient(listOf(Color(0xFF3E310B), Color(0xFF282008)))
        isUnlocked -> Brush.verticalGradient(listOf(ElevatedCardSurface, DeepSpaceSurface))
        else -> Brush.verticalGradient(listOf(Color(0xFF181A38), Color(0xFF12142D)))
    }
    val borderColor = when {
        isCurrent -> RadiantGold
        stars > 0 -> worldAccent.copy(alpha = 0.65f)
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
            .padding(vertical = 9.dp, horizontal = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Top micro-badges: Difficulty tier + Timed icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = diffColor.copy(alpha = if (isUnlocked) 0.18f else 0.10f)
                ) {
                    Text(
                        text = difficultyLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) diffColor else diffColor.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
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
                }
            )

            // 3 Stars Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..3) {
                    Icon(
                        imageVector = if (i <= stars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = if (i <= stars) RadiantGold else MutedLavender.copy(alpha = 0.3f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            if (progress != null && progress.bestMoves > 0) {
                Text(
                    text = "$bestLabel ${progress.bestMoves}",
                    style = MaterialTheme.typography.labelSmall,
                    color = worldAccent,
                    maxLines = 1
                )
            } else if (isCurrent) {
                Text(
                    text = "▶",
                    style = MaterialTheme.typography.labelMedium,
                    color = RadiantGold
                )
            }
        }
    }
}
