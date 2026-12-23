package com.flexiblesoftware.wscode

import com.flexiblesoftware.wscode.domain.FindReplaceEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class FindReplaceEngineTest {

    @Test
    fun findAll_caseInsensitive_findsAllMatches() {
        val matches = FindReplaceEngine.findAll("Hello hello HELLO", "hello", matchCase = false)
        assertEquals(3, matches.size)
    }

    @Test
    fun replaceAll_plainText_replacesCorrectly() {
        val res = FindReplaceEngine.replaceAll("foo bar foo", "foo", "baz")
        assertEquals("baz bar baz", res.text)
        assertEquals(2, res.replacedCount)
    }

    @Test
    fun replaceAll_regex_replacesDigits() {
        val res = FindReplaceEngine.replaceAll("a1 b22 c333", "\\d+", "#", useRegex = true)
        assertEquals("a# b# c#", res.text)
        assertEquals(3, res.replacedCount)
    }
}
