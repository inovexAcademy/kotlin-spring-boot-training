package de.inovex.weblayer.task.handler

import de.inovex.weblayer.task.dto.CreateTaskRequest
import de.inovex.weblayer.task.dto.UpdateTaskRequest
import de.inovex.weblayer.task.service.TaskService
import kotlinx.coroutines.flow.toList
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.awaitBody
import org.springframework.web.reactive.function.server.bodyValueAndAwait
import org.springframework.web.reactive.function.server.buildAndAwait

/**
 * Handler for task-related HTTP requests.
 * 
 * Demonstrates:
 * - WebFlux functional endpoints with coroutines
 * - awaitBody() for suspending request body extraction
 * - bodyValueAndAwait() for suspending response building
 * - Kotlin extension functions from Spring WebFlux
 */
@Component
class TaskHandler(
    private val taskService: TaskService
) {

    /**
     * POST /api/tasks
     * Creates a new task.
     */
    suspend fun create(request: ServerRequest): ServerResponse {
        val createRequest = request.awaitBody<CreateTaskRequest>()
        val created = taskService.create(createRequest)
        
        return ServerResponse
            .status(HttpStatus.CREATED)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValueAndAwait(created)
    }

    /**
     * GET /api/tasks
     * Retrieves all tasks, optionally filtered by groupId.
     */
    suspend fun findAll(request: ServerRequest): ServerResponse {
        val groupId = request.queryParam("groupId")
            .map { it.toLongOrNull() }
            .orElse(null)
        
        val tasks = taskService.findAll(groupId).toList()
        
        return ServerResponse
            .ok()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValueAndAwait(tasks)
    }

    /**
     * GET /api/tasks/{id}
     * Retrieves a single task by ID.
     */
    suspend fun findById(request: ServerRequest): ServerResponse {
        val id = request.pathVariable("id").toLongOrNull()
            ?: return ServerResponse.badRequest().buildAndAwait()
        
        val task = taskService.findById(id)
        
        return if (task != null) {
            ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValueAndAwait(task)
        } else {
            ServerResponse.notFound().buildAndAwait()
        }
    }

    /**
     * PUT /api/tasks/{id}
     * Updates an existing task.
     */
    suspend fun update(request: ServerRequest): ServerResponse {
        val id = request.pathVariable("id").toLongOrNull()
            ?: return ServerResponse.badRequest().buildAndAwait()
        
        val updateRequest = request.awaitBody<UpdateTaskRequest>()
        val updated = taskService.update(id, updateRequest)
        
        return if (updated != null) {
            ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValueAndAwait(updated)
        } else {
            ServerResponse.notFound().buildAndAwait()
        }
    }

    /**
     * DELETE /api/tasks/{id}
     * Deletes a task.
     */
    suspend fun delete(request: ServerRequest): ServerResponse {
        val id = request.pathVariable("id").toLongOrNull()
            ?: return ServerResponse.badRequest().buildAndAwait()
        
        val deleted = taskService.delete(id)
        
        return if (deleted) {
            ServerResponse.noContent().buildAndAwait()
        } else {
            ServerResponse.notFound().buildAndAwait()
        }
    }

    /**
     * GET /api/tasks/search?q={query}
     * Searches tasks by title, description, or tags.
     */
    suspend fun search(request: ServerRequest): ServerResponse {
        val query = request.queryParam("q").orElse("")
        
        if (query.isBlank()) {
            return ServerResponse.badRequest().buildAndAwait()
        }
        
        val tasks = taskService.search(query).toList()
        
        return ServerResponse
            .ok()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValueAndAwait(tasks)
    }
}

