package dev.faizul726.dangerousappchecker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

private fun formatDate(timestamp: Long): String =
    if (timestamp > 0) SimpleDateFormat("MMM dd, yyyy | hh:mm a", Locale.US).format(timestamp) else "Unknown"

@Composable
fun AppComposable(context: Context, modifier: Modifier = Modifier) {
    val showWarningDialog = remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(true) }
    val detectedApps = remember { mutableStateListOf<UserApp>() }

    LaunchedEffect(Unit) {
        isLoading = true
        withContext(Dispatchers.IO) {
            getAllApps(context) { detectedApps.add(it) }.also { isSuccessful ->
                if (!isSuccessful)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to load apps", Toast.LENGTH_SHORT).show()
                    }
            }
        }
        isLoading = false
    }

    var pendingUninstallPackage by remember { mutableStateOf<String?>(null) }

    // Thanks Duck.ai
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val removedPackage = intent.data?.schemeSpecificPart
                if (intent.action == Intent.ACTION_PACKAGE_REMOVED &&
                    removedPackage == pendingUninstallPackage
                ) {
                    Toast.makeText(context, "Uninstalled ${detectedApps.first { it.packageName == removedPackage }.friendlyName}",
                        Toast.LENGTH_SHORT).show()
                    detectedApps.removeAll { it.packageName == removedPackage }
                    pendingUninstallPackage = null
                }
            }
        }

        val filter = IntentFilter(Intent.ACTION_PACKAGE_REMOVED).apply {
            addDataScheme("package")
        }

        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    if (showWarningDialog.value)
        WarningDialog(showWarningDialog)

    LazyColumn(
        modifier
            .fillMaxSize()
            .padding(4.dp)
    ) {
        if (isLoading) {
            item {
                Box(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.width(4.dp))
                        Text("Checking apps... (${detectedApps.size})")
                    }
                }
            }
        } else {
            item {
                Text("Tools", style = MaterialTheme.typography.labelLarge)
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                }) { Text("Open accessibility settings") }
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                    context.startActivity(intent)
                }) { Text("Open display over other apps settings") }
                TextButton(onClick = {
                    val intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
                    context.startActivity(intent)
                }) {
                    Column {
                        Text("Open device admin settings")
                        Text("(Find device admin around there)", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            item {
                Text("Privileged apps", style = MaterialTheme.typography.labelLarge)
                if (detectedApps.isEmpty()) {
                    Text("No apps found with sensitive permission")
                } else {
                    for (app in detectedApps) {
                        AppCard(app, onUninstallReq = { pendingUninstallPackage = app.packageName ; requestUninstall(app.packageName, context) })
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Done checking? You can")
                    TextButton(onClick = { requestUninstall(context.packageName, context) }) {
                        Text("uninstall me!")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AppCard(app: UserApp, onUninstallReq: () -> Unit) {
    val context = LocalContext.current
    var showAppInfo by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .background(
                color = when (app.dangerLevel) {
                    DangerLevel.DANGEROUS -> Color.Red.copy(alpha = 0.35f)
                    DangerLevel.WARNING -> Color.Yellow.copy(alpha = 0.35f)
                    DangerLevel.SAFE -> Color.Green.copy(alpha = 0.35f)
                    DangerLevel.UNKNOWN -> MaterialTheme.colorScheme.surfaceContainer
                },
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 6.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                app.iconBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Column {
                    Text(app.friendlyName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Last install: ${formatDate(app.lastInstallTimestamp)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            FlowRow(
                maxItemsInEachRow = 2,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                app.labels.forEach { Label(it) }
            }
        }
        IconButton(
            onClick = onUninstallReq
        ) {
            Icon(Icons.Outlined.Delete, null)
        }
        IconButton(
            onClick = { showAppInfo = true }
        ) {
            Icon(Icons.Outlined.Info, null)
        }
    }

    if (showAppInfo) {
        AlertDialog(
            text = {
                Column {
                    with(app) {
                        Text(
                            """
                            First installed on: ${formatDate(app.firstInstallTimestamp)}
                            Last updated on: ${formatDate(app.lastInstallTimestamp)}
                            
                            installingPackageName: $installingPackageName
                            initiatingPackageName: $initiatingPackageName
                        """.trimIndent()
                        )

                        TextButton(onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            intent.data = "package:$packageName".toUri()

                            context.startActivity(intent)
                        }) { Text("Open app info") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAppInfo = false }) { Text("Close") } },
            onDismissRequest = { showAppInfo = false },
        )
    }
}

@Composable
private fun Label(label: Label) {
    Text(
        text = label.friendlyName,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WarningDialog(visibility: MutableState<Boolean>) {
    AlertDialog(
        title = { Text("Warning") },
        text = {
            Text(
                """
                    This app was made for a specific type of scamming operation ongoing in Bangladesh.
                    It is NOT a true determiner of safety and is only meant to help you find and uninstall apps that abuse common Android permissions/features.
                    
                    You should practice basic online safety regardless of anything.
                """.trimIndent()
            )
        },
        confirmButton = { TextButton(onClick = { visibility.value = false }) { Text("Close") } },
        onDismissRequest = { visibility.value = false }
    )
}