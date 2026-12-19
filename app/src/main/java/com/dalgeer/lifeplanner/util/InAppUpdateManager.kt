package com.dalgeer.lifeplanner.util

import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

/**
 * Strict IMMEDIATE In-App Update manager.
 * Forces the user to update when a newer version is available on Google Play;
 * if the user cancels or declines the update, the app closes immediately.
 */
class InAppUpdateManager(private val context: Context) {

    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(context)

    companion object {
        const val UPDATE_REQUEST_CODE = 5001
    }

    fun checkForUpdates(
        activity: Activity,
        isUserInitiated: Boolean = false,
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>? = null
    ) {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo: AppUpdateInfo ->
            val isUpdateAvailable =
                appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            val isInProgress =
                appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS

            if (isUpdateAvailable || isInProgress) {
                startImmediateUpdate(activity, appUpdateInfo, updateLauncher, isUserInitiated)
            } else if (isUserInitiated) {
                Toast.makeText(context, "LifeSync is up to date! 🎉", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            if (isUserInitiated) {
                Toast.makeText(context, "LifeSync is up to date! 🎉", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun checkResumeUpdate(
        activity: Activity,
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>? = null
    ) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            val shouldForceUpdate =
                appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS ||
                    (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE))

            if (shouldForceUpdate) {
                startImmediateUpdate(activity, appUpdateInfo, updateLauncher, isUserInitiated = false)
            }
        }
    }

    /**
     * Strictly enforces the update: if the user cancels or fails to complete the IMMEDIATE flow,
     * close the app immediately so they cannot bypass the update.
     */
    fun handleUpdateResult(activity: Activity, resultCode: Int) {
        if (resultCode != Activity.RESULT_OK) {
            Toast.makeText(
                activity,
                "Update is required to continue using LifeSync.",
                Toast.LENGTH_SHORT
            ).show()
            activity.finishAffinity()
        }
    }

    private fun startImmediateUpdate(
        activity: Activity,
        appUpdateInfo: AppUpdateInfo,
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>?,
        isUserInitiated: Boolean
    ) {
        val options = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
        try {
            if (updateLauncher != null) {
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    updateLauncher,
                    options
                )
            } else {
                @Suppress("DEPRECATION")
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    activity,
                    options,
                    UPDATE_REQUEST_CODE
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (isUserInitiated) {
                Toast.makeText(context, "Could not start update: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun unregisterListener() {
        // No flexible listener needed for strict IMMEDIATE updates.
    }
}
