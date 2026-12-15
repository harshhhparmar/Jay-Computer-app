package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NavigationFlowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun navigateHomeToServicesAndBackToHomeViaBottomBar() {
        composeTestRule.setContent {
            MyApplicationTheme {
                AppNavigation()
            }
        }

        // Start on Home
        composeTestRule.onNodeWithText("Popular Services").assertIsDisplayed()

        // Go to Services via bottom navigation tab
        composeTestRule.onNodeWithTag("nav_services").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("All Services").assertIsDisplayed()
        composeTestRule.onNodeWithTag("services_grid").assertIsDisplayed()

        // Return to Home via bottom navigation tab
        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Popular Services").assertIsDisplayed()
    }

    @Test
    fun navigateHomeToServicesViaExploreAndBackViaTopBarButton() {
        composeTestRule.setContent {
            MyApplicationTheme {
                AppNavigation()
            }
        }

        // Navigate via Hero Explore Services button
        composeTestRule.onNodeWithTag("explore_services_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("All Services").assertIsDisplayed()

        // Return to Home via Services TopAppBar Back button
        composeTestRule.onNodeWithTag("services_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Popular Services").assertIsDisplayed()
    }

    @Test
    fun navigateHomeToServicesToDetailsAndBackToHome() {
        composeTestRule.setContent {
            MyApplicationTheme {
                AppNavigation()
            }
        }

        composeTestRule.onNodeWithTag("nav_services").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("service_tile_aadhaar-update").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Service Details").assertIsDisplayed()

        // Return directly to Home via Home bottom tab
        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Popular Services").assertIsDisplayed()
    }
}
