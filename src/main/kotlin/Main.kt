import io.github.oshai.kotlinlogging.KotlinLogging

import model.Movie
import model.Actor

import persistence.XMLSerializer

import service.ActorService
import service.MovieService
import service.RoleService

import utils.readNextInt
import utils.readNextLine

import java.io.File

private val logger = KotlinLogging.logger {}
val movieService = MovieService(XMLSerializer(File("movies.xml")))
val actorService = ActorService(XMLSerializer(File("actors.xml")))
val roleService = RoleService(XMLSerializer(File("roles.xml")))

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
            3 -> runRolesMenu()
            4 -> println("Search is not available yet")
            5 -> println("Reports are not available yet")
            6 -> runSaveLoadMenu()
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

fun rolesMenu(): Int {
    print("""
         > ----------------------------------
         > |        ROLES                   |
         > ----------------------------------
         > |   1) Add a role                |
         > |   2) Remove a role             |
         > |   3) List roles of a movie     |
         > |   4) List roles of an actor    |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runRolesMenu() {
    var input: Int
    do {
        input = rolesMenu()
        when (input) {
            1 -> addRole()
            2 -> removeRole()
            3 -> listRolesForMovie()
            4 -> listRolesForActor()
            0 -> println("Back to main menu")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addRole() {
    val movieId = readNextInt("Movie ID: ")
    if (movieService.findMovie(movieId) == null) {
        println("Movie not found")
        return
    }

    val actorId = readNextInt("Actor ID: ")
    if (actorService.findActor(actorId) == null) {
        println("Actor not found")
        return
    }

    val characterName = readNextLine("Character name: ")

    if (roleService.addRole(movieId, actorId, characterName)) {
        println("Role added")
    } else {
        println("This actor is already in this movie")
    }
}

fun removeRole() {
    val movieId = readNextInt("Movie ID: ")
    val actorId = readNextInt("Actor ID: ")

    if (roleService.removeRole(movieId, actorId)) {
        println("Role removed")
    } else {
        println("Not found")
    }
}

fun listRolesForMovie() {
    val movieId = readNextInt("Movie ID: ")
    val movie = movieService.findMovie(movieId)

    if (movie == null) {
        println("Movie not found")
        return
    }

    val roles = roleService.getRolesForMovie(movieId)

    if (roles.isEmpty()) {
        println("No roles for this movie")
    } else {
        println("Roles in ${movie.title}:")
        roles.forEach {
            val actor = actorService.findActor(it.actorId)
            if (actor != null) {
                println("${actor.name} as ${it.characterName}")
            }
        }
    }
}

fun listRolesForActor() {
    val actorId = readNextInt("Actor ID: ")
    val actor = actorService.findActor(actorId)

    if (actor == null) {
        println("Actor not found")
        return
    }

    val roles = roleService.getRolesForActor(actorId)

    if (roles.isEmpty()) {
        println("No roles for this actor")
    } else {
        println("Roles of ${actor.name}:")
        roles.forEach {
            val movie = movieService.findMovie(it.movieId)
            if (movie != null) {
                println("${movie.title} as ${it.characterName}")
            }
        }
    }
}

fun saveLoadMenu(): Int {
    print("""
         > ----------------------------------
         > |        SAVE / LOAD             |
         > ----------------------------------
         > |   1) Save all                  |
         > |   2) Load all                  |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runSaveLoadMenu() {
    var input: Int
    do {
        input = saveLoadMenu()
        when (input) {
            1 -> save()
            2 -> load()
            0 -> println("Back to main menu")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun save() {
    try {
        movieService.store()
        actorService.store()
        roleService.store()
        println("Saved")
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        movieService.load()
        actorService.load()
        roleService.load()
        println("Loaded")
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}