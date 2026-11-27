package com.example.sgss360.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sgss360.data.FloatRecord
import com.example.sgss360.ui.theme.Amber400
import com.example.sgss360.ui.theme.Amber50
import com.example.sgss360.ui.theme.Amber500
import com.example.sgss360.ui.theme.Amber950
import com.example.sgss360.ui.theme.Blue400
import com.example.sgss360.ui.theme.Blue600
import com.example.sgss360.ui.theme.Emerald400
import com.example.sgss360.ui.theme.Emerald50
import com.example.sgss360.ui.theme.Emerald500
import com.example.sgss360.ui.theme.Emerald600
import com.example.sgss360.ui.theme.Emerald950
import com.example.sgss360.ui.theme.JetBrainsMonoFamily
import com.example.sgss360.ui.theme.Purple400
import com.example.sgss360.ui.theme.Purple600
import com.example.sgss360.ui.theme.Slate950
import com.example.sgss360.ui.theme.White

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordCard(
    record: FloatRecord,
    isOcrMatch: Boolean,
    isDarkTheme: Boolean,
    onToggleVerify: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    val containerColor by animateColorAsState(
        targetValue = when {
            record.verified -> if (isDarkTheme) Emerald950.copy(alpha = 0.30f) else Emerald50.copy(alpha = 0.75f)
            isOcrMatch -> if (isDarkTheme) Amber950.copy(alpha = 0.30f) else Amber50.copy(alpha = 0.70f)
            else -> colors.surface
        },
        label = "card_bg"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            record.verified -> Emerald500
            isOcrMatch -> Amber400
            else -> colors.outline
        },
        label = "card_border"
    )

    val verifyScale by animateFloatAsState(
        targetValue = if (record.verified) 1.04f else 1f,
        animationSpec = spring(),
        label = "verify_scale"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(2.dp, borderColor),
        tonalElevation = if (record.verified || isOcrMatch) 2.dp else 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BadgeChip(
                        text = "#${record.no}",
                        background = colors.surfaceVariant,
                        textColor = colors.onSurfaceVariant
                    )
                    BadgeChip(
                        text = record.customerId,
                        background = Blue600.copy(alpha = 0.16f),
                        textColor = if (isDarkTheme) Blue400 else Blue600,
                        fontWeight = FontWeight.ExtraBold
                    )
                    BadgeChip(
                        text = "ID: ${record.locationId}",
                        background = Purple600.copy(alpha = 0.16f),
                        textColor = if (isDarkTheme) Purple400 else Purple600,
                        fontWeight = FontWeight.ExtraBold,
                        isMono = true
                    )
                    if (isOcrMatch) {
                        BadgeChip(
                            text = "PADANAN OCR",
                            background = Amber500,
                            textColor = Slate950,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Text(
                    text = record.locationName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = record.bank,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }

                    if (record.verified && !record.verifiedAt.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = if (isDarkTheme) Emerald400 else Emerald600,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Betul: ${record.verifiedAt}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDarkTheme) Emerald400 else Emerald600
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceVariant)
                        .testTag("edit_button_${record.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Sunting Rekod",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .scale(verifyScale)
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (record.verified) Emerald500 else colors.surfaceVariant)
                        .border(
                            width = 2.dp,
                            color = if (record.verified) Emerald500 else colors.outline,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(onClick = onToggleVerify)
                        .testTag("verify_button_${record.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = if (record.verified) "Disahkan Betul" else "Tanda Betul",
                            tint = if (record.verified) White else colors.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = if (record.verified) "BETUL" else "SAH",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (record.verified) White else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeChip(
    text: String,
    background: Color,
    textColor: Color,
    fontWeight: FontWeight = FontWeight.Bold,
    isMono: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = if (isMono) {
                MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily)
            } else {
                MaterialTheme.typography.labelMedium
            },
            fontWeight = fontWeight,
            color = textColor
        )
    }
}
