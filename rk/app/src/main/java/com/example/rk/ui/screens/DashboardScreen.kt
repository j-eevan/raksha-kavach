package com.example.rk.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.rk.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: DashboardViewModel) {
    val safetyScore by viewModel.safetyScore.collectAsState()
    val streakDays by viewModel.streakDays.collectAsState()
    val selectedTask by viewModel.selectedTask.collectAsState()
    val ppeCompletion by viewModel.ppeCompletion.collectAsState()
    val workerName by viewModel.workerName.collectAsState()
    val recentIncidents by viewModel.recentIncidents.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Raksha-Kavach", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = AmbientAmber)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Hello, $workerName",
                    color = White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Safety Score Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Safety Score", color = SubtleGray, fontSize = 14.sp)
                            Text(
                                text = if (safetyScore >= 80) "EXCELLENT" else if (safetyScore >= 50) "GOOD" else "CRITICAL",
                                color = if (safetyScore >= 80) SafeGreen else if (safetyScore >= 50) CautionYellow else DangerRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                            Canvas(modifier = Modifier.size(70.dp)) {
                                drawArc(
                                    color = Color.Gray.copy(alpha = 0.2f),
                                    startAngle = 135f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = if (safetyScore >= 80) SafeGreen else if (safetyScore >= 50) CautionYellow else DangerRed,
                                    startAngle = 135f,
                                    sweepAngle = 270f * (safetyScore / 100f),
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(text = "$safetyScore", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Streak Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { navController.navigate(Screen.SafetyScore.route) },
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔥", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("$streakDays Consecutive Safe Days", color = White, fontWeight = FontWeight.Bold)
                            Text("Keep the streak going!", color = SubtleGray, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Start-of-Day Reminder
            if (ppeCompletion < 1f) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { navController.navigate(Screen.Checklist.route) },
                        colors = CardDefaults.cardColors(containerColor = AmbientAmber),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = TextOnAmber)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Complete your safety checklist before starting work",
                                color = TextOnAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Current Task
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Current Task", color = SubtleGray, fontSize = 14.sp)
                        Text(selectedTask, color = White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Button(
                        onClick = { navController.navigate(Screen.TaskSelector.route) },
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Change", color = AmbientAmber)
                    }
                }
            }

            // PPE Status
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { navController.navigate(Screen.AvatarView.route) },
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("PPE Gear Status", color = White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { ppeCompletion },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = if (ppeCompletion == 1f) SafeGreen else AmbientAmber,
                            trackColor = Color.Gray.copy(alpha = 0.2f),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${(ppeCompletion * 100).toInt()}% items checked",
                            color = SubtleGray,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }

            // Quick Actions Grid
            item {
                Text("Quick Actions", color = White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.List,
                        label = "Check Gear",
                        onClick = { navController.navigate(Screen.Checklist.route) }
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Info,
                        label = "Risk Meter",
                        onClick = { navController.navigate(Screen.RiskMeter.route) }
                    )
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Star,
                        label = "Take Quiz",
                        onClick = { navController.navigate(Screen.Quiz.route) }
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Add,
                        label = "Report Incident",
                        onClick = { navController.navigate(Screen.NewIncident.route) }
                    )
                }
            }

            // Recent Incidents
            item {
                Text("Recent Near-Misses", color = White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            }
            if (recentIncidents.isEmpty()) {
                item {
                    Text("No recent incidents. Stay safe!", color = SubtleGray, fontSize = 14.sp)
                }
            } else {
                items(recentIncidents) { incident ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Badge(containerColor = if (incident.severity == "Critical") DangerRed else WarnOrange) {
                                    Text(incident.severity, color = White)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(incident.hazardType, color = White, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(incident.date, color = SubtleGray, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(incident.description, color = White, fontSize = 14.sp, maxLines = 2)
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun QuickActionCard(modifier: Modifier = Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(100.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = AmbientAmber, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
