package de.inovex.servicelayer.handler

import de.inovex.servicelayer.dto.CreateGroupRequest
import de.inovex.servicelayer.dto.UpdateGroupRequest
import de.inovex.servicelayer.service.GroupService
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
 * Handler for group-related HTTP requests.
 */
@Component
class GroupHandler(
    private val groupService: GroupService
) {

    suspend fun create(request: ServerRequest): ServerResponse {
        val createRequest = request.awaitBody<CreateGroupRequest>()
        val created = groupService.create(createRequest)

        return ServerResponse
            .status(HttpStatus.CREATED)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValueAndAwait(created)
    }

    suspend fun findAll(request: ServerRequest): ServerResponse {
        val groups = groupService.findAll().toList()

        return ServerResponse
            .ok()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValueAndAwait(groups)
    }

    suspend fun findById(request: ServerRequest): ServerResponse {
        val id = request.pathVariable("id").toLongOrNull()
            ?: return ServerResponse.badRequest().buildAndAwait()

        val group = groupService.findById(id)

        return if (group != null) {
            ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValueAndAwait(group)
        } else {
            ServerResponse.notFound().buildAndAwait()
        }
    }

    suspend fun update(request: ServerRequest): ServerResponse {
        val id = request.pathVariable("id").toLongOrNull()
            ?: return ServerResponse.badRequest().buildAndAwait()

        val updateRequest = request.awaitBody<UpdateGroupRequest>()
        val updated = groupService.update(id, updateRequest)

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

        val deleted = groupService.delete(id)

        return if (deleted) {
            ServerResponse.noContent().buildAndAwait()
        } else {
            ServerResponse.notFound().buildAndAwait()
        }
    }
}

