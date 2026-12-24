package com.aspera.space

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aspera.space.ui.components.TopBar
import kotlinx.coroutines.CoroutineScope


/**User Interface page for Documentation*/
@Composable
fun Docs(innerPadding: Dp = 16.dp) {
    var licenseOn by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally

        ) {


            TopBar("Documentation")
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()

                .padding(innerPadding),

            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {

            Spacer(
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                modifier = Modifier.padding(innerPadding),
                text = "Thanks for using Aspera!"
            )

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding),
            )

                ElevatedButton(onClick = {
                    licenseOn = !licenseOn
// toggle it
                },

                    modifier = Modifier
                        .animateContentSize(
                        animationSpec= spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                        .padding(if (licenseOn) 0.dp else innerPadding),


                    //makes the padding much smaller when licenseOn
                    contentPadding = if (licenseOn) PaddingValues(2.dp) else ButtonDefaults.ContentPadding,


                    shape = if (licenseOn) RectangleShape else ButtonDefaults.elevatedShape
                    // Makes it rectangular when License() is there.
                ) {

                    if (licenseOn) {

                        License()

                        BackHandler {
                            licenseOn = false
                        }

                    }

                    else Text("Open Source Licenses")
                }

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding),
            )

            val uRIHandle = LocalUriHandler.current
            ElevatedButton(onClick = {
                // NOTE: link "https://matthew.heng.org/asppera" is not a typo
                    uRIHandle.openUri("https://matthew.heng.org/asppera")
            },
                modifier = Modifier.animateContentSize(
                    animationSpec= spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
                    .padding(innerPadding),
            ) {
                    Text("Privacy Policy")
                }

            //StateTwin()

                // calling it inline ish kinda equivalent now
            }


            /*
    Greeting(
        name = "Matthew",
        modifier = Modifier.padding(innerPadding)

    )

     */
        }

