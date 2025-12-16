package de.inovex.servicelayer

import com.jayway.jsonpath.JsonPath
import org.junit.jupiter.api.BeforeEach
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
 * Integration tests for Task API endpoints.
 * 
 * Tests actual HTTP requests against the running application with R2DBC database.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    private var testTaskId: Long = 0

    @BeforeEach
    fun setUp() {
        // Create a task to use in subsequent tests
        val requestBody = """
            {
                "title": "Test Task",
                "description": "Created in setUp",
                "priority": "MEDIUM"
            }
        """.trimIndent()

        val response = webTestClient
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated
            .expectBody<String>()
            .returnResult()
            .responseBody

        testTaskId = JsonPath.read<Int>(response, "$.id").toLong()
    }

    @Test
    fun `POST api tasks should create task and return 201 Created`() {
        val requestBody = """
            {
                "title": "Integration Test Task",
                "description": "Testing with R2DBC",
                "priority": "HIGH",
                "tags": ["integration", "r2dbc"],
                "groupId": 1
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                assertEquals("Integration Test Task", JsonPath.read(json, "$.title"))
                assertEquals("Testing with R2DBC", JsonPath.read(json, "$.description"))
                assertEquals("HIGH", JsonPath.read(json, "$.priority"))
                assertEquals("TODO", JsonPath.read(json, "$.status"))
                assertEquals(1, JsonPath.read<Int>(json, "$.groupId"))

                val tags: List<String> = JsonPath.read(json, "$.tags")
                assertTrue(tags.contains("integration"))
                assertTrue(tags.contains("r2dbc"))

                assertNotNull(JsonPath.read<Int>(json, "$.id"))
                assertNotNull(JsonPath.read<String>(json, "$.createdAt"))
            }
    }

    @Test
    fun `GET api tasks should return all tasks including seed data`() {
        webTestClient
            .get()
            .uri("/api/tasks")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                val tasks: List<Any> = JsonPath.read(json, "$")
                assertTrue(tasks.isNotEmpty())
            }
    }

    @Test
    fun `GET api tasks with groupId should filter tasks by group`() {
        // First create a task in group 1
        val requestBody = """
            {
                "title": "Grouped Task",
                "groupId": 1
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated

        // Then query tasks for group 1
        webTestClient
            .get()
            .uri("/api/tasks?groupId=1")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                val groupIds: List<Int?> = JsonPath.read(json, "$[*].groupId")
                groupIds.forEach { groupId ->
                    assertEquals(1, groupId)
                }
            }
    }

    @Test
    fun `GET api tasks id should return task by ID`() {
        webTestClient
            .get()
            .uri("/api/tasks/$testTaskId")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                assertEquals(testTaskId.toInt(), JsonPath.read(json, "$.id"))
                assertNotNull(JsonPath.read<String>(json, "$.title"))
            }
    }

    @Test
    fun `GET api tasks id should return 404 for non-existent task`() {
        webTestClient
            .get()
            .uri("/api/tasks/999999")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `PUT api tasks id should update task`() {
        val updateBody = """
            {
                "title": "Updated Title",
                "status": "IN_PROGRESS",
                "priority": "CRITICAL"
            }
        """.trimIndent()

        webTestClient
            .put()
            .uri("/api/tasks/$testTaskId")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updateBody)
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                assertEquals("Updated Title", JsonPath.read(json, "$.title"))
                assertEquals("IN_PROGRESS", JsonPath.read(json, "$.status"))
                assertEquals("CRITICAL", JsonPath.read(json, "$.priority"))
            }
    }

    @Test
    fun `PUT api tasks id should return 404 for non-existent task`() {
        val updateBody = """
            {
                "title": "Should Not Update"
            }
        """.trimIndent()

        webTestClient
            .put()
            .uri("/api/tasks/999999")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updateBody)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `DELETE api tasks id should delete task and return 204`() {
        // Create a task to delete
        val createBody = """
            {
                "title": "Task to Delete"
            }
        """.trimIndent()

        val response = webTestClient
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(createBody)
            .exchange()
            .expectStatus().isCreated
            .expectBody<String>()
            .returnResult()
            .responseBody

        val taskId: Int = JsonPath.read(response, "$.id")

        // Delete the task
        webTestClient
            .delete()
            .uri("/api/tasks/$taskId")
            .exchange()
            .expectStatus().isNoContent

        // Verify it's gone
        webTestClient
            .get()
            .uri("/api/tasks/$taskId")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `DELETE api tasks id should return 404 for non-existent task`() {
        webTestClient
            .delete()
            .uri("/api/tasks/999999")
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `GET api tasks search should find tasks by query`() {
        // Create a task with specific content
        val createBody = """
            {
                "title": "Searchable Spring Boot Task",
                "description": "Learning Spring Boot with Kotlin"
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(createBody)
            .exchange()
            .expectStatus().isCreated

        // Search for it
        webTestClient
            .get()
            .uri("/api/tasks/search?q=spring")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!

                val tasks: List<Any> = JsonPath.read(json, "$")
                assertTrue(tasks.isNotEmpty())
            }
    }

    @Test
    fun `GET api tasks search should return 400 for empty query`() {
        webTestClient
            .get()
            .uri("/api/tasks/search?q=")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isBadRequest
    }
}

