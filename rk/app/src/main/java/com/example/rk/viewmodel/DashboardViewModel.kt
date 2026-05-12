package com.example.rk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rk.data.datastore.PreferencesManager
import com.example.rk.data.db.NearMissDao
import com.example.rk.data.db.NearMissReport
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val preferencesManager: PreferencesManager,
    private val nearMissDao: NearMissDao
) : ViewModel() {

    val safetyScore = preferencesManager.safetyScore.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val streakDays = preferencesManager.streakDays.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val selectedTask = preferencesManager.selectedTask.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Others")
    val ppeCompletion = preferencesManager.ppeCompletion.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)
    val workerName = preferencesManager.workerName.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Worker")

    val recentIncidents: StateFlow<List<NearMissReport>> = nearMissDao.getAll()
        .map { it.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateTask(task: String) {
        viewModelScope.launch {
            preferencesManager.updateSelectedTask(task)
        }
    }
}
