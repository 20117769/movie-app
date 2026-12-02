package model

/**
A movie in the app.

@property id the unique id of the movie, set by the movie service.
@property title the title of the movie.
@property year the year the movie was released.
@property genre the genre of the movie.
@property durationMinutes the length of the movie in minutes.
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
