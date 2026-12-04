package utils

import model.Game
import model.isValidAmount

/**
 * Reads values with [read] until [isValid] accepts one, printing [errorMessage] after each rejected value.
 *
 * The reader is a parameter so tests can supply fake input instead of the keyboard.
 */
internal fun <T> readUntilValid(
    read: () -> T,
    isValid: (T) -> Boolean,
    errorMessage: String,
): T {
    while (true) {
        val value = read()
        if (isValid(value)) return value
        println(errorMessage)
    }
}

/** Asks until the user enters a whole number inside [range]. */
fun readIntInRange(
    prompt: String,
    range: IntRange,
): Int =
    readUntilValid(
        { readNextInt(prompt) },
        { it in range },
        "Please enter a number from ${range.first} to ${range.last}.",
    )

/** Asks until the user enters text that is not blank, and returns it trimmed. */
fun readNonBlankLine(prompt: String): String =
    readUntilValid(
        { readNextLine(prompt).trim() },
        { it.isNotBlank() },
        "This cannot be blank.",
    )

/** Asks until the user enters a number that passes [isValidAmount]: zero or more, not infinite or NaN. */
fun readValidAmount(prompt: String): Double =
    readUntilValid(
        { readNextDouble(prompt) },
        ::isValidAmount,
        "Please enter a number, zero or more.",
    )

/** Asks until the user enters a valid version number, or leaves it blank for none. */
fun readOptionalVersion(prompt: String): Int? =
    readUntilValid(
        { readNextOptionalInt(prompt) },
        { Game.isValidVersion(it) },
        "Version must be blank or at least ${Game.MIN_VERSION}.",
    )
