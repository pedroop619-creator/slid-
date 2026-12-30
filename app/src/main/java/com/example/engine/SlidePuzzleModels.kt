package com.example.engine

enum class Orientation {
    HORIZONTAL,
    VERTICAL
}

enum class BlockStyle {
    HERO,
    CORAL,
    CYAN,
    EMERALD,
    AMETHYST,
    TANGERINE,
    SAPPHIRE
}

enum class DifficultyTier(val code: String) {
    EASY("E"),
    MEDIUM("M"),
    HARD("H"),
    LEGENDARY("L");

    companion object {
        fun fromCode(code: String): DifficultyTier =
            entries.firstOrNull { it.code == code } ?: EASY
    }
}

data class PuzzleBlock(
    val id: String,
    val row: Int,
    val col: Int,
    val length: Int,
    val orientation: Orientation,
    val style: BlockStyle
) {
    val isHero: Boolean get() = style == BlockStyle.HERO
}

data class PuzzleWorld(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val startLevel: Int,
    val endLevel: Int
)

class PuzzleLevel(
    val number: Int,
    val worldId: Int,
    val difficulty: DifficultyTier,
    val parMoves: Int,
    val timeLimitSeconds: Int?,
    blocksProvider: () -> List<PuzzleBlock>
) {
    val blocks: List<PuzzleBlock> by lazy(LazyThreadSafetyMode.PUBLICATION, blocksProvider)
    val moveLimit: Int get() = parMoves + maxOf(3, (parMoves + 3) / 4)
    val isTimed: Boolean get() = timeLimitSeconds != null && timeLimitSeconds > 0

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PuzzleLevel) return false
        return number == other.number &&
            worldId == other.worldId &&
            difficulty == other.difficulty &&
            parMoves == other.parMoves &&
            timeLimitSeconds == other.timeLimitSeconds
    }

    override fun hashCode(): Int {
        var result = number
        result = 31 * result + worldId
        result = 31 * result + difficulty.hashCode()
        result = 31 * result + parMoves
        result = 31 * result + (timeLimitSeconds ?: 0)
        return result
    }
}

data class SlideBounds(
    val minPos: Int,
    val maxPos: Int
)

data class PuzzleMove(
    val blockId: String,
    val fromRow: Int,
    val fromCol: Int,
    val toRow: Int,
    val toCol: Int
)
