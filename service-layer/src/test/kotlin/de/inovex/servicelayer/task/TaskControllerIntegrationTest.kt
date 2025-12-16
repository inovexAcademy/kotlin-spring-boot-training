package de.inovex.servicelayer.task

import com.jayway.jsonpath.JsonPath
import de.inovex.servicelayer.ServiceLayerApplication
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.client.ClientHttpResponse
import org.springframework.web.client.ResponseErrorHandler
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.exchange
import java.net.URI

@SpringBootTest(classes = [ServiceLayerApplication::class], webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskControllerIntegrationTest {

    @LocalServerPort
    private var port: Int = 0

    private val restTemplate = RestTemplate().apply {
        errorHandler = object : ResponseErrorHandler {
            override fun hasError(response: ClientHttpResponse): Boolean = false
            override fun handleError(url: URI, method: HttpMethod, response: ClientHttpResponse) {
                // Don't throw exceptions - let the response be returned
            }
        }
    }

    private fun baseUrl(): String = "http://localhost:$port"

    @BeforeEach
    fun setUp() {
        // Any setup needed before each test
    }

    @Test
    fun `should create task and return 201 Created`() {
        // Given
        val requestJson = """
            {
                "name": "Integration Test Task",
                "description": "Test Description",
                "severity": "HIGH",
                "tags": ["test", "integration"],
                "groupId": "work"
            }
        """.trimIndent()

        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }
        val request = HttpEntity(requestJson, headers)

        // When
        val response: ResponseEntity<String> = restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks",
            HttpMethod.POST,
            request
        )

        // Then
        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertNotNull(response.body)

        val jsonBody = response.body!!
        assertEquals("Integration Test Task", JsonPath.read<String>(jsonBody, "$.name"))
        assertEquals("Test Description", JsonPath.read<String>(jsonBody, "$.description"))
        assertEquals("HIGH", JsonPath.read<String>(jsonBody, "$.severity"))
        assertTrue(JsonPath.read<List<String>>(jsonBody, "$.tags").contains("test"))
        assertTrue(JsonPath.read<List<String>>(jsonBody, "$.tags").contains("integration"))
        assertEquals("work", JsonPath.read<String>(jsonBody, "$.groupId"))
        assertEquals("TODO", JsonPath.read<String>(jsonBody, "$.status"))
    }

    @Test
    fun `should get all tasks and return 200 OK`() {
        // Given - create a task first
        val createRequestJson = """
            {
                "name": "Test Task for List",
                "description": "Test Description",
                "severity": "MEDIUM",
                "tags": ["test"],
                "groupId": "work"
            }
        """.trimIndent()
        val createHeaders = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }
        val createRequest = HttpEntity(createRequestJson, createHeaders)
        restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks",
            HttpMethod.POST,
            createRequest
        )

        // When
        val response: ResponseEntity<String> = restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks",
            HttpMethod.GET,
            null
        )

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)

        val jsonBody = response.body!!
        val tasks = JsonPath.read<List<Any>>(jsonBody, "$")
        assertTrue(tasks.isNotEmpty())
        val taskNames = JsonPath.read<List<String>>(jsonBody, "$[*].name")
        assertTrue(taskNames.any { it.contains("Test Task") })
    }

    @Test
    fun `should get all tasks filtered by groupId and return 200 OK`() {
        // Given - create tasks with different groupIds
        val createRequestJson1 = """
            {
                "name": "Work Task",
                "description": "Work Description",
                "severity": "HIGH",
                "tags": ["work"],
                "groupId": "work"
            }
        """.trimIndent()
        val createRequestJson2 = """
            {
                "name": "Personal Task",
                "description": "Personal Description",
                "severity": "LOW",
                "tags": ["personal"],
                "groupId": "personal"
            }
        """.trimIndent()
        val createHeaders = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }
        restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks",
            HttpMethod.POST,
            HttpEntity(createRequestJson1, createHeaders)
        )
        restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks",
            HttpMethod.POST,
            HttpEntity(createRequestJson2, createHeaders)
        )

        // When
        val response: ResponseEntity<String> = restTemplate.exchange(
            "${baseUrl()}/api/tasks?groupId=work",
            HttpMethod.GET,
            null,
            String::class.java
        )

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)

        val jsonBody = response.body!!
        val tasks = JsonPath.read<List<Any>>(jsonBody, "$")
        assertTrue(tasks.isNotEmpty())
        val groupIds = JsonPath.read<List<String>>(jsonBody, "$[*].groupId")
        groupIds.forEach { groupId ->
            assertEquals("work", groupId)
        }
    }

    @Test
    fun `should get task by id and return 200 OK`() {
        // Given - create a task first
        val createRequestJson = """
            {
                "name": "Task to Retrieve",
                "description": "Test Description",
                "severity": "MEDIUM",
                "tags": ["test"],
                "groupId": "work"
            }
        """.trimIndent()
        val createHeaders = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }
        val createRequest = HttpEntity(createRequestJson, createHeaders)
        val createResponse: ResponseEntity<String> = restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks",
            HttpMethod.POST,
            createRequest
        )
        val taskId = JsonPath.read<Int>(createResponse.body!!, "$.id").toLong()

        // When
        val response: ResponseEntity<String> = restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks/$taskId",
            HttpMethod.GET,
            null
        )

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertNotNull(response.body)

        val jsonBody = response.body!!
        assertEquals(taskId, JsonPath.read<Int>(jsonBody, "$.id").toLong())
        assertEquals("Task to Retrieve", JsonPath.read<String>(jsonBody, "$.name"))
    }

    @Test
    fun `should return 404 Not Found when task does not exist`() {
        // Given
        val taskId = 0L  // Service returns null for id <= 0

        // When
        val response: ResponseEntity<String> = restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks/$taskId",
            HttpMethod.GET,
            null
        )

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun `should delete task and return 204 No Content`() {
        // Given
        val taskId = 1L

        // When
        val response: ResponseEntity<Void> = restTemplate.exchange<Void>(
            "${baseUrl()}/api/tasks/$taskId",
            HttpMethod.DELETE,
            null
        )

        // Then
        assertEquals(HttpStatus.NO_CONTENT, response.statusCode)
    }

    @Test
    fun `should handle invalid JSON gracefully`() {
        // Given
        val invalidJson = """
            {
                "name": "Test Task",
                "invalid": "field"
            }
        """.trimIndent()

        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }
        val request = HttpEntity(invalidJson, headers)

        // When
        val response: ResponseEntity<String> = restTemplate.exchange<String>(
            "${baseUrl()}/api/tasks",
            HttpMethod.POST,
            request
        )

        // Then - should fail validation or return error
        // The actual behavior depends on your validation setup
        assertTrue(
            response.statusCode.is4xxClientError || response.statusCode.is5xxServerError
        )
    }
}

