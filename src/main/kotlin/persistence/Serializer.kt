package persistence

interface Serializer {
    fun write(obj: Any?)
    fun delete(): Boolean

    fun <T> read(classType: Class<T>): T
}