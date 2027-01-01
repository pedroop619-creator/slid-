package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PlayerSettingsEntity
import com.example.engine.Orientation
import com.example.monetization.HeartsRegenStatus
import com.example.monetization.ShopCatalog
import com.example.monetization.ShopItem
import com.example.monetization.ShopItemId
import com.example.monetization.ShopShortfallOffer
import com.example.monetization.ShopTab
import com.example.monetization.UsdBundle
import com.example.monetization.UsdBundleId
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.GameStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.BlockTextureType
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepSpaceSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.SunsetTangerine
import com.example.viewmodel.ShopFeedback
import com.example.viewmodel.ShopUiState
import java.util.Locale

@Composable
fun ShopDialog(
    language: AppLanguage,
    shopState: ShopUiState,
    settings: PlayerSettingsEntity,
    authoritativeCoins: Int,
    heartsStatus: HeartsRegenStatus,
    totalStars: Int,
    selectedTheme: BoardTheme,
    unlimitedAdReady: Boolean,
    starterOfferAvailable: Boolean,
    onSelectTab: (ShopTab) -> Unit,
    onPurchaseUsdBundle: (UsdBundleId) -> Unit,
    onPurchaseItem: (ShopItemId) -> Unit,
    onSelectOrPurchaseTheme: (BoardTheme) -> Unit,
    onWatchAdForUnlimitedOrHeart: () -> Unit,
    onWatchAdForCoins: () -> Unit,
    onWatchAdForHint: () -> Unit,
    onWatchAdForShortfall: () -> Unit,
    onOpenPiggyBank: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = stringsFor(language)
    val purchasedThemes = settings.purchasedThemesSet()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card3D(
            topColor = Color(0xFF211C52),
            bottomColor = Color(0xFF100E2E),
            lipColor = Color(0xFF070619),
            borderColor = RadiantGold.copy(alpha = 0.72f),
            cornerRadius = 30.dp,
            lipHeight = 7.dp,
            borderWidth = 1.8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .widthIn(max = 660.dp)
                .testTag("shop_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. 3D Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFF3E347E), Color(0xFF1F1A4B)))
                                )
                                .border(1.3.dp, RadiantGold.copy(alpha = 0.75f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon3DShopVault(modifier = Modifier.size(30.dp))
                        }
                        Column {
                            Text(
                                text = strings.shopTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = RadiantGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (settings.adsRemoved) strings.shopAdsRemovedBadge else strings.shopHeroBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (settings.adsRemoved) EmeraldMint else ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_shop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.closeButtonLabel,
                            tint = CrispWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // 2. Clean Non-Overlapping 3D Wallet Strip (single source of truth for coins across all tabs)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WalletChip3D(
                        tint = RadiantGold,
                        text = "$authoritativeCoins",
                        iconContent = { Icon3DCoin(modifier = Modifier.size(18.dp)) }
                    )
                    WalletChip3D(
                        tint = ElectricCyan,
                        text = "$totalStars",
                        iconContent = {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(17.dp))
                        }
                    )
                    WalletChip3D(
                        tint = AmethystGlow,
                        text = "×${settings.bonusHints}",
                        iconContent = { Icon3DHintCrystal(modifier = Modifier.size(18.dp)) }
                    )
                    WalletChip3D(
                        tint = SunsetTangerine,
                        text = "×${settings.extraTimeBoosters}",
                        iconContent = { Icon3DChronoCube(modifier = Modifier.size(18.dp)) }
                    )
                }

                // 3. 3-Tab 3D Segmented Switcher (USD $ | Coins | 3D Themes)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShopTab3DButton(
                        label = strings.shopTabBundles,
                        selected = shopState.activeTab == ShopTab.BUNDLES,
                        topSelected = Color(0xFFFFEA85),
                        bottomSelected = Color(0xFFE08B00),
                        lipSelected = Color(0xFF7D4900),
                        borderSelected = Color(0xFFFFF6CC),
                        selectedTextColor = Color(0xFF2B1C00),
                        onClick = { onSelectTab(ShopTab.BUNDLES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_tab_bundles")
                    )
                    ShopTab3DButton(
                        label = strings.shopTabItems,
                        selected = shopState.activeTab == ShopTab.ITEMS,
                        topSelected = Color(0xFFFF5C8A),
                        bottomSelected = Color(0xFFC81D52),
                        lipSelected = Color(0xFF6E0B2A),
                        borderSelected = Color(0xFFFFB0C8),
                        selectedTextColor = CrispWhite,
                        onClick = { onSelectTab(ShopTab.ITEMS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_tab_items")
                    )
                    ShopTab3DButton(
                        label = strings.shopTabThemes,
                        selected = shopState.activeTab == ShopTab.THEMES,
                        topSelected = Color(0xFF39E3FF),
                        bottomSelected = Color(0xFF0087BF),
                        lipSelected = Color(0xFF00486E),
                        borderSelected = Color(0xFFA8F4FF),
                        selectedTextColor = CrispWhite,
                        onClick = { onSelectTab(ShopTab.THEMES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_tab_themes")
                    )
                }

                // 4. Contextual Smart Shortfall Ad Banner (1..100 missing coins!)
                shopState.shortfallOffer?.let { offer ->
                    SmartShortfallAdBanner(
                        language = language,
                        strings = strings,
                        offer = offer,
                        onWatchAd = onWatchAdForShortfall
                    )
                }

                // 5. Feedback Banner
                shopState.feedbackMessageKey?.let { fb ->
                    val (msg, accent) = when (fb) {
                        ShopFeedback.PURCHASE_SUCCESS -> strings.shopPurchaseSuccess to EmeraldMint
                        ShopFeedback.BUNDLE_SUCCESS -> strings.shopBundleSuccess to RadiantGold
                        ShopFeedback.NOT_ENOUGH_COINS -> strings.shopNotEnoughCoins to CoralFlame
                        ShopFeedback.HEARTS_ALREADY_FULL -> strings.shopHeartsAlreadyFull to ElectricCyan
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.18f),
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.72f))
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = CrispWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                // 6. Active Tab Content
                when (shopState.activeTab) {
                    ShopTab.BUNDLES -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Shop3DHeroBanner(strings = strings)
                            }

                            if (starterOfferAvailable) {
                                item {
                                    UsdBundle3DCard(
                                        bundle = ShopCatalog.starterFlashBundle,
                                        language = language,
                                        accent = CoralFlame,
                                        adsAlreadyRemoved = false,
                                        adsRemovedLabel = strings.shopAdsRemovedBadge,
                                        onBuy = { onPurchaseUsdBundle(UsdBundleId.STARTER_FLASH) }
                                    )
                                }
                            }

                            // 3D Golden Piggy Bank shortcut card
                            item {
                                ShopPiggyBankRowCard(
                                    strings = strings,
                                    piggyCoins = settings.piggyBankCoins,
                                    onClick = onOpenPiggyBank
                                )
                            }

                            item {
                                Text(
                                    text = strings.shopUsdSectionHeader,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            items(ShopCatalog.usdBundles, key = { it.id.name }) { bundle ->
                                val accent = when (bundle.id) {
                                    UsdBundleId.REMOVE_ADS -> ElectricCyan
                                    UsdBundleId.HERO_BUNDLE -> EmeraldMint
                                    else -> RadiantGold
                                }
                                UsdBundle3DCard(
                                    bundle = bundle,
                                    language = language,
                                    accent = accent,
                                    adsAlreadyRemoved = settings.adsRemoved && bundle.id == UsdBundleId.REMOVE_ADS,
                                    adsRemovedLabel = strings.shopAdsRemovedBadge,
                                    onBuy = { onPurchaseUsdBundle(bundle.id) }
                                )
                            }
                        }
                    }

                    ShopTab.ITEMS -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                HeartsRegen3DDashboardCard(
                                    strings = strings,
                                    heartsStatus = heartsStatus
                                )
                            }

                            item {
                                Text(
                                    text = strings.shopFreeRewardsHeader,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldMint,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FreeAdReward3DCard(
                                        accent = Color(0xFFFF4D7D),
                                        title = if (unlimitedAdReady) {
                                            strings.shopWatchAdUnlimitedTitle
                                        } else {
                                            strings.shopWatchAdHeartTitle
                                        },
                                        buttonLabel = strings.shopWatchAdButton,
                                        enabled = !heartsStatus.isUnlimited && (unlimitedAdReady || !heartsStatus.isFull),
                                        onClick = onWatchAdForUnlimitedOrHeart,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("shop_ad_heart_card"),
                                        icon3D = { Icon3DHeart(filled = true, modifier = Modifier.size(34.dp)) }
                                    )
                                    FreeAdReward3DCard(
                                        accent = RadiantGold,
                                        title = strings.shopWatchAdCoinsTitle,
                                        buttonLabel = strings.shopWatchAdButton,
                                        enabled = true,
                                        onClick = onWatchAdForCoins,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("shop_ad_coins_card"),
                                        icon3D = { Icon3DCoin(modifier = Modifier.size(34.dp)) }
                                    )
                                    FreeAdReward3DCard(
                                        accent = ElectricCyan,
                                        title = strings.shopWatchAdHintTitle,
                                        buttonLabel = strings.shopWatchAdButton,
                                        enabled = true,
                                        onClick = onWatchAdForHint,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("shop_ad_hint_card"),
                                        icon3D = { Icon3DHintCrystal(modifier = Modifier.size(34.dp)) }
                                    )
                                }
                            }

                            item {
                                Text(
                                    text = strings.shopBoostersSectionHeader,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            items(ShopCatalog.items, key = { it.id.name }) { item ->
                                val needsHeartRoom = item.id == ShopItemId.HEART_SPEEDUP_5M ||
                                    item.id == ShopItemId.HEART_ONE ||
                                    item.id == ShopItemId.HEART_FULL
                                ShopItem3DRowCard(
                                    item = item,
                                    language = language,
                                    canAfford = authoritativeCoins >= item.coinPrice,
                                    disabledBecauseFull = needsHeartRoom && heartsStatus.isFull,
                                    onBuy = { onPurchaseItem(item.id) }
                                )
                            }
                        }
                    }

                    ShopTab.THEMES -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 148.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(BoardThemes.all, key = { it.id }) { theme ->
                                val isUnlocked = ShopCatalog.isThemeUnlocked(theme, totalStars, purchasedThemes)
                                val isEquipped = theme.id == selectedTheme.id
                                val coinPrice = ShopCatalog.themeCoinPrice(theme)
                                ShopTheme3DPreviewCard(
                                    theme = theme,
                                    language = language,
                                    strings = strings,
                                    totalStars = totalStars,
                                    coinPrice = coinPrice,
                                    canAffordCoins = authoritativeCoins >= coinPrice,
                                    isUnlocked = isUnlocked,
                                    isEquipped = isEquipped,
                                    onClick = { onSelectOrPurchaseTheme(theme) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartShortfallAdBanner(
    language: AppLanguage,
    strings: GameStrings,
    offer: ShopShortfallOffer,
    onWatchAd: () -> Unit
) {
    val itemName = if (language == AppLanguage.ARABIC) offer.itemTitleAr else offer.itemTitleEn
    Card3D(
        topColor = Color(0xFF422C10),
        bottomColor = Color(0xFF241706),
        lipColor = Color(0xFF140B02),
        borderColor = RadiantGold,
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_shortfall_ad_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon3DCoin(modifier = Modifier.size(30.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = String.format(Locale.getDefault(), strings.shopShortfallOfferFormat, offer.missingCoins, itemName),
                    style = MaterialTheme.typography.labelMedium,
                    color = CrispWhite,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button3D(
                topColor = Color(0xFF55FFB0),
                bottomColor = Color(0xFF14C278),
                lipColor = Color(0xFF0A663F),
                borderColor = Color(0xFFA8FFD8),
                onClick = onWatchAd,
                cornerRadius = 13.dp,
                lipHeight = 3.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("shop_shortfall_watch_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon3DPlayReward(modifier = Modifier.size(16.dp))
                    Text(
                        text = String.format(Locale.getDefault(), strings.shopShortfallWatchButtonFormat, offer.missingCoins),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF042619),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopPiggyBankRowCard(
    strings: GameStrings,
    piggyCoins: Int,
    onClick: () -> Unit
) {
    val cap = PlayerSettingsEntity.PIGGY_BANK_CAPACITY
    val clampedPiggy = piggyCoins.coerceIn(0, cap)
    val ready = clampedPiggy >= cap
    Card3D(
        topColor = Color(0xFF473010),
        bottomColor = Color(0xFF261907),
        lipColor = Color(0xFF140C03),
        borderColor = if (ready) EmeraldMint else RadiantGold.copy(alpha = 0.8f),
        cornerRadius = 20.dp,
        lipHeight = 5.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_piggy_bank_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.radialGradient(listOf(RadiantGold.copy(alpha = 0.36f), Color(0xFF221406))))
                    .border(1.2.dp, RadiantGold, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Savings, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(32.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.piggyBankTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = RadiantGold,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { (clampedPiggy.toFloat() / cap.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (ready) EmeraldMint else RadiantGold,
                    trackColor = Color(0xFF140C02)
                )
                Text(
                    text = formatPiggyCounter(clampedPiggy, cap),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (ready) EmeraldMint else CrispWhite,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (ready) EmeraldMint else RadiantGold.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, if (ready) CrispWhite else RadiantGold)
            ) {
                Text(
                    text = formatUsdPrice(ShopCatalog.PIGGY_BANK_PRICE_USD),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (ready) Color(0xFF032616) else RadiantGold,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun UsdBundle3DCard(
    bundle: UsdBundle,
    language: AppLanguage,
    accent: Color,
    adsAlreadyRemoved: Boolean,
    adsRemovedLabel: String,
    onBuy: () -> Unit
) {
    val badge = if (language == AppLanguage.ARABIC) bundle.badgeAr else bundle.badgeEn
    val title = if (language == AppLanguage.ARABIC) bundle.titleAr else bundle.titleEn
    val subtitle = if (language == AppLanguage.ARABIC) bundle.subtitleAr else bundle.subtitleEn

    Card3D(
        topColor = Color(0xFF2D2461),
        bottomColor = Color(0xFF18143D),
        lipColor = Color(0xFF0C0A24),
        borderColor = accent.copy(alpha = 0.78f),
        cornerRadius = 20.dp,
        lipHeight = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("usd_bundle_${bundle.id.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.36f), Color(0xFF16133B))))
                    .border(1.2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                when (bundle.id) {
                    UsdBundleId.STARTER_FLASH -> Icon(
                        Icons.Filled.LocalOffer,
                        contentDescription = null,
                        tint = RadiantGold,
                        modifier = Modifier.size(32.dp)
                    )
                    UsdBundleId.REMOVE_ADS -> Icon3DShopVault(modifier = Modifier.size(36.dp))
                    UsdBundleId.HERO_BUNDLE -> Icon3DHeart(filled = true, modifier = Modifier.size(36.dp))
                    else -> Icon3DCoin(modifier = Modifier.size(36.dp))
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispWhite,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = accent.copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, accent.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (adsAlreadyRemoved) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldMint.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, EmeraldMint)
                ) {
                    Text(
                        text = adsRemovedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldMint,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            } else {
                Button3D(
                    topColor = Color(0xFF54FF9E),
                    bottomColor = EmeraldMint,
                    lipColor = Color(0xFF008542),
                    borderColor = Color(0xFFB8FFDA),
                    onClick = onBuy,
                    cornerRadius = 15.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = formatUsdPrice(bundle.priceUsd),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF032616),
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Shop3DHeroBanner(strings: GameStrings) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_shop_3d_banner_1798817612327)
    } else {
        null
    }

    Card3D(
        topColor = Color(0xFF28215E),
        bottomColor = Color(0xFF151238),
        lipColor = Color(0xFF0A081E),
        borderColor = RadiantGold.copy(alpha = 0.65f),
        cornerRadius = 22.dp,
        lipHeight = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(118.dp)
            .testTag("shop_3d_hero_banner")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_shop_3d_banner_1798817612327,
                contentDescription = strings.shopHeroBadge,
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.6f to Color.Transparent,
                            1f to NightIndigoBg.copy(alpha = 0.72f)
                        )
                    )
            )
        }
    }
}

@Composable
private fun HeartsRegen3DDashboardCard(
    strings: GameStrings,
    heartsStatus: HeartsRegenStatus
) {
    val isUnlimited = heartsStatus.isUnlimited
    val heartPink = if (isUnlimited) RadiantGold else Color(0xFFFF4D7D)
    val intervalSec = (PlayerSettingsEntity.HEART_REGEN_INTERVAL_MILLIS / 1000L).toFloat()
    val regenProgress = heartsStatus.secondsToNextHeart?.let { rem ->
        ((intervalSec - rem) / intervalSec).coerceIn(0f, 1f)
    } ?: 1f

    Card3D(
        topColor = if (isUnlimited) Color(0xFF473510) else Color(0xFF2E1E52),
        bottomColor = if (isUnlimited) Color(0xFF261B06) else Color(0xFF1A143A),
        lipColor = if (isUnlimited) Color(0xFF140D02) else Color(0xFF0E0A22),
        borderColor = heartPink.copy(alpha = 0.80f),
        cornerRadius = 22.dp,
        lipHeight = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_hearts_dashboard")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..heartsStatus.maxHearts) {
                    Icon3DHeart(
                        filled = isUnlimited || i <= heartsStatus.hearts,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = when {
                    isUnlimited -> RadiantGold.copy(alpha = 0.24f)
                    heartsStatus.isFull -> EmeraldMint.copy(alpha = 0.16f)
                    else -> heartPink.copy(alpha = 0.22f)
                },
                border = BorderStroke(
                    width = 1.2.dp,
                    color = when {
                        isUnlimited -> RadiantGold
                        heartsStatus.isFull -> EmeraldMint.copy(alpha = 0.65f)
                        else -> heartPink.copy(alpha = 0.8f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isUnlimited) Icons.Filled.AllInclusive else Icons.Filled.Timer,
                        contentDescription = null,
                        tint = when {
                            isUnlimited -> RadiantGold
                            heartsStatus.isFull -> EmeraldMint
                            else -> heartPink
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when {
                            isUnlimited -> String.format(
                                Locale.getDefault(),
                                strings.heartsUnlimitedLabelFormat,
                                formatCountdownMMSS(heartsStatus.unlimitedRemainingSeconds ?: 0)
                            )
                            heartsStatus.secondsToNextHeart != null -> String.format(
                                Locale.getDefault(),
                                strings.nextHeartInFormat,
                                formatCountdownMMSS(heartsStatus.secondsToNextHeart)
                            )
                            else -> strings.heartsFullLabel
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = when {
                            isUnlimited -> RadiantGold
                            heartsStatus.isFull -> EmeraldMint
                            else -> CrispWhite
                        },
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (!heartsStatus.isFull) {
                LinearProgressIndicator(
                    progress = { regenProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = heartPink,
                    trackColor = DeepSpaceSurface
                )
            }

            Text(
                text = strings.heartRegenRateInfo,
                style = MaterialTheme.typography.labelSmall,
                color = MutedLavender
            )
        }
    }
}

@Composable
private fun WalletChip3D(
    tint: Color,
    text: String,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Card3D(
        topColor = Color(0xFF282357),
        bottomColor = Color(0xFF18153B),
        lipColor = Color(0xFF0C0A21),
        borderColor = tint.copy(alpha = 0.62f),
        cornerRadius = 13.dp,
        lipHeight = 3.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            iconContent()
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = CrispWhite,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun ShopTab3DButton(
    label: String,
    selected: Boolean,
    topSelected: Color,
    bottomSelected: Color,
    lipSelected: Color,
    borderSelected: Color,
    selectedTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button3D(
        topColor = if (selected) topSelected else Color(0xFF262354),
        bottomColor = if (selected) bottomSelected else Color(0xFF19163B),
        lipColor = if (selected) lipSelected else Color(0xFF0E0C24),
        borderColor = if (selected) borderSelected else SubtleOutline,
        onClick = onClick,
        cornerRadius = 15.dp,
        lipHeight = if (selected) 5.dp else 3.dp,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) selectedTextColor else MutedLavender,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun FreeAdReward3DCard(
    accent: Color,
    title: String,
    buttonLabel: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon3D: @Composable () -> Unit
) {
    Card3D(
        topColor = if (enabled) Color(0xFF2E2661) else Color(0xFF1D1A3D),
        bottomColor = if (enabled) Color(0xFF1A1640) else Color(0xFF14122E),
        lipColor = Color(0xFF0B0920),
        borderColor = if (enabled) accent.copy(alpha = 0.72f) else SubtleOutline.copy(alpha = 0.4f),
        cornerRadius = 18.dp,
        lipHeight = 5.dp,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 116.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = if (enabled) 0.30f else 0.08f), Color(0xFF131032))
                        )
                    )
                    .border(1.dp, accent.copy(alpha = if (enabled) 0.55f else 0.2f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                icon3D()
            }

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) CrispWhite else MutedLavender.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (enabled) Color(0xFF0C784D) else Color(0xFF141630))
                    .padding(bottom = 2.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (enabled) Brush.verticalGradient(listOf(Color(0xFF55FFB0), Color(0xFF18C97E)))
                        else Brush.verticalGradient(listOf(DeepSpaceSurface, DeepSpaceSurface))
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon3DPlayReward(modifier = Modifier.size(14.dp))
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (enabled) Color(0xFF042619) else MutedLavender,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItem3DRowCard(
    item: ShopItem,
    language: AppLanguage,
    canAfford: Boolean,
    disabledBecauseFull: Boolean,
    onBuy: () -> Unit
) {
    val accent = when (item.id) {
        ShopItemId.HEART_SPEEDUP_5M -> EmeraldMint
        ShopItemId.HEART_ONE, ShopItemId.HEART_FULL -> Color(0xFFFF4D7D)
        ShopItemId.UNLIMITED_HEARTS_15M -> RadiantGold
        ShopItemId.HINTS_PACK_3, ShopItemId.HINTS_PACK_10 -> ElectricCyan
        ShopItemId.EXTRA_TIME_PACK_3 -> SunsetTangerine
    }
    val badge = if (language == AppLanguage.ARABIC) item.badgeAr else item.badgeEn

    Card3D(
        topColor = Color(0xFF282358),
        bottomColor = Color(0xFF17143A),
        lipColor = Color(0xFF0C0A22),
        borderColor = accent.copy(alpha = 0.58f),
        cornerRadius = 20.dp,
        lipHeight = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_item_${item.id.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0F0C29))
                    .padding(bottom = 3.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.34f), Color(0xFF1B1745))
                        )
                    )
                    .border(1.2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                when (item.id) {
                    ShopItemId.HEART_SPEEDUP_5M -> Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = EmeraldMint,
                        modifier = Modifier.size(34.dp)
                    )
                    ShopItemId.HEART_ONE -> Icon3DHeart(filled = true, modifier = Modifier.size(36.dp))
                    ShopItemId.HEART_FULL -> {
                        Box(contentAlignment = Alignment.Center) {
                            Icon3DHeart(
                                filled = true,
                                modifier = Modifier
                                    .size(26.dp)
                                    .offset(x = (-9).dp, y = (-4).dp)
                            )
                            Icon3DHeart(
                                filled = true,
                                modifier = Modifier
                                    .size(26.dp)
                                    .offset(x = 9.dp, y = (-4).dp)
                            )
                            Icon3DHeart(
                                filled = true,
                                modifier = Modifier
                                    .size(32.dp)
                                    .offset(y = 5.dp)
                            )
                        }
                    }
                    ShopItemId.UNLIMITED_HEARTS_15M -> Icon(
                        imageVector = Icons.Filled.AllInclusive,
                        contentDescription = null,
                        tint = RadiantGold,
                        modifier = Modifier.size(36.dp)
                    )
                    ShopItemId.HINTS_PACK_3 -> Icon3DHintCrystal(modifier = Modifier.size(38.dp))
                    ShopItemId.HINTS_PACK_10 -> {
                        Box(contentAlignment = Alignment.Center) {
                            Icon3DHintCrystal(
                                modifier = Modifier
                                    .size(30.dp)
                                    .offset(x = (-8).dp, y = (-2).dp)
                            )
                            Icon3DHintCrystal(
                                modifier = Modifier
                                    .size(36.dp)
                                    .offset(x = 6.dp, y = 3.dp)
                            )
                        }
                    }
                    ShopItemId.EXTRA_TIME_PACK_3 -> Icon3DChronoCube(modifier = Modifier.size(38.dp))
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.ARABIC) item.titleAr else item.titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        color = CrispWhite,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = EmeraldMint.copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, EmeraldMint.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldMint,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = if (language == AppLanguage.ARABIC) item.subtitleAr else item.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button3D(
                topColor = if (canAfford) Color(0xFFFFEA85) else Color(0xFF2D2B54),
                bottomColor = if (canAfford) Color(0xFFFFAF1A) else Color(0xFF1F1D42),
                lipColor = if (canAfford) Color(0xFF995B00) else Color(0xFF110F29),
                borderColor = if (canAfford) Color(0xFFFFF6CC) else SubtleOutline,
                enabled = !disabledBecauseFull,
                onClick = onBuy,
                cornerRadius = 15.dp,
                lipHeight = 4.dp,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon3DCoin(modifier = Modifier.size(19.dp))
                    Text(
                        text = item.coinPrice.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canAfford && !disabledBecauseFull) Color(0xFF2B1C00) else MutedLavender,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopTheme3DPreviewCard(
    theme: BoardTheme,
    language: AppLanguage,
    strings: GameStrings,
    totalStars: Int,
    coinPrice: Int,
    canAffordCoins: Boolean,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isEquipped -> EmeraldMint
        isUnlocked -> theme.chassisBorderMid.copy(alpha = 0.85f)
        else -> SubtleOutline.copy(alpha = 0.6f)
    }

    Card3D(
        topColor = Color(0xFF282359),
        bottomColor = Color(0xFF17143A),
        lipColor = if (isEquipped) Color(0xFF0A6642) else Color(0xFF0C0A22),
        borderColor = borderColor,
        cornerRadius = 22.dp,
        lipHeight = 5.dp,
        borderWidth = if (isEquipped) 2.2.dp else 1.3.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_card_${theme.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(theme.chassisFrameLight, theme.chassisFrameDark)))
                    .border(1.3.dp, theme.chassisBorderStart.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                    .padding(6.dp)
            ) {
                Mini3DBoardPreview(theme = theme, modifier = Modifier.fillMaxSize())

                if (!isUnlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.36f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DeepSpaceSurface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.75f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "${theme.requiredStars} ★",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = theme.localizedName(language),
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispWhite,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = theme.localizedSubtitle(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedLavender,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when {
                isEquipped -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 38.dp),
                        shape = RoundedCornerShape(11.dp),
                        color = EmeraldMint.copy(alpha = 0.20f),
                        border = BorderStroke(1.2.dp, EmeraldMint)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.themeEquippedBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldMint,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                isUnlocked -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(theme.exitAccent.copy(alpha = 0.26f))
                            .border(1.2.dp, theme.exitAccent.copy(alpha = 0.85f), RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.themeEquipButton,
                            style = MaterialTheme.typography.labelMedium,
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }

                else -> {
                    val progress = if (theme.requiredStars > 0) {
                        (totalStars.toFloat() / theme.requiredStars.toFloat()).coerceIn(0f, 1f)
                    } else 1f
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = ElectricCyan,
                            trackColor = DeepSpaceSurface
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 36.dp),
                            shape = RoundedCornerShape(11.dp),
                            color = if (canAffordCoins) RadiantGold.copy(alpha = 0.24f) else DeepSpaceSurface,
                            border = BorderStroke(1.1.dp, if (canAffordCoins) RadiantGold else SubtleOutline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon3DCoin(modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${String.format(Locale.getDefault(), strings.themeUnlockCoinsFormat, coinPrice)} • ${
                                        String.format(Locale.getDefault(), strings.themeStarsRequiredFormat, theme.requiredStars)
                                    }",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (canAffordCoins) RadiantGold else MutedLavender,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Mini3DBoardPreview(
    theme: BoardTheme,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(theme.screenBgTop, theme.wellBg)
                )
            )
            .border(1.dp, theme.chassisBorderMid.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
    ) {
        val pad = 5.dp.toPx()
        val innerW = (size.width - pad * 2).coerceAtLeast(36f)
        val innerH = (size.height - pad * 2).coerceAtLeast(28f)

        // Left showcase medallion (38% width): bespoke 3D material specimen matching the approved 3D Skins Gallery
        val emblemW = innerW * 0.37f
        val emblemCenter = Offset(pad + emblemW * 0.5f, pad + innerH * 0.5f)
        val emblemR = minOf(emblemW, innerH) * 0.44f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(theme.exitAccent.copy(alpha = 0.32f), Color.Transparent),
                center = emblemCenter,
                radius = emblemR * 1.45f
            ),
            radius = emblemR * 1.45f,
            center = emblemCenter
        )

        drawThemeMaterialSpecimen(
            texture = theme.texture,
            theme = theme,
            center = emblemCenter,
            radius = emblemR
        )

        // Right mini sculpted 3D board (60% width)
        val boardX = pad + emblemW + 4.dp.toPx()
        val boardW = (size.width - pad - boardX).coerceAtLeast(28f)
        val cols = 3
        val rows = 2
        val cw = boardW / cols
        val ch = innerH / rows

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                drawRoundRect(
                    color = theme.socketNormalStart,
                    topLeft = Offset(boardX + c * cw + 1.5f, pad + r * ch + 1.5f),
                    size = Size(cw - 3f, ch - 3f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }

        val extX = 3.dp.toPx()
        val extY = 4.dp.toPx()
        val corner = 7.dp.toPx()

        drawSculpted3DBlock(
            palette = theme.heroPalette,
            texture = theme.texture,
            orientation = Orientation.HORIZONTAL,
            isHero = true,
            theme = theme,
            topLeftX = boardX + 1.5f,
            topLeftY = pad + 1.5f,
            deckW = (cw * 2f - extX - 4f).coerceAtLeast(14f),
            deckH = (ch - extY - 4f).coerceAtLeast(12f),
            extrudeX = extX,
            extrudeY = extY,
            corner = corner,
            seed = 1
        )

        drawSculpted3DBlock(
            palette = theme.coralPalette,
            texture = theme.texture,
            orientation = Orientation.HORIZONTAL,
            isHero = false,
            theme = theme,
            topLeftX = boardX + 1.5f,
            topLeftY = pad + ch + 1.5f,
            deckW = (cw * 2f - extX - 4f).coerceAtLeast(14f),
            deckH = (ch - extY - 4f).coerceAtLeast(12f),
            extrudeX = extX,
            extrudeY = extY,
            corner = corner,
            seed = 2
        )

        drawSculpted3DBlock(
            palette = theme.cyanPalette,
            texture = theme.texture,
            orientation = Orientation.VERTICAL,
            isHero = false,
            theme = theme,
            topLeftX = boardX + cw * 2f + 1.5f,
            topLeftY = pad + 1.5f,
            deckW = (cw - extX - 4f).coerceAtLeast(10f),
            deckH = (ch * 2f - extY - 4f).coerceAtLeast(18f),
            extrudeX = extX,
            extrudeY = extY,
            corner = corner,
            seed = 3
        )
    }
}

private fun DrawScope.drawThemeMaterialSpecimen(
    texture: BlockTextureType,
    theme: BoardTheme,
    center: Offset,
    radius: Float
) {
    when (texture) {
        BlockTextureType.CRYSTAL_BEVEL -> {
            // Faceted Royal Golden Gem
            val outer = Path().apply {
                moveTo(center.x - radius * 0.62f, center.y - radius * 0.78f)
                lineTo(center.x + radius * 0.62f, center.y - radius * 0.78f)
                lineTo(center.x + radius * 1.02f, center.y - radius * 0.16f)
                lineTo(center.x, center.y + radius * 0.96f)
                lineTo(center.x - radius * 1.02f, center.y - radius * 0.16f)
                close()
            }
            drawPath(
                path = outer,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFD700), Color(0xFFFF9800), Color(0xFFB35900)),
                    start = Offset(center.x - radius, center.y - radius),
                    end = Offset(center.x + radius, center.y + radius)
                )
            )
            val crown = Path().apply {
                moveTo(center.x - radius * 0.42f, center.y - radius * 0.52f)
                lineTo(center.x + radius * 0.42f, center.y - radius * 0.52f)
                lineTo(center.x + radius * 0.56f, center.y - radius * 0.16f)
                lineTo(center.x - radius * 0.56f, center.y - radius * 0.16f)
                close()
            }
            drawPath(crown, color = Color.White.copy(alpha = 0.52f))
            drawPath(outer, color = Color(0xFFFFFDE7), style = Stroke(width = 1.4.dp.toPx()))
        }

        BlockTextureType.WOOD_GRAIN -> {
            // Isometric carved Luxury Walnut plank
            val w = radius * 1.75f
            val h = radius * 1.15f
            val top = Offset(center.x - w * 0.5f, center.y - h * 0.55f)
            drawRoundRect(
                color = Color(0xFF422210),
                topLeft = Offset(top.x + 2.5f, top.y + 5f),
                size = Size(w, h),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFD6955B), Color(0xFF9C5E2D), Color(0xFF6B3C19)),
                    start = top,
                    end = Offset(top.x + w, top.y + h)
                ),
                topLeft = top,
                size = Size(w, h),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            for (i in 1..3) {
                val y = top.y + h * (i / 4f)
                drawLine(
                    color = Color(0xFF3E200C).copy(alpha = 0.42f),
                    start = Offset(top.x + 4f, y),
                    end = Offset(top.x + w - 4f, y - 2f),
                    strokeWidth = 1.3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawRoundRect(
                color = Color(0xFFFFDCB0).copy(alpha = 0.5f),
                topLeft = top,
                size = Size(w, h),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        BlockTextureType.NEON_CIRCUIT -> {
            // Luminous Cyan-Magenta Neon Glow slab
            val w = radius * 1.65f
            val h = radius * 1.15f
            val top = Offset(center.x - w * 0.5f, center.y - h * 0.5f)
            drawRoundRect(
                color = Color(0xFF0A0626),
                topLeft = top,
                size = Size(w, h),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF00F0FF), Color(0xFFFF2AD4)),
                    start = top,
                    end = Offset(top.x + w, top.y + h)
                ),
                topLeft = top,
                size = Size(w, h),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                style = Stroke(width = 2.6.dp.toPx())
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.75f),
                topLeft = Offset(top.x + 2.dp.toPx(), top.y + 2.dp.toPx()),
                size = Size(w - 4.dp.toPx(), h - 4.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 0.9.dp.toPx())
            )
        }

        BlockTextureType.CYBER_HEX -> {
            // Cyberpunk 2099 armored cyber core
            val hex = Path().apply {
                for (i in 0 until 6) {
                    val a = Math.toRadians((i * 60 - 30).toDouble())
                    val px = center.x + (kotlin.math.cos(a) * radius * 0.92f).toFloat()
                    val py = center.y + (kotlin.math.sin(a) * radius * 0.92f).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(
                path = hex,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF33265C), Color(0xFF140D2E))
                )
            )
            drawPath(hex, color = Color(0xFFFCE803), style = Stroke(width = 2.dp.toPx()))
            drawCircle(color = Color(0xFF00F5D4), radius = radius * 0.28f, center = center)
        }

        BlockTextureType.FROST_CRYSTAL -> {
            // Refractive Crystal Ice block
            val w = radius * 1.55f
            val h = radius * 1.25f
            val top = Offset(center.x - w * 0.5f, center.y - h * 0.5f)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFE6FAFF), Color(0xFF7ADFFF), Color(0xFF288CC8)),
                    start = top,
                    end = Offset(top.x + w, top.y + h)
                ),
                topLeft = top,
                size = Size(w, h),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
            )
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(top.x + w * 0.18f, top.y + h * 0.78f),
                end = Offset(top.x + w * 0.78f, top.y + h * 0.18f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = top,
                size = Size(w, h),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        BlockTextureType.MAGMA_VEIN -> {
            // Golden Volcano basalt peak with glowing magma veins
            val peak = Path().apply {
                moveTo(center.x - radius * 0.98f, center.y + radius * 0.75f)
                lineTo(center.x - radius * 0.28f, center.y - radius * 0.72f)
                lineTo(center.x + radius * 0.28f, center.y - radius * 0.72f)
                lineTo(center.x + radius * 0.98f, center.y + radius * 0.75f)
                close()
            }
            drawPath(
                path = peak,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF5A372B), Color(0xFF291610))
                )
            )
            val lava = Path().apply {
                moveTo(center.x - radius * 0.18f, center.y - radius * 0.68f)
                lineTo(center.x + radius * 0.18f, center.y - radius * 0.68f)
                lineTo(center.x + radius * 0.08f, center.y + radius * 0.55f)
                lineTo(center.x - radius * 0.14f, center.y + radius * 0.22f)
                close()
            }
            drawPath(
                path = lava,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF176), Color(0xFFFF8F00), Color(0xFFFF3D00))
                )
            )
            drawPath(peak, color = Color(0xFFFFB74D).copy(alpha = 0.7f), style = Stroke(width = 1.3.dp.toPx()))
        }
    }
}
