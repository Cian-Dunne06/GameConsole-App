package utils

/** Asks until the user enters a whole number, then returns it. Anything else prints a message and asks again. */
fun readNextInt(prompt: String = ""): Int {
    while (true) {
        print(prompt)

        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid integer.")
    }
}

/**
 * Asks until the user enters a decimal number, then returns it.
 *
 * Kotlin also accepts "NaN" and "Infinity" as doubles, so callers that need a real number check the result, as
 * `readValidAmount` does.
 */
fun readNextDouble(prompt: String = ""): Double {
    while (true) {
        print(prompt)

        val value = readln().trim().toDoubleOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid double.")
    }
}

/** Reads a line of text exactly as typed; callers trim it if they need to. */
fun readNextLine(prompt: String = ""): String {
    print(prompt)
    return readln()
}

/**
 * Reads a yes or no answer where only "y", "yes" or "true" (any case) mean yes, and everything else means no.
 *
 * This is deliberately lenient: a typo counts as no, so a mistyped delete confirmation cancels the delete. Values that
 * are stored use [readNextYesNo], which asks again instead.
 */
fun readNextBoolean(prompt: String = ""): Boolean {
    print(prompt)
    return when (readlnOrNull()?.lowercase()) {
        "y", "yes", "true" -> true
        else -> false
    }
}

/**
 * Turns [text] into a number, or `null` if it is blank.
 *
 * @throws NumberFormatException if [text] is not blank and not a whole number.
 */
fun parseOptionalInt(text: String): Int? {
    val trimmed = text.trim()
    return if (trimmed.isEmpty()) null else trimmed.toInt()
}

/** Asks until the user enters a whole number or leaves it blank, which gives `null`. */
fun readNextOptionalInt(prompt: String = ""): Int? {
    while (true) {
        print(prompt)
        try {
            return parseOptionalInt(readln())
        } catch (e: NumberFormatException) {
            println("Please enter a valid integer, or leave it blank.")
        }
    }
}

/** Turns [text] into `true` for y, yes or true, `false` for n, no or false (any case), and `null` for anything else. */
fun parseYesNo(text: String): Boolean? =
    when (text.trim().lowercase()) {
        "y", "yes", "true" -> true
        "n", "no", "false" -> false
        else -> null
    }

/**
 * Asks until the user answers yes or no, then returns the answer.
 *
 * This is the strict counterpart of [readNextBoolean], used for values that are stored, which must not be guessed.
 */
fun readNextYesNo(prompt: String = ""): Boolean {
    while (true) {
        print(prompt)
        val answer = parseYesNo(readln())
        if (answer != null) {
            return answer
        }
        println("Please answer y or n.")
    }
}
