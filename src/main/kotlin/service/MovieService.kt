package service

import model.Movie
import persistence.Serializer

/**
Manages the list of movies. It adds, finds, updates and deletes movies, searches and
counts them, and uses a [Serializer] to save and load the movies.

@property serializer the serializer used to read and write the movies.
@constructor creates a movie service that uses the given [serializerType].
 */
class MovieService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType
    private var movies = ArrayList<Movie>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
    Adds a movie to the list and gives it the next free id.

    @param movie the movie to add.
     */
    fun addMovie(movie: Movie) {
        movie.id = getId()
        movies.add(movie)
    }

    /**
    Returns all the movies.

    @return the list of movies.
     */
    fun getMovies(): List<Movie> {
        return movies
    }

    /**
    Deletes the movie with the given id.

    @param id the id of the movie to delete.
    @return `true` if the movie was deleted, `false` if it was not found.
     */
    fun deleteMovie(id: Int): Boolean {
        return movies.removeIf { it.id == id }
    }

    /**
    Replaces the movie with the given id. The id of the movie stays the same.

    @param id the id of the movie to update.
    @param updated the new details of the movie.
    @return `true` if the movie was updated, `false` if it was not found.
     */
    fun updateMovie(id: Int, updated: Movie): Boolean {
        val index = movies.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            movies[index] = updated
            return true
        }
        return false
    }

    /**
    Finds the movie with the given id.

    @param id the id of the movie to find.
    @return the movie, or `null` if it was not found.
     */
    fun findMovie(id: Int): Movie? = movies.find { it.id == id }

    /**
    Loads the movies from the file. The next id is set to one more than the highest id loaded.
     */
    fun load() {
        val array = serializer.read(Array<Movie>::class.java)
        movies = array.toCollection(ArrayList())
        lastId = (movies.maxOfOrNull { it.id } ?: -1) + 1
    }

    /**
    Saves the movies to the file.
     */
    fun store() {
        serializer.write(movies)
    }

    /**
    Deletes the file the movies are saved in.

    @return `true` if the file was deleted, `false` if it was not found.
     */
    fun deleteSavedFile(): Boolean = serializer.delete()

    /**
    Searches the movies by title. The search ignores upper and lower case.

    @param title the text the title must contain.
    @return the movies whose title contains the text.
     */
    fun searchMoviesByTitle(title: String): List<Movie> =
        movies.filter { it.title.contains(title, ignoreCase = true) }

    /**
    Returns the movies of a genre. The search ignores upper and lower case.

    @param genre the genre to look for.
    @return the movies with that genre.
     */
    fun getMoviesByGenre(genre: String): List<Movie> =
        movies.filter { it.genre.equals(genre, ignoreCase = true) }

    /**
    Returns the movies released in a year.

    @param year the year to look for.
    @return the movies released in that year.
     */
    fun getMoviesByYear(year: Int): List<Movie> =
        movies.filter { it.year == year }

    /**
    Returns the number of movies.

    @return the number of movies.
     */
    fun numberOfMovies(): Int = movies.size

    /**
    Counts the movies for each genre. Genres are counted in lower case.

    @return a map from each genre to the number of movies with that genre.
     */
    fun getMovieCountByGenre(): Map<String, Int> =
        movies.groupingBy { it.genre.lowercase() }.eachCount()
}