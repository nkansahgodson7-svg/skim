package com.godson.skim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.godson.skim.R
import com.godson.skim.ui.components.Dock
import com.godson.skim.ui.components.DockTab

private class Destination(val route: String, val tab: DockTab)

private val destinations = listOf(
    Destination("digest", DockTab("Digest", R.drawable.ic_newspaper)),
    Destination("videos", DockTab("Videos", R.drawable.ic_play_circle)),
    Destination("saved", DockTab("Saved", R.drawable.ic_bookmark)),
)

@Composable
fun SkimApp() {
    val nav = rememberNavController()
    val route by nav.currentBackStackEntryAsState()
    val selected = destinations.indexOfFirst { it.route == route?.destination?.route }.coerceAtLeast(0)

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NavHost(nav, startDestination = "digest", modifier = Modifier.fillMaxSize()) {
            destinations.forEach { d ->
                composable(d.route) { Placeholder(d.tab.label) }
            }
        }
        Dock(
            tabs = destinations.map { it.tab },
            selected = selected,
            onSelect = { i ->
                nav.navigate(destinations[i].route) {
                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        )
    }
}

// Placeholder until M4/M5: these screens do not yet have the states DESIGN.md requires.
@Composable
private fun Placeholder(title: String) {
    Text(
        title,
        modifier = Modifier.statusBarsPadding().padding(16.dp),
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
    )
}
