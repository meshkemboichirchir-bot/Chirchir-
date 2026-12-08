package com.example.data.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private val Context.adminDataStore: DataStore<Preferences> by preferencesDataStore(name = "studio_admin_prefs")

class AdminAuthManager(private val context: Context) {

    private val keyPasscodeHash = stringPreferencesKey("admin_passcode_hash")
    private val keyPasscodeSalt = stringPreferencesKey("admin_passcode_salt")
    private val keyRecoveryHint = stringPreferencesKey("admin_recovery_hint")

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    val hasPasscodeConfigured: Flow<Boolean> = context.adminDataStore.data.map { prefs ->
        !prefs[keyPasscodeHash].isNullOrBlank() && !prefs[keyPasscodeSalt].isNullOrBlank()
    }

    val recoveryHint: Flow<String> = context.adminDataStore.data.map { prefs ->
        prefs[keyRecoveryHint] ?: ""
    }

    suspend fun setupPasscode(passcode: String, hint: String = ""): Result<Unit> {
        val trimmed = passcode.trim()
        if (trimmed.length < 4) {
            return Result.failure(IllegalArgumentException("Passcode must be at least 4 characters."))
        }
        val salt = generateSalt()
        val hash = hashPasscode(trimmed, salt)
        context.adminDataStore.edit { prefs ->
            prefs[keyPasscodeSalt] = salt
            prefs[keyPasscodeHash] = hash
            if (hint.isNotBlank()) {
                prefs[keyRecoveryHint] = hint.trim()
            }
        }
        _isAuthenticated.value = true
        return Result.success(Unit)
    }

    suspend fun verifyPasscode(passcode: String): Boolean {
        val prefs = context.adminDataStore.data.first()
        val salt = prefs[keyPasscodeSalt] ?: return false
        val expectedHash = prefs[keyPasscodeHash] ?: return false
        val candidateHash = hashPasscode(passcode.trim(), salt)
        val matches = MessageDigest.isEqual(
            expectedHash.toByteArray(Charsets.UTF_8),
            candidateHash.toByteArray(Charsets.UTF_8)
        )
        if (matches) {
            _isAuthenticated.value = true
        }
        return matches
    }

    suspend fun changePasscode(currentPasscode: String, newPasscode: String, newHint: String): Result<Unit> {
        if (!verifyPasscode(currentPasscode)) {
            return Result.failure(IllegalArgumentException("Current passcode is incorrect."))
        }
        return setupPasscode(newPasscode, newHint)
    }

    fun lockAdmin() {
        _isAuthenticated.value = false
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    private fun hashPasscode(passcode: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$passcode".toByteArray(Charsets.UTF_8)
        return digest.digest(input).joinToString("") { "%02x".format(it) }
    }
}
