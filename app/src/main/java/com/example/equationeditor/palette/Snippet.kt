package com.example.equationeditor.palette

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

object Snippet {
    /**
     * Inserts [latex] into [current], replacing the current selection, and
     * placing the cursor where a '#' marker appeared (or at the end when absent).
     */
    fun apply(current: TextFieldValue, latex: String): TextFieldValue {
        val marker = latex.indexOf('#')
        val snippet = if (marker >= 0) latex.replaceFirst("#", "") else latex
        val sel = current.selection
        val start = minOf(sel.start, sel.end)
        val end = maxOf(sel.start, sel.end)
        val newText = current.text.replaceRange(start, end, snippet)
        val newCursor = start + if (marker >= 0) marker else snippet.length
        return TextFieldValue(newText, TextRange(newCursor))
    }
}
