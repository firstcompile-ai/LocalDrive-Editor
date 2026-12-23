package com.flexiblesoftware.wscode

import com.flexiblesoftware.wscode.domain.CodeFormatter
import org.junit.Assert.assertTrue
import org.junit.Test

class CodeFormatterTest {

    @Test
    fun formatJson_indentsKeys() {
        val formatted = CodeFormatter.format("{\"a\":1,\"b\":[1,2]}", "json", 2)
        assertTrue(formatted.contains("\n  \"a\": 1"))
    }
}
