package persistence

import service.ConsoleService
import service.GameConsoleService
import service.GameService
import java.io.File

/**
 * Loads games, consoles and links from the `data` folder, in JSON or XML.
 *
 * A missing file is skipped, so a first run starts empty.
 *
 * @return `true` if everything loaded, `false` if a file could not be read or held invalid data.
 */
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

/** Saves games, consoles and links to the `data` folder, in JSON or XML, creating the folder if needed. */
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
