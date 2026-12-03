package ui

import utils.readNextInt
import utils.readNextBoolean

fun chooseStorageFormat(): Boolean {
    while (true) {
        println(
            """
            |------------------------------
            ||      Storage Format        |
            |------------------------------
            ||  1) JSON                   |
            ||  2) XML                    |
            |------------------------------
            """.trimMargin(),
        )
        when (readNextInt("==>> ")) {
            1 -> return true
            2 -> return false
            else -> println("Invalid option")
        }
    }

}

fun confirmContinueWithEmptyData(): Boolean {
    println("Some data could not be loaded.")
    println("If you continue, saving on exit will overwrite the files in the data folder.")
    return readNextBoolean("Continue anyway? (y/n): ")
}