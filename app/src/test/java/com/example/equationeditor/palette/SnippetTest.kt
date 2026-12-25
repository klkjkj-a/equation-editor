package com.example.equationeditor.palette

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Test

class SnippetTest {

    @Test
    fun insertsAtEndWhenNoMarker() {
        val result = Snippet.apply(TextFieldValue("x + ", TextRange(4)), "\\sin ")
        assertEquals("x + \\sin ", result.text)
        assertEquals(9, result.selection.start)
    }

    @Test
    fun placesCursorAtMarker() {
        val result = Snippet.apply(TextFieldValue(""), "\\frac{#}{}")
        assertEquals("\\frac{}{}", result.text)
        assertEquals(6, result.selection.start)
    }

    @Test
    fun replacesSelection() {
        val result = Snippet.apply(TextFieldValue("abc", TextRange(1, 2)), "\\sqrt{#}")
        assertEquals("a\\sqrt{}c", result.text)
        assertEquals(7, result.selection.start)
    }
}
