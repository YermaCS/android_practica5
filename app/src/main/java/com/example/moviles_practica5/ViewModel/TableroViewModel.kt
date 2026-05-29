package com.example.moviles_practica5.ViewModel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviles_practica5.Model.AppDatabase
import com.example.moviles_practica5.Model.Casilla
import com.example.moviles_practica5.Model.PuntuacionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TableroViewModel(
    application: Application,
    private var numFilas: Int = 2,
    private var numColumnas: Int = 9
) : ViewModel() {

    private val db = AppDatabase.getDatabase(application)
    private val puntuacionDao = db.puntuacionDao()

    val historialPuntuaciones = puntuacionDao.obtenerTodasLasPuntuaciones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val COLUMNAS get() = numColumnas
    private val TOTAL_CASILLAS get() = numFilas * numColumnas

    private val historial = ArrayDeque<Triple<List<Casilla>, Int, Int>>()

    private val _hayHistorial = MutableStateFlow(false)
    val hayHistorial: StateFlow<Boolean> = _hayHistorial.asStateFlow()

    private val _casillas = MutableStateFlow<List<Casilla>>(emptyList())
    val casillas: StateFlow<List<Casilla>> = _casillas.asStateFlow()

    private val _puntuacion = MutableStateFlow(0)
    val puntuacion: StateFlow<Int> = _puntuacion.asStateFlow()

    private val _puntuaje = MutableStateFlow(0)
    val puntuaje: StateFlow<Int> = _puntuaje.asStateFlow()

    private val _juegoTerminado = MutableStateFlow(false)
    val juegoTerminado: StateFlow<Boolean> = _juegoTerminado.asStateFlow()

    private val _filasAgregadas = MutableStateFlow(0)
    val filasAgregadas: StateFlow<Int> = _filasAgregadas.asStateFlow()

    private val _concordanciasPendientes = MutableStateFlow(0)
    val concordanciasPendientes: StateFlow<Int> = _concordanciasPendientes.asStateFlow()

    private val _juegoSinMovimientos = MutableStateFlow(false)
    val juegoSinMovimientos: StateFlow<Boolean> = _juegoSinMovimientos.asStateFlow()

    private val _pista = MutableStateFlow<Pair<Int, Int>?>(null)
    val pista: StateFlow<Pair<Int, Int>?> = _pista.asStateFlow()

    companion object {
        const val MAX_FILAS_AGREGADAS = 5
    }

    init {
        iniciarJuego()
    }

    fun iniciarJuego(nuevasFilas: Int = numFilas, nuevasColumnas: Int = numColumnas) {
        numFilas = nuevasFilas
        numColumnas = nuevasColumnas
        historial.clear()
        _hayHistorial.value = false
        _filasAgregadas.value = 0
        _puntuacion.value = 0
        _puntuaje.value = 0
        _juegoTerminado.value = false
        _juegoSinMovimientos.value = false
        val nuevasCasillas = List(nuevasFilas * nuevasColumnas) { index ->
            Casilla(id = index, valor = (1..9).random())
        }
        _casillas.value = nuevasCasillas
        actualizarEstado(nuevasCasillas)
    }

    private fun registrarPartidaPerdida() {
        viewModelScope.launch {
            val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val fechaActual = formatoFecha.format(Date())

            val nuevaPuntuacion = PuntuacionEntity(
                puntos = _puntuaje.value,
                fecha = fechaActual
            )
            puntuacionDao.insertarPuntuacion(nuevaPuntuacion)
        }
    }

    fun mostrarPista() {
        val casillas = _casillas.value
        val activas = casillas.filter { it.estaActiva }
        for (i in activas.indices) {
            for (j in i + 1 until activas.size) {
                if (activas[i].cumpleCondicionNumerica(activas[j]) &&
                    sonAdyacentes(activas[i], activas[j], casillas)
                ) {
                    _pista.value = activas[i].id to activas[j].id
                    return
                }
            }
        }
        _pista.value = null
    }

    fun limpiarPista() {
        _pista.value = null
    }

    private fun guardarEstado() {
        historial.addLast(Triple(_casillas.value, _puntuacion.value, _puntuaje.value))
        _hayHistorial.value = true
    }

    fun deshacer() {
        if (historial.isEmpty()) return
        val (casillasAnteriores, puntuacionAnterior, puntuajeAnterior) = historial.removeLast()

        if (casillasAnteriores.size < _casillas.value.size) {
            _filasAgregadas.value -= 1
        }

        _casillas.value = casillasAnteriores
        _puntuacion.value = puntuacionAnterior
        _puntuaje.value = puntuajeAnterior
        _juegoTerminado.value = false
        _juegoSinMovimientos.value = false
        _hayHistorial.value = historial.isNotEmpty()
        actualizarEstado(casillasAnteriores)
    }

    fun onCasillaClick(id: Int) {
        val actual = _casillas.value
        val casillaClickeada = actual.find { it.id == id }
            ?.takeIf { it.estaActiva } ?: return

        val seleccionada = actual.find { it.estaSeleccionada }

        _casillas.value = when {
            seleccionada == null -> {
                actual.map { if (it.id == id) it.seleccionar() else it }
            }
            seleccionada.id == id -> {
                actual.map { it.deseleccionar() }
            }
            else -> {
                if (seleccionada.cumpleCondicionNumerica(casillaClickeada) &&
                    sonAdyacentes(seleccionada, casillaClickeada, actual)
                ) {
                    guardarEstado()
                    _puntuacion.value += 1
                    if (seleccionada.valor == casillaClickeada.valor) {
                        _puntuaje.value += seleccionada.valor + casillaClickeada.valor
                    } else {
                        _puntuaje.value += 10
                    }
                    var nuevas = actual.map {
                        when (it.id) {
                            seleccionada.id, casillaClickeada.id -> it.eliminar()
                            else -> it.deseleccionar()
                        }
                    }
                    nuevas = eliminarFilasInactivas(nuevas)
                    nuevas = verificarVictoria(nuevas)
                    actualizarEstado(nuevas)
                    nuevas
                } else {
                    actual.map {
                        if (it.id == id) it.seleccionar() else it.deseleccionar()
                    }
                }
            }
        }
    }

    fun agregarNuevaFila() {
        if (_filasAgregadas.value >= MAX_FILAS_AGREGADAS) return
        val actual = _casillas.value
        val activas = actual.filter { it.estaActiva }
        if (activas.isEmpty()) return

        guardarEstado()

        val ultimoId = actual.maxOf { it.id }
        val nuevasCasillas = activas.mapIndexed { index, casilla ->
            casilla.copy(id = ultimoId + 1 + index, estaSeleccionada = false)
        }
        val nuevasTotal = actual + nuevasCasillas
        _casillas.value = nuevasTotal
        _filasAgregadas.value += 1
        actualizarEstado(nuevasTotal)
    }

    private fun verificarVictoria(casillas: List<Casilla>): List<Casilla> {
        return if (casillas.none { it.estaActiva }) {
            rellenarTablero()
        } else {
            casillas
        }
    }

    private fun rellenarTablero(): List<Casilla> {
        return List(numFilas * numColumnas) { index ->
            Casilla(id = index, valor = (1..9).random())
        }
    }

    private fun eliminarFilasInactivas(casillas: List<Casilla>): List<Casilla> {
        val filas = casillas.chunked(COLUMNAS)
        return filas.filter { fila -> fila.any { it.estaActiva } }.flatten()
    }

    private fun actualizarEstado(casillas: List<Casilla>) {
        actualizarConcordancias(casillas)
        verificarSinMovimientos(casillas)
    }

    private fun actualizarConcordancias(casillas: List<Casilla>) {
        _concordanciasPendientes.value = calcularConcordanciasPendientes(casillas)
    }

    private fun calcularConcordanciasPendientes(casillas: List<Casilla>): Int {
        val activas = casillas.filter { it.estaActiva }
        var contador = 0
        for (i in activas.indices) {
            for (j in i + 1 until activas.size) {
                if (activas[i].cumpleCondicionNumerica(activas[j]) &&
                    sonAdyacentes(activas[i], activas[j], casillas)
                ) {
                    contador++
                }
            }
        }
        return contador
    }

    private fun verificarSinMovimientos(casillas: List<Casilla>) {
        val sinConcordancias = calcularConcordanciasPendientes(casillas) == 0
        val sinFilasDisponibles = _filasAgregadas.value >= MAX_FILAS_AGREGADAS
        val yaPerdio = sinConcordancias && sinFilasDisponibles

        if (yaPerdio && !_juegoSinMovimientos.value) {
            registrarPartidaPerdida()
        }

        _juegoSinMovimientos.value = yaPerdio
    }

    private fun sonAdyacentes(a: Casilla, b: Casilla, lista: List<Casilla>): Boolean {
        return sonAdyacentesHorizontal(a, b, lista) ||
                sonAdyacentesVertical(a, b, lista) ||
                sonAdyacentesDiagonal(a, b, lista)
    }

    private fun sonAdyacentesHorizontal(a: Casilla, b: Casilla, lista: List<Casilla>): Boolean {
        val posA = lista.indexOfFirst { it.id == a.id }
        val posB = lista.indexOfFirst { it.id == b.id }
        val filaA = posA / COLUMNAS
        val filaB = posB / COLUMNAS
        val colA = posA % COLUMNAS
        val colB = posB % COLUMNAS
        val (menor, mayor) = if (posA < posB) posA to posB else posB to posA
        return when {
            filaA == filaB -> lista.subList(menor + 1, mayor).none { it.estaActiva }
            Math.abs(filaA - filaB) == 1 && colA == COLUMNAS - 1 && colB == 0 ->
                lista.subList(menor + 1, mayor).none { it.estaActiva }
            filaA == filaB + 1 && colB == COLUMNAS - 1 && colA == 0 ->
                lista.subList(menor + 1, mayor).none { it.estaActiva }
            else -> false
        }
    }

    private fun sonAdyacentesVertical(a: Casilla, b: Casilla, lista: List<Casilla>): Boolean {
        val posA = lista.indexOfFirst { it.id == a.id }
        val posB = lista.indexOfFirst { it.id == b.id }
        val colA = posA % COLUMNAS
        val colB = posB % COLUMNAS
        if (colA != colB) return false
        val (menor, mayor) = if (posA < posB) posA to posB else posB to posA
        return lista.filterIndexed { index, casilla ->
            index in (menor + 1) until mayor &&
                    index % COLUMNAS == colA &&
                    casilla.estaActiva
        }.isEmpty()
    }

    private fun sonAdyacentesDiagonal(a: Casilla, b: Casilla, lista: List<Casilla>): Boolean {
        val posA = lista.indexOfFirst { it.id == a.id }
        val posB = lista.indexOfFirst { it.id == b.id }
        val filaA = posA / COLUMNAS
        val filaB = posB / COLUMNAS
        val colA = posA % COLUMNAS
        val colB = posB % COLUMNAS
        val deltaFila = filaB - filaA
        val deltaCol = colB - colA
        val esDiagonalNormal = Math.abs(deltaFila) == Math.abs(deltaCol) && deltaFila != 0
        val esDiagonalCruzada = Math.abs(deltaFila) == 1 &&
                ((colA == 0 && colB == COLUMNAS - 1) || (colA == COLUMNAS - 1 && colB == 0))
        if (!esDiagonalNormal && !esDiagonalCruzada) return false
        if (esDiagonalCruzada) return true
        val pasoFila = if (deltaFila > 0) 1 else -1
        val pasoCol = if (deltaCol > 0) 1 else -1
        var filaActual = filaA + pasoFila
        var colActual = colA + pasoCol
        while (filaActual != filaB || colActual != colB) {
            val index = filaActual * COLUMNAS + colActual
            if (index in lista.indices && lista[index].estaActiva) return false
            filaActual += pasoFila
            colActual += pasoCol
        }
        return true
    }
}