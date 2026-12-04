package ui

import org.junit.jupiter.api.AfterEach
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ColourTest {
    private val original = colourEnabled

    @AfterEach
    fun restoreColour() {
        colourEnabled = original
    }

    private fun plain(text: String) = text.replace(Regex("\u001B\\[[0-9;]*m"), "")

    @Test
    fun `text is unchanged when colour is off`() {
        colourEnabled = false

        assertEquals("Done", success("Done"))
        assertEquals("Oops", failure("Oops"))
    }

    @Test
    fun `text is wrapped in a colour code and a reset when colour is on`() {
        colourEnabled = true

        assertEquals("\u001B[92mDone\u001B[0m", success("Done"))
    }

    @Test
    fun `every row of a menu box has the same width`() {
        colourEnabled = false

        val lines = menuBox("Game Library", listOf("1) Add a game", "2) List games"), "0) Back").lines()

        assertEquals(8, lines.size)
        assertTrue(lines.all { it.length == 30 })
    }

    @Test
    fun `a menu box holds the title, the options and the last option`() {
        colourEnabled = false

        val box = menuBox("Game Library", listOf("1) Add a game"), "0) Back")

        assertTrue(box.contains("Game Library"))
        assertTrue(box.contains("1) Add a game"))
        assertTrue(box.contains("0) Back"))
    }

    @Test
    fun `a coloured menu box has the same text as a plain one`() {
        colourEnabled = false
        val plainBox = menuBox("Game Library", listOf("1) Add a game"), "0) Back")

        colourEnabled = true
        val colouredBox = menuBox("Game Library", listOf("1) Add a game"), "0) Back")

        assertTrue(colouredBox.contains("\u001B["))
        assertEquals(plainBox, plain(colouredBox))
    }
}
