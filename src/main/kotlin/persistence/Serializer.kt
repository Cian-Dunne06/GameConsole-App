package persistence

/** Saves objects to a file and reads them back; the format (JSON or XML) is decided by the implementation. */
interface Serializer {
    /** Writes [obj] to the file, replacing its contents. */
    fun write(obj: Any?)

    /** Reads the file back into an object of type [classType]. */
    fun <T> read(classType: Class<T>): T
}
