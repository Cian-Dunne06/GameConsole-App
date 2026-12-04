package ui

import model.Game
import service.GameConsoleService
import service.GameService
import utils.readIntInRange
import utils.readNextBoolean
import utils.readNextInt
import utils.readNextLine
import utils.readNonBlankLine
import utils.readOptionalVersion

private data class GameDetails(
    val title: String,
    val version: Int?,
    val rating: Int,
    val releaseYear: Int,
    val genre: String,
)

/** Menu for adding, listing, updating, deleting, searching and filtering games. */
class GameMenu(
    private val gameService: GameService,
    private val gameConsoleService: GameConsoleService,
) {
    fun start() {
        var option: Int
        do {
            option = showMenu()
            when (option) {
                1 -> addGame()
                2 -> listGames()
                3 -> updateGame()
                4 -> deleteGame()
                5 -> searchGames()
                6 -> filterGames()
                0 -> println("Returning to main menu")
                else -> println(failure("Invalid option"))
            }
        } while (option != 0)
    }

    private fun showMenu(): Int {
        println(
            """
            |------------------------------
            ||        ${title("Game Library")}        |
            |------------------------------
            ||  1) Add a game             |
            ||  2) List games             |
            ||  3) Update a game          |
            ||  4) Delete a game          |
            ||  5) Search games           |
            ||  6) Filter games           |
            |------------------------------
            ||  0) Back                   |
            |------------------------------
            """.trimMargin(),
        )
        return readNextInt("==>> ")
    }

    private fun listGames() {
        val games = gameService.getGames()
        if (games.isEmpty()) {
            println("No games stored")
        } else {
            games.forEach { println(it) }
            println("There are ${games.size} games")
        }
    }

    private fun searchGames() {
        if (gameService.getGames().isEmpty()) {
            println("No games stored")
            return
        }

        val text = readNextLine("Search by title: ").trim()
        if (text.isEmpty()) {
            println(failure("Nothing entered"))
            return
        }

        val results = gameService.searchGames(text)
        if (results.isEmpty()) {
            println("No games match '$text'")
        } else {
            results.forEach { println(it) }
            println("${results.size} game(s) found")
        }
    }

    private fun filterGames() {
        if (gameService.getGames().isEmpty()) {
            println("No games stored")
            return
        }

        println("Filter by: 1) Genre  2) Minimum rating  3) Release year  0) Cancel")
        val results =
            when (readNextInt("==>> ")) {
                1 -> {
                    gameService.filterGamesByGenre(readNextLine("Genre: "))
                }

                2 -> {
                    gameService.filterGamesByMinRating(readNextInt("Minimum rating (0-100): "))
                }

                3 -> {
                    gameService.filterGamesByYear(readNextInt("Release year: "))
                }

                0 -> {
                    return
                }

                else -> {
                    println(failure("Invalid option"))
                    return
                }
            }

        if (results.isEmpty()) {
            println("No games match that filter")
        } else {
            results.forEach { println(it) }
            println("${results.size} game(s) found")
        }
    }

    private fun readGameDetails(): GameDetails {
        val ratings = Game.RATING_RANGE
        val years = Game.releaseYearRange()

        return GameDetails(
            title = readNonBlankLine("Title: "),
            version = readOptionalVersion("Version (leave blank if none): "),
            rating = readIntInRange("Rating (${ratings.first}-${ratings.last}): ", ratings),
            releaseYear = readIntInRange("Release year (${years.first}-${years.last}): ", years),
            genre = readNonBlankLine("Genre: "),
        )
    }

    private fun addGame() {
        val details = readGameDetails()

        try {
            val game =
                gameService.addGame(
                    details.title,
                    details.version,
                    details.rating,
                    details.releaseYear,
                    details.genre,
                )
            println(success("Game added:") + "\n$game")
        } catch (e: IllegalArgumentException) {
            println(failure("Game not added: ${e.message}"))
        }
    }

    private fun updateGame() {
        if (gameService.getGames().isEmpty()) {
            println("No games stored")
            return
        }

        listGames()
        val id = readNextInt("ID of the game to update: ")
        val existing = gameService.findGameById(id)
        if (existing == null) {
            println(failure("No game with ID $id"))
            return
        }

        println("Updating:\n$existing")
        val details = readGameDetails()

        try {
            val updated =
                gameService.updateGame(
                    id,
                    details.title,
                    details.version,
                    details.rating,
                    details.releaseYear,
                    details.genre,
                )
            println(if (updated) success("Game updated") else failure("Game not found"))
        } catch (e: IllegalArgumentException) {
            println(failure("Game not updated: ${e.message}"))
        }
    }

    private fun deleteGame() {
        if (gameService.getGames().isEmpty()) {
            println("No games stored")
            return
        }

        listGames()
        val id = readNextInt("ID of the game to delete: ")
        val game = gameService.findGameById(id)
        if (game == null) {
            println(failure("No game with ID $id"))
            return
        }

        if (readNextBoolean("Delete '${game.displayTitle}'? (y/n): ")) {
            if (gameService.deleteGame(id)) {
                gameConsoleService.removeLinksForGame(id)
                println(success("Game deleted"))
            } else {
                println(failure("Game not found"))
            }
        } else {
            println("Delete cancelled")
        }
    }
}
