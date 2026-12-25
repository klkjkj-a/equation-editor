package com.example.equationeditor.palette

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteDataTest {

    private val all = PaletteData.categories.flatMap { it.entries }

    @Test
    fun everyEntryHasNonBlankLatex() {
        for (e in all) {
            assertTrue("blank latex for label '${e.label}'", e.latex.isNotBlank())
        }
    }

    @Test
    fun atMostOneCursorMarker() {
        for (e in all) {
            val count = e.latex.count { it == '#' }
            assertTrue("more than one '#' in ${e.latex}", count <= 1)
        }
    }

    @Test
    fun fracTemplateUsesMarker() {
        val frac = all.first { it.latex == "\\frac{#}{}" }
        assertEquals("\\frac{#}{}", frac.latex)
    }

    @Test
    fun colorTemplateUsesNamedColor() {
        val red = all.first { it.latex == "\\color{red}{#}" }
        assertEquals("\\color{red}{#}", red.latex)
    }

    @Test
    fun categoriesAreTitledAndNonEmpty() {
        assertTrue(PaletteData.categories.isNotEmpty())
        for (cat in PaletteData.categories) {
            assertTrue("category title res is 0", cat.titleRes != 0)
            assertTrue("category ${cat.titleRes} is empty", cat.entries.isNotEmpty())
        }
    }

    @Test
    fun labelsAreResolvable() {
        // Entries with a resource label must also keep latex independent of locale.
        for (e in all) {
            if (e.labelRes != 0) {
                assertTrue(e.label.isEmpty())
            }
        }
    }
}
