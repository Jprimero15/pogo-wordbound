package com.pogo.wordbound.dictionary

import com.badlogic.gdx.files.FileHandle
import java.util.Collections
import java.util.Locale

interface WordDictionary {
    fun contains(word: String): Boolean
    val size: Int
    fun wordsUpTo(maxLength: Int): Sequence<String>
}

/** Immutable, case-insensitive dictionary backed by a pre-sized hash set. */
class SetWordDictionary private constructor(private val entries: Set<String>) : WordDictionary {
    constructor(words: Iterable<String>) :
        this(words.mapTo(HashSet()) { it.lowercase(Locale.ROOT) })

    override fun contains(word: String): Boolean =
        entries.contains(word.lowercase(Locale.ROOT))

    override val size: Int
        get() = entries.size

    override fun wordsUpTo(maxLength: Int): Sequence<String> =
        entries.asSequence().filter { it.length in 3..maxLength.coerceAtMost(15) }

    companion object {
        /** Takes ownership of an already-normalized set to avoid a second 80k-entry copy. */
        internal fun fromNormalized(entries: HashSet<String>): SetWordDictionary =
            SetWordDictionary(Collections.unmodifiableSet(entries))
    }
}

object WordDictionaryLoader {
    /**
     * Loads the bundled official SCOWL/ESDB US wordlist without materializing the
     * entire asset as one large String. Only lowercase, alphabetic entries in the
     * game's supported length range are kept.
     */
    fun load(file: FileHandle): WordDictionary {
        val words = HashSet<String>(80_000)
        file.read().bufferedReader(Charsets.UTF_8).use { reader ->
            reader.forEachLine { line ->
                val word = line.trim()
                if (word.length in 3..15 && word.all { it in 'a'..'z' }) {
                    words.add(word)
                }
            }
        }
        return SetWordDictionary.fromNormalized(words)
    }
}
