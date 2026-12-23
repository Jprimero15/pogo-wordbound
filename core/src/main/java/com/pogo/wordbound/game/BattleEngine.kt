package com.pogo.wordbound.game

import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.dictionary.WordDictionary
import kotlin.random.Random
import java.util.Collections
import java.util.Locale

enum class WordResultKind {
    TOO_SHORT, NOT_A_WORD, ALREADY_USED, ATTACK, VICTORY, DEFEAT
}

data class WordResult(
    val kind: WordResultKind,
    val word: String = "",
    val damage: Int = 0,
    val enemyName: String = "",
    val enemyDamage: Int = 0,
    val rewardGold: Int = 0,
    val rewardXp: Int = 0,
    val levelUps: Int = 0
)

data class EnemyProfile(
    val name: String,
    val epithet: String,
    val maxHealth: Int,
    val minAttack: Int,
    val maxAttack: Int,
    val isBoss: Boolean = false
)

/**
 * Renderer-independent rules for a complete word-combat encounter.
 *
 * The board permits non-adjacent selection in tap order. Every valid word is a
 * turn: it damages the enemy, advances the combo, and allows
 * a counterattack unless that blow defeats the enemy. A board always contains
 * at least one dictionary word so a randomized board cannot soft-lock a run.
 */
class BattleEngine(
    private val dictionary: WordDictionary,
    private val random: Random = Random.Default,
    initialWave: Int = 1,
    initialScore: Int = 0,
    initialGold: Int = 0,
    initialHeroHealth: Int = 120,
    initialEnemyHealth: Int? = null,
    initialWordsPlayed: Int = 0,
    initialUsedWords: List<String> = emptyList(),
    initialLevel: Int = 1,
    initialExperience: Int = 0,
    initialCombo: Int = 0,
    initialBoard: String? = null,
    initialEnemyTurns: Int = 0
) {
    companion object {
        const val COLUMNS = GameConfig.BOARD_COLUMNS
        const val ROWS = GameConfig.BOARD_ROWS
        const val TILE_COUNT = COLUMNS * ROWS
        const val MAX_WORD_LENGTH = 15
        const val BASE_HEALTH = 120
        const val MAX_LEVEL = 100
        const val MAX_WAVE = 500
        const val WAVES_PER_CHAPTER = 5

        private const val LETTER_BAG =
            "eeeeeeeeeeeeeeaaaaaaaaaaaaiiiiiiiiii" +
            "ooooooooonnnnnnrrrrrrrrttttttttllllll" +
            "ssssssssuuuuuuddddgggbbbccmmppffhhvvwwyykjxqz"
        private val ENEMIES = listOf(
            EnemyProfile("Shadow Wolf", "The red-eyed hunter of the Forgotten Ruins", 64, 6, 9),
            EnemyProfile("Mossback", "A guardian wrapped in living bark", 76, 7, 10),
            EnemyProfile("Duskwing", "A swift shadow of the canopy", 92, 8, 11),
            EnemyProfile("Thornroot", "The grove's stubborn champion", 112, 9, 12)
        )
        private val BOSSES = listOf(
            EnemyProfile("Elder Briar", "The ancient heart of the grove", 178, 12, 17, true),
            EnemyProfile("Bog Matriarch", "Queen beneath the drowned roots", 210, 14, 19, true),
            EnemyProfile("The Archivore", "Devourer of forgotten words", 244, 16, 22, true),
            EnemyProfile("Moonveil Warden", "Keeper of the last wild gate", 286, 18, 25, true)
        )
    }

    val tiles: CharArray = CharArray(TILE_COUNT)
    private val chosenTiles = ArrayList<Int>(MAX_WORD_LENGTH)
    private val selectedIndicesView: List<Int> = Collections.unmodifiableList(chosenTiles)
    private val usedWords = LinkedHashSet<String>()

    val selectedIndices: List<Int>
        get() = selectedIndicesView

    var selectedWord: String = ""
        private set

    // Bound persisted progression before deriving health, enemy scaling or
    // experience thresholds. This prevents corrupt/extreme saves from
    // overflowing integer arithmetic or creating unbounded level-up loops.
    var wave: Int = initialWave.coerceIn(1, MAX_WAVE)
        private set

    var level: Int = initialLevel.coerceIn(1, MAX_LEVEL)
        private set

    var experience: Int = if (level >= MAX_LEVEL) 0
        else initialExperience.coerceIn(0, level * 50 - 1)
        private set

    var heroMaxHealth: Int = BASE_HEALTH + (level - 1) * 8
        private set

    var heroHealth: Int = initialHeroHealth.coerceIn(1, heroMaxHealth)
        private set

    var combo: Int = initialCombo.coerceIn(0, 8)
        private set

    var enemy: EnemyProfile = ENEMIES[0]
        private set

    var enemyHealth: Int = 1
        private set

    var enemyMaxHealth: Int = 1
        private set

    var score: Int = initialScore.coerceAtLeast(0)
        private set

    var gold: Int = initialGold.coerceAtLeast(0)
        private set

    var wordsPlayed: Int = initialWordsPlayed.coerceAtLeast(0)
        private set

    var isGameOver: Boolean = false
        private set

    var awaitingWaveAdvance: Boolean = false
        private set

    /** The next wave to restore when checkpointing during the victory screen. */
    val checkpointWave: Int
        get() = if (awaitingWaveAdvance) (wave + 1).coerceAtMost(MAX_WAVE) else wave

    private var enemyTurns = initialEnemyTurns.coerceAtLeast(0) % 3

    val enemyTurnsForSave: Int
        get() = enemyTurns % 3

    /** True after the second enemy action, warning that the next counterattack is heavy. */
    val heavyStrikeWarning: Boolean
        get() = enemyTurns % 3 == 2

    private var cachedSelectedWordAlreadyUsed = false
    private var cachedCanSubmitWord = false

    val selectedWordAlreadyUsed: Boolean
        get() = cachedSelectedWordAlreadyUsed

    val canSubmitWord: Boolean
        get() = cachedCanSubmitWord

    val currentChapter: Int
        get() = (wave - 1) / WAVES_PER_CHAPTER + 1

    val waveInChapter: Int
        get() = (wave - 1) % WAVES_PER_CHAPTER + 1

    val pendingDamage: Int
        get() = if (selectedWord.length in 3..MAX_WORD_LENGTH) {
            WordScoring.score(selectedWord) + (combo + 1).coerceAtMost(8) * 2
        } else 0

    val enemySpriteKey: String
        get() = when (enemy.name) {
            "Shadow Wolf", "Moonveil Warden" -> "shadow-wolf"
            "Mossback", "Bog Matriarch" -> "mossback"
            "Duskwing", "The Archivore" -> "duskwing"
            else -> "thornroot"
        }

    init {
        usedWords.addAll(initialUsedWords.map { it.lowercase(Locale.ROOT) }.filter { it.length in 3..MAX_WORD_LENGTH })
        spawnEnemy(wave)
        if (initialEnemyHealth != null) {
            enemyHealth = initialEnemyHealth.coerceIn(1, enemyMaxHealth)
        }
        if (initialBoard != null && initialBoard.length == TILE_COUNT && initialBoard.all { it in 'A'..'Z' }) {
            initialBoard.forEachIndexed { index, letter -> tiles[index] = letter }
            // A structurally valid save can still be unplayable (for example,
            // after a partial write). Repair only the board when no unused
            // dictionary-approved seed remains; preserve healthy checkpoints.
            if (!hasPlayableSeed(excludedWord = null)) {
                ensurePlayableSeed(tiles.indices.toList(), excludedWord = null)
            }
        } else {
            generateBoard()
        }
    }

    fun isSelected(index: Int): Boolean = index in chosenTiles

    fun selectTile(index: Int): Boolean {
        if (isGameOver || awaitingWaveAdvance || index !in tiles.indices) return false
        val existing = chosenTiles.indexOf(index)
        if (existing >= 0) {
            // A picked tile is an undo point: return it and every later pick.
            // This keeps the visible word as a contiguous prefix of the tap sequence.
            chosenTiles.subList(existing, chosenTiles.size).clear()
            rebuildSelectedWord()
            return true
        }
        if (chosenTiles.size >= MAX_WORD_LENGTH) return false
        chosenTiles.add(index)
        rebuildSelectedWord()
        return true
    }

    fun clearSelection() {
        chosenTiles.clear()
        selectedWord = ""
        refreshSelectionCache()
    }

    fun usedWordsForSave(): List<String> = usedWords.toList()
    fun boardForSave(): String = String(tiles)

    fun submitWord(): WordResult {
        if (isGameOver) return WordResult(WordResultKind.DEFEAT)
        if (awaitingWaveAdvance) return WordResult(WordResultKind.VICTORY, enemyName = enemy.name)
        val word = selectedWord
        if (word.length < 3) {
            clearSelection()
            return WordResult(WordResultKind.TOO_SHORT, word)
        }
        val normalized = word.lowercase(Locale.ROOT)
        if (normalized in usedWords) {
            clearSelection()
            return WordResult(WordResultKind.ALREADY_USED, word)
        }
        if (!dictionary.contains(word)) {
            clearSelection()
            return WordResult(WordResultKind.NOT_A_WORD, word)
        }

        val consumedIndices = chosenTiles.toList()
        usedWords.add(normalized)
        wordsPlayed = (wordsPlayed.toLong() + 1L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        combo = (combo + 1).coerceAtMost(8)
        val damage = WordScoring.score(word) + combo * 2
        score = (score.toLong() + damage.toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        clearSelection()

        // Refill only the cells used to build this word. Every other letter
        // remains in place so the player can plan around the existing board.
        replaceUsedTiles(consumedIndices, normalized)
        enemyHealth = (enemyHealth - damage).coerceAtLeast(0)

        if (enemyHealth == 0) return winEnemy(word, damage)
        val enemyDamage = enemyTurn()
        if (heroHealth == 0) {
            isGameOver = true
            return WordResult(WordResultKind.DEFEAT, word, damage, enemy.name, enemyDamage)
        }
        return WordResult(WordResultKind.ATTACK, word, damage, enemy.name, enemyDamage)
    }

    fun restart() {
        wave = 1
        level = 1
        experience = 0
        heroMaxHealth = BASE_HEALTH
        heroHealth = heroMaxHealth
        combo = 0
        score = 0
        gold = 0
        wordsPlayed = 0
        isGameOver = false
        awaitingWaveAdvance = false
        enemyTurns = 0
        usedWords.clear()
        clearSelection()
        spawnEnemy(1)
        generateBoard()
    }

    private fun winEnemy(word: String, damage: Int): WordResult {
        val defeated = enemy.name
        val rewardGold = 14 + wave * 4 + if (enemy.isBoss) 35 else 0
        val rewardXp = 24 + wave * 7 + if (enemy.isBoss) 55 else 0
        gold = (gold.toLong() + rewardGold.toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val levels = awardExperience(rewardXp)
        heroHealth = (heroHealth + 24).coerceAtMost(heroMaxHealth)
        usedWords.clear()
        combo = 0
        enemyTurns = 0
        awaitingWaveAdvance = true
        // Keep the defeated enemy and current wave visible until Continue.
        // Checkpointing uses checkpointWave so a quit here resumes correctly.
        return WordResult(
            kind = WordResultKind.VICTORY,
            word = word,
            damage = damage,
            enemyName = defeated,
            rewardGold = rewardGold,
            rewardXp = rewardXp,
            levelUps = levels
        )
    }

    /**
     * Advances to the next encounter after the victory presentation.
     * Rewards are granted only in winEnemy(), never here.
     */
    fun advanceWave(): Boolean {
        if (!awaitingWaveAdvance || isGameOver) return false
        wave = (wave + 1).coerceAtMost(MAX_WAVE)
        awaitingWaveAdvance = false
        spawnEnemy(wave)
        return true
    }

    private fun awardExperience(amount: Int): Int {
        val totalExperience = experience.toLong() + amount.coerceAtLeast(0).toLong()
        experience = totalExperience.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        var gainedLevels = 0
        while (level < MAX_LEVEL && experience >= level * 50) {
            experience -= level * 50
            level += 1
            heroMaxHealth += 8
            heroHealth = (heroHealth + 18).coerceAtMost(heroMaxHealth)
            gainedLevels += 1
        }
        // The final level is a hard cap: discard overflow rather than retaining
        // an ever-growing experience value which could overflow in long runs.
        if (level >= MAX_LEVEL) experience = 0
        return gainedLevels
    }

    private fun enemyTurn(): Int {
        enemyTurns += 1
        val heavyStrike = enemyTurns % 3 == 0
        val roll = random.nextInt(enemy.minAttack, enemy.maxAttack + 1)
        val damage = if (heavyStrike) roll + 5 + wave / 5 else roll
        heroHealth = (heroHealth - damage).coerceAtLeast(0)
        return damage
    }

    private fun rebuildSelectedWord() {
        val builder = StringBuilder(chosenTiles.size)
        chosenTiles.forEach { builder.append(tiles[it]) }
        selectedWord = builder.toString()
        refreshSelectionCache()
    }

    /** Dictionary normalization and lookup run only when the selection changes. */
    private fun refreshSelectionCache() {
        cachedSelectedWordAlreadyUsed = selectedWord.length in 3..MAX_WORD_LENGTH &&
            selectedWord.lowercase(Locale.ROOT) in usedWords
        cachedCanSubmitWord = !isGameOver &&
            !awaitingWaveAdvance &&
            selectedWord.length in 3..MAX_WORD_LENGTH &&
            !cachedSelectedWordAlreadyUsed &&
            dictionary.contains(selectedWord)
    }

    private fun generateBoard() {
        for (index in tiles.indices) {
            tiles[index] = LETTER_BAG[random.nextInt(LETTER_BAG.length)].uppercaseChar()
        }
        ensurePlayableSeed(tiles.indices.toList(), excludedWord = null)
        clearSelection()
    }

    private fun replaceUsedTiles(indices: List<Int>, usedWord: String) {
        val usedIndices = indices.distinct().filter { it in tiles.indices }
        if (usedIndices.isEmpty()) return
        val previousByIndex = HashMap<Int, Char>(usedIndices.size)
        usedIndices.forEach { index ->
            val previous = tiles[index]
            previousByIndex[index] = previous
            var replacement = previous
            repeat(8) {
                if (replacement == previous) {
                    replacement = LETTER_BAG[random.nextInt(LETTER_BAG.length)].uppercaseChar()
                }
            }
            if (replacement == previous) {
                // Deterministic fallback if 8 draws all matched.
                val start = random.nextInt(LETTER_BAG.length)
                for (offset in LETTER_BAG.indices) {
                    val candidate = LETTER_BAG[(start + offset) % LETTER_BAG.length].uppercaseChar()
                    if (candidate != previous) {
                        replacement = candidate
                        break
                    }
                }
            }
            tiles[index] = replacement
        }
        ensurePlayableSeed(usedIndices, excludedWord = usedWord, previousLetters = previousByIndex)
    }

    /**
     * Keep an unused playable seed available without touching cells outside
     * the replacement set. This avoids random refills soft-locking the board.
     */
    private fun ensurePlayableSeed(
        replacementIndices: List<Int>,
        excludedWord: String?,
        previousLetters: Map<Int, Char> = emptyMap()
    ) {
        if (hasPlayableSeed(excludedWord)) return
        val candidates = dictionary.wordsUpTo(replacementIndices.size)
            .filter { it != excludedWord && it !in usedWords }
            .toList()
            .shuffled(random)
        for (word in candidates) {
            val remainingPositions = replacementIndices.shuffled(random).toMutableList()
            val assignments = ArrayList<Pair<Int, Char>>(word.length)
            var possible = true
            for (letter in word.uppercase(Locale.ROOT).toList().shuffled(random)) {
                val positionIndex = remainingPositions.indexOfFirst { index ->
                    (previousLetters[index] ?: tiles[index]) != letter
                }
                if (positionIndex < 0) {
                    possible = false
                    break
                }
                assignments += remainingPositions.removeAt(positionIndex) to letter
            }
            if (possible) {
                assignments.forEach { (index, letter) -> tiles[index] = letter }
                return
            }
        }

        // If every candidate conflicts with old letters, place an unused word
        // in the consumed cells as a last-resort guarantee.
        val fallback = candidates.firstOrNull() ?: return
        val fallbackPositions = replacementIndices.shuffled(random).take(fallback.length)
        fallback.uppercase(Locale.ROOT).forEachIndexed { letterIndex, letter ->
            tiles[fallbackPositions[letterIndex]] = letter
        }
    }

    private fun hasPlayableSeed(excludedWord: String?): Boolean {
        val available = IntArray(26)
        tiles.forEach { letter ->
            if (letter in 'A'..'Z') available[letter - 'A']++
        }
        val required = IntArray(26)
        return dictionary.wordsUpTo(TILE_COUNT).any { word ->
            if (word == excludedWord || word in usedWords) {
                false
            } else {
                java.util.Arrays.fill(required, 0)
                var possible = true
                for (letter in word) {
                    val letterIndex = letter - 'a'
                    required[letterIndex]++
                    if (required[letterIndex] > available[letterIndex]) {
                        possible = false
                        break
                    }
                }
                possible
            }
        }
    }

    private fun spawnEnemy(forWave: Int) {
        val chapterIndex = ((forWave - 1) / 5).coerceAtLeast(0)
        val inChapter = (forWave - 1) % 5
        val base = if (inChapter == 4) BOSSES[chapterIndex % BOSSES.size]
            else ENEMIES[(forWave - 1) % ENEMIES.size]
        val scaling = forWave - 1
        enemy = base.copy(
            maxHealth = base.maxHealth + scaling * if (base.isBoss) 12 else 8,
            minAttack = base.minAttack + scaling / 3,
            maxAttack = base.maxAttack + scaling / 3
        )
        enemyMaxHealth = enemy.maxHealth
        enemyHealth = enemyMaxHealth
    }
}

object WordScoring {
    /** Every letter has the same value. Length and a short combo bonus drive damage. */
    fun score(word: String): Int = word.length * 8
}
