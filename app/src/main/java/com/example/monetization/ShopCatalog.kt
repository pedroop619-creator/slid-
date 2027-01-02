package com.example.monetization

import com.example.data.local.PlayerSettingsEntity
import com.example.engine.DifficultyTier
import com.example.engine.SlidePuzzleLevels
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes

enum class ShopTab {
    ITEMS,
    THEMES
}

enum class ShopItemId {
    HEART_SPEEDUP_5M,
    HEART_ONE,
    HINTS_PACK_3,
    EXTRA_TIME_PACK_3,
    HEART_FULL,
    FIVE_HEARTS,
    HINTS_PACK_10,
    UNLIMITED_HEARTS_15M
}

enum class UsdBundleId {
    STARTER_FLASH,
    REMOVE_ADS,
    HERO_BUNDLE,
    LEGEND_BUNDLE,
    PIGGY_BANK
}

data class ShopItem(
    val id: ShopItemId,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val coinPrice: Int,
    val badgeAr: String? = null,
    val badgeEn: String? = null,
    val unlockWorld: Int = 1
)

data class UsdBundle(
    val id: UsdBundleId,
    val priceUsd: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val badgeAr: String? = null,
    val badgeEn: String? = null,
    val removesAds: Boolean,
    val unlimitedHeartsMinutes: Int,
    val coins: Int,
    val hints: Int,
    val extraTime: Int
)

enum class WheelRewardType {
    COINS_25,
    COINS_50,
    COINS_100,
    COINS_150,
    HINT_1,
    EXTRA_TIME_1,
    UNLIMITED_10M,
    HEART_1
}

data class WheelSegment(
    val reward: WheelRewardType,
    val labelAr: String,
    val labelEn: String
)

data class WheelStatus(
    val startMillis: Long = 0L,
    val secondsRemaining: Long = 0L,
    val adAvailable: Boolean = false
) {
    val freeAvailable: Boolean get() = startMillis == 0L
    val countdown: String get() = String.format(
        java.util.Locale.US, "%02d:%02d:%02d",
        secondsRemaining / 3600, secondsRemaining / 60 % 60, secondsRemaining % 60
    )
}

data class HeartsRegenStatus(
    val hearts: Int,
    val maxHearts: Int = PlayerSettingsEntity.MAX_HEARTS,
    val secondsToNextHeart: Int?,
    val nextAnchorMillis: Long,
    val unlimitedRemainingSeconds: Int? = null
) {
    val isUnlimited: Boolean get() = (unlimitedRemainingSeconds ?: 0) > 0
    val isFull: Boolean get() = isUnlimited || hearts >= maxHearts
}

/**
 * Decoupled 300-level mathematical coin economy, USD ($0.99-$1.99) IAP bundles,
 * World-gated coin items, star-based themes and retention rewards.
 */
object ShopCatalog {
    const val AD_REWARD_COINS = 50
    const val EXTRA_TIME_BOOST_SECONDS = 20
    const val LOSS_RESCUE_BONUS_SECONDS = 15
    const val HEART_SPEEDUP_MINUTES = 5
    const val MILESTONE_INTERVAL_LEVELS = 10
    const val MILESTONE_CHEST_COINS = 50
    const val MILESTONE_CHEST_HINTS = 1
    const val MILESTONE_CHEST_TIME = 1
    const val WHEEL_WINDOW_MILLIS = 24L * 60 * 60 * 1000
    const val STARTER_OFFER_UNLOCK_LEVEL = 5
    const val MAX_DAILY_REPLAY_GRANTS = 15
    const val MAX_DAILY_REPLAY_COINS = 50
    const val PIGGY_BREAK_COOLDOWN_MILLIS = PlayerSettingsEntity.PIGGY_BREAK_COOLDOWN_MILLIS
    const val REMOVE_ADS_PRICE_USD = "$0.99"
    const val PIGGY_BANK_PRICE_USD = "$0.99"
    const val STARTER_FLASH_PRICE_USD = "$0.99"

    /**
     * Coin-purchasable items, including a one-time capacity upgrade.
     */
    val items: List<ShopItem> = listOf(
        ShopItem(
            id = ShopItemId.HEART_SPEEDUP_5M,
            titleAr = "تسريع تجديد القلب (-5 دقائق)",
            titleEn = "Speed Up Heart (-5 min)",
            subtitleAr = "أنقص 5 دقائق فوراً من عدّاد انتظار القلب القادم",
            subtitleEn = "Cut 5 minutes off the next heart regen timer",
            coinPrice = 50,
            badgeAr = "سريع",
            badgeEn = "Fast"
        ),
        ShopItem(
            id = ShopItemId.HEART_ONE,
            titleAr = "قلب واحد (+1 ❤️)",
            titleEn = "+1 Heart Refill",
            subtitleAr = "استعد قلباً فوراً لمواصلة اللعب دون انتظار",
            subtitleEn = "Restore 1 heart immediately without waiting",
            coinPrice = 140
        ),
        ShopItem(
            id = ShopItemId.HINTS_PACK_3,
            titleAr = "حزمة 3 تلميحات ذكية",
            titleEn = "3× Smart Hints Pack",
            subtitleAr = "3 حركات مثالية فورية دون مشاهدة إعلان",
            subtitleEn = "3 instant optimal moves without watching an ad",
            coinPrice = 150
        ),
        ShopItem(
            id = ShopItemId.EXTRA_TIME_PACK_3,
            titleAr = "3× معزز وقت (+20 ثانية)",
            titleEn = "3× Extra Time (+20s)",
            subtitleAr = "أضف 20 ثانية إضافية في المراحل المؤقتة",
            subtitleEn = "Add +20 seconds during timed puzzle stages",
            coinPrice = 175
        ),
        ShopItem(
            id = ShopItemId.HEART_FULL,
            titleAr = "تعبئة القلوب",
            titleEn = "Full refill",
            subtitleAr = "استعد جميع القلوب فوراً",
            subtitleEn = "Restore all hearts instantly",
            coinPrice = 360
        ),
        ShopItem(
            id = ShopItemId.FIVE_HEARTS,
            titleAr = "5 قلوب دائمة",
            titleEn = "Permanent 5 hearts",
            subtitleAr = "ارفع الحد من 3 إلى 5 واشحن القلبين فورًا.",
            subtitleEn = "Raise capacity from 3 to 5 and gain two hearts now.",
            coinPrice = 1500,
            unlockWorld = 5
        ),
        ShopItem(
            id = ShopItemId.HINTS_PACK_10,
            titleAr = "حزمة الأساطير (10 تلميحات)",
            titleEn = "10× Master Hints Pack",
            subtitleAr = "مصممة للمراحل الصعبة والأسطورية الـ 300",
            subtitleEn = "Built for hard & legendary waves",
            coinPrice = 400,
            unlockWorld = 3,
            badgeAr = "الأكثر طلباً",
            badgeEn = "Popular"
        ),
        ShopItem(
            id = ShopItemId.UNLIMITED_HEARTS_15M,
            titleAr = "قلوب لانهائية (15 دقيقة ∞)",
            titleEn = "Unlimited Hearts (15m ∞)",
            subtitleAr = "العب بحرية كاملة بلا خصم قلوب لمدة 15 دقيقة",
            subtitleEn = "Play nonstop with zero heart loss for 15 minutes",
            coinPrice = 500,
            unlockWorld = 4,
            badgeAr = "لانهائي ∞",
            badgeEn = "Infinite ∞"
        )
    )

    fun isAvailable(item: ShopItem, settings: PlayerSettingsEntity): Boolean {
        val requiredLevel = (item.unlockWorld - 1) * SlidePuzzleLevels.LEVELS_PER_WORLD + 1
        return settings.highestUnlockedLevel >= requiredLevel &&
            (item.id != ShopItemId.FIVE_HEARTS || !settings.fiveHeartsUnlocked)
    }

    fun itemForHearts(item: ShopItem, hearts: Int, maxHearts: Int = PlayerSettingsEntity.MAX_HEARTS): ShopItem {
        if (item.id != ShopItemId.HEART_FULL) return item
        return when (maxHearts - hearts) {
            1 -> items.first { it.id == ShopItemId.HEART_ONE }
            2 -> item.copy(coinPrice = 260)
            4 -> item.copy(coinPrice = 460)
            5 -> item.copy(coinPrice = 560)
            else -> item
        }
    }

    fun wheelStatus(settings: PlayerSettingsEntity, nowMillis: Long): WheelStatus {
        val stored = settings.wheelWindowStartMillis
        // Older saves used the UTC day number instead of the first spin timestamp.
        val start = if (stored in 1L..999_999L) stored * WHEEL_WINDOW_MILLIS else stored
        val elapsed = (nowMillis - start).coerceAtLeast(0L)
        if (start <= 0L || elapsed >= WHEEL_WINDOW_MILLIS) return WheelStatus()
        return WheelStatus(
            startMillis = start,
            secondsRemaining = (WHEEL_WINDOW_MILLIS - elapsed + 999L) / 1000,
            adAvailable = settings.dailyWheelAdSpinsUsed == 0
        )
    }

    /**
     * Real-money USD IAP bundles ($0.99 to $1.99) — decoupled BillingManager catalog.
     */
    val usdBundles: List<UsdBundle> = listOf(
        UsdBundle(
            id = UsdBundleId.REMOVE_ADS,
            priceUsd = REMOVE_ADS_PRICE_USD,
            titleAr = "إزالة الإعلانات + 100 عملة",
            titleEn = "Remove Ads + 100 Coins",
            subtitleAr = "إزالة الإعلانات التلقائية والبانر نهائياً للأبد + هدية 100 عملة",
            subtitleEn = "Permanently remove forced & banner ads + 100 bonus coins",
            badgeAr = "بدون إعلانات",
            badgeEn = "No Ads",
            removesAds = true,
            unlimitedHeartsMinutes = 0,
            coins = 100,
            hints = 0,
            extraTime = 0
        ),
        UsdBundle(
            id = UsdBundleId.HERO_BUNDLE,
            priceUsd = "$1.49",
            titleAr = "حزمة البطل (إزالة إعلانات + ساعة ∞)",
            titleEn = "Hero Bundle (No Ads + 60m ∞)",
            subtitleAr = "إزالة الإعلانات + قلوب لانهائية 60د + 5 تلميحات + 200 عملة",
            subtitleEn = "No forced ads + 60m Unlimited Hearts + 5 Hints + 200 Coins",
            badgeAr = "قيمة رائعة",
            badgeEn = "Great Value",
            removesAds = true,
            unlimitedHeartsMinutes = 60,
            coins = 200,
            hints = 5,
            extraTime = 0
        ),
        UsdBundle(
            id = UsdBundleId.LEGEND_BUNDLE,
            priceUsd = "$1.99",
            titleAr = "حزمة الأساطير الشاملة (ساعتين ∞)",
            titleEn = "Legend Mega Bundle (120m ∞)",
            subtitleAr = "إزالة الإعلانات + قلوب لانهائية 120د + 10 تلميحات + 5 معززات وقت + 500 عملة",
            subtitleEn = "No ads + 120m Unlimited Hearts + 10 Hints + 5 Time + 500 Coins",
            badgeAr = "الأوفر ×3",
            badgeEn = "Best Value",
            removesAds = true,
            unlimitedHeartsMinutes = 120,
            coins = 500,
            hints = 10,
            extraTime = 5
        )
    )

    val starterFlashBundle = UsdBundle(
        id = UsdBundleId.STARTER_FLASH,
        priceUsd = STARTER_FLASH_PRICE_USD,
        titleAr = "العرض الترحيبي الخاص!",
        titleEn = "Starter Flash Offer!",
        subtitleAr = "إزالة الإعلانات + 30د قلوب لانهائية + 200 عملة + 3 تلميحات (لمرة واحدة)",
        subtitleEn = "Remove Ads + 30m Unlimited Hearts + 200 Coins + 3 Hints (One-time)",
        badgeAr = "خصم 75%",
        badgeEn = "75% Off",
        removesAds = true,
        unlimitedHeartsMinutes = 30,
        coins = 200,
        hints = 3,
        extraTime = 0
    )

    val dailyWheelSegments: List<WheelSegment> = listOf(
        WheelSegment(WheelRewardType.COINS_25, "+25 عملة", "+25 Coins"),
        WheelSegment(WheelRewardType.HINT_1, "+1 تلميح", "+1 Hint"),
        WheelSegment(WheelRewardType.COINS_50, "+50 عملة", "+50 Coins"),
        WheelSegment(WheelRewardType.UNLIMITED_10M, "10د قلوب ∞", "10m ∞ Hearts"),
        WheelSegment(WheelRewardType.COINS_100, "+100 عملة", "+100 Coins"),
        WheelSegment(WheelRewardType.EXTRA_TIME_1, "+20ث وقت", "+20s Boost"),
        WheelSegment(WheelRewardType.HEART_1, "+1 قلب", "+1 Heart"),
        WheelSegment(WheelRewardType.COINS_150, "+150 عملة!", "+150 Coins!")
    )

    fun isThemeUnlocked(theme: BoardTheme, totalStars: Int, purchasedIds: Set<String>): Boolean =
        theme.isUnlocked(totalStars) || purchasedIds.contains(theme.id)

    /**
     * Mathematical 300-level coin rule (5 / 10 / 15):
     * - First solve: Easy & Medium = 5, Hard = 10, Legendary = 15 -> 2,400 total base coins across 300 levels.
     * - Replay solve: Easy & Medium = 2, Hard = 3, Legendary = 5.
     */
    fun computeBaseLevelCoins(difficulty: DifficultyTier, isFirstSolve: Boolean): Int {
        return if (isFirstSolve) {
            when (difficulty) {
                DifficultyTier.EASY, DifficultyTier.MEDIUM -> 5
                DifficultyTier.HARD -> 10
                DifficultyTier.LEGENDARY -> 15
            }
        } else {
            when (difficulty) {
                DifficultyTier.EASY, DifficultyTier.MEDIUM -> 2
                DifficultyTier.HARD -> 3
                DifficultyTier.LEGENDARY -> 5
            }
        }
    }

    /**
     * Enforces anti-farm daily replay coin caps (max 15 replay grants & 50 replay coins/day),
     * while always rewarding first solves and personal-best improvements (fewer moves or more stars).
     */
    fun computeCappedLevelCoins(
        difficulty: DifficultyTier,
        isFirstSolve: Boolean,
        dailyReplayGrantsUsed: Int,
        dailyReplayCoinsEarned: Int,
        improvedPersonalBest: Boolean
    ): Int {
        val raw = computeBaseLevelCoins(difficulty, isFirstSolve)
        if (isFirstSolve) return raw
        val capReached = dailyReplayGrantsUsed >= MAX_DAILY_REPLAY_GRANTS ||
            dailyReplayCoinsEarned >= MAX_DAILY_REPLAY_COINS
        if (capReached && !improvedPersonalBest) return 0
        if (capReached) return raw
        return minOf(raw, (MAX_DAILY_REPLAY_COINS - dailyReplayCoinsEarned).coerceAtLeast(0))
    }

    fun piggyCooldownRemainingMillis(lastPiggyBreakMillis: Long, nowMillis: Long): Long {
        if (lastPiggyBreakMillis <= 0L) return 0L
        val elapsed = (nowMillis - lastPiggyBreakMillis).coerceAtLeast(0L)
        return (PIGGY_BREAK_COOLDOWN_MILLIS - elapsed).coerceAtLeast(0L)
    }

    /**
     * Verifies all 4 core economic guardrails mathematically.
     */
    fun runEconomyAudit(): List<String> {
        val warnings = mutableListOf<String>()
        val baseTotal = SlidePuzzleLevels.levels.sumOf { computeBaseLevelCoins(it.difficulty, isFirstSolve = true) }
        if (baseTotal != 2400) warnings.add("Base 300-level coin sum is $baseTotal (expected 2400).")
        if (BoardThemes.all.last().requiredStars > SlidePuzzleLevels.MAX_TOTAL_STARS) warnings.add("Unreachable theme.")

        val fullRefill = items.firstOrNull { it.id == ShopItemId.HEART_FULL }?.coinPrice ?: 0
        val unlimited15m = items.firstOrNull { it.id == ShopItemId.UNLIMITED_HEARTS_15M }?.coinPrice ?: 0
        if (unlimited15m <= fullRefill) warnings.add("15m unlimited hearts ($unlimited15m) must exceed full refill ($fullRefill).")
        if (items.any { it.coinPrice <= 0 }) warnings.add("Coin shop contains a non-positive price.")
        val removeAdsPrice = usdBundles.firstOrNull { it.id == UsdBundleId.REMOVE_ADS }?.priceUsd
        if (removeAdsPrice != REMOVE_ADS_PRICE_USD) {
            warnings.add("Remove Ads price ($removeAdsPrice) does not match unified $REMOVE_ADS_PRICE_USD.")
        }
        return warnings
    }

    /**
     * Win Streak bonus coins for consecutive victories without losing.
     */
    fun computeWinStreakBonus(streak: Int): Int = when {
        streak >= 5 -> 5
        streak >= 3 -> 2
        else -> 0
    }

    /**
     * Pure deterministic calculation of hearts, unlimited hearts countdown, & next heart regen timer.
     */
    fun computeHeartsStatus(
        storedHearts: Int,
        lastRegenMillis: Long,
        nowMillis: Long,
        unlimitedUntilMillis: Long = 0L,
        maxHearts: Int = PlayerSettingsEntity.MAX_HEARTS,
        intervalMillis: Long = PlayerSettingsEntity.HEART_REGEN_INTERVAL_MILLIS
    ): HeartsRegenStatus {
        val unlimitedRemMs = (unlimitedUntilMillis - nowMillis).coerceAtLeast(0L)
        if (unlimitedRemMs > 0L) {
            val remSecs = ((unlimitedRemMs + 999L) / 1000L).toInt()
            return HeartsRegenStatus(
                hearts = maxHearts,
                maxHearts = maxHearts,
                secondsToNextHeart = null,
                nextAnchorMillis = 0L,
                unlimitedRemainingSeconds = remSecs
            )
        }

        val clampedHearts = storedHearts.coerceIn(0, maxHearts)
        if (clampedHearts >= maxHearts) {
            return HeartsRegenStatus(
                hearts = maxHearts,
                maxHearts = maxHearts,
                secondsToNextHeart = null,
                nextAnchorMillis = 0L,
                unlimitedRemainingSeconds = null
            )
        }

        val anchor = if (lastRegenMillis > 0L && lastRegenMillis <= nowMillis) {
            lastRegenMillis
        } else {
            nowMillis
        }
        val elapsed = (nowMillis - anchor).coerceAtLeast(0L)
        val regenerated = (elapsed / intervalMillis).toInt()
        val effectiveHearts = (clampedHearts + regenerated).coerceAtMost(maxHearts)

        if (effectiveHearts >= maxHearts) {
            return HeartsRegenStatus(
                hearts = maxHearts,
                maxHearts = maxHearts,
                secondsToNextHeart = null,
                nextAnchorMillis = 0L,
                unlimitedRemainingSeconds = null
            )
        }

        val advancedAnchor = anchor + regenerated * intervalMillis
        val remainingMs = (intervalMillis - (nowMillis - advancedAnchor)).coerceIn(1_000L, intervalMillis)
        val remainingSeconds = ((remainingMs + 999L) / 1000L).toInt()

        return HeartsRegenStatus(
            hearts = effectiveHearts,
            maxHearts = maxHearts,
            secondsToNextHeart = remainingSeconds,
            nextAnchorMillis = advancedAnchor,
            unlimitedRemainingSeconds = null
        )
    }
}
