package com.example.engine

import java.util.ArrayDeque

object SlidePuzzleEngine {
    const val GRID_SIZE = 6
    const val EXIT_ROW = 2
    const val SECOND_EXIT_ROW = 3
    const val HERO_WIN_COL = GRID_SIZE - 2 // col 4 for length-2 hero block

    fun buildOccupancyGrid(
        blocks: List<PuzzleBlock>,
        ignoreBlockId: String? = null
    ): Array<IntArray> {
        val grid = Array(GRID_SIZE) { IntArray(GRID_SIZE) { -1 } }
        blocks.forEachIndexed { index, block ->
            if (block.id == ignoreBlockId) return@forEachIndexed
            for (step in 0 until block.length) {
                val r = if (block.orientation == Orientation.VERTICAL) block.row + step else block.row
                val c = if (block.orientation == Orientation.HORIZONTAL) block.col + step else block.col
                if (r in 0 until GRID_SIZE && c in 0 until GRID_SIZE) {
                    grid[r][c] = index
                }
            }
        }
        return grid
    }

    fun computeSlideBounds(blocks: List<PuzzleBlock>, blockId: String): SlideBounds {
        val block = blocks.firstOrNull { it.id == blockId } ?: return SlideBounds(0, 0)
        val grid = buildOccupancyGrid(blocks, ignoreBlockId = blockId)

        return if (block.orientation == Orientation.HORIZONTAL) {
            var minCol = block.col
            while (minCol > 0 && grid[block.row][minCol - 1] == -1) {
                minCol--
            }
            var maxCol = block.col
            while (maxCol + block.length < GRID_SIZE && grid[block.row][maxCol + block.length] == -1) {
                maxCol++
            }
            SlideBounds(minPos = minCol, maxPos = maxCol)
        } else {
            var minRow = block.row
            while (minRow > 0 && grid[minRow - 1][block.col] == -1) {
                minRow--
            }
            var maxRow = block.row
            while (maxRow + block.length < GRID_SIZE && grid[maxRow + block.length][block.col] == -1) {
                maxRow++
            }
            SlideBounds(minPos = minRow, maxPos = maxRow)
        }
    }

    fun moveBlock(
        blocks: List<PuzzleBlock>,
        blockId: String,
        targetPos: Int
    ): Pair<List<PuzzleBlock>, PuzzleMove?> {
        val block = blocks.firstOrNull { it.id == blockId } ?: return blocks to null
        val bounds = computeSlideBounds(blocks, blockId)
        val clamped = targetPos.coerceIn(bounds.minPos, bounds.maxPos)

        val newRow = if (block.orientation == Orientation.VERTICAL) clamped else block.row
        val newCol = if (block.orientation == Orientation.HORIZONTAL) clamped else block.col

        if (newRow == block.row && newCol == block.col) {
            return blocks to null
        }

        val updated = blocks.map { existing ->
            if (existing.id == blockId) existing.copy(row = newRow, col = newCol) else existing
        }
        val move = PuzzleMove(
            blockId = blockId,
            fromRow = block.row,
            fromCol = block.col,
            toRow = newRow,
            toCol = newCol
        )
        return updated to move
    }

    fun isSolved(blocks: List<PuzzleBlock>): Boolean {
        val heroes = blocks.filter { it.isHero }
        return heroes.isNotEmpty() && heroes.all {
            it.orientation == Orientation.HORIZONTAL && it.col == HERO_WIN_COL &&
                (it.row == EXIT_ROW || it.row == SECOND_EXIT_ROW)
        }
    }

    fun computeStars(moves: Int, parMoves: Int): Int {
        val threeStarCap = parMoves + 2
        val twoStarCap = parMoves + 6
        return when {
            moves <= threeStarCap -> 3
            moves <= twoStarCap -> 2
            else -> 1
        }
    }

    fun validateBoard(blocks: List<PuzzleBlock>): String? {
        val heroBlocks = blocks.filter { it.isHero }
        val rows = heroBlocks.map { it.row }.sorted()
        if (rows != listOf(EXIT_ROW) && rows != listOf(EXIT_ROW, SECOND_EXIT_ROW)) {
            return "Expected a gold block on row 3 and optionally one on row 4"
        }
        if (heroBlocks.any { it.orientation != Orientation.HORIZONTAL || it.length != 2 }) {
            return "Gold blocks must be horizontal and two cells long"
        }
        if (blocks.distinctBy { it.id }.size != blocks.size) return "Duplicate block IDs"
        val occupied = Array(GRID_SIZE) { BooleanArray(GRID_SIZE) }
        for (block in blocks) {
            if (block.length !in 2..3) return "Block ${block.id} has invalid length ${block.length}"
            for (step in 0 until block.length) {
                val r = if (block.orientation == Orientation.VERTICAL) block.row + step else block.row
                val c = if (block.orientation == Orientation.HORIZONTAL) block.col + step else block.col
                if (r !in 0 until GRID_SIZE || c !in 0 until GRID_SIZE) {
                    return "Block ${block.id} out of bounds at ($r,$c)"
                }
                if (occupied[r][c]) {
                    return "Overlap detected at ($r,$c) involving block ${block.id}"
                }
                occupied[r][c] = true
            }
        }
        return null
    }

    /**
     * Exact Breadth-First Search solver that finds the shortest sequence of moves
     * from any board configuration to all gold blocks at their exits.
     * Returns the full list of optimal moves, or null if unsolvable.
     */
    fun solveOptimalPath(blocks: List<PuzzleBlock>, maxStates: Int = 100_000): List<PuzzleMove>? {
        return solveOptimalPathInternal(blocks, maxStates)
    }

    fun findOptimalHint(blocks: List<PuzzleBlock>): PuzzleMove? {
        val path = solveOptimalPathInternal(blocks) ?: return null
        return path.firstOrNull()
    }

    fun solveOptimalMovesCount(blocks: List<PuzzleBlock>): Int? {
        return solveOptimalPathInternal(blocks)?.size
    }

    private class SearchNode(
        val pos: ByteArray,
        val parent: SearchNode?,
        val movedIndex: Int,
        val fromPos: Int,
        val toPos: Int
    )

    private fun solveOptimalPathInternal(
        blocks: List<PuzzleBlock>,
        maxStates: Int = 100_000
    ): List<PuzzleMove>? {
        if (isSolved(blocks)) return emptyList()
        val n = blocks.size
        val heroIndices = blocks.indices.filter { blocks[it].isHero }
        if (heroIndices.isEmpty()) return null

        val initialPos = ByteArray(n) { i ->
            val b = blocks[i]
            (if (b.orientation == Orientation.HORIZONTAL) b.col else b.row).toByte()
        }

        val isHoriz = BooleanArray(n) { blocks[it].orientation == Orientation.HORIZONTAL }
        val fixedCoord = IntArray(n) { if (isHoriz[it]) blocks[it].row else blocks[it].col }
        val lengths = IntArray(n) { blocks[it].length }

        fun encode(pos: ByteArray): String = String(CharArray(n) { (pos[it].toInt() + '0'.code).toChar() })

        val visited = HashSet<String>(4096)
        val queue = ArrayDeque<SearchNode>(4096)
        visited.add(encode(initialPos))
        queue.add(SearchNode(initialPos, null, -1, 0, 0))

        val grid = IntArray(GRID_SIZE * GRID_SIZE)
        var explored = 0

        while (queue.isNotEmpty() && explored < maxStates) {
            val current = queue.removeFirst()
            explored++

            grid.fill(-1)
            for (i in 0 until n) {
                val p = current.pos[i].toInt()
                val f = fixedCoord[i]
                val len = lengths[i]
                if (isHoriz[i]) {
                    val base = f * GRID_SIZE + p
                    for (k in 0 until len) grid[base + k] = i
                } else {
                    for (k in 0 until len) grid[(p + k) * GRID_SIZE + f] = i
                }
            }

            for (i in 0 until n) {
                val p = current.pos[i].toInt()
                val f = fixedCoord[i]
                val len = lengths[i]

                var np = p - 1
                while (np >= 0) {
                    val cell = if (isHoriz[i]) f * GRID_SIZE + np else np * GRID_SIZE + f
                    if (grid[cell] != -1) break
                    val nextPos = current.pos.copyOf()
                    nextPos[i] = np.toByte()
                    if (visited.add(encode(nextPos))) {
                        val nextNode = SearchNode(nextPos, current, i, p, np)
                        queue.add(nextNode)
                    }
                    np--
                }

                np = p + 1
                while (np + len <= GRID_SIZE) {
                    val lead = np + len - 1
                    val cell = if (isHoriz[i]) f * GRID_SIZE + lead else lead * GRID_SIZE + f
                    if (grid[cell] != -1) break
                    val nextPos = current.pos.copyOf()
                    nextPos[i] = np.toByte()
                    if (visited.add(encode(nextPos))) {
                        val nextNode = SearchNode(nextPos, current, i, p, np)
                        if (np == HERO_WIN_COL && blocks[i].isHero && heroIndices.all { nextPos[it].toInt() == HERO_WIN_COL }) {
                            return unwindPath(nextNode, blocks, isHoriz, fixedCoord)
                        }
                        queue.add(nextNode)
                    }
                    np++
                }
            }
        }
        return null
    }

    private fun unwindPath(
        goalNode: SearchNode,
        blocks: List<PuzzleBlock>,
        isHoriz: BooleanArray,
        fixedCoord: IntArray
    ): List<PuzzleMove> {
        val result = ArrayList<PuzzleMove>()
        var curr: SearchNode? = goalNode
        while (curr != null && curr.movedIndex >= 0) {
            val idx = curr.movedIndex
            val block = blocks[idx]
            val horiz = isHoriz[idx]
            val fixed = fixedCoord[idx]
            result.add(
                PuzzleMove(
                    blockId = block.id,
                    fromRow = if (horiz) fixed else curr.fromPos,
                    fromCol = if (horiz) curr.fromPos else fixed,
                    toRow = if (horiz) fixed else curr.toPos,
                    toCol = if (horiz) curr.toPos else fixed
                )
            )
            curr = curr.parent
        }
        result.reverse()
        return result
    }
}
