import service.ConsoleService
import service.GameConsoleService
import service.GameService
import ui.MainMenu

fun main() {
    val gameService = GameService()
    val consoleService = ConsoleService()
    val gameConsoleService = GameConsoleService(gameService, consoleService)

    MainMenu(gameService, consoleService, gameConsoleService).start()
}