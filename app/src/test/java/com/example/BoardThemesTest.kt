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
        assertTrue(BoardThemes.RoyalGem.isUnlocked(0))
        assertFalse(BoardThemes.ArtisanWood.isUnlocked(5))
        assertTrue(BoardThemes.ArtisanWood.isUnlocked(6))
        assertFalse(BoardThemes.NeonPulse.isUnlocked(14))
        assertTrue(BoardThemes.NeonPulse.isUnlocked(15))
        assertTrue(BoardThemes.Cyberpunk2099.isUnlocked(30))
        assertEquals(1, BoardThemes.unlockedCount(0))
        assertEquals(2, BoardThemes.unlockedCount(6))
        assertEquals(3, BoardThemes.unlockedCount(15))
        assertEquals(4, BoardThemes.unlockedCount(30))
        assertEquals(5, BoardThemes.unlockedCount(50))
        assertEquals(6, BoardThemes.unlockedCount(80))
    }

    @Test
    fun unknownThemeIdFallsBackToRoyalGem() {
        assertEquals(BoardThemes.RoyalGem, BoardThemes.byId("nonexistent_theme"))
        assertEquals(BoardThemes.Cyberpunk2099, BoardThemes.byId("cyberpunk_2099"))
    }
}
