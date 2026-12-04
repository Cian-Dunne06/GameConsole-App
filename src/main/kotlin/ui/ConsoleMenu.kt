package ui

import model.Console
import service.ConsoleService
import service.GameConsoleService
import utils.readIntInRange
import utils.readNextBoolean
import utils.readNextDouble
import utils.readNextInt
import utils.readNextLine
import utils.readNextYesNo
import utils.readNonBlankLine
import utils.readValidAmount

/** Menu for adding, listing, updating, deleting, searching and filtering consoles. */
class ConsoleMenu(
    private val consoleService: ConsoleService,
    private val gameConsoleService: GameConsoleService,
) {
    fun start() {
        var option: Int
        do {
            option = showMenu()
            when (option) {
                1 -> addConsole()
                2 -> listConsoles()
                3 -> updateConsole()
                4 -> deleteConsole()
                5 -> searchConsoles()
                6 -> filterConsoles()
                0 -> println("Returning to main menu")
                else -> println(failure("Invalid option"))
            }
        } while (option != 0)
    }

    private fun showMenu(): Int {
        println(
            """
            |------------------------------
            ||       ${title("Console Library")}      |
            |------------------------------
            ||  1) Add a console          |
            ||  2) List consoles          |
            ||  3) Update a console       |
            ||  4) Delete a console       |
            ||  5) Search consoles        |
            ||  6) Filter consoles        |
            |------------------------------
            ||  0) Back                   |
            |------------------------------
            """.trimMargin(),
        )
        return readNextInt("==>> ")
    }

    private fun readConsoleDetails(): ConsoleDetails {
        val years = Console.releaseYearRange()

        return ConsoleDetails(
            name = readNonBlankLine("Name: "),
            company = readNonBlankLine("Company: "),
            releaseYear = readIntInRange("Release year (${years.first}-${years.last}): ", years),
            cost = readValidAmount("Cost: "),
            isSupported = readNextYesNo("Still supported? (y/n): "),
        )
    }

    private fun addConsole() {
        val details = readConsoleDetails()

        try {
            val console =
                consoleService.addConsole(
                    details.name,
                    details.company,
                    details.releaseYear,
                    details.cost,
                    details.isSupported,
                )
            println(success("Console added:") + "\n$console")
        } catch (e: IllegalArgumentException) {
            println(failure("Console not added: ${e.message}"))
        }
    }

    private fun listConsoles() {
        val consoles = consoleService.getConsoles()
        if (consoles.isEmpty()) {
            println("No consoles stored")
        } else {
            consoles.forEach { println(it) }
            println("There are ${consoles.size} consoles")
        }
    }

    private fun searchConsoles() {
        if (consoleService.getConsoles().isEmpty()) {
            println("No consoles stored")
            return
        }

        val text = readNextLine("Search by company: ").trim()
        if (text.isEmpty()) {
            println(failure("Nothing entered"))
            return
        }

        val results = consoleService.searchConsoles(text)
        if (results.isEmpty()) {
            println("No consoles from a company matching '$text'")
        } else {
            results.forEach { println(it) }
            println("${results.size} console(s) found")
        }
    }

    private fun filterConsoles() {
        if (consoleService.getConsoles().isEmpty()) {
            println("No consoles stored")
            return
        }

        println("Filter by: 1) Supported status  2) Cost range  0) Cancel")
        try {
            val results =
                when (readNextInt("==>> ")) {
                    1 -> {
                        consoleService.filterConsolesBySupported(readNextYesNo("Supported consoles? (y/n): "))
                    }

                    2 -> {
                        consoleService.filterConsolesByCost(
                            readNextDouble("Minimum cost: "),
                            readNextDouble("Maximum cost: "),
                        )
                    }

                    0 -> {
                        return
                    }

                    else -> {
                        println(failure("Invalid option"))
                        return
                    }
                }

            if (results.isEmpty()) {
                println("No consoles match that filter")
            } else {
                results.forEach { println(it) }
                println("${results.size} console(s) found")
            }
        } catch (e: IllegalArgumentException) {
            println(failure("Filter not applied: ${e.message}"))
        }
    }

    private fun updateConsole() {
        if (consoleService.getConsoles().isEmpty()) {
            println("No consoles stored")
            return
        }

        listConsoles()
        val id = readNextInt("ID of the console to update: ")
        val existing = consoleService.findConsoleById(id)
        if (existing == null) {
            println(failure("No console with ID $id"))
            return
        }

        println("Updating:\n$existing")
        val details = readConsoleDetails()

        try {
            val updated =
                consoleService.updateConsole(
                    id,
                    details.name,
                    details.company,
                    details.releaseYear,
                    details.cost,
                    details.isSupported,
                )
            println(if (updated) success("Console updated") else failure("Console not found"))
        } catch (e: IllegalArgumentException) {
            println(failure("Console not updated: ${e.message}"))
        }
    }

    private fun deleteConsole() {
        if (consoleService.getConsoles().isEmpty()) {
            println("No consoles stored")
            return
        }

        listConsoles()
        val id = readNextInt("ID of the console to delete: ")
        val console = consoleService.findConsoleById(id)
        if (console == null) {
            println(failure("No console with ID $id"))
            return
        }

        if (readNextBoolean("Delete '${console.name}'? (y/n): ")) {
            if (consoleService.deleteConsole(id)) {
                gameConsoleService.removeLinksForConsole(id)
                println(success("Console deleted"))
            } else {
                println(failure("Console not found"))
            }
        } else {
            println("Delete cancelled")
        }
    }
}

private data class ConsoleDetails(
    val name: String,
    val company: String,
    val releaseYear: Int,
    val cost: Double,
    val isSupported: Boolean,
)
