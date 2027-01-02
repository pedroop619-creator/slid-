package com.example

import com.example.ui.theme.BoardThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardThemesTest {

    @Test
    fun themesCatalogHasSixDistinctTexturesAndAscendingStarRequirements() {
        val themes = BoardThemes.all
        assertEquals(6, themes.size)
        assertEquals(6, themes.map { it.id }.distinct().size)
        assertEquals(6, themes.map { it.texture }.distinct().size)

        for (i in 1 until themes.size) {
            assertTrue(
                "Themes should progress strictly in required stars",
                themes[i].requiredStars > themes[i - 1].requiredStars
            )
        }
    }

    @Test
    fun starUnlockingProgressesCorrectly() {
        BoardThemes.all.forEachIndexed { index, theme ->
            val threshold = index * 150
            assertEquals(threshold, theme.requiredStars)
            assertTrue(theme.isUnlocked(threshold))
            assertEquals(index + 1, BoardThemes.unlockedCount(threshold))
            if (index > 0) assertFalse(theme.isUnlocked(threshold - 1))
        }
    }

    @Test
    fun unknownThemeIdFallsBackToRoyalGem() {
        assertEquals(BoardThemes.RoyalGem, BoardThemes.byId("nonexistent_theme"))
        assertEquals(BoardThemes.Cyberpunk2099, BoardThemes.byId("cyberpunk_2099"))
    }
}
