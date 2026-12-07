package model

/**
 * An actor. The id is set by ActorService when the actor is added.
 *
 * @property id the id of the actor
 * @property name the name of the actor
 * @property birthYear the year the actor was born
 * @property nationality the nationality of the actor
 */
data class Actor(
    var id: Int = 0,
    var name: String = "",
    var birthYear: Int = 0,
    var nationality: String = "",
) {
    override fun toString(): String =
        """Actor:
        |ID = $id
        |Name = $name
        |Birth year = $birthYear
        |Nationality = $nationality
        """.trimMargin()
}
