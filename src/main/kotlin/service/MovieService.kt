package service

import model.Movie
import persistence.Serializer

/**
 * Keeps the list of movies in memory. It can add, find, update, delete, search and count
 * movies, and save and load them with a [Serializer].
 *
 * @property serializer used to read and write the movies
 */
class MovieService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var movies = ArrayList<Movie>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
     * Adds the movie and gives it the next free id.
     *
     * @param movie the movie to add
     */
    fun addMovie(movie: Movie) {
        movie.id = getId()
        movies.add(movie)
    }

    /**
     * Returns all the movies.
     *
     * @return the list of movies
     */
    fun getMovies(): List<Movie> = movies

    /**
     * Deletes the movie with this id.
     *
     * @param id the id of the movie to delete
     * @return true if the movie was deleted, false if there is no such movie
     */
    fun deleteMovie(id: Int): Boolean = movies.removeIf { it.id == id }

    /**
     * Replaces the movie with this id by [updated]. The id stays the same.
     *
     * @param id the id of the movie to update
     * @param updated the new details of the movie
     * @return true if the movie was updated, false if there is no such movie
     */
    fun updateMovie(
        id: Int,
        updated: Movie,
    ): Boolean {
        val index = movies.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            movies[index] = updated
            return true
        }
        return false
    }

    /**
     * Returns the movie with this id.
     *
     * @param id the id of the movie
     * @return the movie, or null if there is none
     */
    fun findMovie(id: Int): Movie? = movies.find { it.id == id }

    /** Reads the movies from the file. The next id is the highest loaded id plus one. */
    fun load() {
        val array = serializer.read(Array<Movie>::class.java)
        movies = array.toCollection(ArrayList())
        lastId = (movies.maxOfOrNull { it.id } ?: -1) + 1
    }

    /** Writes the movies to the file. */
    fun store() {
        serializer.write(movies)
    }

    /**
     * Deletes the file with the saved movies.
     *
     * @return true if the file was deleted, false if it does not exist
     */
    fun deleteSavedFile(): Boolean = serializer.delete()

    /**
     * Returns the movies whose title contains [title]. Upper and lower case do not matter.
     *
     * @param title the text the title must contain
     * @return the matching movies
     */
    fun searchMoviesByTitle(title: String): List<Movie> = movies.filter { it.title.contains(title, ignoreCase = true) }

    /**
     * Returns the movies with this genre. Upper and lower case do not matter.
     *
     * @param genre the genre to look for
     * @return the matching movies
     */
    fun getMoviesByGenre(genre: String): List<Movie> = movies.filter { it.genre.equals(genre, ignoreCase = true) }

    /**
     * Returns the movies that came out in this year.
     *
     * @param year the year to look for
     * @return the matching movies
     */
    fun getMoviesByYear(year: Int): List<Movie> = movies.filter { it.year == year }

    /**
     * Returns how many movies there are.
     *
     * @return the number of movies
     */
    fun numberOfMovies(): Int = movies.size

    /**
     * Counts the movies for each genre. The genre is changed to lower case first.
     *
     * @return a map from genre to number of movies
     */
    fun getMovieCountByGenre(): Map<String, Int> = movies.groupingBy { it.genre.lowercase() }.eachCount()
}
