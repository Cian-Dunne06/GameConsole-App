package persistence

import service.ConsoleService
import service.GameConsoleService
import service.GameService
import java.io.File

fun loadData(
    useJson: Boolean,
    gameService: GameService,
    consoleService: ConsoleService,
    gameConsoleService: GameConsoleService,
): Boolean {
    try {
        val games = dataFile(useJson, "games")
        val consoles = dataFile(useJson, "consoles")
        val links = dataFile(useJson, "links")

        if (games.exists()) gameService.load(serializerFor(useJson, games))
        if (consoles.exists()) consoleService.load(serializerFor(useJson, consoles))
        if (links.exists()) gameConsoleService.load(serializerFor(useJson, links))
        return true
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
        return false
    }
}

fun saveData(
    useJson: Boolean,
    gameService: GameService,
    consoleService: ConsoleService,
    gameConsoleService: GameConsoleService,
) {
    try {
        File("data").mkdirs()
        gameService.store(serializerFor(useJson, dataFile(useJson, "games")))
        consoleService.store(serializerFor(useJson, dataFile(useJson, "consoles")))
        gameConsoleService.store(serializerFor(useJson, dataFile(useJson, "links")))
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

private fun dataFile(
    useJson: Boolean,
    name: String,
) = File("data", "$name.${if (useJson) "json" else "xml"}")

private fun serializerFor(
    useJson: Boolean,
    file: File,
): Serializer = if (useJson) JSONSerializer(file) else XMLSerializer(file)
