package com.example.moviles_practica5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.moviles_practica5.ui.theme.Moviles_practica5Theme
import com.example.moviles_practica5.View.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Moviles_practica5Theme {
                AppNavigation()
            }
        }
    }
}