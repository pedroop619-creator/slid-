package com.example.data

import android.content.Context
import androidx.core.content.edit
import com.example.engine.Orientation
import com.example.engine.PuzzleLevel
import com.example.engine.SlidePuzzleEngine
import com.example.viewmodel.ActivePuzzleState

/** A single unfinished board, independent of completed stages and wallet data. */
class PuzzleCheckpoint(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("active_board", Context.MODE_PRIVATE)

    fun save(state: ActivePuzzleState) {
        if (state.isSolved || state.isTimeExpired) {
            clear()
            return
        }
        val positions = state.blocks.joinToString("") {
            (if (it.orientation == Orientation.HORIZONTAL) it.col else it.row).toString()
        }
        preferences.edit {
            putInt("level", state.level.number)
            putInt("layout", state.level.blocks.toString().hashCode())
            putString("positions", positions)
            putInt("moves", state.moves)
            putInt("seconds", state.remainingSeconds ?: -1)
            putInt("total", state.totalTimeSeconds ?: -1)
            putBoolean("hint", state.freeHintAvailable)
        }
    }

    fun restore(level: PuzzleLevel): ActivePuzzleState? {
        if (preferences.getInt("level", -1) != level.number) return null
        if (level.number != 1 && preferences.getInt("layout", 0) != level.blocks.toString().hashCode()) return null
        val positions = preferences.getString("positions", null) ?: return null
        if (positions.length != level.blocks.size || positions.any { it !in '0'..'5' }) return null
        val blocks = level.blocks.mapIndexed { index, block ->
            val pos = positions[index].digitToInt()
            if (block.orientation == Orientation.HORIZONTAL) block.copy(col = pos) else block.copy(row = pos)
        }
        if (SlidePuzzleEngine.validateBoard(blocks) != null || SlidePuzzleEngine.isSolved(blocks)) return null
        val seconds = preferences.getInt("seconds", -1)
        val total = preferences.getInt("total", -1)
        if (level.isTimed && (seconds !in 1..total || total > 3600)) return null
        val moves = preferences.getInt("moves", -1)
        if (moves < 0) return null
        return ActivePuzzleState(
            level = level,
            blocks = blocks,
            moves = moves,
            remainingSeconds = if (level.isTimed) seconds else null,
            totalTimeSeconds = if (level.isTimed) total else null,
            freeHintAvailable = preferences.getBoolean("hint", false)
        )
    }

    fun clear() {
        preferences.edit { clear() }
    }
}
