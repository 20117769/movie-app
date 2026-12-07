package service

import model.Role
import persistence.Serializer

/**
 * Keeps the list of roles in memory. A role links a movie and an actor, so this service
 * is the link between MovieService and ActorService. It can add, remove, find and count
 * roles, and save and load them with a [Serializer].
 *
 * @property serializer used to read and write the roles
 */
class RoleService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var roles = ArrayList<Role>()

    /**
     * Adds an actor to a movie as a character. The same actor cannot be in the same movie twice.
     *
     * @param movieId the id of the movie
     * @param actorId the id of the actor
     * @param characterName the name of the character
     * @return true if the role was added, false if the actor is already in the movie
     */
    fun addRole(
        movieId: Int,
        actorId: Int,
        characterName: String,
    ): Boolean {
        if (roles.any { it.movieId == movieId && it.actorId == actorId }) {
            return false
        }
        roles.add(Role(movieId, actorId, characterName))
        return true
    }

    /**
     * Removes the role of this actor in this movie.
     *
     * @param movieId the id of the movie
     * @param actorId the id of the actor
     * @return true if the role was removed, false if there is no such role
     */
    fun removeRole(
        movieId: Int,
        actorId: Int,
    ): Boolean = roles.removeIf { it.movieId == movieId && it.actorId == actorId }

    /**
     * Changes the character name of the role of this actor in this movie.
     *
     * @param movieId the id of the movie
     * @param actorId the id of the actor
     * @param characterName the new name of the character
     * @return true if the role was updated, false if there is no such role
     */
    fun updateRole(
        movieId: Int,
        actorId: Int,
        characterName: String,
    ): Boolean {
        val role = roles.find { it.movieId == movieId && it.actorId == actorId } ?: return false
        role.characterName = characterName
        return true
    }

    /**
     * Removes all the roles of a movie. It is called when the movie is deleted.
     *
     * @param movieId the id of the movie
     * @return how many roles were removed
     */
    fun removeRolesForMovie(movieId: Int): Int {
        val before = roles.size
        roles.removeIf { it.movieId == movieId }
        return before - roles.size
    }

    /**
     * Removes all the roles of an actor. It is called when the actor is deleted.
     *
     * @param actorId the id of the actor
     * @return how many roles were removed
     */
    fun removeRolesForActor(actorId: Int): Int {
        val before = roles.size
        roles.removeIf { it.actorId == actorId }
        return before - roles.size
    }

    /**
     * Returns all the roles in this movie.
     *
     * @param movieId the id of the movie
     * @return the roles of the movie
     */
    fun getRolesForMovie(movieId: Int): List<Role> = roles.filter { it.movieId == movieId }

    /**
     * Returns all the roles of this actor.
     *
     * @param actorId the id of the actor
     * @return the roles of the actor
     */
    fun getRolesForActor(actorId: Int): List<Role> = roles.filter { it.actorId == actorId }

    /**
     * Returns the roles whose character name contains [name]. Upper and lower case do not matter.
     *
     * @param name the text the character name must contain
     * @return the matching roles
     */
    fun searchRolesByCharacterName(name: String): List<Role> = roles.filter { it.characterName.contains(name, ignoreCase = true) }

    /** Reads the roles from the file. */
    fun load() {
        val array = serializer.read(Array<Role>::class.java)
        roles = array.toCollection(ArrayList())
    }

    /** Writes the roles to the file. */
    fun store() {
        serializer.write(roles)
    }

    /**
     * Deletes the file with the saved roles.
     *
     * @return true if the file was deleted, false if it does not exist
     */
    fun deleteSavedFile(): Boolean = serializer.delete()

    /**
     * Returns how many roles there are.
     *
     * @return the number of roles
     */
    fun numberOfRoles(): Int = roles.size

    /**
     * Counts the roles of each actor, with the actor who has the most roles first.
     *
     * @return pairs of an actor id and the number of roles of that actor
     */
    fun getRoleCountByActor(): List<Pair<Int, Int>> =
        roles
            .groupingBy { it.actorId }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
}
