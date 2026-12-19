package com.dalgeer.lifeplanner

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dalgeer.lifeplanner.data.preferences.AppPreferences
import com.dalgeer.lifeplanner.navigation.AppNavigation
import com.dalgeer.lifeplanner.ui.theme.LifePlannerTheme
import com.dalgeer.lifeplanner.util.InAppUpdateManager

class MainActivity : ComponentActivity() {

    private lateinit var inAppUpdateManager: InAppUpdateManager

    // Bumped on every resume so the permission dialog re-checks after the user returns from Settings.
    private var resumeTick by mutableIntStateOf(0)

    private val immediateUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (::inAppUpdateManager.isInitialized) {
            inAppUpdateManager.handleUpdateResult(this, result.resultCode)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        inAppUpdateManager = InAppUpdateManager(this)
        inAppUpdateManager.checkForUpdates(
            activity = this,
            isUserInitiated = false,
            updateLauncher = immediateUpdateLauncher
        )

        setContent {
            val context = LocalContext.current
            LaunchedEffect(Unit) {
                AppPreferences.getThemeMode(context)
            }
            val themeMode by AppPreferences.themeModeState.collectAsStateWithLifecycle()
            LifePlannerTheme(themeMode = themeMode) {
                AppNavigation(resumeTick = resumeTick)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick++
        if (::inAppUpdateManager.isInitialized) {
            inAppUpdateManager.checkResumeUpdate(
                activity = this,
                updateLauncher = immediateUpdateLauncher
            )
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == InAppUpdateManager.UPDATE_REQUEST_CODE && ::inAppUpdateManager.isInitialized) {
            inAppUpdateManager.handleUpdateResult(this, resultCode)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::inAppUpdateManager.isInitialized) {
            inAppUpdateManager.unregisterListener()
        }
    }
}
