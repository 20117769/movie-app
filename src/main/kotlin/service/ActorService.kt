package service

import model.Actor
import persistence.Serializer

class ActorService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType
    private var actors = ArrayList<Actor>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    fun addActor(actor: Actor) {
        actor.id = getId()
        actors.add(actor)
    }

    fun getActors(): List<Actor> {
        return actors
    }

    fun deleteActor(id: Int): Boolean {
        return actors.removeIf { it.id == id }
    }

    fun updateActor(id: Int, updated: Actor): Boolean {
        val index = actors.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            actors[index] = updated
            return true
        }
        return false
    }

    fun findActor(id: Int): Actor? = actors.find { it.id == id }

    fun load() {
        val array = serializer.read(Array<Actor>::class.java)
        actors = array.toCollection(ArrayList())
        lastId = (actors.maxOfOrNull { it.id } ?: -1) + 1
    }

    fun store() {
        serializer.write(actors)
    }

    fun deleteSavedFile(): Boolean = serializer.delete()

    fun searchActorsByName(name: String): List<Actor> =
        actors.filter { it.name.contains(name, ignoreCase = true) }

    fun getActorsByNationality(nationality: String): List<Actor> =
        actors.filter { it.nationality.equals(nationality, ignoreCase = true) }

    fun numberOfActors(): Int = actors.size

    fun getActorCountByNationality(): Map<String, Int> =
        actors.groupingBy { it.nationality.lowercase() }.eachCount()


}