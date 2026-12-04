package service

import model.Game
import persistence.Serializer
import persistence.readInto

/**
 * Holds the games in memory and provides add, find, update, delete, search, filters and reports.
 *
 * The service assigns ids, starting at 0, and never reuses one. Rules for the values themselves are enforced by [Game].
 */
class GameService {
    private val games = ArrayList<Game>()
    private var nextId = 0

    /**
     * Creates a game with the next free id and stores it.
     *
     * @return the stored game.
     * @throws IllegalArgumentException if a value breaks a [Game] rule; nothing is stored and no id is used up.
     */
    fun addGame(
        title: String,
        version: Int?,
        rating: Int,
        releaseYear: Int,
        genre: String,
    ): Game {
        val game = Game(nextId, title, version, rating, releaseYear, genre)
        nextId++
        games.add(game)
        return game
    }

    /** All stored games, in the order they were added. */
    fun getGames(): List<Game> = games

    /** The game with this [id], or `null` if there is none. */
    fun findGameById(id: Int): Game? = games.find { it.gameId == id }

    /**
     * Games whose display title contains [text], ignoring case and surrounding spaces.
     * The version is part of the display title, so "fifa 23" finds FIFA 23. A blank search returns an empty list.
     */
    fun searchGames(text: String): List<Game> {
        val query = text.trim()
        if (query.isEmpty()) return emptyList()
        return games.filter { it.displayTitle.contains(query, ignoreCase = true) }
    }

    /** Games whose genre equals [genre], ignoring case and surrounding spaces. */
    fun filterGamesByGenre(genre: String): List<Game> = games.filter { it.genre.equals(genre.trim(), ignoreCase = true) }

    /** Games rated [minRating] or higher; the boundary is included. */
    fun filterGamesByMinRating(minRating: Int): List<Game> = games.filter { it.rating >= minRating }

    /** Games released in exactly [year]. */
    fun filterGamesByYear(year: Int): List<Game> = games.filter { it.releaseYear == year }

    /** The average rating, or `null` when there are no games. */
    fun averageRating(): Double? = if (games.isEmpty()) null else games.map { it.rating }.average()

    /** Every game that shares the highest rating, so a tie lists all of them; empty when there are no games. */
    fun topRatedGames(): List<Game> {
        val highest = games.maxOfOrNull { it.rating } ?: return emptyList()
        return games.filter { it.rating == highest }
    }

    /** Each genre with its number of games, most common first and alphabetical on a tie. Case is ignored. */
    fun gamesPerGenre(): List<Pair<String, Int>> =
        games
            .groupBy { it.genre.lowercase() }
            .map { (_, group) -> group.first().genre to group.size }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase() })

    /**
     * Replaces the values of the game with this [id].
     *
     * @return `true` if the game was updated, `false` if no game has that id.
     * @throws IllegalArgumentException if a new value breaks a [Game] rule; the stored game is left unchanged.
     */
    fun updateGame(
        id: Int,
        title: String,
        version: Int?,
        rating: Int,
        releaseYear: Int,
        genre: String,
    ): Boolean {
        val index = games.indexOfFirst { it.gameId == id }
        if (index == -1) return false
        games[index] = Game(id, title, version, rating, releaseYear, genre)
        return true
    }

    /** Removes the game with this [id]; `true` if one was removed, `false` if no game has that id. */
    fun deleteGame(id: Int): Boolean = games.removeIf { it.gameId == id }

    /** Replaces the stored games with those read from [serializer], then continues ids after the highest one loaded. */
    fun load(serializer: Serializer) {
        serializer.readInto(games, Array<Game>::class.java)
        nextId = (games.maxOfOrNull { it.gameId } ?: -1) + 1
    }

    /** Writes the stored games using [serializer]. */
    fun store(serializer: Serializer) {
        serializer.write(games)
    }
}
