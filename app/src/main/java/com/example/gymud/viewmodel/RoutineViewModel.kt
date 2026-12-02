package com.example.gymud.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymud.data.model.Routine
import com.example.gymud.data.model.User
import com.example.gymud.data.repository.RoutineRepository
import com.example.gymud.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoutineViewModel : ViewModel() {

    private val routineRepository = RoutineRepository()
    private val userRepository = UserRepository()

    private val _routines = MutableStateFlow<List<Routine>>(emptyList())
    val routines: StateFlow<List<Routine>> = _routines.asStateFlow()

    private val _assignedClients = MutableStateFlow<List<User>>(emptyList())
    val assignedClients: StateFlow<List<User>> = _assignedClients.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private var clientsJob: Job? = null
    private var routinesJob: Job? = null

    fun loadUserRoutines(userId: String) {
        routinesJob?.cancel()
        if (userId.isBlank()) {
            _routines.value = emptyList()
            return
        }

        routinesJob = viewModelScope.launch {
            _isLoading.value = true
            try {
                routineRepository.getRoutinesForUserStream(userId).collect { list ->
                    _routines.value = list
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "Error al cargar rutinas: ${e.message}"
            }
        }
    }

    fun loadAssignedClients(trainerId: String) {
        clientsJob?.cancel()
        if (trainerId.isBlank()) {
            _assignedClients.value = emptyList()
            return
        }

        clientsJob = viewModelScope.launch {
            _isLoading.value = true
            try {
                userRepository.getAssignedClientsStream(trainerId).collect { list ->
                    _assignedClients.value = list
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "Error al cargar clientes: ${e.message}"
            }
        }
    }

    fun saveRoutine(routine: Routine, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = routineRepository.saveRoutine(routine)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Rutina asignada exitosamente"
                onComplete(true)
            } else {
                _errorMessage.value = "Error al asignar rutina: ${result.exceptionOrNull()?.message}"
                onComplete(false)
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
