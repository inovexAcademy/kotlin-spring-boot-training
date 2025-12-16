package de.inovex.servicelayer.task.repository

/**
 * Domain entity representing a TaskGroup.
 * Groups can contain multiple tasks and track task counts.
 */
data class TaskGroup(
    val id: String,
    val name: String,
    val description: String? = null,
    var taskCount: Long = 0L
) {
    fun incrementTaskCount() {
        taskCount++
    }

    fun decrementTaskCount() {
        if (taskCount > 0) {
            taskCount--
        }
    }
}

