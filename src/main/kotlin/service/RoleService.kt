package service

import model.Role

class RoleService {

    private val roles = ArrayList<Role>()

    fun addRole(movieId: Int, actorId: Int, characterName: String): Boolean {
        if (roles.any { it.movieId == movieId && it.actorId == actorId }) {
            return false
        }
        roles.add(Role(movieId, actorId, characterName))
        return true
    }

    fun removeRole(movieId: Int, actorId: Int): Boolean {
        return roles.removeIf { it.movieId == movieId && it.actorId == actorId }
    }

    fun getRolesForMovie(movieId: Int): List<Role> {
        return roles.filter { it.movieId == movieId }
    }

    fun getRolesForActor(actorId: Int): List<Role> {
        return roles.filter { it.actorId == actorId }
    }
}