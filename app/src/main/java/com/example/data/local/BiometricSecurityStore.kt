package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom

enum class BiometricGateTarget(val label: String, val subtitle: String) {
    BROWSER("ORETM Browser", "Подтвердите личность для входа в браузер"),
    INCOGNITO("Вкладка Инкогнито", "Подтвердите личность для доступа к приватному режиму"),
    VPN("ORETM VPN", "Подтвердите личность для управления защищённым туннелем"),
    PASSWORDS("Сохранённые пароли", "Подтвердите личность для просмотра паролей и автозаполнения")
}

data class SecuritySuiteState(
    val biometricEnabled: Boolean = false,
    val lockBrowser: Boolean = true,
    val lockIncognito: Boolean = true,
    val lockVpn: Boolean = true,
    val lockPasswords: Boolean = true,
    val hasPin: Boolean = false,
    val hardenedModeEnabled: Boolean = false,
    val hardenedUpgradeHttps: Boolean = true,
    val hardenedWarnHttpPassword: Boolean = true,
    val hardenedBlockThirdPartyTrackers: Boolean = true,
    val hardenedPhishingProtection: Boolean = true
)

/**
 * Persists native biometric lock scopes, salted SHA-256 4-digit fallback PIN,
 * and Hardened Mode security settings in SharedPreferences with instant synchronous reads.
 */
class BiometricSecurityStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<SecuritySuiteState> = _state.asStateFlow()

    fun current(): SecuritySuiteState = _state.value

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIO_ENABLED, enabled).apply()
        _state.value = _state.value.copy(biometricEnabled = enabled)
    }

    fun setLockBrowser(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_BROWSER, enabled).apply()
        _state.value = _state.value.copy(lockBrowser = enabled)
    }

    fun setLockIncognito(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_INCOGNITO, enabled).apply()
        _state.value = _state.value.copy(lockIncognito = enabled)
    }

    fun setLockVpn(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_VPN, enabled).apply()
        _state.value = _state.value.copy(lockVpn = enabled)
    }

    fun setLockPasswords(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_PASSWORDS, enabled).apply()
        _state.value = _state.value.copy(lockPasswords = enabled)
    }

    fun isGateRequired(target: BiometricGateTarget): Boolean {
        val s = _state.value
        if (!s.biometricEnabled) return false
        return when (target) {
            BiometricGateTarget.BROWSER -> s.lockBrowser
            BiometricGateTarget.INCOGNITO -> s.lockIncognito
            BiometricGateTarget.VPN -> s.lockVpn
            BiometricGateTarget.PASSWORDS -> s.lockPasswords
        }
    }

    fun setPin(pin: String): Boolean {
        val clean = pin.filter(Char::isDigit)
        if (clean.length != 4) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()
        val hash = sha256("$salt:$clean")
        prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
            .apply()
        _state.value = _state.value.copy(hasPin = true)
        return true
    }

    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val expected = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val clean = pin.filter(Char::isDigit)
        if (clean.length != 4) return false
        return sha256("$salt:$clean").equals(expected, ignoreCase = true)
    }

    fun clearPin() {
        prefs.edit()
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_HASH)
            .apply()
        _state.value = _state.value.copy(hasPin = false)
    }

    fun setHardenedMode(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_HARDENED_ENABLED, enabled)
            .apply {
                if (enabled) {
                    putBoolean(KEY_HARDENED_HTTPS, true)
                    putBoolean(KEY_HARDENED_HTTP_PW_WARN, true)
                    putBoolean(KEY_HARDENED_TRACKERS, true)
                    putBoolean(KEY_HARDENED_PHISHING, true)
                }
            }
            .apply()
        _state.value = _state.value.copy(
            hardenedModeEnabled = enabled,
            hardenedUpgradeHttps = if (enabled) true else _state.value.hardenedUpgradeHttps,
            hardenedWarnHttpPassword = if (enabled) true else _state.value.hardenedWarnHttpPassword,
            hardenedBlockThirdPartyTrackers = if (enabled) true else _state.value.hardenedBlockThirdPartyTrackers,
            hardenedPhishingProtection = if (enabled) true else _state.value.hardenedPhishingProtection
        )
    }

    fun setHardenedUpgradeHttps(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HARDENED_HTTPS, enabled).apply()
        _state.value = _state.value.copy(hardenedUpgradeHttps = enabled)
    }

    fun setHardenedWarnHttpPassword(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HARDENED_HTTP_PW_WARN, enabled).apply()
        _state.value = _state.value.copy(hardenedWarnHttpPassword = enabled)
    }

    fun setHardenedBlockThirdPartyTrackers(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HARDENED_TRACKERS, enabled).apply()
        _state.value = _state.value.copy(hardenedBlockThirdPartyTrackers = enabled)
    }

    fun setHardenedPhishingProtection(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HARDENED_PHISHING, enabled).apply()
        _state.value = _state.value.copy(hardenedPhishingProtection = enabled)
    }

    fun upgradeUrlIfNeeded(input: String): Pair<String, Boolean> {
        val trimmed = input.trim()
        val s = _state.value
        val shouldUpgrade = s.hardenedModeEnabled && s.hardenedUpgradeHttps
        if (shouldUpgrade && trimmed.startsWith("http://", ignoreCase = true)) {
            return "https://" + trimmed.substring(7) to true
        }
        return trimmed to false
    }

    private fun loadState(): SecuritySuiteState {
        return SecuritySuiteState(
            biometricEnabled = prefs.getBoolean(KEY_BIO_ENABLED, false),
            lockBrowser = prefs.getBoolean(KEY_LOCK_BROWSER, true),
            lockIncognito = prefs.getBoolean(KEY_LOCK_INCOGNITO, true),
            lockVpn = prefs.getBoolean(KEY_LOCK_VPN, true),
            lockPasswords = prefs.getBoolean(KEY_LOCK_PASSWORDS, true),
            hasPin = !prefs.getString(KEY_PIN_HASH, null).isNullOrEmpty(),
            hardenedModeEnabled = prefs.getBoolean(KEY_HARDENED_ENABLED, false),
            hardenedUpgradeHttps = prefs.getBoolean(KEY_HARDENED_HTTPS, true),
            hardenedWarnHttpPassword = prefs.getBoolean(KEY_HARDENED_HTTP_PW_WARN, true),
            hardenedBlockThirdPartyTrackers = prefs.getBoolean(KEY_HARDENED_TRACKERS, true),
            hardenedPhishingProtection = prefs.getBoolean(KEY_HARDENED_PHISHING, true)
        )
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.toHex()
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    companion object {
        private const val PREFS_NAME = "oretm_biometric_security_prefs"
        private const val KEY_BIO_ENABLED = "bio_enabled"
        private const val KEY_LOCK_BROWSER = "lock_browser"
        private const val KEY_LOCK_INCOGNITO = "lock_incognito"
        private const val KEY_LOCK_VPN = "lock_vpn"
        private const val KEY_LOCK_PASSWORDS = "lock_passwords"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_HARDENED_ENABLED = "hardened_enabled"
        private const val KEY_HARDENED_HTTPS = "hardened_https"
        private const val KEY_HARDENED_HTTP_PW_WARN = "hardened_http_pw_warn"
        private const val KEY_HARDENED_TRACKERS = "hardened_trackers"
        private const val KEY_HARDENED_PHISHING = "hardened_phishing"
    }
}
