package de.inovex.persistencelayer.exercise

import de.inovex.persistencelayer.config.converter.TaskPriorityReadConverter
import de.inovex.persistencelayer.config.converter.TaskPriorityWriteConverter
import de.inovex.persistencelayer.config.converter.TaskStatusReadConverter
import de.inovex.persistencelayer.config.converter.TaskStatusWriteConverter
import de.inovex.persistencelayer.entity.TaskPriority
import de.inovex.persistencelayer.entity.TaskStatus
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * Tests for Exercise 3.1: R2DBC Converters
 * 
 * Run with: ./gradlew test --tests "*ConverterExerciseTest*"
 */
class ConverterExerciseTest {

    // =========================================================================
    // Exercise 3.1a: TaskPriority Write Converter
    // =========================================================================

    @Test
    fun `TaskPriorityWriteConverter should convert LOW to string`() {
        val converter = TaskPriorityWriteConverter()
        assertEquals("LOW", converter.convert(TaskPriority.LOW))
    }

    @Test
    fun `TaskPriorityWriteConverter should convert CRITICAL to string`() {
        val converter = TaskPriorityWriteConverter()
        assertEquals("CRITICAL", converter.convert(TaskPriority.CRITICAL))
    }

    // =========================================================================
    // Exercise 3.1b: TaskPriority Read Converter
    // =========================================================================

    @Test
    fun `TaskPriorityReadConverter should convert string to MEDIUM`() {
        val converter = TaskPriorityReadConverter()
        assertEquals(TaskPriority.MEDIUM, converter.convert("MEDIUM"))
    }

    @Test
    fun `TaskPriorityReadConverter should convert string to HIGH`() {
        val converter = TaskPriorityReadConverter()
        assertEquals(TaskPriority.HIGH, converter.convert("HIGH"))
    }

    // =========================================================================
    // Exercise 3.1c: TaskStatus Write Converter
    // =========================================================================

    @Test
    fun `TaskStatusWriteConverter should convert TODO to string`() {
        val converter = TaskStatusWriteConverter()
        assertEquals("TODO", converter.convert(TaskStatus.TODO))
    }

    @Test
    fun `TaskStatusWriteConverter should convert DONE to string`() {
        val converter = TaskStatusWriteConverter()
        assertEquals("DONE", converter.convert(TaskStatus.DONE))
    }

    // =========================================================================
    // Exercise 3.1d: TaskStatus Read Converter
    // =========================================================================

    @Test
    fun `TaskStatusReadConverter should convert string to IN_PROGRESS`() {
        val converter = TaskStatusReadConverter()
        assertEquals(TaskStatus.IN_PROGRESS, converter.convert("IN_PROGRESS"))
    }

    @Test
    fun `TaskStatusReadConverter should convert string to CANCELLED`() {
        val converter = TaskStatusReadConverter()
        assertEquals(TaskStatus.CANCELLED, converter.convert("CANCELLED"))
    }
}

