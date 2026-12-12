package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.SecuritySettings
import com.example.data.local.VoterEntity
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.VerifiedTealContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import com.example.util.BengaliTextUtils

@Composable
fun OfflineStatusBadge(
    isDeviceOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val label = if (isDeviceOnline) {
        "১০০% স্থানীয় সংরক্ষণ • কোনো ক্লাউড আপলোড নেই"
    } else {
        "অফলাইন মোড সক্রিয় • ইন্টারনেট ছাড়াই কার্যকর"
    }
    Surface(
        modifier = modifier.testTag("offline_status_badge"),
        shape = RoundedCornerShape(50),
        color = VerifiedTealContainer,
        border = BorderStroke(1.dp, VerifiedTeal.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CloudOff,
                contentDescription = "অফলাইন স্থিতি",
                tint = VerifiedTeal,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF064E3B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VoterRecordCard(
    voter: VoterEntity,
    settings: SecuritySettings,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("voter_card_${voter.id}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(
                        text = "ক্রমিক ${voter.serialNumber.ifBlank { "—" }}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (voter.isSyntheticSample) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = WarningAmberContainer
                    ) {
                        Text(
                            text = "কাল্পনিক নমুনা",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarningAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (voter.gender.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = voter.gender,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bookmark_toggle_${voter.id}")
                ) {
                    Icon(
                        imageVector = if (voter.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (voter.isBookmarked) "বুকমার্ক সরান" else "বুকমার্ক করুন",
                        tint = if (voter.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = voter.voterName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (settings.allowVoterNumberDisplay && voter.voterNumber.isNotBlank()) {
                        Text(
                            text = "ভোটার নম্বর: ${voter.voterNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                val areaText = buildList {
                    if (voter.village.isNotBlank()) add(voter.village)
                    if (voter.houseName.isNotBlank()) add(voter.houseName)
                    add("ওয়ার্ড ${voter.ward}")
                    add("${voter.unionName}, ${voter.upazila}")
                }.joinToString(" • ")
                Text(
                    text = areaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun RecordDetailDialog(
    voter: VoterEntity,
    settings: SecuritySettings,
    hasAuthorizedSensitiveSession: Boolean,
    onAuthorizeWithPin: (String, (Boolean) -> Unit) -> Unit,
    onAuthorizeDirect: () -> Unit,
    onRevokeAuthorization: () -> Unit,
    onToggleBookmark: () -> Unit,
    onDismiss: () -> Unit
) {
    val canViewSensitive = !settings.restrictSensitiveFields || hasAuthorizedSensitiveSession
    var showPinPrompt by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 560.dp)
                .testTag("record_detail_dialog"),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
            ) {
                // Navy Header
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "ক্রমিক নং ${voter.serialNumber.ifBlank { "—" }} • ওয়ার্ড ${voter.ward}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            IconButton(
                                onClick = onToggleBookmark,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_bookmark_button")
                            ) {
                                Icon(
                                    imageVector = if (voter.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "বুকমার্ক পরিবর্তন",
                                    tint = Color.White
                                )
                            }
                        }

                        Text(
                            text = voter.voterName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )

                        if (voter.isSyntheticSample) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = WarningAmberContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = WarningAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "কাল্পনিক পরীক্ষামূলক ডেটা — প্রকৃত ভোটার নয়",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarningAmber
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Privacy & Access Control Notice
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (canViewSensitive) VerifiedTealContainer else MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(
                            1.dp,
                            if (canViewSensitive) VerifiedTeal.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (canViewSensitive) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (canViewSensitive) VerifiedTeal else MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (canViewSensitive) {
                                        "অনুমোদিত বিস্তারিত প্রদর্শন সক্রিয়"
                                    } else {
                                        "সংবেদনশীল তথ্য সুরক্ষিত ও আড়াল করা আছে"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "এনআইডি (NID) নম্বর ও অপ্রয়োজনীয় ব্যক্তিগত তথ্য এই অ্যাপে কখনো প্রদর্শন করা হয় না।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Standard Permitted Administrative Fields
                    DetailFieldRow("ভোটার নম্বর", if (settings.allowVoterNumberDisplay) voter.voterNumber.ifBlank { "তথ্য নেই" } else "সেটিংসে সীমাবদ্ধ")
                    DetailFieldRow("লিঙ্গ", voter.gender.ifBlank { "উল্লেখ নেই" })
                    DetailFieldRow("গ্রাম / পাড়া", voter.village.ifBlank { "উল্লেখ নেই" })
                    DetailFieldRow("বাড়ির নাম", voter.houseName.ifBlank { "উল্লেখ নেই" })
                    DetailFieldRow(
                        "প্রশাসনিক এলাকা",
                        "ওয়ার্ড ${voter.ward}, ${voter.unionName} ইউনিয়ন, ${voter.upazila}, ${voter.district}"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    // Access-Controlled Sensitive Family & DOB Fields
                    DetailFieldRow(
                        label = "পিতার নাম",
                        value = when {
                            voter.fatherName.isBlank() -> "আমদানিকৃত ডেটায় নেই"
                            canViewSensitive -> voter.fatherName
                            else -> BengaliTextUtils.maskName(voter.fatherName)
                        }
                    )
                    DetailFieldRow(
                        label = "মাতার নাম",
                        value = when {
                            voter.motherName.isBlank() -> "আমদানিকৃত ডেটায় নেই"
                            canViewSensitive -> voter.motherName
                            else -> BengaliTextUtils.maskName(voter.motherName)
                        }
                    )

                    if (settings.allowDobDisplay && voter.dateOfBirth.isNotBlank()) {
                        DetailFieldRow(
                            label = "জন্ম তারিখ",
                            value = if (canViewSensitive) voter.dateOfBirth else BengaliTextUtils.maskDob(voter.dateOfBirth)
                        )
                    } else {
                        DetailFieldRow(
                            label = "জন্ম তারিখ",
                            value = "গোপনীয়তা নীতির কারণে প্রদর্শন বন্ধ"
                        )
                    }

                    DetailFieldRow("ডেটা উৎস", voter.sourceLabel.ifBlank { "স্থানীয় আমদানি" })

                    // PIN / Authorization prompt
                    AnimatedVisibility(visible = showPinPrompt) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.shapes.medium
                                )
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "অনুমোদিত ৪-অঙ্কের পিন প্রবেশ করান",
                                style = MaterialTheme.typography.labelLarge
                            )
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                                label = { Text("পিন নম্বর") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("detail_pin_input")
                            )
                            if (pinError != null) {
                                Text(
                                    text = pinError!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showPinPrompt = false; pinInput = ""; pinError = null }) {
                                    Text("বাতিল")
                                }
                                Button(
                                    onClick = {
                                        onAuthorizeWithPin(pinInput) { ok ->
                                            if (ok) {
                                                showPinPrompt = false
                                                pinInput = ""
                                                pinError = null
                                            } else {
                                                pinError = "ভুল পিন! আবার চেষ্টা করুন।"
                                            }
                                        }
                                    }
                                ) {
                                    Text("যাচাই করুন")
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (settings.restrictSensitiveFields) {
                            if (!hasAuthorizedSensitiveSession) {
                                OutlinedButton(
                                    onClick = {
                                        if (settings.isAppLockEnabled && settings.hasPinConfigured) {
                                            showPinPrompt = true
                                        } else {
                                            onAuthorizeDirect()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("authorize_sensitive_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("অনুমোদিত তথ্য দেখুন")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onRevokeAuthorization,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lock_sensitive_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("তথ্য পুনরায় লক করুন")
                                }
                            }
                        }

                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("close_detail_button")
                        ) {
                            Text("বন্ধ করুন")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Composable
fun PinLockScreen(
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit
) {
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyPrimary, NavySecondary)))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.15f),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "অ্যাপ লক",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "আতাবহ ২নং ওয়ার্ড ভোটার অনুসন্ধান",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "প্রবেশ করতে আপনার ৪-অঙ্কের পিন দিন",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }

            // 4-dot PIN indicator
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { idx ->
                    val filled = idx < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (filled) Color.White else Color.White.copy(alpha = 0.25f))
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFCA5A5)
                )
            }

            // Numeric Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("CLR", "0", "DEL")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { key ->
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .size(70.dp)
                                    .testTag("pin_key_$key")
                                    .clickable {
                                        errorMessage = null
                                        when (key) {
                                            "CLR" -> enteredPin = ""
                                            "DEL" -> if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                                            else -> {
                                                if (enteredPin.length < 4) {
                                                    val next = enteredPin + key
                                                    enteredPin = next
                                                    if (next.length == 4) {
                                                        onVerifyPin(next) { ok ->
                                                            if (!ok) {
                                                                errorMessage = "পিন মেলেনি। পুনরায় চেষ্টা করুন।"
                                                                enteredPin = ""
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "DEL") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "মুছুন",
                                            tint = Color.White
                                        )
                                    } else {
                                        Text(
                                            text = if (key == "CLR") "মুছুন" else BengaliTextUtils.toBengaliDigits(key),
                                            style = if (key == "CLR") MaterialTheme.typography.labelMedium else MaterialTheme.typography.headlineSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PinSetupDialog(
    onConfirmPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("৪-অঙ্কের অ্যাপ লক পিন নির্ধারণ") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "পিনটি SHA-256 হ্যাশ হিসেবে শুধুমাত্র এই ডিভাইসে সুরক্ষিত থাকে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                    label = { Text("নতুন পিন (৪ সংখ্যা)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("setup_pin_input")
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) confirmPin = it },
                    label = { Text("পিন নিশ্চিত করুন") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("setup_pin_confirm_input")
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        pin.length != 4 -> error = "অনুগ্রহ করে ৪ সংখ্যার পিন দিন।"
                        pin != confirmPin -> error = "দুটি পিন মিলছে না।"
                        else -> onConfirmPin(pin)
                    }
                },
                modifier = Modifier.testTag("save_pin_button")
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
