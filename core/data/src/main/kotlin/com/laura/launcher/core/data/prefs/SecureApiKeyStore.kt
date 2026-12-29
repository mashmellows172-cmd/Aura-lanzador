package com.laura.launcher.core.data.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureApiKeyStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val prefs: SharedPreferences? by lazy {
        createEncryptedPrefsWithRecovery()
    }

    private val _hasKey = MutableStateFlow(false)
    val hasKey: StateFlow<Boolean> = _hasKey.asStateFlow()

    init {
        _hasKey.value = !getGeminiApiKey().isNullOrBlank()
    }

    private fun createEncryptedPrefs(): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    private fun createEncryptedPrefsWithRecovery(): SharedPreferences? {
        return runCatching { createEncryptedPrefs() }.getOrElse {
            runCatching {
                context.deleteSharedPreferences(PREFS_NAME)
            }.onFailure {
                runCatching {
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .clear()
                        .commit()
                }
            }
            runCatching { createEncryptedPrefs() }.getOrNull()
        }
    }

    fun getGeminiApiKey(): String? = runCatching {
        prefs?.getString(KEY_GEMINI, null)
    }.getOrNull()

    fun setGeminiApiKey(key: String) {
        val clean = key.trim()
        val saved = runCatching {
            val target = prefs ?: return@runCatching false
            target.edit().putString(KEY_GEMINI, clean).apply()
            true
        }.getOrDefault(false)
        _hasKey.value = saved && clean.isNotBlank()
    }

    fun clearGeminiApiKey() {
        runCatching {
            prefs?.edit()?.remove(KEY_GEMINI)?.apply()
        }
        _hasKey.value = false
    }

    private companion object {
        const val PREFS_NAME = "nothing_niagara_secrets"
        const val KEY_GEMINI = "gemini_api_key"
    }
}
