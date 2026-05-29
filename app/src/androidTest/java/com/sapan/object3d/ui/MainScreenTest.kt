package com.sapan.object3d.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import com.sapan.object3d.ui.screens.MainScreen
import com.sapan.object3d.ui.theme.Object3DTheme
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI Tests for the MainScreen.
 */
class MainScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mainScreen_initialState_showsEmptyMessage() {
        composeTestRule.setContent {
            Object3DTheme {
                MainScreen()
            }
        }

        // Verify the empty state message is shown
        composeTestRule.onNodeWithText("Tap + to add a model").assertIsDisplayed()
    }

    @Test
    fun clickingAddButton_showsDropdownMenu() {
        composeTestRule.setContent {
            Object3DTheme {
                MainScreen()
            }
        }

        // Click the FAB
        composeTestRule.onNodeWithText("+").performClick()

        // Verify that at least one model name from the repository is visible in the menu
        // We know "Boat" is in the default repository list
        composeTestRule.onNodeWithText("Boat").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pick Local (.glb)").assertIsDisplayed()
    }
}
