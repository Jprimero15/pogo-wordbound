package com.pogo.wordbound.game

import com.pogo.wordbound.config.GameConfig
import com.pogo.wordbound.dictionary.WordDictionary
import kotlin.random.Random
import java.util.Collections
import java.util.Locale

enum class WordResultKind {
    TOO_SHORT, NOT_A_WORD, ALREADY_USED, ATTACK, SPELL, POTION, NO_RESOURCE, VICTORY, DEFEAT
}

data class WordResult(
    val kind: WordResultKind,
    val word: String = "",
    val damage: Int = 0,
    val enemyName: String = "",
    val enemyDamage: Int = 0,
    val healing: Int = 0,
    val manaGained: Int = 0,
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
 * turn: it damages the enemy, replenishes mana, advances the combo, and allows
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
    initialMana: Int = 0,
    initialPotions: Int = 2,
    initialCombo: Int = 0,
    initialBoard: String? = null
) {
    companion object {
        const val COLUMNS = GameConfig.BOARD_COLUMNS
        const val ROWS = GameConfig.BOARD_ROWS
        const val TILE_COUNT = COLUMNS * ROWS
        const val MAX_WORD_LENGTH = 15
        const val SPELL_COST = 40
        const val POTION_HEAL = 38
        const val BASE_HEALTH = 120
        const val MAX_LEVEL = 100
        const val MAX_WAVE = 500

        private const val LETTER_BAG =
            "eeeeeeeeeeeeeeaaaaaaaaaaaaiiiiiiiiii" +
            "ooooooooonnnnnnrrrrrrrrttttttttllllll" +
            "ssssssssuuuuuuddddgggbbbccmmppffhhvvwwyykjxqz"
        private val PLAYABLE_SEEDS = listOf(
            "cat", "dog", "sun", "fox", "map", "run", "red", "win", "tree", "play"
        )
        private val ENEMIES = listOf(
            EnemyProfile("Bramble Sprite", "A thorny woodland trickster", 58, 6, 9),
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

    var mana: Int = initialMana.coerceIn(0, 100)
        private set

    var potions: Int = initialPotions.coerceIn(0, 5)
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

    private var enemyTurns = 0

    val canSubmitWord: Boolean
        get() = !isGameOver &&
            selectedWord.length in 3..MAX_WORD_LENGTH &&
            selectedWord.lowercase(Locale.ROOT) !in usedWords &&
            dictionary.contains(selectedWord)

    val canCastSpell: Boolean
        get() = !isGameOver && mana >= SPELL_COST

    val canUsePotion: Boolean
        get() = !isGameOver && potions > 0 && heroHealth < heroMaxHealth

    init {
        usedWords.addAll(initialUsedWords.map { it.lowercase(Locale.ROOT) }.filter { it.length in 3..MAX_WORD_LENGTH })
        spawnEnemy(wave)
        if (initialEnemyHealth != null) {
            enemyHealth = initialEnemyHealth.coerceIn(1, enemyMaxHealth)
        }
        if (initialBoard != null && initialBoard.length == TILE_COUNT && initialBoard.all { it in 'A'..'Z' }) {
            initialBoard.forEachIndexed { index, letter -> tiles[index] = letter }
        } else {
            generateBoard()
        }
    }

    fun isSelected(index: Int): Boolean = index in chosenTiles

    fun selectTile(index: Int): Boolean {
        if (isGameOver || index !in tiles.indices) return false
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
    }

    fun usedWordsForSave(): List<String> = usedWords.toList()
    fun boardForSave(): String = String(tiles)

    fun submitWord(): WordResult {
        if (isGameOver) return WordResult(WordResultKind.DEFEAT)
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

        usedWords.add(normalized)
        wordsPlayed = (wordsPlayed.toLong() + 1L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        combo = (combo + 1).coerceAtMost(8)
        val damage = WordScoring.score(word) + combo * 2
        score = (score.toLong() + damage.toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val manaBefore = mana
        mana = (mana + word.length * 5).coerceAtMost(100)
        clearSelection()
        enemyHealth = (enemyHealth - damage).coerceAtLeast(0)

        if (enemyHealth == 0) return winEnemy(word, damage, mana - manaBefore)
        val enemyDamage = enemyTurn()
        if (heroHealth == 0) {
            isGameOver = true
            return WordResult(WordResultKind.DEFEAT, word, damage, enemy.name, enemyDamage,
                manaGained = mana - manaBefore)
        }
        generateBoard()
        return WordResult(WordResultKind.ATTACK, word, damage, enemy.name, enemyDamage,
            manaGained = mana - manaBefore)
    }

    fun castSpell(): WordResult {
        if (!canCastSpell) return WordResult(WordResultKind.NO_RESOURCE)
        mana -= SPELL_COST
        val damage = 46 + level * 3
        enemyHealth = (enemyHealth - damage).coerceAtLeast(0)
        if (enemyHealth == 0) return winEnemy("ARCANE BURST", damage, 0)
        val enemyDamage = enemyTurn()
        if (heroHealth == 0) {
            isGameOver = true
            return WordResult(WordResultKind.DEFEAT, "ARCANE BURST", damage, enemy.name, enemyDamage)
        }
        generateBoard()
        return WordResult(WordResultKind.SPELL, "ARCANE BURST", damage, enemy.name, enemyDamage)
    }

    fun usePotion(): WordResult {
        if (!canUsePotion) return WordResult(WordResultKind.NO_RESOURCE)
        val before = heroHealth
        heroHealth = (heroHealth + POTION_HEAL).coerceAtMost(heroMaxHealth)
        val healing = heroHealth - before
        potions -= 1
        val enemyDamage = enemyTurn()
        if (heroHealth == 0) {
            isGameOver = true
            return WordResult(WordResultKind.DEFEAT, "HEALING TONIC", enemyName = enemy.name,
                enemyDamage = enemyDamage, healing = healing)
        }
        return WordResult(WordResultKind.POTION, "HEALING TONIC", enemyName = enemy.name,
            enemyDamage = enemyDamage, healing = healing)
    }

    fun restart() {
        wave = 1
        level = 1
        experience = 0
        heroMaxHealth = BASE_HEALTH
        heroHealth = heroMaxHealth
        mana = 0
        potions = 2
        combo = 0
        score = 0
        gold = 0
        wordsPlayed = 0
        isGameOver = false
        enemyTurns = 0
        usedWords.clear()
        clearSelection()
        spawnEnemy(1)
        generateBoard()
    }

    private fun winEnemy(word: String, damage: Int, manaGained: Int): WordResult {
        val defeated = enemy.name
        val rewardGold = 14 + wave * 4 + if (enemy.isBoss) 35 else 0
        val rewardXp = 24 + wave * 7 + if (enemy.isBoss) 55 else 0
        gold = (gold.toLong() + rewardGold.toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val levels = awardExperience(rewardXp)
        heroHealth = (heroHealth + 24).coerceAtMost(heroMaxHealth)
        mana = (mana + 12).coerceAtMost(100)
        potions = (potions + if (enemy.isBoss) 2 else 1).coerceAtMost(5)
        usedWords.clear()
        combo = 0
        wave = (wave + 1).coerceAtMost(MAX_WAVE)
        enemyTurns = 0
        spawnEnemy(wave)
        generateBoard()
        return WordResult(
            kind = WordResultKind.VICTORY,
            word = word,
            damage = damage,
            enemyName = defeated,
            manaGained = manaGained,
            rewardGold = rewardGold,
            rewardXp = rewardXp,
            levelUps = levels
        )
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
    }

    private fun generateBoard() {
        for (index in tiles.indices) {
            tiles[index] = LETTER_BAG[random.nextInt(LETTER_BAG.length)].uppercaseChar()
        }
        val usableSeeds = PLAYABLE_SEEDS.filter(dictionary::contains)
        val seed = usableSeeds.takeIf { it.isNotEmpty() }?.let { it[random.nextInt(it.size)] }
        if (seed != null) {
            val positions = (tiles.indices).shuffled(random).take(seed.length)
            seed.forEachIndexed { index, letter -> tiles[positions[index]] = letter.uppercaseChar() }
        }
        clearSelection()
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
