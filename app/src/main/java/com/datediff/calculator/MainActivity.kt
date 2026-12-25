package com.datediff.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.datediff.calculator.ui.DateDifferenceScreen
import com.datediff.calculator.ui.theme.DateDifferenceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DateDifferenceTheme {
                DateDifferenceScreen()
            }
        }
    }
}
