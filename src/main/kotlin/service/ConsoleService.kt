package service

import model.Console
import persistence.Serializer
import persistence.readInto

/**
 * Holds the consoles in memory and provides add, find, update, delete, search, filters and reports.
 *
 * The service assigns ids, starting at 0, and never reuses one. Rules for the values themselves are enforced by
 * [Console].
 */
class ConsoleService {
    private val consoles = ArrayList<Console>()
    private var nextId = 0

    /**
     * Creates a console with the next free id and stores it.
     *
     * @return the stored console.
     * @throws IllegalArgumentException if a value breaks a [Console] rule; nothing is stored and no id is used up.
     */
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

    /** All stored consoles, in the order they were added. */
    fun getConsoles(): List<Console> = consoles

    /** The console with this [id], or `null` if there is none. */
    fun findConsoleById(id: Int): Console? = consoles.find { it.consoleId == id }

    /**
     * Consoles whose company contains [text], ignoring case and surrounding spaces. The name is not searched.
     * A blank search returns an empty list.
     */
    fun searchConsoles(text: String): List<Console> {
        val query = text.trim()
        if (query.isEmpty()) return emptyList()
        return consoles.filter { it.company.contains(query, ignoreCase = true) }
    }

    /** Consoles whose supported status equals [isSupported]. */
    fun filterConsolesBySupported(isSupported: Boolean): List<Console> = consoles.filter { it.isSupported == isSupported }

    /**
     * Consoles costing from [minCost] to [maxCost], both included.
     *
     * @throws IllegalArgumentException if [minCost] is more than [maxCost], or either is NaN.
     */
    fun filterConsolesByCost(
        minCost: Double,
        maxCost: Double,
    ): List<Console> {
        require(minCost <= maxCost) { "Minimum cost must not be more than maximum cost" }
        return consoles.filter { it.cost in minCost..maxCost }
    }

    /** The average cost, or `null` when there are no consoles. */
    fun averageCost(): Double? = if (consoles.isEmpty()) null else consoles.map { it.cost }.average()

    /** Each company with its number of consoles, most common first and alphabetical on a tie. Case is ignored. */
    fun consolesPerCompany(): List<Pair<String, Int>> =
        consoles
            .groupBy { it.company.lowercase() }
            .map { (_, group) -> group.first().company to group.size }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase() })

    /**
     * Replaces the values of the console with this [id].
     *
     * @return `true` if the console was updated, `false` if no console has that id.
     * @throws IllegalArgumentException if a new value breaks a [Console] rule; the stored console is left unchanged.
     */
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

    /** Removes the console with this [id]; `true` if one was removed, `false` if no console has that id. */
    fun deleteConsole(id: Int): Boolean = consoles.removeIf { it.consoleId == id }

    /** Replaces the stored consoles with those read from [serializer], then continues ids after the highest one loaded. */
    fun load(serializer: Serializer) {
        serializer.readInto(consoles, Array<Console>::class.java)
        nextId = (consoles.maxOfOrNull { it.consoleId } ?: -1) + 1
    }

    /** Writes the stored consoles using [serializer]. */
    fun store(serializer: Serializer) {
        serializer.write(consoles)
    }
}
