package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.SecuritySettings
import com.example.ui.components.PinSetupDialog
import com.example.ui.theme.VerifiedTeal
import com.example.ui.theme.VerifiedTealContainer
import com.example.util.BengaliTextUtils

@Composable
fun PrivacySettingsScreen(
    settings: SecuritySettings,
    totalRecords: Int,
    syntheticCount: Int,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onSetRestrictSensitive: (Boolean) -> Unit,
    onSetAllowDob: (Boolean) -> Unit,
    onSetAllowVoterNumber: (Boolean) -> Unit,
    onExportBackup: (Uri, Boolean) -> Unit,
    onRemoveSyntheticSamples: () -> Unit,
    onDeleteAllVoters: () -> Unit,
    onClearHistory: () -> Unit,
    onWipeEverything: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var exportAuthorized by remember { mutableStateOf(false) }
    var confirmAction by remember { mutableStateOf<String?>(null) }

    val jsonBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { onExportBackup(it, false) } }

    val csvBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let { onExportBackup(it, true) } }

    if (showPinSetupDialog) {
        PinSetupDialog(
            onConfirmPin = { pin ->
                onEnablePin(pin)
                showPinSetupDialog = false
            },
            onDismiss = { showPinSetupDialog = false }
        )
    }

    if (confirmAction != null) {
        val (title, body, onConfirm) = when (confirmAction) {
            "DELETE_VOTERS" -> Triple(
                "সকল ভোটার ডেটা মুছুন",
                "আপনি কি নিশ্চিত? ডিভাইসে সংরক্ষিত সকল ${BengaliTextUtils.toBengaliNumber(totalRecords)}টি ভোটার রেকর্ড ও আমদানি লগ স্থায়ীভাবে মুছে যাবে।",
                onDeleteAllVoters
            )
            "WIPE_ALL" -> Triple(
                "সম্পূর্ণ অ্যাপ রিসেট করুন",
                "সকল ভোটার রেকর্ড, বুকমার্ক, অনুসন্ধান ইতিহাস এবং অ্যাপ লক পিন স্থায়ীভাবে মুছে যাবে। এই কাজটি পূর্বাবস্থায় ফেরানো যাবে না।",
                onWipeEverything
            )
            else -> Triple(
                "অনুসন্ধান ইতিহাস মুছুন",
                "সকল সংরক্ষিত অনুসন্ধান ইতিহাস মুছে ফেলা হবে।",
                onClearHistory
            )
        }
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            title = { Text(title) },
            text = { Text(body) },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirm()
                        confirmAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("নিশ্চিত মুছুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) {
                    Text("বাতিল")
                }
            }
        )
    }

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
            // Local Storage Architecture Explanation
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = VerifiedTealContainer),
                    border = BorderStroke(1.dp, VerifiedTeal.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = VerifiedTeal
                            )
                            Text(
                                text = "স্থানীয় অফলাইন ডেটা সংরক্ষণ ব্যাখ্যা",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF064E3B)
                            )
                        }
                        Text(
                            text = "• সকল আমদানিকৃত ভোটার রেকর্ড কেবল আপনার ডিভাইসের অভ্যন্তরীণ Room SQLite ডাটাবেসে সংরক্ষিত হয়।\n" +
                                "• অ্যাপটির কোনো ইন্টারনেট পারমিশন নেই — কোনো সার্ভারে ডেটা আপলোড বা বিশ্লেষণ পাঠানো হয় না।\n" +
                                "• কোনো সর্বজনীন ডিরেক্টরি বা ওয়েব সার্চ যুক্ত নয়।\n" +
                                "• এনআইডি (NID) নম্বর আমদানির সময় স্বয়ংক্রিয়ভাবে ব্লক করা হয়।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF064E3B)
                        )
                    }
                }
            }

            // Access Controls Card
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("অ্যাক্সেস কন্ট্রোল ও তথ্য সুরক্ষা", style = MaterialTheme.typography.titleMedium)
                        }

                        SettingSwitchRow(
                            title = "সংবেদনশীল তথ্য সীমাবদ্ধ রাখুন",
                            subtitle = "ডিফল্টভাবে পিতা/মাতার নাম ও জন্মতারিখ আড়াল থাকবে; দেখতে অনুমোদন লাগবে।",
                            checked = settings.restrictSensitiveFields,
                            testTag = "switch_restrict_sensitive",
                            onCheckedChange = onSetRestrictSensitive
                        )

                        HorizontalDivider()

                        SettingSwitchRow(
                            title = "ভোটার নম্বর প্রদর্শন করুন",
                            subtitle = "অনুসন্ধান কার্ড ও বিস্তারিত ভিউতে ভোটার নম্বর দেখাবে।",
                            checked = settings.allowVoterNumberDisplay,
                            testTag = "switch_allow_voter_no",
                            onCheckedChange = onSetAllowVoterNumber
                        )

                        HorizontalDivider()

                        SettingSwitchRow(
                            title = "জন্ম তারিখ প্রদর্শন ও ফিল্টার অনুমতি",
                            subtitle = "আইনসম্মতভাবে ডেটাসেটে থাকলে এবং অনুমোদিত হলেই কেবল জন্মতারিখ প্রদর্শন করবে (ডিফল্ট বন্ধ)।",
                            checked = settings.allowDobDisplay,
                            testTag = "switch_allow_dob",
                            onCheckedChange = onSetAllowDob
                        )
                    }
                }
            }

            // App Lock (PIN) Card
            item {
                Card(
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
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("অ্যাপ লক (পিন সুরক্ষা)", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = if (settings.isAppLockEnabled) {
                                "৪-অঙ্কের অ্যাপ লক পিন সক্রিয় আছে। অ্যাপ চালু ও সংবেদনশীল তথ্য দেখার সময় পিন প্রয়োজন হবে।"
                            } else {
                                "ঐচ্ছিক ৪-অঙ্কের পিন সেট করে অননুমোদিত প্রবেশ থেকে স্থানীয় রেকর্ড সুরক্ষিত রাখুন।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { showPinSetupDialog = true },
                                modifier = Modifier.weight(1f).testTag("configure_pin_button")
                            ) {
                                Text(if (settings.isAppLockEnabled) "পিন পরিবর্তন করুন" else "পিন সেট করুন")
                            }
                            if (settings.isAppLockEnabled) {
                                OutlinedButton(
                                    onClick = onDisablePin,
                                    modifier = Modifier.weight(1f).testTag("disable_pin_button")
                                ) {
                                    Text("অ্যাপ লক বন্ধ করুন")
                                }
                            }
                        }
                    }
                }
            }

            // Offline Manual Backup Card
            item {
                Card(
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
                            Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("ম্যানুয়াল অফলাইন ব্যাকআপ", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "সতর্কতা: যথাযথ আইনি বা প্রশাসনিক অনুমোদন ছাড়া কখনো ব্যক্তিগত ভোটার রেকর্ড অন্যের সাথে শেয়ার বা রপ্তানি করবেন না।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { exportAuthorized = !exportAuthorized }
                        ) {
                            Checkbox(
                                checked = exportAuthorized,
                                onCheckedChange = { exportAuthorized = it },
                                modifier = Modifier.testTag("export_authorization_checkbox")
                            )
                            Text(
                                text = "ব্যাকআপ রপ্তানির জন্য আমার বৈধ অনুমোদন রয়েছে।",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { jsonBackupLauncher.launch("atabaha_ward2_backup.json") },
                                enabled = exportAuthorized && totalRecords > 0,
                                modifier = Modifier.weight(1f).testTag("export_json_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("JSON ব্যাকআপ")
                            }
                            OutlinedButton(
                                onClick = { csvBackupLauncher.launch("atabaha_ward2_backup.csv") },
                                enabled = exportAuthorized && totalRecords > 0,
                                modifier = Modifier.weight(1f).testTag("export_csv_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("CSV ব্যাকআপ")
                            }
                        }
                    }
                }
            }

            // Secure Data Deletion Card
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text("নিরাপদ ডেটা মুছে ফেলা", style = MaterialTheme.typography.titleMedium)
                        }

                        if (syntheticCount > 0) {
                            OutlinedButton(
                                onClick = onRemoveSyntheticSamples,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("শুধু কাল্পনিক নমুনা ডেটা মুছুন (${BengaliTextUtils.toBengaliNumber(syntheticCount)}টি)")
                            }
                        }

                        OutlinedButton(
                            onClick = { confirmAction = "CLEAR_HISTORY" },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("অনুসন্ধান ইতিহাস মুছুন")
                        }

                        OutlinedButton(
                            onClick = { confirmAction = "DELETE_VOTERS" },
                            enabled = totalRecords > 0,
                            modifier = Modifier.fillMaxWidth().testTag("delete_all_voters_button")
                        ) {
                            Text("সকল ভোটার রেকর্ড মুছুন", color = MaterialTheme.colorScheme.error)
                        }

                        Button(
                            onClick = { confirmAction = "WIPE_ALL" },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth().testTag("wipe_everything_button")
                        ) {
                            Text("সম্পূর্ণ অ্যাপ ডেটা নিরাপদে রিসেট করুন")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
