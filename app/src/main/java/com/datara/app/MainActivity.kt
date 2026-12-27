package com.datara.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.datara.app.ui.DataraApp
import com.datara.app.ui.theme.DataraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as DataraApplication).container
        setContent {
            DataraTheme {
                DataraApp(container)
            }
        }
    }
}
