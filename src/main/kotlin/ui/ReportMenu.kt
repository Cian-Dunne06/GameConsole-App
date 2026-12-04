package ui

import service.ConsoleService
import service.GameConsoleService
import service.GameService
import utils.readNextInt

/** Menu that prints the reports about games, consoles and links; it does no calculation itself. */
class ReportMenu(
    private val gameService: GameService,
    private val consoleService: ConsoleService,
    private val gameConsoleService: GameConsoleService,
) {
    fun start() {
        var option: Int
        do {
            option = showMenu()
            when (option) {
                1 -> totals()
                2 -> averageRating()
                3 -> topRatedGames()
                4 -> gamesPerGenre()
                5 -> averageCost()
                6 -> consolesPerCompany()
                7 -> gamesPerConsole()
                8 -> valuePerConsole()
                9 -> gamesOnNoConsole()
                10 -> mostExpensiveLink()
                0 -> println("Returning to main menu")
                else -> println(failure("Invalid option"))
            }
        } while (option != 0)
    }

    private fun showMenu(): Int {
        println(
            """
            |------------------------------
            ||          ${title("Reports")}           |
            |------------------------------
            ||  1) Totals                 |
            ||  2) Average game rating    |
            ||  3) Top-rated games        |
            ||  4) Games per genre        |
            ||  5) Average console cost   |
            ||  6) Consoles per company   |
            ||  7) Games per console      |
            ||  8) Value per console      |
            ||  9) Games on no console    |
            || 10) Most expensive link    |
            |------------------------------
            ||  0) Back                   |
            |------------------------------
            """.trimMargin(),
        )
        return readNextInt("==>> ")
    }

    private fun totals() {
        println(heading("Totals"))
        println("Games: ${gameService.getGames().size}")
        println("Consoles: ${consoleService.getConsoles().size}")
        println("Links: ${gameConsoleService.getLinks().size}")
    }

    private fun averageRating() {
        val average = gameService.averageRating()
        if (average == null) {
            println("No games stored")
        } else {
            println(heading("Average rating"))
            println("${"%.1f".format(average)}/100")
        }
    }

    private fun topRatedGames() {
        val games = gameService.topRatedGames()
        if (games.isEmpty()) {
            println("No games stored")
        } else {
            println(heading("Top rated (${games.first().rating}/100)"))
            games.forEach { println(it.displayTitle) }
        }
    }

    private fun gamesPerGenre() {
        val genres = gameService.gamesPerGenre()
        if (genres.isEmpty()) {
            println("No games stored")
        } else {
            println(heading("Games per genre"))
            genres.forEach { (genre, count) -> println("$genre: $count") }
        }
    }

    private fun averageCost() {
        val average = consoleService.averageCost()
        if (average == null) {
            println("No consoles stored")
        } else {
            println(heading("Average cost"))
            println("%.2f".format(average))
        }
    }

    private fun consolesPerCompany() {
        val companies = consoleService.consolesPerCompany()
        if (companies.isEmpty()) {
            println("No consoles stored")
        } else {
            println(heading("Consoles per company"))
            companies.forEach { (company, count) -> println("$company: $count") }
        }
    }

    private fun gamesPerConsole() {
        val counts = gameConsoleService.gamesPerConsole()
        if (counts.isEmpty()) {
            println("No consoles stored")
        } else {
            println(heading("Games per console"))
            counts.forEach { (console, count) -> println("${console.name}: $count") }
        }
    }

    private fun valuePerConsole() {
        val values = gameConsoleService.libraryValuePerConsole()
        if (values.isEmpty()) {
            println("No consoles stored")
        } else {
            println(heading("Value per console"))
            values.forEach { (console, value) -> println("${console.name}: ${"%.2f".format(value)}") }
        }
    }

    private fun gamesOnNoConsole() {
        if (gameService.getGames().isEmpty()) {
            println("No games stored")
            return
        }

        val games = gameConsoleService.gamesOnNoConsole()
        if (games.isEmpty()) {
            println("Every game is linked to a console")
        } else {
            println(heading("Games on no console"))
            games.forEach { println(it.displayTitle) }
        }
    }

    private fun mostExpensiveLink() {
        val link = gameConsoleService.mostExpensiveLink()
        if (link == null) {
            println("No links stored")
            return
        }

        val game = gameService.findGameById(link.gameId)
        val console = consoleService.findConsoleById(link.consoleId)
        println(heading("Most expensive link"))
        println(
            "${game?.displayTitle ?: "Unknown game"} on ${console?.name ?: "Unknown console"}: " +
                    "%.2f".format(link.price),
        )
    }
}