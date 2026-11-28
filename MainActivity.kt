package com.bousaid.os

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bousaid.os.core.locale.AppLanguage
import com.bousaid.os.core.locale.LocaleManager
import com.bousaid.os.core.permissions.PermissionManager
import com.bousaid.os.design.theme.BousaidTheme
import com.bousaid.os.features.onboarding.OnboardingScreen
import com.bousaid.os.home.AppDrawerScreen
import com.bousaid.os.home.HomeLauncherScreen
import com.bousaid.os.home.LockDashboardOverlay
import com.bousaid.os.islamic.hub.IslamicHubScreen
import com.bousaid.os.islamic.prayer.PrayerDashboardScreen
import com.bousaid.os.islamic.qibla.QiblaScreen
import com.bousaid.os.islamic.quran.QuranScreen
import com.bousaid.os.protection.ProtectionScreen
import com.bousaid.os.settings.SettingsHubScreen
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val roleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { /* Role state is re-checked dynamically via PermissionManager */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as BousaidApplication

        setContent {
            val prefs by app.preferences.settingsFlow.collectAsState(initial = null)
            val currentSettings = prefs ?: return@setContent
            val scope = rememberCoroutineScope()
            val navController = rememberNavController()
            val context = LocalContext.current

            var showLockDashboard by remember { mutableStateOf(false) }

            BousaidTheme(
                darkTheme = currentSettings.darkTheme,
                language = currentSettings.language
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val startRoute = if (currentSettings.onboardingCompleted) {
                        BousaidRoute.HOME
                    } else {
                        BousaidRoute.ONBOARDING
                    }

                    // Keep Home button / back press on launcher root safe
                    BackHandler(enabled = navController.currentDestination?.route == BousaidRoute.HOME) {
                        // Home Launcher intentionally absorbs back press on root screen
                    }

                    NavHost(
                        navController = navController,
                        startDestination = startRoute
                    ) {
                        composable(BousaidRoute.ONBOARDING) {
                            OnboardingScreen(
                                settings = currentSettings,
                                onSelectLanguage = { lang ->
                                    LocaleManager.applyLanguage(context, lang)
                                    scope.launch { app.preferences.setLanguage(lang) }
                                },
                                onRequestDefaultLauncher = { requestHomeRole() },
                                onComplete = {
                                    scope.launch {
                                        app.preferences.setOnboardingCompleted(true)
                                        navController.navigate(BousaidRoute.HOME) {
                                            popUpTo(BousaidRoute.ONBOARDING) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(BousaidRoute.HOME) {
                            HomeLauncherScreen(
                                settings = currentSettings,
                                onOpenDrawer = { navController.navigate(BousaidRoute.DRAWER) },
                                onOpenPrayer = { navController.navigate(BousaidRoute.PRAYER) },
                                onOpenQuran = { navController.navigate(BousaidRoute.QURAN) },
                                onOpenQibla = { navController.navigate(BousaidRoute.QIBLA) },
                                onOpenIslamicHub = { navController.navigate(BousaidRoute.ISLAMIC_HUB) },
                                onOpenProtection = { navController.navigate(BousaidRoute.PROTECTION) },
                                onOpenSettings = { navController.navigate(BousaidRoute.SETTINGS) },
                                onOpenLockDashboard = { showLockDashboard = true },
                                onToggleTheme = {
                                    scope.launch { app.preferences.setDarkTheme(!currentSettings.darkTheme) }
                                },
                                onToggleRamadanMode = {
                                    scope.launch { app.preferences.setRamadanMode(!currentSettings.ramadanMode) }
                                }
                            )
                        }

                        composable(BousaidRoute.DRAWER) {
                            AppDrawerScreen(
                                database = app.database,
                                onBack = { navController.popBackStack() },
                                onOpenProtection = { navController.navigate(BousaidRoute.PROTECTION) }
                            )
                        }

                        composable(BousaidRoute.PRAYER) {
                            PrayerDashboardScreen(
                                settings = currentSettings,
                                onBack = { navController.popBackStack() },
                                onMethodChanged = { method ->
                                    scope.launch { app.preferences.setCalculationMethod(method) }
                                }
                            )
                        }

                        composable(BousaidRoute.QIBLA) {
                            QiblaScreen(
                                settings = currentSettings,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(BousaidRoute.QURAN) {
                            QuranScreen(
                                language = currentSettings.language,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(BousaidRoute.ISLAMIC_HUB) {
                            IslamicHubScreen(
                                settings = currentSettings,
                                database = app.database,
                                onBack = { navController.popBackStack() },
                                onOpenQuran = { navController.navigate(BousaidRoute.QURAN) },
                                onOpenQibla = { navController.navigate(BousaidRoute.QIBLA) },
                                onOpenPrayer = { navController.navigate(BousaidRoute.PRAYER) }
                            )
                        }

                        composable(BousaidRoute.PROTECTION) {
                            ProtectionScreen(
                                settings = currentSettings,
                                database = app.database,
                                preferences = app.preferences,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(BousaidRoute.SETTINGS) {
                            SettingsHubScreen(
                                settings = currentSettings,
                                isDefaultLauncher = PermissionManager.isDefaultLauncher(context),
                                onBack = { navController.popBackStack() },
                                onSelectLanguage = { lang: AppLanguage ->
                                    LocaleManager.applyLanguage(context, lang)
                                    scope.launch { app.preferences.setLanguage(lang) }
                                },
                                onToggleDarkTheme = { dark ->
                                    scope.launch { app.preferences.setDarkTheme(dark) }
                                },
                                onRequestDefaultLauncher = { requestHomeRole() },
                                onOpenSystemHomeSettings = {
                                    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                                },
                                onRerunOnboarding = {
                                    navController.navigate(BousaidRoute.ONBOARDING)
                                }
                            )
                        }
                    }

                    if (showLockDashboard) {
                        LockDashboardOverlay(
                            settings = currentSettings,
                            onDismiss = { showLockDashboard = false }
                        )
                    }
                }
            }
        }
    }

    private fun requestHomeRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
    }
}

object BousaidRoute {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val DRAWER = "drawer"
    const val PRAYER = "prayer"
    const val QIBLA = "qibla"
    const val QURAN = "quran"
    const val ISLAMIC_HUB = "islamic_hub"
    const val PROTECTION = "protection"
    const val SETTINGS = "settings"
}
