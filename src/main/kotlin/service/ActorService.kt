package service

import model.Actor
import persistence.Serializer

/**
 * Keeps the list of actors in memory. It can add, find, update, delete, search and count
 * actors, and save and load them with a [Serializer].
 *
 * @property serializer used to read and write the actors
 */
class ActorService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var actors = ArrayList<Actor>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
     * Adds the actor and gives them the next free id.
     *
     * @param actor the actor to add
     */
    fun addActor(actor: Actor) {
        actor.id = getId()
        actors.add(actor)
    }

    /**
     * Returns all the actors.
     *
     * @return the list of actors
     */
    fun getActors(): List<Actor> = actors

    /**
     * Deletes the actor with this id.
     *
     * @param id the id of the actor to delete
     * @return true if the actor was deleted, false if there is no such actor
     */
    fun deleteActor(id: Int): Boolean = actors.removeIf { it.id == id }

    /**
     * Replaces the actor with this id by [updated]. The id stays the same.
     *
     * @param id the id of the actor to update
     * @param updated the new details of the actor
     * @return true if the actor was updated, false if there is no such actor
     */
    fun updateActor(
        id: Int,
        updated: Actor,
    ): Boolean {
        val index = actors.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            actors[index] = updated
            return true
        }
        return false
    }

    /**
     * Returns the actor with this id.
     *
     * @param id the id of the actor
     * @return the actor, or null if there is none
     */
    fun findActor(id: Int): Actor? = actors.find { it.id == id }

    /** Reads the actors from the file. The next id is the highest loaded id plus one. */
    fun load() {
        val array = serializer.read(Array<Actor>::class.java)
        actors = array.toCollection(ArrayList())
        lastId = (actors.maxOfOrNull { it.id } ?: -1) + 1
    }

    /** Writes the actors to the file. */
    fun store() {
        serializer.write(actors)
    }

    /**
     * Deletes the file with the saved actors.
     *
     * @return true if the file was deleted, false if it does not exist
     */
    fun deleteSavedFile(): Boolean = serializer.delete()

    /**
     * Returns the actors whose name contains [name]. Upper and lower case do not matter.
     *
     * @param name the text the name must contain
     * @return the matching actors
     */
    fun searchActorsByName(name: String): List<Actor> = actors.filter { it.name.contains(name, ignoreCase = true) }

    /**
     * Returns the actors with this nationality. Upper and lower case do not matter.
     *
     * @param nationality the nationality to look for
     * @return the matching actors
     */
    fun getActorsByNationality(nationality: String): List<Actor> = actors.filter { it.nationality.equals(nationality, ignoreCase = true) }

    /**
     * Returns how many actors there are.
     *
     * @return the number of actors
     */
    fun numberOfActors(): Int = actors.size

    /**
     * Counts the actors for each nationality. The nationality is changed to lower case first.
     *
     * @return a map from nationality to number of actors
     */
    fun getActorCountByNationality(): Map<String, Int> = actors.groupingBy { it.nationality.lowercase() }.eachCount()
}
