package com.example.rk.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rk.ui.theme.*
import com.example.rk.viewmodel.SafetyScoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyScoreScreen(navController: NavController, viewModel: SafetyScoreViewModel) {
    val safetyScore by viewModel.safetyScore.collectAsState()
    val streakDays by viewModel.streakDays.collectAsState()
    val quizCount by viewModel.quizCount.collectAsState()
    val avgQuizScore by viewModel.avgQuizScore.collectAsState()
    val ppeCompletion by viewModel.ppeCompletion.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Safety Performance") },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Large Score Arc
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    drawArc(
                        color = Color.Gray.copy(alpha = 0.2f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (safetyScore >= 80) SafeGreen else if (safetyScore >= 50) AmbientAmber else DangerRed,
                        startAngle = -90f,
                        sweepAngle = 360f * (safetyScore / 100f),
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$safetyScore", color = White, fontSize = 48.sp, fontWeight = FontWeight.Black)
                    Text(text = "SCORE", color = SubtleGray, fontSize = 14.sp)
                }
            }

            // Streak Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🔥", fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("$streakDays Safe Day Streak", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("You're doing great!", color = SubtleGray)
                    }
                }
            }

            // Stats
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StatRow("PPE Compliance", "${(ppeCompletion * 100).toInt()}%")
                StatRow("Quiz Attempts", "$quizCount")
                StatRow("Average Quiz Score", "${(avgQuizScore * 100).toInt()}%")
            }

            // Badges
            Text("Milestone Badges", color = White, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                BadgeItem("🥉", "3 Days", streakDays >= 3)
                BadgeItem("🥈", "7 Days", streakDays >= 7)
                BadgeItem("🥇", "30 Days", streakDays >= 30)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Keep working safely to reach 100!",
                color = AmbientAmber,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = SubtleGray)
        Text(value, color = White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BadgeItem(icon: String, label: String, isEarned: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(60.dp),
            shape = androidx.compose.foundation.shape.CircleShape,
            color = if (isEarned) SurfaceDark else SurfaceDark.copy(alpha = 0.3f),
            border = if (isEarned) androidx.compose.foundation.BorderStroke(2.dp, AmbientAmber) else null
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 30.sp, modifier = Modifier.graphicsLayer(alpha = if (isEarned) 1f else 0.3f))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = if (isEarned) White else SubtleGray, fontSize = 12.sp)
    }
}
