package com.example.rk.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rk.ui.theme.*
import com.example.rk.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarViewScreen(navController: NavController, viewModel: DashboardViewModel) {
    val ppeCompletion by viewModel.ppeCompletion.collectAsState()
    
    val status = when {
        ppeCompletion == 1f -> "SAFE"
        ppeCompletion > 0.5f -> "PARTIALLY SAFE"
        else -> "UNSAFE"
    }
    
    val statusColor = when(status) {
        "SAFE" -> SafeGreen
        "PARTIALLY SAFE" -> CautionYellow
        else -> DangerRed
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Visual Safety Auditor") },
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
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(statusColor)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = status,
                    color = if (statusColor == CautionYellow) Color.Black else White,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            }
            
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                // Simplified Worker Figure
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    
                    val centerX = canvasWidth / 2
                    
                    // Head
                    drawCircle(Color.Gray, radius = 40.dp.toPx(), center = Offset(centerX, 80.dp.toPx()))
                    
                    // Torso
                    drawRoundRect(
                        color = Color.Gray,
                        topLeft = Offset(centerX - 60.dp.toPx(), 130.dp.toPx()),
                        size = Size(120.dp.toPx(), 180.dp.toPx()),
                        cornerRadius = CornerRadius(10.dp.toPx())
                    )
                    
                    // Legs
                    drawRect(Color.Gray, Offset(centerX - 50.dp.toPx(), 315.dp.toPx()), Size(40.dp.toPx(), 150.dp.toPx()))
                    drawRect(Color.Gray, Offset(centerX + 10.dp.toPx(), 315.dp.toPx()), Size(40.dp.toPx(), 150.dp.toPx()))
                    
                    // Arms
                    drawRect(Color.Gray, Offset(centerX - 100.dp.toPx(), 140.dp.toPx()), Size(35.dp.toPx(), 140.dp.toPx()))
                    drawRect(Color.Gray, Offset(centerX + 65.dp.toPx(), 140.dp.toPx()), Size(35.dp.toPx(), 140.dp.toPx()))
                }
                
                // Labels for PPE items (simplified overlay)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PPEStatusChip("Helmet", ppeCompletion > 0.8f)
                    Spacer(modifier = Modifier.height(100.dp))
                    Row {
                        PPEStatusChip("Gloves", ppeCompletion > 0.4f)
                        Spacer(modifier = Modifier.width(140.dp))
                        PPEStatusChip("Gloves", ppeCompletion > 0.4f)
                    }
                    Spacer(modifier = Modifier.height(120.dp))
                    PPEStatusChip("Safety Boots", ppeCompletion > 0.1f)
                }
            }
        }
    }
}

@Composable
fun PPEStatusChip(label: String, isWorn: Boolean) {
    Surface(
        color = if (isWorn) AmbientAmber else DangerRed.copy(alpha = 0.2f),
        shape = RoundedCornerShape(4.dp),
        border = if (!isWorn) androidx.compose.foundation.BorderStroke(1.dp, DangerRed) else null
    ) {
        Text(
            text = label,
            color = if (isWorn) TextOnAmber else DangerRed,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}
