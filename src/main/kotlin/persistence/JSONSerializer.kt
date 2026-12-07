package persistence

import tools.jackson.databind.ObjectMapper
import java.io.File

/**
 * Saves and loads objects in a JSON file, using Jackson.
 *
 * @property file the JSON file
 */
class JSONSerializer(
    private val file: File,
) : Serializer {
    private val mapper = ObjectMapper()

    /**
     * Writes [obj] to the JSON file.
     *
     * @param obj the object to write
     */
    override fun write(obj: Any?) {
        mapper.writeValue(file, obj)
    }

    /**
     * Reads an object of type [classType] from the JSON file.
     *
     * @param classType the class of the object to read
     * @return the object that was read
     */
    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)

    /**
     * Deletes the JSON file.
     *
     * @return true if the file was deleted, false if there is no such file
     */
    override fun delete(): Boolean = file.delete()
}
