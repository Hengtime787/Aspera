package com.aspera.space

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aspera.space.ui.Numb
import com.aspera.space.ui.TopBar


/**User Interface page for Documentation*/
@Composable
fun Docs(innerPadding: Dp = 16.dp) {

    var licenseOn by remember { mutableStateOf(false) }

    if (licenseOn) {
        License(innerPadding = innerPadding)
    } else {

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
                    licenseOn = true

                }
                ) {

                    Text("Open Source Licenses")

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
    }

