package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.pariPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pari_boutique_secure_prefs"
)

class OwnerSecurityRepository(private val context: Context) {

    private object Keys {
        val OWNER_CODE_HASH = stringPreferencesKey("owner_code_hash")
        val OWNER_CODE_SALT = stringPreferencesKey("owner_code_salt")
        val CUSTOM_LOGO_PATH = stringPreferencesKey("custom_logo_path")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
    }

    val isOwnerCodeConfiguredFlow: Flow<Boolean> = context.pariPrefsDataStore.data.map { prefs ->
        !prefs[Keys.OWNER_CODE_HASH].isNullOrBlank() && !prefs[Keys.OWNER_CODE_SALT].isNullOrBlank()
    }

    val customLogoPathFlow: Flow<String?> = context.pariPrefsDataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_LOGO_PATH]?.takeIf { File(it).exists() }
    }

    val isDarkThemeFlow: Flow<Boolean> = context.pariPrefsDataStore.data.map { prefs ->
        prefs[Keys.IS_DARK_THEME] ?: false
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.pariPrefsDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = enabled
        }
    }

    suspend fun setupInitialOwnerCode(code: String): Boolean {
        val trimmed = code.trim()
        if (trimmed.length < 4) return false
        val alreadySet = isOwnerCodeConfiguredFlow.first()
        if (alreadySet) return false
        saveNewHash(trimmed)
        return true
    }

    suspend fun verifyOwnerCode(code: String): Boolean = withContext(Dispatchers.Default) {
        val prefs = context.pariPrefsDataStore.data.first()
        val storedHash = prefs[Keys.OWNER_CODE_HASH] ?: return@withContext false
        val storedSaltB64 = prefs[Keys.OWNER_CODE_SALT] ?: return@withContext false
        val salt = runCatching { Base64.decode(storedSaltB64, Base64.NO_WRAP) }.getOrNull()
            ?: return@withContext false
        val candidateHash = hashCode(code.trim(), salt)
        constantTimeEquals(storedHash, candidateHash)
    }

    suspend fun changeOwnerCode(currentCode: String, newCode: String): Result<Unit> {
        val trimmedNew = newCode.trim()
        if (trimmedNew.length < 4) {
            return Result.failure(IllegalArgumentException("New secret code must be at least 4 characters."))
        }
        if (!verifyOwnerCode(currentCode)) {
            return Result.failure(IllegalArgumentException("Current secret code is incorrect."))
        }
        saveNewHash(trimmedNew)
        return Result.success(Unit)
    }

    private suspend fun saveNewHash(plainCode: String) = withContext(Dispatchers.Default) {
        val salt = ByteArray(16).apply { SecureRandom().nextBytes(this) }
        val hash = hashCode(plainCode, salt)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        context.pariPrefsDataStore.edit { prefs ->
            prefs[Keys.OWNER_CODE_HASH] = hash
            prefs[Keys.OWNER_CODE_SALT] = saltB64
        }
    }

    private fun hashCode(code: String, salt: ByteArray): String {
        val spec = PBEKeySpec(code.toCharArray(), salt, 12000, 256)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val encoded = factory.generateSecret(spec).encoded
            Base64.encodeToString(encoded, Base64.NO_WRAP)
        } finally {
            spec.clearPassword()
        }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }

    suspend fun copyImageToInternalStorage(uri: Uri, prefix: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val destFile = File(context.filesDir, "${prefix}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
            }.getOrNull()
        }

    suspend fun saveCustomLogoPath(path: String?) {
        context.pariPrefsDataStore.edit { prefs ->
            if (path != null) prefs[Keys.CUSTOM_LOGO_PATH] = path else prefs.remove(Keys.CUSTOM_LOGO_PATH)
        }
    }
}
