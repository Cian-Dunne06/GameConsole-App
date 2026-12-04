package model

/**
 * Links one game to one console, with the price of that game on that console.
 *
 * It stores ids, not the objects, so a lookup always returns the current game and console. The pair of ids identifies
 * a link, and the price is the only part that is ever changed.
 *
 * @property gameId id of the linked game; zero or more.
 * @property consoleId id of the linked console; zero or more.
 * @property price what the game costs on this console; zero or more, never infinite or NaN.
 * @throws IllegalArgumentException if any value breaks its rule.
 */

data class GameConsole(
    val gameId: Int,
    val consoleId: Int,
    val price: Double,
) {
    init {
        require(gameId >= 0) { "Game ID cannot be negative" }
        require(consoleId >= 0) { "Console ID cannot be negative" }
        require(isValidAmount(price)) { "Price must be a number of 0 or more" }
    }
}
