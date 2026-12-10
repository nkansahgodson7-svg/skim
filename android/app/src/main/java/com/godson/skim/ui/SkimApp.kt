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
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.godson.skim.R
import com.godson.skim.SkimApplication
import com.godson.skim.ui.digest.DigestScreen
import com.godson.skim.ui.digest.DigestViewModel
import com.godson.skim.ui.saved.SavedScreen
import com.godson.skim.ui.saved.SavedViewModel
import com.godson.skim.ui.story.StoryScreen
import com.godson.skim.ui.story.StoryViewModel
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
    val current = route?.destination?.route
    val selected = destinations.indexOfFirst { it.route == current }.coerceAtLeast(0)
    val context = LocalContext.current
    val container = (context.applicationContext as SkimApplication).container

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NavHost(nav, startDestination = "digest", modifier = Modifier.fillMaxSize()) {
            composable("digest") {
                val vm: DigestViewModel = viewModel(factory = DigestViewModel.Factory(container))
                val state by vm.state.collectAsStateWithLifecycle()
                DigestScreen(
                    state = state,
                    onTopic = vm::selectTopic,
                    onRefresh = vm::refresh,
                    onLoadMore = vm::loadMore,
                    onOpen = { nav.navigate("story/${it.id}") },
                    onSave = vm::toggleSaved,
                    onRetry = vm::retry,
                )
            }
            composable("videos") { Placeholder("Videos") }
            composable("saved") {
                val vm: SavedViewModel = viewModel(factory = SavedViewModel.Factory(container))
                val state by vm.state.collectAsStateWithLifecycle()
                SavedScreen(
                    state = state,
                    // shortcut: saved videos open the Story route (works offline), not an in-app player.
                    onOpen = { nav.navigate("story/${it.id}") },
                    onGoToDigest = { nav.navigateToTab("digest") },
                )
            }
            composable(
                "story/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                val vm: StoryViewModel = viewModel(factory = StoryViewModel.Factory(container, id))
                val state by vm.state.collectAsStateWithLifecycle()
                StoryScreen(
                    state = state,
                    onBack = { nav.popBackStack() },
                    onOpenOriginal = { context.startActivity(Intent(Intent.ACTION_VIEW, it.toUri())) },
                    onSave = vm::toggleSaved,
                )
            }
        }
        if (current != null && !current.startsWith("story")) Dock(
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

private fun NavHostController.navigateToTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
