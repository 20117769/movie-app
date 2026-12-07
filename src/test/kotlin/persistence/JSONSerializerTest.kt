package persistence

import model.Actor
import model.Movie
import model.Role
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import service.MovieService
import java.io.File

class JSONSerializerTest {
    private val file = File("test-serializer.json")
    private val serializer = JSONSerializer(file)

    @AfterEach
    fun tearDown() {
        file.delete()
    }

    @Test
    fun `writing and reading movies keeps the data`() {
        val movies = listOf(Movie(0, "Inception", 2010, "Sci-Fi", 148), Movie(1, "Home Alone", 1990, "Comedy", 103))
        serializer.write(movies)

        assertEquals(movies, serializer.read(Array<Movie>::class.java).toList())
    }

    @Test
    fun `writing and reading actors keeps the data`() {
        val actors = listOf(Actor(0, "Keanu Reeves", 1964, "Canadian"), Actor(1, "Cillian Murphy", 1976, "Irish"))
        serializer.write(actors)

        assertEquals(actors, serializer.read(Array<Actor>::class.java).toList())
    }

    @Test
    fun `writing and reading roles keeps the data`() {
        val roles = listOf(Role(0, 0, "Neo"), Role(0, 1, "Morpheus"))
        serializer.write(roles)

        assertEquals(roles, serializer.read(Array<Role>::class.java).toList())
    }

    @Test
    fun `writing and reading an empty list returns an empty array`() {
        serializer.write(emptyList<Movie>())

        assertEquals(0, serializer.read(Array<Movie>::class.java).size)
    }

    @Test
    fun `deleting an existing file returns true and removes the file`() {
        serializer.write(emptyList<Movie>())

        assertTrue(serializer.delete())
        assertFalse(file.exists())
    }

    @Test
    fun `deleting a file that does not exist returns false`() {
        assertFalse(serializer.delete())
    }

    @Test
    fun `reading a file that does not exist throws an exception`() {
        assertThrows(Exception::class.java) { serializer.read(Array<Movie>::class.java) }
    }

    @Test
    fun `a movie service saved to JSON and loaded again keeps its movies and next id`() {
        val storingMovies = MovieService(JSONSerializer(file))
        storingMovies.addMovie(Movie(0, "Inception", 2010, "Sci-Fi", 148))
        storingMovies.addMovie(Movie(0, "The Matrix", 1999, "Sci-Fi", 136))
        storingMovies.store()

        val loadedMovies = MovieService(JSONSerializer(file))
        loadedMovies.load()
        loadedMovies.addMovie(Movie(0, "John Wick", 2014, "Action", 101))

        assertEquals(storingMovies.getMovies(), loadedMovies.getMovies().take(2))
        assertEquals(2, loadedMovies.findMovie(2)?.id)
    }
}
