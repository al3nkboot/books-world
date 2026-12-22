package com.midroid5g.booksworld.ui

import androidx.compose.ui.graphics.Color
import com.midroid5g.booksworld.ui.components.averageCoverColor
import com.midroid5g.booksworld.ui.components.headerTint
import com.midroid5g.booksworld.ui.components.onTintColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverTintTest {

    @Test
    fun averageIgnoresTransparentAndGreyPixels() {
        val teal = 0xFF0E7C86.toInt()
        val grey = 0xFF808080.toInt()
        val transparentRed = 0x00FF0000
        val color = averageCoverColor(intArrayOf(teal, teal, grey, transparentRed))
        assertEquals(Color(0xFF0E7C86), color)
    }

    @Test
    fun paleCoverFallsBackToNull() {
        assertNull(averageCoverColor(intArrayOf(0xFFF5F5F5.toInt(), 0xFFEEEEEE.toInt())))
        assertNull(averageCoverColor(intArrayOf()))
    }

    @Test
    fun headerTintStaysBetweenTintAndSurface() {
        val blended = headerTint(Color(0xFF0E7C86), Color(0xFFFCF7EE), dark = false)
        assertTrue(blended.red in 0.05f..0.99f)
        assertTrue(blended.green > blended.red)
    }

    @Test
    fun onTintPicksReadableForeground() {
        assertEquals(Color.White, onTintColor(Color(0xFF0E7C86)))
        assertEquals(Color(0xFF1D1A14), onTintColor(Color(0xFFF3E2BE)))
    }
}
