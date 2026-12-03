package service

import model.GameConsole
import model.Console
import model.Game
import persistence.Serializer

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

    fun getConsolesForGame(gameId: Int): List<Console> =
        links.filter { it.gameId == gameId }
            .mapNotNull { consoleService.findConsoleById(it.consoleId) }

    fun getGamesForConsole(consoleId: Int): List<Game> =
        links.filter { it.consoleId == consoleId }
            .mapNotNull { gameService.findGameById(it.gameId) }

    fun removeLinksForGame(gameId: Int) {
        links.removeAll { it.gameId == gameId }
    }

    fun removeLinksForConsole(consoleId: Int) {
        links.removeAll { it.consoleId == consoleId }
    }

    private fun indexOfLink(gameId: Int, consoleId: Int): Int =
        links.indexOfFirst { it.gameId == gameId && it.consoleId == consoleId }

    fun load(serializer: Serializer) {
        val loaded = serializer.read(Array<GameConsole>::class.java)
        links.clear()
        links.addAll(loaded)
    }

    fun store(serializer: Serializer) {
        serializer.write(links)
    }
}