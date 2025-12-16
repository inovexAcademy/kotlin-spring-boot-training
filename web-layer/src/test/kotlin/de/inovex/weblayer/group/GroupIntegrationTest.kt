package de.inovex.weblayer.group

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
 * Integration tests for Group API endpoints.
 * 
 * Demonstrates:
 * - WebTestClient for testing WebFlux endpoints
 * - Full CRUD operation testing
 * - JSONPath assertions on raw JSON
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GroupIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Test
    fun `POST api groups should create group and return 201 Created`() {
        // Given
        val requestBody = """
            {
                "name": "Development",
                "description": "Development team tasks",
                "color": "#6366F1"
            }
        """.trimIndent()

        // When & Then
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
                
                assertEquals("Development", JsonPath.read(json, "$.name"))
                assertEquals("Development team tasks", JsonPath.read(json, "$.description"))
                assertEquals("#6366F1", JsonPath.read(json, "$.color"))
                assertNotNull(JsonPath.read<Int>(json, "$.id"))
                assertNotNull(JsonPath.read<String>(json, "$.createdAt"))
            }
    }

    @Test
    fun `POST api groups with minimal data should work`() {
        // Given - only required field
        val requestBody = """
            {
                "name": "Minimal Group"
            }
        """.trimIndent()

        // When & Then
        webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!
                
                assertEquals("Minimal Group", JsonPath.read(json, "$.name"))
            }
    }

    @Test
    fun `GET api groups should return all groups`() {
        // First create a group (web-layer uses in-memory storage, no seed data)
        val requestBody = """
            {
                "name": "Test Group",
                "color": "#3B82F6"
            }
        """.trimIndent()
        
        webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated
        
        // When & Then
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
                assertTrue(groups.isNotEmpty(), "Should have at least one group")
                
                val names: List<String> = JsonPath.read(json, "$[*].name")
                assertTrue(names.contains("Test Group"), "Should contain the created group")
            }
    }

    @Test
    fun `GET api groups id should return group by ID`() {
        // First create a group
        val requestBody = """
            {
                "name": "Findable Group",
                "color": "#10B981"
            }
        """.trimIndent()

        val response = webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated
            .expectBody<String>()
            .returnResult()
            .responseBody

        val groupId: Int = JsonPath.read(response, "$.id")

        // When & Then
        webTestClient
            .get()
            .uri("/api/groups/$groupId")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!
                
                assertEquals(groupId, JsonPath.read(json, "$.id"))
                assertEquals("Findable Group", JsonPath.read(json, "$.name"))
                assertEquals("#10B981", JsonPath.read(json, "$.color"))
            }
    }

    @Test
    fun `GET api groups id should return 404 for non-existent group`() {
        // When & Then
        webTestClient
            .get()
            .uri("/api/groups/999999")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `PUT api groups id should update group`() {
        // First create a group
        val createBody = """
            {
                "name": "Original Name",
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
                "name": "Updated Name",
                "color": "#EF4444"
            }
        """.trimIndent()

        // When & Then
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
                
                assertEquals("Updated Name", JsonPath.read(json, "$.name"))
                assertEquals("#EF4444", JsonPath.read(json, "$.color"))
                // Description should remain unchanged (partial update)
                assertEquals("Original description", JsonPath.read(json, "$.description"))
            }
    }

    @Test
    fun `PUT api groups id should return 404 for non-existent group`() {
        // Given
        val updateBody = """
            {
                "name": "Should Not Update"
            }
        """.trimIndent()

        // When & Then
        webTestClient
            .put()
            .uri("/api/groups/999999")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updateBody)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `DELETE api groups id should delete group and return 204`() {
        // First create a group to delete
        val requestBody = """
            {
                "name": "Group to Delete"
            }
        """.trimIndent()

        val response = webTestClient
            .post()
            .uri("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated
            .expectBody<String>()
            .returnResult()
            .responseBody

        val groupId: Int = JsonPath.read(response, "$.id")

        // When & Then
        webTestClient
            .delete()
            .uri("/api/groups/$groupId")
            .exchange()
            .expectStatus().isNoContent

        // Verify group is gone
        webTestClient
            .get()
            .uri("/api/groups/$groupId")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `DELETE api groups id should return 404 for non-existent group`() {
        // When & Then
        webTestClient
            .delete()
            .uri("/api/groups/999999")
            .exchange()
            .expectStatus().isNotFound
    }
}

