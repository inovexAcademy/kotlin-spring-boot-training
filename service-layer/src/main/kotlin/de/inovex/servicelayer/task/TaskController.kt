package de.inovex.servicelayer.task

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/tasks")
class TaskController(
    private val taskService: TaskService
) {

    // POST /api/tasks
    @PostMapping
    fun createTask(@RequestBody request: CreateTaskRequest): ResponseEntity<TaskResponse> {
        val createdTask = taskService.create(request)
        // Returns HTTP 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask)
    }

    // GET /api/tasks?groupId=work
    @GetMapping
    fun getTasks(@RequestParam(required = false) groupId: String?): ResponseEntity<List<TaskResponse>> {
        val tasks = taskService.getAll(groupId)
        return ResponseEntity.ok(tasks)
    }

    // GET /api/tasks/{id}
    @GetMapping("/{id}")
    fun getTaskById(@PathVariable id: Long): ResponseEntity<TaskResponse> {
        val task = taskService.getById(id)

        return if (task != null) {
            ResponseEntity.ok(task)
        } else {
            // Returns HTTP 404 Not Found
            ResponseEntity.notFound().build()
        }
    }

    // DELETE /api/tasks/{id}
    @DeleteMapping("/{id}")
    fun deleteTask(@PathVariable id: Long): ResponseEntity<Void> {
        taskService.delete(id)
        // Returns HTTP 204 No Content
        return ResponseEntity.noContent().build()
    }
}

