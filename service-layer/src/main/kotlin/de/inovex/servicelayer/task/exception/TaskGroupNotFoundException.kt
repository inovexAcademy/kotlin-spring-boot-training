package de.inovex.servicelayer.task.exception

/**
 * Exception thrown when a task group is not found.
 */
class TaskGroupNotFoundException(groupId: String) : RuntimeException("Task group with id '$groupId' not found")

