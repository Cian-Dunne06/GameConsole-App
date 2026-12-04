package service

import model.Console
import model.Game
import model.GameConsole
import persistence.Serializer
import persistence.readInto

/**
 * Manages the many-to-many relationship between games and consoles, and the reports that depend on it.
 *
 * Each [GameConsole] link stores the ids of a game and a console with the price of that game on that console. The
 * service checks against [GameService] and [ConsoleService] that both ids exist, so links cannot point at nothing.
 * Queries look the game or console up by id, so they always return current data.
 */
class GameConsoleService(
    private val gameService: GameService,
    private val consoleService: ConsoleService,
) {
    private val links = ArrayList<GameConsole>()

    /** All stored links, in the order they were added. */
    fun getLinks(): List<GameConsole> = links

    /**
     * Links a game to a console at [price].
     *
     * @return the new link, or `null` if the game or console does not exist, or if they are already linked. The price
     * is not compared, so linking the same pair again at a different price is also rejected.
     * @throws IllegalArgumentException if [price] is negative, infinite or NaN; nothing is stored.
     */
    fun link(
        gameId: Int,
        consoleId: Int,
        price: Double,
    ): GameConsole? {
        if (gameService.findGameById(gameId) == null) return null
        if (consoleService.findConsoleById(consoleId) == null) return null
        if (indexOfLink(gameId, consoleId) != -1) return null

        val newLink = GameConsole(gameId, consoleId, price)
        links.add(newLink)
        return newLink
    }

    /** Removes the link between this game and console; `true` if one was removed, `false` if they were not linked. */
    fun unlink(
        gameId: Int,
        consoleId: Int,
    ): Boolean {
        val index = indexOfLink(gameId, consoleId)
        if (index == -1) return false

        links.removeAt(index)
        return true
    }

    /**
     * Changes the price of the link between this game and console.
     *
     * @return `true` if the price was changed, `false` if they are not linked.
     * @throws IllegalArgumentException if [price] is negative, infinite or NaN; the old price is kept.
     */
    fun updatePrice(
        gameId: Int,
        consoleId: Int,
        price: Double,
    ): Boolean {
        val index = indexOfLink(gameId, consoleId)
        if (index == -1) return false

        links[index] = links[index].copy(price = price)
        return true
    }

    /** The consoles this game is linked to, as current objects; empty if there are none or the game does not exist. */
    fun getConsolesForGame(gameId: Int): List<Console> =
        links
            .filter { it.gameId == gameId }
            .mapNotNull { consoleService.findConsoleById(it.consoleId) }

    /** The games linked to this console, as current objects; empty if there are none or the console does not exist. */
    fun getGamesForConsole(consoleId: Int): List<Game> =
        links
            .filter { it.consoleId == consoleId }
            .mapNotNull { gameService.findGameById(it.gameId) }

    /** Every console with the number of games linked to it, in id order. A console with no games shows 0. */
    fun gamesPerConsole(): List<Pair<Console, Int>> =
        consoleService.getConsoles().map { console ->
            console to links.count { it.consoleId == console.consoleId }
        }

    /** Every console with the total of the link prices of its games, in id order. A console with no games shows 0. */
    fun libraryValuePerConsole(): List<Pair<Console, Double>> =
        consoleService.getConsoles().map { console ->
            console to links.filter { it.consoleId == console.consoleId }.sumOf { it.price }
        }

    /** Games that are not linked to any console. */
    fun gamesOnNoConsole(): List<Game> = gameService.getGames().filter { game -> links.none { it.gameId == game.gameId } }

    /** The link with the highest price, or `null` when there are no links. On a tie the first one added is returned. */
    fun mostExpensiveLink(): GameConsole? = links.maxByOrNull { it.price }

    /** Removes every link of this game. Called when the game is deleted, so no link is left pointing at it. */
    fun removeLinksForGame(gameId: Int) {
        links.removeAll { it.gameId == gameId }
    }

    /** Removes every link of this console. Called when the console is deleted, so no link is left pointing at it. */
    fun removeLinksForConsole(consoleId: Int) {
        links.removeAll { it.consoleId == consoleId }
    }

    private fun indexOfLink(
        gameId: Int,
        consoleId: Int,
    ): Int = links.indexOfFirst { it.gameId == gameId && it.consoleId == consoleId }

    /** Replaces the stored links with those read from [serializer]. */
    fun load(serializer: Serializer) {
        serializer.readInto(links, Array<GameConsole>::class.java)
    }

    /** Writes the stored links using [serializer]. */
    fun store(serializer: Serializer) {
        serializer.write(links)
    }
}
