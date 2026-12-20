package com.pogo.wordbound.game

import com.pogo.wordbound.dictionary.WordDictionary
import kotlin.random.Random

enum class WordResultKind {
    TOO_SHORT,
    NOT_A_WORD,
    ALREADY_USED,
    ATTACK,
    VICTORY,
    DEFEAT
}

data class WordResult(
    val kind: WordResultKind,
    val word: String = "",
    val damage: Int = 0,
    val enemyName: String = "",
    val enemyDamage: Int = 0
)

data class EnemyProfile(
    val name: String,
    val epithet: String,
    val maxHealth: Int,
    val minAttack: Int,
    val maxAttack: Int
)

class BattleEngine(
    private val dictionary: WordDictionary,
    private val random: Random = Random.Default,
    initialWave: Int = 1,
    initialScore: Int = 0,
    initialGold: Int = 0,
    initialHeroHealth: Int = 100,
    initialEnemyHealth: Int? = null,
    initialWordsPlayed: Int = 0,
    initialUsedWords: List<String> = emptyList()
) {
    companion object {
        const val COLUMNS = 5
        const val ROWS = 7
        const val TILE_COUNT = COLUMNS * ROWS
        const val MAX_WORD_LENGTH = 15

        // Weighted toward common English letters, with all letters represented.
        private val letterBag =
            "eeeeeeeeeeeeeeaaaaaaaaaaaaiiiiiiiiii" +
            "ooooooooonnnnnnrrrrrrrrttttttttllllll" +
            "ssssssssuuuuuuddddgggbbbccmmppffhhvvwwyykjxqz"

        // Inject only words that are present in the shipped dictionary.
        private val boardSafetyWords = listOf(
            "THE", "AND", "ARE", "YOU", "NOT", "ONE", "TWO", "CAT", "DOG", "SUN",
            "FOX", "PLAY", "WORD", "EAT", "TEA", "SEA", "ART", "RED", "TOP", "RUN",
            "MAP", "PEN", "NET", "HOT", "LOW", "NEW", "OLD", "BIG", "GET", "SET",
            "CAR", "CAN", "HAT", "BOX", "KEY", "DAY", "TRY", "USE", "WIN", "FUN"
        )

        private val enemyTemplates = listOf(
            EnemyProfile("Bramble Sprite", "A mischievous woodland trickster", 54, 6, 9),
            EnemyProfile("Mossback", "An old guardian covered in living bark", 72, 7, 10),
            EnemyProfile("Duskwing", "A swift shadow of the canopy", 88, 8, 11),
            EnemyProfile("Thornroot", "The grove's stubborn champion", 112, 9, 12)
        )
    }

    val tiles = CharArray(TILE_COUNT)
    private val chosenTiles = ArrayList<Int>(MAX_WORD_LENGTH)
    private val usedWords = HashSet<String>()

    /** Ordered tile indices in the order the player tapped them. */
    val selectedIndices: List<Int>
        get() = chosenTiles

    var selectedWord: String = ""
        private set

    var wave: Int = 1
        private set

    var heroHealth: Int = 100
        private set

    val heroMaxHealth: Int = 100

    var enemy: EnemyProfile = enemyTemplates[0]
        private set

    var enemyHealth: Int = enemy.maxHealth
        private set

    var enemyMaxHealth: Int = enemy.maxHealth
        private set

    var score: Int = 0
        private set

    var gold: Int = 0
        private set

    var wordsPlayed: Int = 0
        private set

    var isGameOver: Boolean = false
        private set

    /** A defeated enemy remains visible until the victory transition is acknowledged. */
    var isAwaitingVictory: Boolean = false
        private set

    /** Used by the Attack button to react immediately as the player taps letters. */
    val canSubmitWord: Boolean
        get() = !isGameOver && !isAwaitingVictory &&
            selectedWord.length in 3..MAX_WORD_LENGTH &&
            selectedWord !in usedWords &&
            dictionary.contains(selectedWord)

    init {
        score = initialScore.coerceAtLeast(0)
        gold = initialGold.coerceAtLeast(0)
        heroHealth = initialHeroHealth.coerceIn(1, heroMaxHealth)
        wordsPlayed = initialWordsPlayed.coerceAtLeast(0)
        usedWords.addAll(initialUsedWords)
        spawnEnemy(initialWave.coerceAtLeast(1))
        if (initialEnemyHealth != null) {
            enemyHealth = initialEnemyHealth.coerceIn(1, enemyMaxHealth)
        }
        generateBoard()
    }

    fun isSelected(index: Int): Boolean = chosenTiles.contains(index)

    /**
     * Tap-to-pick selection: letters may be chosen from anywhere on the board.
     * Tapping a selected tile again removes it without disturbing the remaining order.
     */
    fun selectTile(index: Int): Boolean {
        if (isGameOver || isAwaitingVictory || index !in tiles.indices) return false

        val existingPosition = chosenTiles.indexOf(index)
        if (existingPosition >= 0) {
            chosenTiles.removeAt(existingPosition)
            refreshSelectedWord()
            return true
        }

        if (chosenTiles.size >= MAX_WORD_LENGTH) return false
        chosenTiles.add(index)
        refreshSelectedWord()
        return true
    }

    fun usedWordsForSave(): List<String> = usedWords.toList()

    fun clearSelection() {
        chosenTiles.clear()
        selectedWord = ""
    }

    fun submitWord(): WordResult {
        if (isGameOver) return WordResult(WordResultKind.DEFEAT)
        if (isAwaitingVictory) return WordResult(WordResultKind.VICTORY, enemyName = enemy.name)

        val word = selectedWord
        if (word.length < 3) {
            clearSelection()
            return WordResult(WordResultKind.TOO_SHORT)
        }
        if (word in usedWords) {
            clearSelection()
            return WordResult(WordResultKind.ALREADY_USED, word = word)
        }
        if (!dictionary.contains(word)) {
            clearSelection()
            return WordResult(WordResultKind.NOT_A_WORD, word = word)
        }

        usedWords.add(word)
        val damage = WordScoring.score(word)
        wordsPlayed += 1
        score += damage
        enemyHealth = (enemyHealth - damage).coerceAtLeast(0)
        clearSelection()

        if (enemyHealth == 0) {
            val defeatedName = enemy.name
            gold += 12 + wave * 3
            heroHealth = (heroHealth + 18).coerceAtMost(heroMaxHealth)
            isAwaitingVictory = true
            return WordResult(
                kind = WordResultKind.VICTORY,
                word = word,
                damage = damage,
                enemyName = defeatedName
            )
        }

        val enemyDamage = random.nextInt(enemy.minAttack, enemy.maxAttack + 1)
        heroHealth = (heroHealth - enemyDamage).coerceAtLeast(0)
        generateBoard()

        if (heroHealth == 0) {
            isGameOver = true
            return WordResult(
                kind = WordResultKind.DEFEAT,
                word = word,
                damage = damage,
                enemyName = enemy.name,
                enemyDamage = enemyDamage
            )
        }

        return WordResult(
            kind = WordResultKind.ATTACK,
            word = word,
            damage = damage,
            enemyName = enemy.name,
            enemyDamage = enemyDamage
        )
    }

    /** Advance only after the victory transition is acknowledged. */
    fun continueAfterVictory(): Boolean {
        if (!isAwaitingVictory) return false
        isAwaitingVictory = false
        usedWords.clear()
        spawnEnemy(wave + 1)
        generateBoard()
        return true
    }

    fun restart() {
        isAwaitingVictory = false
        wave = 1
        heroHealth = heroMaxHealth
        score = 0
        gold = 0
        wordsPlayed = 0
        isGameOver = false
        usedWords.clear()
        clearSelection()
        spawnEnemy(1)
        generateBoard()
    }

    private fun refreshSelectedWord() {
        val builder = StringBuilder(chosenTiles.size)
        chosenTiles.forEach { builder.append(tiles[it]) }
        selectedWord = builder.toString()
    }

    private fun generateBoard() {
        for (index in tiles.indices) {
            tiles[index] = letterBag[random.nextInt(letterBag.length)].uppercaseChar()
        }

        // Avoid dead boards by injecting one real dictionary word at random cells.
        val availableWords = boardSafetyWords.filter { it !in usedWords && dictionary.contains(it) }
        if (availableWords.isNotEmpty()) {
            val guaranteedWord = availableWords[random.nextInt(availableWords.size)]
            val positions = tiles.indices.toMutableList()
            for (i in positions.lastIndex downTo 1) {
                val swapIndex = random.nextInt(i + 1)
                val value = positions[i]
                positions[i] = positions[swapIndex]
                positions[swapIndex] = value
            }
            guaranteedWord.forEachIndexed { letterIndex, letter ->
                tiles[positions[letterIndex]] = letter
            }
        }
        clearSelection()
    }

    private fun spawnEnemy(nextWave: Int) {
        wave = nextWave
        val template = enemyTemplates[(wave - 1) % enemyTemplates.size]
        val difficultyTier = (wave - 1) / enemyTemplates.size
        enemy = template.copy(
            maxHealth = template.maxHealth + difficultyTier * 22,
            minAttack = template.minAttack + difficultyTier * 2,
            maxAttack = template.maxAttack + difficultyTier * 2
        )
        enemyMaxHealth = enemy.maxHealth
        enemyHealth = enemyMaxHealth
    }
}

object WordScoring {
    /**
     * All ordinary letters are equal. Damage is determined only by word length:
     * longer valid words create stronger attacks, with no hidden letter weights.
     */
    fun score(word: String): Int = word.length * 8
}
