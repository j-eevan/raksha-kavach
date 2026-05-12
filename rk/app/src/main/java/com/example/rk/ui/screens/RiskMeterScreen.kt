package com.example.rk.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rk.navigation.Screen
import com.example.rk.ui.theme.*
import com.example.rk.util.SafetyData
import com.example.rk.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiskMeterScreen(navController: NavController, viewModel: DashboardViewModel) {
    val selectedTask by viewModel.selectedTask.collectAsState()
    val riskLevel = SafetyData.taskRiskMap[selectedTask] ?: "Low"
    val riskColor = SafetyData.getRiskColor(riskLevel)
    val warnings = SafetyData.injuryWarnings[selectedTask] ?: listOf("General injury risk")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Risk Analysis") },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Task: $selectedTask",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Gauge
            Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.size(240.dp, 140.dp)) {
                Canvas(modifier = Modifier.size(200.dp)) {
                    val strokeWidth = 20.dp.toPx()
                    // Background segments
                    drawArc(Color(0xFF38B000), 180f, 45f, false, style = Stroke(strokeWidth, cap = StrokeCap.Butt))
                    drawArc(Color(0xFFF48C06), 225f, 45f, false, style = Stroke(strokeWidth, cap = StrokeCap.Butt))
                    drawArc(Color(0xFFE85D04), 270f, 45f, false, style = Stroke(strokeWidth, cap = StrokeCap.Butt))
                    drawArc(Color(0xFFD00000), 315f, 45f, false, style = Stroke(strokeWidth, cap = StrokeCap.Butt))
                    
                    // Needle (simplified as a circle segment or line)
                    val angle = when(riskLevel) {
                        "Low" -> 202.5f
                        "Medium" -> 247.5f
                        "High" -> 292.5f
                        "Critical" -> 337.5f
                        else -> 202.5f
                    }
                    // Draw a indicator line or arrow
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = riskLevel.uppercase(),
                        color = riskColor,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text("RISK LEVEL", color = SubtleGray, fontSize = 12.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Likely Injuries",
                color = White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(warnings) { warning ->
                    Surface(
                        color = DangerRed.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = warning,
                            color = DangerRed,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("With PPE", color = SafeGreen, fontWeight = FontWeight.Bold)
                        Text("🛡️", fontSize = 32.sp)
                        Text("Low Severity", color = SubtleGray, fontSize = 12.sp)
                    }
                    VerticalDivider(modifier = Modifier.width(1.dp).height(60.dp), color = Color.Gray.copy(alpha = 0.3f))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Without PPE", color = DangerRed, fontWeight = FontWeight.Bold)
                        Text("⚠️", fontSize = 32.sp)
                        Text("Fatal/Severe", color = SubtleGray, fontSize = 12.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = { navController.navigate(Screen.Checklist.route) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AmbientAmber),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = TextOnAmber)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Improve Risk: Complete Checklist", color = TextOnAmber, fontWeight = FontWeight.Bold)
            }
        }
    }
}
