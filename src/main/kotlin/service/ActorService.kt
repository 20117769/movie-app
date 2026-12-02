package service

import model.Actor
import persistence.Serializer

/**
Manages the list of actors. It adds, finds, updates and deletes actors, searches and
counts them, and uses a [Serializer] to save and load the actors.

@property serializer the serializer used to read and write the actors.
@constructor creates an actor service that uses the given [serializerType].
 */
class ActorService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType
    private var actors = ArrayList<Actor>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
    Adds an actor to the list and gives them the next free id.

    @param actor the actor to add.
     */
    fun addActor(actor: Actor) {
        actor.id = getId()
        actors.add(actor)
    }

    /**
    Returns all the actors.

    @return the list of actors.
     */
    fun getActors(): List<Actor> {
        return actors
    }

    /**
    Deletes the actor with the given id.

    @param id the id of the actor to delete.
    @return `true` if the actor was deleted, `false` if they were not found.
     */
    fun deleteActor(id: Int): Boolean {
        return actors.removeIf { it.id == id }
    }

    /**
    Replaces the actor with the given id. The id of the actor stays the same.

    @param id the id of the actor to update.
    @param updated the new details of the actor.
    @return `true` if the actor was updated, `false` if they were not found.
     */
    fun updateActor(id: Int, updated: Actor): Boolean {
        val index = actors.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            actors[index] = updated
            return true
        }
        return false
    }

    /**
    Finds the actor with the given id.

    @param id the id of the actor to find.
    @return the actor, or `null` if they were not found.
     */
    fun findActor(id: Int): Actor? = actors.find { it.id == id }

    /**
    Loads the actors from the file. The next id is set to one more than the highest id loaded.
     */
    fun load() {
        val array = serializer.read(Array<Actor>::class.java)
        actors = array.toCollection(ArrayList())
        lastId = (actors.maxOfOrNull { it.id } ?: -1) + 1
    }

    /**
    Saves the actors to the file.
     */
    fun store() {
        serializer.write(actors)
    }

    /**
    Deletes the file the actors are saved in.

    @return `true` if the file was deleted, `false` if it was not found.
     */
    fun deleteSavedFile(): Boolean = serializer.delete()

    /**
    Searches the actors by name. The search ignores upper and lower case.

    @param name the text the name must contain.
    @return the actors whose name contains the text.
     */
    fun searchActorsByName(name: String): List<Actor> =
        actors.filter { it.name.contains(name, ignoreCase = true) }

    /**
    Returns the actors of a nationality. The search ignores upper and lower case.

    @param nationality the nationality to look for.
    @return the actors with that nationality.
     */
    fun getActorsByNationality(nationality: String): List<Actor> =
        actors.filter { it.nationality.equals(nationality, ignoreCase = true) }

    /**
    Returns the number of actors.

    @return the number of actors.
     */
    fun numberOfActors(): Int = actors.size

    /**
    Counts the actors for each nationality. Nationalities are counted in lower case.

    @return a map from each nationality to the number of actors with that nationality.
     */
    fun getActorCountByNationality(): Map<String, Int> =
        actors.groupingBy { it.nationality.lowercase() }.eachCount()
}