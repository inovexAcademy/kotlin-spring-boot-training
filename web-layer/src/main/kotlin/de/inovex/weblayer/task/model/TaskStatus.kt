package de.inovex.weblayer.task.model

import kotlinx.serialization.Serializable

/**
 * EXERCISE 1.2: Task Status Enumeration
 * 
 * Create an enum class with:
 * - Five status values: TODO, IN_PROGRESS, BLOCKED, DONE, CANCELLED
 * - displayName: Human-readable name (e.g., "To Do", "In Progress")
 * - isTerminal: true only for DONE and CANCELLED (work is finished)
 * - The @Serializable annotation for JSON serialization
 * 
 * Hints:
 * - Enum constructors can have multiple parameters
 * - Terminal states are ones where no more work will be done
 */
@Serializable
enum class TaskStatus(val displayName: String, val isTerminal: Boolean) {
    // TODO: Define the five status values with their properties
    PLACEHOLDER("Placeholder", false);
}
