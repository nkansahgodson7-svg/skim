package com.godson.skim.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ErrorState(offline: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val message = if (offline) {
        "No connection. Check your network, then try again. Saved stories still open offline."
    } else {
        "Couldn't load stories. This is on our end."
    }
    StateMessage(message, "Try again", onRetry, modifier)
}
