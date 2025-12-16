package de.inovex.weblayer.task.model

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Unit tests for Exercise 1.1: TaskPriority enum
 * 
 * Run with: ./gradlew test --tests "*TaskPriorityTest*"
 */
class TaskPriorityTest {

    @Test
    fun `should have four priority levels`() {
        val priorities = TaskPriority.entries
        assertEquals(4, priorities.size, "Expected 4 priority levels: LOW, MEDIUM, HIGH, CRITICAL")
    }

    @Test
    fun `should have LOW priority with weight 1`() {
        val low = TaskPriority.entries.find { it.name == "LOW" }
        assertTrue(low != null, "LOW priority should exist")
        assertEquals(1, low.weight, "LOW should have weight 1")
    }

    @Test
    fun `should have MEDIUM priority with weight 2`() {
        val medium = TaskPriority.entries.find { it.name == "MEDIUM" }
        assertTrue(medium != null, "MEDIUM priority should exist")
        assertEquals(2, medium.weight, "MEDIUM should have weight 2")
    }

    @Test
    fun `should have HIGH priority with weight 3`() {
        val high = TaskPriority.entries.find { it.name == "HIGH" }
        assertTrue(high != null, "HIGH priority should exist")
        assertEquals(3, high.weight, "HIGH should have weight 3")
    }

    @Test
    fun `should have CRITICAL priority with weight 4`() {
        val critical = TaskPriority.entries.find { it.name == "CRITICAL" }
        assertTrue(critical != null, "CRITICAL priority should exist")
        assertEquals(4, critical.weight, "CRITICAL should have weight 4")
    }

    @Test
    fun `priorities should be sortable by weight`() {
        val sorted = TaskPriority.entries.sortedBy { it.weight }
        assertEquals("LOW", sorted[0].name)
        assertEquals("MEDIUM", sorted[1].name)
        assertEquals("HIGH", sorted[2].name)
        assertEquals("CRITICAL", sorted[3].name)
    }
}
