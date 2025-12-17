package de.inovex.persistencelayer.handler

import de.inovex.persistencelayer.dto.CreateTaskRequest
import de.inovex.persistencelayer.dto.UpdateTaskRequest
import de.inovex.persistencelayer.service.TaskService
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
 * - R2DBC is non-blocking, so no withContext(Dispatchers.IO) needed
 * - Direct suspend function calls to service layer
 */
@Component
class TaskHandler(
    private val taskService: TaskService
) {

    suspend fun create(request: ServerRequest): ServerResponse {
        val createRequest = request.awaitBody<CreateTaskRequest>()
        val created = taskService.create(createRequest)

        return ServerResponse
            .status(HttpStatus.CREATED)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValueAndAwait(created)
    }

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
