package service

import model.Game
import persistence.Serializer
import persistence.readInto

class GameService {
    private val games = ArrayList<Game>()
    private var nextId = 0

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

    fun getGames(): List<Game> = games

    fun findGameById(id: Int): Game? = games.find { it.gameId == id }

    fun searchGames(text: String): List<Game> {
        val query = text.trim()
        if (query.isEmpty()) return emptyList()
        return games.filter { it.displayTitle.contains(query, ignoreCase = true) }
    }

    fun filterGamesByGenre(genre: String): List<Game> = games.filter { it.genre.equals(genre.trim(), ignoreCase = true) }

    fun filterGamesByMinRating(minRating: Int): List<Game> = games.filter { it.rating >= minRating }

    fun filterGamesByYear(year: Int): List<Game> = games.filter { it.releaseYear == year }

    fun averageRating(): Double? = if (games.isEmpty()) null else games.map { it.rating }.average()

    fun topRatedGames(): List<Game> {
        val highest = games.maxOfOrNull { it.rating } ?: return emptyList()
        return games.filter { it.rating == highest }
    }

    fun gamesPerGenre(): List<Pair<String, Int>> =
        games
            .groupBy { it.genre.lowercase() }
            .map { (_, group) -> group.first().genre to group.size }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase() })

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

    fun deleteGame(id: Int): Boolean = games.removeIf { it.gameId == id }

    fun load(serializer: Serializer) {
        serializer.readInto(games, Array<Game>::class.java)
        nextId = (games.maxOfOrNull { it.gameId } ?: -1) + 1
    }

    fun store(serializer: Serializer) {
        serializer.write(games)
    }
}
