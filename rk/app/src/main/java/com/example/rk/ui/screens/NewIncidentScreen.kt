package com.example.rk.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rk.ui.theme.*
import com.example.rk.util.SafetyData
import com.example.rk.viewmodel.IncidentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewIncidentScreen(navController: NavController, viewModel: IncidentViewModel) {
    var task by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var hazardType by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf("Low") }

    val formErrors by viewModel.formErrors.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Near-Miss") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Task Selection (Simplified for now as TextField or Dropdown)
            OutlinedTextField(
                value = task,
                onValueChange = { task = it },
                label = { Text("Task Involved") },
                modifier = Modifier.fillMaxWidth(),
                isError = formErrors["task"] != null,
                supportingText = { formErrors["task"]?.let { Text(it) } }
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth(),
                isError = formErrors["location"] != null,
                supportingText = { formErrors["location"]?.let { Text(it) } }
            )

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                isError = formErrors["date"] != null,
                supportingText = { formErrors["date"]?.let { Text(it) } }
            )

            OutlinedTextField(
                value = hazardType,
                onValueChange = { hazardType = it },
                label = { Text("Hazard Type (Fall, Fire, etc.)") },
                modifier = Modifier.fillMaxWidth(),
                isError = formErrors["hazardType"] != null,
                supportingText = { formErrors["hazardType"]?.let { Text(it) } }
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 200) description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                isError = formErrors["description"] != null,
                supportingText = { 
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        formErrors["description"]?.let { Text(it) }
                        Text("${description.length}/200", modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                }
            )

            Text("Severity Level", color = White, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Low", "Medium", "High", "Critical").forEach { level ->
                    FilterChip(
                        selected = severity == level,
                        onClick = { severity = level },
                        label = { Text(level) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when(level) {
                                "Critical" -> DangerRed
                                "High" -> WarnOrange
                                "Medium" -> CautionYellow
                                else -> SafeGreen
                            },
                            selectedLabelColor = if (level == "Medium") androidx.compose.ui.graphics.Color.Black else White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (viewModel.reportIncident(task, location, date, hazardType, description, severity)) {
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Submit Report", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
