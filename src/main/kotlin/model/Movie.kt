package model

/**
 * A movie. The id is set by MovieService when the movie is added.
 *
 * @property id the id of the movie
 * @property title the title of the movie
 * @property year the year the movie came out
 * @property genre the genre of the movie
 * @property durationMinutes how long the movie is, in minutes
 */
data class Movie(
    var id: Int = 0,
    var title: String = "",
    var year: Int = 0,
    var genre: String = "",
    var durationMinutes: Int = 0,
) {
    override fun toString(): String =
        """Movie:
        |ID = $id
        |Title = $title
        |Year = $year
        |Genre = $genre
        |Duration = $durationMinutes min
        """.trimMargin()
}
