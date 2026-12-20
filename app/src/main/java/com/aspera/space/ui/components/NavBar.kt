package com.aspera.space.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
//import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import com.aspera.space.Docs
import com.aspera.space.Home
import com.aspera.space.Settings
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
enum class Destination(
    val title: String,
    //val icon: @Composable () -> Unit
    val selectedIcon: @Composable () -> Unit,
    val unselectedIcon: @Composable () -> Unit
) {

    //selected icon is filled and unselected is outlined. thanks metrolist
    HOME("Home",
        selectedIcon = {Icon(Icons.Filled.Home, contentDescription = "Home")},
        unselectedIcon = {Icon(Icons.Outlined.Home, contentDescription = "Home")}
        /*Icon(imageVector = Icons.Filled.Home,
        contentDescription = "Home")*/
    ),
    SETTINGS("Settings",
        selectedIcon = {Icon(Icons.Filled.Settings, contentDescription = "Settings")},
        unselectedIcon = {Icon(Icons.Outlined.Settings, contentDescription = "Settings")}

    ),
    DOCS("Docs",
// apparently only MenuBook is deprecated? Imma not worry about that for now though.
        selectedIcon = {Icon(Icons.Filled.MenuBook, contentDescription = "Docs")},
        unselectedIcon = {Icon(Icons.Outlined.MenuBook, contentDescription = "Docs")}

    )
}

/**Custom navigation bar with animations and built in state variable router*/
@Composable
fun NavBar(modifier: Modifier = Modifier) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val destinations = Destination.entries
    // val pagerState = rememberPagerState(pageCount = { destinations.size })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        //replaced old animated content with horizontal pager.
                        //selected = selectedIndex == index,
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index },
                        icon = if (selectedIndex == index) destination.selectedIcon else destination.unselectedIcon,
                        label = { Text(destination.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            // I LOVE Animated Content!!! (but for this i'm using horizontal pager. //
            /*            HorizontalPager(
               state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            ) { pagerState ->*/

            Crossfade(
                targetState = selectedIndex,
                modifier = Modifier.fillMaxSize()
            ) { selectedIndex ->

                when (destinations[selectedIndex]) {
                    Destination.HOME -> Home()
                    Destination.SETTINGS -> Settings()
                    Destination.DOCS -> Docs()
                }
            }
        }
    }
}

