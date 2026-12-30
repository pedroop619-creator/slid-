package com.example

import com.example.engine.DifficultyTier
import com.example.engine.Orientation
import com.example.engine.SlidePuzzleEngine
import com.example.engine.SlidePuzzleLevels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlidePuzzleLevelsTest {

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
        val expectedCycle = listOf(
            DifficultyTier.EASY,
            DifficultyTier.MEDIUM,
            DifficultyTier.HARD,
            DifficultyTier.LEGENDARY,
            DifficultyTier.MEDIUM
        )
        SlidePuzzleLevels.levels.forEachIndexed { index, level ->
            assertEquals(index + 1, level.number)
            val expectedTier = expectedCycle[index % expectedCycle.size]
            assertEquals("Level ${level.number} wave difficulty mismatch", expectedTier, level.difficulty)
        }

        val timedLevels = SlidePuzzleLevels.levels.filter { it.isTimed }
        assertTrue("Expected timed challenge levels across 300 stages", timedLevels.size >= 60)
        assertTrue("All timed levels must have positive countdown seconds", timedLevels.all { (it.timeLimitSeconds ?: 0) > 0 })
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
