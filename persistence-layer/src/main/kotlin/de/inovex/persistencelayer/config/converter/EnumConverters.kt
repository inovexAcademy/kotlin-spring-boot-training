package de.inovex.persistencelayer.config.converter

import de.inovex.persistencelayer.entity.TaskPriority
import de.inovex.persistencelayer.entity.TaskStatus
import org.springframework.core.convert.converter.Converter
import org.springframework.data.convert.ReadingConverter
import org.springframework.data.convert.WritingConverter

/**
 * EXERCISE 3.1: R2DBC Converters
 * 
 * R2DBC doesn't automatically convert between enums and database columns.
 * We need to provide custom converters.
 * 
 * @WritingConverter: Converts Kotlin type -> Database type (when saving)
 * @ReadingConverter: Converts Database type -> Kotlin type (when loading)
 * 
 * These converters must be registered in DatabaseConfiguration.
 */

// =============================================================================
// EXERCISE 3.1a: TaskPriority Write Converter
// =============================================================================

/**
 * TODO: Implement the converter that converts TaskPriority enum to String.
 * 
 * This is used when saving to the database.
 * 
 * Hint: Use the enum's .name property to get the String representation.
 */
@WritingConverter
class TaskPriorityWriteConverter : Converter<TaskPriority, String> {
    override fun convert(source: TaskPriority): String {
        TODO("Exercise 3.1a: Convert TaskPriority to String")
    }
}

// =============================================================================
// EXERCISE 3.1b: TaskPriority Read Converter
// =============================================================================

/**
 * TODO: Implement the converter that converts String to TaskPriority enum.
 * 
 * This is used when loading from the database.
 * 
 * Hint: Use TaskPriority.valueOf(source) to convert String to enum.
 */
@ReadingConverter
class TaskPriorityReadConverter : Converter<String, TaskPriority> {
    override fun convert(source: String): TaskPriority {
        TODO("Exercise 3.1b: Convert String to TaskPriority")
    }
}

// =============================================================================
// EXERCISE 3.1c: TaskStatus Write Converter
// =============================================================================

/**
 * TODO: Implement the converter that converts TaskStatus enum to String.
 */
@WritingConverter
class TaskStatusWriteConverter : Converter<TaskStatus, String> {
    override fun convert(source: TaskStatus): String {
        TODO("Exercise 3.1c: Convert TaskStatus to String")
    }
}

// =============================================================================
// EXERCISE 3.1d: TaskStatus Read Converter
// =============================================================================

/**
 * TODO: Implement the converter that converts String to TaskStatus enum.
 */
@ReadingConverter
class TaskStatusReadConverter : Converter<String, TaskStatus> {
    override fun convert(source: String): TaskStatus {
        TODO("Exercise 3.1d: Convert String to TaskStatus")
    }
}

