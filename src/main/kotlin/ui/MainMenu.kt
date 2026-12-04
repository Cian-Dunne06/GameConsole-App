package ui

import service.ConsoleService
import service.GameConsoleService
import service.GameService
import utils.readNextInt

/** The top-level menu: games, consoles, links and reports. */
class MainMenu(
    gameService: GameService,
    consoleService: ConsoleService,
    gameConsoleService: GameConsoleService,
) {
    private val gameMenu = GameMenu(gameService, gameConsoleService)
    private val consoleMenu = ConsoleMenu(consoleService, gameConsoleService)
    private val linkMenu = LinkMenu(gameService, consoleService, gameConsoleService)
    private val reportMenu = ReportMenu(gameService, consoleService, gameConsoleService)

    fun start() {
        var option: Int
        do {
            option = showMenu()
            when (option) {
                1 -> gameMenu.start()
                2 -> consoleMenu.start()
                3 -> linkMenu.start()
                4 -> reportMenu.start()
                0 -> println(success("Exiting App"))
                else -> println(failure("Invalid option"))
            }
        } while (option != 0)
    }

    private fun showMenu(): Int {
        println(
            """
            |------------------------------
            ||      ${title("Game Console App")}      |
            |------------------------------
            ||  1) Games                  |
            ||  2) Consoles               |
            ||  3) Links                  |
            ||  4) Reports                |
            |------------------------------
            ||  0) Exit                   |
            |------------------------------
            """.trimMargin(),
        )
        return readNextInt("==>> ")
    }
}
