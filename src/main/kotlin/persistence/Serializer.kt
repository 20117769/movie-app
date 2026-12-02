package persistence

/**
Saves and loads objects from a file. The services only use this interface,
so the file format (XML or JSON) can be changed without changing the services.
 */
interface Serializer {
    /**
     Writes an object to the file.

     @param obj the object to write.
     */
    fun write(obj: Any?)

    /**
     Deletes the file.

     @return `true` if the file was deleted, `false` if it was not found.
     */
    fun delete(): Boolean

    /**
     Reads an object from the file.

     @param classType the class of the object to read.
     @return the object read from the file.
     */
    fun <T> read(classType: Class<T>): T
}
