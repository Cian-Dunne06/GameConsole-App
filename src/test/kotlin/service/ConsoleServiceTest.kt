package service

import model.Console
import org.junit.jupiter.api.Nested
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.io.TempDir
import persistence.JSONSerializer
import java.io.File

class ConsoleServiceTest {

    private val service = ConsoleService()

    private fun addConsole(
        name: String = "PlayStation 5",
        company: String = "Sony",
        releaseYear: Int = 2020,
        cost: Double = 499.99,
        isSupported: Boolean = true
    ) = service.addConsole(name, company, releaseYear, cost, isSupported)

    @Nested
    inner class GetConsoles {

        @Test
        fun `a new service has no consoles`() {
            assertTrue(service.getConsoles().isEmpty())
        }
    }

    @Nested
    inner class AddConsole {

        @Test
        fun `addConsole stores the console and returns it`() {
            val console = addConsole()
            assertEquals("PlayStation 5", console.name)
            assertEquals("Sony", console.company)
            assertEquals(listOf(console), service.getConsoles())
        }

        @Test
        fun `ids are assigned in sequence starting at 0`() {
            assertEquals(0, addConsole().consoleId)
            assertEquals(1, addConsole(name = "Xbox Series X").consoleId)
            assertEquals(2, addConsole(name = "Switch").consoleId)
        }

        @Test
        fun `adding an invalid console is rejected and nothing is stored`() {
            assertFailsWith<IllegalArgumentException> { addConsole(name = "") }
            assertTrue(service.getConsoles().isEmpty())
        }

        @Test
        fun `a rejected add does not use up an id`() {
            assertFailsWith<IllegalArgumentException> { addConsole(cost = -1.0) }
            assertEquals(0, addConsole().consoleId)
        }
    }

    @Nested
    inner class FindConsoleById {

        @Test
        fun `findConsoleById returns the console with that id`() {
            val ps5 = addConsole()
            val xbox = addConsole(name = "Xbox Series X")
            assertEquals(ps5, service.findConsoleById(ps5.consoleId))
            assertEquals(xbox, service.findConsoleById(xbox.consoleId))
        }

        @Test
        fun `findConsoleById returns null when no console has that id`() {
            addConsole()
            assertNull(service.findConsoleById(99))
        }

        @Test
        fun `findConsoleById returns null on an empty service`() {
            assertNull(service.findConsoleById(0))
        }
    }

    @Nested
    inner class UpdateConsole {

        @Test
        fun `updateConsole replaces the values and returns true`() {
            val original = addConsole()
            val result = service.updateConsole(original.consoleId, "Switch", "Nintendo", 2017, 299.99, false)
            assertTrue(result)
            assertEquals(
                Console(original.consoleId, "Switch", "Nintendo", 2017, 299.99, false),
                service.findConsoleById(original.consoleId)
            )
        }

        @Test
        fun `updateConsole changes only the console with that id`() {
            val ps5 = addConsole()
            val xbox = addConsole(name = "Xbox Series X")
            service.updateConsole(ps5.consoleId, "Switch", "Nintendo", 2017, 299.99, false)
            assertEquals(xbox, service.findConsoleById(xbox.consoleId))
            assertEquals(2, service.getConsoles().size)
        }

        @Test
        fun `updateConsole returns false and changes nothing when the id does not exist`() {
            val ps5 = addConsole()
            assertFalse(service.updateConsole(99, "Switch", "Nintendo", 2017, 299.99, false))
            assertEquals(listOf(ps5), service.getConsoles())
        }

        @Test
        fun `updateConsole with invalid data is rejected and the stored console is unchanged`() {
            val ps5 = addConsole()
            assertFailsWith<IllegalArgumentException> {
                service.updateConsole(ps5.consoleId, "", "Nintendo", 2017, 299.99, false)
            }
            assertEquals(ps5, service.findConsoleById(ps5.consoleId))
        }
    }

    @Nested
    inner class DeleteConsole {

        @Test
        fun `deleteConsole removes the console and returns true`() {
            val ps5 = addConsole()
            assertTrue(service.deleteConsole(ps5.consoleId))
            assertNull(service.findConsoleById(ps5.consoleId))
            assertTrue(service.getConsoles().isEmpty())
        }

        @Test
        fun `deleteConsole removes only the console with that id`() {
            val ps5 = addConsole()
            val xbox = addConsole(name = "Xbox Series X")
            service.deleteConsole(ps5.consoleId)
            assertEquals(listOf(xbox), service.getConsoles())
        }

        @Test
        fun `deleteConsole returns false and changes nothing when the id does not exist`() {
            val ps5 = addConsole()
            assertFalse(service.deleteConsole(99))
            assertEquals(listOf(ps5), service.getConsoles())
        }

        @Test
        fun `deleteConsole returns false on an empty service`() {
            assertFalse(service.deleteConsole(0))
        }

        @Test
        fun `ids are not reused after a delete`() {
            val ps5 = addConsole()
            addConsole(name = "Xbox Series X")
            service.deleteConsole(ps5.consoleId)
            assertEquals(2, addConsole(name = "Switch").consoleId)
            assertEquals(3, addConsole(name = "Steam Deck").consoleId)
        }
    }

    @Nested
    inner class SearchConsoles {

        private fun addSampleConsoles() {
            addConsole(name = "Switch", company = "Nintendo")
            addConsole(name = "Wii", company = "Nintendo")
            addConsole(name = "PlayStation 5", company = "Sony")
        }

        @Test
        fun `search finds consoles whose company contains the text`() {
            addSampleConsoles()

            assertEquals(listOf("PlayStation 5"), service.searchConsoles("son").map { it.name })
        }

        @Test
        fun `search ignores case`() {
            addSampleConsoles()

            assertEquals(listOf("PlayStation 5"), service.searchConsoles("SONY").map { it.name })
        }

        @Test
        fun `search returns every match`() {
            addSampleConsoles()

            assertEquals(listOf("Switch", "Wii"), service.searchConsoles("nintendo").map { it.name })
        }

        @Test
        fun `search matches the company and not the name`() {
            addSampleConsoles()

            assertTrue(service.searchConsoles("switch").isEmpty())
        }

        @Test
        fun `search ignores spaces around the text`() {
            addSampleConsoles()

            assertEquals(listOf("PlayStation 5"), service.searchConsoles("  sony ").map { it.name })
        }

        @Test
        fun `search with no match returns an empty list`() {
            addSampleConsoles()

            assertTrue(service.searchConsoles("Microsoft").isEmpty())
        }

        @Test
        fun `blank search returns an empty list`() {
            addSampleConsoles()

            assertTrue(service.searchConsoles("").isEmpty())
            assertTrue(service.searchConsoles("   ").isEmpty())
        }

        @Test
        fun `search on an empty service returns an empty list`() {
            assertTrue(service.searchConsoles("sony").isEmpty())
        }
    }

    @Nested
    inner class FilterConsoles {

        private fun addSampleConsoles() {
            addConsole(name = "Wii", cost = 100.0, isSupported = false)
            addConsole(name = "Switch", cost = 300.0, isSupported = true)
            addConsole(name = "PlayStation 5", cost = 500.0, isSupported = true)
        }

        @Test
        fun `supported filter finds supported consoles`() {
            addSampleConsoles()

            assertEquals(listOf("Switch", "PlayStation 5"), service.filterConsolesBySupported(true).map { it.name })
        }

        @Test
        fun `supported filter finds unsupported consoles`() {
            addSampleConsoles()

            assertEquals(listOf("Wii"), service.filterConsolesBySupported(false).map { it.name })
        }

        @Test
        fun `supported filter with no match returns an empty list`() {
            addConsole(isSupported = true)

            assertTrue(service.filterConsolesBySupported(false).isEmpty())
        }

        @Test
        fun `cost filter includes both boundaries`() {
            addSampleConsoles()

            assertEquals(listOf("Switch"), service.filterConsolesByCost(300.0, 300.0).map { it.name })
            assertEquals(listOf("Wii", "Switch"), service.filterConsolesByCost(100.0, 300.0).map { it.name })
        }

        @Test
        fun `cost filter excludes consoles outside the range`() {
            addSampleConsoles()

            assertEquals(listOf("Switch"), service.filterConsolesByCost(101.0, 499.0).map { it.name })
        }

        @Test
        fun `cost filter with no match returns an empty list`() {
            addSampleConsoles()

            assertTrue(service.filterConsolesByCost(600.0, 700.0).isEmpty())
        }

        @Test
        fun `cost filter rejects a minimum above the maximum`() {
            addSampleConsoles()

            assertFailsWith<IllegalArgumentException> { service.filterConsolesByCost(500.0, 100.0) }
        }

        @Test
        fun `cost filter rejects NaN`() {
            assertFailsWith<IllegalArgumentException> { service.filterConsolesByCost(Double.NaN, 100.0) }
        }

        @Test
        fun `filters on an empty service return empty lists`() {
            assertTrue(service.filterConsolesBySupported(true).isEmpty())
            assertTrue(service.filterConsolesByCost(0.0, 1000.0).isEmpty())
        }
    }

    @Nested
    inner class AverageCost {

        @Test
        fun `average cost of several consoles`() {
            addConsole(name = "Wii", cost = 100.0)
            addConsole(name = "Switch", cost = 300.0)

            assertEquals(200.0, service.averageCost())
        }

        @Test
        fun `average cost of one console is its cost`() {
            addConsole(cost = 499.99)

            assertEquals(499.99, service.averageCost())
        }

        @Test
        fun `average cost is null when there are no consoles`() {
            assertNull(service.averageCost())
        }
    }

    @Nested
    inner class ConsolesPerCompany {

        @Test
        fun `companies are counted and the most common comes first`() {
            addConsole(name = "Xbox", company = "Microsoft")
            addConsole(name = "PlayStation 5", company = "Sony")
            addConsole(name = "Switch", company = "Nintendo")
            addConsole(name = "Wii", company = "Nintendo")

            assertEquals(
                listOf("Nintendo" to 2, "Microsoft" to 1, "Sony" to 1),
                service.consolesPerCompany(),
            )
        }

        @Test
        fun `companies that differ only by case are counted together`() {
            addConsole(name = "Switch", company = "Nintendo")
            addConsole(name = "Wii", company = "nintendo")

            assertEquals(listOf("Nintendo" to 2), service.consolesPerCompany())
        }

        @Test
        fun `one console gives one company with a count of one`() {
            addConsole(company = "Sony")

            assertEquals(listOf("Sony" to 1), service.consolesPerCompany())
        }

        @Test
        fun `no consoles gives an empty list`() {
            assertTrue(service.consolesPerCompany().isEmpty())
        }
    }

    @Nested
    inner class Persistence {

        @TempDir
        lateinit var dir: File

        private fun file() = File(dir, "consoles.json")

        private fun serializer() = JSONSerializer(file())

        @Test
        fun `stored consoles load into a new service`() {
            addConsole()
            addConsole(name = "Wii", company = "Nintendo", releaseYear = 2006, cost = 249.5, isSupported = false)
            service.store(serializer())

            val reloaded = ConsoleService()
            reloaded.load(serializer())

            assertEquals(service.getConsoles(), reloaded.getConsoles())
        }

        @Test
        fun `new ids continue after the highest loaded id`() {
            repeat(3) { addConsole(name = "Console $it") }
            service.deleteConsole(1)
            service.store(serializer())

            val reloaded = ConsoleService()
            reloaded.load(serializer())

            assertEquals(3, reloaded.addConsole("New", "Company", 2000, 100.0, true).consoleId)
        }

        @Test
        fun `load replaces existing consoles`() {
            addConsole()
            service.store(serializer())

            val other = ConsoleService()
            other.addConsole("Wii", "Nintendo", 2006, 249.5, false)
            other.load(serializer())

            assertEquals(listOf("PlayStation 5"), other.getConsoles().map { it.name })
        }

        @Test
        fun `loading an empty list starts ids at zero`() {
            service.store(serializer())

            val reloaded = ConsoleService()
            reloaded.load(serializer())

            assertTrue(reloaded.getConsoles().isEmpty())
            assertEquals(0, reloaded.addConsole("Switch", "Nintendo", 2017, 299.99, true).consoleId)
        }

        @Test
        fun `invalid data is rejected and existing consoles are kept`() {
            addConsole()
            service.store(serializer())
            file().writeText(file().readText().replace("499.99", "-5.0"))

            val other = ConsoleService()
            other.addConsole("Wii", "Nintendo", 2006, 249.5, false)

            assertFailsWith<Exception> { other.load(serializer()) }
            assertEquals(listOf("Wii"), other.getConsoles().map { it.name })
        }
    }
}