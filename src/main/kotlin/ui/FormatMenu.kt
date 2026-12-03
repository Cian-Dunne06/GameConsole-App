package ui

import utils.readNextInt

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