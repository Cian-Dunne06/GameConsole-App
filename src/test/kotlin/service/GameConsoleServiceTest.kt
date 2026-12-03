package service

import org.junit.jupiter.api.Nested
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import org.junit.jupiter.api.io.TempDir
import persistence.JSONSerializer
import java.io.File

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

    private fun addTwoLinks(): Pair<Int, Int> {
        val game = addGame()
        val first = addConsole()
        val second = addConsole()
        service.link(game.gameId, first.consoleId, 59.99)
        service.link(game.gameId, second.consoleId, 49.99)
        return first.consoleId to second.consoleId
    }

    @Nested
    inner class Unlink {

        @Test
        fun `unlink removes only the matching link`() {
            val (first, second) = addTwoLinks()

            assertTrue(service.unlink(0, second))
            assertEquals(listOf(first), service.getLinks().map { it.consoleId })
        }

        @Test
        fun `unlinking an unknown pair returns false`() {
            addTwoLinks()

            assertFalse(service.unlink(0, 99))
            assertEquals(2, service.getLinks().size)
        }
    }

    @Nested
    inner class UpdatePrice {

        @Test
        fun `update changes only the matching link`() {
            val (_, second) = addTwoLinks()

            assertTrue(service.updatePrice(0, second, 19.99))
            assertEquals(listOf(59.99, 19.99), service.getLinks().map { it.price })
        }

        @Test
        fun `updating an unknown pair returns false`() {
            addTwoLinks()

            assertFalse(service.updatePrice(0, 99, 19.99))
            assertEquals(listOf(59.99, 49.99), service.getLinks().map { it.price })
        }

        @Test
        fun `invalid price is rejected and the old price is kept`() {
            val (_, second) = addTwoLinks()

            assertFailsWith<IllegalArgumentException> {
                service.updatePrice(0, second, -1.0)
            }
            assertEquals(listOf(59.99, 49.99), service.getLinks().map { it.price })
        }
    }

    private fun addSharedLinks() {
        addGame()     // game 0
        addGame()     // game 1
        addConsole()  // console 0
        addConsole()  // console 1
        service.link(0, 0, 59.99)
        service.link(0, 1, 49.99)
        service.link(1, 1, 39.99)
    }

    @Nested
    inner class Queries {

        @Test
        fun `returns only the consoles linked to the game`() {
            addSharedLinks()

            assertEquals(listOf(0, 1), service.getConsolesForGame(0).map { it.consoleId })
            assertEquals(listOf(1), service.getConsolesForGame(1).map { it.consoleId })
        }

        @Test
        fun `returns only the games linked to the console`() {
            addSharedLinks()

            assertEquals(listOf(0), service.getGamesForConsole(0).map { it.gameId })
            assertEquals(listOf(0, 1), service.getGamesForConsole(1).map { it.gameId })
        }

        @Test
        fun `unknown ids give empty lists`() {
            addSharedLinks()

            assertTrue(service.getConsolesForGame(99).isEmpty())
            assertTrue(service.getGamesForConsole(99).isEmpty())
        }
    }

    @Nested
    inner class RemoveLinks {

        @Test
        fun `removing a game's links keeps the others`() {
            addSharedLinks()

            service.removeLinksForGame(0)

            assertEquals(listOf(1), service.getLinks().map { it.gameId })
        }

        @Test
        fun `removing a console's links keeps the others`() {
            addSharedLinks()

            service.removeLinksForConsole(1)

            assertEquals(listOf(0), service.getLinks().map { it.consoleId })
        }
    }

    @Nested
    inner class ConsoleReports {

        private fun countsByConsoleId() = service.gamesPerConsole().map { it.first.consoleId to it.second }

        private fun valuesByConsoleId() = service.libraryValuePerConsole().associate { it.first.consoleId to it.second }

        @Test
        fun `games per console counts the links of each console`() {
            addSharedLinks()

            assertEquals(listOf(0 to 1, 1 to 2), countsByConsoleId())
        }

        @Test
        fun `games per console includes consoles with no games`() {
            addSharedLinks()
            addConsole()

            assertEquals(listOf(0 to 1, 1 to 2, 2 to 0), countsByConsoleId())
        }

        @Test
        fun `games per console drops after an unlink`() {
            addSharedLinks()
            service.unlink(0, 1)

            assertEquals(listOf(0 to 1, 1 to 1), countsByConsoleId())
        }

        @Test
        fun `games per console is empty when there are no consoles`() {
            assertTrue(service.gamesPerConsole().isEmpty())
        }

        @Test
        fun `library value adds up the link prices of each console`() {
            addSharedLinks()

            val values = valuesByConsoleId()
            assertEquals(59.99, values.getValue(0), 0.001)
            assertEquals(89.98, values.getValue(1), 0.001)
        }

        @Test
        fun `library value is zero for a console with no games`() {
            addSharedLinks()
            addConsole()

            assertEquals(0.0, valuesByConsoleId().getValue(2), 0.001)
        }

        @Test
        fun `library value follows a price update`() {
            addSharedLinks()
            service.updatePrice(1, 1, 10.0)

            assertEquals(59.99, valuesByConsoleId().getValue(1), 0.001)
        }

        @Test
        fun `library value is empty when there are no consoles`() {
            assertTrue(service.libraryValuePerConsole().isEmpty())
        }
    }

    @Nested
    inner class GamesOnNoConsole {

        @Test
        fun `lists only unlinked games`() {
            addSharedLinks()
            addGame()

            assertEquals(listOf(2), service.gamesOnNoConsole().map { it.gameId })
        }

        @Test
        fun `is empty when every game is linked`() {
            addSharedLinks()

            assertTrue(service.gamesOnNoConsole().isEmpty())
        }

        @Test
        fun `includes a game after its links are removed`() {
            addSharedLinks()
            service.removeLinksForGame(1)

            assertEquals(listOf(1), service.gamesOnNoConsole().map { it.gameId })
        }

        @Test
        fun `is empty when there are no games`() {
            assertTrue(service.gamesOnNoConsole().isEmpty())
        }
    }

    @Nested
    inner class MostExpensiveLink {

        @Test
        fun `is the link with the highest price`() {
            addSharedLinks()

            val link = service.mostExpensiveLink()

            assertEquals(0, link?.gameId)
            assertEquals(0, link?.consoleId)
            assertEquals(59.99, link?.price)
        }

        @Test
        fun `follows a price update`() {
            addSharedLinks()
            service.updatePrice(1, 1, 99.0)

            assertEquals(1, service.mostExpensiveLink()?.gameId)
        }

        @Test
        fun `is null when there are no links`() {
            addGame()
            addConsole()

            assertNull(service.mostExpensiveLink())
        }
    }

    @Nested
    inner class Persistence {

        @TempDir
        lateinit var dir: File

        private fun serializer() = JSONSerializer(File(dir, "links.json"))

        @Test
        fun `stored links load into a new service`() {
            addGame()
            addConsole()
            service.link(0, 0, 59.99)
            service.store(serializer())

            val reloaded = GameConsoleService(gameService, consoleService)
            reloaded.load(serializer())

            assertEquals(service.getLinks(), reloaded.getLinks())
        }

        @Test
        fun `load replaces existing links`() {
            addSharedLinks()
            service.store(serializer())

            val other = GameConsoleService(gameService, consoleService)
            other.link(1, 0, 10.0)
            other.load(serializer())

            assertEquals(service.getLinks(), other.getLinks())
        }

        @Test
        fun `invalid data is rejected and existing links are kept`() {
            addGame()
            addConsole()
            service.link(0, 0, 59.99)
            File(dir, "links.json").writeText("""[{"gameId":0,"consoleId":0,"price":-1.0}]""")

            assertFailsWith<Exception> { service.load(serializer()) }
            assertEquals(1, service.getLinks().size)
        }
    }
}