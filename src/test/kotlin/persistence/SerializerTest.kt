package persistence

import model.Console
import model.Game
import model.GameConsole
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SerializerTest {
    @TempDir
    lateinit var dir: File

    private val games =
        listOf(
            Game(0, "Zelda", null, 90, 2017, "Adventure"),
            Game(1, "FIFA", 23, 75, 2022, "Sports"),
        )
    private val consoles =
        listOf(
            Console(0, "Switch", "Nintendo", 2017, 299.99, true),
            Console(1, "Wii", "Nintendo", 2006, 249.5, false),
        )
    private val links = listOf(GameConsole(0, 0, 59.99), GameConsole(1, 1, 0.0))

    private fun json() = JSONSerializer(File(dir, "data.json"))

    private fun xml() = XMLSerializer(File(dir, "data.xml"))

    private fun <T> roundTrip(
        serializer: Serializer,
        items: List<T>,
        type: Class<Array<T>>,
    ): List<T> {
        serializer.write(ArrayList(items))
        return serializer.read(type).toList()
    }

    @Test
    fun `JSON round-trips games`() {
        assertEquals(games, roundTrip(json(), games, Array<Game>::class.java))
    }

    @Test
    fun `JSON round-trips consoles`() {
        assertEquals(consoles, roundTrip(json(), consoles, Array<Console>::class.java))
    }

    @Test
    fun `JSON round-trips links`() {
        assertEquals(links, roundTrip(json(), links, Array<GameConsole>::class.java))
    }

    @Test
    fun `JSON round-trips an empty list`() {
        assertTrue(roundTrip(json(), emptyList(), Array<Game>::class.java).isEmpty())
    }

    @Test
    fun `XML round-trips games`() {
        assertEquals(games, roundTrip(xml(), games, Array<Game>::class.java))
    }

    @Test
    fun `XML round-trips consoles`() {
        assertEquals(consoles, roundTrip(xml(), consoles, Array<Console>::class.java))
    }

    @Test
    fun `XML round-trips links`() {
        assertEquals(links, roundTrip(xml(), links, Array<GameConsole>::class.java))
    }

    @Test
    fun `XML round-trips an empty list`() {
        assertTrue(roundTrip(xml(), emptyList(), Array<Game>::class.java).isEmpty())
    }
}
