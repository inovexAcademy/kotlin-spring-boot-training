package de.inovex.servicelayer.task.validation

import de.inovex.servicelayer.task.CreateTaskRequest
import de.inovex.servicelayer.task.exception.ValidationException

/**
 * Validates task creation requests according to business rules.
 * Encapsulates validation logic separate from service implementation.
 */
object TaskValidator {

    private const val MIN_NAME_LENGTH = 3
    private const val MAX_NAME_LENGTH = 100
    private const val MAX_DESCRIPTION_LENGTH = 500
    private const val MAX_TAGS_COUNT = 10

    /**
     * Validates a task creation request.
     * @throws ValidationException if validation fails
     */
    fun validate(request: CreateTaskRequest) {
        val errors = mutableListOf<String>()

        validateName(request.name, errors)
        validateDescription(request.description, errors)
        validateTags(request.tags, errors)

        if (errors.isNotEmpty()) {
            throw ValidationException("Validation failed: ${errors.joinToString("; ")}")
        }
    }

    private fun validateName(name: String, errors: MutableList<String>) {
        when {
            name.isBlank() -> errors.add("Task name cannot be blank")
            name.trim().length < MIN_NAME_LENGTH -> errors.add("Task name must be at least $MIN_NAME_LENGTH characters")
            name.length > MAX_NAME_LENGTH -> errors.add("Task name cannot exceed $MAX_NAME_LENGTH characters")
        }
    }

    private fun validateDescription(description: String?, errors: MutableList<String>) {
        description?.let {
            if (it.length > MAX_DESCRIPTION_LENGTH) {
                errors.add("Description cannot exceed $MAX_DESCRIPTION_LENGTH characters")
            }
        }
    }

    private fun validateTags(tags: Set<String>, errors: MutableList<String>) {
        if (tags.size > MAX_TAGS_COUNT) {
            errors.add("Maximum $MAX_TAGS_COUNT tags allowed")
        }
    }
}

