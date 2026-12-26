package dev.faizul726.dangerousappchecker

import android.graphics.Bitmap

data class UserApp(
    val friendlyName: String,
    val packageName: String,
    val iconBitmap: Bitmap? = null,
    val dangerLevel: DangerLevel,
    val labels: MutableList<Label> = mutableListOf(),
    val initiatingPackageName: String? = null,
    val installingPackageName: String? = null,
    val originatingPackageName: String? = null,
    val firstInstallTimestamp: Long = -1,
    val lastInstallTimestamp: Long = -1
)

enum class DangerLevel {
    UNKNOWN, DANGEROUS, WARNING, SAFE
}

enum class Label(
    val friendlyName: String,
    val description: String
) {
    TRUSTED_SOURCE(
        "Trusted source",
        "App came from a trusted source such as Google Play"
    ),
    UNTRUSTED_SOURCE(
        "Untrusted source",
        "App came from an untrusted source"
    ),
    SPOOFED_INSTALL_SOURCE(
        "Spoofed install source",
        "App install source is spoofed. This can happen when an app is installed through a high-privilege method such as ADB or root."
    ),
    DEVICE_ADMIN(
        "Device admin",
        "App has device admin access. This access can be misused to control device settings or remotely erase the device."
    ),
    ACCESSIBILITY(
        "Accessibility enabled",
        "App has an enabled accessibility service. This access can expose screen content or interact with the interface."
    ),
    SENSITIVE_PERMISSIONS(
        "Sensitive permissions",
        "App declares one or more sensitive permissions. These may be needed for legitimate features, but review whether they fit the app’s purpose."
    ),
    NO_APP_ICON(
        "No app icon",
        "App has no launcher icon. Some legitimate apps also lack one, but this can make an app less visible to users."
    )
}

