package model

data class Game(
    val gameId: Int,
    val title: String,
    val version: Int?,
    val rating: Int,
    val releaseYear: Int,
    val genre: String,
) {
    init {
        require(gameId >= 0) { "gameId must not be negative" }
        require(title.isNotBlank()) { "title must not be blank" }
        require(isValidVersion(version)) { "version must be at least $MIN_VERSION when given" }
        require(rating in RATING_RANGE) { "rating must be between ${RATING_RANGE.first} and ${RATING_RANGE.last}" }
        require(genre.isNotBlank()) { "genre must not be blank" }
        require(releaseYear in releaseYearRange()) { "releaseYear must be between $MIN_RELEASE_YEAR and next year" }
    }

    val displayTitle: String
        get() = if (version == null) title else "$title $version"

    override fun toString(): String =
        """
        |($gameId) $displayTitle
        |Rating: $rating/100 | Genre: $genre
        |Release Year: $releaseYear
        """.trimMargin()

    companion object {
        const val MIN_VERSION = 1
        const val MIN_RELEASE_YEAR = 1958
        val RATING_RANGE = 0..100

        fun releaseYearRange(): IntRange = yearRange(MIN_RELEASE_YEAR)

        fun isValidVersion(version: Int?): Boolean = version == null || version >= MIN_VERSION
    }
}
