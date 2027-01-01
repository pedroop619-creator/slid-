package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PlayerSettingsEntity
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.ShopCatalog
import com.example.ui.components.AudioQuickControls
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.CartoonWorldBackdrop
import com.example.ui.components.Icon3DPaletteCubes
import com.example.ui.components.Icon3DShopVault
import com.example.ui.components.formatPiggyCounter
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
import com.example.ui.theme.SunsetTangerine
import com.example.viewmodel.LocalProgressState
import java.util.Locale

/**
 * Clean 3D Cartoon Main Lobby Screen.
 * Hides all Worlds and Levels until the player taps the giant 3D "Play Now" button!
 */
@Composable
fun HomeScreen(
    language: AppLanguage,
    localProgress: LocalProgressState,
    selectedWorldId: Int,
    selectedTheme: BoardTheme,
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    highestUnlockedLevel: Int,
    freeWheelSpinReady: Boolean,
    starterOfferAvailable: Boolean,
    topHudClearance: Dp = 70.dp,
    onPlayClick: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenDailyWheel: () -> Unit,
    onOpenPiggyBank: () -> Unit,
    onOpenStarterOffer: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val strings = stringsFor(language)
    val levelsMap = localProgress.levels
    val totalStars = levelsMap.values.sumOf { it.stars }
    val completedCount = levelsMap.size
    val purchasedThemes = localProgress.settings.purchasedThemesSet()
    val unlockedThemesCount = BoardThemes.all.count {
        ShopCatalog.isThemeUnlocked(it, totalStars, purchasedThemes)
    }
    val piggyCoins = localProgress.settings.piggyBankCoins.coerceIn(0, PlayerSettingsEntity.PIGGY_BANK_CAPACITY)
    val piggyFull = piggyCoins >= PlayerSettingsEntity.PIGGY_BANK_CAPACITY

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cartoon_lobby_3d_1798820484407)
    } else {
        null
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NightIndigoBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Vivid 3D Cartoon World Backdrop
            CartoonWorldBackdrop(
                worldId = selectedWorldId,
                scrimAlpha = 0.14f,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 18.dp, end = 18.dp, top = topHudClearance + 4.dp, bottom = 12.dp)
                    .widthIn(max = 620.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Compact Utility Row: Offline Local Save Badge + Audio & Language Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xAA16143D),
                        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.48f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OfflinePin,
                                contentDescription = null,
                                tint = EmeraldMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = strings.savedLocallyLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrispWhite.copy(alpha = 0.90f),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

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
                        Card3D(
                            topColor = Color(0xFF2B357A),
                            bottomColor = Color(0xFF1A2052),
                            lipColor = Color(0xFF0E1233),
                            borderColor = ElectricCyan.copy(alpha = 0.72f),
                            cornerRadius = 13.dp,
                            lipHeight = 3.dp,
                            onClick = onToggleLanguage,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("language_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = strings.languageSwitchLabel,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = strings.languageSwitchLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrispWhite,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // 3. Retention & Rewards 3D Quick Ribbon: Daily Wheel + Piggy Bank + $0.99 Starter Deal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Daily 3D Lucky Wheel Button
                    Card3D(
                        topColor = Color(0xFF5C289E),
                        bottomColor = Color(0xFF341669),
                        lipColor = Color(0xFF1A093B),
                        borderColor = if (freeWheelSpinReady) EmeraldMint else ElectricCyan.copy(alpha = 0.65f),
                        cornerRadius = 18.dp,
                        lipHeight = 4.dp,
                        onClick = onOpenDailyWheel,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 60.dp)
                            .testTag("open_daily_wheel_button")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(Icons.Filled.Casino, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(24.dp))
                                Column {
                                    Text(
                                        text = strings.dailyWheelTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CrispWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (freeWheelSpinReady) strings.dailyWheelFreeSpinButton else strings.shopWatchAdButton,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (freeWheelSpinReady) EmeraldMint else ElectricCyan,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (freeWheelSpinReady) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldMint)
                                )
                            }
                        }
                    }

                    // 3D Golden Piggy Bank Button
                    Card3D(
                        topColor = if (piggyFull) Color(0xFF7D5308) else Color(0xFF3E2D6B),
                        bottomColor = if (piggyFull) Color(0xFF4D3104) else Color(0xFF231A45),
                        lipColor = Color(0xFF170F2E),
                        borderColor = if (piggyFull) RadiantGold else RadiantGold.copy(alpha = 0.55f),
                        cornerRadius = 18.dp,
                        lipHeight = 4.dp,
                        onClick = onOpenPiggyBank,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 60.dp)
                            .testTag("open_piggy_bank_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(Icons.Filled.Savings, contentDescription = null, tint = Color(0xFFFF85B3), modifier = Modifier.size(24.dp))
                            Column {
                                Text(
                                    text = strings.piggyBankTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrispWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatPiggyCounter(piggyCoins),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (piggyFull) EmeraldMint else RadiantGold,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // One-Time $0.99 Starter Flash Offer (appears after Level 5)
                    if (starterOfferAvailable) {
                        Card3D(
                            topColor = Color(0xFFD92B6B),
                            bottomColor = Color(0xFF8C1443),
                            lipColor = Color(0xFF4D0824),
                            borderColor = RadiantGold,
                            cornerRadius = 18.dp,
                            lipHeight = 4.dp,
                            onClick = onOpenStarterOffer,
                            modifier = Modifier
                                .heightIn(min = 60.dp)
                                .testTag("open_starter_offer_button")
                        ) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(20.dp))
                                Text(
                                    text = strings.starterOfferButtonLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // 4. Centerpiece 3D Cartoon Island Hero Showcase (NO levels or worlds shown here!)
                Card3D(
                    topColor = Color(0xFF2D276E),
                    bottomColor = Color(0xFF171442),
                    lipColor = Color(0xFF0A0824),
                    borderColor = RadiantGold.copy(alpha = 0.85f),
                    cornerRadius = 28.dp,
                    lipHeight = 7.dp,
                    borderWidth = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_cartoon_lobby_3d_1798820484407,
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
                                            0f to Color.Transparent,
                                            0.55f to Color.Transparent,
                                            1f to Color(0xE8131036)
                                        )
                                    )
                            )

                            // Top Floating Stats Pills
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LobbyStatBadge(
                                    icon = Icons.Filled.Star,
                                    tint = RadiantGold,
                                    text = "$totalStars / ${SlidePuzzleLevels.MAX_TOTAL_STARS}"
                                )
                                LobbyStatBadge(
                                    icon = Icons.Filled.EmojiEvents,
                                    tint = ElectricCyan,
                                    text = "$completedCount / ${SlidePuzzleLevels.TOTAL_LEVELS}"
                                )
                            }

                            // Bottom Tagline over gradient
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = strings.worldsHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = strings.appTagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrispWhite.copy(alpha = 0.92f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // 5. Giant Tactile 3D "PLAY NOW" Primary CTA (#00E676 — Opens Worlds & Levels Screen!)
                Button3D(
                    topColor = Color(0xFF54FF9E),
                    bottomColor = EmeraldMint,
                    lipColor = Color(0xFF008542),
                    borderColor = Color(0xFFB8FFDA),
                    onClick = onPlayClick,
                    cornerRadius = 24.dp,
                    lipHeight = 7.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .testTag("home_play_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF05331E).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF032616),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = strings.playNowButton,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color(0xFF032616),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${strings.continuePlaying} $highestUnlockedLevel",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF053620),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 6. Dual Secondary 3D Action Buttons: 3D Shop + 3D Themes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button3D(
                        topColor = Color(0xFFFFE578),
                        bottomColor = Color(0xFFFFA817),
                        lipColor = Color(0xFF9E5A00),
                        borderColor = Color(0xFFFFF6CC),
                        onClick = onOpenShop,
                        cornerRadius = 20.dp,
                        lipHeight = 5.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("open_shop_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon3DShopVault(modifier = Modifier.size(26.dp))
                            Text(
                                text = strings.shopButtonLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF2B1C00),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Button3D(
                        topColor = Color(0xFF42E4FF),
                        bottomColor = Color(0xFF0E8AC4),
                        lipColor = Color(0xFF064C73),
                        borderColor = Color(0xFFB3F5FF),
                        onClick = onOpenThemes,
                        cornerRadius = 20.dp,
                        lipHeight = 5.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("open_themes_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon3DPaletteCubes(modifier = Modifier.size(26.dp))
                            Text(
                                text = "${strings.themesButtonLabel} $unlockedThemesCount/${BoardThemes.all.size}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF032336),
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (localProgress.settings.adsRemoved) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldMint.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = strings.shopAdsRemovedBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldMint,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun LobbyStatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    text: String
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Color(0xCC110E30),
        border = BorderStroke(1.2.dp, tint.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = CrispWhite,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
