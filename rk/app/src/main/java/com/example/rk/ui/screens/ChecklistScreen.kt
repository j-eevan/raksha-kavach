package com.example.rk.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rk.ui.theme.*
import com.example.rk.viewmodel.ChecklistViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(navController: NavController, viewModel: ChecklistViewModel) {
    val selectedTask by viewModel.selectedTask.collectAsState()
    val ppeList by viewModel.ppeList.collectAsState()
    val checkedItems by viewModel.checkedItems.collectAsState()
    val completionPercent by viewModel.completionPercent.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$selectedTask Gear Check") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy)
            )
        },
        containerColor = DarkNavy,
        bottomBar = {
            Button(
                onClick = {
                    viewModel.completeChecklist()
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                enabled = completionPercent == 1f,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SafeGreen,
                    disabledContainerColor = SurfaceDark
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (completionPercent == 1f) "Save & Complete" else "Check All Items",
                    color = if (completionPercent == 1f) White else SubtleGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { completionPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = if (completionPercent == 1f) SafeGreen else AmbientAmber,
                trackColor = Color.Gray.copy(alpha = 0.2f),
                strokeCap = StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${(checkedItems.values.count { it })} of ${ppeList.size} items checked",
                color = White,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.End)
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (completionPercent == 1f) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = SafeGreen.copy(alpha = 0.2f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SafeGreen)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SafeGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("All Safety Gear Confirmed!", color = SafeGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ppeList) { ppe ->
                    val isChecked = checkedItems[ppe] ?: false
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(4.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { viewModel.toggleItem(ppe, it) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = AmbientAmber,
                                    uncheckedColor = SubtleGray
                                )
                            )
                            Text(
                                text = ppe,
                                color = if (isChecked) White else White.copy(alpha = 0.7f),
                                fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = Color.Gray.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text(
                                    "MANDATORY",
                                    color = AmbientAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
