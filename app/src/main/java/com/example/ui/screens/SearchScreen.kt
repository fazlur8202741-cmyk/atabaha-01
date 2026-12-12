package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.SecuritySettings
import com.example.data.local.VoterEntity
import com.example.data.repository.SearchFilterCriteria
import com.example.ui.SortOrder
import com.example.ui.components.VoterRecordCard
import com.example.util.BengaliTextUtils

@Composable
fun SearchScreen(
    criteria: SearchFilterCriteria,
    results: List<VoterEntity>,
    totalRecordsInDb: Int,
    distinctVillages: List<String>,
    distinctWards: List<String>,
    sortOrder: SortOrder,
    securitySettings: SecuritySettings,
    onUpdateCriteria: ((SearchFilterCriteria) -> SearchFilterCriteria) -> Unit,
    onResetCriteria: () -> Unit,
    onCommitSearchToHistory: () -> Unit,
    onSetSortOrder: (SortOrder) -> Unit,
    onSelectVoter: (VoterEntity) -> Unit,
    onToggleBookmark: (VoterEntity) -> Unit,
    onNavigateToImport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAdvancedFilters by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            // Large Search Header Box
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = criteria.keyword,
                        onValueChange = { value ->
                            onUpdateCriteria { it.copy(keyword = value) }
                        },
                        placeholder = {
                            Text("নাম, ভোটার নম্বর, ক্রমিক, বা গ্রাম দিয়ে খুঁজুন...")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "অনুসন্ধান",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (criteria.keyword.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onUpdateCriteria { it.copy(keyword = "") } },
                                        modifier = Modifier.testTag("clear_search_keyword")
                                    ) {
                                        Icon(Icons.Filled.Clear, contentDescription = "মুছুন")
                                    }
                                }
                                IconButton(
                                    onClick = { showAdvancedFilters = !showAdvancedFilters },
                                    modifier = Modifier.testTag("toggle_advanced_filters")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Tune,
                                        contentDescription = "উন্নত ফিল্টার",
                                        tint = if (showAdvancedFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                keyboardController?.hide()
                                onCommitSearchToHistory()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_keyword_input")
                    )

                    // Quick Filter Chips Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = showAdvancedFilters,
                            onClick = { showAdvancedFilters = !showAdvancedFilters },
                            label = { Text("উন্নত ফিল্টার") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("chip_advanced_filter")
                        )

                        listOf("" to "সকল লিঙ্গ", "পুরুষ" to "পুরুষ", "মহিলা" to "মহিলা").forEach { (value, label) ->
                            FilterChip(
                                selected = criteria.gender == value && (value.isNotEmpty() || criteria.gender.isEmpty()),
                                onClick = { onUpdateCriteria { it.copy(gender = value) } },
                                label = { Text(label) }
                            )
                        }

                        FilterChip(
                            selected = sortOrder == SortOrder.NAME_ASC,
                            onClick = {
                                val next = if (sortOrder == SortOrder.SERIAL_ASC) SortOrder.NAME_ASC else SortOrder.SERIAL_ASC
                                onSetSortOrder(next)
                            },
                            label = { Text(sortOrder.labelBn) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Sort,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }

                    // Expandable Advanced Filter Card
                    AnimatedVisibility(visible = showAdvancedFilters) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "বিস্তারিত অনুসন্ধান ফিল্টার",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = criteria.voterName,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(voterName = v) } },
                                        label = { Text("ভোটারের নাম") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("filter_voter_name")
                                    )
                                    OutlinedTextField(
                                        value = criteria.serialNumber,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(serialNumber = v) } },
                                        label = { Text("ক্রমিক নম্বর") },
                                        singleLine = true,
                                        modifier = Modifier.weight(0.75f).testTag("filter_serial_number")
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = criteria.voterNumber,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(voterNumber = v) } },
                                        label = { Text("ভোটার নম্বর") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("filter_voter_number")
                                    )
                                    OutlinedTextField(
                                        value = criteria.ward,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(ward = v) } },
                                        label = { Text("ওয়ার্ড (যেমন: ২)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(0.75f).testTag("filter_ward")
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = criteria.fatherName,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(fatherName = v) } },
                                        label = { Text("পিতার নাম") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("filter_father_name")
                                    )
                                    OutlinedTextField(
                                        value = criteria.motherName,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(motherName = v) } },
                                        label = { Text("মাতার নাম") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("filter_mother_name")
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = criteria.village,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(village = v) } },
                                        label = { Text("গ্রাম / পাড়া") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("filter_village")
                                    )
                                    OutlinedTextField(
                                        value = criteria.houseName,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(houseName = v) } },
                                        label = { Text("বাড়ির নাম") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("filter_house_name")
                                    )
                                }

                                if (distinctVillages.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        distinctVillages.take(10).forEach { village ->
                                            FilterChip(
                                                selected = criteria.village == village,
                                                onClick = {
                                                    val next = if (criteria.village == village) "" else village
                                                    onUpdateCriteria { it.copy(village = next) }
                                                },
                                                label = { Text(village, style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                    }
                                }

                                if (securitySettings.allowDobDisplay) {
                                    OutlinedTextField(
                                        value = criteria.dateOfBirth,
                                        onValueChange = { v -> onUpdateCriteria { it.copy(dateOfBirth = v) } },
                                        label = { Text("জন্ম তারিখ / বছর (অনুমোদিত হলে)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("filter_dob")
                                    )
                                } else {
                                    Text(
                                        text = "গোপনীয়তা নীতির কারণে জন্মতারিখ দ্বারা অনুসন্ধান বন্ধ রয়েছে (সেটিংস থেকে অনুমোদনযোগ্য)।",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (distinctWards.size > 1) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        distinctWards.forEach { ward ->
                                            FilterChip(
                                                selected = criteria.ward == ward,
                                                onClick = {
                                                    val next = if (criteria.ward == ward) "" else ward
                                                    onUpdateCriteria { it.copy(ward = next) }
                                                },
                                                label = { Text("ওয়ার্ড $ward") }
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onResetCriteria,
                                        modifier = Modifier.weight(1f).testTag("reset_filters_button")
                                    ) {
                                        Text("ফিল্টার মুছুন")
                                    }
                                    Button(
                                        onClick = {
                                            keyboardController?.hide()
                                            onCommitSearchToHistory()
                                            showAdvancedFilters = false
                                        },
                                        modifier = Modifier.weight(1f).testTag("apply_filters_button")
                                    ) {
                                        Text("খুঁজুন ও সংরক্ষণ")
                                    }
                                }
                            }
                        }
                    }

                    // Result Count Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "পাওয়া গেছে: ${BengaliTextUtils.toBengaliNumber(results.size)}টি রেকর্ড",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (criteria.hasAnyCriteria()) {
                            TextButton(onClick = { onCommitSearchToHistory() }) {
                                Text("ইতিহাসে সংরক্ষণ করুন")
                            }
                        }
                    }
                }
            }

            // Results List or Empty State
            if (totalRecordsInDb == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "এখনো কোনো ভোটার তালিকা আমদানি করা হয়নি",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "অনুসন্ধান শুরু করতে অনুমোদিত CSV, Excel বা PDF ফাইল আমদানি করুন অথবা ড্যাশবোর্ড থেকে পরীক্ষামূলক কাল্পনিক নমুনা লোড করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onNavigateToImport) {
                            Text("ডেটা আমদানিতে যান")
                        }
                    }
                }
            } else if (results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "কোনো মিল পাওয়া যায়নি",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "বানান বা ফিল্টার পরিবর্তন করে পুনরায় চেষ্টা করুন। বাংলা বা ইংরেজি যেকোনো সংখ্যা ব্যবহার করা যাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(onClick = onResetCriteria) {
                            Text("সব ফিল্টার রিসেট করুন")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(results, key = { it.id }) { voter ->
                        VoterRecordCard(
                            voter = voter,
                            settings = securitySettings,
                            onClick = { onSelectVoter(voter) },
                            onToggleBookmark = { onToggleBookmark(voter) }
                        )
                    }
                }
            }
        }
    }
}
