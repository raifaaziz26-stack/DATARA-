package com.datara.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.datara.app.ui.screens.login.LoginScreen
import com.datara.app.ui.theme.DataraTheme
import org.junit.Rule
import org.junit.Test

class LoginSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loginScreenShowsDemoTitleAndButton() {
        composeRule.setContent {
            DataraTheme {
                LoginScreen(onLogin = {})
            }
        }

        composeRule.onNodeWithText("Masuk (Mode Demonstrasi)").assertExists()
        composeRule.onNodeWithText("Masuk").assertExists()
    }
}
