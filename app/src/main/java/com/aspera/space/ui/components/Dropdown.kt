package com.aspera.space.ui.components
// pretty proud of this one. //
import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.datastore.preferences.core.Preferences
import com.aspera.space.Park
import com.aspera.space.PrefKeys
import kotlinx.coroutines.flow.Flow
import androidx.compose.material3.MaterialTheme

/**Dropdown Menu with optional DataStore functionality in parameters. Text on dropdown shows currently selected.*/
@Composable
fun StorageDropdown(
    context: Context,
    key: Preferences.Key<Any>,
    ) {


    val currentFlowVal by Park.flowPref(context, key, "AUTO")
        .collectAsState(initial = null)

    Text(
        color = MaterialTheme.colorScheme.onTertiary,
        text = "$currentFlowVal"
    )



}