package de.inovex.servicelayer.task.exception

/**
 * Exception thrown when task validation fails.
 * Contains validation error messages.
 */
class ValidationException(message: String) : RuntimeException(message)

