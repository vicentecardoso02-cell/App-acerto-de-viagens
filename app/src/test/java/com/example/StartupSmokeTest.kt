package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupSmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchesAuthGateAndRegistersTruckerWithoutCrashing() {
        composeRule.onNodeWithTag("auth_role_trucker").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_role_company").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_role_driver").assertIsDisplayed()

        // Driver mode hides registration tab
        composeRule.onNodeWithTag("auth_role_driver").performClick()
        composeRule.onNodeWithTag("auth_tab_register").assertDoesNotExist()

        // Switch back to Trucker, register, and enter dashboard
        composeRule.onNodeWithTag("auth_role_trucker").performClick()
        composeRule.onNodeWithTag("auth_tab_register").performClick()
        composeRule.onNodeWithTag("auth_login_input").performTextInput("caminhoneiro1")
        composeRule.onNodeWithTag("auth_password_input").performTextInput("1234")
        composeRule.onNodeWithTag("auth_confirm_password_input").performTextInput("1234")
        composeRule.onNodeWithTag("auth_submit_button").performClick()

        composeRule.waitForIdle()
    }
}
