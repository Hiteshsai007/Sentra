package com.sentra.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sentra.app.ui.theme.*
import com.sentra.app.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToContacts: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(listOf(SentraRed, SentraOrange))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Shield,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Sentra", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SentraSurfaceDark
                )
            )
        },
        containerColor = SentraSurfaceDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Arm/Disarm Button
            ArmButton(
                isArmed = uiState.isArmed,
                onToggle = { viewModel.toggleArmed() }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Status cards
            StatusCard(
                icon = Icons.Default.DeviceHub,
                label = "Device ID",
                value = uiState.deviceId?.take(12)?.plus("...") ?: "Not registered",
                accent = SentraTextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatusCard(
                icon = Icons.Default.Group,
                label = "Trusted Contacts",
                value = "${uiState.contactCount} configured",
                accent = StatusGreen,
                onClick = onNavigateToContacts
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatusCard(
                icon = Icons.Default.History,
                label = "Events Captured",
                value = "${uiState.eventCount} total",
                accent = SentraOrange
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Test Alert Button
            OutlinedButton(
                onClick = { viewModel.fireTestAlert() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SentraRed.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = SentraRed
                )
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("🚨 Send Test Alert to Contacts", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Footer
            Text(
                "Sentra v1.0.0-mvp · End-to-end encrypted",
                fontSize = 11.sp,
                color = SentraTextMuted,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun ArmButton(isArmed: Boolean, onToggle: () -> Unit) {
    val borderColor by animateColorAsState(
        targetValue = if (isArmed) SentraRed else SentraBorder,
        animationSpec = tween(500),
        label = "border"
    )

    val pulseScale by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = if (isArmed) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(SentraSurfaceCard)
                .border(3.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(160.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        if (isArmed) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = if (isArmed) "Disarm" else "Arm",
                        tint = if (isArmed) SentraRed else SentraTextMuted,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (isArmed) "ARMED" else "DISARMED",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isArmed) SentraRed else SentraTextMuted,
                        letterSpacing = 2.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            if (isArmed) "Tap to disarm" else "Tap to arm protection",
            fontSize = 13.sp,
            color = SentraTextMuted
        )
    }
}

@Composable
private fun StatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SentraSurfaceCard),
        onClick = onClick ?: {}
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 12.sp, color = SentraTextMuted, fontWeight = FontWeight.Medium)
                Text(value, fontSize = 15.sp, color = SentraTextPrimary, fontWeight = FontWeight.SemiBold)
            }

            if (onClick != null) {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SentraTextMuted)
            }
        }
    }
}
