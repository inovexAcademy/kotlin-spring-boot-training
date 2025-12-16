package de.inovex.weblayer.task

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
 * Demonstrates:
 * - WebTestClient for testing WebFlux endpoints
 * - JSONPath assertions on raw JSON responses
 * - Testing HTTP status codes and headers
 * - Kotlin test DSL with WebTestClient
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    private var createdTaskId: Long = 0

    @BeforeEach
    fun setUp() {
        // Create a task to use in subsequent tests
        val requestBody = """
            {
                "title": "Setup Task",
                "description": "Task created in setup",
                "priority": "MEDIUM",
                "tags": ["setup", "test"]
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

        createdTaskId = JsonPath.read(response, "$.id")
    }

    @Test
    fun `POST api tasks should create task and return 201 Created`() {
        // Given
        val requestBody = """
            {
                "title": "New Integration Task",
                "description": "Testing task creation",
                "priority": "HIGH",
                "tags": ["integration", "kotlin"],
                "groupId": 1
            }
        """.trimIndent()

        // When & Then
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
                
                // Assert on raw JSON using JsonPath
                assertEquals("New Integration Task", JsonPath.read(json, "$.title"))
                assertEquals("Testing task creation", JsonPath.read(json, "$.description"))
                assertEquals("HIGH", JsonPath.read(json, "$.priority"))
                assertEquals("TODO", JsonPath.read(json, "$.status"))
                
                val tags: List<String> = JsonPath.read(json, "$.tags")
                assertTrue(tags.contains("integration"))
                assertTrue(tags.contains("kotlin"))
                
                assertNotNull(JsonPath.read<Int>(json, "$.id"))
                assertNotNull(JsonPath.read<String>(json, "$.createdAt"))
            }
    }

    @Test
    fun `POST api tasks with minimal data should use defaults`() {
        // Given - only required field
        val requestBody = """
            {
                "title": "Minimal Task"
            }
        """.trimIndent()

        // When & Then
        webTestClient
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!
                
                assertEquals("Minimal Task", JsonPath.read(json, "$.title"))
                assertEquals("MEDIUM", JsonPath.read(json, "$.priority")) // default
                assertEquals("TODO", JsonPath.read(json, "$.status")) // default
                
                val tags: List<String> = JsonPath.read(json, "$.tags")
                assertTrue(tags.isEmpty()) // default empty set
            }
    }

    @Test
    fun `GET api tasks should return all tasks`() {
        // When & Then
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
    fun `GET api tasks with groupId should filter tasks`() {
        // First create a task with a specific groupId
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

        // When & Then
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
                groupIds.filterNotNull().forEach { groupId ->
                    assertEquals(1, groupId)
                }
            }
    }

    @Test
    fun `GET api tasks id should return task by ID`() {
        // When & Then
        webTestClient
            .get()
            .uri("/api/tasks/$createdTaskId")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!
                
                val id: Int = JsonPath.read(json, "$.id")
                assertEquals(createdTaskId.toInt(), id)
                assertNotNull(JsonPath.read<String>(json, "$.title"))
            }
    }

    @Test
    fun `GET api tasks id should return 404 for non-existent task`() {
        // When & Then
        webTestClient
            .get()
            .uri("/api/tasks/999999")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `PUT api tasks id should update task`() {
        // Given
        val updateBody = """
            {
                "title": "Updated Task Title",
                "status": "IN_PROGRESS",
                "priority": "CRITICAL"
            }
        """.trimIndent()

        // When & Then
        webTestClient
            .put()
            .uri("/api/tasks/$createdTaskId")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updateBody)
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!
                
                assertEquals("Updated Task Title", JsonPath.read(json, "$.title"))
                assertEquals("IN_PROGRESS", JsonPath.read(json, "$.status"))
                assertEquals("CRITICAL", JsonPath.read(json, "$.priority"))
            }
    }

    @Test
    fun `PUT api tasks id should return 404 for non-existent task`() {
        // Given
        val updateBody = """
            {
                "title": "Should Not Update"
            }
        """.trimIndent()

        // When & Then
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
        // First create a task to delete
        val requestBody = """
            {
                "title": "Task to Delete"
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

        val taskId: Int = JsonPath.read(response, "$.id")

        // When & Then
        webTestClient
            .delete()
            .uri("/api/tasks/$taskId")
            .exchange()
            .expectStatus().isNoContent

        // Verify task is gone
        webTestClient
            .get()
            .uri("/api/tasks/$taskId")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `DELETE api tasks id should return 404 for non-existent task`() {
        // When & Then
        webTestClient
            .delete()
            .uri("/api/tasks/999999")
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `GET api tasks search should find tasks by query`() {
        // First create a task with specific content
        val requestBody = """
            {
                "title": "Searchable Kotlin Task",
                "description": "This task is about learning Kotlin coroutines",
                "tags": ["kotlin", "learning"]
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated

        // When & Then
        webTestClient
            .get()
            .uri("/api/tasks/search?q=kotlin")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!
                
                val tasks: List<Any> = JsonPath.read(json, "$")
                assertTrue(tasks.isNotEmpty())
                
                val titles: List<String> = JsonPath.read(json, "$[*].title")
                assertTrue(titles.any { it.contains("Kotlin", ignoreCase = true) })
            }
    }

    @Test
    fun `GET api tasks search should return 400 for empty query`() {
        // When & Then
        webTestClient
            .get()
            .uri("/api/tasks/search?q=")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isBadRequest
    }
}

