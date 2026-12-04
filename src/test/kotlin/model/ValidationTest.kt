package model

import java.time.Year
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ValidationTest {
    @Test
    fun `zero and positive amounts are valid`() {
        assertTrue(isValidAmount(0.0))
        assertTrue(isValidAmount(59.99))
    }

    @Test
    fun `negative amounts are invalid`() {
        assertFalse(isValidAmount(-0.01))
    }

    @Test
    fun `infinite and NaN amounts are invalid`() {
        assertFalse(isValidAmount(Double.POSITIVE_INFINITY))
        assertFalse(isValidAmount(Double.NaN))
    }

    @Test
    fun `year range runs from the minimum to next year`() {
        assertEquals(1958..Year.now().value + 1, yearRange(1958))
    }
}
