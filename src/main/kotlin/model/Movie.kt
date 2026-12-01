package model

data class Movie(var id: Int = 0, var title: String = "", var year: Int = 0, var genre: String = "", var durationMinutes: Int = 0)
{
    override fun toString(): String {
        return """Movie:
        |ID = $id
        |Title = $title
        |Year = $year
        |Genre = $genre
        |Duration = $durationMinutes min""".trimMargin()
    }
}