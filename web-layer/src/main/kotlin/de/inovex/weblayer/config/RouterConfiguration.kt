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
 * EXERCISE 1.4: Router Configuration
 * 
 * Define HTTP routes using the coRouter DSL.
 * 
 * Required endpoints:
 * - GET    /api/tasks          - List all tasks
 * - GET    /api/tasks/search   - Search tasks (query param: q)
 * - GET    /api/tasks/{id}     - Get task by ID
 * - POST   /api/tasks          - Create task
 * - PUT    /api/tasks/{id}     - Update task
 * - DELETE /api/tasks/{id}     - Delete task
 * 
 * Hints:
 * - Use .nest {} to group routes under a path prefix
 * - Use method references like handler::methodName
 * - Route order matters: /search must come before /{id}
 * - See the group router below for a working example
 */
@Configuration
class RouterConfiguration {

    @Bean
    fun taskRouter(taskHandler: TaskHandler): RouterFunction<ServerResponse> = coRouter {
        "/api/tasks".nest {
            accept(MediaType.APPLICATION_JSON).nest {
                // TODO: Define routes for tasks
                // Use GET, POST, PUT, DELETE with paths and handler method references
                
                GET("") { TODO("Exercise 1.4: Implement routes") }
                GET("/search") { TODO("Exercise 1.4: Implement routes") }
                GET("/{id}") { TODO("Exercise 1.4: Implement routes") }
                POST("") { TODO("Exercise 1.4: Implement routes") }
                PUT("/{id}") { TODO("Exercise 1.4: Implement routes") }
                DELETE("/{id}") { TODO("Exercise 1.4: Implement routes") }
            }
        }
    }

    // REFERENCE: Complete group router as an example
    @Bean
    fun groupRouter(groupHandler: GroupHandler): RouterFunction<ServerResponse> = coRouter {
        "/api/groups".nest {
            accept(MediaType.APPLICATION_JSON).nest {
                GET("", groupHandler::findAll)
                GET("/{id}", groupHandler::findById)
                POST("", groupHandler::create)
                PUT("/{id}", groupHandler::update)
                DELETE("/{id}", groupHandler::delete)
            }
        }
    }
}
