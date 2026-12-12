package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.importer.VoterField
import com.example.data.local.ImportLogEntity
import com.example.data.repository.DuplicatePolicy
import com.example.ui.ImportStepState
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.VerifiedTealContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.BengaliTextUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ImportScreen(
    importState: ImportStepState,
    importLogs: List<ImportLogEntity>,
    onStartImportUri: (Uri, Boolean) -> Unit,
    onUpdateMapping: (Int, VoterField) -> Unit,
    onUpdateDuplicatePolicy: (DuplicatePolicy) -> Unit,
    onUpdateSourceLabel: (String) -> Unit,
    onConfirmSave: () -> Unit,
    onResetImport: () -> Unit,
    onLoadSampleData: () -> Unit,
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var authorizedConfirmed by remember { mutableStateOf(false) }
    var showErrorReport by remember { mutableStateOf(false) }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { onStartImportUri(it, false) } }

    val excelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { onStartImportUri(it, false) } }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { onStartImportUri(it, false) } }

    val imageOcrLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { onStartImportUri(it, true) } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Authorization Notice Card
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "অনুমোদিত ডেটা উৎস নিশ্চিতকরণ",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "এই অ্যাপটি কেবল বৈধ সরকারি উৎস থেকে প্রাপ্ত বা যথাযথ অনুমোদনসহ ব্যবহারকারীর নিজস্ব সরবরাহকৃত ভোটার তালিকা অফলাইনে সংরক্ষণের জন্য। অননুমোদিত ডেটা স্ক্র্যাপিং বা ক্লাউড আপলোড সম্পূর্ণ নিষিদ্ধ।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { authorizedConfirmed = !authorizedConfirmed }
                                .testTag("authorization_checkbox_row")
                        ) {
                            Checkbox(
                                checked = authorizedConfirmed,
                                onCheckedChange = { authorizedConfirmed = it },
                                modifier = Modifier.testTag("authorization_checkbox")
                            )
                            Text(
                                text = "আমি নিশ্চিত করছি যে ফাইলটি বৈধ ও অনুমোদিত উৎস থেকে সংগৃহীত।",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // State-specific pipeline UI
            when (importState) {
                is ImportStepState.Idle -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "ফাইল ফরম্যাট নির্বাচন করুন",
                                style = MaterialTheme.typography.titleMedium
                            )
                            ImportOptionCard(
                                title = "CSV / TSV ফাইল আমদানি (.csv)",
                                subtitle = "বাংলা UTF-8 টেক্সট, কমা বা ট্যাব সেপারেটেড অনুমোদিত তালিকা",
                                icon = Icons.Filled.Description,
                                enabled = authorizedConfirmed,
                                testTag = "import_csv_button",
                                onClick = {
                                    csvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                                }
                            )
                            ImportOptionCard(
                                title = "Excel স্প্রেডশিট আমদানি (.xlsx)",
                                subtitle = "অফলাইন Microsoft Excel (.xlsx) ওয়ার্কবুক থেকে সরাসরি পার্সিং",
                                icon = Icons.Filled.TableChart,
                                enabled = authorizedConfirmed,
                                testTag = "import_xlsx_button",
                                onClick = {
                                    excelLauncher.launch(
                                        arrayOf(
                                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                            "application/vnd.ms-excel",
                                            "*/*"
                                        )
                                    )
                                }
                            )
                            ImportOptionCard(
                                title = "সার্চেবল PDF আমদানি (.pdf)",
                                subtitle = "নির্বাচিত পাঠ্যযুক্ত অনুমোদিত PDF ভোটার তালিকা থেকে তথ্য সংগ্রহ",
                                icon = Icons.Filled.PictureAsPdf,
                                enabled = authorizedConfirmed,
                                testTag = "import_pdf_button",
                                onClick = {
                                    pdfLauncher.launch(arrayOf("application/pdf"))
                                }
                            )
                            ImportOptionCard(
                                title = "অনুমোদিত স্ক্যান নথি / ছবি (অফলাইন OCR)",
                                subtitle = "অনুমোদিত কাগজের তালিকার ছবি থেকে সংখ্যা ও ইংরেজি তথ্য শনাক্তকরণ",
                                icon = Icons.Filled.DocumentScanner,
                                enabled = authorizedConfirmed,
                                testTag = "import_ocr_button",
                                onClick = {
                                    imageOcrLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )

                            OutlinedButton(
                                onClick = onLoadSampleData,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("import_load_sample_button")
                            ) {
                                Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("পরীক্ষামূলক কাল্পনিক নমুনা লোড করুন (১২টি রেকর্ড)")
                            }
                        }
                    }
                }

                is ImportStepState.Parsing -> {
                    item {
                        ProgressStatusCard(
                            title = "ফাইল বিশ্লেষণ চলছে",
                            message = importState.progress.message,
                            processed = importState.progress.processed,
                            total = importState.progress.total
                        )
                    }
                }

                is ImportStepState.Saving -> {
                    item {
                        ProgressStatusCard(
                            title = "স্থানীয় ডাটাবেসে সংরক্ষণ চলছে",
                            message = importState.progress.message,
                            processed = importState.progress.processed,
                            total = importState.progress.total
                        )
                    }
                }

                is ImportStepState.Error -> {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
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
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = "আমদানি সম্পন্ন হয়নি",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Text(
                                    text = importState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (importState.canTryOcrOnPdf && importState.pendingUri != null) {
                                        Button(
                                            onClick = { onStartImportUri(importState.pendingUri, true) },
                                            modifier = Modifier.testTag("pdf_ocr_fallback_button")
                                        ) {
                                            Text("অনুমোদিত স্ক্যান PDF OCR চালান")
                                        }
                                    }
                                    OutlinedButton(onClick = onResetImport) {
                                        Text("পিছনে যান")
                                    }
                                }
                            }
                        }
                    }
                }

                is ImportStepState.MappingAndPreview -> {
                    val preview = importState.preview
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "কলাম ম্যাপিং ও প্রিভিউ: ${importState.table.fileName}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                if (importState.table.infoNote != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = WarningAmberContainer
                                    ) {
                                        Text(
                                            text = importState.table.infoNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarningAmber,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                if (preview.blockedSensitiveColumns.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = VerifiedTealContainer
                                    ) {
                                        Text(
                                            text = "গোপনীয়তা সুরক্ষা: সংবেদনশীল কলাম (${preview.blockedSensitiveColumns.joinToString(", ")}) স্বয়ংক্রিয়ভাবে ব্লক করা হয়েছে এবং ডাটাবেসে সংরক্ষিত হবে না।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VerifiedTeal,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = importState.sourceLabel,
                                    onValueChange = onUpdateSourceLabel,
                                    label = { Text("ডেটা উৎসের বিবরণ") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    text = "শনাক্তকৃত কলাম সমূহ (${importState.table.headers.size}টি):",
                                    style = MaterialTheme.typography.titleSmall
                                )

                                importState.table.headers.forEachIndexed { colIndex, header ->
                                    val selectedField = importState.mappings[colIndex] ?: VoterField.IGNORE
                                    ColumnMappingRow(
                                        headerName = header,
                                        sampleValue = importState.table.rows.firstOrNull()?.getOrNull(colIndex).orEmpty(),
                                        selectedField = selectedField,
                                        onSelectField = { field -> onUpdateMapping(colIndex, field) }
                                    )
                                }

                                HorizontalDivider()

                                Text(
                                    text = "ডুপ্লিকেট রেকর্ড নীতি",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = importState.duplicatePolicy == DuplicatePolicy.SKIP,
                                        onClick = { onUpdateDuplicatePolicy(DuplicatePolicy.SKIP) },
                                        label = { Text("ডুপ্লিকেট বাদ দিন") }
                                    )
                                    FilterChip(
                                        selected = importState.duplicatePolicy == DuplicatePolicy.REPLACE,
                                        onClick = { onUpdateDuplicatePolicy(DuplicatePolicy.REPLACE) },
                                        label = { Text("তথ্য হালনাগাদ করুন") }
                                    )
                                }

                                // Validation Summary
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "যাচাইকরণ সারসংক্ষেপ",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "• মোট সারি: ${BengaliTextUtils.toBengaliNumber(preview.totalDataRows)}   • বৈধ রেকর্ড: ${BengaliTextUtils.toBengaliNumber(preview.validVoters.size)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "• ডুপ্লিকেট (ফাইলে/ডাটাবেসে): ${BengaliTextUtils.toBengaliNumber(preview.duplicateInFileCount + preview.duplicateExistingCount)}   • ত্রুটিপূর্ণ সারি: ${BengaliTextUtils.toBengaliNumber(preview.errors.size)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }

                                // Error Report Section
                                if (preview.errors.isNotEmpty()) {
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showErrorReport = !showErrorReport }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "ত্রুটি প্রতিবেদন (${BengaliTextUtils.toBengaliNumber(preview.errors.size)}টি সারি)",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                                Icon(
                                                    imageVector = if (showErrorReport) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                            }
                                            AnimatedVisibility(visible = showErrorReport) {
                                                Column(
                                                    modifier = Modifier.padding(top = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    preview.errors.take(25).forEach { err ->
                                                        Text(
                                                            text = if (err.rowNumber > 0) {
                                                                "সারি ${BengaliTextUtils.toBengaliNumber(err.rowNumber)}: ${err.reason}"
                                                            } else {
                                                                err.reason
                                                            },
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onErrorContainer
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Preview of first 10 valid records
                                if (preview.validVoters.isNotEmpty()) {
                                    Text(
                                        text = "সংরক্ষণের পূর্বরূপ (প্রথম ${BengaliTextUtils.toBengaliNumber(preview.validVoters.take(10).size)}টি):",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    preview.validVoters.take(10).forEach { v ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${v.serialNumber}. ${v.voterName}",
                                                        style = MaterialTheme.typography.labelLarge
                                                    )
                                                    Text(
                                                        text = listOf(v.village, v.houseName, "ওয়ার্ড ${v.ward}")
                                                            .filter { it.isNotBlank() }
                                                            .joinToString(" • "),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (v.voterNumber.isNotBlank()) {
                                                    Text(
                                                        text = v.voterNumber,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onResetImport,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("বাতিল")
                                    }
                                    Button(
                                        onClick = onConfirmSave,
                                        enabled = preview.validVoters.isNotEmpty(),
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .testTag("confirm_save_import_button")
                                    ) {
                                        Text("সংরক্ষণ করুন (${BengaliTextUtils.toBengaliNumber(preview.validVoters.size)})")
                                    }
                                }
                            }
                        }
                    }
                }

                is ImportStepState.Completed -> {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = VerifiedTealContainer),
                            border = BorderStroke(1.dp, VerifiedTeal.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = VerifiedTeal
                                    )
                                    Text(
                                        text = "ডেটা সফলভাবে সংরক্ষিত হয়েছে",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = VerifiedTeal
                                    )
                                }
                                Text(
                                    text = "উৎস: ${importState.fileName}\nসংরক্ষিত: ${BengaliTextUtils.toBengaliNumber(importState.savedCount)}টি | ডুপ্লিকেট: ${BengaliTextUtils.toBengaliNumber(importState.duplicateCount)}টি | ত্রুটি: ${BengaliTextUtils.toBengaliNumber(importState.errorCount)}টি",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onNavigateToSearch,
                                        modifier = Modifier.weight(1f).testTag("import_done_search_button")
                                    ) {
                                        Text("অনুসন্ধান করুন")
                                    }
                                    OutlinedButton(
                                        onClick = onResetImport,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("আরেকটি আমদানি")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Import Logs
            if (importLogs.isNotEmpty()) {
                item {
                    Text(
                        text = "পূর্ববর্তী আমদানির তালিকা",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(importLogs.size) { idx ->
                    val log = importLogs[idx]
                    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                        .format(Date(log.importedAt))
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = log.fileName,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "${log.fileFormat} • $dateStr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (log.isSyntheticSample) WarningAmberContainer else MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${BengaliTextUtils.toBengaliNumber(log.importedRows)}টি",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (log.isSyntheticSample) WarningAmber else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(enabled = enabled, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        border = BorderStroke(
            1.dp,
            if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (enabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (enabled) subtitle else "উপরের অনুমোদন চেকবক্সে টিক দিয়ে সক্রিয় করুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProgressStatusCard(
    title: String,
    message: String,
    processed: Int,
    total: Int
) {
    val safeTotal = total.coerceAtLeast(1)
    val fraction = (processed.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
            Text(
                text = "${BengaliTextUtils.toBengaliNumber(processed)} / ${BengaliTextUtils.toBengaliNumber(safeTotal)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ColumnMappingRow(
    headerName: String,
    sampleValue: String,
    selectedField: VoterField,
    onSelectField: (VoterField) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(0.48f)) {
            Text(
                text = headerName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            if (sampleValue.isNotBlank()) {
                Text(
                    text = "নমুনা: $sampleValue",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        Box(modifier = Modifier.weight(0.52f)) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedField.labelBn,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                VoterField.entries.forEach { field ->
                    DropdownMenuItem(
                        text = { Text(field.labelBn) },
                        onClick = {
                            onSelectField(field)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
