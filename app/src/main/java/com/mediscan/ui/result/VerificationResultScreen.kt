package com.mediscan.ui.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediscan.data.dto.VerificationResponse
import com.mediscan.ui.components.InfoBanner
import com.mediscan.ui.components.MediScanTopBar
import com.mediscan.ui.components.PrimaryButton
import com.mediscan.ui.components.StatusBadge
import com.mediscan.ui.theme.*
import com.mediscan.utils.Constants
import com.mediscan.utils.Resource
import com.mediscan.viewmodel.VerificationViewModel

@Composable
fun VerificationResultScreen(
    code: String,
    verificationViewModel: VerificationViewModel,
    onNavigateToReport: (medicineName: String?, batchNumber: String?) -> Unit,
    onVerifyAnother: () -> Unit,
    onBack: () -> Unit
) {
    val verificationState by verificationViewModel.verificationState.collectAsState()

    LaunchedEffect(code) {
        verificationViewModel.verifyCode(code)
    }

    Scaffold(
        topBar = {
            MediScanTopBar(
                title = "Verification Result",
                onBackClick = onBack
            )
        },
        containerColor = SlateBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = verificationState) {
                is Resource.Loading, Resource.Idle -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = TealPrimary, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Querying MediScan registry...",
                            color = TextSecondary,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Code: $code",
                            color = TealLight,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                is Resource.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = RedDanger,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Verification Error",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        PrimaryButton(
                            text = "Retry Verification",
                            onClick = { verificationViewModel.verifyCode(code) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onVerifyAnother,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Check Another Code", color = TextPrimary)
                        }
                    }
                }
                is Resource.Success -> {
                    val result = state.data
                    VerificationContent(
                        result = result,
                        searchedCode = code,
                        onReportClick = {
                            val medName = result.medicine?.name
                            val batchNum = result.batch?.batchNumber ?: code
                            onNavigateToReport(medName, batchNum)
                        },
                        onVerifyAnother = onVerifyAnother
                    )
                }
            }
        }
    }
}

@Composable
private fun VerificationContent(
    result: VerificationResponse,
    searchedCode: String,
    onReportClick: () -> Unit,
    onVerifyAnother: () -> Unit
) {
    val status = result.status?.lowercase() ?: Constants.STATUS_NOT_FOUND
    val isGenuine = status == Constants.STATUS_GENUINE
    val isSuspicious = status == Constants.STATUS_SUSPICIOUS
    val isExpired = status == Constants.STATUS_EXPIRED
    val isNotFound = status == Constants.STATUS_NOT_FOUND

    val statusTitle = when {
        isGenuine -> "AUTHENTIC MEDICINE REGISTERED"
        isSuspicious -> "SUSPICIOUS / RECALLED MEDICINE"
        isExpired -> "EXPIRED MEDICINE DETECTED"
        else -> "UNREGISTERED MEDICINE"
    }

    val bannerColor = when {
        isGenuine -> GreenSuccess
        isSuspicious -> RedDanger
        isExpired -> AmberWarning
        else -> SlateBorder
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Hero Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isGenuine -> GreenSuccessBg.copy(alpha = 0.35f)
                    isSuspicious -> RedDangerBg.copy(alpha = 0.45f)
                    isExpired -> AmberWarningBg.copy(alpha = 0.35f)
                    else -> SlateSurface
                }
            ),
            border = androidx.compose.foundation.BorderStroke(2.dp, bannerColor)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = when {
                        isGenuine -> Icons.Default.CheckCircle
                        isSuspicious -> Icons.Default.GppBad
                        isExpired -> Icons.Default.AccessTime
                        else -> Icons.AutoMirrored.Filled.HelpOutline
                    },
                    contentDescription = null,
                    tint = bannerColor,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = statusTitle,
                    color = bannerColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Queried: $searchedCode",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Warning Banner (e.g. recall, clone, expiry)
        if (!result.warning.isNullOrBlank()) {
            InfoBanner(
                text = result.warning,
                isWarning = true,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (result.cloneWarning == true && !result.cloneWarningMessage.isNullOrBlank()) {
            InfoBanner(
                text = result.cloneWarningMessage,
                isWarning = true,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Medicine Details Card
        if (result.medicine != null || result.batch != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Medicine Specifications",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    result.medicine?.name?.let { DetailRow("Brand Name", it, isHighlighted = true) }
                    result.medicine?.genericName?.let { DetailRow("Generic Name", it) }
                    result.medicine?.composition?.let { DetailRow("Composition", it) }
                    result.medicine?.manufacturer?.let { DetailRow("Manufacturer", it) }
                    result.medicine?.category?.let { DetailRow("Category", it) }

                    HorizontalDivider(
                        color = SlateBorder,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    result.batch?.batchNumber?.let { DetailRow("Batch Number", it) }
                    result.batch?.verificationCode?.let { DetailRow("Verification Code", it) }
                    result.batch?.manufacturingDate?.let {
                        DetailRow("Mfg Date", it.take(10))
                    }
                    result.batch?.expiryDate?.let {
                        DetailRow("Expiry Date", it.take(10), isHighlighted = isExpired)
                    }
                    result.batch?.scanCount?.let { DetailRow("Scan Frequency", "$it times scanned") }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        } else if (isNotFound) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Safety Advisory",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmberWarning,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This batch number or verification code was not found in the official MediScan database. It may be an unverified, counterfeit, or unregistered drug. Do not consume without medical verification.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Regulatory & Verification Disclaimer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SlateSurface.copy(alpha = 0.6f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = result.disclaimer ?: Constants.VERIFICATION_DISCLAIMER,
                    color = TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        if (!isGenuine) {
            PrimaryButton(
                text = "Report Suspicious Medicine",
                icon = Icons.Default.ReportProblem,
                onClick = onReportClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberWarning,
                    contentColor = SlateBackground
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedButton(
            onClick = onVerifyAnother,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, TealPrimary)
        ) {
            Text("Verify Another Medicine", color = TealLight, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    isHighlighted: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 13.sp
        )
        Text(
            text = value,
            color = if (isHighlighted) TealLight else TextPrimary,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}
