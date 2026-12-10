package com.godson.skim.ui.story

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.godson.skim.R
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.ui.components.relativeTime
import com.godson.skim.ui.components.topicCoverColor
import com.godson.skim.ui.theme.SkimTheme

@Composable
fun StoryScreen(
    state: StoryUiState,
    onBack: () -> Unit,
    onOpenOriginal: (String) -> Unit,
    onSave: (FeedItemEntity) -> Unit,
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (state) {
            is StoryUiState.Loading -> Column {
                Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(SkimTheme.colors.skeleton))
                Column(Modifier.padding(16.dp)) {
                    SkeletonBar(0.3f, 12.dp)
                    Spacer(Modifier.height(16.dp))
                    SkeletonBar(1f, 28.dp)
                    Spacer(Modifier.height(8.dp))
                    SkeletonBar(0.7f, 28.dp)
                }
            }
            is StoryUiState.NotFound -> Column(
                Modifier.fillMaxSize().statusBarsPadding().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(
                    20.dp,
                    Alignment.CenterVertically,
                ),
            ) {
                Text(
                    "This story isn't available. Go back and pick another.",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onBack,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkimTheme.colors.accent,
                        contentColor = SkimTheme.colors.onAccent,
                    ),
                ) { Text("Go back", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            }
            is StoryUiState.Content -> StoryContent(state.item, state.isSaved, onBack, onOpenOriginal, onSave)
        }
    }
}

@Composable
private fun SkeletonBar(width: Float, height: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier
            .fillMaxWidth(width)
            .height(height)
            .background(SkimTheme.colors.skeleton, CircleShape),
    )
}

@Composable
private fun StoryContent(
    item: FeedItemEntity,
    isSaved: Boolean,
    onBack: () -> Unit,
    onOpenOriginal: (String) -> Unit,
    onSave: (FeedItemEntity) -> Unit,
) {
    val colors = SkimTheme.colors
    val now = remember { System.currentTimeMillis() }
    val host = remember(item.url) { Uri.parse(item.url).host?.removePrefix("www.") ?: item.url }
    val scrim = Color(0x99000000)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(topicCoverColor(item.topic)),
        ) {
            if (item.imageUrl != null) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.background(scrim, CircleShape)) {
                    Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back", tint = Color.White)
                }
                IconButton(onClick = { onSave(item) }, modifier = Modifier.background(scrim, CircleShape)) {
                    Icon(
                        painterResource(if (isSaved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark),
                        contentDescription = if (isSaved) "Remove from saved" else "Save story",
                        tint = Color.White,
                    )
                }
            }
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Text(
                "${item.sourceName} · ${relativeTime(item.publishedAt, now)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                item.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            if (item.summary != null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "AI summary",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(4.dp))
                Text(item.summary, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, lineHeight = 26.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    "This summary is written by AI and may contain mistakes.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
            }
            // Room for the pinned button (56dp + padding) so text is never hidden behind it.
            Spacer(Modifier.height(96.dp))
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            Button(
                onClick = { onOpenOriginal(item.url) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent),
            ) {
                Text("Read original on $host", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
