package com.example.rk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rk.data.datastore.PreferencesManager
import com.example.rk.data.db.QuizResultDao
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SafetyScoreViewModel(
    private val preferencesManager: PreferencesManager,
    private val quizResultDao: QuizResultDao
) : ViewModel() {

    val safetyScore = preferencesManager.safetyScore.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val streakDays = preferencesManager.streakDays.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val ppeCompletion = preferencesManager.ppeCompletion.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    private val _quizCount = MutableStateFlow(0)
    val quizCount = _quizCount.asStateFlow()

    private val _avgQuizScore = MutableStateFlow(0f)
    val avgQuizScore = _avgQuizScore.asStateFlow()

    init {
        viewModelScope.launch {
            _quizCount.value = quizResultDao.getCount()
            _avgQuizScore.value = quizResultDao.getAverageScore()
        }
    }
}
