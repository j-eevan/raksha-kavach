package com.example.rk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rk.data.datastore.PreferencesManager
import com.example.rk.util.SafetyData
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ChecklistViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val selectedTask = preferencesManager.selectedTask.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Others")
    
    private val _checkedItems = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val checkedItems = _checkedItems.asStateFlow()

    val ppeList = selectedTask.map { task ->
        SafetyData.taskPPEMap[task] ?: SafetyData.taskPPEMap["Others"]!!
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completionPercent = combine(checkedItems, ppeList) { checked, items ->
        if (items.isEmpty()) 0f else checked.values.count { it }.toFloat() / items.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    fun toggleItem(item: String, isChecked: Boolean) {
        _checkedItems.update { it + (item to isChecked) }
    }

    fun completeChecklist() {
        viewModelScope.launch {
            val completion = completionPercent.value
            preferencesManager.updatePpeCompletion(completion)
            
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val lastDate = preferencesManager.lastChecklistDate.first()
            val currentStreak = preferencesManager.streakDays.first()
            
            if (lastDate != today) {
                val newStreak = SafetyData.getStreakUpdatedDays(lastDate, currentStreak)
                preferencesManager.updateStreakDays(newStreak)
                preferencesManager.updateLastChecklistDate(today)
            }
            
            // Recalculate and update safety score
            // For now simplified score update
            val currentScore = preferencesManager.safetyScore.first()
            val newScore = SafetyData.calculateScore(completion, 0.8f, preferencesManager.streakDays.first()) // Assuming 80% avg quiz
            preferencesManager.updateSafetyScore(newScore)
        }
    }
}
