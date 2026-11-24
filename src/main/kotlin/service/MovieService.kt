package service

import model.Movie

class MovieService {

    private val movies = ArrayList<Movie>()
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
}