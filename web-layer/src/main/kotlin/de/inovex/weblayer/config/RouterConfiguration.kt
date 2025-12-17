package de.inovex.weblayer.config

import de.inovex.weblayer.group.handler.GroupHandler
import de.inovex.weblayer.task.handler.TaskHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.coRouter

/**
 * Router configuration for the web layer.
 * 
 * Demonstrates:
 * - Spring WebFlux functional endpoints with coRouter (coroutine router)
 * - DSL-style route definition
 * - Nested routes for API organization
 * - Content type negotiation
 */
@Configuration
class RouterConfiguration {

    /**
     * Defines all routes for the task API.
     * 
     * Uses coRouter {} DSL which automatically handles suspend functions.
     */
    @Bean
    fun taskRouter(taskHandler: TaskHandler): RouterFunction<ServerResponse> = coRouter {
        "/api/tasks".nest {
            accept(MediaType.APPLICATION_JSON).nest {
                // GET /api/tasks - List all tasks
                GET("", taskHandler::findAll)
                
                // GET /api/tasks/search?q={query} - Search tasks
                GET("/search", taskHandler::search)
                
                // GET /api/tasks/{id} - Get task by ID
                GET("/{id}", taskHandler::findById)
                
                // POST /api/tasks - Create a new task
                POST("", taskHandler::create)
                
                // PUT /api/tasks/{id} - Update a task
                PUT("/{id}", taskHandler::update)
                
                // DELETE /api/tasks/{id} - Delete a task
                DELETE("/{id}", taskHandler::delete)
            }
        }
    }

    /**
     * Defines all routes for the group API.
     */
    @Bean
    fun groupRouter(groupHandler: GroupHandler): RouterFunction<ServerResponse> = coRouter {
        "/api/groups".nest {
            accept(MediaType.APPLICATION_JSON).nest {
                // GET /api/groups - List all groups
                GET("", groupHandler::findAll)
                
                // GET /api/groups/{id} - Get group by ID
                GET("/{id}", groupHandler::findById)
                
                // POST /api/groups - Create a new group
                POST("", groupHandler::create)
                
                // PUT /api/groups/{id} - Update a group
                PUT("/{id}", groupHandler::update)
                
                // DELETE /api/groups/{id} - Delete a group
                DELETE("/{id}", groupHandler::delete)
            }
        }
    }
}

