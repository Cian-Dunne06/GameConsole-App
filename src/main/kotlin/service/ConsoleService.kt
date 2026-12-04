package service

import model.Console
import persistence.Serializer
import persistence.readInto

class ConsoleService {
    private val consoles = ArrayList<Console>()
    private var nextId = 0

    fun addConsole(
        name: String,
        company: String,
        releaseYear: Int,
        cost: Double,
        isSupported: Boolean,
    ): Console {
        val console = Console(nextId, name, company, releaseYear, cost, isSupported)
        nextId++
        consoles.add(console)
        return console
    }

    fun getConsoles(): List<Console> = consoles

    fun findConsoleById(id: Int): Console? = consoles.find { it.consoleId == id }

    fun searchConsoles(text: String): List<Console> {
        val query = text.trim()
        if (query.isEmpty()) return emptyList()
        return consoles.filter { it.company.contains(query, ignoreCase = true) }
    }

    fun filterConsolesBySupported(isSupported: Boolean): List<Console> = consoles.filter { it.isSupported == isSupported }

    fun filterConsolesByCost(
        minCost: Double,
        maxCost: Double,
    ): List<Console> {
        require(minCost <= maxCost) { "Minimum cost must not be more than maximum cost" }
        return consoles.filter { it.cost in minCost..maxCost }
    }

    fun averageCost(): Double? = if (consoles.isEmpty()) null else consoles.map { it.cost }.average()

    fun consolesPerCompany(): List<Pair<String, Int>> =
        consoles
            .groupBy { it.company.lowercase() }
            .map { (_, group) -> group.first().company to group.size }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase() })

    fun updateConsole(
        id: Int,
        name: String,
        company: String,
        releaseYear: Int,
        cost: Double,
        isSupported: Boolean,
    ): Boolean {
        val index = consoles.indexOfFirst { it.consoleId == id }
        if (index == -1) return false
        consoles[index] = Console(id, name, company, releaseYear, cost, isSupported)
        return true
    }

    fun deleteConsole(id: Int): Boolean = consoles.removeIf { it.consoleId == id }

    fun load(serializer: Serializer) {
        serializer.readInto(consoles, Array<Console>::class.java)
        nextId = (consoles.maxOfOrNull { it.consoleId } ?: -1) + 1
    }

    fun store(serializer: Serializer) {
        serializer.write(consoles)
    }
}
