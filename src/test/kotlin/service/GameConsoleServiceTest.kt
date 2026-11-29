package service

import org.junit.jupiter.api.Nested
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameConsoleServiceTest {

    private val gameService = GameService()
    private val consoleService = ConsoleService()
    private val service = GameConsoleService(gameService, consoleService)

    private fun addGame() = gameService.addGame("Zelda", null, 90, 2017, "Adventure")

    private fun addConsole() = consoleService.addConsole("Switch", "Nintendo", 2017, 299.99, true)

    @Nested
    inner class Link {

        @Test
        fun `linking an existing game and console stores the link`() {
            val game = addGame()
            val console = addConsole()

            val link = service.link(game.gameId, console.consoleId, 59.99)

            assertNotNull(link)
            assertEquals(listOf(link), service.getLinks())
        }

        @Test
        fun `unknown game id is rejected`() {
            val console = addConsole()

            assertNull(service.link(99, console.consoleId, 59.99))
            assertTrue(service.getLinks().isEmpty())
        }

        @Test
        fun `unknown console id is rejected`() {
            val game = addGame()

            assertNull(service.link(game.gameId, 99, 59.99))
            assertTrue(service.getLinks().isEmpty())
        }

        @Test
        fun `duplicate link is rejected even with a different price`() {
            val game = addGame()
            val console = addConsole()
            service.link(game.gameId, console.consoleId, 59.99)

            assertNull(service.link(game.gameId, console.consoleId, 39.99))
            assertEquals(1, service.getLinks().size)
        }

        @Test
        fun `one game can be linked to two consoles`() {
            val game = addGame()
            val first = addConsole()
            val second = addConsole()
            service.link(game.gameId, first.consoleId, 59.99)

            assertNotNull(service.link(game.gameId, second.consoleId, 59.99))
            assertEquals(2, service.getLinks().size)
        }

        @Test
        fun `one console can be linked to two games`() {
            val first = addGame()
            val second = addGame()
            val console = addConsole()
            service.link(first.gameId, console.consoleId, 59.99)

            assertNotNull(service.link(second.gameId, console.consoleId, 59.99))
            assertEquals(2, service.getLinks().size)
        }

        @Test
        fun `invalid price is rejected and nothing is stored`() {
            val game = addGame()
            val console = addConsole()

            assertFailsWith<IllegalArgumentException> {
                service.link(game.gameId, console.consoleId, -1.0)
            }
            assertTrue(service.getLinks().isEmpty())
        }
    }
}