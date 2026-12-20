package com.pogo.wordbound.dictionary

import com.badlogic.gdx.files.FileHandle
import java.util.Locale

interface WordDictionary {
    fun contains(word: String): Boolean
    val size: Int
}

/** Immutable, case-insensitive dictionary backed by a pre-sized hash set. */
class SetWordDictionary(words: Iterable<String>) : WordDictionary {
    private val entries = words.mapTo(HashSet()) { it.lowercase(Locale.ROOT) }

    override fun contains(word: String): Boolean =
        entries.contains(word.lowercase(Locale.ROOT))

    override val size: Int
        get() = entries.size
}

object WordDictionaryLoader {
    /**
     * Loads the bundled official SCOWL/ESDB US wordlist. Only lowercase, alphabetic
     * entries in the game's supported length range are kept; names, abbreviations,
     * punctuation forms, and entries that cannot be formed on the board are omitted.
     */
    fun load(file: FileHandle): WordDictionary {
        val words = HashSet<String>(80_000)
        file.readString("UTF-8").lineSequence().forEach { line ->
            val word = line.trim()
            if (word.length in 3..15 && word.all { it in 'a'..'z' }) {
                words.add(word)
            }
        }
        return SetWordDictionary(words)
    }
}
