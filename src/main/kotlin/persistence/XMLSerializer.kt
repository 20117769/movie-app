package persistence

import tools.jackson.dataformat.xml.XmlMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
A [Serializer] that saves and loads objects as XML, using Jackson.

@property file the file the objects are saved in.
@constructor creates an XML serializer for the given [file].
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
     Writes an object to the XML file.

     @param obj the object to write.
     */
    override fun write(obj: Any?) {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, obj)
    }

    /**
     Reads an object from the XML file.

     @param classType the class of the object to read.
     @return the object read from the file.
     */
    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)

    /**
     Deletes the XML file.

     @return `true` if the file was deleted, `false` if it was not found.
     */
    override fun delete(): Boolean = file.delete()
}
