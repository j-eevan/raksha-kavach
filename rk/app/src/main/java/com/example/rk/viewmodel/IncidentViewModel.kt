package com.example.rk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rk.data.db.NearMissDao
import com.example.rk.data.db.NearMissReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IncidentViewModel(
    private val nearMissDao: NearMissDao
) : ViewModel() {

    val allIncidents = nearMissDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _formErrors = MutableStateFlow<Map<String, String?>>(emptyMap())
    val formErrors = _formErrors.asStateFlow()

    fun reportIncident(
        task: String, location: String, date: String,
        hazardType: String, description: String, severity: String
    ): Boolean {
        val errors = validateIncidentForm(task, location, date, hazardType, description, severity)
        _formErrors.value = errors
        
        if (errors.values.all { it == null }) {
            viewModelScope.launch {
                nearMissDao.insert(
                    NearMissReport(
                        task = task,
                        location = location,
                        date = date,
                        hazardType = hazardType,
                        description = description,
                        severity = severity
                    )
                )
            }
            return true
        }
        return false
    }

    private fun validateIncidentForm(
        task: String, location: String, date: String,
        hazardType: String, description: String, severity: String
    ): Map<String, String?> = mapOf(
        "task"        to if (task.isBlank()) "Please select a task" else null,
        "location"    to if (location.isBlank()) "Location is required" else null,
        "date"        to if (date.isBlank()) "Date is required" else null,
        "hazardType"  to if (hazardType.isBlank()) "Select a hazard type" else null,
        "description" to when {
            description.isBlank()   -> "Description is required"
            description.length < 10 -> "Description too short (min 10 characters)"
            else                    -> null
        },
        "severity"    to if (severity.isBlank()) "Select severity level" else null
    )
}
