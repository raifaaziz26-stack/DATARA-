package com.datara.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.datara.app.data.repository.InMemoryDataraRepository
import com.datara.app.ui.screens.login.LoginScreen
import com.datara.app.ui.theme.DataraTheme
import com.datara.app.viewmodel.LoginViewModel
import org.junit.Rule
import org.junit.Test

class LoginSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loginScreenShowsDemoTitleAndButtons() {
        composeRule.setContent {
            DataraTheme {
                LoginScreen(
                    viewModel = LoginViewModel(InMemoryDataraRepository(delayMillis = 0)),
                    onLogin = {},
                    onRegisterClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Masuk (Mode Demonstrasi)").assertExists()
        composeRule.onNodeWithText("Masuk").assertExists()
        composeRule.onNodeWithText("Masuk cepat pasien simulasi").assertExists()
        composeRule.onNodeWithText("Masuk cepat tenaga kesehatan simulasi").assertExists()
    }
}
