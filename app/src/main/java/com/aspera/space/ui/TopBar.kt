package com.aspera.space.ui
// All aboard //
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(title: String) {
    CenterAlignedTopAppBar(
        title = {

            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

        }/*,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )*/

    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackButtonEquippedTopBar(title: String, stateVariableChange: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {

            FilledIconButton(
                onClick = { stateVariableChange() }
            ) {
// state down event up btw
                Icon(

                    imageVector = Icons.Filled.ArrowBackIosNew,
                    contentDescription = "Go Back",
                    modifier = Modifier
                        .size(48.dp),
                    tint = MaterialTheme.colorScheme.primary

                )

            }

            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )



        }/*,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )*/

    )
}
