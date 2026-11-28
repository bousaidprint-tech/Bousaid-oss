package com.bousaid.os.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bousaid.os.core.locale.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore by preferencesDataStore(name = "bousaid_prefs")

data class BousaidSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val darkTheme: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val ramadanMode: Boolean = false,
    val calculationMethod: String = "MWL",
    val latitude: Double = 33.5731,
    val longitude: Double = -7.5898,
    val cityName: String = "Casablanca",
    val vpnProtectionEnabled: Boolean = false,
    val adultFilterEnabled: Boolean = true,
    val safeSearchEnabled: Boolean = true,
    val pinHash: String = ""
)

class BousaidPreferences(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val RAMADAN_MODE = booleanPreferencesKey("ramadan_mode")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CITY_NAME = stringPreferencesKey("city_name")
        val VPN_ENABLED = booleanPreferencesKey("vpn_enabled")
        val ADULT_FILTER = booleanPreferencesKey("adult_filter")
        val SAFE_SEARCH = booleanPreferencesKey("safe_search")
        val PIN_HASH = stringPreferencesKey("pin_hash")
    }

    val settingsFlow: Flow<BousaidSettings> = context.dataStore.data.map { prefs ->
        BousaidSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en"),
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            ramadanMode = prefs[Keys.RAMADAN_MODE] ?: false,
            calculationMethod = prefs[Keys.CALC_METHOD] ?: "MWL",
            latitude = prefs[Keys.LATITUDE] ?: 33.5731,
            longitude = prefs[Keys.LONGITUDE] ?: -7.5898,
            cityName = prefs[Keys.CITY_NAME] ?: "Casablanca",
            vpnProtectionEnabled = prefs[Keys.VPN_ENABLED] ?: false,
            adultFilterEnabled = prefs[Keys.ADULT_FILTER] ?: true,
            safeSearchEnabled = prefs[Keys.SAFE_SEARCH] ?: true,
            pinHash = prefs[Keys.PIN_HASH] ?: hashPin("1234")
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = dark }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setRamadanMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.RAMADAN_MODE] = enabled }
    }

    suspend fun setCalculationMethod(method: String) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method }
    }

    suspend fun setLocation(city: String, lat: Double, lon: Double) {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = city
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
        }
    }

    suspend fun setVpnProtectionEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VPN_ENABLED] = enabled }
    }

    suspend fun setAdultFilterEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADULT_FILTER] = enabled }
    }

    suspend fun setPin(rawPin: String) {
        context.dataStore.edit { it[Keys.PIN_HASH] = hashPin(rawPin) }
    }

    fun verifyPin(rawPin: String, storedHash: String): Boolean {
        return hashPin(rawPin) == storedHash
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
