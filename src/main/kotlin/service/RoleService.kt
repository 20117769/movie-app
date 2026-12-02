package service

import model.Role
import persistence.Serializer

/**
Manages the list of roles. A role links a movie to an actor, so this service connects
the movies and the actors. It adds and removes roles, finds the roles of a movie or an
actor, and uses a [Serializer] to save and load the roles.

@property serializer the serializer used to read and write the roles.
@constructor creates a role service that uses the given [serializerType].
 */
class RoleService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var roles = ArrayList<Role>()

    /**
     Adds an actor to a movie with a character name. An actor can only be added once to the same movie.

     @param movieId the id of the movie.
     @param actorId the id of the actor.
     @param characterName the name of the character the actor plays.
     @return `true` if the role was added, `false` if the actor is already in the movie.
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
     Removes the role of an actor in a movie.

     @param movieId the id of the movie.
     @param actorId the id of the actor.
     @return `true` if the role was removed, `false` if it was not found.
     */
    fun removeRole(
        movieId: Int,
        actorId: Int,
    ): Boolean = roles.removeIf { it.movieId == movieId && it.actorId == actorId }

    /**
     Removes all the roles of a movie. It is used when the movie is deleted.

     @param movieId the id of the movie.
     @return the number of roles that were removed.
     */
    fun removeRolesForMovie(movieId: Int): Int {
        val before = roles.size
        roles.removeIf { it.movieId == movieId }
        return before - roles.size
    }

    /**
     Removes all the roles of an actor. It is used when the actor is deleted.

     @param actorId the id of the actor.
     @return the number of roles that were removed.
     */
    fun removeRolesForActor(actorId: Int): Int {
        val before = roles.size
        roles.removeIf { it.actorId == actorId }
        return before - roles.size
    }

    /**
     Returns the roles of a movie.

     @param movieId the id of the movie.
     @return the roles in that movie.
     */
    fun getRolesForMovie(movieId: Int): List<Role> = roles.filter { it.movieId == movieId }

    /**
     Returns the roles of an actor.

     @param actorId the id of the actor.
     @return the roles of that actor.
     */
    fun getRolesForActor(actorId: Int): List<Role> = roles.filter { it.actorId == actorId }

    /**
     Searches the roles by character name. The search ignores upper and lower case.

     @param name the text the character name must contain.
     @return the roles whose character name contains the text.
     */
    fun searchRolesByCharacterName(name: String): List<Role> = roles.filter { it.characterName.contains(name, ignoreCase = true) }

    /**
     Loads the roles from the file.
     */
    fun load() {
        val array = serializer.read(Array<Role>::class.java)
        roles = array.toCollection(ArrayList())
    }

    /**
     Saves the roles to the file.
     */
    fun store() {
        serializer.write(roles)
    }

    /**
     Deletes the file the roles are saved in.

     @return `true` if the file was deleted, `false` if it was not found.
     */
    fun deleteSavedFile(): Boolean = serializer.delete()

    /**
     Returns the number of roles.

     @return the number of roles.
     */
    fun numberOfRoles(): Int = roles.size

    /**
     Counts the roles of each actor and sorts the actors from the most roles to the fewest.

     @return a list of pairs of an actor id and the number of roles of that actor.
     */
    fun getRoleCountByActor(): List<Pair<Int, Int>> =
        roles
            .groupingBy { it.actorId }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
}
