package model

data class Movie(var id: Int, var title: String, var year: Int, var genre: String, var durationMinutes: Int) {

    override fun toString(): String {
        return """Movie:
        |ID = $id
        |Title = $title
        |Year = $year
        |Genre = $genre
        |Duration = $durationMinutes min""".trimMargin()
    }
}