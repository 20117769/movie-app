package service

import model.Role
import persistence.Serializer

class RoleService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType
    private var roles = ArrayList<Role>()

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

    fun removeRolesForMovie(movieId: Int): Int {
        val before = roles.size
        roles.removeIf { it.movieId == movieId }
        return before - roles.size
    }

    fun removeRolesForActor(actorId: Int): Int {
        val before = roles.size
        roles.removeIf { it.actorId == actorId }
        return before - roles.size
    }

    fun getRolesForMovie(movieId: Int): List<Role> {
        return roles.filter { it.movieId == movieId }
    }

    fun getRolesForActor(actorId: Int): List<Role> {
        return roles.filter { it.actorId == actorId }
    }

    fun searchRolesByCharacterName(name: String): List<Role> =
        roles.filter { it.characterName.contains(name, ignoreCase = true) }

    fun load() {
        val array = serializer.read(Array<Role>::class.java)
        roles = array.toCollection(ArrayList())
    }

    fun store() {
        serializer.write(roles)
    }

    fun deleteSavedFile(): Boolean = serializer.delete()

    fun numberOfRoles(): Int = roles.size

    fun getRoleCountByActor(): List<Pair<Int, Int>> =
        roles.groupingBy { it.actorId }.eachCount().toList().sortedByDescending { it.second }
}