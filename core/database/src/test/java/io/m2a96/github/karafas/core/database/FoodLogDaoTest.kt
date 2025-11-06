package io.m2a96.github.karafas.core.database

import io.m2a96.github.karafas.core.database.model.FoodLog
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*
import java.time.Instant

class FoodLogDaoTest {
    
    @Test
    fun testFoodLogEntityCreation() {
        // Test that we can create a FoodLog entity with all required fields
        val currentTime = Instant.now().epochSecond
        val foodLog = FoodLog(
            id = "test-id",
            foodTitle = "Test Food",
            unit = "piece",
            amount = 1,
            createdAt = currentTime,
            epochDay = 19723 // Example epoch day
        )
        
        // Verify all fields are set correctly
        assertEquals("test-id", foodLog.id)
        assertEquals("Test Food", foodLog.foodTitle)
        assertEquals("piece", foodLog.unit)
        assertEquals(1, foodLog.amount)
        assertEquals(currentTime, foodLog.createdAt)
        assertEquals(19723, foodLog.epochDay)
    }
    
    @Test
    fun testFoodLogBasicProperties() {
        // Test basic properties of FoodLog
        val foodLog = FoodLog(
            id = "test-id",
            foodTitle = "Test Food",
            unit = "gram",
            amount = 100,
            createdAt = Instant.now().epochSecond,
            epochDay = 19723
        )
        
        // Verify basic properties
        assertEquals("test-id", foodLog.id)
        assertEquals("Test Food", foodLog.foodTitle)
        assertEquals("gram", foodLog.unit)
        assertEquals(100, foodLog.amount)
        assertEquals(19723, foodLog.epochDay)
    }
    
    @Test
    fun testFoodLogTimestampAndEpochDay() {
        // Test timestamp and epoch day calculation
        val currentTime = Instant.parse("2024-01-15T12:00:00Z").epochSecond
        val epochDay = 19723L // January 15, 2024
        
        val foodLog = FoodLog(
            id = "test-id",
            foodTitle = "Test Food",
            unit = "piece",
            amount = 1,
            createdAt = currentTime,
            epochDay = epochDay
        )
        
        // Verify timestamp and epoch day are correctly stored
        assertEquals(currentTime, foodLog.createdAt)
        assertEquals(epochDay, foodLog.epochDay)
    }
}