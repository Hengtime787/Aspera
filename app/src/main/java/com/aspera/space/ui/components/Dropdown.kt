package com.aspera.space.ui.components
// pretty proud of this one. //
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.aspera.space.Park

/**Dropdown Menu with optional DataStore functionality in parameters. Text on dropdown shows currently selected.*/
@Composable
fun StorageDropdown(
    context: Context,
    key: String? = null,



    ) {

    if (key == null) {
        println("throw a party")
    }
/* WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP WIP W    else {

        var currentVal by remember {mutableStateOf()}



        Park.storePref(context, key, String?)
    }

   // something that's not outline so basically NOT like OutlinedButton() {}
*/
}