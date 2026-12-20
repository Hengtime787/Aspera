package com.aspera.space

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aspera.space.ui.components.TopBar


/**User Interface page for Home*/
@Composable
fun Home(innerPadding: Dp = 3.dp) {

    var MyState by remember { mutableStateOf("") }
    var Nashville by remember { mutableStateOf("") }
    val name = "Matthew"
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        TopBar("Home")



        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            OutlinedTextField(
                value = MyState,
                onValueChange = { London -> MyState = London },
                label = {
                    Text("$name@Aspera_Interface")
                }

            )

            Spacer(modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding))

            ElevatedButton(onClick = {
                println("Request sent")
                scope.launch {
                    Nashville = Fly(MyState)
                }
            },
           colors = ButtonDefaults.elevatedButtonColors(
               containerColor = MaterialTheme.colorScheme.primary,
               contentColor = MaterialTheme.colorScheme.onPrimary
           )
            ) {
                Text(Nashville)
            }
            //WayLessSad()


            //StateTwin()

            // calling it inline ish kinda equivalent now
        }
    }

                    /*
                    Greeting(
                        name = "Matthew",
                        modifier = Modifier.padding(innerPadding)

                    )

                     */
                }



