package com.fikri.hafalanquran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fikri.hafalanquran.ui.navigation.AppNavHost
import com.fikri.hafalanquran.ui.theme.HafalanQuranTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HafalanQuranTheme {
                AppNavHost()
            }
        }
    }
}
