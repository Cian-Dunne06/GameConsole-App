package model

/**
 * A video game in the library, which can be linked to the consoles it is available on.
 *
 * Every rule is checked in `init`, so an invalid game can never exist, including when one is loaded from a file.
 *
 * @property gameId unique id, assigned by `GameService`; zero or more.
 * @property title the game's name; not blank.
 * @property version the number in the title (23 in "FIFA 23"), or `null` for a game with no number.
 * @property rating score from 0 to 100.
 * @property releaseYear year of release, from [MIN_RELEASE_YEAR] up to next year.
 * @property genre the game's genre; not blank.
 * @throws IllegalArgumentException if any value breaks its rule.
 */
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

    /** The title with the version number appended, or just the title when there is no version. */
    val displayTitle: String
        get() = if (version == null) title else "$title $version"

    override fun toString(): String =
        """
        |($gameId) $displayTitle
        |Rating: $rating/100 | Genre: $genre
        |Release Year: $releaseYear
        """.trimMargin()

    /** Limits and rules shared by the model and the menus, so each is defined once. */
    companion object {
        /** Lowest allowed version number. */
        const val MIN_VERSION = 1

        /** Earliest accepted release year: the year of the first video game. */
        const val MIN_RELEASE_YEAR = 1958

        /** Allowed ratings, both ends included. */
        val RATING_RANGE = 0..100

        /** Accepted release years, up to next year so announced games can be stored. */
        fun releaseYearRange(): IntRange = yearRange(MIN_RELEASE_YEAR)

        /** `true` if [version] is `null` (no number) or at least [MIN_VERSION]. */
        fun isValidVersion(version: Int?): Boolean = version == null || version >= MIN_VERSION
    }
}
