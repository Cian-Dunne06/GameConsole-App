package ui

import utils.readNextBoolean
import utils.readNextInt

/** Asks whether to store data as JSON or XML; `true` means JSON. */
fun chooseStorageFormat(): Boolean {
    while (true) {
        println(
            """
            |------------------------------
            ||      ${title("Storage Format")}        |
            |------------------------------
            ||  1) JSON                   |
            ||  2) XML                    |
            |------------------------------
            """.trimMargin(),
        )
        when (readNextInt("==>> ")) {
            1 -> return true
            2 -> return false
            else -> println(failure("Invalid option"))
        }
    }
}

/** Tells the user some data could not be loaded and asks whether to continue; saving would overwrite those files. */
fun confirmContinueWithEmptyData(): Boolean {
    println(failure("Some data could not be loaded."))
    println("If you continue, saving on exit will overwrite the files in the data folder.")
    return readNextBoolean("Continue anyway? (y/n): ")
}
