package com.example.engine

import android.content.Context
import java.io.File

object SlidePuzzleLevels {
    const val TOTAL_LEVELS = 300
    const val LEVELS_PER_WORLD = 30
    const val MAX_TOTAL_STARS = TOTAL_LEVELS * 3
    const val DOUBLE_GATE_START = 4 * LEVELS_PER_WORLD + 1
    private const val ASSET_FILE_NAME = "slide_levels_300.txt"

    val worlds: List<PuzzleWorld> = listOf(
        PuzzleWorld(
            id = 1,
            nameAr = "بوابة الشفق",
            nameEn = "Twilight Gate",
            subtitleAr = "بداية الرحلة وموجات الصعوبة الأولى",
            subtitleEn = "The journey begins with rising waves",
            startLevel = 1,
            endLevel = 30
        ),
        PuzzleWorld(
            id = 2,
            nameAr = "واحة الكريستال",
            nameEn = "Crystal Oasis",
            subtitleAr = "مسارات متشابكة وتحديات مؤقتة",
            subtitleEn = "Interlocking lanes & speed trials",
            startLevel = 31,
            endLevel = 60
        ),
        PuzzleWorld(
            id = 3,
            nameAr = "متاهة النجوم",
            nameEn = "Starlight Maze",
            subtitleAr = "سلاسل حركات ذكية بين النجوم",
            subtitleEn = "Multi-step chains across the stars",
            startLevel = 61,
            endLevel = 90
        ),
        PuzzleWorld(
            id = 4,
            nameAr = "قلعة الأساطير",
            nameEn = "Legend Citadel",
            subtitleAr = "تحديات أسطورية تختبر سرعة بديهتك",
            subtitleEn = "Legendary puzzles for sharp minds",
            startLevel = 91,
            endLevel = 120
        ),
        PuzzleWorld(
            id = 5,
            nameAr = "غابة الزمرد",
            nameEn = "Emerald Grove",
            subtitleAr = "طرق خضراء مزدحمة ومفاجآت موقتة",
            subtitleEn = "Dense emerald paths & timed sprints",
            startLevel = 121,
            endLevel = 150
        ),
        PuzzleWorld(
            id = 6,
            nameAr = "بركان الياقوت",
            nameEn = "Ruby Caldera",
            subtitleAr = "ألغاز ساخنة تحتاج قرارات سريعة",
            subtitleEn = "Fiery grids demanding swift tactics",
            startLevel = 151,
            endLevel = 180
        ),
        PuzzleWorld(
            id = 7,
            nameAr = "معبد السحاب",
            nameEn = "Cloud Sanctum",
            subtitleAr = "توازن دقيق بين السهل والأسطوري",
            subtitleEn = "Precision waves above the clouds",
            startLevel = 181,
            endLevel = 210
        ),
        PuzzleWorld(
            id = 8,
            nameAr = "أعماق المرجان",
            nameEn = "Coral Abyss",
            subtitleAr = "أعماق غامضة بمساحات ضيقة",
            subtitleEn = "Tight corridors beneath the waves",
            startLevel = 211,
            endLevel = 240
        ),
        PuzzleWorld(
            id = 9,
            nameAr = "مجرة الزمن",
            nameEn = "Chrono Nebula",
            subtitleAr = "سباق مع الثواني عبر المجرة",
            subtitleEn = "Race against time across the nebula",
            startLevel = 241,
            endLevel = 270
        ),
        PuzzleWorld(
            id = 10,
            nameAr = "عرش الكون",
            nameEn = "Cosmic Throne",
            subtitleAr = "قمة التحدي لأساتذة سلايد كويست",
            subtitleEn = "The ultimate summit of Slide Quest",
            startLevel = 271,
            endLevel = 300
        )
    )

    private val paletteStyles = listOf(
        BlockStyle.CORAL,
        BlockStyle.CYAN,
        BlockStyle.EMERALD,
        BlockStyle.AMETHYST,
        BlockStyle.TANGERINE,
        BlockStyle.SAPPHIRE
    )

    @Volatile
    private var cachedLevels: List<PuzzleLevel>? = null

    fun initialize(context: Context) {
        if (cachedLevels != null) return
        synchronized(this) {
            if (cachedLevels != null) return
            val lines = context.applicationContext.assets
                .open(ASSET_FILE_NAME)
                .bufferedReader()
                .useLines { seq -> seq.filter { it.isNotBlank() }.toList() }
            cachedLevels = parseLevelLines(lines)
        }
    }

    val levels: List<PuzzleLevel>
        get() {
            cachedLevels?.let { return it }
            synchronized(this) {
                cachedLevels?.let { return it }
                // Fallback for local JVM unit tests reading directly from module assets
                val candidates = listOf(
                    File("src/main/assets/$ASSET_FILE_NAME"),
                    File("app/src/main/assets/$ASSET_FILE_NAME")
                )
                val file = candidates.firstOrNull { it.exists() }
                val loaded = if (file != null) {
                    parseLevelLines(file.readLines().filter { it.isNotBlank() })
                } else {
                    listOf(fallbackTutorialLevel())
                }
                cachedLevels = loaded
                return loaded
            }
        }

    private fun parseLevelLines(lines: List<String>): List<PuzzleLevel> {
        return lines.map { line ->
            val parts = line.trim().split('|')
            require(parts.size == 5) { "Invalid level line: $line" }
            val number = parts[0].toInt()
            val difficulty = DifficultyTier.fromCode(parts[1])
            val parMoves = parts[2].toInt()
            val timeLimitSec = parts[3].toInt().takeIf { it > 0 }
            val compactGrid = parts[4]
            val worldId = ((number - 1) / LEVELS_PER_WORLD) + 1
            PuzzleLevel(
                number = number,
                worldId = worldId.coerceIn(1, worlds.size),
                difficulty = difficulty,
                parMoves = parMoves,
                timeLimitSeconds = timeLimitSec,
                blocksProvider = { parseCompactGrid(compactGrid) }
            )
        }
    }

    private fun parseCompactGrid(compact: String): List<PuzzleBlock> {
        require(compact.length == 36) { "Compact grid must be 36 chars, got ${compact.length}" }
        val positions = linkedMapOf<Char, MutableList<Pair<Int, Int>>>()
        for (idx in 0 until 36) {
            val ch = compact[idx]
            if (ch != '.') {
                val r = idx / 6
                val c = idx % 6
                positions.getOrPut(ch) { mutableListOf() }.add(r to c)
            }
        }
        var styleIndex = 0
        return positions.entries.map { (ch, cells) ->
            val minR = cells.minOf { it.first }
            val maxR = cells.maxOf { it.first }
            val minC = cells.minOf { it.second }
            val maxC = cells.maxOf { it.second }
            val isHoriz = minR == maxR
            val isVert = minC == maxC
            require(isHoriz || isVert) { "Block '$ch' is not straight: $cells" }
            val length = if (isHoriz) maxC - minC + 1 else maxR - minR + 1
            require(length == cells.size) { "Block '$ch' is not contiguous: $cells" }
            val style = if (ch == 'X' || ch == 'Y') {
                BlockStyle.HERO
            } else {
                paletteStyles[styleIndex++ % paletteStyles.size]
            }
            PuzzleBlock(
                id = when (ch) {
                    'X' -> "HERO"
                    'Y' -> "HERO_2"
                    else -> ch.toString()
                },
                row = minR,
                col = minC,
                length = length,
                orientation = if (isHoriz) Orientation.HORIZONTAL else Orientation.VERTICAL,
                style = style
            )
        }
    }

    private fun fallbackTutorialLevel(): PuzzleLevel = PuzzleLevel(
        number = 1,
        worldId = 1,
        difficulty = DifficultyTier.EASY,
        parMoves = 3,
        timeLimitSeconds = null,
        blocksProvider = { parseCompactGrid("..KF..GGKFC.AXXDC.AHHDJJ......EEIIBB") }
    )

    fun getLevel(number: Int): PuzzleLevel =
        levels.getOrNull(number - 1) ?: levels.first()

    fun getWorld(worldId: Int): PuzzleWorld =
        worlds.firstOrNull { it.id == worldId } ?: worlds.first()

    fun unlockedWorlds(completedLevels: Set<Int>): List<PuzzleWorld> {
        val firstUnfinishedLevel = (1..TOTAL_LEVELS).firstOrNull { it !in completedLevels }
        return if (firstUnfinishedLevel == null) worlds else worlds.takeWhile {
            it.startLevel <= firstUnfinishedLevel
        }
    }

    fun levelsInWorld(worldId: Int): List<PuzzleLevel> {
        val world = getWorld(worldId)
        val all = levels
        val startIdx = (world.startLevel - 1).coerceIn(0, all.size)
        val endIdx = world.endLevel.coerceIn(startIdx, all.size)
        return all.subList(startIdx, endIdx)
    }
}
