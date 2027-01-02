package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.WorldMapBanner
import com.example.ui.components.Card3D
import com.example.ui.components.CartoonWorldBackdrop
import com.example.ui.components.WorldIslandArt
import com.example.ui.components.worldIslandStyle
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg

@Composable
fun WorldIslandsScreen(
    language: AppLanguage,
    completedLevels: Set<Int>,
    state: LazyGridState,
    showBanner: Boolean,
    onBack: () -> Unit,
    onOpenWorld: (Int) -> Unit,
    artModifier: @Composable (Int) -> Modifier
) {
    BackHandler(onBack = onBack)
    val strings = stringsFor(language)
    val unlocked = SlidePuzzleLevels.unlockedWorlds(completedLevels).map { it.id }.toSet()
    Scaffold(
        containerColor = NightIndigoBg,
        bottomBar = { if (showBanner) WorldMapBanner() },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().testTag("world_islands_screen")) {
            CartoonWorldBackdrop(1, Modifier.fillMaxSize(), scrimAlpha = 0.28f)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 154.dp),
                state = state,
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 82.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(SlidePuzzleLevels.worlds, key = { it.id }) { world ->
                    val open = world.id in unlocked
                    val style = worldIslandStyle(world.id)
                    val completed = (world.startLevel..world.endLevel).count { it in completedLevels }
                    val name = if (language == AppLanguage.ARABIC) world.nameAr else world.nameEn
                    Card3D(
                        topColor = style.surface,
                        bottomColor = style.night,
                        lipColor = Color(0xFF100D2E),
                        borderColor = if (open) EmeraldMint.copy(alpha = 0.76f) else style.accent.copy(alpha = 0.32f),
                        cornerRadius = 22.dp,
                        onClick = { onOpenWorld(world.id) },
                        enabled = open,
                        modifier = Modifier.fillMaxWidth().testTag("world_island_${world.id}")
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            Box(Modifier.fillMaxWidth().height(122.dp)) {
                                WorldIslandArt(world.id, Modifier.fillMaxSize().then(artModifier(world.id)))
                                if (!open) {
                                    Box(Modifier.fillMaxSize().background(style.night.copy(alpha = 0.32f)))
                                    Surface(
                                        shape = CircleShape,
                                        color = style.night.copy(alpha = 0.90f),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(9.dp).size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = null,
                                                tint = CrispWhite,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 70.dp).padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = name,
                                    color = CrispWhite,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (open) "\u2066$completed / ${world.endLevel - world.startLevel + 1}\u2069"
                                            else strings.lockedWorldLabel,
                                        color = if (open) EmeraldMint else MutedLavender,
                                        style = MaterialTheme.typography.labelMedium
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
