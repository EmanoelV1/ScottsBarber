package com.example.scottsbarber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.scottsbarber.ui.screens.BarbeariaApp
import com.example.scottsbarber.ui.theme.ScottsBarberTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ScottsBarberTheme {
                BarbeariaApp()
            }
        }
    }
}