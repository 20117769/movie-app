package persistence

import tools.jackson.databind.ObjectMapper
import java.io.File

/**
A [Serializer] that saves and loads objects as JSON, using Jackson.

@property file the file the objects are saved in.
@constructor creates a JSON serializer for the given [file].
 */
class JSONSerializer(private val file: File) : Serializer {

    private val mapper = ObjectMapper()

    /**
    Writes an object to the JSON file.

    @param obj the object to write.
     */
    override fun write(obj: Any?) {
        mapper.writeValue(file, obj)
    }

    /**
    Reads an object from the JSON file.

    @param classType the class of the object to read.
    @return the object read from the file.
     */
    override fun <T> read(classType: Class<T>): T {
        return mapper.readValue(file, classType)
    }

    /**
    Deletes the JSON file.

    @return `true` if the file was deleted, `false` if it was not found.
     */
    override fun delete(): Boolean {
        return file.delete()
    }
}