package com.mediscan.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediscan.ui.alerts.AlertsViewModel
import com.mediscan.ui.auth.AuthViewModel
import com.mediscan.ui.components.InfoBanner
import com.mediscan.ui.components.MediScanPullToRefreshBox
import com.mediscan.ui.components.MediScanTopBar
import com.mediscan.ui.theme.*
import com.mediscan.utils.Constants
import com.mediscan.utils.Resource

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    alertsViewModel: AlertsViewModel,
    onNavigateToScanner: () -> Unit,
    onNavigateToManual: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToReport: () -> Unit,
    onNavigateToAlerts: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val alertsState by alertsViewModel.alertsState.collectAsState()

    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign Out", color = TextPrimary) },
            text = { Text("Are you sure you want to sign out from MediScan?", color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel.logout()
                        onLogout()
                    }
                ) {
                    Text("Sign Out", color = RedDanger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SlateSurface
        )
    }

    Scaffold(
        topBar = {
            MediScanTopBar(
                title = "MediScan",
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Sign Out",
                            tint = TextSecondary
                        )
                    }
                }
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
            // User Greeting Header
            val userName = currentUser?.name ?: "User"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(TealDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(1).uppercase(),
                        color = TealLight,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Hello, $userName",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Protecting your family from counterfeit medicines",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Safety Alert Ticker / Banner
            if (alertsState is Resource.Success) {
                val alerts = (alertsState as Resource.Success).data.data
                val criticalAlert = alerts?.firstOrNull { it.severity == Constants.SEVERITY_CRITICAL || it.severity == Constants.SEVERITY_WARNING }
                if (criticalAlert != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberWarningBg.copy(alpha = 0.35f))
                            .border(1.dp, AmberWarning.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .clickable { onNavigateToAlerts() }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE SAFETY ALERT",
                                color = AmberWarning,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = criticalAlert.title,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Hero Scanner Action Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onNavigateToScanner() },
                colors = CardDefaults.cardColors(containerColor = TealDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, TealLight.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TealPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = SlateBackground,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Scan QR / Barcode",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Instant camera scan to verify genuine medicine",
                            style = MaterialTheme.typography.bodySmall,
                            color = TealLight
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TealLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Quick Services",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Grid of Actions
            Row(modifier = Modifier.fillMaxWidth()) {
                QuickActionItem(
                    title = "Manual Entry",
                    subtitle = "Type batch or code",
                    icon = Icons.Default.Pin,
                    iconBgColor = SkySecondary,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToManual
                )
                Spacer(modifier = Modifier.width(12.dp))
                QuickActionItem(
                    title = "Scan History",
                    subtitle = "Past verifications",
                    icon = Icons.Default.History,
                    iconBgColor = Color(0xFF6366F1),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToHistory
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                QuickActionItem(
                    title = "Report Medicine",
                    subtitle = "Flag suspicious drugs",
                    icon = Icons.Default.ReportProblem,
                    iconBgColor = AmberWarning,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToReport
                )
                Spacer(modifier = Modifier.width(12.dp))
                QuickActionItem(
                    title = "Safety Alerts",
                    subtitle = "Recalls & notices",
                    icon = Icons.Default.NotificationsActive,
                    iconBgColor = RedDanger,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToAlerts
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Educational Tip
            InfoBanner(
                text = "Health Tip: Always inspect packaging for tampering, spelling errors, and inconsistent lot numbers before taking medication.",
                isWarning = false
            )
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBgColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconBgColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
