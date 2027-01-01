package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.monetization.AdMobUnitIds
import com.example.monetization.AdRewardType
import com.example.monetization.HeartsRegenStatus
import com.example.monetization.InterstitialAdUiState
import com.example.monetization.InterstitialReason
import com.example.monetization.RewardedAdUiState
import com.example.ui.i18n.GameStrings
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepSpaceSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.SunsetTangerine
import java.util.Locale

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.local.PlayerSettingsEntity
import com.example.viewmodel.AppScreen
import kotlin.math.roundToInt

fun formatCountdownMMSS(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

/**
 * Unified, clamped, BiDi-safe Piggy Bank counter ("current/400") for both Arabic RTL & English LTR.
 */
fun formatPiggyCounter(current: Int, capacity: Int = PlayerSettingsEntity.PIGGY_BANK_CAPACITY): String {
    val safeCap = capacity.coerceAtLeast(1)
    val clamped = current.coerceIn(0, safeCap)
    return "\u2066$clamped/$safeCap\u2069"
}

/**
 * BiDi-safe USD price badge so "$0.99" never flips in Arabic RTL layouts.
 */
fun formatUsdPrice(priceUsd: String): String = "\u2066$priceUsd\u2069"

/**
 * Persistent anchored top HUD shared across Home Lobby, World 1 Map, and 6x6 Board.
 * Keeps Hearts & Coins physically anchored with zero flicker or overlap during Slide & Morph transitions.
 */
@Composable
fun SharedAnchoredTopHud(
    screen: AppScreen,
    strings: GameStrings,
    heartsStatus: HeartsRegenStatus,
    coins: Int,
    isCoinsReady: Boolean,
    winStreak: Int,
    onNavigateBack: () -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color(0xF0141238),
                    0.78f to Color(0xCC141238),
                    1f to Color.Transparent
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Contextual Start Slot (smoothly crossfades while Hearts & Coins stay anchored!)
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                },
                modifier = Modifier.weight(1f),
                label = "anchored_hud_start_slot"
            ) { active ->
                when (active) {
                    AppScreen.Home -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (winStreak >= 2) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SunsetTangerine.copy(alpha = 0.24f),
                                    border = BorderStroke(1.dp, SunsetTangerine)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = SunsetTangerine,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "×$winStreak",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RadiantGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AppScreen.Worlds, is AppScreen.WorldPath -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier.testTag("worlds_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = strings.backContentDescription,
                                    tint = CrispWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = if (active is AppScreen.WorldPath) strings.worldPathTitle else strings.worldMapTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = RadiantGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    is AppScreen.Game -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier.testTag("game_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = strings.backContentDescription,
                                    tint = CrispWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = "${strings.levelLabel} ${active.levelNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                color = RadiantGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Anchored Single-Source-of-Truth Coins & Hearts Pills (NEVER slide away!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CoinsStatusPill(
                    coins = coins,
                    isReady = isCoinsReady,
                    onClick = onOpenShop
                )
                HeartsStatusPill(
                    strings = strings,
                    heartsStatus = heartsStatus,
                    onClick = onOpenShop
                )
            }
        }
    }
}

/**
 * 3D sculpted Hearts HUD badge with the hearts row on top
 * and a clear live regeneration or ∞ unlimited countdown timer DIRECTLY UNDERNEATH the hearts.
 */
@Composable
fun HeartsStatusPill(
    strings: GameStrings,
    heartsStatus: HeartsRegenStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlimited = heartsStatus.isUnlimited
    val isLow = !isUnlimited && heartsStatus.hearts <= 1
    val accent = when {
        isUnlimited -> RadiantGold
        isLow -> CoralFlame
        else -> Color(0xFFFF4D7D)
    }

    val timerText = when {
        isUnlimited -> {
            val rem = heartsStatus.unlimitedRemainingSeconds ?: 0
            String.format(Locale.getDefault(), strings.heartsUnlimitedShortFormat, formatCountdownMMSS(rem))
        }
        heartsStatus.secondsToNextHeart != null -> {
            String.format(
                Locale.getDefault(),
                strings.heartsRegenUnderFormat,
                formatCountdownMMSS(heartsStatus.secondsToNextHeart)
            )
        }
        else -> strings.heartsFullShortTimer
    }

    Card3D(
        topColor = if (isUnlimited) Color(0xFF473612) else Color(0xFF2B2459),
        bottomColor = if (isUnlimited) Color(0xFF261B07) else Color(0xFF19153C),
        lipColor = if (isUnlimited) Color(0xFF140D02) else Color(0xFF0E0B24),
        borderColor = accent.copy(alpha = if (isLow || isUnlimited) 0.95f else 0.65f),
        cornerRadius = 15.dp,
        lipHeight = 4.dp,
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag("hearts_status_pill")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Top Row: Sculpted 3D Ruby Hearts + Count (or Golden ∞ badge)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (i in 1..heartsStatus.maxHearts) {
                    Icon3DHeart(
                        filled = isUnlimited || i <= heartsStatus.hearts,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = if (isUnlimited) "∞" else "${heartsStatus.hearts}/${heartsStatus.maxHearts}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isUnlimited) RadiantGold else CrispWhite,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Bottom Row (Directly underneath the hearts): Live Renewal / ∞ Countdown Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            isUnlimited -> RadiantGold.copy(alpha = 0.24f)
                            heartsStatus.isFull -> EmeraldMint.copy(alpha = 0.16f)
                            else -> accent.copy(alpha = 0.22f)
                        }
                    )
                    .border(
                        width = 0.8.dp,
                        color = when {
                            isUnlimited -> RadiantGold.copy(alpha = 0.85f)
                            heartsStatus.isFull -> EmeraldMint.copy(alpha = 0.5f)
                            else -> accent.copy(alpha = 0.65f)
                        },
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 1.dp)
                    .testTag("hearts_regen_timer_under")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (isUnlimited) Icons.Filled.AllInclusive else Icons.Filled.Timer,
                        contentDescription = null,
                        tint = when {
                            isUnlimited -> RadiantGold
                            heartsStatus.isFull -> EmeraldMint
                            else -> accent
                        },
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = timerText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                        color = when {
                            isUnlimited -> RadiantGold
                            heartsStatus.isFull -> EmeraldMint
                            else -> CrispWhite
                        },
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun CoinsStatusPill(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isReady: Boolean = true
) {
    val animatedCoins = remember { Animatable(coins.toFloat()) }
    var hasInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(coins, isReady) {
        if (!isReady) return@LaunchedEffect
        if (!hasInitialized) {
            animatedCoins.snapTo(coins.toFloat())
            hasInitialized = true
        } else if (animatedCoins.value.roundToInt() != coins) {
            animatedCoins.animateTo(
                targetValue = coins.toFloat(),
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
            )
        }
    }

    val displayedValue = if (hasInitialized) animatedCoins.value.roundToInt() else coins

    Card3D(
        topColor = Color(0xFF33294F),
        bottomColor = Color(0xFF1D1838),
        lipColor = Color(0xFF100C22),
        borderColor = RadiantGold.copy(alpha = 0.78f),
        cornerRadius = 15.dp,
        lipHeight = 4.dp,
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag("coins_status_pill")
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 9.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon3DCoin(modifier = Modifier.size(20.dp))
            Text(
                text = displayedValue.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = RadiantGold,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun AudioQuickControls(
    strings: GameStrings,
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onToggleMusic,
            modifier = Modifier.testTag("music_toggle_button")
        ) {
            Icon(
                imageVector = if (musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                contentDescription = strings.musicToggleLabel,
                tint = if (musicEnabled) EmeraldMint else MutedLavender.copy(alpha = 0.45f),
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onToggleSfx,
            modifier = Modifier.testTag("sfx_toggle_button")
        ) {
            Icon(
                imageVector = if (sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = strings.sfxToggleLabel,
                tint = if (sfxEnabled) ElectricCyan else MutedLavender.copy(alpha = 0.45f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun OutOfHeartsDialog(
    strings: GameStrings,
    heartsStatus: HeartsRegenStatus,
    unlimitedAdReady: Boolean,
    onOpenShop: () -> Unit,
    onWatchAdForUnlimitedOrHeart: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Card3D(
            topColor = Color(0xFF231F52),
            bottomColor = DeepSpaceSurface,
            lipColor = Color(0xFF0A091F),
            borderColor = CoralFlame.copy(alpha = 0.85f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("out_of_hearts_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 1..heartsStatus.maxHearts) {
                        Icon3DHeart(
                            filled = i <= heartsStatus.hearts,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                heartsStatus.secondsToNextHeart?.let { secs ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoralFlame.copy(alpha = 0.18f),
                        border = BorderStroke(1.2.dp, CoralFlame.copy(alpha = 0.72f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = CoralFlame, modifier = Modifier.size(18.dp))
                            Text(
                                text = String.format(Locale.getDefault(), strings.nextHeartInFormat, formatCountdownMMSS(secs)),
                                style = MaterialTheme.typography.labelLarge,
                                color = CrispWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = strings.outOfHeartsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = strings.outOfHeartsSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button3D(
                    topColor = if (unlimitedAdReady) Color(0xFFFFEA85) else Color(0xFF47F5A6),
                    bottomColor = if (unlimitedAdReady) Color(0xFFFFAD1A) else Color(0xFF14C278),
                    lipColor = if (unlimitedAdReady) Color(0xFF995A00) else Color(0xFF0A663F),
                    borderColor = if (unlimitedAdReady) Color(0xFFFFF6CC) else Color(0xFF9EFFD3),
                    onClick = onWatchAdForUnlimitedOrHeart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("out_of_hearts_ad_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon3DPlayReward(modifier = Modifier.size(22.dp))
                        Text(
                            text = if (unlimitedAdReady) {
                                strings.shopWatchAdUnlimitedTitle
                            } else {
                                strings.shopWatchAdHeartTitle
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (unlimitedAdReady) Color(0xFF2B1C00) else Color(0xFF042619),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button3D(
                    topColor = Color(0xFF39E3FF),
                    bottomColor = Color(0xFF0087BF),
                    lipColor = Color(0xFF00486E),
                    borderColor = Color(0xFFA8F4FF),
                    onClick = onOpenShop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("out_of_hearts_shop_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon3DShopVault(modifier = Modifier.size(22.dp))
                        Text(
                            text = strings.openShopButton,
                            style = MaterialTheme.typography.labelLarge,
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SubtleOutline)
                ) {
                    Text(strings.closeButtonLabel, color = MutedLavender)
                }
            }
        }
    }
}

@Composable
fun RewardedAdDialog(
    strings: GameStrings,
    adState: RewardedAdUiState,
    onClaimReward: () -> Unit,
    onDismiss: () -> Unit
) {
    val total = adState.totalSeconds.coerceAtLeast(1)
    val progress = ((total - adState.remainingSeconds).toFloat() / total.toFloat()).coerceIn(0f, 1f)

    val title = when (adState.rewardType) {
        AdRewardType.HINT -> strings.adDialogTitleHint
        AdRewardType.HEART -> strings.adDialogTitleHeart
        AdRewardType.COINS -> strings.adDialogTitleCoins
        AdRewardType.DOUBLE_VICTORY_COINS -> strings.adDialogTitleDoubleCoins
        AdRewardType.SHOP_SHORTFALL_COINS -> strings.adDialogTitleShortfall
        AdRewardType.LOSS_RESCUE_TWO_MOVES -> strings.adDialogTitleRescue
        AdRewardType.STREAK_SHIELD -> strings.adDialogTitleStreakShield
        AdRewardType.UNLIMITED_HEARTS_10M -> strings.adDialogTitleUnlimited10m
        AdRewardType.DAILY_WHEEL_SPIN -> strings.adDialogTitleWheelSpin
        AdRewardType.MILESTONE_CHEST_DOUBLE -> strings.adDialogTitleChestDouble
    }

    val subtitle = when (adState.rewardType) {
        AdRewardType.HINT -> strings.adDialogSubtitleHint
        AdRewardType.HEART -> strings.adDialogSubtitleHeart
        AdRewardType.COINS -> strings.adDialogSubtitleCoins
        AdRewardType.DOUBLE_VICTORY_COINS -> String.format(
            Locale.getDefault(),
            strings.adDialogSubtitleDoubleCoinsFormat,
            adState.customRewardAmount
        )
        AdRewardType.SHOP_SHORTFALL_COINS -> String.format(
            Locale.getDefault(),
            strings.adDialogSubtitleShortfallFormat,
            adState.customRewardAmount
        )
        AdRewardType.LOSS_RESCUE_TWO_MOVES -> strings.adDialogSubtitleRescue
        AdRewardType.STREAK_SHIELD -> strings.adDialogSubtitleStreakShield
        AdRewardType.UNLIMITED_HEARTS_10M -> strings.adDialogSubtitleUnlimited10m
        AdRewardType.DAILY_WHEEL_SPIN -> strings.adDialogSubtitleWheelSpin
        AdRewardType.MILESTONE_CHEST_DOUBLE -> strings.adDialogSubtitleChestDouble
    }

    val claimLabel = when (adState.rewardType) {
        AdRewardType.HINT -> strings.adClaimHintButton
        AdRewardType.HEART -> strings.adClaimHeartButton
        AdRewardType.COINS -> strings.adClaimCoinsButton
        AdRewardType.DOUBLE_VICTORY_COINS,
        AdRewardType.SHOP_SHORTFALL_COINS -> String.format(
            Locale.getDefault(),
            strings.adClaimCustomCoinsFormat,
            adState.customRewardAmount
        )
        AdRewardType.LOSS_RESCUE_TWO_MOVES -> strings.adClaimRescueButton
        AdRewardType.STREAK_SHIELD -> strings.adClaimStreakButton
        AdRewardType.UNLIMITED_HEARTS_10M -> strings.adClaimUnlimited10mButton
        AdRewardType.DAILY_WHEEL_SPIN -> strings.adClaimWheelButton
        AdRewardType.MILESTONE_CHEST_DOUBLE -> strings.adClaimChestDoubleButton
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Card3D(
            topColor = Color(0xFF221E52),
            bottomColor = DeepSpaceSurface,
            lipColor = Color(0xFF0A091E),
            borderColor = RadiantGold.copy(alpha = 0.85f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rewarded_ad_dialog")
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

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(ElectricCyan.copy(alpha = 0.25f), Color(0xFF151238))
                            )
                        )
                        .border(1.4.dp, RadiantGold.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when (adState.rewardType) {
                        AdRewardType.HINT -> Icon3DHintCrystal(modifier = Modifier.size(48.dp))
                        AdRewardType.HEART, AdRewardType.UNLIMITED_HEARTS_10M ->
                            Icon3DHeart(filled = true, modifier = Modifier.size(48.dp))
                        AdRewardType.COINS,
                        AdRewardType.DOUBLE_VICTORY_COINS,
                        AdRewardType.SHOP_SHORTFALL_COINS -> Icon3DCoin(modifier = Modifier.size(48.dp))
                        AdRewardType.LOSS_RESCUE_TWO_MOVES -> Icon3DChronoCube(modifier = Modifier.size(48.dp))
                        AdRewardType.STREAK_SHIELD -> Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(44.dp)
                        )
                        AdRewardType.DAILY_WHEEL_SPIN -> Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = null,
                            tint = SunsetTangerine,
                            modifier = Modifier.size(44.dp)
                        )
                        AdRewardType.MILESTONE_CHEST_DOUBLE -> Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = RadiantGold,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = if (adState.canClaimReward) EmeraldMint else RadiantGold,
                    trackColor = ElevatedCardSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (adState.canClaimReward) {
                        claimLabel
                    } else {
                        String.format(Locale.getDefault(), strings.adSecondsLeftFormat, adState.remainingSeconds)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (adState.canClaimReward) EmeraldMint else RadiantGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button3D(
                    topColor = Color(0xFF47F5A6),
                    bottomColor = Color(0xFF14C278),
                    lipColor = Color(0xFF0A663F),
                    borderColor = Color(0xFF9EFFD3),
                    enabled = adState.canClaimReward,
                    onClick = onClaimReward,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("claim_ad_reward_button")
                ) {
                    Text(
                        text = claimLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (adState.canClaimReward) Color(0xFF042619) else MutedLavender.copy(alpha = 0.5f),
                        fontWeight = FontWeight.ExtraBold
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

/**
 * AdMob Interstitial Ad modal shown automatically after every 3 victories
 * or after solving a Legendary stage (permanently removed by any Remove Ads USD bundle).
 */
@Composable
fun InterstitialAdDialog(
    strings: GameStrings,
    interstitialState: InterstitialAdUiState,
    onContinue: () -> Unit,
    onRemoveAdsClick: () -> Unit
) {
    val reasonText = when (interstitialState.reason) {
        InterstitialReason.THREE_WINS_MILESTONE -> strings.interstitialReasonThreeWins
        InterstitialReason.LEGENDARY_LEVEL_WIN -> strings.interstitialReasonLegendary
    }

    Dialog(
        onDismissRequest = { if (interstitialState.canDismiss) onContinue() },
        properties = DialogProperties(dismissOnBackPress = interstitialState.canDismiss, dismissOnClickOutside = false)
    ) {
        Card3D(
            topColor = Color(0xFF202259),
            bottomColor = Color(0xFF101233),
            lipColor = Color(0xFF07081C),
            borderColor = ElectricCyan.copy(alpha = 0.85f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("interstitial_ad_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ElectricCyan.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = strings.interstitialTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.radialGradient(listOf(RadiantGold.copy(alpha = 0.25f), Color(0xFF141136))))
                        .border(1.2.dp, RadiantGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon3DPlayReward(modifier = Modifier.size(40.dp))
                }

                Text(
                    text = reasonText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = AdMobUnitIds.INTERSTITIAL_LEVEL_WIN.substringAfterLast('/'),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedLavender.copy(alpha = 0.65f)
                )

                Button3D(
                    topColor = Color(0xFF47F5A6),
                    bottomColor = Color(0xFF14C278),
                    lipColor = Color(0xFF0A663F),
                    borderColor = Color(0xFF9EFFD3),
                    enabled = interstitialState.canDismiss,
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("interstitial_continue_button")
                ) {
                    Text(
                        text = if (interstitialState.canDismiss) {
                            strings.interstitialContinueButton
                        } else {
                            String.format(Locale.getDefault(), strings.adSecondsLeftFormat, interstitialState.remainingSeconds)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (interstitialState.canDismiss) Color(0xFF042619) else MutedLavender,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button3D(
                    topColor = Color(0xFFFFEA85),
                    bottomColor = Color(0xFFFFAD1A),
                    lipColor = Color(0xFF995A00),
                    borderColor = Color(0xFFFFF6CC),
                    onClick = onRemoveAdsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("interstitial_remove_ads_button")
                ) {
                    Text(
                        text = strings.interstitialRemoveAdsCta,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF2B1C00),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
