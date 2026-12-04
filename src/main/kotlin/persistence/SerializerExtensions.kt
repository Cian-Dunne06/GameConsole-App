package persistence

/**
 * Reads an array of [T] from this serializer and replaces the contents of [target] with it.
 *
 * The file is read before [target] is cleared, so a file that cannot be read leaves the current data untouched.
 * The array class is passed in as [type] because the real type is lost at runtime.
 */
fun <T> Serializer.readInto(
    target: MutableList<T>,
    type: Class<Array<T>>,
) {
    val loaded = read(type)
    target.clear()
    target.addAll(loaded)
}
