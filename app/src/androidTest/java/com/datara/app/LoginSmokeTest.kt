package com.datara.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class LoginSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loginScreenShowsBrandAndButton() {
        composeRule.setContent { DataraApp() }

        composeRule.onNodeWithText("DATARA").assertIsDisplayed()
        composeRule.onNodeWithText("Masuk").assertIsDisplayed()
    }
}
