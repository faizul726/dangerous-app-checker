package dev.faizul726.dangerousappchecker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller

// Thanks Duck.ai
// UNUSED
class UninstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE
        )

        if (status == PackageInstaller.STATUS_SUCCESS) {
            val packageName = intent.getStringExtra("packageName")
            // Notify your UI/ViewModel to reload the app list.
        } else if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            // User confirmation is required; handle the confirmation intent if applicable.
        }
    }
}
