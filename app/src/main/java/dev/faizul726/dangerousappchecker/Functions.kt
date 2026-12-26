package dev.faizul726.dangerousappchecker

import android.accessibilityservice.AccessibilityServiceInfo
import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.InstallSourceInfo
import android.content.pm.PackageManager
import android.os.Build
import android.view.accessibility.AccessibilityManager
import androidx.annotation.RequiresApi
import androidx.core.graphics.drawable.toBitmapOrNull
import androidx.core.net.toUri
import kotlin.collections.map
import kotlin.collections.orEmpty

private const val TAG = "Fzul: Functions"

// TODO: filter apps without launcher icons

private val sensitivePermissions = setOf(
    "android.permission.MANAGE_EXTERNAL_STORAGE",
    "android.permission.SYSTEM_ALERT_WINDOW",
    "android.permission.REQUEST_INSTALL_PACKAGES",
    "android.permission.READ_SMS",
    "android.permission.RECEIVE_SMS",
    "android.permission.SEND_SMS",
    "android.permission.ENFORCE_UPDATE_OWNERSHIP",
    "android.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION"
    //"android.permission.READ_PHONE_STATE" // unnecessary i think
)

private object TrustedSources {
    private const val GOOGLE_PLAY_ID = "com.android.vending"
    private const val AURORA_STORE_ID = "com.aurora.store"
    private const val F_DROID_ID = "org.fdroid"
    private const val F_DROID_BASIC_ID = "org.fdroid.basic"

    private val sources = listOf(
        GOOGLE_PLAY_ID,
        //AURORA_STORE_ID,
        //F_DROID_ID,
        //F_DROID_BASIC_ID
    )

    fun installedFromAny(installerPackageName: String?): Boolean {
        if (installerPackageName == null) return false
        return installerPackageName in sources
    }
}

@get:RequiresApi(Build.VERSION_CODES.R)
private val InstallSourceInfo.installerNamesIdentical: Boolean get() =
    initiatingPackageName == installingPackageName// && installingPackageName == originatingPackageName

private fun isInstalledFromTrustedSource(
    packageName: String,
    context: Context
): Boolean {
    val pm = context.packageManager

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        pm.getInstallSourceInfo(packageName).run {
            installerNamesIdentical &&
                    TrustedSources.installedFromAny(installingPackageName)
        }
    } else {
        TrustedSources.installedFromAny(pm.getInstallerPackageName(packageName))
    }
}

@SuppressLint("NewApi")
suspend fun getAllApps(context: Context, performAction: (userApp: UserApp) -> Unit): Boolean {
    val acm = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        ?: return false
    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        ?: return false

    val pm = context.packageManager
    val allApps: Set<String>

    val enabledAccessibilityApps = acm
        .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .orEmpty()
        .map { it.resolveInfo.serviceInfo.packageName }
        .toSet()

    val sensitivePermissionApps = pm
        .getInstalledPackages(PackageManager.GET_META_DATA or PackageManager.GET_PERMISSIONS)
        .filter {
            val flags = it.applicationInfo?.flags ?: 0
            it.requestedPermissions?.any(sensitivePermissions::contains) == true && // thanks Duck.ai
                    (flags and ApplicationInfo.FLAG_SYSTEM) == 0 // exclude SYSTEM apps
        }
        .map { it.packageName }

    val deviceAdminApps = dpm
        .activeAdmins
        .orEmpty()
        .map { it.packageName }
        .toSet()

    val noIconApps = pm.getInstalledPackages(0)
        .filter { app ->
            val appsWithIcon = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
                .map { it.activityInfo.packageName }
                .toSet()

            val flags = app.applicationInfo?.flags ?: 0
            val isSystemApp =
                (flags and ApplicationInfo.FLAG_SYSTEM) != 0

            !isSystemApp && app.packageName !in appsWithIcon
        }
        .map { it.packageName }


    allApps = (enabledAccessibilityApps + sensitivePermissionApps + deviceAdminApps + noIconApps)
        .sortedBy { pm.getApplicationLabel(pm.getApplicationInfo(it, 0)).toString() }
        .toSet()

    for (packageName in allApps) {
        val packageName = packageName
        val friendlyName = pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
        val iconBitmap = pm.getApplicationIcon(packageName).toBitmapOrNull()

        val si = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) pm.getInstallSourceInfo(packageName) else null
        val initiatingPackageName = si?.initiatingPackageName
        val installingPackageName = si?.installingPackageName ?: pm.getInstallerPackageName(packageName)
        //val originatingPackageName = si?.originatingPackageName

        val dangerLevel = evaluateDangerLevel(packageName, context)

        val firstInstallTimestamp = pm.getPackageInfo(packageName, 0).firstInstallTime
        val lastInstallTimestamp = pm.getPackageInfo(packageName, 0).lastUpdateTime

        val userApp = UserApp(
            packageName = packageName,
            friendlyName = friendlyName,
            iconBitmap = iconBitmap,
            dangerLevel = dangerLevel,
            initiatingPackageName = initiatingPackageName,
            installingPackageName = installingPackageName,
            firstInstallTimestamp = firstInstallTimestamp,
            lastInstallTimestamp = lastInstallTimestamp
        ).apply {
            val installerLabel = if (si?.installerNamesIdentical != null) {
                if (si.installerNamesIdentical) {
                    if (TrustedSources.installedFromAny(installingPackageName))
                        Label.TRUSTED_SOURCE
                    else
                        Label.UNTRUSTED_SOURCE
                } else {
                    Label.SPOOFED_INSTALL_SOURCE
                }
            } else {
                if (TrustedSources.installedFromAny(installingPackageName))
                    Label.TRUSTED_SOURCE
                else
                    Label.UNTRUSTED_SOURCE
            }

            labels.add(installerLabel)

            listOf(
                enabledAccessibilityApps to Label.ACCESSIBILITY,
                deviceAdminApps to Label.DEVICE_ADMIN,
                noIconApps to Label.NO_APP_ICON,
                sensitivePermissionApps to Label.SENSITIVE_PERMISSIONS
            ).forEach { (apps, category) ->
                if (packageName in apps) labels.add(category)
            }
        }

        performAction(userApp)
    }

    return true
}

private fun evaluateDangerLevel(packageName: String, context: Context): DangerLevel {
    //val pm = context.packageManager
    val isInstalledFromTrustedSource by lazy { isInstalledFromTrustedSource(packageName, context) }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val pm = context.packageManager
        val si = pm.getInstallSourceInfo(packageName)

        if (!si.installerNamesIdentical) return DangerLevel.DANGEROUS
        return if (isInstalledFromTrustedSource) DangerLevel.SAFE else if (hasAccessibilityPerm(packageName, context) || hasDeviceAdmin(packageName, context)) {
            DangerLevel.DANGEROUS
        } else {
            DangerLevel.WARNING
        }
    } else {
        return if (isInstalledFromTrustedSource) DangerLevel.SAFE else DangerLevel.WARNING
    }
}

private fun hasAccessibilityPerm(packageName: String, context: Context): Boolean {
    val acm = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        ?: return false

    val enabledAccessibilityApps = acm
        .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .orEmpty()
        .map { it.resolveInfo.serviceInfo.packageName }
        .toSet()

    return packageName in enabledAccessibilityApps
}

private fun hasDeviceAdmin(packageName: String, context: Context): Boolean {
    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        ?: return false

    val deviceAdminApps = dpm
        .activeAdmins
        .orEmpty()
        .map { it.packageName }
        .toSet()

    return packageName in deviceAdminApps
}

/*@RequiresApi(Build.VERSION_CODES.R)
private val InstallSourceInfo.installerNamesIdentical(packageName: String): Boolean {
    return initiatingPackageName == installingPackageName &&
            installingPackageName == packageName//originatingPackageName &&
            //originatingPackageName == packageName
}*/

fun requestUninstall(packageName: String, context: Context) {
    val uri = "package:$packageName".toUri()

    val uninstallIntent = Intent(Intent.ACTION_UNINSTALL_PACKAGE, uri)

    context.startActivity(uninstallIntent)
}