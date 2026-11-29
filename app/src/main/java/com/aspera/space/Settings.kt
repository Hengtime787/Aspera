package com.aspera.space

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import com.aspera.space.ui.TopBar
import com.aspera.space.ui.BackButtonEquippedTopBar


/**Page with subpage functions for Settings. Actual UI is in SettingsUI()*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Settings(innerPadding: Dp = 16.dp) {

    val name = "Matthew"
    val scope = rememberCoroutineScope()

    // NAVIGATION //
    /*
    var showAppearanceUI by remember { mutableStateOf(false) }
    var showPersonalityUI by remember { mutableStateOf(false) }


    if (showAppearanceUI) {
        println("Opening Appearance subpage OF Settings")
        SubPageOfSettings.Appearance(onBackClick = { showAppearanceUI = false })
        BackHandler {
            showAppearanceUI = false
        }
    }

    else if (showPersonalityUI) {
        println("Opening Personality subpage OF Settings")
    }
*/

    var currentScreen by remember { mutableStateOf("Settings") }

    when (currentScreen) {// possible that must later change the back button logic.

        "Settings" -> {
            println("Opening normal Settings UI")

           //region SettingsUI

            var EasierToRun by remember { mutableStateOf(false) }

            Column(//realised i basically just need a div here, for the top app bar.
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
                                    text = "NTS: Make State Variable Navigation with one enum instead of else if and whens.",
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


// found to use state vars to store ui vals


                    Card(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxWidth(),
                        //makeonclickpls!
                        onClick = { currentScreen = "Appearance" }
                    ) {
                        Text(
                            modifier = Modifier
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

                    Card(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxWidth(),
                        //makeonclickpls!
                        onClick = { currentScreen = "Personality" }
                    ) {
                        Text(
                            modifier = Modifier
                                .padding(innerPadding),
                            text = "Response, Tone, Voice"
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
            }
           //endregion SettingsUI

        }

        "Appearance" -> {
            SubPageOfSettings.Appearance(onBackClick = { currentScreen = "Settings" })
            println("currentScreen = $currentScreen")
        }

        "Personality" -> {
            SubPageOfSettings.Personality(onBackClick = { currentScreen = "Settings" })
            println("currentScreen = $currentScreen")
        }


    }
}

// I think this is good structure on my part?
object SubPageOfSettings {// I might not need the SubPageOf part tho...
    /**Settings UI Subpage for Settings related to Appearance or UI customisation*/
    @Composable
    fun Appearance(innerPadding: Dp = 16.dp, onBackClick: () -> Unit ) {
        Column(
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding),
        ) {

            BackButtonEquippedTopBar("Appearance", stateVariableChange = onBackClick)

            Card() {
                Text("Theme Mode")
                //dropdown
            }
            Card() {
               // Switch(onCheckedChange = )
            }
            Card() {}
            Card() {}
        }

    }
    /**Settings UI Subpage for Settings relating to Aspera's personality and preferences*/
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

            Card() {
                Text("Voice Type")
                //dropdown
            }
            Card() {
                // Switch(onCheckedChange = )
            }
            Card() {}
            Card() {}
        }

    }
}


