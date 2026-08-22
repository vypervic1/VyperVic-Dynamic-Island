package com.example

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.IslandSettingsRepository
import com.example.model.IslandSettings
import com.example.ui.OnboardingScreen
import com.example.ui.SettingsScreen
import com.example.ui.theme.VyperVicIslandTheme
import com.example.util.PermissionUtils
import kotlinx.coroutines.launch

/** Main activity entry point coordinating navigation and persistent settings state. */
class MainActivity : ComponentActivity() {

    private lateinit var repository: IslandSettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = IslandSettingsRepository(applicationContext)

        val allGranted = PermissionUtils.isOverlayPermissionGranted(this) &&
                PermissionUtils.isAccessibilityEnabled(this) &&
                PermissionUtils.isNotificationListenerEnabled(this)

        setContent {
            VyperVicIslandTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    color = Color(0xFF0A0A0A)
                ) {
                    val settings by repository.settingsFlow.collectAsState(initial = IslandSettings())
                    val scope = rememberCoroutineScope()
                    val navController = rememberNavController()

                    val startDestination = if (allGranted) "settings" else "onboarding"

                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        composable("onboarding") {
                            OnboardingScreen(
                                onContinueToSettings = {
                                    navController.navigate("settings") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                settings = settings,
                                onSettingsChanged = { updated ->
                                    scope.launch {
                                        repository.updateSettings(updated)
                                    }
                                },
                                onOpenPermissions = {
                                    navController.navigate("onboarding")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
