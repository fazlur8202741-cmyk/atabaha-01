package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.securityDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "atabaha_security_prefs"
)

data class SecuritySettings(
    val isAppLockEnabled: Boolean = false,
    val restrictSensitiveFields: Boolean = true,
    val allowDobDisplay: Boolean = false,
    val allowVoterNumberDisplay: Boolean = true,
    val totalSearchCount: Int = 0,
    val todaySearchCount: Int = 0,
    val hasPinConfigured: Boolean = false
)

class SecurityPreferences(private val context: Context) {

    private object Keys {
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val RESTRICT_SENSITIVE = booleanPreferencesKey("restrict_sensitive_fields")
        val ALLOW_DOB = booleanPreferencesKey("allow_dob_display")
        val ALLOW_VOTER_NUMBER = booleanPreferencesKey("allow_voter_number_display")
        val TOTAL_SEARCHES = intPreferencesKey("total_search_count")
        val TODAY_SEARCHES = intPreferencesKey("today_search_count")
        val LAST_SEARCH_DAY = stringPreferencesKey("last_search_day")
    }

    val settingsFlow: Flow<SecuritySettings> = context.securityDataStore.data.map { prefs ->
        val todayKey = currentDayKey()
        val storedDay = prefs[Keys.LAST_SEARCH_DAY] ?: ""
        val todayCount = if (storedDay == todayKey) (prefs[Keys.TODAY_SEARCHES] ?: 0) else 0
        SecuritySettings(
            isAppLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            restrictSensitiveFields = prefs[Keys.RESTRICT_SENSITIVE] ?: true,
            allowDobDisplay = prefs[Keys.ALLOW_DOB] ?: false,
            allowVoterNumberDisplay = prefs[Keys.ALLOW_VOTER_NUMBER] ?: true,
            totalSearchCount = prefs[Keys.TOTAL_SEARCHES] ?: 0,
            todaySearchCount = todayCount,
            hasPinConfigured = !prefs[Keys.PIN_HASH].isNullOrBlank()
        )
    }

    suspend fun setPinAndEnableLock(pin: String) {
        val salt = generateSalt()
        val hash = sha256(salt + pin)
        context.securityDataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = salt
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.APP_LOCK_ENABLED] = true
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.securityDataStore.data.first()
        val salt = prefs[Keys.PIN_SALT] ?: return false
        val expectedHash = prefs[Keys.PIN_HASH] ?: return false
        return sha256(salt + pin) == expectedHash
    }

    suspend fun disableAppLock() {
        context.securityDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = false
            prefs.remove(Keys.PIN_HASH)
            prefs.remove(Keys.PIN_SALT)
        }
    }

    suspend fun setRestrictSensitiveFields(restrict: Boolean) {
        context.securityDataStore.edit { prefs ->
            prefs[Keys.RESTRICT_SENSITIVE] = restrict
        }
    }

    suspend fun setAllowDobDisplay(allow: Boolean) {
        context.securityDataStore.edit { prefs ->
            prefs[Keys.ALLOW_DOB] = allow
        }
    }

    suspend fun setAllowVoterNumberDisplay(allow: Boolean) {
        context.securityDataStore.edit { prefs ->
            prefs[Keys.ALLOW_VOTER_NUMBER] = allow
        }
    }

    suspend fun incrementSearchStats() {
        val todayKey = currentDayKey()
        context.securityDataStore.edit { prefs ->
            val currentTotal = prefs[Keys.TOTAL_SEARCHES] ?: 0
            val storedDay = prefs[Keys.LAST_SEARCH_DAY] ?: ""
            val currentToday = if (storedDay == todayKey) (prefs[Keys.TODAY_SEARCHES] ?: 0) else 0
            prefs[Keys.TOTAL_SEARCHES] = currentTotal + 1
            prefs[Keys.TODAY_SEARCHES] = currentToday + 1
            prefs[Keys.LAST_SEARCH_DAY] = todayKey
        }
    }

    suspend fun resetAll() {
        context.securityDataStore.edit { it.clear() }
    }

    private fun currentDayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
