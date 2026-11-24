import io.github.oshai.kotlinlogging.KotlinLogging
import model.Movie
import service.MovieService
import utils.readNextInt
import utils.readNextLine

private val logger = KotlinLogging.logger {}
val movieService = MovieService()

fun mainMenu(): Int {
    print("""
         > ----------------------------------
         > |        MOVIE APP               |
         > ----------------------------------
         > | MOVIE MENU                     |
         > |   1) Movies                    |
         > |   2) Actors                    |
         > |   3) Roles                     |
         > |   4) Search                    |
         > |   5) Reports                   |
         > |   6) Save / Load               |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> runMoviesMenu()
            2 -> println("Actors are not available yet")
            3 -> println("Roles are not available yet")
            4 -> println("Search is not available yet")
            5 -> println("Reports are not available yet")
            6 -> println("Save / Load is not available yet")
            0 -> println("Exiting App")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun main() {
    logger.info { "Movie App Started" }
    runMenu()
    logger.info { "Movie App Exiting" }
}

fun moviesMenu(): Int {
    print("""
         > ----------------------------------
         > |        MOVIES                  |
         > ----------------------------------
         > |   1) Add a movie               |
         > |   2) List all movies           |
         > |   3) Update a movie            |
         > |   4) Delete a movie            |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runMoviesMenu() {
    var input: Int
    do {
        input = moviesMenu()
        when (input) {
            1 -> addMovie()
            2 -> listMovies()
            3 -> updateMovie()
            4 -> deleteMovie()
            0 -> println("Back to main menu")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addMovie() {
    val title = readNextLine("Title: ")
    val year = readNextInt("Year: ")
    val genre = readNextLine("Genre: ")
    val durationMinutes = readNextInt("Duration (minutes): ")

    movieService.addMovie(Movie(0, title, year, genre, durationMinutes))
    println("Movie added")
}

fun listMovies() {
    val movies = movieService.getMovies()

    if (movies.isEmpty()) {
        println("Movies not found")
    } else {
        movies.forEach { println(it) }
    }
}

fun updateMovie() {
    val id = readNextInt("Enter ID to update: ")

    if (movieService.findMovie(id) == null) {
        println("Not found")
        return
    }

    val title = readNextLine("Enter Title: ")
    val year = readNextInt("Enter Year: ")
    val genre = readNextLine("Enter Genre: ")
    val durationMinutes = readNextInt("Enter Duration (minutes): ")

    if (movieService.updateMovie(id, Movie(id, title, year, genre, durationMinutes))) {
        println("Movie updated")
    } else {
        println("Not updated")
    }
}

fun deleteMovie() {
    val id = readNextInt("Enter ID to delete: ")

    if (movieService.deleteMovie(id)) {
        println("Movie deleted")
    } else {
        println("Not found")
    }
}