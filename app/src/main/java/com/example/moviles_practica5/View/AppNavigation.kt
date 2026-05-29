package com.example.moviles_practica5.View

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviles_practica5.ViewModel.TableroViewModel
import com.example.moviles_practica5.ViewModel.TableroViewModelFactory

@Composable
fun AppNavigation() {
    var pantallaActual by rememberSaveable { mutableStateOf("menu") }
    var filas by rememberSaveable { mutableStateOf(4) }
    var columnas by rememberSaveable { mutableStateOf(9) }

    val context = LocalContext.current
    // Obtenemos el Application Context necesario para Room
    val application = context.applicationContext as Application

    // Instancia temporal compartida para leer los Scores desde el Menú si se requiere
    val menuViewModel: TableroViewModel = viewModel(
        factory = TableroViewModelFactory(application, filas, columnas)
    )

    when (pantallaActual) {
        "menu" -> {
            MenuView(
                filas = filas,
                columnas = columnas,
                onFilasChange = { filas = it },
                onColumnasChange = { columnas = it },
                onContinuarJuego = { pantallaActual = "tablero" },
                onNuevoJuego = { pantallaActual = "nuevo_juego" },
                viewModelHistorial = menuViewModel // Le enviamos el VM para que consulte Room
            )
        }
        "tablero", "nuevo_juego" -> {
            androidx.compose.runtime.key(filas, columnas) {
                val viewModel: TableroViewModel = viewModel(
                    factory = TableroViewModelFactory(application, filas, columnas)
                )

                LaunchedEffect(pantallaActual) {
                    if (pantallaActual == "nuevo_juego") {
                        viewModel.iniciarJuego(filas, columnas)
                        pantallaActual = "tablero"
                    }
                }

                TableroScreen(
                    viewModel = viewModel,
                    onRegresar = { pantallaActual = "menu" }
                )
            }
        }
    }
}