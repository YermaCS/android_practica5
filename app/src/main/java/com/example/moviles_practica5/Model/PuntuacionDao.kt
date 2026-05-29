package com.example.moviles_practica5.Model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PuntuacionDao {
    @Insert
    suspend fun insertarPuntuacion(puntuacion: PuntuacionEntity)

    @Query("SELECT * FROM tabla_puntuaciones ORDER BY id DESC")
    fun obtenerTodasLasPuntuaciones(): Flow<List<PuntuacionEntity>>
}