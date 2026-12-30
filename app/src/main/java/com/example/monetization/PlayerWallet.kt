package com.example.monetization

data class PlayerWallet(
    val gold: Int = 0,
    val gems: Int = 0,
    val undoCards: Int = 1,
    val hintCards: Int = 0,
    val freeHintDay: Long = -1,
    val doubledLevels: Set<Int> = emptySet(),
    val ownedThemes: Set<String> = emptySet(),
    val hearts: Int = 3,
    val heartAnchorMillis: Long = 0,
    val unlimitedUntilMillis: Long = 0,
    val testRemoveAds: Boolean = false
) {
    fun availableHints(day: Long): Int = hintCards + if (day > freeHintDay) 1 else 0

    fun useHint(day: Long): PlayerWallet? = when {
        day > freeHintDay -> copy(freeHintDay = day)
        hintCards > 0 -> copy(hintCards = hintCards - 1)
        else -> null
    }

    fun useUndo(): PlayerWallet? =
        if (undoCards > 0) copy(undoCards = undoCards - 1) else null

    fun regenerateHearts(now: Long): PlayerWallet {
        if (hearts >= 3 || heartAnchorMillis <= 0 || now <= heartAnchorMillis) return this
        val intervals = ((now - heartAnchorMillis) / HEART_INTERVAL_MS).coerceAtMost(3).toInt()
        if (intervals == 0) return this
        val next = (hearts + intervals).coerceAtMost(3)
        return copy(
            hearts = next,
            heartAnchorMillis = if (next == 3) 0 else heartAnchorMillis + intervals * HEART_INTERVAL_MS
        )
    }

    fun takeHeart(now: Long): PlayerWallet? {
        val wallet = regenerateHearts(now)
        if (now < wallet.unlimitedUntilMillis) return wallet
        if (wallet.hearts == 0) return null
        return wallet.copy(
            hearts = wallet.hearts - 1,
            heartAnchorMillis = if (wallet.hearts == 3 || wallet.heartAnchorMillis == 0L) now
            else wallet.heartAnchorMillis
        )
    }

    fun buy(product: StoreProduct): PlayerWallet? {
        if (gold < product.goldCost || gems < product.gemCost) return null
        return copy(
            gold = gold - product.goldCost + product.goldReward,
            gems = gems - product.gemCost + product.gemReward,
            undoCards = undoCards + product.undoReward,
            hintCards = hintCards + product.hintReward
        )
    }
}

enum class StoreProduct(
    val goldCost: Int = 0,
    val gemCost: Int = 0,
    val goldReward: Int = 0,
    val gemReward: Int = 0,
    val undoReward: Int = 0,
    val hintReward: Int = 0
) {
    UNDO_CARD(goldCost = 10, undoReward = 1),
    HINT_CARD(gemCost = 3, hintReward = 1),
    GEM_PACK(goldCost = 100, gemReward = 15),
    GOLD_PACK(gemCost = 20, goldReward = 100)
}

const val HEART_INTERVAL_MS = 600_000L
const val CONTINUE_GOLD_COST = 10
const val CONTINUE_EXTRA_MOVES = 3
const val FIRST_WIN_GOLD = 5
const val AD_BONUS_GOLD = 5
const val THEME_GOLD_COST = 40

fun utcDay(nowMillis: Long = System.currentTimeMillis()): Long = nowMillis / 86_400_000L

fun remainingMoves(limit: Int, used: Int, continued: Boolean): Int =
    (limit + (if (continued) CONTINUE_EXTRA_MOVES else 0) - used).coerceAtLeast(0)
