package ui

import model.Console
import model.Game
import service.ConsoleService
import service.GameConsoleService
import service.GameService
import utils.readNextBoolean
import utils.readNextInt
import utils.readValidAmount

/** Menu for linking games to consoles, changing prices and viewing each side of a link. */
class LinkMenu(
    private val gameService: GameService,
    private val consoleService: ConsoleService,
    private val gameConsoleService: GameConsoleService,
) {
    fun start() {
        var option: Int
        do {
            option = showMenu()
            when (option) {
                1 -> addLink()
                2 -> removeLink()
                3 -> updatePrice()
                4 -> listConsolesForGame()
                5 -> listGamesForConsole()
                0 -> println("Returning to main menu")
                else -> println(failure("Invalid option"))
            }
        } while (option != 0)
    }

    private fun showMenu(): Int {
        println(
            """
            |------------------------------
            ||     ${title("Game Console Links")}     |
            |------------------------------
            ||  1) Link game to console   |
            ||  2) Unlink                 |
            ||  3) Update a price         |
            ||  4) Consoles for a game    |
            ||  5) Games for a console    |
            |------------------------------
            ||  0) Back                   |
            |------------------------------
            """.trimMargin(),
        )
        return readNextInt("==>> ")
    }

    private fun addLink() {
        val game = chooseGame() ?: return
        val console = chooseConsole() ?: return
        if (findPrice(game.gameId, console.consoleId) != null) {
            println(failure("Those are already linked"))
            return
        }

        val price = readValidAmount("Price: ")
        try {
            val link = gameConsoleService.link(game.gameId, console.consoleId, price)
            println(if (link != null) success("Linked") else failure("Link not added"))
        } catch (e: IllegalArgumentException) {
            println(failure("Link not added: ${e.message}"))
        }
    }

    private fun removeLink() {
        val (game, console) = chooseLink() ?: return

        if (readNextBoolean("Unlink '${game.displayTitle}' from '${console.name}'? (y/n): ")) {
            val removed = gameConsoleService.unlink(game.gameId, console.consoleId)
            println(if (removed) success("Unlinked") else failure("Link not found"))
        } else {
            println("Unlink cancelled")
        }
    }

    private fun updatePrice() {
        val (game, console) = chooseLink() ?: return

        val price = readValidAmount("New price: ")
        try {
            val updated = gameConsoleService.updatePrice(game.gameId, console.consoleId, price)
            println(if (updated) success("Price updated") else failure("Link not found"))
        } catch (e: IllegalArgumentException) {
            println(failure("Price not updated: ${e.message}"))
        }
    }

    private fun listConsolesForGame() {
        val game = chooseGame() ?: return
        val consoles = gameConsoleService.getConsolesForGame(game.gameId)
        if (consoles.isEmpty()) {
            println("No consoles linked to ${game.displayTitle}")
        } else {
            printConsoles(game, consoles)
        }
    }

    private fun listGamesForConsole() {
        val console = chooseConsole() ?: return
        val games = gameConsoleService.getGamesForConsole(console.consoleId)
        if (games.isEmpty()) {
            println("No games linked to ${console.name}")
        } else {
            games.forEach { printRow(it.gameId, it.displayTitle, findPrice(it.gameId, console.consoleId)) }
        }
    }

    private fun chooseGame(): Game? {
        val games = gameService.getGames()
        if (games.isEmpty()) {
            println("No games stored")
            return null
        }

        games.forEach { println("(${it.gameId}) ${it.displayTitle}") }
        val id = readNextInt("Game ID: ")
        val game = gameService.findGameById(id)
        if (game == null) println(failure("No game with ID $id"))
        return game
    }

    private fun chooseConsole(): Console? {
        val consoles = consoleService.getConsoles()
        if (consoles.isEmpty()) {
            println("No consoles stored")
            return null
        }

        consoles.forEach { println("(${it.consoleId}) ${it.name}") }
        val id = readNextInt("Console ID: ")
        val console = consoleService.findConsoleById(id)
        if (console == null) println(failure("No console with ID $id"))
        return console
    }

    private fun chooseLink(): Pair<Game, Console>? {
        val game = chooseGame() ?: return null
        val consoles = gameConsoleService.getConsolesForGame(game.gameId)
        if (consoles.isEmpty()) {
            println("No consoles linked to ${game.displayTitle}")
            return null
        }

        printConsoles(game, consoles)
        val id = readNextInt("Console ID: ")
        val console = consoles.find { it.consoleId == id }
        if (console == null) {
            println(failure("${game.displayTitle} is not linked to a console with ID $id"))
            return null
        }
        return game to console
    }

    private fun printConsoles(
        game: Game,
        consoles: List<Console>,
    ) {
        consoles.forEach { printRow(it.consoleId, it.name, findPrice(game.gameId, it.consoleId)) }
    }

    private fun printRow(
        id: Int,
        name: String,
        price: Double?,
    ) {
        println("($id) $name | Price: ${"%.2f".format(price)}")
    }

    private fun findPrice(
        gameId: Int,
        consoleId: Int,
    ): Double? =
        gameConsoleService
            .getLinks()
            .find { it.gameId == gameId && it.consoleId == consoleId }
            ?.price
}
