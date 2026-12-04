package model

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
