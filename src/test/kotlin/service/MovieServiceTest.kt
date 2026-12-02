package service

import model.Movie
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class MovieServiceTest {
    private lateinit var emptyMovieService: MovieService
    private lateinit var populatedMovieService: MovieService
    private lateinit var movie1: Movie
    private lateinit var movie2: Movie
    private lateinit var movie3: Movie
    private lateinit var movie4: Movie
    private lateinit var movie5: Movie

    @BeforeEach
    fun setUp() {
        movie1 = Movie(0, "Title1", 2001, "Drama", 101)
        movie2 = Movie(0, "Title2", 2002, "Comedy", 102)
        movie3 = Movie(0, "Title3", 2003, "Horror", 103)
        movie4 = Movie(0, "Title4", 2004, "Action", 104)
        movie5 = Movie(0, "Title5", 2005, "Drama", 105)

        emptyMovieService = MovieService(XMLSerializer(File("movies.xml")))
        populatedMovieService = MovieService(XMLSerializer(File("movies.xml")))

        populatedMovieService.addMovie(movie1)
        populatedMovieService.addMovie(movie2)
        populatedMovieService.addMovie(movie3)
        populatedMovieService.addMovie(movie4)
    }

    @Nested
    inner class AddMovies {
        @Test
        fun `add movie to an empty service increases size correctly`() {
            assertEquals(0, emptyMovieService.getMovies().size)
            emptyMovieService.addMovie(movie1)
            assertEquals(1, emptyMovieService.getMovies().size)
        }

        @Test
        fun `add movie to a populated service increases size correctly`() {
            assertEquals(4, populatedMovieService.getMovies().size)
            populatedMovieService.addMovie(movie5)
            assertEquals(5, populatedMovieService.getMovies().size)
        }

        @Test
        fun `add movie stores correct values`() {
            val retrieved = populatedMovieService.findMovie(0)
            assertEquals("Title1", retrieved?.title)
            assertEquals(2001, retrieved?.year)
            assertEquals("Drama", retrieved?.genre)
            assertEquals(101, retrieved?.durationMinutes)
        }

        @Test
        fun `ids remain unique after multiple inserts`() {
            assertEquals(0, movie1.id)
            assertEquals(1, movie2.id)
            assertEquals(2, movie3.id)
            assertEquals(3, movie4.id)
            populatedMovieService.addMovie(movie5)
            assertEquals(4, movie5.id)
        }
    }

    @Nested
    inner class GetMovies {
        @Test
        fun `getMovies returns an empty list when service is empty`() {
            assertTrue(emptyMovieService.getMovies().isEmpty())
        }

        @Test
        fun `getMovies returns all movies when service is populated`() {
            assertEquals(4, populatedMovieService.getMovies().size)
        }
    }

    @Nested
    inner class DeleteMovies {
        @Test
        fun `deleting an existing movie returns true`() {
            assertTrue(populatedMovieService.deleteMovie(0))
        }

        @Test
        fun `deleting a non-existing movie returns false`() {
            assertFalse(populatedMovieService.deleteMovie(4))
        }

        @Test
        fun `deleting from an empty service returns false`() {
            assertFalse(emptyMovieService.deleteMovie(0))
        }

        @Test
        fun `deleting an existing movie reduces the number of movies by one`() {
            populatedMovieService.deleteMovie(0)
            assertEquals(3, populatedMovieService.getMovies().size)
        }

        @Test
        fun `deleting an existing movie removes the correct movie`() {
            populatedMovieService.deleteMovie(0)
            assertNull(populatedMovieService.findMovie(0))
        }

        @Test
        fun `deleting an existing movie does not remove other movies`() {
            populatedMovieService.deleteMovie(0)
            assertNotNull(populatedMovieService.findMovie(1))
            assertNotNull(populatedMovieService.findMovie(2))
            assertNotNull(populatedMovieService.findMovie(3))
        }
    }

    @Nested
    inner class UpdateMovies {
        @Test
        fun `updating an existing movie returns true`() {
            val updated = Movie(0, "Updated Title", 2010, "Updated Genre", 110)
            assertTrue(populatedMovieService.updateMovie(0, updated))
        }

        @Test
        fun `updating a non-existing movie returns false`() {
            val updated = Movie(0, "Updated Title", 2010, "Updated Genre", 110)
            assertFalse(populatedMovieService.updateMovie(4, updated))
        }

        @Test
        fun `updating from an empty service returns false`() {
            val updated = Movie(0, "Updated Title", 2010, "Updated Genre", 110)
            assertFalse(emptyMovieService.updateMovie(0, updated))
        }

        @Test
        fun `updating an existing movie changes its stored values`() {
            val updated = Movie(0, "Updated Title", 2010, "Updated Genre", 110)
            populatedMovieService.updateMovie(1, updated)

            val retrieved = populatedMovieService.findMovie(1)
            assertEquals("Updated Title", retrieved?.title)
            assertEquals(2010, retrieved?.year)
            assertEquals("Updated Genre", retrieved?.genre)
            assertEquals(110, retrieved?.durationMinutes)
        }

        @Test
        fun `updating an existing movie does not change the number of movies`() {
            val sizeBefore = populatedMovieService.getMovies().size
            val updated = Movie(0, "Updated Title", 2010, "Updated Genre", 110)
            populatedMovieService.updateMovie(1, updated)
            assertEquals(sizeBefore, populatedMovieService.getMovies().size)
        }

        @Test
        fun `updating an existing movie preserves its id`() {
            val updated = Movie(67, "Updated Title", 2010, "Updated Genre", 110)
            populatedMovieService.updateMovie(1, updated)
            assertEquals(1, populatedMovieService.findMovie(1)?.id)
            assertNull(populatedMovieService.findMovie(67))
        }
    }

    @Nested
    inner class FindMovie {
        @Test
        fun `finding an existing movie returns it`() {
            assertEquals(movie2, populatedMovieService.findMovie(1))
        }

        @Test
        fun `finding a non-existing id returns null`() {
            assertNull(populatedMovieService.findMovie(99))
        }

        @Test
        fun `finding in an empty service returns null`() {
            assertNull(emptyMovieService.findMovie(0))
        }

        @Test
        fun `finding a deleted movie returns null`() {
            populatedMovieService.deleteMovie(2)
            assertNull(populatedMovieService.findMovie(2))
        }
    }

    @Nested
    inner class SearchMethods {
        @Test
        fun `searching by title finds the movie`() {
            val result = populatedMovieService.searchMoviesByTitle("Title2")
            assertEquals(listOf(movie2), result)
        }

        @Test
        fun `searching by title ignores case`() {
            val result = populatedMovieService.searchMoviesByTitle("title3")
            assertEquals(listOf(movie3), result)
        }

        @Test
        fun `searching by part of a title finds all matching movies`() {
            assertEquals(4, populatedMovieService.searchMoviesByTitle("itle").size)
        }

        @Test
        fun `searching by title with no match returns an empty list`() {
            assertTrue(populatedMovieService.searchMoviesByTitle("zzz").isEmpty())
        }

        @Test
        fun `searching by title in an empty service returns an empty list`() {
            assertTrue(emptyMovieService.searchMoviesByTitle("Title").isEmpty())
        }

        @Test
        fun `filtering by genre returns all movies of that genre`() {
            populatedMovieService.addMovie(movie5)
            val result = populatedMovieService.getMoviesByGenre("Drama")
            assertEquals(listOf(movie1, movie5), result)
        }

        @Test
        fun `filtering by genre ignores case`() {
            assertEquals(listOf(movie1), populatedMovieService.getMoviesByGenre("drama"))
        }

        @Test
        fun `filtering by a genre with no movies returns an empty list`() {
            assertTrue(populatedMovieService.getMoviesByGenre("Western").isEmpty())
        }

        @Test
        fun `filtering by year returns the movie of that year`() {
            assertEquals(listOf(movie3), populatedMovieService.getMoviesByYear(2003))
        }

        @Test
        fun `filtering by a year with no movies returns an empty list`() {
            assertTrue(populatedMovieService.getMoviesByYear(1999).isEmpty())
        }

        @Test
        fun `filtering in an empty service returns an empty list`() {
            assertTrue(emptyMovieService.getMoviesByGenre("Drama").isEmpty())
            assertTrue(emptyMovieService.getMoviesByYear(2001).isEmpty())
        }
    }

    @Nested
    inner class ReportMethods {
        @Test
        fun `number of movies is 0 for an empty service`() {
            assertEquals(0, emptyMovieService.numberOfMovies())
        }

        @Test
        fun `number of movies counts all movies`() {
            assertEquals(4, populatedMovieService.numberOfMovies())
        }

        @Test
        fun `genre counts are empty for an empty service`() {
            assertTrue(emptyMovieService.getMovieCountByGenre().isEmpty())
        }

        @Test
        fun `genre counts show one movie for each genre`() {
            val counts = populatedMovieService.getMovieCountByGenre()
            assertEquals(4, counts.size)
            assertEquals(1, counts["drama"])
        }

        @Test
        fun `genre counts add up movies of the same genre`() {
            populatedMovieService.addMovie(movie5)
            assertEquals(2, populatedMovieService.getMovieCountByGenre()["drama"])
        }

        @Test
        fun `genre counts ignore case`() {
            populatedMovieService.addMovie(Movie(0, "Title6", 2006, "DRAMA", 106))
            assertEquals(2, populatedMovieService.getMovieCountByGenre()["drama"])
        }
    }

    @Nested
    inner class DeleteSavedFile {
        @Test
        fun `deleting the saved file returns true and removes the file`() {
            val service = MovieService(XMLSerializer(File("test-movies-delete.xml")))
            service.addMovie(movie1)
            service.store()
            assertTrue(File("test-movies-delete.xml").exists())

            assertTrue(service.deleteSavedFile())
            assertFalse(File("test-movies-delete.xml").exists())
        }

        @Test
        fun `deleting when there is no saved file returns false`() {
            val service = MovieService(XMLSerializer(File("test-movies-missing.xml")))
            assertFalse(service.deleteSavedFile())
        }

        @Test
        fun `loading after the saved file is deleted throws an exception`() {
            val service = MovieService(XMLSerializer(File("test-movies-delete.xml")))
            service.addMovie(movie1)
            service.store()
            service.deleteSavedFile()

            assertThrows(Exception::class.java) { service.load() }
        }
    }

    @Nested
    inner class PersistenceTests {
        @Test
        fun `saving and loading an empty collection in XML doesn't crash app`() {
            val storingMovies = MovieService(XMLSerializer(File("test-movies.xml")))
            storingMovies.store()

            val loadedMovies = MovieService(XMLSerializer(File("test-movies.xml")))
            loadedMovies.load()

            assertEquals(0, storingMovies.getMovies().size)
            assertEquals(0, loadedMovies.getMovies().size)
        }

        @Test
        fun `saving movies to XML and then loading them doesn't lose data`() {
            val storingMovies = MovieService(XMLSerializer(File("test-movies.xml")))
            storingMovies.addMovie(movie1)
            storingMovies.addMovie(movie2)
            storingMovies.addMovie(movie3)
            storingMovies.store()

            val loadedMovies = MovieService(XMLSerializer(File("test-movies.xml")))
            loadedMovies.load()

            assertEquals(3, storingMovies.getMovies().size)
            assertEquals(3, loadedMovies.getMovies().size)
            assertEquals(storingMovies.findMovie(0), loadedMovies.findMovie(0))
            assertEquals(storingMovies.findMovie(1), loadedMovies.findMovie(1))
            assertEquals(storingMovies.findMovie(2), loadedMovies.findMovie(2))
        }

        @Test
        fun `a movie added after loading gets an id after the highest loaded id`() {
            val storingMovies = MovieService(XMLSerializer(File("test-movies.xml")))
            storingMovies.addMovie(movie1)
            storingMovies.addMovie(movie2)
            storingMovies.store()

            val loadedMovies = MovieService(XMLSerializer(File("test-movies.xml")))
            loadedMovies.load()
            loadedMovies.addMovie(movie5)

            assertEquals(2, movie5.id)
            assertEquals(3, loadedMovies.getMovies().size)
        }
    }
}
