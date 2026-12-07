package service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class RoleServiceTest {
    private lateinit var emptyRoleService: RoleService
    private lateinit var populatedRoleService: RoleService

    @BeforeEach
    fun setUp() {
        emptyRoleService = RoleService(XMLSerializer(File("roles.xml")))
        populatedRoleService = RoleService(XMLSerializer(File("roles.xml")))

        populatedRoleService.addRole(0, 0, "Char1")
        populatedRoleService.addRole(0, 1, "Char2")
        populatedRoleService.addRole(1, 0, "Char3")
        populatedRoleService.addRole(2, 2, "Char4")
    }

    @Nested
    inner class AddRoles {
        @Test
        fun `adding a role to an empty service returns true`() {
            assertTrue(emptyRoleService.addRole(0, 0, "Char1"))
        }

        @Test
        fun `adding a role to an empty service stores it`() {
            emptyRoleService.addRole(0, 0, "Char1")
            assertEquals(1, emptyRoleService.getRolesForMovie(0).size)
        }

        @Test
        fun `adding a role to a populated service increases the number of roles`() {
            assertEquals(2, populatedRoleService.getRolesForMovie(0).size)
            populatedRoleService.addRole(0, 2, "Char5")
            assertEquals(3, populatedRoleService.getRolesForMovie(0).size)
        }

        @Test
        fun `adding a duplicate role returns false`() {
            assertFalse(populatedRoleService.addRole(0, 0, "Other"))
        }

        @Test
        fun `adding a duplicate role does not add it`() {
            populatedRoleService.addRole(0, 0, "Other")
            assertEquals(2, populatedRoleService.getRolesForMovie(0).size)
        }

        @Test
        fun `adding a duplicate role keeps the original character name`() {
            populatedRoleService.addRole(0, 0, "Other")
            val role = populatedRoleService.getRolesForMovie(0).first { it.actorId == 0 }
            assertEquals("Char1", role.characterName)
        }

        @Test
        fun `the same actor can be added to a different movie`() {
            assertTrue(populatedRoleService.addRole(3, 0, "Char5"))
        }

        @Test
        fun `the same movie can have a different actor`() {
            assertTrue(populatedRoleService.addRole(1, 1, "Char5"))
        }

        @Test
        fun `adding a role stores correct values`() {
            val role = populatedRoleService.getRolesForMovie(1).first()
            assertEquals(1, role.movieId)
            assertEquals(0, role.actorId)
            assertEquals("Char3", role.characterName)
        }
    }

    @Nested
    inner class UpdateRoles {
        @Test
        fun `updating an existing role returns true`() {
            assertTrue(populatedRoleService.updateRole(0, 0, "New name"))
        }

        @Test
        fun `updating an existing role changes the character name`() {
            populatedRoleService.updateRole(0, 0, "New name")
            val role = populatedRoleService.getRolesForMovie(0).first { it.actorId == 0 }
            assertEquals("New name", role.characterName)
        }

        @Test
        fun `updating a role that does not exist returns false`() {
            assertFalse(populatedRoleService.updateRole(5, 5, "New name"))
        }

        @Test
        fun `updating a role in an empty service returns false`() {
            assertFalse(emptyRoleService.updateRole(0, 0, "New name"))
        }

        @Test
        fun `updating a role does not change the other roles`() {
            populatedRoleService.updateRole(0, 0, "New name")
            assertEquals("Char2", populatedRoleService.getRolesForMovie(0).first { it.actorId == 1 }.characterName)
            assertEquals("Char3", populatedRoleService.getRolesForMovie(1).first().characterName)
        }

        @Test
        fun `updating a role does not change the number of roles`() {
            populatedRoleService.updateRole(0, 0, "New name")
            assertEquals(4, populatedRoleService.numberOfRoles())
        }
    }

    @Nested
    inner class RemoveRoles {
        @Test
        fun `removing an existing role returns true`() {
            assertTrue(populatedRoleService.removeRole(0, 0))
        }

        @Test
        fun `removing a non-existing role returns false`() {
            assertFalse(populatedRoleService.removeRole(5, 5))
        }

        @Test
        fun `removing a role with a wrong actor for an existing movie returns false`() {
            assertFalse(populatedRoleService.removeRole(1, 1))
        }

        @Test
        fun `removing from an empty service returns false`() {
            assertFalse(emptyRoleService.removeRole(0, 0))
        }

        @Test
        fun `removing an existing role reduces the number of roles by one`() {
            populatedRoleService.removeRole(0, 0)
            assertEquals(1, populatedRoleService.getRolesForMovie(0).size)
        }

        @Test
        fun `removing an existing role removes the correct role`() {
            populatedRoleService.removeRole(0, 0)
            assertFalse(populatedRoleService.getRolesForMovie(0).any { it.actorId == 0 })
        }

        @Test
        fun `removing an existing role does not remove other roles`() {
            populatedRoleService.removeRole(0, 0)
            assertTrue(populatedRoleService.getRolesForMovie(0).any { it.actorId == 1 })
            assertEquals(1, populatedRoleService.getRolesForMovie(1).size)
            assertEquals(1, populatedRoleService.getRolesForMovie(2).size)
        }

        @Test
        fun `a removed role can be added again`() {
            populatedRoleService.removeRole(0, 0)
            assertTrue(populatedRoleService.addRole(0, 0, "New"))
        }
    }

    @Nested
    inner class RemoveRolesForMovie {
        @Test
        fun `removing the roles of a movie returns how many were removed`() {
            assertEquals(2, populatedRoleService.removeRolesForMovie(0))
            assertEquals(1, populatedRoleService.removeRolesForMovie(1))
        }

        @Test
        fun `removing the roles of a movie without roles returns zero`() {
            assertEquals(0, populatedRoleService.removeRolesForMovie(9))
        }

        @Test
        fun `removing the roles of a movie from an empty service returns zero`() {
            assertEquals(0, emptyRoleService.removeRolesForMovie(0))
        }

        @Test
        fun `removing the roles of a movie leaves it with no roles`() {
            populatedRoleService.removeRolesForMovie(0)
            assertTrue(populatedRoleService.getRolesForMovie(0).isEmpty())
        }

        @Test
        fun `removing the roles of a movie does not remove the roles of other movies`() {
            populatedRoleService.removeRolesForMovie(0)
            assertEquals(1, populatedRoleService.getRolesForMovie(1).size)
            assertEquals(1, populatedRoleService.getRolesForMovie(2).size)
        }

        @Test
        fun `removing the roles of a movie removes them from the actors too`() {
            populatedRoleService.removeRolesForMovie(0)
            assertEquals(1, populatedRoleService.getRolesForActor(0).size)
            assertTrue(populatedRoleService.getRolesForActor(1).isEmpty())
        }
    }

    @Nested
    inner class RemoveRolesForActor {
        @Test
        fun `removing the roles of an actor returns how many were removed`() {
            assertEquals(2, populatedRoleService.removeRolesForActor(0))
            assertEquals(1, populatedRoleService.removeRolesForActor(1))
        }

        @Test
        fun `removing the roles of an actor without roles returns zero`() {
            assertEquals(0, populatedRoleService.removeRolesForActor(9))
        }

        @Test
        fun `removing the roles of an actor from an empty service returns zero`() {
            assertEquals(0, emptyRoleService.removeRolesForActor(0))
        }

        @Test
        fun `removing the roles of an actor leaves the actor with no roles`() {
            populatedRoleService.removeRolesForActor(0)
            assertTrue(populatedRoleService.getRolesForActor(0).isEmpty())
        }

        @Test
        fun `removing the roles of an actor does not remove the roles of other actors`() {
            populatedRoleService.removeRolesForActor(0)
            assertEquals(1, populatedRoleService.getRolesForActor(1).size)
            assertEquals(1, populatedRoleService.getRolesForActor(2).size)
        }

        @Test
        fun `removing the roles of an actor removes them from the movies too`() {
            populatedRoleService.removeRolesForActor(0)
            assertEquals(1, populatedRoleService.getRolesForMovie(0).size)
            assertTrue(populatedRoleService.getRolesForMovie(1).isEmpty())
        }
    }

    @Nested
    inner class GetRolesForMovie {
        @Test
        fun `an empty service returns an empty list`() {
            assertTrue(emptyRoleService.getRolesForMovie(0).isEmpty())
        }

        @Test
        fun `a movie with roles returns all of its roles`() {
            assertEquals(2, populatedRoleService.getRolesForMovie(0).size)
        }

        @Test
        fun `a movie without roles returns an empty list`() {
            assertTrue(populatedRoleService.getRolesForMovie(9).isEmpty())
        }

        @Test
        fun `only roles of the requested movie are returned`() {
            assertTrue(populatedRoleService.getRolesForMovie(0).all { it.movieId == 0 })
        }
    }

    @Nested
    inner class GetRolesForActor {
        @Test
        fun `an empty service returns an empty list`() {
            assertTrue(emptyRoleService.getRolesForActor(0).isEmpty())
        }

        @Test
        fun `an actor with roles returns all of their roles`() {
            assertEquals(2, populatedRoleService.getRolesForActor(0).size)
        }

        @Test
        fun `an actor without roles returns an empty list`() {
            assertTrue(populatedRoleService.getRolesForActor(9).isEmpty())
        }

        @Test
        fun `only roles of the requested actor are returned`() {
            assertTrue(populatedRoleService.getRolesForActor(0).all { it.actorId == 0 })
        }
    }

    @Nested
    inner class SearchMethods {
        @Test
        fun `searching by character name finds the role`() {
            val result = populatedRoleService.searchRolesByCharacterName("Char2")
            assertEquals(1, result.size)
            assertEquals("Char2", result[0].characterName)
        }

        @Test
        fun `searching by character name ignores case`() {
            val result = populatedRoleService.searchRolesByCharacterName("char3")
            assertEquals(1, result.size)
            assertEquals("Char3", result[0].characterName)
        }

        @Test
        fun `searching by part of a character name finds all matching roles`() {
            assertEquals(4, populatedRoleService.searchRolesByCharacterName("Char").size)
        }

        @Test
        fun `searching by character name with no match returns an empty list`() {
            assertTrue(populatedRoleService.searchRolesByCharacterName("zzz").isEmpty())
        }

        @Test
        fun `searching by character name in an empty service returns an empty list`() {
            assertTrue(emptyRoleService.searchRolesByCharacterName("Char").isEmpty())
        }
    }

    @Nested
    inner class ReportMethods {
        @Test
        fun `number of roles is 0 for an empty service`() {
            assertEquals(0, emptyRoleService.numberOfRoles())
        }

        @Test
        fun `number of roles counts all roles`() {
            assertEquals(4, populatedRoleService.numberOfRoles())
        }

        @Test
        fun `role counts are empty for an empty service`() {
            assertTrue(emptyRoleService.getRoleCountByActor().isEmpty())
        }

        @Test
        fun `role counts list actors by number of roles`() {
            assertEquals(listOf(Pair(0, 2), Pair(1, 1), Pair(2, 1)), populatedRoleService.getRoleCountByActor())
        }

        @Test
        fun `the actor with the most roles comes first`() {
            populatedRoleService.addRole(1, 2, "Char5")
            populatedRoleService.addRole(3, 2, "Char6")
            assertEquals(Pair(2, 3), populatedRoleService.getRoleCountByActor()[0])
        }
    }

    @Nested
    inner class DeleteSavedFile {
        @Test
        fun `deleting the saved file returns true and removes the file`() {
            val service = RoleService(XMLSerializer(File("test-roles-delete.xml")))
            service.addRole(0, 0, "Char1")
            service.store()
            assertTrue(File("test-roles-delete.xml").exists())

            assertTrue(service.deleteSavedFile())
            assertFalse(File("test-roles-delete.xml").exists())
        }

        @Test
        fun `deleting when there is no saved file returns false`() {
            val service = RoleService(XMLSerializer(File("test-roles-missing.xml")))
            assertFalse(service.deleteSavedFile())
        }

        @Test
        fun `loading after the saved file is deleted throws an exception`() {
            val service = RoleService(XMLSerializer(File("test-roles-delete.xml")))
            service.addRole(0, 0, "Char1")
            service.store()
            service.deleteSavedFile()

            assertThrows(Exception::class.java) { service.load() }
        }
    }

    @Nested
    inner class PersistenceTests {
        @Test
        fun `saving and loading an empty collection in XML doesn't crash app`() {
            val storingRoles = RoleService(XMLSerializer(File("test-roles.xml")))
            storingRoles.store()

            val loadedRoles = RoleService(XMLSerializer(File("test-roles.xml")))
            loadedRoles.load()

            assertEquals(0, storingRoles.getRolesForMovie(0).size)
            assertEquals(0, loadedRoles.getRolesForMovie(0).size)
        }

        @Test
        fun `saving roles to XML and then loading them doesn't lose data`() {
            val storingRoles = RoleService(XMLSerializer(File("test-roles.xml")))
            storingRoles.addRole(0, 0, "Char1")
            storingRoles.addRole(0, 1, "Char2")
            storingRoles.addRole(1, 0, "Char3")
            storingRoles.store()

            val loadedRoles = RoleService(XMLSerializer(File("test-roles.xml")))
            loadedRoles.load()

            assertEquals(2, loadedRoles.getRolesForMovie(0).size)
            assertEquals(1, loadedRoles.getRolesForMovie(1).size)
            assertEquals(storingRoles.getRolesForMovie(0), loadedRoles.getRolesForMovie(0))
            assertEquals(storingRoles.getRolesForMovie(1), loadedRoles.getRolesForMovie(1))
            assertEquals(storingRoles.getRolesForActor(0), loadedRoles.getRolesForActor(0))
        }

        @Test
        fun `a loaded role still blocks adding the same actor to the same movie`() {
            val storingRoles = RoleService(XMLSerializer(File("test-roles.xml")))
            storingRoles.addRole(0, 0, "Char1")
            storingRoles.store()

            val loadedRoles = RoleService(XMLSerializer(File("test-roles.xml")))
            loadedRoles.load()

            assertFalse(loadedRoles.addRole(0, 0, "Other"))
            assertEquals(1, loadedRoles.getRolesForMovie(0).size)
        }
    }
}
