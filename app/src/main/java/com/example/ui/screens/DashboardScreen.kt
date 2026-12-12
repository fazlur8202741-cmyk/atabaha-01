package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.DashboardUiState
import com.example.ui.components.OfflineStatusBadge
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.VerifiedTealContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.BengaliTextUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onNavigateToSearch: () -> Unit,
    onNavigateToImport: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onLoadSampleData: () -> Unit,
    onRemoveSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Civic Navy Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NavyPrimary, NavySecondary)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OfflineStatusBadge(isDeviceOnline = state.isDeviceOnline)

                            Text(
                                text = "আতাবহ ২নং ওয়ার্ড ভোটার অনুসন্ধান",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "দেশ: বাংলাদেশ • জেলা: গাজীপুর • উপজেলা: কালিয়াকৈর • ইউনিয়ন: আতাবহ • ওয়ার্ড: ২",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onNavigateToSearch,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = NavyPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dashboard_search_cta")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ভোটার খুঁজুন")
                                }

                                OutlinedButton(
                                    onClick = onNavigateToImport,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dashboard_import_cta")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FileUpload,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ডেটা আমদানি")
                                }
                            }
                        }
                    }
                }
            }

            // Fictional Test Data Banner (if synthetic records exist)
            if (state.syntheticCount > 0) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = WarningAmberContainer),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = WarningAmber
                                )
                                Text(
                                    text = "পরীক্ষামূলক কাল্পনিক ডেটা সক্রিয় (${BengaliTextUtils.toBengaliNumber(state.syntheticCount)}টি)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarningAmber
                                )
                            }
                            Text(
                                text = "এই নমুনা রেকর্ডগুলো সম্পূর্ণ কাল্পনিক এবং কেবল অ্যাপ পরীক্ষার জন্য তৈরি। অনুমোদিত প্রকৃত তালিকা আমদানি করার আগে এগুলো মুছে ফেলতে পারেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78350F)
                            )
                            OutlinedButton(
                                onClick = onRemoveSampleData,
                                border = BorderStroke(1.dp, WarningAmber),
                                modifier = Modifier.testTag("remove_synthetic_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("কাল্পনিক নমুনা ডেটা সরান", color = WarningAmber)
                            }
                        }
                    }
                }
            }

            // 2x2 Statistics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricCard(
                            title = "মোট আমদানিকৃত রেকর্ড",
                            value = BengaliTextUtils.toBengaliNumber(state.totalRecords),
                            icon = Icons.Filled.Groups,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricCard(
                            title = "মোট অনুসন্ধান",
                            value = BengaliTextUtils.toBengaliNumber(state.securitySettings.totalSearchCount),
                            subtitle = "আজ: ${BengaliTextUtils.toBengaliNumber(state.securitySettings.todaySearchCount)}",
                            icon = Icons.Filled.ManageSearch,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricCard(
                            title = "সংরক্ষিত বুকমার্ক",
                            value = BengaliTextUtils.toBengaliNumber(state.bookmarkCount),
                            icon = Icons.Filled.Bookmark,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricCard(
                            title = "নথিভুক্ত গ্রাম / পাড়া",
                            value = BengaliTextUtils.toBengaliNumber(state.villageCount),
                            icon = Icons.Filled.LocationCity,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Dataset Status & Source Info Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "ডেটাসেট অবস্থা ও উৎস তথ্য",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        val statusLabel = when {
                            state.totalRecords == 0 -> "কোনো ডেটা নেই — অনুমোদিত ফাইল আমদানি করুন"
                            state.syntheticCount == state.totalRecords -> "কাল্পনিক পরীক্ষামূলক ডেটাসেট সক্রিয়"
                            else -> "সক্রিয় ও অফলাইন অনুসন্ধানের জন্য প্রস্তুত"
                        }
                        val statusColor = when {
                            state.totalRecords == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                            state.syntheticCount == state.totalRecords -> WarningAmber
                            else -> VerifiedTeal
                        }

                        InfoRow("ডেটাসেট অবস্থা", statusLabel, valueColor = statusColor)

                        val latest = state.latestImport
                        val lastImportDate = if (latest != null) {
                            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                                .format(Date(latest.importedAt))
                        } else {
                            "এখনো আমদানি করা হয়নি"
                        }
                        InfoRow("সর্বশেষ আমদানির তারিখ", lastImportDate)
                        InfoRow(
                            "সর্বশেষ ডেটা উৎস",
                            latest?.fileName ?: "কোনো অনুমোদিত উৎস যুক্ত হয়নি"
                        )
                        if (latest != null) {
                            InfoRow(
                                "ফাইলের ধরন",
                                "${latest.fileFormat} (${BengaliTextUtils.toBengaliNumber(latest.importedRows)}টি সংরক্ষিত)"
                            )
                        }

                        if (state.totalRecords > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            val maleRatio = state.maleCount.toFloat() / state.totalRecords.coerceAtLeast(1)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "পুরুষ: ${BengaliTextUtils.toBengaliNumber(state.maleCount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "মহিলা: ${BengaliTextUtils.toBengaliNumber(state.femaleCount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { maleRatio.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }

            // Empty Dataset Action or Quick Privacy Card
            item {
                if (state.totalRecords == 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Science,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "অ্যাপ পরীক্ষার জন্য কাল্পনিক নমুনা ডেটা",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = "আপনার হাতে এখন অনুমোদিত CSV/Excel/PDF ফাইল না থাকলে, অ্যাপের অনুসন্ধান ও ফিল্টার পরীক্ষা করতে ১২টি কাল্পনিক নমুনা রেকর্ড লোড করতে পারেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onLoadSampleData,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("load_sample_data_button")
                            ) {
                                Text("পরীক্ষামূলক কাল্পনিক ডেটা লোড করুন")
                            }
                        }
                    }
                }
            }

            // Legal Authorization & Privacy Shortcut Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToPrivacy)
                        .testTag("dashboard_privacy_card"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VerifiedTealContainer
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = VerifiedTeal,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "বৈধ উৎস ও গোপনীয়তা সুরক্ষা নীতি",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "কেবল বৈধ ও অনুমোদিত তথ্য ব্যবহার করুন। অ্যাপ লক, অ্যাক্সেস কন্ট্রোল ও ব্যাকআপ দেখতে ট্যাপ করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "গোপনীয়তা ও সেটিংস",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            modifier = Modifier.weight(0.58f)
        )
    }
}
