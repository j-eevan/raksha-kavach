package com.example.rk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rk.data.datastore.PreferencesManager
import com.example.rk.data.db.QuizResult
import com.example.rk.data.db.QuizResultDao
import com.example.rk.util.SafetyData
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class QuizViewModel(
    private val preferencesManager: PreferencesManager,
    private val quizResultDao: QuizResultDao
) : ViewModel() {

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val selectedAnswerIndex = _selectedAnswerIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score = _score.asStateFlow()

    private val _quizComplete = MutableStateFlow(false)
    val quizComplete = _quizComplete.asStateFlow()

    val currentQuestion = _currentQuestionIndex.map { index ->
        SafetyData.quizQuestions.getOrNull(index)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectAnswer(index: Int) {
        if (_selectedAnswerIndex.value != null) return
        _selectedAnswerIndex.value = index
        if (index == currentQuestion.value?.correctIndex) {
            _score.update { it + 1 }
        }
    }

    fun nextQuestion() {
        val nextIndex = _currentQuestionIndex.value + 1
        if (nextIndex < SafetyData.quizQuestions.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedAnswerIndex.value = null
        } else {
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        viewModelScope.launch {
            val total = SafetyData.quizQuestions.size
            val finalScore = _score.value
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            
            quizResultDao.insert(QuizResult(date = today, score = finalScore, totalQuestions = total))
            
            val avgScore = quizResultDao.getAverageScore()
            val ppeComp = preferencesManager.ppeCompletion.first()
            val streak = preferencesManager.streakDays.first()
            
            val newSafetyScore = SafetyData.calculateScore(ppeComp, avgScore, streak)
            preferencesManager.updateSafetyScore(newSafetyScore)
            
            _quizComplete.value = true
        }
    }

    fun resetQuiz() {
        _currentQuestionIndex.value = 0
        _selectedAnswerIndex.value = null
        _score.value = 0
        _quizComplete.value = false
    }
}
