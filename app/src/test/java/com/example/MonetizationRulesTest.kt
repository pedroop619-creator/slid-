package com.example

import com.example.monetization.PlayerWallet
import com.example.monetization.StoreProduct
import com.example.monetization.HEART_INTERVAL_MS
import com.example.monetization.remainingMoves
import org.junit.Test
import org.junit.Assert.*

class MonetizationRulesTest {
    @Test fun undoUsesExactlyOneCardAndNeverAddsMoves() {
        val wallet = PlayerWallet()
        assertEquals(1, wallet.undoCards)
        val afterUndo = checkNotNull(wallet.useUndo())
        assertEquals(0, afterUndo.undoCards)
        assertNull(afterUndo.useUndo())
        assertEquals(1, remainingMoves(10, 9, false))
        assertEquals(0, remainingMoves(10, 10, false))
        assertEquals(3, remainingMoves(10, 10, true))
    }

    @Test fun dailyHintIsConsumedBeforePurchasedCards() {
        val initial = PlayerWallet(hintCards = 1)
        val free = checkNotNull(initial.useHint(100))
        assertEquals(100L, free.freeHintDay)
        assertEquals(1, free.hintCards)
        val paid = checkNotNull(free.useHint(100))
        assertEquals(0, paid.hintCards)
        assertNull(paid.useHint(100))
        assertNotNull(paid.useHint(101))
    }

    @Test fun exchangeCannotProfitFromRoundTrips() {
        val wallet = PlayerWallet(gold = 400, gems = 0)
        val gems = generateSequence(wallet) { it.buy(StoreProduct.GEM_PACK) }.last()
        val redeemed = generateSequence(gems) { it.buy(StoreProduct.GOLD_PACK) }.last()
        assertEquals(60, gems.gems)
        assertEquals(300, redeemed.gold)
        assertEquals(0, redeemed.gems)
    }

    @Test fun heartsRegenerateInOrderAndUnlimitedHeartsDoNotConsumeBalance() {
        val first = checkNotNull(PlayerWallet().takeHeart(1))
        val second = checkNotNull(first.takeHeart(100))
        assertEquals(1, second.hearts)
        assertEquals(1L, second.heartAnchorMillis)
        assertEquals(2, second.regenerateHearts(HEART_INTERVAL_MS + 1).hearts)
        assertEquals(3, second.regenerateHearts(2 * HEART_INTERVAL_MS + 1).hearts)
        assertEquals(second.hearts, second.copy(unlimitedUntilMillis = 500).takeHeart(499)?.hearts)
    }
}
