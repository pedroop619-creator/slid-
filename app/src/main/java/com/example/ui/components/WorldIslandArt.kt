package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

internal data class WorldIslandStyle(
    @DrawableRes val art: Int,
    val night: Color,
    val surface: Color,
    val horizon: Color,
    val accent: Color
)

private val islandStyles = listOf(
    WorldIslandStyle(R.drawable.slide_gate_island, Color(0xFF111137), Color(0xFF29205B), Color(0xFFF2A380), Color(0xFFA591FF)),
    WorldIslandStyle(R.drawable.slide_world_02_crystal_oasis, Color(0xFF082031), Color(0xFF12454C), Color(0xFFE7AF72), Color(0xFF62E8DE)),
    WorldIslandStyle(R.drawable.slide_world_03_starlight_maze, Color(0xFF111034), Color(0xFF272168), Color(0xFF5669E6), Color(0xFFBFACFF)),
    WorldIslandStyle(R.drawable.slide_world_04_legend_citadel, Color(0xFF201828), Color(0xFF492238), Color(0xFFE97874), Color(0xFFFDA5B7)),
    WorldIslandStyle(R.drawable.slide_world_05_emerald_grove, Color(0xFF0D241E), Color(0xFF214736), Color(0xFFD39B55), Color(0xFFA8E5A1)),
    WorldIslandStyle(R.drawable.slide_world_06_ruby_caldera, Color(0xFF22131B), Color(0xFF421C29), Color(0xFFFA6D40), Color(0xFFFF9469)),
    WorldIslandStyle(R.drawable.slide_world_07_cloud_sanctum, Color(0xFF241D3D), Color(0xFF443F74), Color(0xFFD3B5F3), Color(0xFFE4CCFF)),
    WorldIslandStyle(R.drawable.slide_world_08_coral_abyss, Color(0xFF061A34), Color(0xFF0D3755), Color(0xFF34C7C9), Color(0xFFFFA8AF)),
    WorldIslandStyle(R.drawable.slide_world_09_chrono_nebula, Color(0xFF140E33), Color(0xFF35215E), Color(0xFFC875B4), Color(0xFFF2C184)),
    WorldIslandStyle(R.drawable.slide_world_10_cosmic_throne, Color(0xFF17102A), Color(0xFF3F275E), Color(0xFFEEC06C), Color(0xFFFFE2A3))
)

internal fun worldIslandStyle(worldId: Int): WorldIslandStyle =
    islandStyles.getOrElse(worldId - 1) { islandStyles.first() }

@Composable
internal fun WorldIslandArt(
    worldId: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val style = worldIslandStyle(worldId)
    Image(
        painter = painterResource(style.art),
        contentDescription = null,
        contentScale = contentScale,
        modifier = modifier.background(Brush.verticalGradient(listOf(style.night, style.surface)))
    )
}

@Composable
internal fun WorldPathBackdrop(worldId: Int, modifier: Modifier = Modifier) {
    val style = worldIslandStyle(worldId)
    Box(modifier.drawWithCache {
        val sky = Brush.verticalGradient(
            0f to style.night,
            0.48f to style.surface,
            1f to style.night
        )
        val horizon = Brush.radialGradient(
            colors = listOf(style.horizon.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(size.width * 0.88f, size.height * 0.39f),
            radius = size.width.coerceAtLeast(1f) * 0.89f
        )
        val rimLight = Brush.radialGradient(
            colors = listOf(style.accent.copy(alpha = 0.09f), Color.Transparent),
            center = Offset(size.width * 0.08f, size.height * 0.72f),
            radius = size.width.coerceAtLeast(1f) * 0.76f
        )
        onDrawBehind {
            drawRect(sky)
            drawRect(horizon)
            drawRect(rimLight)
        }
    })
}
