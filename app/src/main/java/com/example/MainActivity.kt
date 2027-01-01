package com.example

import android.animation.ValueAnimator
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.SlideProgressRepository
import com.example.data.local.SlideQuestDatabase
import com.example.engine.SlidePuzzleLevels
import com.example.monetization.ShopCatalog
import com.example.monetization.ShopTab
import com.example.monetization.UsdBundleId
import com.example.ui.GameScreen
import com.example.ui.LevelTutorial
import com.example.ui.HomeScreen
import com.example.ui.WorldIslandsScreen
import com.example.ui.WorldPathScreen
import com.example.ui.components.AnimatedSplashScreen
import com.example.ui.components.DailyLuckyWheelDialog
import com.example.ui.components.InterstitialAdDialog
import com.example.ui.components.LightGatePortalOverlay
import com.example.ui.components.MilestoneChestDialog
import com.example.ui.components.OutOfHeartsDialog
import com.example.ui.components.PiggyBankDialog
import com.example.ui.components.RewardedAdDialog
import com.example.ui.components.SharedAnchoredTopHud
import com.example.ui.components.ShopDialog
import com.example.ui.components.StarterFlashOfferDialog
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.SlideQuestTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SlideQuestViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SlidePuzzleLevels.initialize(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            SlideQuestApp()
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SlideQuestApp() {
    val viewModel: SlideQuestViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val database = SlideQuestDatabase.getInstance(app)
                SlideQuestViewModel(
                    repository = SlideProgressRepository(database.slideQuestDao()),
                    audioEngine = com.example.audio.SlideAudioEngine(app)
                )
            }
        }
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val language by viewModel.language.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val localProgress by viewModel.localProgress.collectAsStateWithLifecycle()
    val selectedWorldId by viewModel.selectedWorldId.collectAsStateWithLifecycle()
    val puzzleState by viewModel.puzzleState.collectAsStateWithLifecycle()
    val rewardedAdState by viewModel.rewardedAdState.collectAsStateWithLifecycle()
    val interstitialAdState by viewModel.interstitialAdState.collectAsStateWithLifecycle()
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
    val shopState by viewModel.shopState.collectAsStateWithLifecycle()
    val showOutOfHeartsDialog by viewModel.showOutOfHeartsDialog.collectAsStateWithLifecycle()
    val showPiggyBankDialog by viewModel.showPiggyBankDialog.collectAsStateWithLifecycle()
    val showStarterOfferDialog by viewModel.showStarterOfferDialog.collectAsStateWithLifecycle()
    val dailyWheelState by viewModel.dailyWheelState.collectAsStateWithLifecycle()
    val milestoneChestState by viewModel.milestoneChestState.collectAsStateWithLifecycle()
    val heartsStatus by viewModel.heartsStatus.collectAsStateWithLifecycle()
    val authoritativeCoins by viewModel.authoritativeCoins.collectAsStateWithLifecycle()
    val isCoinsReady by viewModel.isCoinsReady.collectAsStateWithLifecycle()
    val musicEnabled by viewModel.musicEnabled.collectAsStateWithLifecycle()
    val sfxEnabled by viewModel.sfxEnabled.collectAsStateWithLifecycle()

    val worldMapState = rememberLazyGridState()
    val app = LocalContext.current.applicationContext
    val tutorialPrefs = remember(app) {
        app.getSharedPreferences("tutorial", android.content.Context.MODE_PRIVATE)
    }
    var showTutorial by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(screen) {
        if (screen == AppScreen.Game(1)) {
            if (!tutorialPrefs.getBoolean("level_one_seen", false)) showTutorial = true
        } else {
            showTutorial = false
        }
    }
    if (showTutorial && screen == AppScreen.Game(1)) {
        DisposableEffect(viewModel) {
            viewModel.setTutorialPlaying(true)
            onDispose { viewModel.setTutorialPlaying(false) }
        }
    }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var portalBurstNonce by remember { mutableIntStateOf(0) }
    var previousScreenDepth by remember { mutableIntStateOf(0) }

    LaunchedEffect(screen) {
        if (screen is AppScreen.Game && previousScreenDepth < screen.depth) {
            portalBurstNonce++
        }
        previousScreenDepth = screen.depth
    }

    val totalStars = localProgress.levels.values.sumOf { it.stars }
    val strings = stringsFor(language)
    val starterAvailable = viewModel.isStarterOfferAvailable(localProgress)
    val unlimitedAdReady = viewModel.isUnlimitedHeartsAdReadyNow()

    SlideQuestTheme(language = language) {
        val layoutDirection = LocalLayoutDirection.current
        val dirSign = if (layoutDirection == LayoutDirection.Rtl) -1 else 1
        val animateMotion = Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled()

        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = showSplash,
                animationSpec = tween(durationMillis = 360),
                label = "splash_crossfade"
            ) { splashActive ->
                if (splashActive) {
                    AnimatedSplashScreen(
                        language = language,
                        onFinished = { showSplash = false }
                    )
                } else {
                    SharedTransitionLayout(Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = screen,
                            transitionSpec = {
                                val worldJourney = (initialState is AppScreen.Home && targetState is AppScreen.Worlds) ||
                                    (initialState is AppScreen.Worlds && targetState is AppScreen.Home) ||
                                    (initialState is AppScreen.Worlds && targetState is AppScreen.WorldPath) ||
                                    (initialState is AppScreen.WorldPath && targetState is AppScreen.Worlds)
                                if (!animateMotion) {
                                    fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                                } else if (worldJourney) {
                                    fadeIn(tween(durationMillis = 310, delayMillis = 90)) togetherWith
                                        fadeOut(tween(durationMillis = 230))
                                } else {
                                    val forward = targetState.depth >= initialState.depth
                                    val openingBoard = initialState is AppScreen.WorldPath && targetState is AppScreen.Game
                                    val direction = if (forward) dirSign else -dirSign
                                    val duration = 300
                                    val movement = tween<androidx.compose.ui.unit.IntOffset>(duration, easing = FastOutSlowInEasing)
                                    val opacity = tween<Float>(duration, easing = FastOutSlowInEasing)
                                    val enterScale = when {
                                        openingBoard -> 0.90f
                                        else -> 0.97f
                                    }
                                    (slideInHorizontally(movement) { (it * 0.22f * direction).toInt() } +
                                        scaleIn(opacity, initialScale = enterScale) +
                                        fadeIn(tween(duration - 85, delayMillis = 65))) togetherWith
                                        (slideOutHorizontally(movement) { (-it * 0.12f * direction).toInt() } +
                                            scaleOut(opacity, targetScale = 0.98f) +
                                            fadeOut(tween(140)))
                                }
                            },
                            label = "screen_navigation_transition"
                        ) { activeScreen ->
                            val visibility = this
                            val sharedIslandArt: @Composable (Int) -> Modifier = { worldId ->
                                if (animateMotion) {
                                    Modifier.sharedBounds(
                                        sharedContentState = rememberSharedContentState("world-island-$worldId"),
                                        animatedVisibilityScope = visibility,
                                        boundsTransform = { _, _ -> tween(510, easing = FastOutSlowInEasing) },
                                        clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(18.dp))
                                    )
                                } else Modifier
                            }
                            when (activeScreen) {
                                AppScreen.Home -> {
                                    HomeScreen(
                                        language = language,
                                        localProgress = localProgress,
                                        selectedWorldId = selectedWorldId,
                                        selectedTheme = selectedTheme,
                                        musicEnabled = musicEnabled,
                                        sfxEnabled = sfxEnabled,
                                        highestUnlockedLevel = viewModel.highestUnlockedLevel(localProgress),
                                        freeWheelSpinReady = viewModel.isDailyFreeSpinAvailable(localProgress.settings),
                                        starterOfferAvailable = starterAvailable,
                                        topHudClearance = 70.dp,
                                        onPlayClick = viewModel::openWorlds,
                                        onOpenShop = { viewModel.openShop(ShopTab.BUNDLES) },
                                        onOpenThemes = { viewModel.openShop(ShopTab.THEMES) },
                                        onOpenDailyWheel = viewModel::openDailyWheel,
                                        onOpenPiggyBank = viewModel::openPiggyBank,
                                        onOpenStarterOffer = viewModel::openStarterOffer,
                                        onToggleMusic = viewModel::toggleMusic,
                                        onToggleSfx = viewModel::toggleSfx,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        islandArtModifier = sharedIslandArt(1)
                                    )
                                }

                                AppScreen.Worlds -> {
                                    WorldIslandsScreen(
                                        language = language,
                                        completedLevels = localProgress.levels.keys,
                                        state = worldMapState,
                                        onBack = viewModel::backToHome,
                                        onOpenWorld = viewModel::openWorld,
                                        artModifier = sharedIslandArt
                                    )
                                }

                                is AppScreen.WorldPath -> {
                                    WorldPathScreen(
                                        language = language,
                                        localProgress = localProgress,
                                        worldId = activeScreen.worldId,
                                        highestUnlockedLevel = viewModel.highestUnlockedLevel(localProgress),
                                        milestoneTarget = viewModel.nextMilestoneTarget(localProgress),
                                        milestoneReady = viewModel.isMilestoneChestReady(localProgress),
                                        topHudClearance = 70.dp,
                                        onBack = viewModel::backToWorldMap,
                                        onOpenLevel = viewModel::openLevel,
                                        onOpenRemoveAds = { viewModel.openShop(ShopTab.BUNDLES) },
                                        onOpenMilestoneChest = viewModel::openMilestoneChestIfReady,
                                        islandArtModifier = sharedIslandArt(activeScreen.worldId)
                                    )
                                }

                                is AppScreen.Game -> {
                                    val bestRecord = localProgress.levels[activeScreen.levelNumber]
                                    GameScreen(
                                        language = language,
                                        puzzleState = puzzleState,
                                        heartsStatus = heartsStatus,
                                        winStreak = localProgress.settings.winStreak,
                                        bonusHints = localProgress.settings.bonusHints,
                                        extraTimeBoosters = localProgress.settings.extraTimeBoosters,
                                        isShopOpen = shopState.isOpen,
                                        isAdVisible = rewardedAdState.isVisible || interstitialAdState.isVisible,
                                        boardTheme = selectedTheme,
                                        musicEnabled = musicEnabled,
                                        sfxEnabled = sfxEnabled,
                                        bestRecord = bestRecord,
                                        topHudClearance = 70.dp,
                                        onShowTutorial = { showTutorial = true },
                                        onBack = viewModel::exitToWorldPath,
                                        onBlockMoved = viewModel::onBlockMoved,
                                        onUndo = viewModel::undoMove,
                                        onHint = viewModel::onHintClicked,
                                        onUseExtraTime = viewModel::useExtraTimeBooster,
                                        onRestart = viewModel::restartLevel,
                                        onNextLevel = viewModel::advanceAfterVictory,
                                        onDoubleVictoryCoinsAd = viewModel::watchAdToDoubleVictoryCoins,
                                        onRescueTwoMovesAd = viewModel::watchAdForLossRescue,
                                        onProtectStreakAd = viewModel::watchAdForStreakShield,
                                        onOpenShop = { viewModel.openShop(ShopTab.ITEMS) },
                                        onOpenThemes = { viewModel.openShop(ShopTab.THEMES) },
                                        onToggleMusic = viewModel::toggleMusic,
                                        onToggleSfx = viewModel::toggleSfx
                                    )
                                }
                            }
                            }
                    }
                }
            }

            if (showTutorial && screen == AppScreen.Game(1)) {
                LevelTutorial(language) {
                    tutorialPrefs.edit().putBoolean("level_one_seen", true).apply()
                    showTutorial = false
                }
            }

            // Anchored Shared Top HUD: keeps Hearts & Coins locked in place across Slide & Morph transitions!
            if (!showSplash) {
                SharedAnchoredTopHud(
                    screen = screen,
                    strings = strings,
                    heartsStatus = heartsStatus,
                    coins = authoritativeCoins,
                    isCoinsReady = isCoinsReady,
                    winStreak = localProgress.settings.winStreak,
                    onNavigateBack = {
                        when (screen) {
                            AppScreen.Worlds -> viewModel.backToHome()
                            is AppScreen.WorldPath -> viewModel.backToWorldMap()
                            is AppScreen.Game -> viewModel.exitToWorldPath()
                            AppScreen.Home -> Unit
                        }
                    },
                    onOpenShop = {
                        viewModel.openShop(
                            if (screen is AppScreen.Home) ShopTab.BUNDLES else ShopTab.ITEMS
                        )
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Light Gate Portal Energy Burst when diving from Worlds Map into a 6x6 Level
                if (animateMotion) LightGatePortalOverlay(triggerNonce = portalBurstNonce)
            }
        }

        if (!showSplash && shopState.isOpen) {
            ShopDialog(
                language = language,
                shopState = shopState,
                settings = localProgress.settings,
                authoritativeCoins = authoritativeCoins,
                heartsStatus = heartsStatus,
                totalStars = totalStars,
                selectedTheme = selectedTheme,
                unlimitedAdReady = unlimitedAdReady,
                starterOfferAvailable = starterAvailable,
                onSelectTab = viewModel::selectShopTab,
                onPurchaseUsdBundle = viewModel::purchaseUsdBundle,
                onPurchaseItem = viewModel::purchaseShopItem,
                onSelectOrPurchaseTheme = viewModel::selectOrPurchaseTheme,
                onWatchAdForUnlimitedOrHeart = viewModel::watchAdForUnlimitedOrHeart,
                onWatchAdForCoins = viewModel::watchAdForCoins,
                onWatchAdForHint = viewModel::watchAdForShopHint,
                onWatchAdForShortfall = viewModel::watchAdForShopShortfall,
                onOpenPiggyBank = viewModel::openPiggyBank,
                onDismiss = viewModel::closeShop
            )
        }

        if (!showSplash && showOutOfHeartsDialog) {
            OutOfHeartsDialog(
                strings = strings,
                heartsStatus = heartsStatus,
                unlimitedAdReady = unlimitedAdReady,
                onOpenShop = { viewModel.openShop(ShopTab.ITEMS) },
                onWatchAdForUnlimitedOrHeart = viewModel::watchAdForUnlimitedOrHeart,
                onDismiss = viewModel::dismissOutOfHeartsDialog
            )
        }

        if (!showSplash && showPiggyBankDialog) {
            val piggyCooldown = ShopCatalog.piggyCooldownRemainingMillis(
                lastPiggyBreakMillis = localProgress.settings.lastPiggyBreakMillis,
                nowMillis = System.currentTimeMillis()
            )
            PiggyBankDialog(
                strings = strings,
                piggyCoins = localProgress.settings.piggyBankCoins,
                cooldownRemainingMillis = piggyCooldown,
                onBreakPiggyBank = { viewModel.purchaseUsdBundle(UsdBundleId.PIGGY_BANK) },
                onDismiss = viewModel::closePiggyBank
            )
        }

        if (!showSplash && showStarterOfferDialog) {
            StarterFlashOfferDialog(
                language = language,
                strings = strings,
                onBuyStarterOffer = { viewModel.purchaseUsdBundle(UsdBundleId.STARTER_FLASH) },
                onDismiss = viewModel::closeStarterOffer
            )
        }

        if (!showSplash && dailyWheelState.isOpen) {
            DailyLuckyWheelDialog(
                language = language,
                strings = strings,
                wheelState = dailyWheelState,
                winStreak = localProgress.settings.winStreak,
                freeSpinAvailable = viewModel.isDailyFreeSpinAvailable(localProgress.settings),
                adSpinsRemaining = viewModel.dailyWheelAdSpinsRemaining(localProgress.settings),
                onSpinFree = viewModel::spinDailyWheelFree,
                onWatchAdSpin = viewModel::watchAdForWheelSpin,
                onDismiss = viewModel::closeDailyWheel
            )
        }

        if (!showSplash && milestoneChestState.isOpen) {
            MilestoneChestDialog(
                strings = strings,
                chestState = milestoneChestState,
                onClaimRegular = viewModel::claimMilestoneChestRegular,
                onWatchAdDouble = viewModel::watchAdToDoubleMilestoneChest,
                onDismiss = viewModel::closeMilestoneChest
            )
        }

        if (!showSplash && rewardedAdState.isVisible) {
            RewardedAdDialog(
                strings = strings,
                adState = rewardedAdState,
                onClaimReward = viewModel::claimRewardedAdReward,
                onDismiss = viewModel::dismissRewardedAd
            )
        }

        if (!showSplash && interstitialAdState.isVisible) {
            InterstitialAdDialog(
                strings = strings,
                interstitialState = interstitialAdState,
                onContinue = viewModel::dismissInterstitial,
                onRemoveAdsClick = viewModel::openRemoveAdsFromInterstitial
            )
        }
    }
}
