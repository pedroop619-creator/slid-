package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.engine.Orientation
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.BoardTheme
import com.example.ui.theme.BoardThemes
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepSpaceSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SubtleOutline
import java.util.Locale

@Composable
fun ThemeStudioDialog(
    language: AppLanguage,
    totalStars: Int,
    selectedTheme: BoardTheme,
    onSelectTheme: (BoardTheme) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = stringsFor(language)
    var lockedNotice by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 640.dp)
                .testTag("theme_studio_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = DeepSpaceSurface,
            border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.45f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row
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
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ElectricCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.themesStudioTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.themesStudioSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_theme_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.closeButtonLabel,
                            tint = MutedLavender,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Star Balance & Unlocked Counter Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ElevatedCardSurface,
                        border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = RadiantGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "$totalStars ★",
                                style = MaterialTheme.typography.labelLarge,
                                color = RadiantGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "${BoardThemes.unlockedCount(totalStars)} / ${BoardThemes.all.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldMint,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Feedback banner if user taps a locked theme
                lockedNotice?.let { notice ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CoralFlame.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, CoralFlame.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.labelMedium,
                            color = CrispWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Responsive 2-Column 3D Theme Gallery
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
                        val isUnlocked = theme.isUnlocked(totalStars)
                        val isEquipped = theme.id == selectedTheme.id
                        ThemePreviewCard(
                            theme = theme,
                            language = language,
                            totalStars = totalStars,
                            isUnlocked = isUnlocked,
                            isEquipped = isEquipped,
                            equippedLabel = strings.themeEquippedBadge,
                            equipLabel = strings.themeEquipButton,
                            starsRequiredText = String.format(
                                Locale.getDefault(),
                                strings.themeStarsRequiredFormat,
                                theme.requiredStars
                            ),
                            onClick = {
                                if (isUnlocked) {
                                    lockedNotice = null
                                    onSelectTheme(theme)
                                } else {
                                    val missing = (theme.requiredStars - totalStars).coerceAtLeast(1)
                                    lockedNotice = String.format(
                                        Locale.getDefault(),
                                        strings.themeLockedToastFormat,
                                        missing
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    theme: BoardTheme,
    language: AppLanguage,
    totalStars: Int,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    equippedLabel: String,
    equipLabel: String,
    starsRequiredText: String,
    onClick: () -> Unit
) {
    val borderColor = when {
        isEquipped -> EmeraldMint
        isUnlocked -> theme.chassisBorderMid.copy(alpha = 0.7f)
        else -> SubtleOutline.copy(alpha = 0.55f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("theme_card_${theme.id}"),
        shape = RoundedCornerShape(20.dp),
        color = ElevatedCardSurface,
        border = BorderStroke(width = if (isEquipped) 2.2.dp else 1.2.dp, color = borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Live Mini 3D Textured Board Swatch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(theme.chassisFrameLight, theme.chassisFrameDark)
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        color = theme.chassisBorderStart.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(6.dp)
            ) {
                Mini3DBoardPreview(
                    theme = theme,
                    modifier = Modifier.fillMaxSize()
                )

                if (!isUnlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.42f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DeepSpaceSurface.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = RadiantGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${theme.requiredStars} ★",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Title & Texture Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = theme.localizedName(language),
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispWhite,
                    fontWeight = FontWeight.Bold,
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

            // Action Footer / Unlock Progress
            when {
                isEquipped -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 34.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldMint.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, EmeraldMint)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldMint,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = equippedLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldMint,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                isUnlocked -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 34.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = theme.exitAccent.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, theme.exitAccent.copy(alpha = 0.75f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = equipLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }
                }

                else -> {
                    val progress = if (theme.requiredStars > 0) {
                        (totalStars.toFloat() / theme.requiredStars.toFloat()).coerceIn(0f, 1f)
                    } else {
                        1f
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = RadiantGold,
                            trackColor = DeepSpaceSurface
                        )
                        Text(
                            text = starsRequiredText,
                            style = MaterialTheme.typography.labelSmall,
                            color = RadiantGold,
                            maxLines = 1
                        )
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
            .clip(RoundedCornerShape(10.dp))
            .background(theme.wellBg)
    ) {
        val pad = 4.dp.toPx()
        val innerW = (size.width - pad * 2).coerceAtLeast(24f)
        val innerH = (size.height - pad * 2).coerceAtLeast(24f)

        // Subtle miniature socket grid background
        val cols = 4
        val rows = 2
        val cw = innerW / cols
        val ch = innerH / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                drawRoundRect(
                    color = theme.socketNormalStart,
                    topLeft = Offset(pad + c * cw + 2f, pad + r * ch + 2f),
                    size = Size(cw - 4f, ch - 4f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }

        val extX = 3.dp.toPx()
        val extY = 4.dp.toPx()
        val corner = 7.dp.toPx()

        // Mini Hero 3D Block (top-left, 2 cols x 1 row)
        drawSculpted3DBlock(
            palette = theme.heroPalette,
            texture = theme.texture,
            orientation = Orientation.HORIZONTAL,
            isHero = true,
            theme = theme,
            topLeftX = pad + 2f,
            topLeftY = pad + 2f,
            deckW = (cw * 2f - extX - 6f).coerceAtLeast(16f),
            deckH = (ch - extY - 5f).coerceAtLeast(12f),
            extrudeX = extX,
            extrudeY = extY,
            corner = corner,
            seed = 1
        )

        // Mini Coral 3D Block (bottom-left, 2 cols x 1 row)
        drawSculpted3DBlock(
            palette = theme.coralPalette,
            texture = theme.texture,
            orientation = Orientation.HORIZONTAL,
            isHero = false,
            theme = theme,
            topLeftX = pad + 2f,
            topLeftY = pad + ch + 2f,
            deckW = (cw * 2f - extX - 6f).coerceAtLeast(16f),
            deckH = (ch - extY - 5f).coerceAtLeast(12f),
            extrudeX = extX,
            extrudeY = extY,
            corner = corner,
            seed = 2
        )

        // Mini Cyan 3D Block (vertical, col 2, 1 col x 2 rows)
        drawSculpted3DBlock(
            palette = theme.cyanPalette,
            texture = theme.texture,
            orientation = Orientation.VERTICAL,
            isHero = false,
            theme = theme,
            topLeftX = pad + cw * 2f + 2f,
            topLeftY = pad + 2f,
            deckW = (cw - extX - 5f).coerceAtLeast(12f),
            deckH = (ch * 2f - extY - 6f).coerceAtLeast(18f),
            extrudeX = extX,
            extrudeY = extY,
            corner = corner,
            seed = 3
        )

        // Mini Emerald 3D Block (vertical, col 3, 1 col x 2 rows)
        drawSculpted3DBlock(
            palette = theme.emeraldPalette,
            texture = theme.texture,
            orientation = Orientation.VERTICAL,
            isHero = false,
            theme = theme,
            topLeftX = pad + cw * 3f + 2f,
            topLeftY = pad + 2f,
            deckW = (cw - extX - 5f).coerceAtLeast(12f),
            deckH = (ch * 2f - extY - 6f).coerceAtLeast(18f),
            extrudeX = extX,
            extrudeY = extY,
            corner = corner,
            seed = 4
        )
    }
}
