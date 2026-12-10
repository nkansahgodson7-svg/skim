package com.godson.skim.ui.digest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.ui.components.EmptyState
import com.godson.skim.ui.components.ErrorState
import com.godson.skim.ui.components.FeedCard
import com.godson.skim.ui.components.FeedCardType
import com.godson.skim.ui.components.SkeletonCard
import com.godson.skim.ui.components.TopicRow
import com.godson.skim.ui.components.topicLabel
import com.godson.skim.ui.theme.SkimTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

@Composable
fun DigestScreen(
    state: DigestUiState,
    onTopic: (String?) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpen: (FeedItemEntity) -> Unit,
    onSave: (FeedItemEntity) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().statusBarsPadding()) {
        Header(state)
        TopicRow(selected = state.topic, onSelect = onTopic)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (state) {
                is DigestUiState.Loading -> {
                    var visible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        delay(100)
                        visible = true
                    }
                    if (visible) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SkeletonCard()
                            SkeletonCard()
                        }
                    }
                }
                is DigestUiState.Content -> ContentBody(state, onRefresh, onLoadMore, onOpen, onSave)
                is DigestUiState.Empty -> PullToRefreshBox(isRefreshing = false, onRefresh = onRefresh) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
                        val topic = state.topic
                        if (topic == null) {
                            EmptyState("Nothing new yet. Next update around 18:00.", "Refresh", onRefresh, Modifier.fillMaxWidth())
                        } else {
                            EmptyState("No ${topicLabel(topic)} stories today.", "Show all topics", { onTopic(null) }, Modifier.fillMaxWidth())
                        }
                    }
                }
                is DigestUiState.Error -> ErrorState(
                    offline = state.offline,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun Header(state: DigestUiState) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
        Text(
            text = "Digest",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
        )
        if (LocalDensity.current.fontScale < 1.5f) {
            val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM"))
            val count = (state as? DigestUiState.Content)?.items?.size
            val line = when (count) {
                null -> date
                1 -> "$date · 1 story"
                else -> "$date · $count stories"
            }
            Text(line, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun ContentBody(
    state: DigestUiState.Content,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpen: (FeedItemEntity) -> Unit,
    onSave: (FeedItemEntity) -> Unit,
) {
    val colors = SkimTheme.colors
    val listState = rememberLazyListState()
    val nearEnd by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            info.totalItemsCount > 0 && last >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, state.items.size) {
        if (nearEnd && !state.isLoadingMore && !state.endReached) onLoadMore()
    }
    Column(Modifier.fillMaxSize()) {
        if (state.isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurface,
                trackColor = colors.accentSoft,
            )
        }
        if (state.isOffline) {
            val time = state.lastUpdatedMillis?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
            }
            Text(
                text = if (time != null) "You're offline. Showing stories from $time." else "You're offline. Showing saved stories.",
                color = colors.onAccentSoft,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.accentSoft)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = Modifier.weight(1f)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.items, key = { it.id }) { item ->
                    val type = when {
                        item.id == state.items.first().id -> FeedCardType.Hero
                        item.imageUrl != null -> FeedCardType.Image
                        else -> FeedCardType.Text
                    }
                    FeedCard(
                        item = item,
                        type = type,
                        isSaved = item.id in state.savedIds,
                        onClick = { onOpen(item) },
                        onSave = { onSave(item) },
                    )
                }
                if (state.isLoadingMore) {
                    item {
                        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(4.dp),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                if (state.endReached) {
                    item {
                        Text(
                            text = "That's everything for today. Next update around 18:00.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        )
                    }
                }
            }
        }
    }
}
