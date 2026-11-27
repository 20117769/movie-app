package service

import model.Actor

class ActorService {

    private val actors = ArrayList<Actor>()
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
}