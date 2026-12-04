package ui

private const val RESET = "\u001B[0m"
private const val MENU_WIDTH = 30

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

/** Blue, for the borders of the menu boxes. */
fun border(text: String): String = paint("94", text)

/**
 * Builds a menu box: a centred [menuTitle], the [options], and a [lastOption] such as Back or Exit.
 *
 * Every row is padded to the same width before it is coloured, so the right-hand borders always line up.
 */
fun menuBox(
    menuTitle: String,
    options: List<String>,
    lastOption: String,
): String {
    val inner = MENU_WIDTH - 2
    val line = border("-".repeat(MENU_WIDTH))

    fun row(
        text: String,
        style: (String) -> String = { it },
    ) = border("|") + style(text.padEnd(inner)) + border("|")

    val centred = menuTitle.padStart((inner + menuTitle.length) / 2)
    return (
        listOf(line, row(centred, ::title), line) +
            options.map { row("  $it") } +
            listOf(line, row("  $lastOption"), line)
    ).joinToString("\n")
}
