package de.inovex.servicelayer.task

import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest

@WebMvcTest(TaskController::class)
@Import(TaskServiceRegistrar::class)
class TaskControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockkBean
    private lateinit var taskService: TaskService

    @Test
    fun `should create task and return 201 Created`() {
        // Given
        val requestJson = """
            {
                "name": "Test Task",
                "description": "Test Description",
                "severity": "HIGH",
                "tags": ["test", "important"],
                "groupId": "work"
            }
        """.trimIndent()
        val expectedResponse = TaskResponse(
            id = 1L,
            name = "Test Task",
            description = "Test Description",
            severity = TaskSeverity.HIGH,
            tags = setOf("test", "important"),
            groupId = "work",
            status = "TODO"
        )

        every { taskService.create(any()) } returns expectedResponse

        // When & Then
        mockMvc.perform(
            post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.name").value("Test Task"))
            .andExpect(jsonPath("$.description").value("Test Description"))
            .andExpect(jsonPath("$.severity").value("HIGH"))
            .andExpect(jsonPath("$.tags[0]").value("test"))
            .andExpect(jsonPath("$.tags[1]").value("important"))
            .andExpect(jsonPath("$.groupId").value("work"))
            .andExpect(jsonPath("$.status").value("TODO"))

        verify(exactly = 1) { taskService.create(any()) }
    }

    @Test
    fun `should get all tasks and return 200 OK`() {
        // Given
        val expectedTasks = listOf(
            TaskResponse(
                id = 1L,
                name = "Task 1",
                description = "Description 1",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("tag1"),
                groupId = "work",
                status = "TODO"
            ),
            TaskResponse(
                id = 2L,
                name = "Task 2",
                description = "Description 2",
                severity = TaskSeverity.HIGH,
                tags = setOf("tag2"),
                groupId = "work",
                status = "IN_PROGRESS"
            )
        )

        every { taskService.getAll(null) } returns expectedTasks

        // When & Then
        mockMvc.perform(get("/api/tasks"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray)
            .andExpect(jsonPath("$[0].id").value(1L))
            .andExpect(jsonPath("$[0].name").value("Task 1"))
            .andExpect(jsonPath("$[1].id").value(2L))
            .andExpect(jsonPath("$[1].name").value("Task 2"))

        verify(exactly = 1) { taskService.getAll(null) }
    }

    @Test
    fun `should get all tasks filtered by groupId and return 200 OK`() {
        // Given
        val groupId = "work"
        val expectedTasks = listOf(
            TaskResponse(
                id = 1L,
                name = "Task 1",
                description = "Description 1",
                severity = TaskSeverity.MEDIUM,
                tags = setOf("tag1"),
                groupId = groupId,
                status = "TODO"
            )
        )

        every { taskService.getAll(groupId) } returns expectedTasks

        // When & Then
        mockMvc.perform(get("/api/tasks").param("groupId", groupId))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray)
            .andExpect(jsonPath("$[0].id").value(1L))
            .andExpect(jsonPath("$[0].groupId").value(groupId))

        verify(exactly = 1) { taskService.getAll(groupId) }
    }

    @Test
    fun `should get task by id and return 200 OK`() {
        // Given
        val taskId = 1L
        val expectedTask = TaskResponse(
            id = taskId,
            name = "Task 1",
            description = "Description 1",
            severity = TaskSeverity.MEDIUM,
            tags = setOf("tag1"),
            groupId = "work",
            status = "TODO"
        )

        every { taskService.getById(taskId) } returns expectedTask

        // When & Then
        mockMvc.perform(get("/api/tasks/$taskId"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(taskId))
            .andExpect(jsonPath("$.name").value("Task 1"))

        verify(exactly = 1) { taskService.getById(taskId) }
    }

    @Test
    fun `should return 404 Not Found when task does not exist`() {
        // Given
        val taskId = 999L
        every { taskService.getById(taskId) } returns null

        // When & Then
        mockMvc.perform(get("/api/tasks/$taskId"))
            .andExpect(status().isNotFound)

        verify(exactly = 1) { taskService.getById(taskId) }
    }

    @Test
    fun `should delete task and return 204 No Content`() {
        // Given
        val taskId = 1L
        every { taskService.delete(taskId) } returns Unit

        // When & Then
        mockMvc.perform(delete("/api/tasks/$taskId"))
            .andExpect(status().isNoContent)

        verify(exactly = 1) { taskService.delete(taskId) }
    }
}

