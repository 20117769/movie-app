package model

data class Role(var movieId: Int = 0, var actorId: Int = 0, var characterName: String = "")
{
    override fun toString(): String {
        return """Role:
        |Movie ID = $movieId
        |Actor ID = $actorId
        |Character = $characterName""".trimMargin()
    }
}