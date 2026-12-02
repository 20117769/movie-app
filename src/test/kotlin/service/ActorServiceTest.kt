package service

import model.Actor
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

class ActorServiceTest {
    private lateinit var emptyActorService: ActorService
    private lateinit var populatedActorService: ActorService
    private lateinit var actor1: Actor
    private lateinit var actor2: Actor
    private lateinit var actor3: Actor
    private lateinit var actor4: Actor
    private lateinit var actor5: Actor

    @BeforeEach
    fun setUp() {
        actor1 = Actor(0, "Name1", 1971, "Irish")
        actor2 = Actor(0, "Name2", 1982, "French")
        actor3 = Actor(0, "Name3", 1963, "Spanish")
        actor4 = Actor(0, "Name4", 1994, "Polish")
        actor5 = Actor(0, "Name5", 1975, "Irish")

        emptyActorService = ActorService(XMLSerializer(File("actors.xml")))
        populatedActorService = ActorService(XMLSerializer(File("actors.xml")))

        populatedActorService.addActor(actor1)
        populatedActorService.addActor(actor2)
        populatedActorService.addActor(actor3)
        populatedActorService.addActor(actor4)
    }

    @Nested
    inner class AddActors {
        @Test
        fun `add actor to an empty service increases size correctly`() {
            assertEquals(0, emptyActorService.getActors().size)
            emptyActorService.addActor(actor1)
            assertEquals(1, emptyActorService.getActors().size)
        }

        @Test
        fun `add actor to a populated service increases size correctly`() {
            assertEquals(4, populatedActorService.getActors().size)
            populatedActorService.addActor(actor5)
            assertEquals(5, populatedActorService.getActors().size)
        }

        @Test
        fun `add actor stores correct values`() {
            val retrieved = populatedActorService.findActor(0)
            assertEquals("Name1", retrieved?.name)
            assertEquals(1971, retrieved?.birthYear)
            assertEquals("Irish", retrieved?.nationality)
        }

        @Test
        fun `ids remain unique after multiple inserts`() {
            assertEquals(0, actor1.id)
            assertEquals(1, actor2.id)
            assertEquals(2, actor3.id)
            assertEquals(3, actor4.id)
            populatedActorService.addActor(actor5)
            assertEquals(4, actor5.id)
        }
    }

    @Nested
    inner class GetActors {
        @Test
        fun `getActors returns an empty list when service is empty`() {
            assertTrue(emptyActorService.getActors().isEmpty())
        }

        @Test
        fun `getActors returns all actors when service is populated`() {
            assertEquals(4, populatedActorService.getActors().size)
        }
    }

    @Nested
    inner class DeleteActors {
        @Test
        fun `deleting an existing actor returns true`() {
            assertTrue(populatedActorService.deleteActor(0))
        }

        @Test
        fun `deleting a non-existing actor returns false`() {
            assertFalse(populatedActorService.deleteActor(4))
        }

        @Test
        fun `deleting from an empty service returns false`() {
            assertFalse(emptyActorService.deleteActor(0))
        }

        @Test
        fun `deleting an existing actor reduces the number of actors by one`() {
            populatedActorService.deleteActor(0)
            assertEquals(3, populatedActorService.getActors().size)
        }

        @Test
        fun `deleting an existing actor removes the correct actor`() {
            populatedActorService.deleteActor(0)
            assertNull(populatedActorService.findActor(0))
        }

        @Test
        fun `deleting an existing actor does not remove other actors`() {
            populatedActorService.deleteActor(0)
            assertNotNull(populatedActorService.findActor(1))
            assertNotNull(populatedActorService.findActor(2))
            assertNotNull(populatedActorService.findActor(3))
        }
    }

    @Nested
    inner class UpdateActors {
        @Test
        fun `updating an existing actor returns true`() {
            val updated = Actor(0, "Updated Name", 1990, "Updated Nationality")
            assertTrue(populatedActorService.updateActor(0, updated))
        }

        @Test
        fun `updating a non-existing actor returns false`() {
            val updated = Actor(0, "Updated Name", 1990, "Updated Nationality")
            assertFalse(populatedActorService.updateActor(4, updated))
        }

        @Test
        fun `updating from an empty service returns false`() {
            val updated = Actor(0, "Updated Name", 1990, "Updated Nationality")
            assertFalse(emptyActorService.updateActor(0, updated))
        }

        @Test
        fun `updating an existing actor changes its stored values`() {
            val updated = Actor(0, "Updated Name", 1990, "Updated Nationality")
            populatedActorService.updateActor(1, updated)

            val retrieved = populatedActorService.findActor(1)
            assertEquals("Updated Name", retrieved?.name)
            assertEquals(1990, retrieved?.birthYear)
            assertEquals("Updated Nationality", retrieved?.nationality)
        }

        @Test
        fun `updating an existing actor does not change the number of actors`() {
            val sizeBefore = populatedActorService.getActors().size
            val updated = Actor(0, "Updated Name", 1990, "Updated Nationality")
            populatedActorService.updateActor(1, updated)
            assertEquals(sizeBefore, populatedActorService.getActors().size)
        }

        @Test
        fun `updating an existing actor preserves its id`() {
            val updated = Actor(67, "Updated Name", 1990, "Updated Nationality")
            populatedActorService.updateActor(1, updated)
            assertEquals(1, populatedActorService.findActor(1)?.id)
            assertNull(populatedActorService.findActor(67))
        }
    }

    @Nested
    inner class FindActor {
        @Test
        fun `finding an existing actor returns it`() {
            assertEquals(actor2, populatedActorService.findActor(1))
        }

        @Test
        fun `finding a non-existing id returns null`() {
            assertNull(populatedActorService.findActor(99))
        }

        @Test
        fun `finding in an empty service returns null`() {
            assertNull(emptyActorService.findActor(0))
        }

        @Test
        fun `finding a deleted actor returns null`() {
            populatedActorService.deleteActor(2)
            assertNull(populatedActorService.findActor(2))
        }
    }

    @Nested
    inner class SearchMethods {
        @Test
        fun `searching by name finds the actor`() {
            val result = populatedActorService.searchActorsByName("Name2")
            assertEquals(listOf(actor2), result)
        }

        @Test
        fun `searching by name ignores case`() {
            val result = populatedActorService.searchActorsByName("name3")
            assertEquals(listOf(actor3), result)
        }

        @Test
        fun `searching by part of a name finds all matching actors`() {
            assertEquals(4, populatedActorService.searchActorsByName("ame").size)
        }

        @Test
        fun `searching by name with no match returns an empty list`() {
            assertTrue(populatedActorService.searchActorsByName("zzz").isEmpty())
        }

        @Test
        fun `searching by name in an empty service returns an empty list`() {
            assertTrue(emptyActorService.searchActorsByName("Name").isEmpty())
        }

        @Test
        fun `filtering by nationality returns all actors of that nationality`() {
            populatedActorService.addActor(actor5)
            val result = populatedActorService.getActorsByNationality("Irish")
            assertEquals(listOf(actor1, actor5), result)
        }

        @Test
        fun `filtering by nationality ignores case`() {
            assertEquals(listOf(actor1), populatedActorService.getActorsByNationality("irish"))
        }

        @Test
        fun `filtering by a nationality with no actors returns an empty list`() {
            assertTrue(populatedActorService.getActorsByNationality("Martian").isEmpty())
        }

        @Test
        fun `filtering by nationality in an empty service returns an empty list`() {
            assertTrue(emptyActorService.getActorsByNationality("Irish").isEmpty())
        }
    }

    @Nested
    inner class ReportMethods {
        @Test
        fun `number of actors is 0 for an empty service`() {
            assertEquals(0, emptyActorService.numberOfActors())
        }

        @Test
        fun `number of actors counts all actors`() {
            assertEquals(4, populatedActorService.numberOfActors())
        }

        @Test
        fun `nationality counts are empty for an empty service`() {
            assertTrue(emptyActorService.getActorCountByNationality().isEmpty())
        }

        @Test
        fun `nationality counts show one actor for each nationality`() {
            val counts = populatedActorService.getActorCountByNationality()
            assertEquals(4, counts.size)
            assertEquals(1, counts["irish"])
        }

        @Test
        fun `nationality counts add up actors of the same nationality`() {
            populatedActorService.addActor(actor5)
            assertEquals(2, populatedActorService.getActorCountByNationality()["irish"])
        }

        @Test
        fun `nationality counts ignore case`() {
            populatedActorService.addActor(Actor(0, "Name6", 1976, "IRISH"))
            assertEquals(2, populatedActorService.getActorCountByNationality()["irish"])
        }
    }

    @Nested
    inner class DeleteSavedFile {
        @Test
        fun `deleting the saved file returns true and removes the file`() {
            val service = ActorService(XMLSerializer(File("test-actors-delete.xml")))
            service.addActor(actor1)
            service.store()
            assertTrue(File("test-actors-delete.xml").exists())

            assertTrue(service.deleteSavedFile())
            assertFalse(File("test-actors-delete.xml").exists())
        }

        @Test
        fun `deleting when there is no saved file returns false`() {
            val service = ActorService(XMLSerializer(File("test-actors-missing.xml")))
            assertFalse(service.deleteSavedFile())
        }

        @Test
        fun `loading after the saved file is deleted throws an exception`() {
            val service = ActorService(XMLSerializer(File("test-actors-delete.xml")))
            service.addActor(actor1)
            service.store()
            service.deleteSavedFile()

            assertThrows(Exception::class.java) { service.load() }
        }
    }

    @Nested
    inner class PersistenceTests {
        @Test
        fun `saving and loading an empty collection in XML doesn't crash app`() {
            val storingActors = ActorService(XMLSerializer(File("test-actors.xml")))
            storingActors.store()

            val loadedActors = ActorService(XMLSerializer(File("test-actors.xml")))
            loadedActors.load()

            assertEquals(0, storingActors.getActors().size)
            assertEquals(0, loadedActors.getActors().size)
        }

        @Test
        fun `saving actors to XML and then loading them doesn't lose data`() {
            val storingActors = ActorService(XMLSerializer(File("test-actors.xml")))
            storingActors.addActor(actor1)
            storingActors.addActor(actor2)
            storingActors.addActor(actor3)
            storingActors.store()

            val loadedActors = ActorService(XMLSerializer(File("test-actors.xml")))
            loadedActors.load()

            assertEquals(3, storingActors.getActors().size)
            assertEquals(3, loadedActors.getActors().size)
            assertEquals(storingActors.findActor(0), loadedActors.findActor(0))
            assertEquals(storingActors.findActor(1), loadedActors.findActor(1))
            assertEquals(storingActors.findActor(2), loadedActors.findActor(2))
        }

        @Test
        fun `an actor added after loading gets an id after the highest loaded id`() {
            val storingActors = ActorService(XMLSerializer(File("test-actors.xml")))
            storingActors.addActor(actor1)
            storingActors.addActor(actor2)
            storingActors.store()

            val loadedActors = ActorService(XMLSerializer(File("test-actors.xml")))
            loadedActors.load()
            loadedActors.addActor(actor5)

            assertEquals(2, actor5.id)
            assertEquals(3, loadedActors.getActors().size)
        }
    }
}
