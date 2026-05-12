package com.example.rk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rk.data.datastore.PreferencesManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val workerName = preferencesManager.workerName.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Worker")
    val workerRole = preferencesManager.workerRole.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Worker")
    val shiftTime = preferencesManager.shiftTime.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "7:00 AM – 3:00 PM")
    val notificationsEnabled = preferencesManager.notificationsEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun updateProfile(name: String, role: String, shift: String) {
        viewModelScope.launch {
            preferencesManager.updateWorkerName(name)
            preferencesManager.updateWorkerRole(role)
            preferencesManager.updateShiftTime(shift)
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.updateNotificationsEnabled(enabled)
        }
    }

    fun resetData() {
        viewModelScope.launch {
            preferencesManager.updateIsFirstLaunch(true)
            preferencesManager.updateSafetyScore(0)
            preferencesManager.updateStreakDays(0)
            preferencesManager.updatePpeCompletion(0f)
            preferencesManager.updateLastChecklistDate("")
            // In a real app we might also clear Room database here
        }
    }
}
