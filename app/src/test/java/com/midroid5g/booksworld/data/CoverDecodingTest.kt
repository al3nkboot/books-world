package com.midroid5g.booksworld.data

import java.io.ByteArrayInputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoverDecodingTest {

    @Test
    fun sampleIsOneWhenImageFits() {
        assertEquals(1, CoverDecoding.inSampleSize(1024, 1024, 1024))
        assertEquals(1, CoverDecoding.inSampleSize(500, 800, 1024))
    }

    @Test
    fun sampleHalvesUntilBothSidesFit() {
        assertEquals(2, CoverDecoding.inSampleSize(1025, 1024, 1024))
        assertEquals(4, CoverDecoding.inSampleSize(4000, 3000, 1024))
        assertEquals(4, CoverDecoding.inSampleSize(1080, 1920, 512))
        assertEquals(16, CoverDecoding.inSampleSize(10000, 10000, 1024))
    }

    @Test
    fun sampleUsesLongestSide() {
        assertEquals(8, CoverDecoding.inSampleSize(800, 6000, 1024))
    }

    @Test
    fun invalidDimensionsFallBackToOne() {
        assertEquals(1, CoverDecoding.inSampleSize(0, 100, 1024))
        assertEquals(1, CoverDecoding.inSampleSize(100, -1, 1024))
        assertEquals(1, CoverDecoding.inSampleSize(100, 100, 0))
    }

    @Test
    fun normalReadPasses() {
        val source = byteArrayOf(1, 2, 3, 4)
        assertArrayEquals(source, CoverDecoding.readLimited(ByteArrayInputStream(source), 8))
    }

    @Test
    fun exactLimitPasses() {
        val source = byteArrayOf(1, 2, 3, 4)
        assertArrayEquals(source, CoverDecoding.readLimited(ByteArrayInputStream(source), 4))
    }

    @Test
    fun oversizedReadIsRejected() {
        val source = ByteArray(5) { it.toByte() }
        assertNull(CoverDecoding.readLimited(ByteArrayInputStream(source), 4))
    }

    @Test
    fun nonPositiveLimitIsRejected() {
        assertNull(CoverDecoding.readLimited(ByteArrayInputStream(byteArrayOf(1)), 0))
        assertNull(CoverDecoding.readLimited(ByteArrayInputStream(byteArrayOf(1)), -1))
    }

    @Test
    fun emptyStreamPasses() {
        assertArrayEquals(ByteArray(0), CoverDecoding.readLimited(ByteArrayInputStream(ByteArray(0)), 4))
    }
}
