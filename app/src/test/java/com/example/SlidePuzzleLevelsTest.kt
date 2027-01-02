package com.example

import com.example.engine.DifficultyTier
import com.example.engine.Orientation
import com.example.engine.SlidePuzzleEngine
import com.example.engine.SlidePuzzleLevels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlidePuzzleLevelsTest {

    @Test
    fun onlyTwilightGateStartsUnlockedAndEveryWorldRequiresAllEarlierLevels() {
        assertEquals(listOf(1), SlidePuzzleLevels.unlockedWorlds(emptySet()).map { it.id })
        assertEquals(listOf(1), SlidePuzzleLevels.unlockedWorlds((1..29).toSet()).map { it.id })
        assertEquals(listOf(1, 2), SlidePuzzleLevels.unlockedWorlds((1..30).toSet()).map { it.id })
        assertEquals(listOf(1, 2), SlidePuzzleLevels.unlockedWorlds((1..59).toSet()).map { it.id })
        assertEquals(listOf(1, 2, 3), SlidePuzzleLevels.unlockedWorlds((1..60).toSet()).map { it.id })
        assertEquals(10, SlidePuzzleLevels.unlockedWorlds((1..300).toSet()).size)
    }

    @Test
    fun laterCompletionCannotUnlockAnIslandWhileAnEarlierLevelIsMissing() {
        val progressWithGap = (1..90).toSet() - 12
        val unlocked = SlidePuzzleLevels.unlockedWorlds(progressWithGap)
        assertEquals(listOf(1), unlocked.map { it.id })
    }

    @Test
    fun all300LevelsAreValidSolvableAndMatchExactParMoves() {
        assertEquals(300, SlidePuzzleLevels.levels.size)
        for (level in SlidePuzzleLevels.levels) {
            val validationError = SlidePuzzleEngine.validateBoard(level.blocks)
            assertNull("Level ${level.number} invalid: $validationError", validationError)

            val optimalMoves = SlidePuzzleEngine.solveOptimalMovesCount(level.blocks)
            assertNotNull("Level ${level.number} must be solvable", optimalMoves)
            assertEquals(
                "Level ${level.number} parMoves must equal exact BFS optimal moves",
                level.parMoves,
                optimalMoves
            )
        }
    }

    @Test
    fun waveDifficultyPatternAndTimedLevelsAreConfigured() {
        val worlds = SlidePuzzleLevels.levels.chunked(SlidePuzzleLevels.LEVELS_PER_WORLD)
        val averages = worlds.map { levels -> levels.map { it.parMoves }.average() }
        assertTrue(averages.zipWithNext().all { (a, b) -> b > a })
        SlidePuzzleLevels.levels.forEachIndexed { index, level ->
            assertEquals(index + 1, level.number)
            assertEquals(if (level.worldId >= 5) 2 else 1, level.blocks.count { it.isHero })
        }
        assertEquals(10, SlidePuzzleLevels.levels.first { it.isTimed }.number)
        val timedLevels = SlidePuzzleLevels.levels.filter { it.isTimed }
        assertTrue("Expected timed challenge levels across 300 stages", timedLevels.size >= 60)
        assertTrue("All timed levels must have positive countdown seconds", timedLevels.all { (it.timeLimitSeconds ?: 0) > 0 })
    }

    @Test
    fun bothGoldBlocksMustReachTheirGates() {
        val level = SlidePuzzleLevels.getLevel(121)
        val path = SlidePuzzleEngine.solveOptimalPath(level.blocks)!!
        var state = level.blocks
        for ((i, move) in path.withIndex()) {
            val block = state.first { it.id == move.blockId }
            val target = if (block.orientation == Orientation.HORIZONTAL) move.toCol else move.toRow
            state = SlidePuzzleEngine.moveBlock(state, block.id, target).first
            assertEquals(i == path.lastIndex, SlidePuzzleEngine.isSolved(state))
        }
        val undone = SlidePuzzleEngine.moveBlock(state, "HERO_2", 3).first
        assertFalse(SlidePuzzleEngine.isSolved(undone))
        assertEquals(1, SlidePuzzleEngine.solveOptimalMovesCount(undone))
    }

    @Test
    fun liveHintAdvancesTowardSolution() {
        val level = SlidePuzzleLevels.getLevel(150)
        val initialOptimal = SlidePuzzleEngine.solveOptimalMovesCount(level.blocks)!!
        val hint = SlidePuzzleEngine.findOptimalHint(level.blocks)
        assertNotNull("Hint should be found for solvable level", hint)

        val hintedBlock = level.blocks.first { it.id == hint!!.blockId }
        val targetPos = if (hintedBlock.orientation == Orientation.HORIZONTAL) hint!!.toCol else hint!!.toRow
        val (nextBlocks, move) = SlidePuzzleEngine.moveBlock(level.blocks, hint.blockId, targetPos)
        assertNotNull("Hinted move must be legal", move)

        val nextOptimal = SlidePuzzleEngine.solveOptimalMovesCount(nextBlocks)!!
        assertEquals("Following BFS hint must decrease optimal distance by 1", initialOptimal - 1, nextOptimal)
    }
}
