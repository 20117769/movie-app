import io.github.oshai.kotlinlogging.KotlinLogging
import model.Actor
import model.Movie
import persistence.XMLSerializer
import service.ActorService
import service.MovieService
import service.RoleService
import utils.readNextChar
import utils.readNextInt
import utils.readNextIntInRange
import utils.readNextLine
import utils.readNextNonBlankLine
import java.io.File

private val logger = KotlinLogging.logger {}
val movieService = MovieService(XMLSerializer(File("movies.xml")))
val actorService = ActorService(XMLSerializer(File("actors.xml")))
val roleService = RoleService(XMLSerializer(File("roles.xml")))

fun mainMenu(): Int {
    print(
        """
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
         > """.trimMargin(">"),
    )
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
            4 -> runSearchMenu()
            5 -> runReportsMenu()
            6 -> runSaveLoadMenu()
            -99 -> dummyData()
            0 -> println("Exiting App")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun main() {
    runMenu()
    logger.info { "Movie App Exiting" }
}

fun moviesMenu(): Int {
    print(
        """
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
         > """.trimMargin(">"),
    )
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
    val title = readNextNonBlankLine("Title: ")
    val year = readNextIntInRange("Year: ", 1800, 2100)
    val genre = readNextNonBlankLine("Genre: ")
    val durationMinutes = readNextIntInRange("Duration (minutes): ", 1, 1000)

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

    val title = readNextNonBlankLine("Enter Title: ")
    val year = readNextIntInRange("Enter Year: ", 1800, 2100)
    val genre = readNextNonBlankLine("Enter Genre: ")
    val durationMinutes = readNextIntInRange("Enter Duration (minutes): ", 1, 1000)

    if (movieService.updateMovie(id, Movie(id, title, year, genre, durationMinutes))) {
        println("Movie updated")
    } else {
        println("Not updated")
    }
}

fun deleteMovie() {
    val id = readNextInt("Enter ID to delete: ")

    if (movieService.deleteMovie(id)) {
        val removed = roleService.removeRolesForMovie(id)
        logger.info { "Movie $id deleted with $removed roles" }
        println("Movie deleted, $removed roles removed")
    } else {
        println("Not found")
    }
}

fun actorsMenu(): Int {
    print(
        """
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
         > """.trimMargin(">"),
    )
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
    val name = readNextNonBlankLine("Name: ")
    val birthYear = readNextIntInRange("Birth year: ", 1800, 2100)
    val nationality = readNextNonBlankLine("Nationality: ")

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

    val name = readNextNonBlankLine("Enter Name: ")
    val birthYear = readNextIntInRange("Enter Birth year: ", 1800, 2100)
    val nationality = readNextNonBlankLine("Enter Nationality: ")

    if (actorService.updateActor(id, Actor(id, name, birthYear, nationality))) {
        println("Actor updated")
    } else {
        println("Not updated")
    }
}

fun deleteActor() {
    val id = readNextInt("Enter ID to delete: ")

    if (actorService.deleteActor(id)) {
        val removed = roleService.removeRolesForActor(id)
        logger.info { "Actor $id deleted with $removed roles" }
        println("Actor deleted, $removed roles removed")
    } else {
        println("Not found")
    }
}

fun rolesMenu(): Int {
    print(
        """
         > ----------------------------------
         > |        ROLES                   |
         > ----------------------------------
         > |   1) Add a role                |
         > |   2) Update a role             |
         > |   3) Remove a role             |
         > |   4) List roles of a movie     |
         > |   5) List roles of an actor    |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

fun runRolesMenu() {
    var input: Int
    do {
        input = rolesMenu()
        when (input) {
            1 -> addRole()
            2 -> updateRole()
            3 -> removeRole()
            4 -> listRolesForMovie()
            5 -> listRolesForActor()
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

    val characterName = readNextNonBlankLine("Character name: ")

    if (roleService.addRole(movieId, actorId, characterName)) {
        println("Role added")
    } else {
        println("This actor is already in this movie")
    }
}

fun updateRole() {
    val movieId = readNextInt("Movie ID: ")
    val actorId = readNextInt("Actor ID: ")
    val role = roleService.getRolesForMovie(movieId).find { it.actorId == actorId }

    if (role == null) {
        println("Role not found")
        return
    }

    println("Current character: ${role.characterName}")
    val characterName = readNextNonBlankLine("New character name: ")

    if (roleService.updateRole(movieId, actorId, characterName)) {
        println("Role updated")
    } else {
        println("Not updated")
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
    print(
        """
         > ----------------------------------
         > |        SAVE / LOAD             |
         > ----------------------------------
         > |   1) Save all                  |
         > |   2) Load all                  |
         > |   3) Delete saved files        |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

fun runSaveLoadMenu() {
    var input: Int
    do {
        input = saveLoadMenu()
        when (input) {
            1 -> save()
            2 -> load()
            3 -> deleteSavedFiles()
            0 -> println("Back to main menu")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun searchMenu(): Int {
    print(
        """
         > ----------------------------------
         > |        SEARCH                  |
         > ----------------------------------
         > |   1) Search movies by title    |
         > |   2) Movies by genre           |
         > |   3) Movies by year            |
         > |   4) Search actors by name     |
         > |   5) Actors by nationality     |
         > |   6) Search roles by character |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

fun runSearchMenu() {
    var input: Int
    do {
        input = searchMenu()
        when (input) {
            1 -> searchMoviesByTitle()
            2 -> searchMoviesByGenre()
            3 -> searchMoviesByYear()
            4 -> searchActorsByName()
            5 -> searchActorsByNationality()
            6 -> searchRolesByCharacterName()
            0 -> println("Back to main menu")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun searchMoviesByTitle() {
    val title = readNextLine("Title contains: ")
    val movies = movieService.searchMoviesByTitle(title)

    if (movies.isEmpty()) {
        println("No movies found")
    } else {
        movies.forEach { println(it) }
    }
}

fun searchMoviesByGenre() {
    val genre = readNextLine("Genre: ")
    val movies = movieService.getMoviesByGenre(genre)

    if (movies.isEmpty()) {
        println("No movies found")
    } else {
        movies.forEach { println(it) }
    }
}

fun searchMoviesByYear() {
    val year = readNextInt("Year: ")
    val movies = movieService.getMoviesByYear(year)

    if (movies.isEmpty()) {
        println("No movies found")
    } else {
        movies.forEach { println(it) }
    }
}

fun searchActorsByName() {
    val name = readNextLine("Name contains: ")
    val actors = actorService.searchActorsByName(name)

    if (actors.isEmpty()) {
        println("No actors found")
    } else {
        actors.forEach { println(it) }
    }
}

fun searchActorsByNationality() {
    val nationality = readNextLine("Nationality: ")
    val actors = actorService.getActorsByNationality(nationality)

    if (actors.isEmpty()) {
        println("No actors found")
    } else {
        actors.forEach { println(it) }
    }
}

fun searchRolesByCharacterName() {
    val name = readNextLine("Character name contains: ")
    val roles = roleService.searchRolesByCharacterName(name)

    if (roles.isEmpty()) {
        println("No roles found")
    } else {
        roles.forEach {
            val movie = movieService.findMovie(it.movieId)
            val actor = actorService.findActor(it.actorId)
            if (movie != null && actor != null) {
                println("${it.characterName}: ${actor.name} in ${movie.title}")
            }
        }
    }
}

fun reportsMenu(): Int {
    print(
        """
         > ----------------------------------
         > |        REPORTS                 |
         > ----------------------------------
         > |   1) Summary                   |
         > |   2) Movies per genre          |
         > |   3) Actors per nationality    |
         > |   4) Busiest actors            |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

fun runReportsMenu() {
    var input: Int
    do {
        input = reportsMenu()
        when (input) {
            1 -> printSummaryReport()
            2 -> printMoviesPerGenre()
            3 -> printActorsPerNationality()
            4 -> printBusiestActors()
            0 -> println("Back to main menu")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun printSummaryReport() {
    println("SUMMARY REPORT")
    println("Movies: ${movieService.numberOfMovies()}")
    println("Actors: ${actorService.numberOfActors()}")
    println("Roles: ${roleService.numberOfRoles()}")
}

fun printMoviesPerGenre() {
    val counts = movieService.getMovieCountByGenre()

    if (counts.isEmpty()) {
        println("No movies found")
    } else {
        println("MOVIES PER GENRE")
        counts.forEach { (genre, count) ->
            println("${genre.replaceFirstChar { it.uppercase() }}: $count")
        }
    }
}

fun printActorsPerNationality() {
    val counts = actorService.getActorCountByNationality()

    if (counts.isEmpty()) {
        println("No actors found")
    } else {
        println("ACTORS PER NATIONALITY")
        counts.forEach { (nationality, count) ->
            println("${nationality.replaceFirstChar { it.uppercase() }}: $count")
        }
    }
}

fun printBusiestActors() {
    val counts = roleService.getRoleCountByActor()

    if (counts.isEmpty()) {
        println("No roles found")
    } else {
        println("BUSIEST ACTORS")
        counts.forEach { (actorId, count) ->
            val actor = actorService.findActor(actorId)
            if (actor != null) {
                println("${actor.name}: $count")
            }
        }
    }
}

fun save() {
    try {
        movieService.store()
        actorService.store()
        roleService.store()
        logger.info { "Saved movies, actors and roles" }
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
        logger.info { "Loaded movies, actors and roles" }
        println("Loaded")
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}

fun deleteSavedFiles() {
    val answer = readNextChar("Delete all saved files? (y/n): ")

    if (answer == 'y' || answer == 'Y') {
        val results =
            listOf(
                movieService.deleteSavedFile(),
                actorService.deleteSavedFile(),
                roleService.deleteSavedFile(),
            )

        if (results.any { it }) {
            logger.info { "Saved files deleted" }
            println("Saved files deleted")
        } else {
            println("No saved files found")
        }
    } else {
        println("Cancelled")
    }
}

fun dummyData() {
    movieService.addMovie(Movie(0, "The Dark Knight", 2008, "Action", 152))
    movieService.addMovie(Movie(0, "Interstellar", 2014, "Sci-Fi", 169))
    movieService.addMovie(Movie(0, "Inception", 2010, "Sci-Fi", 148))
    movieService.addMovie(Movie(0, "The Matrix", 1999, "Sci-Fi", 136))
    movieService.addMovie(Movie(0, "Home Alone", 1990, "Comedy", 103))
    movieService.addMovie(Movie(0, "John Wick", 2014, "Action", 101))

    actorService.addActor(Actor(0, "Christian Bale", 1974, "British"))
    actorService.addActor(Actor(0, "Heath Ledger", 1979, "Australian"))
    actorService.addActor(Actor(0, "Michael Caine", 1933, "British"))
    actorService.addActor(Actor(0, "Cillian Murphy", 1976, "Irish"))
    actorService.addActor(Actor(0, "Matthew McConaughey", 1969, "American"))
    actorService.addActor(Actor(0, "Anne Hathaway", 1982, "American"))
    actorService.addActor(Actor(0, "Leonardo DiCaprio", 1974, "American"))
    actorService.addActor(Actor(0, "Tom Hardy", 1977, "British"))
    actorService.addActor(Actor(0, "Keanu Reeves", 1964, "Canadian"))
    actorService.addActor(Actor(0, "Laurence Fishburne", 1961, "American"))
    actorService.addActor(Actor(0, "Macaulay Culkin", 1980, "American"))
    actorService.addActor(Actor(0, "Joe Pesci", 1943, "American"))
    actorService.addActor(Actor(0, "Willem Dafoe", 1955, "American"))

    roleService.addRole(0, 0, "Bruce Wayne")
    roleService.addRole(0, 1, "Joker")
    roleService.addRole(0, 2, "Alfred Pennyworth")
    roleService.addRole(0, 3, "Scarecrow")

    roleService.addRole(1, 4, "Cooper")
    roleService.addRole(1, 5, "Amelia Brand")
    roleService.addRole(1, 2, "Professor Brand")

    roleService.addRole(2, 6, "Dom Cobb")
    roleService.addRole(2, 3, "Robert Fischer")
    roleService.addRole(2, 7, "Eames")
    roleService.addRole(2, 2, "Miles")

    roleService.addRole(3, 8, "Neo")
    roleService.addRole(3, 9, "Morpheus")

    roleService.addRole(4, 10, "Kevin McCallister")
    roleService.addRole(4, 11, "Harry Lyme")

    roleService.addRole(5, 8, "John Wick")
    roleService.addRole(5, 12, "Marcus")

    println("Dummy data added")
}
