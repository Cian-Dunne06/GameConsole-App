package model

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

    companion object {
        const val MIN_RELEASE_YEAR = 1972

        fun releaseYearRange(): IntRange = yearRange(MIN_RELEASE_YEAR)
    }
}
