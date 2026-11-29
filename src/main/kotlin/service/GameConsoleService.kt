package service

import model.GameConsole

class GameConsoleService(
    private val gameService: GameService,
    private val consoleService: ConsoleService
) {
    private val links = ArrayList<GameConsole>()

    fun getLinks(): List<GameConsole> = links

    fun link(gameId: Int, consoleId: Int, price: Double): GameConsole? {
        if (gameService.findGameById(gameId) == null) return null
        if (consoleService.findConsoleById(consoleId) == null) return null
        if (links.any { it.gameId == gameId && it.consoleId == consoleId }) return null

        val newLink = GameConsole(gameId, consoleId, price)
        links.add(newLink)
        return newLink
    }
}