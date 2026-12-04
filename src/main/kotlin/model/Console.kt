package model

/**
 * A games console in the library, which games can be linked to.
 *
 * Every rule is checked in `init`, so an invalid console can never exist, including when one is loaded from a file.
 *
 * @property consoleId unique id, assigned by `ConsoleService`; zero or more.
 * @property name the console's name; not blank.
 * @property company the manufacturer; not blank.
 * @property releaseYear year of release, from [MIN_RELEASE_YEAR] up to next year.
 * @property cost the console's price; zero or more, never infinite or NaN.
 * @property isSupported `true` if the manufacturer still supports the console with updates or new games.
 * @throws IllegalArgumentException if any value breaks its rule.
 */
data class Console(
    val consoleId: Int,
    val name: String,
    val company: String,
    val releaseYear: Int,
    val cost: Double,
    val isSupported: Boolean,
) {
    init {
        require(consoleId >= 0) { "consoleId must not be negative" }
        require(name.isNotBlank()) { "name must not be blank" }
        require(company.isNotBlank()) { "company must not be blank" }
        require(releaseYear in releaseYearRange()) { "releaseYear must be between $MIN_RELEASE_YEAR and next year" }
        require(isValidAmount(cost)) { "cost must be a finite number, zero or more" }
    }

    override fun toString(): String =
        """
        |($consoleId) $name
        |Company: $company | Released: $releaseYear
        |Cost: ${"%.2f".format(cost)} | Supported: ${if (isSupported) "Yes" else "No"}
        """.trimMargin()

    /** Limits shared by the model and the menus, so each is defined once. */
    companion object {
        /** Earliest accepted release year: the year of the first home games console. */
        const val MIN_RELEASE_YEAR = 1972

        /** Accepted release years, up to next year so announced consoles can be stored. */
        fun releaseYearRange(): IntRange = yearRange(MIN_RELEASE_YEAR)
    }
}
