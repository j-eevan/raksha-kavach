package com.example.rk.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rk.ui.theme.*
import com.example.rk.util.SafetyData
import com.example.rk.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(navController: NavController, viewModel: QuizViewModel) {
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedAnswerIndex by viewModel.selectedAnswerIndex.collectAsState()
    val score by viewModel.score.collectAsState()
    val isQuizComplete by viewModel.quizComplete.collectAsState()
    val question by viewModel.currentQuestion.collectAsState()

    val totalQuestions = SafetyData.quizQuestions.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Safety Quiz") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { padding ->
        if (isQuizComplete) {
            QuizResultView(score = score, total = totalQuestions) {
                viewModel.resetQuiz()
                navController.popBackStack()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { (currentQuestionIndex + 1).toFloat() / totalQuestions },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = AmbientAmber,
                    trackColor = Color.Gray.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Question ${currentQuestionIndex + 1} of $totalQuestions",
                    color = SubtleGray,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(32.dp))
                
                question?.let { q ->
                    Text(
                        text = q.question,
                        color = White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(48.dp))
                    
                    q.options.forEachIndexed { index, option ->
                        val isSelected = selectedAnswerIndex == index
                        val isCorrect = index == q.correctIndex
                        
                        val containerColor = when {
                            selectedAnswerIndex == null -> SurfaceDark
                            isSelected && isCorrect -> SafeGreen
                            isSelected && !isCorrect -> DangerRed
                            !isSelected && isCorrect -> SafeGreen.copy(alpha = 0.3f)
                            else -> SurfaceDark.copy(alpha = 0.5f)
                        }

                        OutlinedButton(
                            onClick = { viewModel.selectAnswer(index) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = containerColor,
                                contentColor = if (selectedAnswerIndex != null && (isSelected || isCorrect)) White else AmbientAmber
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) Color.Transparent else AmbientAmber.copy(alpha = 0.5f)
                            ),
                            enabled = selectedAnswerIndex == null
                        ) {
                            Text(
                                text = option,
                                modifier = Modifier.padding(8.dp),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    if (selectedAnswerIndex != null) {
                        Button(
                            onClick = { viewModel.nextQuestion() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = AmbientAmber),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                if (currentQuestionIndex + 1 == totalQuestions) "See Results" else "Next Question",
                                color = TextOnAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultView(score: Int, total: Int, onFinish: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Quiz Complete!", color = AmbientAmber, fontSize = 32.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Your Score", color = White, fontSize = 18.sp)
        Text("$score / $total", color = White, fontSize = 64.sp, fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        val message = when {
            score == total -> "Perfect! You are a Safety Champion. 🏆"
            score >= total / 2 -> "Good job! Keep staying alert. 👍"
            else -> "Please review the safety guidelines again. ⚠️"
        }
        
        Text(
            text = message,
            color = White,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        
        Spacer(modifier = Modifier.height(64.dp))
        
        Button(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = AmbientAmber),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Back to Dashboard", color = TextOnAmber, fontWeight = FontWeight.Bold)
        }
    }
}
