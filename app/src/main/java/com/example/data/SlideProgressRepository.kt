package com.example.data

import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerSettingsEntity
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.AD_BONUS_GOLD
import com.example.monetization.CONTINUE_GOLD_COST
import com.example.monetization.FIRST_WIN_GOLD
import com.example.monetization.PlayerWallet
import com.example.monetization.StoreProduct
import com.example.monetization.THEME_GOLD_COST
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BoardThemes
import android.content.Context
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class PlayerProgress(
    val settings: PlayerSettingsEntity = PlayerSettingsEntity(),
    val levels: Map<Int, LevelProgressEntity> = emptyMap(),
    val wallet: PlayerWallet = PlayerWallet(),
    val connected: Boolean = false,
    val activeGame: SavedGame? = null
)

data class SavedGame(
    val id: String,
    val level: Int,
    val moves: Int,
    val positions: Map<String, Int>,
    val undoPositions: List<Map<String, Int>>,
    val remainingSeconds: Int?,
    val revision: Int = 0,
    val continued: Boolean = false
)

internal interface ProgressStorage {
    fun observe(): Flow<PlayerProgress>
    suspend fun <T> change(update: (PlayerProgress) -> Pair<PlayerProgress, T>): T
}

class SlideProgressRepository private constructor(private val storage: ProgressStorage) {
    constructor(database: FirebaseFirestore, uid: String) : this(CloudProgressStorage(database, uid))

    companion object {
        fun local(context: Context) = SlideProgressRepository(LocalProgressStorage.get(context))
    }

    fun observeProgress(): Flow<PlayerProgress> = storage.observe()

    suspend fun updatePreferredLanguage(language: AppLanguage) {
        mutate { it.copy(settings = it.settings.copy(preferredLanguage = language.code)) to Unit }
    }

    suspend fun equipTheme(themeId: String, purchase: Boolean): Boolean = mutate { progress ->
        val theme = BoardThemes.all.find { it.id == themeId } ?: return@mutate progress to false
        val stars = progress.levels.values.sumOf { it.stars }
        val wallet = progress.wallet
        val canEquip = theme.isUnlocked(stars) || themeId in wallet.ownedThemes
        if (!canEquip && (!purchase || wallet.gold < THEME_GOLD_COST)) {
            return@mutate progress to false
        }
        val newWallet = if (canEquip) wallet else wallet.copy(
            gold = wallet.gold - THEME_GOLD_COST,
            ownedThemes = wallet.ownedThemes + themeId
        )
        progress.copy(
            settings = progress.settings.copy(selectedThemeId = themeId),
            wallet = newWallet
        ) to true
    }

    suspend fun startGame(game: SavedGame, failedAttemptId: String? = null): Boolean = mutate { progress ->
        if (game.level > progress.settings.highestUnlockedLevel) return@mutate progress to false
        val now = System.currentTimeMillis()
        val wallet = if (failedAttemptId != null) {
            if (progress.activeGame?.id != failedAttemptId) return@mutate progress to false
            progress.wallet.takeHeart(now) ?: return@mutate progress to false
        } else {
            val refreshed = progress.wallet.regenerateHearts(now)
            if (refreshed.hearts == 0 && refreshed.unlimitedUntilMillis <= now) return@mutate progress to false
            refreshed
        }
        progress.copy(activeGame = game, wallet = wallet) to true
    }

    suspend fun continueGame(game: SavedGame): Boolean = mutate { progress ->
        val saved = progress.activeGame
        if (saved?.id != game.id || saved.continued || saved.revision >= game.revision ||
            progress.wallet.gold < CONTINUE_GOLD_COST
        ) return@mutate progress to false
        progress.copy(
            wallet = progress.wallet.copy(gold = progress.wallet.gold - CONTINUE_GOLD_COST),
            activeGame = game
        ) to true
    }

    suspend fun refillHearts() = changeWallet { wallet ->
        if (wallet.gold < 20 || wallet.regenerateHearts(System.currentTimeMillis()).hearts == 3) null
        else wallet.copy(gold = wallet.gold - 20, hearts = 3, heartAnchorMillis = 0)
    }

    suspend fun grantTestBundle() = changeWallet { wallet ->
        if (wallet.testRemoveAds) null else wallet.copy(
            testRemoveAds = true,
            unlimitedUntilMillis = maxOf(wallet.unlimitedUntilMillis, System.currentTimeMillis()) + 3_600_000L,
            gold = wallet.gold + 100,
            gems = wallet.gems + 15
        )
    }

    suspend fun checkpoint(game: SavedGame): Boolean = mutate { progress ->
        val saved = progress.activeGame
        if (saved?.id == game.id && saved.revision < game.revision) {
            progress.copy(activeGame = game) to true
        } else progress to false
    }

    suspend fun recordLevelCompletion(game: SavedGame, stars: Int): Boolean = mutate { progress ->
        if (progress.activeGame?.id != game.id) return@mutate progress to false
        val previous = progress.levels[game.level]
        val record = LevelProgressEntity(
            levelNumber = game.level,
            bestMoves = minOf(previous?.bestMoves ?: game.moves, game.moves),
            stars = maxOf(previous?.stars ?: 0, stars),
            solveCount = (previous?.solveCount ?: 0) + 1
        )
        val settings = progress.settings.copy(
            highestUnlockedLevel = maxOf(
                progress.settings.highestUnlockedLevel,
                (game.level + 1).coerceAtMost(SlidePuzzleLevels.TOTAL_LEVELS)
            ),
            totalMovesPlayed = progress.settings.totalMovesPlayed + game.moves
        )
        val wallet = if (previous == null) progress.wallet.copy(
            gold = progress.wallet.gold + FIRST_WIN_GOLD
        ) else progress.wallet
        progress.copy(
            settings = settings,
            levels = progress.levels + (game.level to record),
            wallet = wallet,
            activeGame = null
        ) to (previous == null)
    }

    suspend fun canDoubleReward(level: Int): Boolean = mutate { progress ->
        progress to (level in progress.levels && level !in progress.wallet.doubledLevels)
    }

    suspend fun grantWinAdBonus(level: Int): Boolean = mutate { progress ->
        if (level !in progress.levels || level in progress.wallet.doubledLevels) {
            return@mutate progress to false
        }
        val wallet = progress.wallet
        progress.copy(wallet = wallet.copy(
            gold = wallet.gold + AD_BONUS_GOLD,
            doubledLevels = wallet.doubledLevels + level
        )) to true
    }

    suspend fun grantHintCard() = changeWallet { it.copy(hintCards = it.hintCards + 1) }
    suspend fun useHintCard(day: Long) = changeWallet { it.useHint(day) }
    suspend fun purchase(product: StoreProduct) = changeWallet { it.buy(product) }

    suspend fun useUndoCard(game: SavedGame): Boolean = mutate { progress ->
        val saved = progress.activeGame
        if (saved?.id != game.id || saved.revision >= game.revision) return@mutate progress to false
        val wallet = progress.wallet.useUndo() ?: return@mutate progress to false
        progress.copy(wallet = wallet, activeGame = game) to true
    }

    private suspend fun changeWallet(update: (PlayerWallet) -> PlayerWallet?): Boolean =
        mutate { progress ->
            val wallet = update(progress.wallet) ?: return@mutate progress to false
            progress.copy(wallet = wallet) to true
        }

    private suspend fun <T> mutate(update: (PlayerProgress) -> Pair<PlayerProgress, T>): T =
        storage.change(update)
}

private class CloudProgressStorage(private val database: FirebaseFirestore, uid: String) : ProgressStorage {
    private val document = database.collection("slideQuestPlayers").document(uid)

    override fun observe(): Flow<PlayerProgress> = callbackFlow {
        val listener = document.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null || snapshot == null) {
                trySend(PlayerProgress())
            } else {
                trySend((snapshot.data ?: emptyMap()).toPlayerProgress()
                    .copy(connected = !snapshot.metadata.isFromCache))
            }
        }
        awaitClose { listener.remove() }
    }

    override suspend fun <T> change(update: (PlayerProgress) -> Pair<PlayerProgress, T>): T =
        database.runTransaction { transaction ->
            val before = (transaction.get(document).data ?: emptyMap()).toPlayerProgress()
            val (after, result) = update(before)
            if (before != after) transaction.set(
                document, after.toProgressFields() + ("updatedAt" to FieldValue.serverTimestamp())
            )
            result
        }.await()
}

internal fun Map<String, Any?>.toPlayerProgress(): PlayerProgress {
    val data = this
    val records = data["levels"] as? Map<*, *> ?: emptyMap<Any, Any>()
    val levels = records.mapNotNull { (key, item) ->
        val number = (key as? String)?.toIntOrNull() ?: return@mapNotNull null
        val fields = item as? Map<*, *> ?: return@mapNotNull null
        number to LevelProgressEntity(
            levelNumber = number,
            bestMoves = fields.int("bestMoves", 1),
            stars = fields.int("stars"),
            solveCount = fields.int("solveCount", 1)
        )
    }.toMap()
    return PlayerProgress(
        settings = PlayerSettingsEntity(
            preferredLanguage = data["language"] as? String ?: "ar",
            highestUnlockedLevel = data.int("highestUnlocked", 1),
            totalMovesPlayed = data.int("totalMoves"),
            selectedThemeId = data["selectedTheme"] as? String ?: "royal_gem"
        ),
        levels = levels,
        wallet = PlayerWallet(
            gold = data.int("gold"),
            gems = data.int("gems"),
            undoCards = data.int("undoCards", 1),
            hintCards = data.int("hintCards"),
            freeHintDay = (data["freeHintDay"] as? Number)?.toLong() ?: -1,
            doubledLevels = (data["doubledLevels"] as? List<*>).orEmpty()
                .mapNotNull { (it as? Number)?.toInt() }.toSet(),
            ownedThemes = (data["ownedThemes"] as? List<*>).orEmpty()
                .filterIsInstance<String>().toSet(),
            hearts = data.int("hearts", 3),
            heartAnchorMillis = (data["heartAnchor"] as? Number)?.toLong() ?: 0,
            unlimitedUntilMillis = (data["unlimitedUntil"] as? Number)?.toLong() ?: 0,
            testRemoveAds = data["testRemoveAds"] == true
        ),
        activeGame = (data["activeGame"] as? Map<*, *>)?.toSavedGame()
    )
}

private fun Map<*, *>.int(key: String, default: Int = 0): Int =
    (this[key] as? Number)?.toInt() ?: default

private fun Any?.positions(): Map<String, Int> =
    (this as? Map<*, *>)?.mapNotNull { (key, value) ->
        val id = key as? String ?: return@mapNotNull null
        val position = (value as? Number)?.toInt() ?: return@mapNotNull null
        id to position
    }?.toMap().orEmpty()

private fun Map<*, *>.toSavedGame(): SavedGame? {
    val id = this["id"] as? String ?: return null
    val level = int("level")
    if (level !in 1..SlidePuzzleLevels.TOTAL_LEVELS) return null
    return SavedGame(
        id = id,
        level = level,
        moves = int("moves"),
        positions = this["positions"].positions(),
        undoPositions = (this["undoPositions"] as? List<*>).orEmpty().map { it.positions() },
        remainingSeconds = (this["seconds"] as? Number)?.toInt(),
        revision = int("revision"),
        continued = this["continued"] == true
    )
}

internal fun PlayerProgress.toProgressFields(): Map<String, Any?> = mapOf(
    "language" to settings.preferredLanguage,
    "highestUnlocked" to settings.highestUnlockedLevel,
    "totalMoves" to settings.totalMovesPlayed,
    "selectedTheme" to settings.selectedThemeId,
    "gold" to wallet.gold,
    "gems" to wallet.gems,
    "undoCards" to wallet.undoCards,
    "hintCards" to wallet.hintCards,
    "freeHintDay" to wallet.freeHintDay,
    "doubledLevels" to wallet.doubledLevels.toList(),
    "ownedThemes" to wallet.ownedThemes.toList(),
    "hearts" to wallet.hearts,
    "heartAnchor" to wallet.heartAnchorMillis,
    "unlimitedUntil" to wallet.unlimitedUntilMillis,
    "testRemoveAds" to wallet.testRemoveAds,
    "levels" to levels.mapKeys { it.key.toString() }.mapValues { (_, level) ->
        mapOf("bestMoves" to level.bestMoves, "stars" to level.stars, "solveCount" to level.solveCount)
    },
    "activeGame" to activeGame?.let { game ->
        mapOf(
            "id" to game.id,
            "level" to game.level,
            "moves" to game.moves,
            "positions" to game.positions,
            "undoPositions" to game.undoPositions,
            "seconds" to game.remainingSeconds,
            "revision" to game.revision,
            "continued" to game.continued
        )
    }
)
