package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SlideProgressRepository
import com.example.data.SavedGame
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerSettingsEntity
import com.example.engine.PuzzleBlock
import com.example.engine.PuzzleLevel
import com.example.engine.PuzzleMove
import com.example.engine.SlidePuzzleEngine
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.RewardedAdManager
import com.example.monetization.PlayerWallet
import com.example.monetization.remainingMoves
import com.example.monetization.StoreProduct
import com.example.monetization.utcDay
import com.example.engine.Orientation
import java.util.UUID
import kotlinx.coroutines.CancellationException
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LocalProgressState(
    val settings: PlayerSettingsEntity = PlayerSettingsEntity(),
    val levels: Map<Int, LevelProgressEntity> = emptyMap(),
    val isLoaded: Boolean = false,
    val wallet: PlayerWallet = PlayerWallet()
)

sealed interface AppScreen {
    data object Home : AppScreen
    data class Game(val levelNumber: Int) : AppScreen
}

data class ActivePuzzleState(
    val level: PuzzleLevel = SlidePuzzleLevels.getLevel(1),
    val blocks: List<PuzzleBlock> = SlidePuzzleLevels.getLevel(1).blocks,
    val moves: Int = 0,
    val undoStack: List<List<PuzzleBlock>> = emptyList(),
    val activeHint: PuzzleMove? = null,
    val isComputingHint: Boolean = false,
    val remainingSeconds: Int? = null,
    val isTimeExpired: Boolean = false,
    val isSolved: Boolean = false,
    val earnedStars: Int = 0,
    val isNewBest: Boolean = false,
    val id: String = "",
    val revision: Int = 0,
    val firstWin: Boolean = false,
    val doubled: Boolean = false,
    val resultSaved: Boolean = false,
    val continued: Boolean = false
) {
    val movesLeft: Int get() = remainingMoves(level.moveLimit, moves, continued)
    val outOfMoves: Boolean get() = movesLeft == 0 && !isSolved
    val isOver: Boolean get() = isTimeExpired || outOfMoves || isSolved
}

class SlideQuestViewModel(
    private val repository: SlideProgressRepository,
    private val rewardedAdManager: RewardedAdManager,
    private val localMode: Boolean
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.ARABIC)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedWorldId = MutableStateFlow(1)
    val selectedWorldId: StateFlow<Int> = _selectedWorldId.asStateFlow()

    private val _puzzleState = MutableStateFlow(ActivePuzzleState())
    val puzzleState: StateFlow<ActivePuzzleState> = _puzzleState.asStateFlow()

    private val _selectedTheme = MutableStateFlow(BoardThemes.RoyalGem)
    val selectedTheme: StateFlow<BoardTheme> = _selectedTheme.asStateFlow()

    private val _isThemeStudioOpen = MutableStateFlow(false)
    val isThemeStudioOpen: StateFlow<Boolean> = _isThemeStudioOpen.asStateFlow()

    private val _progress = MutableStateFlow(LocalProgressState())
    val localProgress = _progress.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    private var didRestore = false
    private var timerJob: Job? = null
    private var checkpointJob: Job? = null
    private var resultShownWithAd = false

    init {
        viewModelScope.launch {
            repository.observeProgress().collect { progress ->
                if (!progress.connected) {
                    _progress.update { it.copy(isLoaded = false) }
                    return@collect
                }
                _progress.value = LocalProgressState(progress.settings, progress.levels, true, progress.wallet)
                _language.value = AppLanguage.fromCode(progress.settings.preferredLanguage)
                _selectedTheme.value = BoardThemes.byId(progress.settings.selectedThemeId)
                if (!didRestore) {
                    didRestore = true
                    progress.activeGame?.let(::restoreGame)
                }
            }
        }
    }

    fun selectWorld(worldId: Int) {
        _selectedWorldId.value = worldId.coerceIn(1, SlidePuzzleLevels.worlds.size)
    }

    fun openLevel(levelNumber: Int) = openLevel(levelNumber, null)

    private fun openLevel(levelNumber: Int, failedAttemptId: String?) {
        if (levelNumber !in 1..highestUnlockedLevel(localProgress.value)) return
        val level = SlidePuzzleLevels.getLevel(levelNumber)
        val next = ActivePuzzleState(
            level = level,
            blocks = level.blocks,
            remainingSeconds = level.timeLimitSeconds,
            id = UUID.randomUUID().toString()
        )
        launchAction {
            if (repository.startGame(next.toSave(), failedAttemptId)) {
                activateGame(next)
            } else notify("No hearts or the saved attempt changed. Check the store and try again.", "لا توجد قلوب أو تغيّرت المحاولة المحفوظة. تحقّق من المتجر وحاول مجددًا.")
        }
    }

    private fun activateGame(game: ActivePuzzleState) {
        stopTimer()
        checkpointJob?.cancel()
        resultShownWithAd = false
        _selectedWorldId.value = game.level.worldId
        _puzzleState.value = game
        _screen.value = AppScreen.Game(game.level.number)
        if (game.level.isTimed && !game.isOver) startLevelTimer()
    }

    private fun restoreGame(saved: SavedGame) {
        val level = SlidePuzzleLevels.getLevel(saved.level)
        val initial = level.blocks
        fun board(positions: Map<String, Int>): List<PuzzleBlock> = initial.map { block ->
            val position = positions[block.id] ?: return@map block
            if (block.orientation == Orientation.HORIZONTAL) block.copy(col = position)
            else block.copy(row = position)
        }
        val blocks = board(saved.positions)
        val solved = SlidePuzzleEngine.isSolved(blocks)
        activateGame(ActivePuzzleState(
            level = level,
            blocks = blocks,
            moves = saved.moves,
            undoStack = saved.undoPositions.map(::board),
            remainingSeconds = saved.remainingSeconds,
            isTimeExpired = saved.remainingSeconds == 0,
            isSolved = solved,
            earnedStars = if (solved) SlidePuzzleEngine.computeStars(saved.moves, level.parMoves) else 0,
            id = saved.id,
            revision = saved.revision,
            continued = saved.continued
        ))
        if (solved) saveWin()
    }

    fun exitToHome() {
        if (_busy.value || rewardedAdManager.showing.value) return
        val current = _puzzleState.value
        if (current.isSolved && !current.resultSaved) return
        val leave = {
            stopTimer()
            _screen.value = AppScreen.Home
        }
        if (current.isSolved) {
            rewardedAdManager.showBetweenLevels(current.level.number, resultShownWithAd || _progress.value.wallet.testRemoveAds, leave)
        } else {
            checkpointJob?.cancel()
            launchAction {
                repository.checkpoint(current.toSave())
                leave()
            }
        }
    }

    fun advanceLevel() {
        val current = _puzzleState.value
        if (!current.resultSaved || _busy.value || rewardedAdManager.showing.value) return
        rewardedAdManager.showBetweenLevels(current.level.number, resultShownWithAd || _progress.value.wallet.testRemoveAds) {
            openLevel(current.level.number + 1)
        }
    }

    private fun startLevelTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _puzzleState.value
                if (current.isOver) break
                if (rewardedAdManager.showing.value || _isThemeStudioOpen.value ||
                    !_progress.value.isLoaded || _busy.value) continue

                val left = current.remainingSeconds ?: break
                val nextLeft = (left - 1).coerceAtLeast(0)
                _puzzleState.update { state ->
                    state.copy(
                        remainingSeconds = nextLeft,
                        isTimeExpired = nextLeft == 0,
                        revision = state.revision + 1
                    )
                }
                if (nextLeft == 0) {
                    scheduleCheckpoint()
                    break
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun onBlockMoved(blockId: String, targetPos: Int) {
        val current = _puzzleState.value
        if (current.isOver || _busy.value || !_progress.value.isLoaded || rewardedAdManager.showing.value) return

        val (updatedBlocks, move) = SlidePuzzleEngine.moveBlock(current.blocks, blockId, targetPos)
        if (move == null) return

        val newMoves = current.moves + 1
        val solved = SlidePuzzleEngine.isSolved(updatedBlocks)
        val stars = if (solved) SlidePuzzleEngine.computeStars(newMoves, current.level.parMoves) else 0

        val existingRecord = localProgress.value.levels[current.level.number]
        val isNewBest = solved && (
            existingRecord == null ||
                existingRecord.bestMoves <= 0 ||
                newMoves < existingRecord.bestMoves
            )

        if (solved) {
            stopTimer()
        }

        _puzzleState.value = current.copy(
            blocks = updatedBlocks,
            moves = newMoves,
            undoStack = (current.undoStack + listOf(current.blocks)).takeLast(120),
            activeHint = null,
            isSolved = solved,
            earnedStars = stars,
            isNewBest = isNewBest,
            revision = current.revision + 1
        )

        if (solved) saveWin() else {
            if (_puzzleState.value.outOfMoves) stopTimer()
            scheduleCheckpoint()
        }
    }

    fun saveWin() {
        val current = _puzzleState.value
        if (!current.isSolved || current.resultSaved) return
        checkpointJob?.cancel()
        launchAction {
            val firstWin = repository.recordLevelCompletion(current.toSave(), current.earnedStars)
            _puzzleState.update { it.copy(firstWin = firstWin, resultSaved = true) }
        }
    }

    fun undoMove() {
        val current = _puzzleState.value
        if (current.isOver || current.undoStack.isEmpty() || rewardedAdManager.showing.value) return
        val next = current.copy(
            blocks = current.undoStack.last(),
            undoStack = current.undoStack.dropLast(1),
            activeHint = null,
            revision = current.revision + 1
        )
        launchAction {
            if (repository.useUndoCard(next.toSave())) {
                _puzzleState.value = next
            }
            else notify("No undo card available.", "لا توجد بطاقة تراجع.")
        }
    }

    fun restartLevel() {
        if (rewardedAdManager.showing.value) return
        val current = _puzzleState.value
        val failedId = current.id.takeIf { current.outOfMoves || current.isTimeExpired }
        if (current.isSolved) {
            rewardedAdManager.showBetweenLevels(current.level.number,
                resultShownWithAd || _progress.value.wallet.testRemoveAds
            ) { openLevel(current.level.number) }
        } else openLevel(current.level.number, failedId)
    }

    fun continueWithGold() {
        val current = _puzzleState.value
        if (!current.outOfMoves || current.isTimeExpired || current.continued) return
        val next = current.copy(continued = true, revision = current.revision + 1)
        checkpointJob?.cancel()
        launchAction {
            if (repository.continueGame(next.toSave())) {
                _puzzleState.value = next
                if (next.level.isTimed) startLevelTimer()
            } else notify("Continue unavailable. Check your gold and connection.", "المتابعة غير متاحة. تحقّق من رصيد الذهب والاتصال.")
        }
    }

    fun refillHearts() {
        launchAction {
            if (!repository.refillHearts()) notify("Heart refill unavailable.", "تعبئة القلوب غير متاحة.")
        }
    }

    fun activateTestBundle() {
        if (!com.example.BuildConfig.DEBUG) return
        launchAction { repository.grantTestBundle() }
    }

    fun onHintClicked() {
        val board = _puzzleState.value
        if (board.isOver || board.isComputingHint || rewardedAdManager.showing.value) return
        if (_progress.value.wallet.availableHints(utcDay()) > 0) {
            revealOptimalHint()
        } else {
            watchRewarded {
                repository.grantHintCard()
                notify("Hint card added. Tap Hint to use it.", "أُضيفت بطاقة تلميح. اضغط التلميح لاستخدامها.")
            }
        }
    }

    fun doubleReward() {
        val state = _puzzleState.value
        if (!state.resultSaved || !state.firstWin || state.doubled) return
        watchRewarded {
            if (repository.grantWinAdBonus(state.level.number)) {
                _puzzleState.update { it.copy(doubled = true) }
            }
        }
    }

    fun watchForHintCard() {
        watchRewarded {
            repository.grantHintCard()
            notify("Hint card added.", "أُضيفت بطاقة تلميح.")
        }
    }

    private fun watchRewarded(reward: suspend () -> Unit) {
        if (_busy.value || !_progress.value.isLoaded || rewardedAdManager.showing.value) return
        val started = rewardedAdManager.showRewarded { earned ->
            resultShownWithAd = true
            if (earned) {
                launchAction(requireConnection = false) { reward() }
            }
        }
        if (!started) notify("Ad unavailable. Try again later.", "الإعلان غير متاح الآن. حاول لاحقًا.")
    }

    private fun scheduleCheckpoint() {
        checkpointJob?.cancel()
        checkpointJob = viewModelScope.launch {
            delay(450)
            try {
                val state = _puzzleState.value
                if (!repository.checkpoint(state.toSave())) {
                    notify("This attempt changed on another device. Reopen the level to continue.", "تغيّرت المحاولة على جهاز آخر. أعد فتح المرحلة للمتابعة.")
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (localMode) notify("Could not save on this phone.", "تعذّر حفظ التقدّم على هذا الهاتف.")
                else notify("Cloud save failed. Check your connection.", "تعذّر الحفظ السحابي. تحقّق من الاتصال.")
            }
        }
    }

    private fun ActivePuzzleState.toSave() = SavedGame(
        id = id,
        level = level.number,
        moves = moves,
        positions = blocks.toPositions(),
        undoPositions = undoStack.takeLast(30).map { it.toPositions() },
        remainingSeconds = remainingSeconds,
        revision = revision,
        continued = continued
    )

    private fun List<PuzzleBlock>.toPositions(): Map<String, Int> = associate { block ->
        block.id to if (block.orientation == Orientation.HORIZONTAL) block.col else block.row
    }

    private fun revealOptimalHint() {
        val current = _puzzleState.value
        if (current.isOver || _busy.value) return
        launchAction {
            _puzzleState.update { it.copy(isComputingHint = true) }
            try {
                val hint = withContext(Dispatchers.Default) {
                    SlidePuzzleEngine.findOptimalHint(current.blocks)
                }
                if (hint == null) {
                    notify("No useful hint is available for this board.", "لا يوجد تلميح مفيد لهذه اللوحة.")
                } else if (repository.useHintCard(utcDay())) {
                    _puzzleState.update { it.copy(activeHint = hint) }
                } else {
                    notify("No hint card available.", "لا توجد بطاقة تلميح.")
                }
            } finally {
                _puzzleState.update { it.copy(isComputingHint = false) }
            }
        }
    }

    fun openThemeStudio() {
        _isThemeStudioOpen.value = true
    }

    fun closeThemeStudio() {
        _isThemeStudioOpen.value = false
    }

    fun selectTheme(theme: BoardTheme, purchase: Boolean = false) {
        launchAction {
            if (!repository.equipTheme(theme.id, purchase)) {
                notify("Not enough gold to unlock this theme.", "الذهب غير كافٍ لفتح هذا المظهر.")
            }
        }
    }

    fun buyProduct(product: StoreProduct) {
        launchAction {
            if (!repository.purchase(product)) notify("Insufficient balance.", "الرصيد غير كافٍ.")
        }
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
        launchAction { repository.updatePreferredLanguage(next) }
    }

    fun dismissMessage() {
        _message.value = null
    }

    private fun notify(en: String, ar: String) {
        _message.value = if (_language.value == AppLanguage.ARABIC) ar else en
    }

    private fun launchAction(requireConnection: Boolean = true, action: suspend () -> Unit) {
        if (_busy.value) return
        if (requireConnection && !_progress.value.isLoaded) {
            if (localMode) notify("Could not load saved progress on this phone.", "تعذّر تحميل التقدّم المحفوظ على هذا الهاتف.")
            else notify("Reconnect to save your progress.", "أعد الاتصال لحفظ تقدّمك.")
            return
        }
        _busy.value = true
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (localMode) notify("Local save failed. Try again.", "تعذّر الحفظ المحلي. حاول مجددًا.")
                else notify("Cloud request failed. Try again.", "تعذّر الطلب السحابي. حاول مجددًا.")
            } finally {
                _busy.value = false
            }
        }
    }

    fun highestUnlockedLevel(progress: LocalProgressState): Int {
        val fromSettings = progress.settings.highestUnlockedLevel
        val fromCompleted = (progress.levels.keys.maxOrNull() ?: 0) + 1
        return maxOf(1, fromSettings, fromCompleted).coerceAtMost(SlidePuzzleLevels.TOTAL_LEVELS)
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        checkpointJob?.cancel()
    }

}
