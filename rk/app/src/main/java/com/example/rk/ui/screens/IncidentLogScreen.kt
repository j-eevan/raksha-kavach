package com.example.rk.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rk.navigation.Screen
import com.example.rk.ui.theme.*
import com.example.rk.viewmodel.IncidentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentLogScreen(navController: NavController, viewModel: IncidentViewModel) {
    val incidents by viewModel.allIncidents.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Near-Miss Reports") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.NewIncident.route) },
                containerColor = DangerRed,
                contentColor = White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Report New")
            }
        },
        containerColor = DarkNavy
    ) { padding ->
        if (incidents.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.WarningAmber, contentDescription = null, modifier = Modifier.size(64.dp), tint = SubtleGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No incidents reported. Stay safe!", color = SubtleGray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(incidents) { incident ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Badge(containerColor = when(incident.severity) {
                                    "Critical" -> DangerRed
                                    "High" -> WarnOrange
                                    "Medium" -> CautionYellow
                                    else -> SafeGreen
                                }) {
                                    Text(incident.severity, color = if (incident.severity == "Medium") Color.Black else White)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(incident.hazardType, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(incident.date, color = SubtleGray, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Task: ${incident.task}", color = AmbientAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Location: ${incident.location}", color = White, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(incident.description, color = White.copy(alpha = 0.8f), fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
