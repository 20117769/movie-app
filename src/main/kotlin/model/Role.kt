package model

/**
A role links one movie to one actor, and holds the name of the character.
It is the association class of the many-to-many relationship between movies and actors.

@property movieId the id of the movie.
@property actorId the id of the actor.
@property characterName the name of the character the actor plays in the movie.
 */
data class Role(
    var movieId: Int = 0,
    var actorId: Int = 0,
    var characterName: String = "",
) {
    override fun toString(): String =
        """Role:
        |Movie ID = $movieId
        |Actor ID = $actorId
        |Character = $characterName
        """.trimMargin()
}
