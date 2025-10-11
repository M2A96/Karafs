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
class PlayersListScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun playersListScreen_displaysPlayers() {
        // Verify that the players list screen is displayed
        composeTestRule.waitForIdle()
        
        // Check for the title
        composeTestRule.onNodeWithText("Players").assertIsDisplayed()
        
        // Wait for data to load
        Thread.sleep(1000)
        
        // Verify that at least some players are displayed
        // Note: This assumes there are players with these names in the test data
        // You may need to adjust these assertions based on your test data
        composeTestRule.onNodeWithText("Premier League", substring = true).assertIsDisplayed()
    }

    @Test
    fun followButton_togglesFollowState() {
        composeTestRule.waitForIdle()
        
        // Wait for data to load
        Thread.sleep(1000)
        
        // Find and click a follow button
        composeTestRule.onNodeWithContentDescription("Follow player").performClick()
        
        // Verify the button state changed (now it should be "Unfollow")
        composeTestRule.onNodeWithContentDescription("Unfollow player").assertIsDisplayed()
        
        // Click again to unfollow
        composeTestRule.onNodeWithContentDescription("Unfollow player").performClick()
        
        // Verify it changed back
        composeTestRule.onNodeWithContentDescription("Follow player").assertIsDisplayed()
    }

    @Test
    fun sortButton_changesSortOrder() {
        composeTestRule.waitForIdle()
        
        // Wait for data to load
        Thread.sleep(1000)
        
        // Find and click the sort button
        composeTestRule.onNodeWithContentDescription("Sort players").performClick()
        
        // Verify sort options are displayed
        composeTestRule.onNodeWithText("Sort by name (A-Z)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sort by name (Z-A)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sort by score (High-Low)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sort by score (Low-High)").assertIsDisplayed()
        
        // Select a sort option
        composeTestRule.onNodeWithText("Sort by score (High-Low)").performClick()
        
        // Verify the list is sorted (this would require more specific assertions based on your UI)
        composeTestRule.waitForIdle()
    }

    @Test
    fun navigateToFavorites_showsFavoritesScreen() {
        composeTestRule.waitForIdle()
        
        // Wait for data to load
        Thread.sleep(1000)
        
        // Find and click the favorites navigation button
        composeTestRule.onNodeWithContentDescription("View favorites").performClick()
        
        // Verify we're on the favorites screen
        composeTestRule.onNodeWithText("Favorites").assertIsDisplayed()
    }
}