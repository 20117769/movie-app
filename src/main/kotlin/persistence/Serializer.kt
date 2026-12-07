package persistence

/**
 * Saves and loads objects from a file. The services only know this interface,
 * so we can change between XML and JSON without changing the services.
 */
interface Serializer {
    /**
     * Writes [obj] to the file.
     *
     * @param obj the object to write
     */
    fun write(obj: Any?)

    /**
     * Deletes the file.
     *
     * @return true if the file was deleted, false if there is no such file
     */
    fun delete(): Boolean

    /**
     * Reads an object of type [classType] from the file.
     *
     * @param classType the class of the object to read
     * @return the object that was read
     */
    fun <T> read(classType: Class<T>): T
}
