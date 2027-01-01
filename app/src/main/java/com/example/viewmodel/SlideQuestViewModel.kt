package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicTrack
import com.example.audio.SlideAudioEngine
import com.example.audio.SoundEffect
import com.example.data.SlideProgressRepository
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerSettingsEntity
import com.example.engine.PuzzleBlock
import com.example.engine.PuzzleLevel
import com.example.engine.PuzzleMove
import com.example.engine.SlidePuzzleEngine
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.AdRewardType
import com.example.monetization.HeartsRegenStatus
import com.example.monetization.InterstitialAdUiState
import com.example.monetization.InterstitialReason
import com.example.monetization.LocalRewardedAdPreviewManager
import com.example.monetization.RewardedAdManager
import com.example.monetization.RewardedAdUiState
import com.example.monetization.ShopCatalog
import com.example.monetization.ShopItemId
import com.example.monetization.ShopShortfallOffer
import com.example.monetization.ShopTab
import com.example.monetization.SmartAdOfferEngine
import com.example.monetization.UsdBundleId
import com.example.monetization.WheelSegment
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
import kotlin.random.Random

data class LocalProgressState(
    val settings: PlayerSettingsEntity = PlayerSettingsEntity(),
    val levels: Map<Int, LevelProgressEntity> = emptyMap(),
    val isLoaded: Boolean = false
)

sealed interface AppScreen {
    val depth: Int

    data object Home : AppScreen {
        override val depth: Int = 0
    }

    data object Worlds : AppScreen {
        override val depth: Int = 1
    }

    data class WorldPath(val worldId: Int) : AppScreen {
        override val depth: Int = 2
    }

    data class Game(val levelNumber: Int) : AppScreen {
        override val depth: Int = 3
    }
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
    val totalTimeSeconds: Int? = null,
    val isTimeExpired: Boolean = false,
    val lostHeartOnTimeUp: Boolean = false,
    val streakProtected: Boolean = false,
    val isSolved: Boolean = false,
    val isRewardFinalized: Boolean = false,
    val earnedStars: Int = 0,
    val earnedCoins: Int = 0,
    val coinsDoubled: Boolean = false,
    val piggyDeposited: Int = 0,
    val winStreakAfterSolve: Int = 0,
    val isNewBest: Boolean = false
)

data class ShopUiState(
    val isOpen: Boolean = false,
    val activeTab: ShopTab = ShopTab.BUNDLES,
    val feedbackMessageKey: ShopFeedback? = null,
    val shortfallOffer: ShopShortfallOffer? = null
)

enum class ShopFeedback {
    PURCHASE_SUCCESS,
    BUNDLE_SUCCESS,
    NOT_ENOUGH_COINS,
    HEARTS_ALREADY_FULL
}

data class DailyWheelUiState(
    val isOpen: Boolean = false,
    val isSpinning: Boolean = false,
    val spinNonce: Int = 0,
    val targetSegmentIndex: Int = 0,
    val lastWonSegment: WheelSegment? = null
)

data class MilestoneChestUiState(
    val isOpen: Boolean = false,
    val milestoneLevel: Int = 10,
    val claimedDoubled: Boolean? = null
)

class SlideQuestViewModel(
    private val repository: SlideProgressRepository,
    private val rewardedAdManager: RewardedAdManager = LocalRewardedAdPreviewManager(),
    private val audioEngine: SlideAudioEngine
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

    private val _interstitialAdState = MutableStateFlow(InterstitialAdUiState())
    val interstitialAdState: StateFlow<InterstitialAdUiState> = _interstitialAdState.asStateFlow()

    private val _selectedTheme = MutableStateFlow(BoardThemes.RoyalGem)
    val selectedTheme: StateFlow<BoardTheme> = _selectedTheme.asStateFlow()

    private val _shopState = MutableStateFlow(ShopUiState())
    val shopState: StateFlow<ShopUiState> = _shopState.asStateFlow()

    private val _showOutOfHeartsDialog = MutableStateFlow(false)
    val showOutOfHeartsDialog: StateFlow<Boolean> = _showOutOfHeartsDialog.asStateFlow()

    private val _showPiggyBankDialog = MutableStateFlow(false)
    val showPiggyBankDialog: StateFlow<Boolean> = _showPiggyBankDialog.asStateFlow()

    private val _showStarterOfferDialog = MutableStateFlow(false)
    val showStarterOfferDialog: StateFlow<Boolean> = _showStarterOfferDialog.asStateFlow()

    private val _dailyWheelState = MutableStateFlow(DailyWheelUiState())
    val dailyWheelState: StateFlow<DailyWheelUiState> = _dailyWheelState.asStateFlow()

    private val _milestoneChestState = MutableStateFlow(MilestoneChestUiState())
    val milestoneChestState: StateFlow<MilestoneChestUiState> = _milestoneChestState.asStateFlow()

    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

    private val _heartsStatus = MutableStateFlow(
        HeartsRegenStatus(
            hearts = PlayerSettingsEntity.MAX_HEARTS,
            secondsToNextHeart = null,
            nextAnchorMillis = 0L,
            unlimitedRemainingSeconds = null
        )
    )
    val heartsStatus: StateFlow<HeartsRegenStatus> = _heartsStatus.asStateFlow()

    private val _authoritativeCoins = MutableStateFlow(PlayerSettingsEntity.STARTING_COINS)
    val authoritativeCoins: StateFlow<Int> = _authoritativeCoins.asStateFlow()

    private val _isCoinsReady = MutableStateFlow(false)
    val isCoinsReady: StateFlow<Boolean> = _isCoinsReady.asStateFlow()

    @Volatile
    private var isVictoryRewardSettling = false

    private var hasSyncedInitialSettings = false
    private val freeHintsUsedLevels = mutableSetOf<Int>()
    private var timerJob: Job? = null
    private var adCountdownJob: Job? = null
    private var interstitialJob: Job? = null
    private var pendingInterstitialReason: InterstitialReason? = null
    private var pendingAfterInterstitialAction: (() -> Unit)? = null

    val localProgress: StateFlow<LocalProgressState> = combine(
        repository.observeSettings(),
        repository.observeLevelProgress()
    ) { settings, levelsMap ->
        val totalStars = levelsMap.values.sumOf { it.stars }
        val purchasedIds = settings.purchasedThemesSet()
        if (!hasSyncedInitialSettings) {
            hasSyncedInitialSettings = true
            _language.value = AppLanguage.fromCode(settings.preferredLanguage)
            _musicEnabled.value = settings.musicEnabled
            _sfxEnabled.value = settings.sfxEnabled
            audioEngine.setAudioSettings(settings.musicEnabled, settings.sfxEnabled)
            val savedTheme = BoardThemes.byId(settings.selectedThemeId)
            _selectedTheme.value = if (ShopCatalog.isThemeUnlocked(savedTheme, totalStars, purchasedIds)) {
                savedTheme
            } else {
                BoardThemes.RoyalGem
            }
        }
        // Single source of truth for Coins HUD: never emit stale/intermediate values during victory settlement.
        if (!isVictoryRewardSettling) {
            _authoritativeCoins.value = settings.coins
            _isCoinsReady.value = true
        }
        val status = ShopCatalog.computeHeartsStatus(
            storedHearts = settings.hearts,
            lastRegenMillis = settings.lastHeartRegenMillis,
            nowMillis = System.currentTimeMillis(),
            unlimitedUntilMillis = settings.unlimitedHeartsUntilMillis
        )
        _heartsStatus.value = status
        LocalProgressState(
            settings = settings,
            levels = levelsMap,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LocalProgressState()
    )

    init {
        startHeartRegenTicker()
        audioEngine.setTrack(MusicTrack.MENU)
    }

    private fun startHeartRegenTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val settings = localProgress.value.settings
                val now = System.currentTimeMillis()
                val computed = ShopCatalog.computeHeartsStatus(
                    storedHearts = settings.hearts,
                    lastRegenMillis = settings.lastHeartRegenMillis,
                    nowMillis = now,
                    unlimitedUntilMillis = settings.unlimitedHeartsUntilMillis
                )
                val prevHearts = _heartsStatus.value.hearts
                _heartsStatus.value = computed
                if (!computed.isUnlimited && computed.hearts > settings.hearts) {
                    repository.syncRegeneratedHearts(now)
                    if (computed.hearts > prevHearts) {
                        audioEngine.playSfx(SoundEffect.HEART_REFILL)
                    }
                }
            }
        }
    }

    fun setTutorialPlaying(playing: Boolean) {
        audioEngine.setTutorialPlaying(playing)
    }

    fun onAppForegroundChanged(inForeground: Boolean) {
        audioEngine.setAppInForeground(inForeground)
        if (inForeground) {
            viewModelScope.launch {
                repository.syncRegeneratedHearts()
            }
        }
    }

    fun toggleMusic() {
        val next = !_musicEnabled.value
        _musicEnabled.value = next
        hasSyncedInitialSettings = true
        audioEngine.setAudioSettings(next, _sfxEnabled.value)
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        viewModelScope.launch {
            repository.updateAudioSettings(next, _sfxEnabled.value)
        }
    }

    fun toggleSfx() {
        val next = !_sfxEnabled.value
        _sfxEnabled.value = next
        hasSyncedInitialSettings = true
        audioEngine.setAudioSettings(_musicEnabled.value, next)
        if (next) {
            audioEngine.playSfx(SoundEffect.UI_CLICK)
        }
        viewModelScope.launch {
            repository.updateAudioSettings(_musicEnabled.value, next)
        }
    }

    // -------------------------------------------------------------------------
    // Home, world islands, world path, and puzzle navigation
    // -------------------------------------------------------------------------

    fun openWorlds() {
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        val unlockedLevel = highestUnlockedLevel(localProgress.value)
        val unlockedWorld = SlidePuzzleLevels.getLevel(unlockedLevel).worldId
        _selectedWorldId.value = unlockedWorld
        _screen.value = AppScreen.Worlds
        audioEngine.setTrack(MusicTrack.MENU)
    }

    fun backToHome() {
        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _screen.value = AppScreen.Home
        audioEngine.setTrack(MusicTrack.MENU)
    }

    fun openWorld(worldId: Int) {
        if (_screen.value != AppScreen.Worlds) return
        val world = SlidePuzzleLevels.unlockedWorlds(localProgress.value.levels.keys)
            .firstOrNull { it.id == worldId } ?: return
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        _selectedWorldId.value = world.id
        _screen.value = AppScreen.WorldPath(world.id)
    }

    fun backToWorldMap() {
        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _screen.value = AppScreen.Worlds
        audioEngine.setTrack(MusicTrack.MENU)
    }

    fun advanceAfterVictory() {
        val game = _screen.value as? AppScreen.Game ?: return
        val current = _puzzleState.value
        if (!current.isSolved || !current.isRewardFinalized || game.levelNumber != current.level.number) return
        val world = SlidePuzzleLevels.getWorld(current.level.worldId)
        if (game.levelNumber < world.endLevel) {
            openLevel(game.levelNumber + 1)
        } else if (game.levelNumber < SlidePuzzleLevels.TOTAL_LEVELS) {
            leavePuzzle(AppScreen.Worlds)
        }
    }

    fun openLevel(levelNumber: Int) {
        if (levelNumber !in 1..SlidePuzzleLevels.TOTAL_LEVELS) return
        val level = SlidePuzzleLevels.getLevel(levelNumber)
        val progress = localProgress.value
        if (SlidePuzzleLevels.unlockedWorlds(progress.levels.keys).none { it.id == level.worldId }) return
        val current = _puzzleState.value
        val advancingFromCommittedWin = _screen.value == AppScreen.Game(levelNumber - 1) &&
            current.isSolved && current.isRewardFinalized && current.level.worldId == level.worldId
        if (levelNumber > highestUnlockedLevel(progress) && !advancingFromCommittedWin) return
        val currentHearts = _heartsStatus.value
        if (!currentHearts.isUnlimited && currentHearts.hearts <= 0) {
            audioEngine.playSfx(SoundEffect.TIME_UP)
            _showOutOfHeartsDialog.value = true
            return
        }

        // If transitioning from a won level with a queued AdMob Interstitial, show it first!
        val queuedReason = pendingInterstitialReason
        if (queuedReason != null && !localProgress.value.settings.adsRemoved) {
            pendingInterstitialReason = null
            showInterstitialThen(queuedReason) { launchLevelInternal(levelNumber) }
            return
        }

        launchLevelInternal(levelNumber)
    }

    private fun launchLevelInternal(levelNumber: Int) {
        stopTimer()
        cancelAdFlow()
        _showOutOfHeartsDialog.value = false
        audioEngine.playSfx(SoundEffect.UI_CLICK)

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
            totalTimeSeconds = level.timeLimitSeconds,
            isTimeExpired = false,
            lostHeartOnTimeUp = false,
            streakProtected = false,
            isSolved = false,
            isRewardFinalized = false,
            earnedStars = 0,
            earnedCoins = 0,
            coinsDoubled = false,
            piggyDeposited = 0,
            winStreakAfterSolve = localProgress.value.settings.winStreak,
            isNewBest = false
        )
        _screen.value = AppScreen.Game(level.number)
        audioEngine.setTrack(MusicTrack.GAMEPLAY)

        if (level.isTimed) {
            startLevelTimer()
        }
    }

    fun exitToWorldPath() {
        leavePuzzle(AppScreen.WorldPath(_puzzleState.value.level.worldId))
    }

    private fun leavePuzzle(destination: AppScreen) {
        val currentPuzzle = _puzzleState.value
        if (currentPuzzle.isTimeExpired && !currentPuzzle.streakProtected) {
            viewModelScope.launch { repository.resetWinStreak() }
        }
        stopTimer()
        cancelAdFlow()

        val queuedReason = pendingInterstitialReason
        if (queuedReason != null && !localProgress.value.settings.adsRemoved) {
            pendingInterstitialReason = null
            showInterstitialThen(queuedReason) {
                audioEngine.playSfx(SoundEffect.NAV_BACK)
                _screen.value = destination
                audioEngine.setTrack(MusicTrack.MENU)
            }
            return
        }

        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _screen.value = destination
        audioEngine.setTrack(MusicTrack.MENU)
    }

    // -------------------------------------------------------------------------
    // Core Puzzle Gameplay + Timers + Victory & Loss Economy
    // -------------------------------------------------------------------------

    private fun startLevelTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _puzzleState.value
                if (current.isSolved || current.isTimeExpired) break
                if (_rewardedAdState.value.isVisible || _shopState.value.isOpen || _interstitialAdState.value.isVisible) {
                    continue
                }

                val left = current.remainingSeconds ?: break
                val nextLeft = (left - 1).coerceAtLeast(0)
                val unlimitedNow = _heartsStatus.value.isUnlimited
                _puzzleState.update { state ->
                    state.copy(
                        remainingSeconds = nextLeft,
                        isTimeExpired = nextLeft == 0,
                        lostHeartOnTimeUp = nextLeft == 0 && !unlimitedNow
                    )
                }
                if (nextLeft == 0) {
                    audioEngine.playSfx(SoundEffect.TIME_UP)
                    repository.consumeHeart()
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
        if (current.isSolved || current.isTimeExpired) return

        val (updatedBlocks, move) = SlidePuzzleEngine.moveBlock(current.blocks, blockId, targetPos)
        if (move == null) return

        val movedHero = current.blocks.firstOrNull { it.id == blockId }?.isHero == true
        audioEngine.playSfx(if (movedHero) SoundEffect.HERO_SLIDE else SoundEffect.BLOCK_SLIDE)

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
            isVictoryRewardSettling = true
            audioEngine.playSfx(SoundEffect.VICTORY)
        }

        _puzzleState.value = current.copy(
            blocks = updatedBlocks,
            moves = newMoves,
            undoStack = (current.undoStack + listOf(current.blocks)).takeLast(120),
            activeHint = null,
            isSolved = solved,
            isRewardFinalized = false,
            earnedStars = stars,
            earnedCoins = 0,
            coinsDoubled = false,
            piggyDeposited = 0,
            winStreakAfterSolve = localProgress.value.settings.winStreak,
            isNewBest = isNewBest
        )

        if (solved) {
            viewModelScope.launch {
                val res = repository.recordLevelCompletion(
                    levelNumber = current.level.number,
                    difficulty = current.level.difficulty,
                    moves = newMoves,
                    stars = stars
                )
                pendingInterstitialReason = res.interstitialReason
                // Commit finalized reward atomically BEFORE allowing Coin HUD animation or VictoryDialog!
                _authoritativeCoins.value = res.newTotalCoins
                _isCoinsReady.value = true
                isVictoryRewardSettling = false
                _puzzleState.update {
                    it.copy(
                        isRewardFinalized = true,
                        earnedCoins = res.totalCoinsEarned,
                        piggyDeposited = res.piggyDeposited,
                        winStreakAfterSolve = res.newWinStreak
                    )
                }
                if (res.unlockedMilestoneLevel != null) {
                    _milestoneChestState.value = MilestoneChestUiState(
                        isOpen = true,
                        milestoneLevel = res.unlockedMilestoneLevel,
                        claimedDoubled = null
                    )
                    audioEngine.playSfx(SoundEffect.CHEST_OPEN)
                }
            }
        }
    }

    fun undoMove() {
        val current = _puzzleState.value
        if (current.isSolved || current.isTimeExpired || current.undoStack.isEmpty()) return
        audioEngine.playSfx(SoundEffect.UNDO)
        val previousBlocks = current.undoStack.last()
        _puzzleState.value = current.copy(
            blocks = previousBlocks,
            moves = (current.moves - 1).coerceAtLeast(0),
            undoStack = current.undoStack.dropLast(1),
            activeHint = null
        )
    }

    fun restartLevel() {
        val current = _puzzleState.value
        if (current.isTimeExpired && !current.streakProtected) {
            viewModelScope.launch { repository.resetWinStreak() }
        }
        launchLevelInternal(current.level.number)
    }

    fun onHintClicked() {
        val current = _puzzleState.value
        if (current.isSolved || current.isTimeExpired || current.isComputingHint) return

        when {
            current.freeHintAvailable -> {
                freeHintsUsedLevels.add(current.level.number)
                _puzzleState.update { it.copy(freeHintAvailable = false) }
                revealOptimalHint()
            }

            localProgress.value.settings.bonusHints > 0 -> {
                viewModelScope.launch {
                    if (repository.consumeBonusHint()) {
                        revealOptimalHint()
                    } else if (rewardedAdManager.isRewardedAdReady()) {
                        startRewardedAdFlow(AdRewardType.HINT)
                    }
                }
            }

            rewardedAdManager.isRewardedAdReady() -> {
                startRewardedAdFlow(AdRewardType.HINT)
            }
        }
    }

    fun useExtraTimeBooster() {
        val current = _puzzleState.value
        val left = current.remainingSeconds ?: return
        if (current.isSolved || current.isTimeExpired) return
        if (localProgress.value.settings.extraTimeBoosters <= 0) {
            openShop(ShopTab.ITEMS)
            return
        }
        viewModelScope.launch {
            if (repository.consumeExtraTimeBooster()) {
                audioEngine.playSfx(SoundEffect.TIME_BOOST)
                val boosted = left + ShopCatalog.EXTRA_TIME_BOOST_SECONDS
                val newTotal = maxOf(current.totalTimeSeconds ?: boosted, boosted)
                _puzzleState.update {
                    it.copy(
                        remainingSeconds = boosted,
                        totalTimeSeconds = newTotal
                    )
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // AdMob Interstitial & Smart Rewarded Ad Flows
    // -------------------------------------------------------------------------

    private fun showInterstitialThen(reason: InterstitialReason, onDone: () -> Unit) {
        interstitialJob?.cancel()
        pendingAfterInterstitialAction = onDone
        val secs = rewardedAdManager.interstitialDurationSeconds.coerceAtLeast(2)
        _interstitialAdState.value = InterstitialAdUiState(
            isVisible = true,
            reason = reason,
            remainingSeconds = secs,
            canDismiss = false
        )
        viewModelScope.launch { repository.recordInterstitialShown() }
        interstitialJob = viewModelScope.launch {
            var left = secs
            while (left > 0) {
                delay(1000L)
                left--
                _interstitialAdState.update {
                    it.copy(remainingSeconds = left, canDismiss = left == 0)
                }
            }
        }
    }

    fun dismissInterstitial() {
        if (!_interstitialAdState.value.canDismiss) return
        interstitialJob?.cancel()
        interstitialJob = null
        _interstitialAdState.value = InterstitialAdUiState()
        val action = pendingAfterInterstitialAction
        pendingAfterInterstitialAction = null
        action?.invoke()
    }

    fun openRemoveAdsFromInterstitial() {
        interstitialJob?.cancel()
        interstitialJob = null
        _interstitialAdState.value = InterstitialAdUiState()
        pendingAfterInterstitialAction = null
        openShop(ShopTab.BUNDLES)
    }

    fun isUnlimitedHeartsAdReadyNow(): Boolean =
        SmartAdOfferEngine.isUnlimitedHeartsAdReady(
            lastWatchedMillis = localProgress.value.settings.lastUnlimitedAdMillis,
            nowMillis = System.currentTimeMillis()
        )

    fun watchAdForUnlimitedOrHeart() {
        if (_heartsStatus.value.isUnlimited) {
            _shopState.update { it.copy(feedbackMessageKey = ShopFeedback.HEARTS_ALREADY_FULL) }
            return
        }
        if (rewardedAdManager.isRewardedAdReady()) {
            _showOutOfHeartsDialog.value = false
            val type = if (isUnlimitedHeartsAdReadyNow()) {
                AdRewardType.UNLIMITED_HEARTS_10M
            } else {
                AdRewardType.HEART
            }
            startRewardedAdFlow(type)
        }
    }

    fun watchAdForCoins() {
        if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow(AdRewardType.COINS, customAmount = ShopCatalog.AD_REWARD_COINS)
        }
    }

    fun watchAdForShopHint() {
        if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow(AdRewardType.HINT)
        }
    }

    fun watchAdToDoubleVictoryCoins() {
        val current = _puzzleState.value
        if (!current.isSolved || current.coinsDoubled || current.earnedCoins <= 0) return
        if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow(AdRewardType.DOUBLE_VICTORY_COINS, customAmount = current.earnedCoins)
        }
    }

    fun watchAdForShopShortfall() {
        val offer = _shopState.value.shortfallOffer ?: return
        if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow(AdRewardType.SHOP_SHORTFALL_COINS, customAmount = offer.missingCoins)
        }
    }

    fun watchAdForLossRescue() {
        if (!_puzzleState.value.isTimeExpired) return
        if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow(AdRewardType.LOSS_RESCUE_TWO_MOVES)
        }
    }

    fun watchAdForStreakShield() {
        if (!_puzzleState.value.isTimeExpired || _puzzleState.value.streakProtected) return
        if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow(AdRewardType.STREAK_SHIELD)
        }
    }

    fun watchAdForWheelSpin() {
        if (dailyWheelAdSpinsRemaining() <= 0 || _dailyWheelState.value.isSpinning) return
        if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow(AdRewardType.DAILY_WHEEL_SPIN)
        }
    }

    fun watchAdToDoubleMilestoneChest() {
        val chest = _milestoneChestState.value
        if (!chest.isOpen || chest.claimedDoubled != null) return
        if (rewardedAdManager.isRewardedAdReady()) {
            startRewardedAdFlow(AdRewardType.MILESTONE_CHEST_DOUBLE)
        }
    }

    private fun startRewardedAdFlow(rewardType: AdRewardType, customAmount: Int = 0) {
        cancelAdFlow()
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        val duration = rewardedAdManager.rewardDurationSeconds.coerceAtLeast(3)
        _rewardedAdState.value = RewardedAdUiState(
            isVisible = true,
            rewardType = rewardType,
            customRewardAmount = customAmount,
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

    fun claimRewardedAdReward() {
        val state = _rewardedAdState.value
        if (!state.canClaimReward) return
        val rewardType = state.rewardType
        val customAmount = state.customRewardAmount
        cancelAdFlow()

        when (rewardType) {
            AdRewardType.HINT -> {
                if (_screen.value is AppScreen.Game) {
                    revealOptimalHint()
                } else {
                    viewModelScope.launch {
                        repository.grantBonusHints(1)
                        audioEngine.playSfx(SoundEffect.HINT)
                        _shopState.update { it.copy(feedbackMessageKey = ShopFeedback.PURCHASE_SUCCESS) }
                    }
                }
            }

            AdRewardType.HEART -> {
                viewModelScope.launch {
                    repository.grantHearts(1)
                    audioEngine.playSfx(SoundEffect.HEART_REFILL)
                    _shopState.update { it.copy(feedbackMessageKey = ShopFeedback.PURCHASE_SUCCESS) }
                }
            }

            AdRewardType.COINS -> {
                viewModelScope.launch {
                    repository.grantCoins(customAmount.takeIf { it > 0 } ?: ShopCatalog.AD_REWARD_COINS)
                    audioEngine.playSfx(SoundEffect.COIN_REWARD)
                    _shopState.update {
                        it.copy(feedbackMessageKey = ShopFeedback.PURCHASE_SUCCESS, shortfallOffer = null)
                    }
                }
            }

            AdRewardType.DOUBLE_VICTORY_COINS -> {
                val extra = customAmount.coerceAtLeast(1)
                viewModelScope.launch {
                    val updatedSettings = repository.grantCoins(extra)
                    _authoritativeCoins.value = updatedSettings.coins
                    audioEngine.playSfx(SoundEffect.COIN_REWARD)
                    _puzzleState.update {
                        it.copy(earnedCoins = it.earnedCoins + extra, coinsDoubled = true)
                    }
                }
            }

            AdRewardType.SHOP_SHORTFALL_COINS -> {
                val grant = customAmount.coerceIn(1, SmartAdOfferEngine.MAX_SHORTFALL_AD_COINS)
                viewModelScope.launch {
                    repository.grantCoins(grant)
                    audioEngine.playSfx(SoundEffect.COIN_REWARD)
                    _shopState.update {
                        it.copy(
                            feedbackMessageKey = ShopFeedback.PURCHASE_SUCCESS,
                            shortfallOffer = null
                        )
                    }
                }
            }

            AdRewardType.LOSS_RESCUE_TWO_MOVES -> {
                executeLossRescueTwoMoves()
            }

            AdRewardType.STREAK_SHIELD -> {
                audioEngine.playSfx(SoundEffect.HEART_REFILL)
                _puzzleState.update { it.copy(streakProtected = true) }
            }

            AdRewardType.UNLIMITED_HEARTS_10M -> {
                viewModelScope.launch {
                    repository.grantUnlimitedHeartsMinutes(
                        minutes = SmartAdOfferEngine.UNLIMITED_AD_DURATION_MINUTES,
                        markAdWatched = true
                    )
                    audioEngine.playSfx(SoundEffect.HEART_REFILL)
                    _shopState.update { it.copy(feedbackMessageKey = ShopFeedback.PURCHASE_SUCCESS) }
                }
            }

            AdRewardType.DAILY_WHEEL_SPIN -> {
                executeDailyWheelSpin(usedAd = true)
            }

            AdRewardType.MILESTONE_CHEST_DOUBLE -> {
                claimMilestoneChestInternal(doubled = true)
            }
        }
    }

    /**
     * Loss Rescue: refunds heart if lost, restores +15s timer, protects Win Streak,
     * and auto-executes 2 optimal BFS moves smoothly so the player gets a dramatic comeback!
     */
    private fun executeLossRescueTwoMoves() {
        val current = _puzzleState.value
        val refundHeart = current.lostHeartOnTimeUp
        val bonusSec = ShopCatalog.LOSS_RESCUE_BONUS_SECONDS
        val newTotal = maxOf(current.totalTimeSeconds ?: bonusSec, bonusSec)
        _puzzleState.update {
            it.copy(
                remainingSeconds = bonusSec,
                totalTimeSeconds = newTotal,
                isTimeExpired = false,
                lostHeartOnTimeUp = false,
                streakProtected = true
            )
        }
        audioEngine.playSfx(SoundEffect.TIME_BOOST)

        viewModelScope.launch {
            if (refundHeart) {
                repository.grantHearts(1)
            }
            startLevelTimer()

            // Auto-execute up to 2 optimal BFS moves with smooth visual spacing
            repeat(2) { stepIndex ->
                if (stepIndex > 0) delay(340L)
                val latest = _puzzleState.value
                if (latest.isSolved || latest.isTimeExpired) return@launch
                val bestMove = withContext(Dispatchers.Default) {
                    SlidePuzzleEngine.findOptimalHint(latest.blocks)
                } ?: return@launch
                val targetBlock = latest.blocks.firstOrNull { it.id == bestMove.blockId } ?: return@launch
                val targetPos = if (targetBlock.orientation == com.example.engine.Orientation.HORIZONTAL) {
                    bestMove.toCol
                } else {
                    bestMove.toRow
                }
                onBlockMoved(bestMove.blockId, targetPos)
            }
        }
    }

    fun dismissRewardedAd() {
        audioEngine.playSfx(SoundEffect.NAV_BACK)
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
            if (hintMove != null) {
                audioEngine.playSfx(SoundEffect.HINT)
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

    // -------------------------------------------------------------------------
    // Shop, USD Bundles ($0.99-$1.99), Piggy Bank, Daily Wheel & Milestone Chest
    // -------------------------------------------------------------------------

    fun openShop(tab: ShopTab = ShopTab.BUNDLES) {
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        _showOutOfHeartsDialog.value = false
        _shopState.value = ShopUiState(isOpen = true, activeTab = tab)
    }

    fun selectShopTab(tab: ShopTab) {
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        _shopState.update { it.copy(activeTab = tab, feedbackMessageKey = null, shortfallOffer = null) }
    }

    fun closeShop() {
        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _shopState.value = ShopUiState(isOpen = false)
    }

    fun dismissOutOfHeartsDialog() {
        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _showOutOfHeartsDialog.value = false
    }

    fun openPiggyBank() {
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        _showPiggyBankDialog.value = true
    }

    fun closePiggyBank() {
        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _showPiggyBankDialog.value = false
    }

    fun openStarterOffer() {
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        _showStarterOfferDialog.value = true
    }

    fun closeStarterOffer() {
        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _showStarterOfferDialog.value = false
    }

    fun isStarterOfferAvailable(progress: LocalProgressState): Boolean {
        val completed = progress.levels.size
        return completed >= ShopCatalog.STARTER_OFFER_UNLOCK_LEVEL && !progress.settings.starterOfferClaimed
    }

    fun purchaseShopItem(itemId: ShopItemId) {
        val item = ShopCatalog.items.firstOrNull { it.id == itemId } ?: return
        val needsHeartRoom = itemId == ShopItemId.HEART_SPEEDUP_5M ||
            itemId == ShopItemId.HEART_ONE ||
            itemId == ShopItemId.HEART_FULL
        if (needsHeartRoom && _heartsStatus.value.isFull) {
            _shopState.update { it.copy(feedbackMessageKey = ShopFeedback.HEARTS_ALREADY_FULL, shortfallOffer = null) }
            return
        }

        val currentCoins = localProgress.value.settings.coins
        if (currentCoins < item.coinPrice) {
            val missing = SmartAdOfferEngine.computeShortfallAdCoins(currentCoins, item.coinPrice)
            audioEngine.playSfx(SoundEffect.TIME_UP)
            _shopState.update {
                it.copy(
                    feedbackMessageKey = ShopFeedback.NOT_ENOUGH_COINS,
                    shortfallOffer = missing?.let { m ->
                        ShopShortfallOffer(item.titleAr, item.titleEn, m)
                    }
                )
            }
            return
        }

        viewModelScope.launch {
            val ok = repository.purchaseShopItem(itemId)
            if (ok) {
                val sfx = when (itemId) {
                    ShopItemId.HEART_SPEEDUP_5M,
                    ShopItemId.HEART_ONE,
                    ShopItemId.HEART_FULL,
                    ShopItemId.UNLIMITED_HEARTS_15M -> SoundEffect.HEART_REFILL
                    else -> SoundEffect.COIN_REWARD
                }
                audioEngine.playSfx(sfx)
                _shopState.update { it.copy(feedbackMessageKey = ShopFeedback.PURCHASE_SUCCESS, shortfallOffer = null) }
            } else {
                _shopState.update { it.copy(feedbackMessageKey = ShopFeedback.NOT_ENOUGH_COINS) }
            }
        }
    }

    fun purchaseUsdBundle(bundleId: UsdBundleId) {
        viewModelScope.launch {
            val payout = repository.purchaseUsdBundle(bundleId)
            if (payout > 0 || bundleId == UsdBundleId.REMOVE_ADS) {
                pendingInterstitialReason = null
                if (bundleId == UsdBundleId.PIGGY_BANK) {
                    audioEngine.playSfx(SoundEffect.PIGGY_BREAK)
                    _showPiggyBankDialog.value = false
                } else {
                    audioEngine.playSfx(SoundEffect.CHEST_OPEN)
                    if (bundleId == UsdBundleId.STARTER_FLASH) {
                        _showStarterOfferDialog.value = false
                    }
                }
                _shopState.update {
                    it.copy(feedbackMessageKey = ShopFeedback.BUNDLE_SUCCESS, shortfallOffer = null)
                }
            }
        }
    }

    fun selectOrPurchaseTheme(theme: BoardTheme) {
        val progress = localProgress.value
        val totalStars = progress.levels.values.sumOf { it.stars }
        val purchasedIds = progress.settings.purchasedThemesSet()

        if (ShopCatalog.isThemeUnlocked(theme, totalStars, purchasedIds)) {
            hasSyncedInitialSettings = true
            _selectedTheme.value = theme
            audioEngine.playSfx(SoundEffect.UI_CLICK)
            viewModelScope.launch {
                repository.updateSelectedTheme(theme.id)
            }
            return
        }

        val price = ShopCatalog.themeCoinPrice(theme)
        val currentCoins = progress.settings.coins
        if (currentCoins < price) {
            val missing = SmartAdOfferEngine.computeShortfallAdCoins(currentCoins, price)
            audioEngine.playSfx(SoundEffect.TIME_UP)
            _shopState.update {
                it.copy(
                    feedbackMessageKey = ShopFeedback.NOT_ENOUGH_COINS,
                    shortfallOffer = missing?.let { m ->
                        ShopShortfallOffer(theme.nameAr, theme.nameEn, m)
                    }
                )
            }
            return
        }

        viewModelScope.launch {
            if (repository.purchaseThemeWithCoins(theme)) {
                hasSyncedInitialSettings = true
                _selectedTheme.value = theme
                audioEngine.playSfx(SoundEffect.COIN_REWARD)
                _shopState.update {
                    it.copy(feedbackMessageKey = ShopFeedback.PURCHASE_SUCCESS, shortfallOffer = null)
                }
            }
        }
    }

    // Daily 3D Lucky Wheel
    private fun currentUtcDayEpoch(): Long = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)

    fun isDailyFreeSpinAvailable(settings: PlayerSettingsEntity = localProgress.value.settings): Boolean =
        settings.lastDailyWheelDay != currentUtcDayEpoch()

    fun dailyWheelAdSpinsRemaining(settings: PlayerSettingsEntity = localProgress.value.settings): Int {
        val used = if (settings.lastDailyWheelDay == currentUtcDayEpoch()) settings.dailyWheelAdSpinsUsed else 0
        return (ShopCatalog.MAX_DAILY_WHEEL_AD_SPINS - used).coerceAtLeast(0)
    }

    fun openDailyWheel() {
        audioEngine.playSfx(SoundEffect.UI_CLICK)
        _dailyWheelState.update { it.copy(isOpen = true, lastWonSegment = null) }
    }

    fun closeDailyWheel() {
        if (_dailyWheelState.value.isSpinning) return
        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _dailyWheelState.update { it.copy(isOpen = false) }
    }

    fun spinDailyWheelFree() {
        if (!isDailyFreeSpinAvailable() || _dailyWheelState.value.isSpinning) return
        executeDailyWheelSpin(usedAd = false)
    }

    private fun executeDailyWheelSpin(usedAd: Boolean) {
        val segments = ShopCatalog.dailyWheelSegments
        val targetIdx = Random.nextInt(segments.size)
        val won = segments[targetIdx]
        audioEngine.playSfx(SoundEffect.WHEEL_SPIN)
        _dailyWheelState.update {
            it.copy(
                isOpen = true,
                isSpinning = true,
                spinNonce = it.spinNonce + 1,
                targetSegmentIndex = targetIdx,
                lastWonSegment = null
            )
        }
        viewModelScope.launch {
            delay(1850L)
            repository.applyDailyWheelSpin(
                reward = won.reward,
                usedAd = usedAd,
                dayEpoch = currentUtcDayEpoch()
            )
            audioEngine.playSfx(SoundEffect.CHEST_OPEN)
            _dailyWheelState.update {
                it.copy(isSpinning = false, lastWonSegment = won)
            }
        }
    }

    // 10-Level Milestone Chest
    fun nextMilestoneTarget(progress: LocalProgressState): Int {
        val nextClaim = progress.settings.lastClaimedMilestone + ShopCatalog.MILESTONE_INTERVAL_LEVELS
        return nextClaim.coerceAtMost(SlidePuzzleLevels.TOTAL_LEVELS)
    }

    fun isMilestoneChestReady(progress: LocalProgressState): Boolean {
        val target = nextMilestoneTarget(progress)
        return progress.levels.size >= target && target > progress.settings.lastClaimedMilestone
    }

    fun openMilestoneChestIfReady() {
        val progress = localProgress.value
        if (!isMilestoneChestReady(progress)) return
        audioEngine.playSfx(SoundEffect.CHEST_OPEN)
        _milestoneChestState.value = MilestoneChestUiState(
            isOpen = true,
            milestoneLevel = nextMilestoneTarget(progress),
            claimedDoubled = null
        )
    }

    fun claimMilestoneChestRegular() {
        claimMilestoneChestInternal(doubled = false)
    }

    private fun claimMilestoneChestInternal(doubled: Boolean) {
        val chest = _milestoneChestState.value
        if (!chest.isOpen || chest.claimedDoubled != null) return
        viewModelScope.launch {
            repository.claimMilestoneChest(chest.milestoneLevel, doubled)
            audioEngine.playSfx(SoundEffect.COIN_REWARD)
            _milestoneChestState.update { it.copy(claimedDoubled = doubled) }
        }
    }

    fun closeMilestoneChest() {
        audioEngine.playSfx(SoundEffect.NAV_BACK)
        _milestoneChestState.value = MilestoneChestUiState(isOpen = false)
    }

    fun toggleLanguage() {
        audioEngine.playSfx(SoundEffect.UI_CLICK)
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
        val lastOpenLevel = SlidePuzzleLevels.unlockedWorlds(progress.levels.keys).last().endLevel
        return maxOf(1, fromSettings, fromCompleted).coerceAtMost(lastOpenLevel)
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        cancelAdFlow()
        interstitialJob?.cancel()
        audioEngine.release()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
