package com.pogo.wordbound.dictionary

import com.badlogic.gdx.files.FileHandle
import java.util.Locale

fun interface WordDictionary {
    fun contains(word: String): Boolean
}

class SetWordDictionary(words: Iterable<String>) : WordDictionary {
    private val entries = words.mapTo(HashSet()) { it.lowercase(Locale.ROOT) }

    override fun contains(word: String): Boolean =
        entries.contains(word.lowercase(Locale.ROOT))

    val size: Int
        get() = entries.size
}

object WordDictionaryLoader {
    private val excludedWords = setOf(
        "arse", "ass", "asses", "bastard", "bitch", "bollocks", "bullshit",
        "crap", "cunt", "dick", "fag", "fuck", "fucker", "fucking",
        "motherfucker", "piss", "pissed", "shag", "shit", "shitty",
        "slut", "whore"
    )

    fun load(scowl: FileHandle, additions: FileHandle): WordDictionary {
        val words = HashSet<String>(42_000)
        addWords(scowl, words)
        addWords(additions, words)
        return SetWordDictionary(words)
    }

    private fun addWords(file: FileHandle, destination: MutableSet<String>) {
        file.readString("UTF-8").lineSequence().forEach { line ->
            val word = line.trim().lowercase(Locale.ROOT)
            if (word.length in 3..15 &&
                word.all { it in 'a'..'z' } &&
                word !in excludedWords
            ) {
                destination.add(word)
            }
        }
    }
}
