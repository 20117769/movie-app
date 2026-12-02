package service

import model.Movie
import persistence.Serializer

class MovieService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType
    private var movies = ArrayList<Movie>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    fun addMovie(movie: Movie) {
        movie.id = getId()
        movies.add(movie)
    }

    fun getMovies(): List<Movie> {
        return movies
    }

    fun deleteMovie(id: Int): Boolean {
        return movies.removeIf { it.id == id }
    }

    fun updateMovie(id: Int, updated: Movie): Boolean {
        val index = movies.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            movies[index] = updated
            return true
        }
        return false
    }

    fun findMovie(id: Int): Movie? = movies.find { it.id == id }

    fun load() {
        val array = serializer.read(Array<Movie>::class.java)
        movies = array.toCollection(ArrayList())
        lastId = (movies.maxOfOrNull { it.id } ?: -1) + 1
    }

    fun store() {
        serializer.write(movies)
    }

    fun deleteSavedFile(): Boolean = serializer.delete()

    fun searchMoviesByTitle(title: String): List<Movie> =
        movies.filter { it.title.contains(title, ignoreCase = true) }

    fun getMoviesByGenre(genre: String): List<Movie> =
        movies.filter { it.genre.equals(genre, ignoreCase = true) }

    fun getMoviesByYear(year: Int): List<Movie> =
        movies.filter { it.year == year }

    fun numberOfMovies(): Int = movies.size

    fun getMovieCountByGenre(): Map<String, Int> =
        movies.groupingBy { it.genre.lowercase() }.eachCount()
}