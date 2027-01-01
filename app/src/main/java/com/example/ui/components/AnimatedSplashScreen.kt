package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RadiantGoldLight
import com.example.ui.theme.SunsetTangerine
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated 3D Cartoon Splash Screen matching the locked reference board:
 * Deep #1E1B4B starry sky, golden bilingual logo with floating 3D blocks,
 * floating diorama island with glowing Stone Light Gate + waterfall, and golden progress bar (%).
 */
@Composable
fun AnimatedSplashScreen(
    language: AppLanguage,
    theme: BoardTheme = BoardThemes.RoyalGem,
    onFinished: () -> Unit
) {
    val strings = stringsFor(language)
    val loadingProgress = remember { Animatable(0f) }
    val islandFloat = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            islandFloat.animateTo(1f, animationSpec = tween(durationMillis = 1450, easing = FastOutSlowInEasing))
        }
        loadingProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
        )
        onFinished()
    }

    val pct = (loadingProgress.value * 100).toInt().coerceIn(0, 100)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF141138), NightIndigoBg, Color(0xFF2B2466))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("animated_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 390.dp)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Bilingual Glowing Golden Title + 3D Floating Gem
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "سلايد كويست",
                    style = MaterialTheme.typography.displaySmall,
                    color = RadiantGold,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x33FFD700),
                    border = BorderStroke(1.2.dp, RadiantGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "SLIDE QUEST",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            // 2. Sculpted 3D Floating Diorama Island with Glowing Stone Light Gate + Floating Blocks
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .testTag("splash_diorama_island"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val bob = sin(islandFloat.value * PI).toFloat() * -10.dp.toPx()

                    // Starry sparkles around island
                    val stars = listOf(
                        Offset(w * 0.14f, h * 0.16f),
                        Offset(w * 0.86f, h * 0.14f),
                        Offset(w * 0.10f, h * 0.56f),
                        Offset(w * 0.90f, h * 0.52f),
                        Offset(w * 0.25f, h * 0.08f)
                    )
                    stars.forEachIndexed { idx, pt ->
                        drawCircle(
                            color = if (idx % 2 == 0) RadiantGoldLight else ElectricCyan,
                            radius = (2.5f + (idx % 3)).dp.toPx(),
                            center = pt
                        )
                    }

                    // Floating 3D colorful puzzle blocks orbiting the Light Gate
                    fun drawMiniBlock(x: Float, y: Float, bw: Float, bh: Float, top: Color, lip: Color) {
                        drawRoundRect(
                            color = lip,
                            topLeft = Offset(x, y + 4.dp.toPx()),
                            size = Size(bw, bh),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        drawRoundRect(
                            color = top,
                            topLeft = Offset(x, y),
                            size = Size(bw, bh),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                    drawMiniBlock(w * 0.08f, h * 0.24f + bob * 0.6f, 34.dp.toPx(), 16.dp.toPx(), CoralFlame, Color(0xFF8F0B35))
                    drawMiniBlock(w * 0.78f, h * 0.22f - bob * 0.5f, 18.dp.toPx(), 34.dp.toPx(), SunsetTangerine, Color(0xFF994200))
                    drawMiniBlock(w * 0.80f, h * 0.60f + bob * 0.4f, 30.dp.toPx(), 15.dp.toPx(), ElectricCyan, Color(0xFF006B82))

                    // Tapered Floating Rock Island
                    val islandCy = h * 0.64f + bob
                    val rx = w * 0.36f
                    val ry = h * 0.13f
                    val rockPath = Path().apply {
                        moveTo(cx - rx * 0.92f, islandCy)
                        lineTo(cx + rx * 0.92f, islandCy)
                        lineTo(cx + rx * 0.45f, islandCy + ry * 1.6f)
                        lineTo(cx, islandCy + ry * 2.0f)
                        lineTo(cx - rx * 0.52f, islandCy + ry * 1.5f)
                        close()
                    }
                    drawPath(
                        path = rockPath,
                        brush = Brush.verticalGradient(listOf(Color(0xFFA87048), Color(0xFF54321F)))
                    )
                    // Lush Green Island Surface
                    drawOval(
                        brush = Brush.verticalGradient(listOf(Color(0xFF63F28B), Color(0xFF1CC266))),
                        topLeft = Offset(cx - rx, islandCy - ry),
                        size = Size(rx * 2f, ry * 1.7f)
                    )
                    // Shimmering Waterfall
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(ElectricCyan, ElectricCyan.copy(alpha = 0.2f))),
                        topLeft = Offset(cx - rx * 0.45f, islandCy + ry * 0.2f),
                        size = Size(18.dp.toPx(), h * 0.24f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )

                    // Glowing Stone Light Gate Arch at Center of Island
                    val gateW = w * 0.34f
                    val gateH = h * 0.40f
                    val gateTop = islandCy - gateH + ry * 0.35f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                RadiantGoldLight.copy(alpha = 0.65f),
                                ElectricCyan.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            center = Offset(cx, gateTop + gateH * 0.52f),
                            radius = gateW * 1.15f
                        ),
                        radius = gateW * 1.15f,
                        center = Offset(cx, gateTop + gateH * 0.52f)
                    )
                    drawRoundRect(
                        color = Color(0xFFB3BBD9),
                        topLeft = Offset(cx - gateW / 2f, gateTop),
                        size = Size(gateW, gateH),
                        cornerRadius = CornerRadius(gateW / 2f, gateW / 2f)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(CrispWhite, RadiantGoldLight, ElectricCyan)),
                        topLeft = Offset(cx - gateW * 0.34f, gateTop + 10.dp.toPx()),
                        size = Size(gateW * 0.68f, gateH - 12.dp.toPx()),
                        cornerRadius = CornerRadius(gateW * 0.34f, gateW * 0.34f)
                    )

                    // Mini Puzzle Tiles on the Island Deck
                    drawMiniBlock(cx - 24.dp.toPx(), islandCy - 8.dp.toPx(), 48.dp.toPx(), 16.dp.toPx(), RadiantGold, Color(0xFFA66E00))
                    drawMiniBlock(cx - 46.dp.toPx(), islandCy + 6.dp.toPx(), 32.dp.toPx(), 13.dp.toPx(), EmeraldMint, Color(0xFF007A3D))
                }
            }

            // 3. Glossy Golden-Cyan Loading Progress Bar + %
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.splashLoadingSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLavender
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.titleSmall,
                        color = RadiantGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF100E2E))
                        .border(1.5.dp, RadiantGold.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(loadingProgress.value.coerceAtLeast(0.05f))
                            .height(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(ElectricCyan, EmeraldMint, RadiantGold)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.splashBadgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
