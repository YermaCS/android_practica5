package com.example.moviles_practica5.Model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabla_puntuaciones")
data class PuntuacionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val puntos: Int,
    val fecha: String
)