package utils

import model.Game
import model.isValidAmount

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

fun readIntInRange(
    prompt: String,
    range: IntRange,
): Int =
    readUntilValid(
        { readNextInt(prompt) },
        { it in range },
        "Please enter a number from ${range.first} to ${range.last}.",
    )

fun readNonBlankLine(prompt: String): String =
    readUntilValid(
        { readNextLine(prompt).trim() },
        { it.isNotBlank() },
        "This cannot be blank.",
    )

fun readValidAmount(prompt: String): Double =
    readUntilValid(
        { readNextDouble(prompt) },
        ::isValidAmount,
        "Please enter a number, zero or more.",
    )

fun readOptionalVersion(prompt: String): Int? =
    readUntilValid(
        { readNextOptionalInt(prompt) },
        { Game.isValidVersion(it) },
        "Version must be blank or at least ${Game.MIN_VERSION}.",
    )
