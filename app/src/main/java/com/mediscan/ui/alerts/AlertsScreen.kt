package com.mediscan.ui.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediscan.data.dto.AlertDto
import com.mediscan.ui.components.MediScanPullToRefreshBox
import com.mediscan.ui.components.MediScanTopBar
import com.mediscan.ui.theme.*
import com.mediscan.utils.Constants
import com.mediscan.utils.Resource

@Composable
fun AlertsScreen(
    alertsViewModel: AlertsViewModel,
    onBack: () -> Unit
) {
    val alertsState by alertsViewModel.alertsState.collectAsState()

    Scaffold(
        topBar = {
            MediScanTopBar(
                title = "Safety & Recall Alerts",
                onBackClick = onBack
            )
        },
        containerColor = SlateBackground
    ) { padding ->
        MediScanPullToRefreshBox(
            isRefreshing = alertsState is Resource.Loading,
            onRefresh = { alertsViewModel.loadAlerts() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = alertsState) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = TealPrimary)
                    }
                }
                is Resource.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Failed to load alerts",
                            style = MaterialTheme.typography.titleMedium,
                            color = RedDanger
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = state.message, color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { alertsViewModel.loadAlerts() },
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                        ) {
                            Text("Retry", color = SlateBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                is Resource.Success -> {
                    val alerts = state.data.data ?: emptyList()
                    if (alerts.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No active safety alerts",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "All clear! Any medicine recalls or safety bulletins will appear here.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(alerts) { alert ->
                                AlertCard(alert = alert)
                            }
                        }
                    }
                }
                is Resource.Idle -> {}
            }
        }
    }
}

@Composable
private fun AlertCard(alert: AlertDto) {
    val isCritical = alert.severity == Constants.SEVERITY_CRITICAL
    val isWarning = alert.severity == Constants.SEVERITY_WARNING

    val (badgeBg, badgeText, badgeBorder, badgeLabel) = when {
        isCritical -> Quad(
            RedDangerBg.copy(alpha = 0.45f),
            RedDanger,
            RedDanger,
            "CRITICAL RECALL"
        )
        isWarning -> Quad(
            AmberWarningBg.copy(alpha = 0.4f),
            AmberWarning,
            AmberWarning,
            "WARNING NOTICE"
        )
        else -> Quad(
            BlueInfoBg.copy(alpha = 0.4f),
            BlueInfo,
            BlueInfo,
            "SAFETY INFO"
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isCritical) RedDanger else SlateBorder
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .border(1.dp, badgeBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        color = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                val dateFormatted = if (alert.createdAt.length >= 10) alert.createdAt.take(10) else alert.createdAt
                Text(
                    text = dateFormatted,
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = alert.title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = alert.message,
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
