package com.example.moviles_practica5.Model

data class Casilla(
    val id: Int,
    val valor: Int,
    val estaEliminada: Boolean = false,
    val estaSeleccionada: Boolean = false
) : Comparable<Casilla> {

    private val peso: Int
        get() = if (valor <= 5) valor else 10 - valor

    override fun compareTo(other: Casilla): Int {
        return this.peso - other.peso
    }

    fun cumpleCondicionNumerica(otra: Casilla): Boolean {
        if (this.estaEliminada || otra.estaEliminada) return false
        return this.compareTo(otra) == 0
    }

    fun eliminar(): Casilla = copy(estaEliminada = true, estaSeleccionada = false)
    fun seleccionar(): Casilla = copy(estaSeleccionada = true)
    fun deseleccionar(): Casilla = copy(estaSeleccionada = false)

    val estaActiva: Boolean get() = !estaEliminada
}