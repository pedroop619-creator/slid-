package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.SlideProgressRepository
import com.example.data.local.SlideQuestDatabase
import com.example.engine.SlidePuzzleLevels
import com.example.ui.GameScreen
import com.example.ui.HomeScreen
import com.example.ui.components.ThemeStudioDialog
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
                    repository = SlideProgressRepository(database.slideQuestDao())
                )
            }
        }
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val localProgress by viewModel.localProgress.collectAsStateWithLifecycle()
    val selectedWorldId by viewModel.selectedWorldId.collectAsStateWithLifecycle()
    val puzzleState by viewModel.puzzleState.collectAsStateWithLifecycle()
    val rewardedAdState by viewModel.rewardedAdState.collectAsStateWithLifecycle()
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
    val isThemeStudioOpen by viewModel.isThemeStudioOpen.collectAsStateWithLifecycle()
    val totalStars = localProgress.levels.values.sumOf { it.stars }

    SlideQuestTheme(language = language) {
        when (val activeScreen = screen) {
            AppScreen.Home -> {
                HomeScreen(
                    language = language,
                    localProgress = localProgress,
                    selectedWorldId = selectedWorldId,
                    selectedTheme = selectedTheme,
                    highestUnlockedLevel = viewModel.highestUnlockedLevel(localProgress),
                    onSelectWorld = viewModel::selectWorld,
                    onOpenLevel = viewModel::openLevel,
                    onOpenThemes = viewModel::openThemeStudio,
                    onToggleLanguage = viewModel::toggleLanguage
                )
            }

            is AppScreen.Game -> {
                val bestRecord = localProgress.levels[activeScreen.levelNumber]
                GameScreen(
                    language = language,
                    puzzleState = puzzleState,
                    rewardedAdState = rewardedAdState,
                    boardTheme = selectedTheme,
                    isThemeStudioOpen = isThemeStudioOpen,
                    bestRecord = bestRecord,
                    onBack = viewModel::exitToHome,
                    onBlockMoved = viewModel::onBlockMoved,
                    onUndo = viewModel::undoMove,
                    onHint = viewModel::onHintClicked,
                    onClaimAdHint = viewModel::claimRewardedAdHint,
                    onDismissAd = viewModel::dismissRewardedAd,
                    onRestart = viewModel::restartLevel,
                    onNextLevel = { viewModel.openLevel(activeScreen.levelNumber + 1) },
                    onOpenThemes = viewModel::openThemeStudio,
                    onToggleLanguage = viewModel::toggleLanguage
                )
            }
        }

        if (isThemeStudioOpen) {
            ThemeStudioDialog(
                language = language,
                totalStars = totalStars,
                selectedTheme = selectedTheme,
                onSelectTheme = viewModel::selectTheme,
                onDismiss = viewModel::closeThemeStudio
            )
        }
    }
}
