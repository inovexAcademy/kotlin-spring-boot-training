//package de.inovex.weblayer.task
//
//import org.springframework.context.annotation.Bean
//import org.springframework.context.annotation.Configuration
//import org.springframework.http.HttpStatus
//import org.springframework.http.MediaType
//import org.springframework.web.servlet.function.RouterFunction
//import org.springframework.web.servlet.function.ServerRequest
//import org.springframework.web.servlet.function.ServerResponse
//import org.springframework.web.servlet.function.body
//import org.springframework.web.servlet.function.router
//
//@Configuration
//class TaskRouter(
//    private val taskService: TaskService
//) {
//    @Bean
//    fun taskRoutes(): RouterFunction<ServerResponse> = router {
//        "/api/tasks".nest {
//            POST("", ::createTask)
//            GET("", ::getAllTasks)
//            GET("/{id}", ::getTaskById)
//            DELETE("/{id}", ::deleteTask)
//        }
//    }
//
//    private fun createTask(request: ServerRequest): ServerResponse {
//        val createRequest = request.body<CreateTaskRequest>()
//        val createdTask = taskService.create(createRequest)
//        return ServerResponse.status(HttpStatus.CREATED)
//            .contentType(MediaType.APPLICATION_JSON)
//            .body(createdTask)
//    }
//
//    private fun getAllTasks(request: ServerRequest): ServerResponse {
//        val groupId = request.param("groupId").orElse(null)
//        val tasks = taskService.getAll(groupId)
//        return ServerResponse.ok()
//            .contentType(MediaType.APPLICATION_JSON)
//            .body(tasks)
//    }
//
//    private fun getTaskById(request: ServerRequest): ServerResponse {
//        val id = request.pathVariable("id").toLong()
//        val task = taskService.getById(id)
//        return if (task != null) {
//            ServerResponse.ok()
//                .contentType(MediaType.APPLICATION_JSON)
//                .body(task)
//        } else {
//            ServerResponse.notFound().build()
//        }
//    }
//
//    private fun deleteTask(request: ServerRequest): ServerResponse {
//        val id = request.pathVariable("id").toLong()
//        taskService.delete(id)
//        return ServerResponse.noContent().build()
//    }
//}
//
