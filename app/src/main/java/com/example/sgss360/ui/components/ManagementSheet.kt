package com.example.sgss360.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TableView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.sgss360.ui.theme.Amber400
import com.example.sgss360.ui.theme.Amber500
import com.example.sgss360.ui.theme.Blue500
import com.example.sgss360.ui.theme.Emerald400
import com.example.sgss360.ui.theme.Emerald500
import com.example.sgss360.ui.theme.Emerald600
import com.example.sgss360.ui.theme.Emerald950
import com.example.sgss360.ui.theme.Rose400
import com.example.sgss360.ui.theme.Rose500
import com.example.sgss360.ui.theme.Rose600
import com.example.sgss360.ui.theme.Slate500
import com.example.sgss360.ui.theme.Slate700
import com.example.sgss360.ui.theme.Slate800
import com.example.sgss360.ui.theme.Slate900
import com.example.sgss360.ui.theme.White

@Composable
fun ManagementMenuDialog(
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onResetChecks: () -> Unit,
    onRestoreDefaults: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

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
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = Emerald400,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pengurusan Data & Laporan",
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
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup Menu",
                            tint = White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MenuActionRow(
                        title = "Hantar Laporan ke WhatsApp",
                        subtitle = "Kongsi fail CSV terus ke WhatsApp / Aplikasi",
                        icon = Icons.Rounded.Share,
                        iconTint = Emerald500,
                        background = if (isDarkTheme) Emerald950.copy(alpha = 0.35f) else Emerald500.copy(alpha = 0.08f),
                        borderColor = Emerald500.copy(alpha = 0.45f),
                        titleColor = if (isDarkTheme) Emerald400 else Emerald600,
                        subtitleColor = if (isDarkTheme) Emerald400.copy(alpha = 0.8f) else Emerald600.copy(alpha = 0.8f),
                        trailingIcon = Icons.Rounded.Share,
                        onClick = {
                            onDismiss()
                            onShareWhatsApp()
                        },
                        modifier = Modifier.testTag("share_whatsapp_button")
                    )

                    MenuActionRow(
                        title = "Eksport Laporan CSV / Excel",
                        subtitle = "Muat turun status pengesahan hari ini",
                        icon = Icons.Rounded.TableView,
                        iconTint = Slate500,
                        background = colors.surfaceVariant,
                        borderColor = colors.outline,
                        titleColor = colors.onSurface,
                        subtitleColor = colors.onSurfaceVariant,
                        onClick = {
                            onDismiss()
                            onExportCsv()
                        },
                        modifier = Modifier.testTag("export_csv_button")
                    )

                    MenuActionRow(
                        title = "Sandaran Data (JSON)",
                        subtitle = "Simpan semua rekod yang telah disunting",
                        icon = Icons.Rounded.Code,
                        iconTint = Blue500,
                        background = colors.surfaceVariant,
                        borderColor = colors.outline,
                        titleColor = colors.onSurface,
                        subtitleColor = colors.onSurfaceVariant,
                        onClick = {
                            onDismiss()
                            onExportJson()
                        },
                        modifier = Modifier.testTag("export_json_button")
                    )

                    MenuActionRow(
                        title = "Reset Semua Tanda Betul",
                        subtitle = "Kosongkan tanda betul untuk hari baru",
                        icon = Icons.Rounded.Restore,
                        iconTint = Amber500,
                        background = Amber500.copy(alpha = 0.12f),
                        borderColor = Amber500.copy(alpha = 0.35f),
                        titleColor = if (isDarkTheme) Amber400 else Amber500,
                        subtitleColor = colors.onSurfaceVariant,
                        trailingTint = Amber500,
                        onClick = {
                            onDismiss()
                            onResetChecks()
                        },
                        modifier = Modifier.testTag("reset_checks_button")
                    )

                    MenuActionRow(
                        title = "Pulihkan 168 Rekod Asal",
                        subtitle = "Kembali ke senarai penuh SGSS 360 FLOAT",
                        icon = Icons.Rounded.Storage,
                        iconTint = Rose500,
                        background = Rose500.copy(alpha = 0.12f),
                        borderColor = Rose500.copy(alpha = 0.35f),
                        titleColor = if (isDarkTheme) Rose400 else Rose600,
                        subtitleColor = colors.onSurfaceVariant,
                        trailingTint = Rose500,
                        onClick = {
                            onDismiss()
                            onRestoreDefaults()
                        },
                        modifier = Modifier.testTag("restore_default_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    background: Color,
    borderColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
    trailingTint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconTint.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor
                    )
                }
            }
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = trailingTint
            )
        }
    }
}
