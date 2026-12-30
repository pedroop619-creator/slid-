package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import com.example.monetization.RewardedAdManager
import com.example.ui.i18n.AppLanguage
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.SlideProgressRepository
import com.example.engine.SlidePuzzleLevels
import com.example.ui.GameScreen
import com.example.ui.HomeScreen
import com.example.ui.ShopDialog
import com.example.ui.components.ThemeStudioDialog
import com.example.ui.theme.SlideQuestTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SlideQuestViewModel

class MainActivity : ComponentActivity() {
    private val ads by lazy { RewardedAdManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SlidePuzzleLevels.initialize(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        ads.prepare()
        setContent {
            AccountEntry(this, ads)
        }
    }
}

@Composable
private fun AccountEntry(activity: MainActivity, ads: RewardedAdManager) {
    val auth = remember { FirebaseApp.getApps(activity).firstOrNull()?.let { FirebaseAuth.getInstance(it) } }
    val database = remember(auth) {
        auth?.let {
            FirebaseFirestore.getInstance().apply {
                firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
                    .build()
            }
        }
    }
    val webClientId = remember {
        activity.resources.getIdentifier("default_web_client_id", "string", activity.packageName)
            .takeIf { it != 0 }?.let(activity::getString)
    }
    var uid by remember(auth) { mutableStateOf(auth?.currentUser?.uid) }
    var language by remember { mutableStateOf(AppLanguage.ARABIC) }
    var localMode by remember { mutableStateOf(false) }
    var localConfirmation by remember { mutableStateOf(false) }
    var signingIn by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { uid = it.currentUser?.uid }
        auth?.addAuthStateListener(listener)
        onDispose { auth?.removeAuthStateListener(listener) }
    }
    val currentUid = uid
    if (localMode) {
        val owner = remember {
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        }
        DisposableEffect(owner) {
            onDispose { owner.viewModelStore.clear() }
        }
        SlideQuestApp(
            owner = owner,
            repository = remember(activity) { SlideProgressRepository.local(activity) },
            ads = ads,
            localMode = true,
            onSignOut = { localMode = false }
        )
    } else if (auth != null && currentUid != null && database != null) {
        val owner = remember(currentUid) {
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        }
        DisposableEffect(owner) {
            onDispose { owner.viewModelStore.clear() }
        }
        SlideQuestApp(
            owner = owner,
            repository = remember(currentUid, database) { SlideProgressRepository(database, currentUid) },
            ads = ads,
            localMode = false,
            onSignOut = { auth.signOut() }
        )
    } else {
        val arabic = language == AppLanguage.ARABIC
        SlideQuestTheme(language = language) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(if (arabic) "حرّك ووصّل" else "Slide Quest")
                Text(if (arabic) "اختر طريقة حفظ تقدّمك." else "Choose how to save your progress.")
                if (webClientId == null || auth == null) {
                    Text(if (arabic) "تحتاج هذه النسخة إلى إعداد Firebase." else "Firebase is not configured for this build.")
                } else {
                    Button(
                        enabled = !signingIn,
                        onClick = {
                            scope.launch {
                                signingIn = true
                                error = false
                                try {
                                    val option = GetSignInWithGoogleOption.Builder(webClientId).build()
                                    val request = GetCredentialRequest.Builder()
                                        .addCredentialOption(option).build()
                                    val response = CredentialManager.create(activity)
                                        .getCredential(context = activity, request = request).credential
                                    check(response is CustomCredential &&
                                        response.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
                                    val token = GoogleIdTokenCredential.createFrom(response.data).idToken
                                    auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    error = true
                                } finally {
                                    signingIn = false
                                }
                            }
                        }
                    ) {
                        Text(if (arabic) "تسجيل الدخول عبر Google" else "Sign in with Google")
                    }
                }
                Button(
                    enabled = !signingIn,
                    onClick = { localConfirmation = true }
                ) { Text(if (arabic) "المتابعة بالحفظ المحلي" else "Continue with local save") }
                if (localConfirmation) {
                    AlertDialog(
                        onDismissRequest = { localConfirmation = false },
                        title = { Text(if (arabic) "الحفظ على هذا الهاتف فقط" else "Save on this phone only") },
                        text = {
                            Text(if (arabic) {
                                "بدون تسجيل Google، يتخزّن تقدّمك على هذا الهاتف فقط. إذا بدّلت الهاتف أو حذفت التطبيق أو مسحت بياناته، سيضيع التقدّم المحلي. الحفظ المحلي لا يُنقل تلقائيًا إلى حساب Google."
                            } else {
                                "Without Google sign-in, your progress is saved only on this phone. Changing phones, uninstalling the app, or clearing its data will erase your local progress. Your local save is not automatically transferred to a Google account."
                            })
                        },
                        dismissButton = {
                            TextButton(onClick = { localConfirmation = false }) {
                                Text(if (arabic) "رجوع" else "Back")
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                localConfirmation = false
                                localMode = true
                            }) {
                                Text(if (arabic) "متابعة محليًا" else "Continue locally")
                            }
                        }
                    )
                }
                if (error) Text(if (arabic) "لم يكتمل تسجيل الدخول. حاول مجددًا." else "Sign-in did not complete. Try again.")
                TextButton(onClick = {
                    language = if (arabic) AppLanguage.ENGLISH else AppLanguage.ARABIC
                }) { Text(if (arabic) "English" else "العربية") }
            }
        }
    }
}

@Composable
private fun SlideQuestApp(
    owner: ViewModelStoreOwner,
    repository: SlideProgressRepository,
    ads: RewardedAdManager,
    localMode: Boolean,
    onSignOut: () -> Unit
) {
    val viewModel: SlideQuestViewModel = viewModel(
        viewModelStoreOwner = owner,
        factory = viewModelFactory { initializer { SlideQuestViewModel(repository, ads, localMode) } }
    )
    val language by viewModel.language.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val localProgress by viewModel.localProgress.collectAsStateWithLifecycle()
    val selectedWorldId by viewModel.selectedWorldId.collectAsStateWithLifecycle()
    val puzzleState by viewModel.puzzleState.collectAsStateWithLifecycle()
    val adShowing by ads.showing.collectAsStateWithLifecycle()
    val privacyRequired by ads.privacyRequired.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    var shopOpen by remember(owner) { mutableStateOf(false) }
    val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
    val isThemeStudioOpen by viewModel.isThemeStudioOpen.collectAsStateWithLifecycle()
    val totalStars = localProgress.levels.values.sumOf { it.stars }

    SlideQuestTheme(language = language) {
        when (val activeScreen = screen) {
            AppScreen.Home -> {
                HomeScreen(
                    language = language,
                    localProgress = localProgress,
                    localMode = localMode,
                    selectedWorldId = selectedWorldId,
                    selectedTheme = selectedTheme,
                    highestUnlockedLevel = viewModel.highestUnlockedLevel(localProgress),
                    onSelectWorld = viewModel::selectWorld,
                    onOpenLevel = viewModel::openLevel,
                    onOpenStore = { shopOpen = true },
                    onOpenThemes = viewModel::openThemeStudio,
                    onToggleLanguage = viewModel::toggleLanguage
                )
            }

            is AppScreen.Game -> {
                val bestRecord = localProgress.levels[activeScreen.levelNumber]
                GameScreen(
                    language = language,
                    puzzleState = puzzleState,
                    adShowing = adShowing,
                    busy = busy || !localProgress.isLoaded,
                    wallet = localProgress.wallet,
                    onRetrySave = viewModel::saveWin,
                    onDoubleReward = viewModel::doubleReward,
                    onContinueWithGold = viewModel::continueWithGold,
                    onOpenStore = { shopOpen = true },
                    boardTheme = selectedTheme,
                    isThemeStudioOpen = isThemeStudioOpen,
                    bestRecord = bestRecord,
                    onBack = viewModel::exitToHome,
                    onBlockMoved = viewModel::onBlockMoved,
                    onUndo = viewModel::undoMove,
                    onHint = viewModel::onHintClicked,
                    onRestart = viewModel::restartLevel,
                    onNextLevel = viewModel::advanceLevel,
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
                onSelectTheme = { viewModel.selectTheme(it) },
                onDismiss = viewModel::closeThemeStudio
            )
        }
        if (shopOpen) {
            ShopDialog(
                language = language,
                progress = localProgress,
                localMode = localMode,
                busy = busy || adShowing,
                privacyRequired = privacyRequired,
                onBuy = viewModel::buyProduct,
                onBuyTheme = { viewModel.selectTheme(it, purchase = true) },
                onWatchHint = viewModel::watchForHintCard,
                onRefillHearts = viewModel::refillHearts,
                onTestBundle = viewModel::activateTestBundle,
                onPrivacy = ads::privacyOptions,
                onSignOut = onSignOut,
                onDismiss = { shopOpen = false }
            )
        }
        message?.let { details ->
            AlertDialog(
                onDismissRequest = viewModel::dismissMessage,
                text = { Text(details) },
                confirmButton = {
                    TextButton(onClick = viewModel::dismissMessage) {
                        Text(if (language == AppLanguage.ARABIC) "حسنًا" else "OK")
                    }
                }
            )
        }
    }
}
