package com.aspera.space

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import com.aspera.space.Park.UI
import com.aspera.space.ui.components.TopBar
import com.aspera.space.ui.components.BackButtonEquippedTopBar
import kotlinx.coroutines.launch

/**Page with subpage functions for Settings. Actual UI is in SettingsUI()*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Settings(innerPadding: Dp = 16.dp) {

    val name = "Matthew"
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf("Settings") }


    AnimatedContent(
        targetState = currentScreen
    ) { targetState ->
        //thanks youtube android developers!
        //replaced currentscreen with targetstate to
        //make it actually animate hopefully.
    when (targetState) {

        "Settings" -> {
            println("Opening normal Settings UI")

            var EasierToRun by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {


                TopBar("Settings")

                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {


                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPadding),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = EasierToRun,
                                    role = Role.Switch,
                                    onValueChange = { EasierToRun = it }

                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        )
                        {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Permissions",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(16.dp)

                            )
                            Switch(
                                checked = EasierToRun,
                                onCheckedChange = null
                            )


                        }


                    }

                    Card(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxWidth(),
                        onClick = { currentScreen = "Appearance" },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(innerPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(innerPadding),
                                text = "Style, UI, Colours, Fonts"

                            )
                            Icon(
                                imageVector = Icons.Filled.Palette,
                                contentDescription = "Appearance",
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .size(48.dp),
                                tint = MaterialTheme.colorScheme.primary

                            )

                        }
                    }

                    Card(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxWidth(),
                        onClick = { currentScreen = "Personality" },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {


                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(innerPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
// TODO: Fix Padding and Text Alignment Consistencies
                            // TODO: Add Title instead of just words.
                            Text(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .weight(1f),
                                text = "Response, Tone, Voice, Replacement"
                            )

                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = "Personality",
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .size(48.dp),
                                tint = MaterialTheme.colorScheme.primary

                            )
                        }
                    }


                    Card(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxWidth(),
                        onClick = { currentScreen = "Logcat" },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {


                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(innerPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
// TODO: Fix Padding and Text Alignment Consistencies
                            // TODO: Add Title instead of just words.
                            Text(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .weight(1f),
                                text = "Logcat Application Logs"
                            )

                            Icon(
                                imageVector = Icons.Filled.Terminal,
                                contentDescription = "Logs",
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .size(48.dp),
                                tint = MaterialTheme.colorScheme.primary

                            )

                        }

                    }


                    Card(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxWidth(),
                        onClick = { currentScreen = "Export" },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {


                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(innerPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
// TODO: Fix Padding and Text Alignment Consistencies
                            // TODO: Add Title instead of just words.
                            Text(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .weight(1f),
                                text = "Manage stored data"
                            )

                            Icon(
                                imageVector = Icons.Outlined.Storage,
                                contentDescription = "Storage",
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .size(48.dp),
                                tint = MaterialTheme.colorScheme.primary

                            )

                        }

                    }

                }
            }
        }

    "Appearance" -> {
        SubPageOfSettings.Appearance(onBackClick = { currentScreen = "Settings" })
        println("currentScreen = $currentScreen")
        BackHandler {
            currentScreen = "Settings"
        }
    }

    "Personality" -> {
        SubPageOfSettings.Personality(onBackClick = { currentScreen = "Settings" })
        println("currentScreen = $currentScreen")

        BackHandler {
            currentScreen = "Settings"
        }
    }

    "Logcat" -> {
        SubPageOfSettings.Logcat(onBackClick = {currentScreen = "Settings"})
        println("currentScreen = $currentScreen")

        BackHandler {
            currentScreen = "Settings"
        }
    }

    "Export" -> {
        SubPageOfSettings.Export(onBackClick = {currentScreen = "Settings"})
        println("currentScreen = $currentScreen")

        BackHandler {
            currentScreen = "Settings"
        }
    }
}
}
}

object SubPageOfSettings {
    /**Settings UI Subpage for Settings related to Appearance or UI customisation*/
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Appearance(innerPadding: Dp = 16.dp, onBackClick: () -> Unit ) {

        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current

        val userPrefs by Park.flowGetUserUIPrefs(context).collectAsState(
            initial = UI.UserPrefs(UI.ThemeMode.AUTO))

        Column(
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding),
        ) {

            BackButtonEquippedTopBar("Appearance", stateVariableChange = onBackClick)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {

                var firstDropDownEX by remember {mutableStateOf(false)}

                Box {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {

                        Text("Theme mode")

                        ElevatedButton(
                            modifier = Modifier.padding(innerPadding),
                            onClick = { firstDropDownEX = true }

                        ) {
                           // Text()
                        }
                    }
                }


            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
            }
        }

    }
   /**Settings UI Subpage for Settings relating to Aspera's Response, Personality, and preferences.*/
    @Composable
    fun Personality(innerPadding: Dp = 16.dp, onBackClick: () -> Unit ) {


        Column(
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding),
        ) {

            BackButtonEquippedTopBar("Personality", stateVariableChange = onBackClick)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Text(
                    modifier = Modifier
                        .padding(innerPadding),
                    text = "Personality Mode"
                )
            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {}
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {}
        }

    }

    /**Settings UI Subpage for High Level Logs similar to Logcat, but in app. This is limited by system permissions, and is not a true log system.*/
    @Composable
    fun Logcat(innerPadding: Dp = 16.dp, onBackClick: () -> Unit) {
            // simple. prob gonna have to change in the future.
        val processLogsOut: Process = Runtime.getRuntime().exec(
            arrayOf("logcat", "-d", "-t", "100")
        )
// turns the log process into a string so it can be listed
        // also is not state updating, so it doesn't reflect real time. Only updates when Logcat() is called.
        val logOut: String = processLogsOut.inputStream

            .bufferedReader()
            .use {
                reader ->
                reader.readLines().reversed().joinToString("\n")
            }

        Column(
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding),
        ) {

            BackButtonEquippedTopBar("High Level Logs", stateVariableChange = onBackClick)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Text(
                    modifier = Modifier
                        .padding(innerPadding),
                    text = logOut
                )
            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {}
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {}
        }


    }

    /**Settings UI Subpage for Exporting/Importing data, preferences, and settings from previous iterations of the app. WIP*/
    @Composable
    fun Export(innerPadding: Dp = 16.dp, onBackClick: () -> Unit) {

        BackButtonEquippedTopBar("Import/Export", stateVariableChange = onBackClick)

        val streamFlowThemeMode by Park.flowPref(AppContext.get,PrefKeys.THEME_MODE, "AUTO")
            .collectAsState(initial = "AUTO")

        println(streamFlowThemeMode)

        Text(
            text = streamFlowThemeMode,
            modifier = Modifier.padding(innerPadding),
        )


    }

}
