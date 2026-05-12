package com.example.rk.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rk.navigation.Screen
import com.example.rk.ui.theme.*
import com.example.rk.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: SettingsViewModel) {
    val workerName by viewModel.workerName.collectAsState()
    val workerRole by viewModel.workerRole.collectAsState()
    val shiftTime by viewModel.shiftTime.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()

    var nameState by remember { mutableStateOf("") }
    var roleState by remember { mutableStateOf("") }
    var shiftState by remember { mutableStateOf("") }

    LaunchedEffect(workerName, workerRole, shiftTime) {
        nameState = workerName
        roleState = workerRole
        shiftState = shiftTime
    }

    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Settings") },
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Profile Section
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Worker Profile", color = AmbientAmber, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                
                OutlinedTextField(
                    value = nameState,
                    onValueChange = { nameState = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                
                OutlinedTextField(
                    value = roleState,
                    onValueChange = { roleState = it },
                    label = { Text("Role / Designation") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = shiftState,
                    onValueChange = { shiftState = it },
                    label = { Text("Shift Time") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Button(
                    onClick = { viewModel.updateProfile(nameState, roleState, shiftState) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AmbientAmber),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Profile", color = TextOnAmber, fontWeight = FontWeight.Bold)
                }
            }

            HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))

            // Preferences
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Preferences", color = AmbientAmber, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Daily Safety Reminders", color = White)
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { viewModel.toggleNotifications(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = AmbientAmber)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Reset All App Data", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Data?") },
            text = { Text("This will clear your safety score, streak, and profile. This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetData()
                    showResetDialog = false
                    navController.navigate(Screen.Splash.route) {
                        popUpTo(0)
                    }
                }) {
                    Text("Reset", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
