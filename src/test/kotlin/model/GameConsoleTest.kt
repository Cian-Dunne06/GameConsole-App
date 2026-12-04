package model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GameConsoleTest {
    private fun validLink(
        gameId: Int = 1,
        consoleId: Int = 2,
        price: Double = 59.99,
    ) = GameConsole(gameId, consoleId, price)

    @Test
    fun `valid link stores its values`() {
        val link = validLink()

        assertEquals(1, link.gameId)
        assertEquals(2, link.consoleId)
        assertEquals(59.99, link.price)
    }

    @Test
    fun `ids of zero are accepted`() {
        val link = validLink(gameId = 0, consoleId = 0)

        assertEquals(0, link.gameId)
        assertEquals(0, link.consoleId)
    }

    @Test
    fun `negative game id is rejected`() {
        assertFailsWith<IllegalArgumentException> { validLink(gameId = -1) }
    }

    @Test
    fun `negative console id is rejected`() {
        assertFailsWith<IllegalArgumentException> { validLink(consoleId = -1) }
    }

    @Test
    fun `price of zero is accepted`() {
        assertEquals(0.0, validLink(price = 0.0).price)
    }

    @Test
    fun `negative price is rejected`() {
        assertFailsWith<IllegalArgumentException> { validLink(price = -0.01) }
    }

    @Test
    fun `infinite price is rejected`() {
        assertFailsWith<IllegalArgumentException> { validLink(price = Double.POSITIVE_INFINITY) }
    }

    @Test
    fun `NaN price is rejected`() {
        assertFailsWith<IllegalArgumentException> { validLink(price = Double.NaN) }
    }
}
