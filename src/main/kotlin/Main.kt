import io.github.oshai.kotlinlogging.KotlinLogging

import model.Movie
import model.Actor

import service.ActorService
import service.MovieService

import utils.readNextInt
import utils.readNextLine

private val logger = KotlinLogging.logger {}
val movieService = MovieService()
val actorService = ActorService()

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
            2 -> runActorsMenu()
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

fun actorsMenu(): Int {
    print("""
         > ----------------------------------
         > |        ACTORS                  |
         > ----------------------------------
         > |   1) Add an actor              |
         > |   2) List all actors           |
         > |   3) Update an actor           |
         > |   4) Delete an actor           |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runActorsMenu() {
    var input: Int
    do {
        input = actorsMenu()
        when (input) {
            1 -> addActor()
            2 -> listActors()
            3 -> updateActor()
            4 -> deleteActor()
            0 -> println("Back to main menu")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addActor() {
    val name = readNextLine("Name: ")
    val birthYear = readNextInt("Birth year: ")
    val nationality = readNextLine("Nationality: ")

    actorService.addActor(Actor(0, name, birthYear, nationality))
    println("Actor added")
}

fun listActors() {
    val actors = actorService.getActors()

    if (actors.isEmpty()) {
        println("Actors not found")
    } else {
        actors.forEach { println(it) }
    }
}

fun updateActor() {
    val id = readNextInt("Enter ID to update: ")

    if (actorService.findActor(id) == null) {
        println("Not found")
        return
    }

    val name = readNextLine("Enter Name: ")
    val birthYear = readNextInt("Enter Birth year: ")
    val nationality = readNextLine("Enter Nationality: ")

    if (actorService.updateActor(id, Actor(id, name, birthYear, nationality))) {
        println("Actor updated")
    } else {
        println("Not updated")
    }
}

fun deleteActor() {
    val id = readNextInt("Enter ID to delete: ")

    if (actorService.deleteActor(id)) {
        println("Actor deleted")
    } else {
        println("Not found")
    }
}