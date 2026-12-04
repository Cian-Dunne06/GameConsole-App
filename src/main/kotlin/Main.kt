import persistence.loadData
import persistence.saveData
import service.ConsoleService
import service.GameConsoleService
import service.GameService
import ui.MainMenu
import ui.chooseStorageFormat
import ui.confirmContinueWithEmptyData

fun main() {
    val gameService = GameService()
    val consoleService = ConsoleService()
    val gameConsoleService = GameConsoleService(gameService, consoleService)

    val useJson = chooseStorageFormat()
    if (!loadData(useJson, gameService, consoleService, gameConsoleService) &&
        !confirmContinueWithEmptyData()
    ) {
        println("Exiting without changing any files")
        return
    }

    MainMenu(gameService, consoleService, gameConsoleService).start()

    saveData(useJson, gameService, consoleService, gameConsoleService)
}
