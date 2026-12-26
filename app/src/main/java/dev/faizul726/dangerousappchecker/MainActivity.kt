package dev.faizul726.dangerousappchecker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.faizul726.dangerousappchecker.ui.theme.dangerousappcheckerTheme
import kotlin.collections.listOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            dangerousappcheckerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { TopBar() }
                ) { innerPadding ->
                    AppComposable(this, Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar() {
    var showMenu by remember { mutableStateOf(false) }

    var showFakeSamples by remember { mutableStateOf(false) }
    var showTips by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium) },
        actions = {
            IconButton(onClick = {
                showMenu = true
            }) { Icon(Icons.Default.MoreVert, null) }
            DropdownMenu(showMenu, onDismissRequest = { showMenu = false }) {
                DropdownMenuItem(
                    text = { Text("Fake screen samples") },
                    onClick = { showFakeSamples = true ; showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text("Safety tips") },
                    onClick = { showTips = true ; showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text("Help") },
                    onClick = { showHelp = true ; showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text("About") },
                    onClick = { showAbout = true ; showMenu = false }
                )
            }
        }
    )

    when {
        showFakeSamples -> {
            val samples = remember {
                listOf(
                    R.drawable.fake_login_1 to "Fake login screen: Bkash",
                    R.drawable.fake_login_2 to "Fake login screen: Nagad",
                    R.drawable.fake_login_3 to "Fake login screen: Rocket",
                    R.drawable.fake_login_4 to "Fake login screen: Rocket",
                    R.drawable.fake_login_5 to "Fake login screen: Nagad",
                    R.drawable.fake_login_6 to "Fake login screen: Sonali Bank",
                    R.drawable.fake_update_1 to "Fake system update 1",
                    R.drawable.fake_update_2 to "Fake system update 2",
                    R.drawable.fake_update_3 to "Fake system update 3",
                    R.drawable.fake_update_4 to "Fake system update 4",
                    R.drawable.fake_update_5 to "Fake system update 5",
                    R.drawable.fake_update_6 to "Fake system update 6",
                    R.drawable.fake_update_7 to "Fake system update 7",
                    R.drawable.fake_update_8 to "Fake system update 8"
                )
            }

            AlertDialog(
                title = { Text("Fake screen samples") },
                text = {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for ((resId, caption) in samples) {
                            Image(painterResource(resId), null)
                            Text(caption, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showFakeSamples = false }) { Text("Close") } },
                onDismissRequest = { showFakeSamples = false }
            )
        }

        showTips -> {
            AlertDialog(
                title = { Text("Safety Tips") },
                text = {
                    Column(
                        Modifier
                            .heightIn(215.dp, 275.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            """
                                Tips:
                                1. Always prefer official sources for your app. For example, Bkash is officially on Play Store so no need to install from somewhere else.
                                2. DO NOT grant permissions when asked. Try to understand if the app really needs the permission to work. NEVER grant any sensitive permissions to suspicious apps unless you trust it.
                                3. DO NOT hand over your device to someone who's tech illiterate or doesn't understand English especially children. Most of the time these people install something they shouldn't without knowing anything.
                                4. DO NOT share your OTP, password, credit card number or any other sensitive permission to other people
                                5. DO NOT click on suspicious links
                                6. For piracy, prefer websites over apps as websites don't have much privilege as apps do
                                
                                What to do if Fake system update screen appears?
                                - Immediately hold physical power button for more than 10 seconds until the phone restarts
                                - When phone is restarted, immediately turn off internet (Wifi/mobile data)
                                - This will give you some time to remove the dangerous app
                                
                                How to remove dangerous app? (normally)
                                - Check your display over other apps and accessibility settings
                                - Uninstall any suspicious/unnecessary apps you see
                                
                                How to remove dangerous app? (forcibly)
                                In case you can't uninstall the app (it won't let you go to uninstall confirmation), you can do it from safe mode.
                                
                                You can enter safe mode in 2 ways (may vary depending on what device you use)
                                1. Hold the power button to bring the power menu
                                2. Hold the power off option in the menu
                                3. It will show you a popup for restarting into safe mode. Confirm it
                                
                                OR
                                
                                1. Press and hold the power button, then choose Power Off.
                                2. Turn your phone back on with the power button, and hold the power button until you see an animated logo appear.
                                3. Hold the Volume Down button once you see the animated logo appear.
                                4. Continue holding Volume Down until your device boots.
                                
                                Once you enter safe mode you will see a text "Safe mode" in corner of your screen. Then you can freely uninstall any bad apps. To exit safe mode just restart normally. In some cases you will also see a notification to exit safe mode
                            """.trimIndent()
                        )

                        Image(painterResource(R.drawable.safe_mode), null)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showTips = false }) { Text("Close") }
                },
                onDismissRequest = { showTips = false }
            )
        }

        showHelp -> {
            AlertDialog(
                title = { Text("Help") },
                text = {
                    Text(
                        text = buildString {
                            appendLine("Labels:")
                            append(
                                Label.entries.joinToString("\n") {
                                    "${it.friendlyName}: ${it.description}"
                                }
                            )
                        }
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showHelp = false }) { Text("Close") }
                },
                onDismissRequest = { showHelp = false }
            )
        }

        showAbout -> {
            val uriHandler = LocalUriHandler.current

            AlertDialog(
                title = { Text("About") },
                text = {
                    Column {
                        Text(
                            """
                                Made by faizul726
                                Born on 20261225
                            """.trimIndent()
                        )

                        TextButton(onClick = {
                            uriHandler.openUri("https://github.com/faizul726/dangerous-app-checker")
                        }) { Text("Source code") }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAbout = false }) { Text("Close") }
                },
                onDismissRequest = { showAbout = false }
            )
        }
    }
}