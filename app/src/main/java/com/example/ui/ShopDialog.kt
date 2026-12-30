package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.monetization.StoreProduct
import com.example.monetization.HEART_INTERVAL_MS
import com.example.monetization.THEME_GOLD_COST
import com.example.monetization.utcDay
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes
import com.example.viewmodel.LocalProgressState

@Composable
fun ShopDialog(
    language: AppLanguage,
    progress: LocalProgressState,
    localMode: Boolean,
    busy: Boolean,
    privacyRequired: Boolean,
    onBuy: (StoreProduct) -> Unit,
    onBuyTheme: (BoardTheme) -> Unit,
    onWatchHint: () -> Unit,
    onRefillHearts: () -> Unit,
    onTestBundle: () -> Unit,
    onPrivacy: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val ar = language == AppLanguage.ARABIC
    fun label(en: String, arabic: String) = if (ar) arabic else en
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(1000)
            value = System.currentTimeMillis()
        }
    }
    val wallet = progress.wallet.regenerateHearts(now)
    val totalStars = progress.levels.values.sumOf { it.stars }
    val canBuy = progress.isLoaded && !busy
    var pendingProduct by remember { mutableStateOf<StoreProduct?>(null) }
    var pendingTheme by remember { mutableStateOf<BoardTheme?>(null) }
    var confirmSignOut by remember { mutableStateOf(false) }
    var confirmRefill by remember { mutableStateOf(false) }
    var confirmBundle by remember { mutableStateOf(false) }

    fun productText(product: StoreProduct): String = when (product) {
        StoreProduct.UNDO_CARD -> label("Undo card · ${product.goldCost} gold", "بطاقة تراجع · ${product.goldCost} ذهب")
        StoreProduct.HINT_CARD -> label("Hint card · ${product.gemCost} gems", "بطاقة تلميح · ${product.gemCost} جوهرة")
        StoreProduct.GEM_PACK -> label("${product.gemReward} gems for ${product.goldCost} gold", "${product.gemReward} جوهرة مقابل ${product.goldCost} ذهب")
        StoreProduct.GOLD_PACK -> label("${product.goldReward} gold for ${product.gemCost} gems", "${product.goldReward} ذهب مقابل ${product.gemCost} جوهرة")
    }

    if (pendingProduct != null || pendingTheme != null || confirmSignOut || confirmRefill || confirmBundle) {
        val product = pendingProduct
        val theme = pendingTheme
        val detail = when {
            product != null -> productText(product)
            theme != null -> label("${theme.nameEn} · $THEME_GOLD_COST gold", "${theme.nameAr} · $THEME_GOLD_COST ذهب")
            confirmRefill -> label("Refill hearts for 20 gold?", "تعبئة القلوب مقابل 20 ذهب؟")
            confirmBundle -> label("Test bundle · No charge · 1 hour of unlimited hearts, 100 gold, 15 gems, and test interstitial removal.", "حزمة تجريبية بلا رسوم · ساعة قلوب غير محدودة و100 ذهب و15 جوهرة وإزالة الإعلانات التجريبية.")
            localMode -> label("Return to the save options? Your local progress stays on this phone.", "العودة إلى خيارات الحفظ؟ يبقى تقدمك المحلي على هذا الهاتف.")
            else -> label("Sign out of your Google account?", "تسجيل الخروج من حساب Google؟")
        }
        val clear = {
            pendingProduct = null
            pendingTheme = null
            confirmSignOut = false
            confirmRefill = false
            confirmBundle = false
        }
        AlertDialog(
            onDismissRequest = clear,
            title = { Text(label("Confirm", "تأكيد")) },
            text = { Text(detail) },
            confirmButton = {
                TextButton(enabled = !busy && (canBuy || confirmSignOut), onClick = {
                    when {
                        product != null -> onBuy(product)
                        theme != null -> onBuyTheme(theme)
                        confirmRefill -> onRefillHearts()
                        confirmBundle -> onTestBundle()
                        else -> onSignOut()
                    }
                    clear()
                }) { Text(label("Confirm", "تأكيد")) }
            },
            dismissButton = { TextButton(onClick = clear) { Text(label("Cancel", "إلغاء")) } }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(label("Store", "المتجر")) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(label("${wallet.gold} gold · ${wallet.gems} gems", "${wallet.gold} ذهب · ${wallet.gems} جوهرة"))
                        val unlimitedMinutes = ((wallet.unlimitedUntilMillis - now).coerceAtLeast(0) + 59_999) / 60_000
                        val refillSeconds = ((wallet.heartAnchorMillis + HEART_INTERVAL_MS - now).coerceAtLeast(0) + 999) / 1000
                        Text(when {
                            unlimitedMinutes > 0 -> label("Unlimited hearts · ${unlimitedMinutes} min", "قلوب غير محدودة · ${unlimitedMinutes} دقيقة")
                            wallet.hearts < 3 -> label("${wallet.hearts}/3 hearts · Next in ${refillSeconds}s", "${wallet.hearts}/3 قلوب · التالي خلال ${refillSeconds} ثانية")
                            else -> label("3/3 hearts", "3/3 قلوب")
                        })
                        Text(label(
                            "${wallet.undoCards} undo cards · ${wallet.availableHints(utcDay())} hints available",
                            "${wallet.undoCards} بطاقة تراجع · ${wallet.availableHints(utcDay())} تلميح متاح"
                        ))
                    }
                }
                items(StoreProduct.entries) { product ->
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        enabled = canBuy && wallet.gold >= product.goldCost && wallet.gems >= product.gemCost,
                        onClick = { pendingProduct = product }
                    ) { Text(productText(product)) }
                }
                item {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        enabled = canBuy && wallet.hearts < 3 && wallet.gold >= 20,
                        onClick = { confirmRefill = true }
                    ) { Text(label("Heart refill · 20 gold", "تعبئة القلوب · 20 ذهب")) }
                    if (com.example.BuildConfig.DEBUG) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            enabled = canBuy && !wallet.testRemoveAds,
                            onClick = { confirmBundle = true }
                        ) { Text(label("Remove Ads · Test bundle", "إزالة الإعلانات · حزمة تجريبية")) }
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            enabled = canBuy,
                            onClick = onWatchHint
                        ) { Text(label("Test ad · Get a hint card", "إعلان اختبار · بطاقة تلميح")) }
                    }
                    Text(label("Themes", "المظاهر"), style = MaterialTheme.typography.titleMedium)
                }
                items(BoardThemes.all, key = { it.id }) { theme ->
                    val owned = theme.isUnlocked(totalStars) || theme.id in wallet.ownedThemes
                    val equipped = theme.id == progress.settings.selectedThemeId
                    val action = when {
                        equipped -> label("Equipped", "مُجهّز")
                        owned -> label("Equip", "تجهيز")
                        else -> label("$THEME_GOLD_COST gold", "$THEME_GOLD_COST ذهب")
                    }
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        enabled = canBuy && !equipped && (owned || wallet.gold >= THEME_GOLD_COST),
                        onClick = { if (owned) onBuyTheme(theme) else pendingTheme = theme }
                    ) {
                        Text(theme.localizedName(language) + " · " + action)
                    }
                }
                item {
                    Text(
                        label("Real-money purchases are not enabled in this build.", "الشراء بالمال الحقيقي غير مفعّل في هذه النسخة."),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    if (privacyRequired) TextButton(onClick = onPrivacy) {
                        Text(label("Ad privacy options", "خيارات خصوصية الإعلانات"))
                    }
                    TextButton(enabled = !busy, onClick = { confirmSignOut = true }) {
                        Text(if (localMode) label("Save options", "خيارات الحفظ") else label("Sign out", "تسجيل الخروج"))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(label("Close", "إغلاق")) } }
    )
}
