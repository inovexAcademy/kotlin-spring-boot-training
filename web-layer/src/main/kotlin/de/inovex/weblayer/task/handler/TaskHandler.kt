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
 * EXERCISE 1.4: Task Handler
 * 
 * Handler for task-related HTTP requests using WebFlux with coroutines.
 * 
 * Key concepts demonstrated:
 * - All handler methods are suspend functions
 * - Use awaitBody<T>() to extract request body
 * - Use bodyValueAndAwait(value) to send response with body
 * - Use buildAndAwait() to send response without body
 * - Use ServerResponse.status(HttpStatus.XXX) for status codes
 * 
 * This handler is provided complete as a REFERENCE.
 * Study it to understand the patterns used.
 */
@Component
class TaskHandler(
    private val taskService: TaskService
) {

    /**
     * POST /api/tasks - Create a new task
     * 
     * 1. Extract CreateTaskRequest from request body
     * 2. Call service to create task
     * 3. Return 201 Created with the task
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
     * GET /api/tasks - Get all tasks
     * 
     * 1. Extract optional "groupId" query parameter
     * 2. Call service and collect Flow to list
     * 3. Return 200 OK with the list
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
     * GET /api/tasks/{id} - Get task by ID
     * 
     * 1. Extract and validate path variable
     * 2. Return 404 if not found, 200 with task if found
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
     * PUT /api/tasks/{id} - Update task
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
     * DELETE /api/tasks/{id} - Delete task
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
     * GET /api/tasks/search?q={query} - Search tasks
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
