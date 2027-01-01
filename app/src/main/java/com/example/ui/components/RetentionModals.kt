package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.PlayerSettingsEntity
import com.example.monetization.ShopCatalog
import com.example.monetization.WheelRewardType
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.GameStrings
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepSpaceSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.SunsetTangerine
import com.example.viewmodel.DailyWheelUiState
import com.example.viewmodel.MilestoneChestUiState
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D Golden Piggy Bank dialog: banks a bonus copy of every level win up to 400 coins,
 * unlockable via $0.99 IAP once full.
 */
@Composable
fun PiggyBankDialog(
    strings: GameStrings,
    piggyCoins: Int,
    cooldownRemainingMillis: Long = 0L,
    onBreakPiggyBank: () -> Unit,
    onDismiss: () -> Unit
) {
    val capacity = PlayerSettingsEntity.PIGGY_BANK_CAPACITY
    val progress = (piggyCoins.toFloat() / capacity.toFloat()).coerceIn(0f, 1f)
    val onCooldown = cooldownRemainingMillis > 0L
    val isReady = piggyCoins >= capacity && !onCooldown

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Card3D(
            topColor = Color(0xFF422C0E),
            bottomColor = Color(0xFF1F1408),
            lipColor = Color(0xFF120A03),
            borderColor = RadiantGold.copy(alpha = 0.9f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("piggy_bank_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(RadiantGold.copy(alpha = 0.42f), Color(0xFF2B1C08))))
                        .border(2.dp, RadiantGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Savings,
                        contentDescription = null,
                        tint = RadiantGold,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = strings.piggyBankTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = RadiantGold,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = strings.piggyBankSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrispWhite.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )

                // Piggy fill progress bar + coin badge
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon3DCoin(modifier = Modifier.size(20.dp))
                            Text(
                                text = formatPiggyCounter(piggyCoins, capacity),
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (isReady) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldMint.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, EmeraldMint)
                            ) {
                                Text(
                                    text = strings.piggyBankReadyBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldMint,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(11.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = if (isReady) EmeraldMint else RadiantGold,
                        trackColor = Color(0xFF140D04)
                    )
                }

                if (onCooldown) {
                    val remHours = (cooldownRemainingMillis / (60L * 60L * 1000L)).coerceAtLeast(1L)
                    Text(
                        text = "${remHours}h • 24h",
                        style = MaterialTheme.typography.labelMedium,
                        color = SunsetTangerine,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                } else if (!isReady) {
                    Text(
                        text = strings.piggyBankNotFullHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedLavender,
                        textAlign = TextAlign.Center
                    )
                }

                Button3D(
                    topColor = if (isReady) Color(0xFF54FF9E) else Color(0xFF3A355E),
                    bottomColor = if (isReady) EmeraldMint else Color(0xFF252142),
                    lipColor = if (isReady) Color(0xFF008542) else Color(0xFF141129),
                    borderColor = if (isReady) Color(0xFFB8FFDA) else SubtleOutline,
                    enabled = isReady,
                    onClick = onBreakPiggyBank,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("break_piggy_bank_button")
                ) {
                    Text(
                        text = strings.piggyBankBreakButton,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isReady) Color(0xFF032616) else MutedLavender,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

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

/**
 * Animated 3D Cartoon Daily Lucky Wheel with 1 Free daily spin + 2 AdMob bonus spins.
 */
@Composable
fun DailyLuckyWheelDialog(
    language: AppLanguage,
    strings: GameStrings,
    wheelState: DailyWheelUiState,
    winStreak: Int,
    freeSpinAvailable: Boolean,
    adSpinsRemaining: Int,
    onSpinFree: () -> Unit,
    onWatchAdSpin: () -> Unit,
    onDismiss: () -> Unit
) {
    val segments = ShopCatalog.dailyWheelSegments
    val segmentAngle = 360f / segments.size.toFloat()
    val targetAngle = if (wheelState.spinNonce == 0) {
        0f
    } else {
        val centerOffset = wheelState.targetSegmentIndex * segmentAngle + segmentAngle / 2f
        wheelState.spinNonce * 1440f + (360f - centerOffset)
    }

    val animatedRotation by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
        label = "lucky_wheel_rotation"
    )

    val wheelColors = listOf(
        Color(0xFFFF2A6D),
        Color(0xFF00E5FF),
        Color(0xFFFFD700),
        Color(0xFF00E676),
        Color(0xFFA86BFF),
        Color(0xFFFF8A2B),
        Color(0xFFFF4D7D),
        Color(0xFF3D8BFF)
    )

    Dialog(
        onDismissRequest = { if (!wheelState.isSpinning) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = !wheelState.isSpinning, dismissOnClickOutside = !wheelState.isSpinning)
    ) {
        Card3D(
            topColor = Color(0xFF2A2466),
            bottomColor = DeepSpaceSurface,
            lipColor = Color(0xFF0B0924),
            borderColor = RadiantGold.copy(alpha = 0.88f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_lucky_wheel_dialog")
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Win streak and daily prizes
                val streakBonus = ShopCatalog.computeWinStreakBonus(winStreak)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x33FF8A2B),
                    border = BorderStroke(1.2.dp, SunsetTangerine.copy(alpha = 0.85f))
                ) {
                    Text(
                        text = if (streakBonus > 0) {
                            "${String.format(Locale.getDefault(), strings.winStreakBadgeFormat, winStreak)} • +$streakBonus"
                        } else {
                            String.format(Locale.getDefault(), strings.winStreakBadgeFormat, winStreak)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = RadiantGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Casino, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(24.dp))
                    Text(
                        text = strings.dailyWheelTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = RadiantGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // 7-Step Streak Chest Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val activeSteps = winStreak.coerceIn(0, 7)
                    for (day in 1..7) {
                        val reached = day <= activeSteps
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = if (reached) RadiantGold.copy(alpha = 0.28f) else Color(0xFF151238),
                            border = BorderStroke(1.dp, if (reached) RadiantGold else SubtleOutline)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = null,
                                    tint = if (reached) RadiantGold else MutedLavender.copy(alpha = 0.45f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "$day",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reached) CrispWhite else MutedLavender
                                )
                            }
                        }
                    }
                }

                Text(
                    text = strings.dailyWheelSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                    textAlign = TextAlign.Center
                )

                // 3D Rotating Wheel Canvas + Golden Top Pointer
                Box(
                    modifier = Modifier.size(216.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        val diameter = minOf(size.width, size.height)
                        val radius = diameter / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val topLeft = Offset(center.x - radius, center.y - radius)
                        val arcSize = Size(diameter, diameter)

                        // Extruded 3D shadow rim
                        drawCircle(
                            color = Color(0xFF0C0924),
                            radius = radius + 6.dp.toPx(),
                            center = Offset(center.x, center.y + 5.dp.toPx())
                        )
                        drawCircle(
                            brush = Brush.verticalGradient(listOf(Color(0xFFFFF0A8), Color(0xFFD98700))),
                            radius = radius + 5.dp.toPx(),
                            center = center
                        )

                        rotate(degrees = animatedRotation, pivot = center) {
                            segments.forEachIndexed { idx, _ ->
                                val start = -90f + idx * segmentAngle
                                drawArc(
                                    color = wheelColors[idx % wheelColors.size],
                                    startAngle = start,
                                    sweepAngle = segmentAngle,
                                    useCenter = true,
                                    topLeft = topLeft,
                                    size = arcSize
                                )
                                drawArc(
                                    color = Color.White.copy(alpha = 0.35f),
                                    startAngle = start,
                                    sweepAngle = segmentAngle,
                                    useCenter = true,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }

                        // Glossy center hub
                        drawCircle(
                            color = Color(0xFF1A1640),
                            radius = radius * 0.24f,
                            center = center
                        )
                        drawCircle(
                            color = RadiantGold,
                            radius = radius * 0.16f,
                            center = center
                        )
                    }

                    segments.forEachIndexed { index, segment ->
                        val position = Modifier.size(28.dp).graphicsLayer {
                            val radians = Math.toRadians(
                                (animatedRotation - 90f + (index + 0.5f) * segmentAngle).toDouble()
                            )
                            val orbit = 63.dp.toPx()
                            translationX = orbit * cos(radians).toFloat()
                            translationY = orbit * sin(radians).toFloat()
                        }
                        when (segment.reward) {
                            WheelRewardType.COINS_25, WheelRewardType.COINS_50,
                            WheelRewardType.COINS_100, WheelRewardType.COINS_150 -> Icon3DCoin(position)
                            WheelRewardType.HINT_1 -> Icon3DHintCrystal(position)
                            WheelRewardType.EXTRA_TIME_1 -> Icon3DChronoCube(position)
                            WheelRewardType.HEART_1 -> Icon3DHeart(filled = true, modifier = position)
                            WheelRewardType.UNLIMITED_10M -> Text(
                                text = "∞",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CrispWhite,
                                textAlign = TextAlign.Center,
                                modifier = position
                            )
                        }
                    }

                    // Fixed top golden pointer triangle
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(width = 28.dp, height = 24.dp)
                    ) {
                        val path = Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path = path, color = RadiantGold)
                        drawPath(path = path, color = CrispWhite, style = Stroke(width = 1.8.dp.toPx()))
                    }
                }

                // Reward won banner
                wheelState.lastWonSegment?.let { won ->
                    val label = if (language == AppLanguage.ARABIC) won.labelAr else won.labelEn
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldMint.copy(alpha = 0.20f),
                        border = BorderStroke(1.3.dp, EmeraldMint)
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), strings.dailyWheelWonFormat, label),
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldMint,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Spin CTAs (#00E676 Free Spin + Purple Ad Spin matching Reference Board 1)
                if (freeSpinAvailable) {
                    Button3D(
                        topColor = Color(0xFF54FF9E),
                        bottomColor = EmeraldMint,
                        lipColor = Color(0xFF008542),
                        borderColor = Color(0xFFB8FFDA),
                        enabled = !wheelState.isSpinning,
                        onClick = onSpinFree,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("wheel_free_spin_button")
                    ) {
                        Text(
                            text = strings.dailyWheelFreeSpinButton,
                            style = MaterialTheme.typography.labelLarge,
                            color = NightIndigoBg,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else if (adSpinsRemaining > 0) {
                    Button3D(
                        topColor = Color(0xFFB57CFF),
                        bottomColor = Color(0xFF6E35D9),
                        lipColor = Color(0xFF3E1885),
                        borderColor = Color(0xFFE0C7FF),
                        enabled = !wheelState.isSpinning,
                        onClick = onWatchAdSpin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("wheel_ad_spin_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon3DPlayReward(modifier = Modifier.size(20.dp))
                            Text(
                                text = String.format(Locale.getDefault(), strings.dailyWheelAdSpinButtonFormat, adSpinsRemaining),
                                style = MaterialTheme.typography.labelLarge,
                                color = CrispWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                } else {
                    Text(
                        text = strings.dailyWheelDoneToday,
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedLavender,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !wheelState.isSpinning,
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

/**
 * 10-Level Milestone Treasure Chest modal with optional ×2 AdMob Rewarded doubling.
 */
@Composable
fun MilestoneChestDialog(
    strings: GameStrings,
    chestState: MilestoneChestUiState,
    onClaimRegular: () -> Unit,
    onWatchAdDouble: () -> Unit,
    onDismiss: () -> Unit
) {
    val alreadyClaimed = chestState.claimedDoubled != null
    val mult = if (chestState.claimedDoubled == true) 2 else 1

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = alreadyClaimed)
    ) {
        Card3D(
            topColor = Color(0xFF3E296B),
            bottomColor = Color(0xFF1A1238),
            lipColor = Color(0xFF0C081F),
            borderColor = RadiantGold.copy(alpha = 0.92f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("milestone_chest_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.radialGradient(listOf(RadiantGold.copy(alpha = 0.4f), Color(0xFF23164A))))
                        .border(2.dp, RadiantGold, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = RadiantGold,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = String.format(Locale.getDefault(), strings.milestoneChestTitleFormat, chestState.milestoneLevel),
                    style = MaterialTheme.typography.headlineSmall,
                    color = RadiantGold,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = strings.milestoneChestSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrispWhite.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )

                // Loot summary row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChestLootChip(
                        text = "+${ShopCatalog.MILESTONE_CHEST_COINS * mult}",
                        accent = RadiantGold,
                        modifier = Modifier.weight(1f),
                        icon = { Icon3DCoin(modifier = Modifier.size(20.dp)) }
                    )
                    ChestLootChip(
                        text = "+${ShopCatalog.MILESTONE_CHEST_HINTS * mult}",
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f),
                        icon = { Icon3DHintCrystal(modifier = Modifier.size(20.dp)) }
                    )
                    ChestLootChip(
                        text = "+${ShopCatalog.MILESTONE_CHEST_TIME * mult}",
                        accent = SunsetTangerine,
                        modifier = Modifier.weight(1f),
                        icon = { Icon3DChronoCube(modifier = Modifier.size(20.dp)) }
                    )
                }

                if (!alreadyClaimed) {
                    Button3D(
                        topColor = Color(0xFFFFEA85),
                        bottomColor = Color(0xFFFFAD1A),
                        lipColor = Color(0xFF995A00),
                        borderColor = Color(0xFFFFF6CC),
                        onClick = onWatchAdDouble,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("milestone_double_ad_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon3DPlayReward(modifier = Modifier.size(22.dp))
                            Text(
                                text = strings.milestoneChestDoubleAdButton,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF2B1C00),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Button3D(
                        topColor = Color(0xFF47F5A6),
                        bottomColor = Color(0xFF14C278),
                        lipColor = Color(0xFF0A663F),
                        borderColor = Color(0xFF9EFFD3),
                        onClick = onClaimRegular,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("milestone_claim_button")
                    ) {
                        Text(
                            text = strings.milestoneChestClaimButton,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF042619),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldMint.copy(alpha = 0.22f),
                        border = BorderStroke(1.2.dp, EmeraldMint)
                    ) {
                        Text(
                            text = if (chestState.claimedDoubled == true) strings.coinsDoubledBadge else strings.shopPurchaseSuccess,
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldMint,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    Button3D(
                        topColor = Color(0xFF39E3FF),
                        bottomColor = Color(0xFF0087BF),
                        lipColor = Color(0xFF00486E),
                        borderColor = Color(0xFFA8F4FF),
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(strings.closeButtonLabel, color = CrispWhite, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChestLootChip(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = CrispWhite,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * One-time $0.99 Starter Flash Offer modal unlocked after Level 5.
 */
@Composable
fun StarterFlashOfferDialog(
    language: AppLanguage,
    strings: GameStrings,
    onBuyStarterOffer: () -> Unit,
    onDismiss: () -> Unit
) {
    val bundle = ShopCatalog.starterFlashBundle
    val title = if (language == AppLanguage.ARABIC) bundle.titleAr else bundle.titleEn
    val subtitle = if (language == AppLanguage.ARABIC) bundle.subtitleAr else bundle.subtitleEn
    val badge = if (language == AppLanguage.ARABIC) bundle.badgeAr else bundle.badgeEn

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Card3D(
            topColor = Color(0xFF4D1A54),
            bottomColor = Color(0xFF210C30),
            lipColor = Color(0xFF10051A),
            borderColor = CoralFlame.copy(alpha = 0.92f),
            cornerRadius = 28.dp,
            lipHeight = 6.dp,
            borderWidth = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("starter_flash_offer_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                badge?.let {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CoralFlame.copy(alpha = 0.28f),
                        border = BorderStroke(1.2.dp, CoralFlame)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = it,
                                style = MaterialTheme.typography.labelMedium,
                                color = RadiantGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrispWhite.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )

                Button3D(
                    topColor = Color(0xFFFFEA85),
                    bottomColor = Color(0xFFFFAD1A),
                    lipColor = Color(0xFF995A00),
                    borderColor = Color(0xFFFFF6CC),
                    onClick = onBuyStarterOffer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("buy_starter_flash_button")
                ) {
                    Text(
                        text = "${bundle.priceUsd} • $title",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF2B1C00),
                        fontWeight = FontWeight.ExtraBold
                    )
                }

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
