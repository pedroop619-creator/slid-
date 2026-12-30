package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SlideProgressRepository
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerSettingsEntity
import com.example.engine.PuzzleBlock
import com.example.engine.PuzzleLevel
import com.example.engine.PuzzleMove
import com.example.engine.SlidePuzzleEngine
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.LocalRewardedAdPreviewManager
import com.example.monetization.RewardedAdManager
import com.example.monetization.RewardedAdUiState
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LocalProgressState(
    val settings: PlayerSettingsEntity = PlayerSettingsEntity(),
    val levels: Map<Int, LevelProgressEntity> = emptyMap(),
    val isLoaded: Boolean = false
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
    val freeHintAvailable: Boolean = true,
    val remainingSeconds: Int? = null,
    val isTimeExpired: Boolean = false,
    val isSolved: Boolean = false,
    val earnedStars: Int = 0,
    val isNewBest: Boolean = false
)

class SlideQuestViewModel(
    private val repository: SlideProgressRepository,
    private val rewardedAdManager: RewardedAdManager = LocalRewardedAdPreviewManager()
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.ARABIC)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedWorldId = MutableStateFlow(1)
    val selectedWorldId: StateFlow<Int> = _selectedWorldId.asStateFlow()

    private val _puzzleState = MutableStateFlow(ActivePuzzleState())
    val puzzleState: StateFlow<ActivePuzzleState> = _puzzleState.asStateFlow()

    private val _rewardedAdState = MutableStateFlow(RewardedAdUiState())
    val rewardedAdState: StateFlow<RewardedAdUiState> = _rewardedAdState.asStateFlow()

    private val _selectedTheme = MutableStateFlow(BoardThemes.RoyalGem)
    val selectedTheme: StateFlow<BoardTheme> = _selectedTheme.asStateFlow()

    private val _isThemeStudioOpen = MutableStateFlow(false)
    val isThemeStudioOpen: StateFlow<Boolean> = _isThemeStudioOpen.asStateFlow()

    private var hasSyncedInitialSettings = false
    private val freeHintsUsedLevels = mutableSetOf<Int>()
    private var timerJob: Job? = null
    private var adCountdownJob: Job? = null

    val localProgress: StateFlow<LocalProgressState> = combine(
        repository.observeSettings(),
        repository.observeLevelProgress()
    ) { settings, levelsMap ->
        val totalStars = levelsMap.values.sumOf { it.stars }
        if (!hasSyncedInitialSettings) {
            hasSyncedInitialSettings = true
            _language.value = AppLanguage.fromCode(settings.preferredLanguage)
            val savedTheme = BoardThemes.byId(settings.selectedThemeId)
            _selectedTheme.value = if (savedTheme.isUnlocked(totalStars)) savedTheme else BoardThemes.RoyalGem
        }
        LocalProgressState(
            settings = settings,
            levels = levelsMap,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = LocalProgressState()
    )

    fun selectWorld(worldId: Int) {
        _selectedWorldId.value = worldId.coerceIn(1, SlidePuzzleLevels.worlds.size)
    }

    fun openLevel(levelNumber: Int) {
        stopTimer()
        cancelAdFlow()

        val level = SlidePuzzleLevels.getLevel(levelNumber)
        _selectedWorldId.value = level.worldId
        _puzzleState.value = ActivePuzzleState(
            level = level,
            blocks = level.blocks,
            moves = 0,
            undoStack = emptyList(),
            activeHint = null,
            isComputingHint = false,
            freeHintAvailable = !freeHintsUsedLevels.contains(level.number),
            remainingSeconds = level.timeLimitSeconds,
            isTimeExpired = false,
            isSolved = false,
            earnedStars = 0,
            isNewBest = false
        )
        _screen.value = AppScreen.Game(level.number)

        if (level.isTimed) {
            startLevelTimer()
        }
    }

    fun exitToHome() {
        stopTimer()
        cancelAdFlow()
        _screen.value = AppScreen.Home
    }

    private fun startLevelTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _puzzleState.value
                if (current.isSolved || current.isTimeExpired) break
                // Pause level countdown while player is watching a Rewarded Ad or browsing 3D themes
                if (_rewardedAdState.value.isVisible || _isThemeStudioOpen.value) continue

                val left = current.remainingSeconds ?: break
                val nextLeft = (left - 1).coerceAtLeast(0)
                _puzzleState.update { state ->
                    state.copy(
                        remainingSeconds = nextLeft,
                        isTimeExpired = nextLeft == 0
                    )
                }
                if (nextLeft == 0) break
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun onBlockMoved(blockId: String, targetPos: Int) {
        val current = _puzzleState.value
        if (current.isSolved || current.isTimeExpired) return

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
            isNewBest = isNewBest
        )

        if (solved) {
            viewModelScope.launch {
                repository.recordLevelCompletion(
                    levelNumber = current.level.number,
                    moves = newMoves,
                    stars = stars
                )
            }
        }
    }

    fun undoMove() {
        val current = _puzzleState.value
        if (current.isSolved || current.isTimeExpired || current.undoStack.isEmpty()) return
        val previousBlocks = current.undoStack.last()
        _puzzleState.value = current.copy(
            blocks = previousBlocks,
            moves = (current.moves - 1).coerceAtLeast(0),
            undoStack = current.undoStack.dropLast(1),
            activeHint = null
        )
    }

    fun restartLevel() {
        openLevel(_puzzleState.value.level.number)
    }

    /**
     * Grants 1 free hint per level, then routes subsequent hint requests through
     * the decoupled RewardedAdManager flow ("Watch Ad for Hint").
     */
    fun onHintClicked() {
        val current = _puzzleState.value
        if (current.isSolved || current.isTimeExpired || current.isComputingHint) return

        if (current.freeHintAvailable) {
            freeHintsUsedLevels.add(current.level.number)
            _puzzleState.update { it.copy(freeHintAvailable = false) }
            revealOptimalHint()
        } else if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow()
        }
    }

    private fun startRewardedAdFlow() {
        cancelAdFlow()
        val duration = rewardedAdManager.rewardDurationSeconds.coerceAtLeast(3)
        _rewardedAdState.value = RewardedAdUiState(
            isVisible = true,
            remainingSeconds = duration,
            totalSeconds = duration,
            canClaimReward = false
        )
        adCountdownJob = viewModelScope.launch {
            var left = duration
            while (left > 0) {
                delay(1000L)
                left--
                _rewardedAdState.update {
                    it.copy(
                        remainingSeconds = left,
                        canClaimReward = left == 0
                    )
                }
            }
        }
    }

    fun claimRewardedAdHint() {
        if (!_rewardedAdState.value.canClaimReward) return
        cancelAdFlow()
        revealOptimalHint()
    }

    fun dismissRewardedAd() {
        cancelAdFlow()
    }

    private fun cancelAdFlow() {
        adCountdownJob?.cancel()
        adCountdownJob = null
        _rewardedAdState.value = RewardedAdUiState()
    }

    private fun revealOptimalHint() {
        val current = _puzzleState.value
        if (current.isSolved || current.isTimeExpired) return
        val snapshotBlocks = current.blocks
        _puzzleState.update { it.copy(isComputingHint = true) }

        viewModelScope.launch {
            val hintMove = withContext(Dispatchers.Default) {
                SlidePuzzleEngine.findOptimalHint(snapshotBlocks)
            }
            _puzzleState.update { state ->
                if (state.blocks == snapshotBlocks && !state.isSolved && !state.isTimeExpired) {
                    state.copy(activeHint = hintMove, isComputingHint = false)
                } else {
                    state.copy(isComputingHint = false)
                }
            }
        }
    }

    fun openThemeStudio() {
        _isThemeStudioOpen.value = true
    }

    fun closeThemeStudio() {
        _isThemeStudioOpen.value = false
    }

    fun selectTheme(theme: BoardTheme) {
        val totalStars = localProgress.value.levels.values.sumOf { it.stars }
        if (!theme.isUnlocked(totalStars)) return
        hasSyncedInitialSettings = true
        _selectedTheme.value = theme
        viewModelScope.launch {
            repository.updateSelectedTheme(theme.id)
        }
    }

    fun toggleLanguage() {
        val nextLanguage = if (_language.value == AppLanguage.ARABIC) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.ARABIC
        }
        hasSyncedInitialSettings = true
        _language.value = nextLanguage
        viewModelScope.launch {
            repository.updatePreferredLanguage(nextLanguage)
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
        cancelAdFlow()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
