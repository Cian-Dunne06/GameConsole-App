package persistence

fun <T> Serializer.readInto(
    target: MutableList<T>,
    type: Class<Array<T>>,
) {
    val loaded = read(type)
    target.clear()
    target.addAll(loaded)
}
