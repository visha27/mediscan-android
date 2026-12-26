package com.mediscan.ui.report

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mediscan.data.dto.ReportDto
import com.mediscan.ui.components.InfoBanner
import com.mediscan.ui.components.MediScanPullToRefreshBox
import com.mediscan.ui.components.MediScanTopBar
import com.mediscan.ui.components.PrimaryButton
import com.mediscan.ui.components.StatusBadge
import com.mediscan.ui.theme.*
import com.mediscan.utils.Resource
import java.io.File
import java.io.FileOutputStream

@Composable
fun ReportScreen(
    reportViewModel: ReportViewModel,
    prefillName: String? = null,
    prefillBatch: String? = null,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Submit, 1 = My Reports

    val submissionState by reportViewModel.submissionState.collectAsState()
    val myReportsState by reportViewModel.myReportsState.collectAsState()

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) {
            reportViewModel.loadMyReports()
        }
    }

    Scaffold(
        topBar = {
            MediScanTopBar(
                title = "Report Medicine",
                onBackClick = onBack
            )
        },
        containerColor = SlateBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SlateSurface,
                contentColor = TealPrimary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Submit Report", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("My Reports", fontWeight = FontWeight.Bold) }
                )
            }

            if (selectedTab == 0) {
                SubmitReportTab(
                    reportViewModel = reportViewModel,
                    submissionState = submissionState,
                    prefillName = prefillName,
                    prefillBatch = prefillBatch
                )
            } else {
                MyReportsTab(
                    myReportsState = myReportsState,
                    onRefresh = { reportViewModel.loadMyReports() }
                )
            }
        }
    }
}

@Composable
private fun SubmitReportTab(
    reportViewModel: ReportViewModel,
    submissionState: Resource<*>,
    prefillName: String?,
    prefillBatch: String?
) {
    val context = LocalContext.current

    var medicineName by remember { mutableStateOf(prefillName ?: "") }
    var batchNumber by remember { mutableStateOf(prefillBatch ?: "") }
    var storeName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var imageFile by remember { mutableStateOf<File?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            selectedImageUri = uri
            uri?.let {
                imageFile = uriToFile(context, it)
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Report Suspicious or Counterfeit Drug",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Help protect the community. Reports are reviewed by safety inspectors.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        if (submissionState is Resource.Success) {
            InfoBanner(
                text = "Report submitted successfully! Our safety team will review it.",
                isWarning = false,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        if (submissionState is Resource.Error) {
            InfoBanner(
                text = submissionState.message,
                isWarning = true,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        OutlinedTextField(
            value = medicineName,
            onValueChange = { medicineName = it },
            label = { Text("Medicine Name *") },
            placeholder = { Text("e.g. Paracetamol 500mg") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = reportTextFieldColors()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = batchNumber,
            onValueChange = { batchNumber = it.uppercase() },
            label = { Text("Batch Number (if visible)") },
            placeholder = { Text("e.g. BATCH-2026-001") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = reportTextFieldColors()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = storeName,
            onValueChange = { storeName = it },
            label = { Text("Store / Pharmacy Name & Location *") },
            placeholder = { Text("e.g. City Health Pharmacy, Downtown") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = reportTextFieldColors()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description of Suspicion *") },
            placeholder = { Text("Describe adverse reaction, broken seal, blurred text, different taste/smell, etc.") },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            shape = RoundedCornerShape(10.dp),
            colors = reportTextFieldColors()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Image Attachment
        Text(
            text = "Attach Packaging Photo (Optional)",
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (selectedImageUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, TealPrimary, RoundedCornerShape(10.dp))
            ) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Selected package photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = {
                        selectedImageUri = null
                        imageFile = null
                    },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Remove photo", tint = RedDanger)
                }
            }
        } else {
            OutlinedButton(
                onClick = { photoPickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = TealLight)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Choose Image from Gallery", color = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryButton(
            text = "Submit Report",
            isLoading = submissionState is Resource.Loading,
            onClick = {
                reportViewModel.submitReport(
                    medName = medicineName,
                    batchNumber = if (batchNumber.isNotBlank()) batchNumber else null,
                    storeName = storeName,
                    desc = description,
                    imageFile = imageFile
                )
            }
        )
    }
}

@Composable
private fun MyReportsTab(
    myReportsState: Resource<*>,
    onRefresh: () -> Unit
) {
    MediScanPullToRefreshBox(
        isRefreshing = myReportsState is Resource.Loading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when (myReportsState) {
            is Resource.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TealPrimary)
                }
            }
            is Resource.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = myReportsState.message, color = RedDanger)
                }
            }
            is Resource.Success -> {
                val list = (myReportsState.data as com.mediscan.data.dto.MyReportsResponse).data ?: emptyList()
                if (list.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "You haven't submitted any reports yet.", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(list) { report ->
                            ReportCard(report = report)
                        }
                    }
                }
            }
            is Resource.Idle -> {}
        }
    }
}

@Composable
private fun ReportCard(report: ReportDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.medicineName,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                StatusBadge(status = report.status)
            }

            if (!report.batchNumber.isNullOrBlank()) {
                Text(
                    text = "Batch: ${report.batchNumber}",
                    color = TealLight,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Text(
                text = "Store: ${report.storeName}",
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Text(
                text = report.description,
                color = TextPrimary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (!report.adminNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SlateBackground)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Safety Team Notes: ${report.adminNotes}",
                        color = TealLight,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun reportTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = TealPrimary,
    unfocusedBorderColor = SlateBorder,
    focusedLabelColor = TealLight,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = SlateSurface,
    unfocusedContainerColor = SlateSurface
)

private fun uriToFile(context: android.content.Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val tempFile = File.createTempFile("mediscan_report_", ".jpg", context.cacheDir)
        val outputStream = FileOutputStream(tempFile)
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
        tempFile
    } catch (e: Exception) {
        null
    }
}
