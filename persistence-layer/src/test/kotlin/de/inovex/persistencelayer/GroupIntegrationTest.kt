package de.inovex.persistencelayer

import com.jayway.jsonpath.JsonPath
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Integration tests for Group API endpoints with R2DBC persistence.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GroupIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Test
    fun `POST api groups should create group with R2DBC and return 201 Created`() {
        val requestBody = """
            {
                "name": "R2DBC Test Group ${System.currentTimeMillis()}",
                "description": "Test group with R2DBC",
                "color": "#6366F1"
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                assertTrue(JsonPath.read<String>(json, "$.name").startsWith("R2DBC Test Group"))
                assertEquals("Test group with R2DBC", JsonPath.read(json, "$.description"))
                assertEquals("#6366F1", JsonPath.read(json, "$.color"))
                assertEquals(0, JsonPath.read<Int>(json, "$.taskCount"))
                assertNotNull(JsonPath.read<Int>(json, "$.id"))
            }
    }

    @Test
    fun `GET api groups should return all groups including seed data`() {
        webTestClient
            .get()
            .uri("/api/groups")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                val groups: List<Any> = JsonPath.read(json, "$")
                assertTrue(groups.isNotEmpty())

                val names: List<String> = JsonPath.read(json, "$[*].name")
                assertTrue(names.contains("Work") || names.contains("Personal"))
            }
    }

    @Test
    fun `GET api groups id should return group by ID with task count`() {
        // Group 1 is "Work" from seed data with tasks
        webTestClient
            .get()
            .uri("/api/groups/1")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                assertEquals(1, JsonPath.read(json, "$.id"))
                assertEquals("Work", JsonPath.read(json, "$.name"))
                assertTrue(JsonPath.read<Int>(json, "$.taskCount") >= 0)
            }
    }

    @Test
    fun `GET api groups id should return 404 for non-existent group`() {
        webTestClient
            .get()
            .uri("/api/groups/999999")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `PUT api groups id should update group in database`() {
        // Create a group to update
        val createBody = """
            {
                "name": "Update Test Group ${System.currentTimeMillis()}",
                "description": "Original description"
            }
        """.trimIndent()

        val response = webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(createBody)
            .exchange()
            .expectStatus().isCreated
            .expectBody<String>()
            .returnResult()
            .responseBody

        val groupId: Int = JsonPath.read(response, "$.id")

        // Update the group
        val updateBody = """
            {
                "description": "Updated via R2DBC",
                "color": "#EF4444"
            }
        """.trimIndent()

        webTestClient
            .put()
            .uri("/api/groups/$groupId")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updateBody)
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                assertEquals("Updated via R2DBC", JsonPath.read(json, "$.description"))
                assertEquals("#EF4444", JsonPath.read(json, "$.color"))
            }
    }

    @Test
    fun `PUT api groups id should return 404 for non-existent group`() {
        val updateBody = """
            {
                "name": "Should Not Update"
            }
        """.trimIndent()

        webTestClient
            .put()
            .uri("/api/groups/999999")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updateBody)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `DELETE api groups id should delete group from database and return 204`() {
        // Create a group to delete
        val createBody = """
            {
                "name": "Delete Test Group ${System.currentTimeMillis()}"
            }
        """.trimIndent()

        val response = webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(createBody)
            .exchange()
            .expectStatus().isCreated
            .expectBody<String>()
            .returnResult()
            .responseBody

        val groupId: Int = JsonPath.read(response, "$.id")

        // Delete the group
        webTestClient
            .delete()
            .uri("/api/groups/$groupId")
            .exchange()
            .expectStatus().isNoContent

        // Verify it's gone
        webTestClient
            .get()
            .uri("/api/groups/$groupId")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `DELETE api groups id should return 404 for non-existent group`() {
        webTestClient
            .delete()
            .uri("/api/groups/999999")
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `POST api groups should fail with duplicate name`() {
        val uniqueName = "Unique R2DBC Group ${System.currentTimeMillis()}"

        // Create the first group
        val createBody = """
            {
                "name": "$uniqueName"
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(createBody)
            .exchange()
            .expectStatus().isCreated

        // Try to create a duplicate
        webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(createBody)
            .exchange()
            .expectStatus().isBadRequest
    }
}
