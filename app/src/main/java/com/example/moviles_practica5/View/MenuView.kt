package com.example.moviles_practica5.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moviles_practica5.ViewModel.TableroViewModel

@Composable
fun MenuView(
    filas: Int,
    columnas: Int,
    onFilasChange: (Int) -> Unit,
    onColumnasChange: (Int) -> Unit,
    onContinuarJuego: () -> Unit,
    onNuevoJuego: () -> Unit,
    viewModelHistorial: TableroViewModel // Añadido para acceder a Room
) {
    var mostrarDialogo by remember { mutableStateOf(false) }
    var mostrarScores by remember { mutableStateOf(false) }

    // Observamos el historial de Room de forma segura en Compose
    val historialPuntuaciones by viewModelHistorial.historialPuntuaciones.collectAsStateWithLifecycle()

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "Number Match",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.displaySmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onContinuarJuego,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Continuar Juego", fontSize = 16.sp)
            }

            Button(
                onClick = onNuevoJuego,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Nuevo Juego", fontSize = 16.sp)
            }

            OutlinedButton(
                onClick = { mostrarScores = true }, // Abre el diálogo de Scores
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Scores", fontSize = 16.sp)
            }

            OutlinedButton(
                onClick = { mostrarDialogo = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Modificar tablero", fontSize = 16.sp)
            }
        }
    }

    // Modal de Historial de Puntuaciones (Room)
    if (mostrarScores) {
        AlertDialog(
            onDismissRequest = { mostrarScores = false },
            title = { Text(text = "Historial de Puntuaciones", fontWeight = FontWeight.Bold) },
            text = {
                if (historialPuntuaciones.isEmpty()) {
                    Text("Aún no hay partidas registradas.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 250.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(historialPuntuaciones) { registro ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Score: ${registro.puntos} pts", fontWeight = FontWeight.SemiBold)
                                    Text(text = registro.fecha, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarScores = false }) {
                    Text("Cerrar")
                }
            }
        )
    }

    if (mostrarDialogo) {
        DialogModificarTablero(
            filas = filas,
            columnas = columnas,
            onFilasChange = onFilasChange,
            onColumnasChange = onColumnasChange,
            onConfirmar = { mostrarDialogo = false },
            onDismiss = { mostrarDialogo = false }
        )
    }
}

@Composable
fun DialogModificarTablero(
    filas: Int,
    columnas: Int,
    onFilasChange: (Int) -> Unit,
    onColumnasChange: (Int) -> Unit,
    onConfirmar: () -> Unit,
    onDismiss: () -> Unit
) {
    var filasTexto by remember { mutableStateOf(filas.toString()) }
    var columnasTexto by remember { mutableStateOf(columnas.toString()) }
    var errorFilas by remember { mutableStateOf("") }
    var errorColumnas by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Configurar tablero",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = filasTexto,
                    onValueChange = { input ->
                        filasTexto = input
                        val num = input.toIntOrNull()
                        when {
                            num == null -> errorFilas = "Ingresa un número válido"
                            num < 4    -> errorFilas = "Mínimo 4 filas"
                            num > 10    -> errorFilas = "Máximo 15 filas"
                            else       -> { errorFilas = ""; onFilasChange(num) }
                        }
                    },
                    label = { Text("Filas (4-10)") },
                    isError = errorFilas.isNotEmpty(),
                    supportingText = {
                        if (errorFilas.isNotEmpty())
                            Text(errorFilas, color = MaterialTheme.colorScheme.error)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = columnasTexto,
                    onValueChange = { input ->
                        columnasTexto = input
                        val num = input.toIntOrNull()
                        when {
                            num == null -> errorColumnas = "Ingresa un número válido"
                            num < 9    -> errorColumnas = "Mínimo 9 columnas"
                            num > 15    -> errorColumnas = "Máximo 15 columnas"
                            else       -> { errorColumnas = ""; onColumnasChange(num) }
                        }
                    },
                    label = { Text("Columnas (9-15)") },
                    isError = errorColumnas.isNotEmpty(),
                    supportingText = {
                        if (errorColumnas.isNotEmpty())
                            Text(errorColumnas, color = MaterialTheme.colorScheme.error)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = onConfirmar,
                    enabled = errorFilas.isEmpty() && errorColumnas.isEmpty() &&
                            filasTexto.isNotEmpty() && columnasTexto.isNotEmpty(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Confirmar")
                }
            }
        }
    }
}