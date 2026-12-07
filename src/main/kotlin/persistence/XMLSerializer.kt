package persistence

import tools.jackson.dataformat.xml.XmlMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
 * Saves and loads objects in an XML file, using Jackson.
 *
 * @property file the XML file
 */
class XMLSerializer(
    private val file: File,
) : Serializer {
    private val mapper =
        XmlMapper
            .builder()
            .addModule(kotlinModule())
            .build()

    /**
     * Writes [obj] to the XML file.
     *
     * @param obj the object to write
     */
    override fun write(obj: Any?) {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, obj)
    }

    /**
     * Reads an object of type [classType] from the XML file.
     *
     * @param classType the class of the object to read
     * @return the object that was read
     */
    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)

    /**
     * Deletes the XML file.
     *
     * @return true if the file was deleted, false if there is no such file
     */
    override fun delete(): Boolean = file.delete()
}
