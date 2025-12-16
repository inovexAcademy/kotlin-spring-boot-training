package de.inovex.servicelayer.task

interface TaskService {
    fun create(request: CreateTaskRequest): TaskResponse
    fun getAll(groupId: String?): List<TaskResponse>
    fun getById(id: Long): TaskResponse?
    fun delete(id: Long)
}

