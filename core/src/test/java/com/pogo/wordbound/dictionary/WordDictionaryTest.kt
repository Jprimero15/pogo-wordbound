package com.pogo.wordbound.dictionary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordDictionaryTest {
    @Test
    fun dictionaryLookupIsCaseInsensitive() {
        val dictionary = SetWordDictionary(listOf("story", "panda"))
        assertTrue(dictionary.contains("STORY"))
        assertTrue(dictionary.contains("Panda"))
        assertFalse(dictionary.contains("unknown"))
        assertEquals(2, dictionary.size)
    }
}
