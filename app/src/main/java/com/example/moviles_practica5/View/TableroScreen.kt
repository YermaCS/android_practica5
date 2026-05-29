package com.example.moviles_practica5.View

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviles_practica5.Model.Casilla
import com.example.moviles_practica5.ViewModel.TableroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableroScreen(
    viewModel: TableroViewModel = viewModel(),
    onRegresar: () -> Unit = {}
) {
    val casillas by viewModel.casillas.collectAsStateWithLifecycle()
    val puntuacion by viewModel.puntuacion.collectAsStateWithLifecycle()
    val puntuaje by viewModel.puntuaje.collectAsStateWithLifecycle()
    val juegoTerminado by viewModel.juegoTerminado.collectAsStateWithLifecycle()
    val juegoSinMovimientos by viewModel.juegoSinMovimientos.collectAsStateWithLifecycle()
    val hayHistorial by viewModel.hayHistorial.collectAsStateWithLifecycle()
    val filasAgregadas by viewModel.filasAgregadas.collectAsStateWithLifecycle()
    val concordanciasPendientes by viewModel.concordanciasPendientes.collectAsStateWithLifecycle()
    val pista by viewModel.pista.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Control local para mostrar/ocultar el diálogo de Room
    var mostrarHistorialScores by remember { mutableStateOf(false) }
    val historialPuntuaciones by viewModel.historialPuntuaciones.collectAsStateWithLifecycle()

    LaunchedEffect(juegoSinMovimientos) {
        if (concordanciasPendientes == 0 &&
            filasAgregadas < TableroViewModel.MAX_FILAS_AGREGADAS
        ) {
            snackbarHostState.showSnackbar("No hay concordancias. ¡Agrega una fila!")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.deshacer() },
                        enabled = hayHistorial
                    ) {
                        Text(text = "↺", fontSize = 20.sp)
                    }
                    Text(
                        text = "Pendientes: $concordanciasPendientes",
                        modifier = Modifier.padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Encontrados: $puntuacion",
                        modifier = Modifier.padding(end = 16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.agregarNuevaFila() },
                    enabled = filasAgregadas < TableroViewModel.MAX_FILAS_AGREGADAS,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (filasAgregadas < TableroViewModel.MAX_FILAS_AGREGADAS)
                            "Agregar fila (${TableroViewModel.MAX_FILAS_AGREGADAS - filasAgregadas})"
                        else
                            "Límite alcanzado",
                        fontSize = 13.sp
                    )
                }
                Button(
                    onClick = { viewModel.mostrarPista() },
                    enabled = concordanciasPendientes > 0 ||
                            filasAgregadas < TableroViewModel.MAX_FILAS_AGREGADAS,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "💡 Pista", fontSize = 13.sp)
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⭐ $puntuaje",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                TableroGrid(
                    casillas = casillas,
                    columnas = viewModel.COLUMNAS,
                    pista = pista,
                    onCasillaClick = {
                        viewModel.limpiarPista()
                        viewModel.onCasillaClick(it)
                    }
                )

                if (juegoSinMovimientos) {
                    DialogSinMovimientos(
                        puntuacion = puntuaje,
                        onReiniciar = { viewModel.iniciarJuego() },
                        onRegresar = onRegresar
                    )
                }
            }
        }
    }
}

@Composable
fun TableroGrid(
    casillas: List<Casilla>,
    columnas: Int,
    pista: Pair<Int, Int>?,
    onCasillaClick: (Int) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columnas),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(items = casillas, key = { it.id }) { casilla ->
            CasillaItem(
                casilla = casilla,
                esPista = pista?.first == casilla.id || pista?.second == casilla.id,
                onClick = { onCasillaClick(casilla.id) }
            )
        }
    }
}

@Composable
fun CasillaItem(
    casilla: Casilla,
    esPista: Boolean = false,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            casilla.estaEliminada    -> Color.Transparent
            esPista                  -> Color(0xFFFFD700)
            casilla.estaSeleccionada -> MaterialTheme.colorScheme.primaryContainer
            else                     -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "bgColor"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(enabled = casilla.estaActiva, onClick = onClick)
    ) {
        if (!casilla.estaEliminada) {
            Text(
                text = casilla.valor.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = when {
                    esPista                  -> Color.Black
                    casilla.estaSeleccionada -> MaterialTheme.colorScheme.onPrimaryContainer
                    else                     -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
fun DialogSinMovimientos(
    puntuacion: Int,
    onReiniciar: () -> Unit,
    onRegresar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Sin movimientos disponibles") },
        text = { Text("No quedan concordancias posibles ni filas disponibles.\nPuntuación final: $puntuacion puntos.\n¡Tu récord ha sido guardado con éxito!") },
        confirmButton = {
            Button(onClick = onReiniciar) { Text("Jugar de nuevo") }
        },
        dismissButton = {
            OutlinedButton(onClick = onRegresar) { Text("Menú principal") }
        }
    )
}