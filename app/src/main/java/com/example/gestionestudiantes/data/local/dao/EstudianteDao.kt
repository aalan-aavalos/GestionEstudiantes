package com.example.gestionestudiantes.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gestionestudiantes.data.local.entity.Estudiante
import kotlinx.coroutines.flow.Flow

@Dao
interface EstudianteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarEstudiante(estudiante: Estudiante)

    @Insert
    suspend fun insertarEstudiantes(estudiantes: List<Estudiante>)

    @Update
    suspend fun actualizarEstudiante(estudiante: Estudiante)

    @Delete
    suspend fun eliminarEstudiante(estudiante: Estudiante)

    @Query("DELETE FROM estudiantes")
    suspend fun eliminarTodos()

    @Query("SELECT * FROM estudiantes ORDER BY promedio DESC")
    fun obtenerTodosLosEstudiantes(): Flow<List<Estudiante>>

    @Query("SELECT * FROM estudiantes WHERE matricula = :matricula")
    suspend fun buscarPorMatricula(matricula: String): Estudiante?

    @Query("SELECT * FROM estudiantes WHERE promedio >= :promedioMinimo")
    fun obtenerEstudiantesDestacados(promedioMinimo: Double): Flow<List<Estudiante>>

    @Query("SELECT COUNT(*) FROM estudiantes")
    suspend fun contarEstudiantes(): Int

    @Query("SELECT AVG(promedio) FROM estudiantes")
    suspend fun calcularPromedioGeneral(): Double?

    @Query("""
        SELECT * FROM estudiantes 
        WHERE nombre_completo LIKE '%' || :busqueda || '%'
        ORDER BY nombre_completo ASC
    """)
    fun buscarPorNombre(busqueda: String): Flow<List<Estudiante>>
}