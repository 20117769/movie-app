package model

data class Role(var movieId: Int, var actorId: Int, var characterName: String) {

    override fun toString(): String {
        return """Role:
        |Movie ID = $movieId
        |Actor ID = $actorId
        |Character = $characterName""".trimMargin()
    }
}