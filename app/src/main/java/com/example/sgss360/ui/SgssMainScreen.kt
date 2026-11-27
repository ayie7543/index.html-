package com.example.sgss360.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sgss360.R
import com.example.sgss360.data.FloatRecord
import com.example.sgss360.data.ReportExporter
import com.example.sgss360.ui.components.CameraOcrDialog
import com.example.sgss360.ui.components.ConfirmActionDialog
import com.example.sgss360.ui.components.DailyUploadDialog
import com.example.sgss360.ui.components.EditRecordDialog
import com.example.sgss360.ui.components.HeaderBar
import com.example.sgss360.ui.components.ManagementMenuDialog
import com.example.sgss360.ui.components.OcrResultBanner
import com.example.sgss360.ui.components.QuickActionGrid
import com.example.sgss360.ui.components.RecordCard
import com.example.sgss360.ui.components.SearchAndFilterBar
import com.example.sgss360.ui.theme.Emerald400
import com.example.sgss360.ui.theme.Emerald600
import com.example.sgss360.ui.theme.Rose400
import com.example.sgss360.ui.theme.Slate700
import com.example.sgss360.ui.theme.Slate800
import com.example.sgss360.ui.theme.Slate900
import com.example.sgss360.ui.theme.White
import com.example.sgss360.ui.viewmodel.SgssViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PendingConfirm(
    val title: String,
    val message: String,
    val action: () -> Unit
)

@Composable
fun SgssMainScreen(
    viewModel: SgssViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme

    val snackbarHostState = remember { SnackbarHostState() }
    var lastToastIsError by remember { mutableStateOf(false) }

    var showCameraModal by remember { mutableStateOf(false) }
    var showUploadModal by remember { mutableStateOf(false) }
    var showMenuModal by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<FloatRecord?>(null) }
    var showEditModal by remember { mutableStateOf(false) }
    var pendingConfirm by remember { mutableStateOf<PendingConfirm?>(null) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsvToUri(context, uri)
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportJsonToUri(context, uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event ->
            lastToastIsError = event.isError
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = event.message,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            HeaderBar(
                fileName = uiState.meta.fileName,
                totalCount = uiState.totalCount,
                verifiedCount = uiState.verifiedCount,
                percent = uiState.percent,
                isDarkTheme = uiState.isDarkTheme,
                onToggleTheme = { viewModel.toggleTheme() },
                onOpenMenu = { showMenuModal = true }
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 16.dp)
            ) { data ->
                SgssPillToast(
                    snackbarData = data,
                    isError = lastToastIsError
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "quick_actions") {
                    QuickActionGrid(
                        onOpenCamera = { showCameraModal = true },
                        onOpenUpload = {
                            viewModel.clearUploadStatus()
                            showUploadModal = true
                        }
                    )
                }

                item(key = "search_filter") {
                    SearchAndFilterBar(
                        searchQuery = uiState.searchQuery,
                        currentFilter = uiState.currentFilter,
                        totalCount = uiState.totalCount,
                        verifiedCount = uiState.verifiedCount,
                        unverifiedCount = uiState.unverifiedCount,
                        onSearchChange = viewModel::updateSearchQuery,
                        onClearSearch = viewModel::clearSearch,
                        onFilterSelected = viewModel::setFilter,
                        onAddRecord = {
                            editingRecord = null
                            showEditModal = true
                        }
                    )
                }

                item(key = "ocr_banner") {
                    OcrResultBanner(
                        bannerState = uiState.ocrBanner,
                        isDarkTheme = uiState.isDarkTheme,
                        onDismiss = viewModel::dismissOcrBanner
                    )
                }

                if (uiState.filteredRecords.isEmpty()) {
                    item(key = "empty_state") {
                        EmptyRecordsState()
                    }
                } else {
                    items(
                        items = uiState.filteredRecords,
                        key = { it.id }
                    ) { record ->
                        RecordCard(
                            record = record,
                            isOcrMatch = uiState.ocrBanner.matchedIds.contains(record.id),
                            isDarkTheme = uiState.isDarkTheme,
                            onToggleVerify = { viewModel.toggleVerify(record.id) },
                            onEdit = {
                                editingRecord = record
                                showEditModal = true
                            }
                        )
                    }
                }

                item(key = "footer") {
                    FooterSection(isDarkTheme = uiState.isDarkTheme)
                }
            }
        }
    }

    if (showCameraModal) {
        CameraOcrDialog(
            isOcrProcessing = uiState.isOcrProcessing,
            ocrProgressMessage = uiState.ocrProgressMessage,
            onDismiss = { showCameraModal = false },
            onCaptureBitmap = { bitmap, rotation ->
                viewModel.processBitmapOcr(bitmap, rotation) {
                    showCameraModal = false
                }
            },
            onPickImageUri = { uri ->
                viewModel.processUriOcr(context, uri) {
                    showCameraModal = false
                }
            }
        )
    }

    if (showUploadModal) {
        DailyUploadDialog(
            uploadStatus = uiState.uploadStatus,
            isDarkTheme = uiState.isDarkTheme,
            onDismiss = {
                showUploadModal = false
                viewModel.clearUploadStatus()
            },
            onFileSelected = { uri, mode ->
                viewModel.importDailyFile(context, uri, mode) {
                    scope.launch {
                        delay(900)
                        showUploadModal = false
                        viewModel.clearUploadStatus()
                    }
                }
            }
        )
    }

    if (showEditModal) {
        val nextNo = (uiState.allRecords.maxOfOrNull { it.no } ?: 0) + 1
        EditRecordDialog(
            existingRecord = editingRecord,
            nextNoDefault = nextNo,
            onDismiss = { showEditModal = false },
            onSave = { no, bank, custId, locId, locName ->
                viewModel.saveRecord(
                    existingId = editingRecord?.id,
                    no = no,
                    bank = bank,
                    customerId = custId,
                    locationId = locId,
                    locationName = locName
                )
                showEditModal = false
            },
            onRequestDelete = { rec ->
                showEditModal = false
                pendingConfirm = PendingConfirm(
                    title = "Padam Rekod?",
                    message = "Adakah anda pasti mahu memadam rekod lokasi ${rec.customerId} (${rec.locationId})?",
                    action = { viewModel.deleteRecord(rec.id) }
                )
            }
        )
    }

    if (showMenuModal) {
        ManagementMenuDialog(
            isDarkTheme = uiState.isDarkTheme,
            onDismiss = { showMenuModal = false },
            onShareWhatsApp = { viewModel.shareCsvReport(context) },
            onExportCsv = { exportCsvLauncher.launch(ReportExporter.defaultCsvFileName()) },
            onExportJson = { exportJsonLauncher.launch(ReportExporter.defaultJsonFileName()) },
            onResetChecks = {
                pendingConfirm = PendingConfirm(
                    title = "Reset Semua Tanda Betul?",
                    message = "Semua kotak bertanda betul akan dikosongkan untuk sesi kerja hari baharu.",
                    action = { viewModel.resetAllVerifications() }
                )
            },
            onRestoreDefaults = {
                pendingConfirm = PendingConfirm(
                    title = "Pulihkan 168 Rekod Asal?",
                    message = "Senarai semasa akan digantikan dengan 168 rekod induk SGSS 360 FLOAT asal.",
                    action = { viewModel.restoreDefaultMasterList() }
                )
            }
        )
    }

    pendingConfirm?.let { confirm ->
        ConfirmActionDialog(
            title = confirm.title,
            message = confirm.message,
            onDismiss = { pendingConfirm = null },
            onConfirm = confirm.action
        )
    }
}

@Composable
private fun EmptyRecordsState() {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.empty_state_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.empty_state_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FooterSection(isDarkTheme: Boolean) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(color = colors.outlineVariant)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.footer_title),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.footer_copyright),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = if (isDarkTheme) Emerald400 else Emerald600
        )
    }
}

@Composable
private fun SgssPillToast(
    snackbarData: SnackbarData,
    isError: Boolean
) {
    Surface(
        shape = CircleShape,
        color = Slate900,
        contentColor = White,
        border = BorderStroke(1.dp, Slate700),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.Error else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (isError) Rose400 else Emerald400,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = snackbarData.visuals.message,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = White
            )
        }
    }
}
