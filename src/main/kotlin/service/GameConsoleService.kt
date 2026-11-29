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
        if (indexOfLink(gameId, consoleId) != -1) return null

        val newLink = GameConsole(gameId, consoleId, price)
        links.add(newLink)
        return newLink
    }

    fun unlink(gameId: Int, consoleId: Int): Boolean {
        val index = indexOfLink(gameId, consoleId)
        if (index == -1) return false

        links.removeAt(index)
        return true
    }

    fun updatePrice(gameId: Int, consoleId: Int, price: Double): Boolean {
        val index = indexOfLink(gameId, consoleId)
        if (index == -1) return false

        links[index] = links[index].copy(price = price)
        return true
    }

    private fun indexOfLink(gameId: Int, consoleId: Int): Int =
        links.indexOfFirst { it.gameId == gameId && it.consoleId == consoleId }
}