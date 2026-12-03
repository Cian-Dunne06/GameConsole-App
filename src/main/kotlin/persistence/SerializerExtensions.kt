package persistence

inline fun <reified T> Serializer.readInto(target: MutableList<T>) {
    val loaded = read(Array<T>::class.java)
    target.clear()
    target.addAll(loaded)
}