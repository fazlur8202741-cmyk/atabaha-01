package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.importer.FileImportParser
import com.example.data.importer.ImportPreviewResult
import com.example.data.importer.ImportValidator
import com.example.data.importer.ParsedImportTable
import com.example.data.importer.VoterField
import com.example.data.local.ImportLogEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.SecuritySettings
import com.example.data.local.VoterEntity
import com.example.data.repository.DuplicatePolicy
import com.example.data.repository.ImportProgress
import com.example.data.repository.SearchFilterCriteria
import com.example.data.repository.VoterRepository
import com.example.util.BengaliTextUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOrder(val labelBn: String) {
    SERIAL_ASC("ক্রমিক অনুযায়ী"),
    NAME_ASC("নাম (ক-হ) অনুযায়ী")
}

sealed class ImportStepState {
    data object Idle : ImportStepState()
    data class Parsing(val progress: ImportProgress) : ImportStepState()
    data class MappingAndPreview(
        val table: ParsedImportTable,
        val mappings: Map<Int, VoterField>,
        val preview: ImportPreviewResult,
        val duplicatePolicy: DuplicatePolicy = DuplicatePolicy.SKIP,
        val sourceLabel: String = table.fileName
    ) : ImportStepState()
    data class Saving(val progress: ImportProgress) : ImportStepState()
    data class Completed(
        val savedCount: Int,
        val duplicateCount: Int,
        val errorCount: Int,
        val fileName: String
    ) : ImportStepState()
    data class Error(val message: String, val canTryOcrOnPdf: Boolean = false, val pendingUri: Uri? = null) : ImportStepState()
}

data class DashboardUiState(
    val totalRecords: Int = 0,
    val maleCount: Int = 0,
    val femaleCount: Int = 0,
    val syntheticCount: Int = 0,
    val bookmarkCount: Int = 0,
    val villageCount: Int = 0,
    val latestImport: ImportLogEntity? = null,
    val securitySettings: SecuritySettings = SecuritySettings(),
    val isDeviceOnline: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = VoterRepository(application)
    private val parser = FileImportParser(application)

    private val _isDeviceOnline = MutableStateFlow(checkCurrentConnectivity(application))
    val isDeviceOnline: StateFlow<Boolean> = _isDeviceOnline.asStateFlow()

    private val _isUnlockedThisSession = MutableStateFlow(false)
    private val _hasAuthorizedSensitiveSession = MutableStateFlow(false)
    val hasAuthorizedSensitiveSession: StateFlow<Boolean> = _hasAuthorizedSensitiveSession.asStateFlow()

    val securitySettings: StateFlow<SecuritySettings> = repository.securitySettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SecuritySettings())

    val isAppLocked: StateFlow<Boolean> = combine(
        securitySettings,
        _isUnlockedThisSession
    ) { settings, unlocked ->
        settings.isAppLockEnabled && settings.hasPinConfigured && !unlocked
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val allVoters: StateFlow<List<VoterEntity>> = repository.allVoters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val distinctVillages: StateFlow<List<String>> = repository.distinctVillages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val distinctWards: StateFlow<List<String>> = repository.distinctWards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val importLogs: StateFlow<List<ImportLogEntity>> = repository.importLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardState: StateFlow<DashboardUiState> = combine(
        combine(
            repository.totalCount,
            repository.maleCount,
            repository.femaleCount,
            repository.syntheticCount,
            repository.bookmarkCount
        ) { total, male, female, synthetic, bookmarks ->
            listOf(total, male, female, synthetic, bookmarks)
        },
        distinctVillages,
        repository.latestImport,
        securitySettings,
        isDeviceOnline
    ) { counts, villages, latestImport, settings, online ->
        DashboardUiState(
            totalRecords = counts[0],
            maleCount = counts[1],
            femaleCount = counts[2],
            syntheticCount = counts[3],
            bookmarkCount = counts[4],
            villageCount = villages.size,
            latestImport = latestImport,
            securitySettings = settings,
            isDeviceOnline = online
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    // Search state
    private val _searchCriteria = MutableStateFlow(SearchFilterCriteria())
    val searchCriteria: StateFlow<SearchFilterCriteria> = _searchCriteria.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.SERIAL_ASC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    val searchResults: StateFlow<List<VoterEntity>> = combine(
        allVoters,
        _searchCriteria,
        _sortOrder,
        securitySettings
    ) { voters, criteria, sort, settings ->
        val filtered = repository.filterVoters(
            voters = voters,
            criteria = criteria,
            allowDobSearch = settings.allowDobDisplay
        )
        when (sort) {
            SortOrder.SERIAL_ASC -> filtered.sortedBy {
                BengaliTextUtils.toEnglishDigits(it.serialNumber).toIntOrNull() ?: Int.MAX_VALUE
            }
            SortOrder.NAME_ASC -> filtered.sortedBy { it.voterName }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Bookmarks search state
    private val _bookmarkQuery = MutableStateFlow("")
    val bookmarkQuery: StateFlow<String> = _bookmarkQuery.asStateFlow()

    val filteredBookmarks: StateFlow<List<VoterEntity>> = combine(
        repository.bookmarkedVoters,
        _bookmarkQuery
    ) { bookmarks, query ->
        if (query.isBlank()) {
            bookmarks
        } else {
            bookmarks.filter { v ->
                BengaliTextUtils.containsNormalized(v.voterName, query) ||
                    BengaliTextUtils.containsNormalized(v.voterNumber, query) ||
                    BengaliTextUtils.containsNormalized(v.serialNumber, query) ||
                    BengaliTextUtils.containsNormalized(v.village, query) ||
                    BengaliTextUtils.containsNormalized(v.houseName, query)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Import workflow state
    private val _importState = MutableStateFlow<ImportStepState>(ImportStepState.Idle)
    val importState: StateFlow<ImportStepState> = _importState.asStateFlow()

    // Status message snackbar
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isDeviceOnline.value = checkCurrentConnectivity(application)
        }

        override fun onLost(network: Network) {
            _isDeviceOnline.value = checkCurrentConnectivity(application)
        }
    }

    init {
        runCatching {
            connectivityManager?.registerDefaultNetworkCallback(networkCallback)
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching {
            connectivityManager?.unregisterNetworkCallback(networkCallback)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun observeVoterById(id: Long) = repository.observeVoterById(id)

    // Search actions
    fun updateSearchCriteria(transform: (SearchFilterCriteria) -> SearchFilterCriteria) {
        _searchCriteria.value = transform(_searchCriteria.value)
    }

    fun resetSearchCriteria() {
        _searchCriteria.value = SearchFilterCriteria()
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun commitSearchToHistory() {
        val criteria = _searchCriteria.value
        if (!criteria.hasAnyCriteria()) return
        val count = searchResults.value.size
        viewModelScope.launch {
            repository.recordSearch(criteria, count)
        }
    }

    fun applyHistoryItem(item: SearchHistoryEntity) {
        _searchCriteria.value = SearchFilterCriteria(
            keyword = item.keyword,
            ward = item.wardFilter,
            gender = item.genderFilter,
            village = item.villageFilter
        )
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            repository.clearSearchHistory()
            _statusMessage.value = "অনুসন্ধান ইতিহাস সম্পূর্ণ মুছে ফেলা হয়েছে।"
        }
    }

    // Bookmark actions
    fun updateBookmarkQuery(query: String) {
        _bookmarkQuery.value = query
    }

    fun toggleBookmark(voter: VoterEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(voter.id, voter.isBookmarked)
            _statusMessage.value = if (voter.isBookmarked) {
                "বুকমার্ক থেকে সরানো হয়েছে।"
            } else {
                "রেকর্ডটি বুকমার্কে সংরক্ষণ করা হয়েছে।"
            }
        }
    }

    // Import actions
    fun startImportFromUri(uri: Uri, forceOcrOnPdf: Boolean = false) {
        viewModelScope.launch {
            _importState.value = ImportStepState.Parsing(
                ImportProgress(0, 1, "অনুমোদিত ফাইল পড়া শুরু হচ্ছে...")
            )
            try {
                val parsed = parser.parseDocument(uri, forceOcrOnPdf) { done, total, msg ->
                    _importState.value = ImportStepState.Parsing(ImportProgress(done, total, msg))
                }

                if (parsed.requiresOcrFallback) {
                    _importState.value = ImportStepState.Error(
                        message = parsed.infoNote ?: "PDF-এ পাঠযোগ্য লেখা পাওয়া যায়নি।",
                        canTryOcrOnPdf = true,
                        pendingUri = uri
                    )
                    return@launch
                }

                if (parsed.rows.isEmpty() || parsed.headers.isEmpty()) {
                    _importState.value = ImportStepState.Error(
                        message = parsed.infoNote ?: "ফাইল থেকে কোনো বৈধ ডেটা সারি পাওয়া যায়নি।"
                    )
                    return@launch
                }

                val autoMappings = ImportValidator.autoDetectMappings(parsed.headers)
                val existingKeys = repository.getExistingDedupeKeys()
                val preview = ImportValidator.validateAndBuildPreview(
                    table = parsed,
                    mappings = autoMappings,
                    existingDedupeKeys = existingKeys,
                    sourceLabel = parsed.fileName
                )
                _importState.value = ImportStepState.MappingAndPreview(
                    table = parsed,
                    mappings = autoMappings,
                    preview = preview,
                    duplicatePolicy = DuplicatePolicy.SKIP,
                    sourceLabel = parsed.fileName
                )
            } catch (e: Exception) {
                _importState.value = ImportStepState.Error(
                    message = "ফাইল প্রক্রিয়াকরণে ত্রুটি: ${e.localizedMessage ?: "অজানা ত্রুটি"}"
                )
            }
        }
    }

    fun updateColumnMapping(columnIndex: Int, newField: VoterField) {
        val current = _importState.value as? ImportStepState.MappingAndPreview ?: return
        val updatedMappings = current.mappings.toMutableMap()
        if (newField != VoterField.IGNORE) {
            // Ensure unique mapping per field
            updatedMappings.entries.filter { it.value == newField && it.key != columnIndex }
                .forEach { updatedMappings[it.key] = VoterField.IGNORE }
        }
        updatedMappings[columnIndex] = newField

        viewModelScope.launch {
            val existingKeys = repository.getExistingDedupeKeys()
            val newPreview = ImportValidator.validateAndBuildPreview(
                table = current.table,
                mappings = updatedMappings,
                existingDedupeKeys = existingKeys,
                sourceLabel = current.sourceLabel
            )
            _importState.value = current.copy(
                mappings = updatedMappings,
                preview = newPreview
            )
        }
    }

    fun updateDuplicatePolicy(policy: DuplicatePolicy) {
        val current = _importState.value as? ImportStepState.MappingAndPreview ?: return
        _importState.value = current.copy(duplicatePolicy = policy)
    }

    fun updateSourceLabel(label: String) {
        val current = _importState.value as? ImportStepState.MappingAndPreview ?: return
        viewModelScope.launch {
            val existingKeys = repository.getExistingDedupeKeys()
            val newPreview = ImportValidator.validateAndBuildPreview(
                table = current.table,
                mappings = current.mappings,
                existingDedupeKeys = existingKeys,
                sourceLabel = label
            )
            _importState.value = current.copy(
                sourceLabel = label,
                preview = newPreview
            )
        }
    }

    fun confirmAndSaveImport() {
        val current = _importState.value as? ImportStepState.MappingAndPreview ?: return
        viewModelScope.launch {
            _importState.value = ImportStepState.Saving(
                ImportProgress(0, current.preview.validVoters.size.coerceAtLeast(1), "সংরক্ষণ শুরু হচ্ছে...")
            )
            val saved = repository.saveImportedVoters(
                voters = current.preview.validVoters,
                fileName = current.table.fileName,
                fileFormat = current.table.fileFormat,
                totalParsedRows = current.preview.totalDataRows,
                duplicateCountInFile = current.preview.duplicateInFileCount,
                errorCount = current.preview.errors.size,
                duplicatePolicy = current.duplicatePolicy,
                isSyntheticSample = false,
                onProgress = { prog ->
                    _importState.value = ImportStepState.Saving(prog)
                }
            )
            _importState.value = ImportStepState.Completed(
                savedCount = saved,
                duplicateCount = current.preview.duplicateInFileCount + current.preview.duplicateExistingCount,
                errorCount = current.preview.errors.size,
                fileName = current.table.fileName
            )
        }
    }

    fun resetImportState() {
        _importState.value = ImportStepState.Idle
    }

    fun loadSyntheticSampleData() {
        viewModelScope.launch {
            val count = repository.loadSyntheticTestDataset()
            _statusMessage.value = "${BengaliTextUtils.toBengaliNumber(count)}টি কাল্পনিক পরীক্ষামূলক নমুনা রেকর্ড লোড হয়েছে।"
        }
    }

    fun removeSyntheticSampleData() {
        viewModelScope.launch {
            repository.removeSyntheticSamples()
            _statusMessage.value = "সকল কাল্পনিক পরীক্ষামূলক নমুনা রেকর্ড মুছে ফেলা হয়েছে।"
        }
    }

    // Security & Privacy actions
    fun unlockAppWithPin(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repository.securityPreferences.verifyPin(pin)
            if (ok) {
                _isUnlockedThisSession.value = true
                _hasAuthorizedSensitiveSession.value = true
            }
            onResult(ok)
        }
    }

    fun authorizeSensitiveViewWithPin(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val settings = securitySettings.first()
            val ok = if (settings.isAppLockEnabled && settings.hasPinConfigured) {
                repository.securityPreferences.verifyPin(pin)
            } else {
                true
            }
            if (ok) {
                _hasAuthorizedSensitiveSession.value = true
            }
            onResult(ok)
        }
    }

    fun authorizeSensitiveViewWithoutPin() {
        _hasAuthorizedSensitiveSession.value = true
    }

    fun revokeSensitiveViewSession() {
        _hasAuthorizedSensitiveSession.value = false
    }

    fun enableAppLockWithPin(pin: String) {
        viewModelScope.launch {
            repository.securityPreferences.setPinAndEnableLock(pin)
            _isUnlockedThisSession.value = true
            _statusMessage.value = "৪-অঙ্কের অ্যাপ লক পিন সক্রিয় করা হয়েছে।"
        }
    }

    fun disableAppLock() {
        viewModelScope.launch {
            repository.securityPreferences.disableAppLock()
            _isUnlockedThisSession.value = false
            _statusMessage.value = "অ্যাপ লক বন্ধ করা হয়েছে।"
        }
    }

    fun setRestrictSensitiveFields(restrict: Boolean) {
        viewModelScope.launch {
            repository.securityPreferences.setRestrictSensitiveFields(restrict)
            if (restrict) {
                _hasAuthorizedSensitiveSession.value = false
            }
        }
    }

    fun setAllowDobDisplay(allow: Boolean) {
        viewModelScope.launch {
            repository.securityPreferences.setAllowDobDisplay(allow)
        }
    }

    fun setAllowVoterNumberDisplay(allow: Boolean) {
        viewModelScope.launch {
            repository.securityPreferences.setAllowVoterNumberDisplay(allow)
        }
    }

    fun exportBackup(uri: Uri, asCsv: Boolean) {
        viewModelScope.launch {
            try {
                val count = repository.exportBackupToUri(uri, asCsv)
                _statusMessage.value = "${BengaliTextUtils.toBengaliNumber(count)}টি রেকর্ডের অফলাইন ব্যাকআপ সংরক্ষিত হয়েছে।"
            } catch (e: Exception) {
                _statusMessage.value = "ব্যাকআপ রপ্তানিতে ত্রুটি: ${e.localizedMessage ?: "ব্যর্থ"}"
            }
        }
    }

    fun deleteAllVoterData() {
        viewModelScope.launch {
            repository.deleteAllVoterData()
            _statusMessage.value = "সকল আমদানিকৃত ভোটার রেকর্ড মুছে ফেলা হয়েছে।"
        }
    }

    fun wipeEverythingSecurely() {
        viewModelScope.launch {
            repository.wipeEverythingSecurely()
            _isUnlockedThisSession.value = false
            _hasAuthorizedSensitiveSession.value = false
            _searchCriteria.value = SearchFilterCriteria()
            _bookmarkQuery.value = ""
            _importState.value = ImportStepState.Idle
            _statusMessage.value = "সম্পূর্ণ স্থানীয় ডেটা নিরাপদে মুছে ফেলা হয়েছে।"
        }
    }

    private fun checkCurrentConnectivity(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
