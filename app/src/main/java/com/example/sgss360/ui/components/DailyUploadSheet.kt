package com.example.sgss360.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.FilePresent
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.sgss360.data.ImportMode
import com.example.sgss360.ui.theme.Blue400
import com.example.sgss360.ui.theme.Blue500
import com.example.sgss360.ui.theme.Blue600
import com.example.sgss360.ui.theme.Emerald500
import com.example.sgss360.ui.theme.Rose500
import com.example.sgss360.ui.theme.Slate700
import com.example.sgss360.ui.theme.Slate800
import com.example.sgss360.ui.theme.Slate900
import com.example.sgss360.ui.theme.White
import com.example.sgss360.ui.viewmodel.UploadStatus

@Composable
fun DailyUploadDialog(
    uploadStatus: UploadStatus?,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onFileSelected: (Uri, ImportMode) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var selectedMode by remember { mutableStateOf(ImportMode.REPLACE) }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onFileSelected(uri, selectedMode)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, Slate700),
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate900)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FilePresent,
                            contentDescription = null,
                            tint = Blue400,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Muat Naik Fail Harian SGSS 360",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = White
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Slate800)
                            .testTag("close_upload_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup Muat Naik",
                            tint = White
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Format Info Box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Blue600.copy(alpha = if (isDarkTheme) 0.16f else 0.08f),
                        border = BorderStroke(1.dp, Blue500.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = if (isDarkTheme) Blue400 else Blue600,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Format Fail Disokong:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isDarkTheme) Blue400 else Blue600
                                )
                            }
                            Text(
                                text = "• PDF (Dokumen rasmi SGSS 360 FLOAT harian)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurface
                            )
                            Text(
                                text = "• Excel / CSV (.xlsx, .csv)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurface
                            )
                            Text(
                                text = "• JSON (Sandaran data daripada aplikasi ini)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurface
                            )
                        }
                    }

                    // Import Mode Selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Mod Kemas Kini Senarai:",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ImportModeOption(
                                label = "Ganti Semua (Harian)",
                                selected = selectedMode == ImportMode.REPLACE,
                                onClick = { selectedMode = ImportMode.REPLACE },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_mode_replace")
                            )
                            ImportModeOption(
                                label = "Gabung Rekod Baru",
                                selected = selectedMode == ImportMode.MERGE,
                                onClick = { selectedMode = ImportMode.MERGE },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_mode_merge")
                            )
                        }
                    }

                    // File Picker Dropzone Button
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(2.dp, Blue500.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = uploadStatus?.isLoading != true) {
                                openDocumentLauncher.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "text/csv",
                                        "text/comma-separated-values",
                                        "text/plain",
                                        "application/json",
                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                        "application/vnd.ms-excel",
                                        "*/*"
                                    )
                                )
                            }
                            .testTag("choose_daily_file_button")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (uploadStatus?.isLoading == true) {
                                CircularProgressIndicator(
                                    color = Blue500,
                                    modifier = Modifier.size(34.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = null,
                                    tint = Blue500,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Tekan untuk Pilih Fail",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "PDF, XLSX, CSV, atau JSON",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Status Message
                    if (uploadStatus != null) {
                        val statusColor = when {
                            uploadStatus.isError -> Rose500
                            uploadStatus.isLoading -> Blue500
                            else -> Emerald500
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = statusColor.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uploadStatus.message,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportModeOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceVariant)
            .border(
                width = 1.dp,
                color = if (selected) Emerald500 else colors.outline,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Emerald500),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )
    }
}
