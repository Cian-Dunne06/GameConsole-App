package utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ValidatedInputTest {
    private fun <T> inputs(vararg values: T): () -> T {
        val iterator = values.iterator()
        return { iterator.next() }
    }

    @Test
    fun `a valid first value is returned`() {
        assertEquals(5, readUntilValid(inputs(5), { it > 0 }, "bad"))
    }

    @Test
    fun `invalid values are skipped until a valid one`() {
        assertEquals(7, readUntilValid(inputs(-1, 0, 7), { it > 0 }, "bad"))
    }

    @Test
    fun `it reads only as often as needed`() {
        var reads = 0

        val result =
            readUntilValid({
                reads++
                if (reads < 3) -1 else 4
            }, { it > 0 }, "bad")

        assertEquals(4, result)
        assertEquals(3, reads)
    }

    @Test
    fun `null can be a valid value`() {
        assertNull(readUntilValid(inputs<Int?>(null), { it == null || it > 0 }, "bad"))
    }
}
