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

    /** Used by the Attack button to react immediately as the player taps letters. */
    val canSubmitWord: Boolean
        get() = !isGameOver &&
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
        if (isGameOver || index !in tiles.indices) return false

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
            usedWords.clear()
            spawnEnemy(wave + 1)
            generateBoard()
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

    fun restart() {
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
    fun letterValue(letter: Char): Int = when (letter.lowercaseChar()) {
        'a', 'e', 'i', 'l', 'n', 'o', 'r', 's', 't', 'u' -> 1
        'd', 'g' -> 2
        'b', 'c', 'm', 'p' -> 3
        'f', 'h', 'v', 'w', 'y' -> 4
        'k' -> 5
        'j', 'x' -> 8
        'q', 'z' -> 10
        else -> 0
    }

    fun score(word: String): Int {
        var letterPoints = 0
        word.forEach { letter -> letterPoints += letterValue(letter) }
        val lengthBonus = when (word.length) {
            3 -> 4
            4 -> 7
            5 -> 12
            6 -> 18
            7 -> 25
            else -> 30 + (word.length - 8).coerceAtLeast(0) * 5
        }
        return letterPoints + lengthBonus
    }
}
