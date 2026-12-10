package com.godson.skim.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ErrorState(offline: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier, what: String = "stories") {
    val message = if (offline) {
        "No connection. Check your network, then try again. Saved items still open offline."
    } else {
        "Couldn't load $what. This is on our end."
    }
    StateMessage(message, "Try again", onRetry, modifier)
}
