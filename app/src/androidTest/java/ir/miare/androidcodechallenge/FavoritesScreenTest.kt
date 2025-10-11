package ir.miare.androidcodechallenge

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import ir.miare.androidcodechallenge.app.MainActivity
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class FavoritesScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
        
        // Navigate to the favorites screen
        composeTestRule.waitForIdle()
        Thread.sleep(1000) // Wait for data to load
        composeTestRule.onNodeWithContentDescription("View favorites").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun favoritesScreen_displaysTitle() {
        // Verify that the favorites screen title is displayed
        composeTestRule.onNodeWithText("Favorites").assertIsDisplayed()
    }

    @Test
    fun emptyFavorites_showsEmptyState() {
        // This test assumes no favorites are selected initially
        // If there are favorites by default, this test might need adjustment
        
        // Check for empty state message
        composeTestRule.onNodeWithText("No favorites yet").assertIsDisplayed()
    }

    @Test
    fun addAndRemoveFavorite_updatesUI() {
        // Navigate back to players list
        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()
        composeTestRule.waitForIdle()
        
        // Follow a player
        Thread.sleep(1000) // Wait for data to load
        composeTestRule.onNodeWithContentDescription("Follow player").performClick()
        
        // Navigate back to favorites
        composeTestRule.onNodeWithContentDescription("View favorites").performClick()
        composeTestRule.waitForIdle()
        
        // Verify the player appears in favorites
        // Note: This assumes the player name is visible. Adjust based on your UI.
        Thread.sleep(1000)
        
        // Unfollow the player from favorites screen
        composeTestRule.onNodeWithContentDescription("Unfollow player").performClick()
        
        // Verify the empty state is shown again
        composeTestRule.onNodeWithText("No favorites yet").assertIsDisplayed()
    }

    @Test
    fun navigateBackToPlayersList() {
        // Verify we can navigate back to the players list
        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()
        
        // Verify we're back on the players list screen
        composeTestRule.onNodeWithText("Players").assertIsDisplayed()
    }
}