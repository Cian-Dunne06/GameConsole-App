package service

import model.Game
import org.junit.jupiter.api.Nested
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertNull
import org.junit.jupiter.api.io.TempDir
import persistence.JSONSerializer
import java.io.File
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GameServiceTest {

    private val service = GameService()

    private fun addGame(
        title: String = "Zelda",
        version: Int? = null,
        rating: Int = 97,
        releaseYear: Int = 2017,
        genre: String = "Adventure"
    ) = service.addGame(title, version, rating, releaseYear, genre)

    @Nested
    inner class GetGames {

        @Test
        fun `a new service has no games`() {
            assertTrue(service.getGames().isEmpty())
        }
    }

    @Nested
    inner class AddGame {

        @Test
        fun `addGame stores the game and returns it`() {
            val game = addGame()
            assertEquals("Zelda", game.title)
            assertEquals(97, game.rating)
            assertEquals(listOf(game), service.getGames())
        }

        @Test
        fun `ids are assigned in sequence starting at 0`() {
            assertEquals(0, addGame().gameId)
            assertEquals(1, addGame(title = "Mario").gameId)
            assertEquals(2, addGame(title = "Halo").gameId)
        }

        @Test
        fun `adding an invalid game is rejected and nothing is stored`() {
            assertFailsWith<IllegalArgumentException> { addGame(title = "") }
            assertTrue(service.getGames().isEmpty())
        }

        @Test
        fun `a rejected add does not use up an id`() {
            assertFailsWith<IllegalArgumentException> { addGame(rating = 101) }
            assertEquals(0, addGame().gameId)
        }

        @Test
        fun `addGame stores the version`() {
            val game = addGame(title = "Super Mario Galaxy", version = 2)
            assertEquals(2, game.version)
            assertEquals(game, service.findGameById(game.gameId))
        }
    }

    @Nested
    inner class FindGameById {
        @Test
        fun `findGameById returns the game with that id`() {
            val zelda = addGame()
            val mario = addGame(title = "Mario")
            assertEquals(zelda, service.findGameById(zelda.gameId))
            assertEquals(mario, service.findGameById(mario.gameId))
        }

        @Test
        fun `findGameById returns null when no game has that id`() {
            addGame()
            assertNull(service.findGameById(99))
        }

        @Test
        fun `findGameById returns null on an empty service`() {
            assertNull(service.findGameById(0))
        }
    }

    @Nested
    inner class UpdateGame {

        private val newYear = 2023

        @Test
        fun `updateGame replaces the values and returns true`() {
            val original = addGame()
            val result = service.updateGame(original.gameId, "Mario", null,80, newYear, "Platformer")
            assertTrue(result)
            assertEquals(
                Game(original.gameId, "Mario", null, 80, newYear, "Platformer"),
                service.findGameById(original.gameId)
            )
        }

        @Test
        fun `updateGame changes only the game with that id`() {
            val zelda = addGame()
            val mario = addGame(title = "Mario")
            service.updateGame(zelda.gameId, "Halo", null, 80, newYear, "Shooter")
            assertEquals(mario, service.findGameById(mario.gameId))
            assertEquals(2, service.getGames().size)
        }

        @Test
        fun `updateGame returns false and changes nothing when the id does not exist`() {
            val zelda = addGame()
            assertFalse(service.updateGame(99, "Mario", null, 80, newYear, "Platformer"))
            assertEquals(listOf(zelda), service.getGames())
        }

        @Test
        fun `updateGame with invalid data is rejected and the stored game is unchanged`() {
            val zelda = addGame()
            assertFailsWith<IllegalArgumentException> {
                service.updateGame(zelda.gameId, "", null, 80, newYear, "Platformer")
            }
            assertEquals(zelda, service.findGameById(zelda.gameId))
        }
    }

    @Nested
    inner class DeleteGame {

        @Test
        fun `deleteGame removes the game and returns true`() {
            val zelda = addGame()
            assertTrue(service.deleteGame(zelda.gameId))
            assertNull(service.findGameById(zelda.gameId))
            assertTrue(service.getGames().isEmpty())
        }

        @Test
        fun `deleteGame removes only the game with that id`() {
            val zelda = addGame()
            val mario = addGame(title = "Mario")
            service.deleteGame(zelda.gameId)
            assertEquals(listOf(mario), service.getGames())
        }

        @Test
        fun `deleteGame returns false and changes nothing when the id does not exist`() {
            val zelda = addGame()
            assertFalse(service.deleteGame(99))
            assertEquals(listOf(zelda), service.getGames())
        }

        @Test
        fun `deleteGame returns false on an empty service`() {
            assertFalse(service.deleteGame(0))
        }

        @Test
        fun `ids are not reused after a delete`() {
            val zelda = addGame()
            addGame(title = "Mario")
            service.deleteGame(zelda.gameId)
            assertEquals(2, addGame(title = "Halo").gameId)
            assertEquals(3, addGame(title = "Doom").gameId)
        }
    }

    @Nested
    inner class SearchGames {

        private fun addSampleGames() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.addGame("FIFA", 23, 75, 2022, "Sports")
            service.addGame("FIFA", 24, 78, 2023, "Sports")
        }

        @Test
        fun `search finds games whose title contains the text`() {
            addSampleGames()

            assertEquals(listOf("Zelda"), service.searchGames("zel").map { it.title })
        }

        @Test
        fun `search ignores case`() {
            addSampleGames()

            assertEquals(listOf("Zelda"), service.searchGames("ZELDA").map { it.title })
        }

        @Test
        fun `search matches the version number in the display title`() {
            addSampleGames()

            assertEquals(listOf(23), service.searchGames("FIFA 23").map { it.version })
        }

        @Test
        fun `search returns every match`() {
            addSampleGames()

            assertEquals(2, service.searchGames("fifa").size)
        }

        @Test
        fun `search ignores spaces around the text`() {
            addSampleGames()

            assertEquals(listOf("Zelda"), service.searchGames("  zelda ").map { it.title })
        }

        @Test
        fun `search with no match returns an empty list`() {
            addSampleGames()

            assertTrue(service.searchGames("Mario").isEmpty())
        }

        @Test
        fun `blank search returns an empty list`() {
            addSampleGames()

            assertTrue(service.searchGames("").isEmpty())
            assertTrue(service.searchGames("   ").isEmpty())
        }

        @Test
        fun `search on an empty service returns an empty list`() {
            assertTrue(service.searchGames("zelda").isEmpty())
        }
    }

    @Nested
    inner class FilterGames {

        private fun addSampleGames() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.addGame("FIFA", 23, 75, 2022, "Sports")
            service.addGame("NBA", 24, 75, 2022, "Sports")
            service.addGame("Doom", null, 60, 1993, "Shooter")
        }

        @Test
        fun `genre filter finds games with that genre`() {
            addSampleGames()

            assertEquals(listOf("FIFA", "NBA"), service.filterGamesByGenre("Sports").map { it.title })
        }

        @Test
        fun `genre filter ignores case and surrounding spaces`() {
            addSampleGames()

            assertEquals(listOf("Zelda"), service.filterGamesByGenre("  adventure ").map { it.title })
        }

        @Test
        fun `genre filter needs the whole genre to match`() {
            addSampleGames()

            assertTrue(service.filterGamesByGenre("Sport").isEmpty())
        }

        @Test
        fun `genre filter with no match returns an empty list`() {
            addSampleGames()

            assertTrue(service.filterGamesByGenre("Puzzle").isEmpty())
            assertTrue(service.filterGamesByGenre("").isEmpty())
        }

        @Test
        fun `minimum rating includes the boundary`() {
            addSampleGames()

            assertEquals(listOf("Zelda", "FIFA", "NBA"), service.filterGamesByMinRating(75).map { it.title })
        }

        @Test
        fun `minimum rating excludes lower ratings`() {
            addSampleGames()

            assertEquals(listOf("Zelda"), service.filterGamesByMinRating(76).map { it.title })
        }

        @Test
        fun `minimum rating of zero returns every game`() {
            addSampleGames()

            assertEquals(4, service.filterGamesByMinRating(0).size)
        }

        @Test
        fun `year filter finds games from exactly that year`() {
            addSampleGames()

            assertEquals(listOf("FIFA", "NBA"), service.filterGamesByYear(2022).map { it.title })
        }

        @Test
        fun `year filter with no match returns an empty list`() {
            addSampleGames()

            assertTrue(service.filterGamesByYear(2000).isEmpty())
        }

        @Test
        fun `filters on an empty service return empty lists`() {
            assertTrue(service.filterGamesByGenre("Sports").isEmpty())
            assertTrue(service.filterGamesByMinRating(0).isEmpty())
            assertTrue(service.filterGamesByYear(2022).isEmpty())
        }
    }

    @Nested
    inner class AverageRating {

        @Test
        fun `average rating of several games`() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.addGame("FIFA", 23, 75, 2022, "Sports")

            assertEquals(82.5, service.averageRating())
        }

        @Test
        fun `average rating of one game is its rating`() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")

            assertEquals(90.0, service.averageRating())
        }

        @Test
        fun `average rating is null when there are no games`() {
            assertNull(service.averageRating())
        }
    }

    @Nested
    inner class TopRatedGames {

        @Test
        fun `top rated returns the game with the highest rating`() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.addGame("FIFA", 23, 75, 2022, "Sports")

            assertEquals(listOf("Zelda"), service.topRatedGames().map { it.title })
        }

        @Test
        fun `top rated returns every game in a tie`() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.addGame("FIFA", 23, 75, 2022, "Sports")
            service.addGame("Mario", null, 90, 2020, "Platformer")

            assertEquals(listOf("Zelda", "Mario"), service.topRatedGames().map { it.title })
        }

        @Test
        fun `top rated works when the highest rating is zero`() {
            service.addGame("Bad", null, 0, 2020, "Action")

            assertEquals(listOf("Bad"), service.topRatedGames().map { it.title })
        }

        @Test
        fun `top rated is empty when there are no games`() {
            assertTrue(service.topRatedGames().isEmpty())
        }
    }

    @Nested
    inner class GamesPerGenre {

        @Test
        fun `genres are counted and the most common comes first`() {
            service.addGame("Doom", null, 60, 1993, "Shooter")
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.addGame("FIFA", 23, 75, 2022, "Sports")
            service.addGame("NBA", 24, 75, 2022, "Sports")

            assertEquals(
                listOf("Sports" to 2, "Adventure" to 1, "Shooter" to 1),
                service.gamesPerGenre(),
            )
        }

        @Test
        fun `genres that differ only by case are counted together`() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.addGame("Mario", null, 85, 2020, "adventure")

            assertEquals(listOf("Adventure" to 2), service.gamesPerGenre())
        }

        @Test
        fun `one game gives one genre with a count of one`() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")

            assertEquals(listOf("Adventure" to 1), service.gamesPerGenre())
        }

        @Test
        fun `no games gives an empty list`() {
            assertTrue(service.gamesPerGenre().isEmpty())
        }
    }

    @Nested
    inner class Persistence {

        @TempDir
        lateinit var dir: File

        private fun serializer() = JSONSerializer(File(dir, "games.json"))

        @Test
        fun `stored games load into a new service`() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.addGame("FIFA", 23, 75, 2022, "Sports")
            service.store(serializer())

            val reloaded = GameService()
            reloaded.load(serializer())

            assertEquals(service.getGames(), reloaded.getGames())
        }

        @Test
        fun `new ids continue after the highest loaded id`() {
            repeat(3) { service.addGame("Game $it", null, 50, 2020, "Action") }
            service.deleteGame(1)
            service.store(serializer())

            val reloaded = GameService()
            reloaded.load(serializer())

            assertEquals(3, reloaded.addGame("New", null, 50, 2020, "Action").gameId)
        }

        @Test
        fun `load replaces existing games`() {
            service.addGame("Zelda", null, 90, 2017, "Adventure")
            service.store(serializer())

            val other = GameService()
            other.addGame("FIFA", 23, 75, 2022, "Sports")
            other.load(serializer())

            assertEquals(listOf("Zelda"), other.getGames().map { it.title })
        }

        @Test
        fun `loading an empty list starts ids at zero`() {
            service.store(serializer())

            val reloaded = GameService()
            reloaded.load(serializer())

            assertTrue(reloaded.getGames().isEmpty())
            assertEquals(0, reloaded.addGame("Zelda", null, 90, 2017, "Adventure").gameId)
        }

        @Test
        fun `invalid data is rejected and existing games are kept`() {
            File(dir, "games.json").writeText(
                """[{"gameId":0,"title":"Zelda","version":null,"rating":500,"releaseYear":2017,"genre":"Adventure"}]""",
            )
            service.addGame("FIFA", 23, 75, 2022, "Sports")

            assertFailsWith<Exception> { service.load(serializer()) }
            assertEquals(listOf("FIFA"), service.getGames().map { it.title })
        }
    }
}