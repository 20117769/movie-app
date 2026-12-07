package model

/**
 * One actor in one movie, with the name of the character they play.
 * A movie has many actors and an actor plays in many movies, so Role is the link between the two.
 *
 * @property movieId the id of the movie
 * @property actorId the id of the actor
 * @property characterName the name of the character in that movie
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
