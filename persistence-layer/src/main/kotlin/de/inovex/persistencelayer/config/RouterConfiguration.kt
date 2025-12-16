package de.inovex.persistencelayer.config

import de.inovex.persistencelayer.handler.GroupHandler
import de.inovex.persistencelayer.handler.TaskHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.coRouter

/**
 * Router configuration defining all API routes.
 */
@Configuration
class RouterConfiguration {

    @Bean
    fun taskRouter(taskHandler: TaskHandler): RouterFunction<ServerResponse> = coRouter {
        "/api/tasks".nest {
            accept(MediaType.APPLICATION_JSON).nest {
                GET("", taskHandler::findAll)
                GET("/search", taskHandler::search)
                GET("/{id}", taskHandler::findById)
                POST("", taskHandler::create)
                PUT("/{id}", taskHandler::update)
                DELETE("/{id}", taskHandler::delete)
            }
        }
    }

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

