package de.inovex.persistencelayer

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
 * Integration tests for Task API endpoints with R2DBC persistence.
 * 
 * Tests actual HTTP requests with non-blocking database operations.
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
                "title": "Test Task ${System.currentTimeMillis()}",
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
    fun `POST api tasks should create task with R2DBC and return 201 Created`() {
        val requestBody = """
            {
                "title": "R2DBC Integration Task ${System.currentTimeMillis()}",
                "description": "Testing with R2DBC persistence",
                "priority": "HIGH",
                "tags": ["r2dbc", "kotlin"],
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

                assertTrue(JsonPath.read<String>(json, "$.title").startsWith("R2DBC Integration Task"))
                assertEquals("Testing with R2DBC persistence", JsonPath.read(json, "$.description"))
                assertEquals("HIGH", JsonPath.read(json, "$.priority"))
                assertEquals("TODO", JsonPath.read(json, "$.status"))
                assertEquals(1, JsonPath.read<Int>(json, "$.groupId"))
                assertEquals("Work", JsonPath.read(json, "$.groupName"))

                val tags: List<String> = JsonPath.read(json, "$.tags")
                assertTrue(tags.contains("r2dbc"))
                assertTrue(tags.contains("kotlin"))

                assertNotNull(JsonPath.read<Int>(json, "$.id"))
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
    fun `GET api tasks id should return task by ID with group name`() {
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
    fun `PUT api tasks id should update task in database`() {
        val updateBody = """
            {
                "title": "Updated via R2DBC",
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

                assertEquals("Updated via R2DBC", JsonPath.read(json, "$.title"))
                assertEquals("IN_PROGRESS", JsonPath.read(json, "$.status"))
                assertEquals("CRITICAL", JsonPath.read(json, "$.priority"))
            }

        // Verify the update persisted
        webTestClient
            .get()
            .uri("/api/tasks/$testTaskId")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus().isOk
            .expectBody<String>()
            .consumeWith { result ->
                val json = result.responseBody!!
                assertEquals("Updated via R2DBC", JsonPath.read(json, "$.title"))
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
    fun `DELETE api tasks id should delete task from database and return 204`() {
        // Create a task to delete
        val createBody = """
            {
                "title": "Task to Delete ${System.currentTimeMillis()}"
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
    fun `GET api tasks search should find tasks by query in database`() {
        // Create a task with specific content
        val createBody = """
            {
                "title": "Searchable R2DBC Reactive Task ${System.currentTimeMillis()}",
                "description": "Learning R2DBC with Kotlin and coroutines"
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
            .uri("/api/tasks/search?q=reactive")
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
