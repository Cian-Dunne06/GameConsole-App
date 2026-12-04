package ui

private const val RESET = "\u001B[0m"

/** `false` when the NO_COLOR environment variable is set, so plain text can always be shown. */
internal var colourEnabled: Boolean = System.getenv("NO_COLOR").isNullOrEmpty()

private fun paint(
    code: String,
    text: String,
): String = if (colourEnabled) "\u001B[${code}m$text$RESET" else text

/** Bold cyan, for menu titles. */
fun title(text: String): String = paint("1;96", text)

/** Green, for messages saying something worked. */
fun success(text: String): String = paint("92", text)

/** Red, for errors and "not found" messages. */
fun failure(text: String): String = paint("91", text)

/** Bold yellow, for report headings. */
fun heading(text: String): String = paint("1;93", text)
