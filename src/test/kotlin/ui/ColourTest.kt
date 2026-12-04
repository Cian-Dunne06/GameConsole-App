package ui

import org.junit.jupiter.api.AfterEach
import kotlin.test.Test
import kotlin.test.assertEquals

class ColourTest {
    private val original = colourEnabled

    @AfterEach
    fun restoreColour() {
        colourEnabled = original
    }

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
    fun `titles and headings are bold`() {
        colourEnabled = true

        assertEquals("\u001B[1;96mMenu\u001B[0m", title("Menu"))
        assertEquals("\u001B[1;93mReport\u001B[0m", heading("Report"))
    }
}
