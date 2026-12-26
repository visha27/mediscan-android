package com.mediscan.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediscan.data.dto.ScanHistoryItem
import com.mediscan.ui.components.MediScanPullToRefreshBox
import com.mediscan.ui.components.MediScanTopBar
import com.mediscan.ui.components.StatusBadge
import com.mediscan.ui.theme.*
import com.mediscan.utils.Resource

@Composable
fun HistoryScreen(
    historyViewModel: HistoryViewModel,
    onNavigateToResult: (String) -> Unit,
    onBack: () -> Unit
) {
    val historyState by historyViewModel.historyState.collectAsState()

    Scaffold(
        topBar = {
            MediScanTopBar(
                title = "Scan History",
                onBackClick = onBack
            )
        },
        containerColor = SlateBackground
    ) { padding ->
        MediScanPullToRefreshBox(
            isRefreshing = historyState is Resource.Loading,
            onRefresh = { historyViewModel.loadHistory() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = historyState) {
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
                            text = "Failed to load history",
                            style = MaterialTheme.typography.titleMedium,
                            color = RedDanger
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = state.message, color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { historyViewModel.loadHistory() },
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                        ) {
                            Text("Retry", color = SlateBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                is Resource.Success -> {
                    val scans = state.data.data ?: emptyList()
                    if (scans.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No scan records found",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Medications you scan will appear here for reference.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(scans) { item ->
                                HistoryCard(item = item, onClick = { onNavigateToResult(item.scannedCode) })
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
private fun HistoryCard(
    item: ScanHistoryItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(status = item.result)
                    val dateFormatted = if (item.createdAt.length >= 10) item.createdAt.take(10) else item.createdAt
                    Text(
                        text = dateFormatted,
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                val medName = item.batch?.medicine?.name ?: "Medicine (Code: ${item.scannedCode})"
                Text(
                    text = medName,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                val batchInfo = item.batch?.batchNumber?.let { "Batch: $it" } ?: "Code: ${item.scannedCode}"
                Text(
                    text = batchInfo,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
