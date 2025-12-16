package de.inovex.weblayer.task.model

import kotlinx.serialization.Serializable

/**
 * EXERCISE 1.1: Task Priority Enumeration
 * 
 * Create an enum class with:
 * - Four priority levels with increasing weights (1-4)
 * - The @Serializable annotation for JSON serialization
 * 
 * Hints:
 * - Enum values are defined as: VALUE_NAME(constructorArg)
 * - @Serializable enables kotlinx-serialization
 * - Enums are serialized by name automatically
 */
@Serializable
enum class TaskPriority(val weight: Int) {
    // TODO: Define LOW, MEDIUM, HIGH, CRITICAL with weights 1-4
    PLACEHOLDER(0);
}
