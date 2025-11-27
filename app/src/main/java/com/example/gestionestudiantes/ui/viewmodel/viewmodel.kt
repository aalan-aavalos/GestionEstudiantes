package com.example.gestionestudiantes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestionestudiantes.data.local.entity.Estudiante
import com.example.gestionestudiantes.data.repository.EstudianteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class Estadisticas(
    val totalEstudiantes: Int,
    val promedioGeneral: Double
)

class EstudianteViewModel(private val repository: EstudianteRepository) : ViewModel() {
    val todosLosEstudiantes: StateFlow<List<Estudiante>> =
        repository.todosLosEstudiantes
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private val _estadisticas = MutableStateFlow<Estadisticas?>(null)
    val estadisticas: StateFlow<Estadisticas?> = _estadisticas.asStateFlow()

    fun agregarEstudiante(nombre: String, matricula: String, promedio: Double) {
        viewModelScope.launch {
            val nuevoEstudiante = Estudiante(
                nombre = nombre,
                matricula = matricula,
                promedio = promedio
            )
            repository.insertar(nuevoEstudiante)
        }
    }

    fun actualizarEstudiante(estudiante: Estudiante) {
        viewModelScope.launch {
            repository.actualizar(estudiante)
        }
    }

    fun eliminarEstudiante(estudiante: Estudiante) {
        viewModelScope.launch {
            repository.eliminar(estudiante)
        }
    }

    fun buscarEstudiante(matricula: String, onResult: (Estudiante?) -> Unit) {
        viewModelScope.launch {
            val estudiante = repository.buscarPorMatricula(matricula)
            onResult(estudiante)
        }
    }

    fun calcularEstadisticas() {
        viewModelScope.launch {
            val total = repository.obtenerConteo()
            val promedioGeneral = repository.calcularPromedioGeneral()
            _estadisticas.value = Estadisticas(total, promedioGeneral)
        }
    }
}