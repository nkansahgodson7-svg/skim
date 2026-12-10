package com.godson.skim.ui.videos

import android.content.Intent
import android.content.pm.ActivityInfo
import android.provider.Settings
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.godson.skim.R
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.ui.components.EmptyState
import com.godson.skim.ui.components.ErrorState
import com.godson.skim.ui.components.SkeletonCard
import com.godson.skim.ui.components.relativeTime
import com.godson.skim.ui.digest.DigestUiState
import com.godson.skim.ui.theme.SkimTheme
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull

private val Scrim = Color(0x99000000)

@Composable
fun VideosScreen(
    state: DigestUiState,
    landscape: Boolean,
    onLandscape: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onSave: (FeedItemEntity) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LandscapeEffects(landscape, onLandscape)
    if (state is DigestUiState.Content) {
        Feed(state, landscape, onLandscape, onLoadMore, onSave, modifier)
        return
    }
    Column(modifier.fillMaxSize().statusBarsPadding()) {
        Text(
            text = "Videos",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        )
        when (state) {
            is DigestUiState.Loading -> {
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(100)
                    visible = true
                }
                if (visible) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SkeletonCard()
                        SkeletonCard()
                    }
                }
            }
            is DigestUiState.Empty ->
                EmptyState("No videos yet. Next update around 18:00.", "Refresh", onRefresh, Modifier.fillMaxSize())
            is DigestUiState.Error -> ErrorState(state.offline, onRetry, Modifier.fillMaxSize(), what = "videos")
            is DigestUiState.Content -> Unit
        }
    }
}

/** Landscape is a flag, not a new screen: the activity handles rotation itself, so the player survives it. */
@Composable
private fun LandscapeEffects(landscape: Boolean, onLandscape: (Boolean) -> Unit) {
    val activity = LocalActivity.current
    BackHandler(enabled = landscape) { onLandscape(false) }
    DisposableEffect(landscape) {
        val window = activity?.window
        val insets = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        if (landscape) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            insets?.hide(WindowInsetsCompat.Type.systemBars())
            insets?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            insets?.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    // Leaving the tab ends landscape, so the dock is back next time.
    val exit by rememberUpdatedState(onLandscape)
    DisposableEffect(Unit) { onDispose { exit(false) } }
}

private fun centredKey(info: LazyListLayoutInfo): String? {
    val centre = (info.viewportStartOffset + info.viewportEndOffset) / 2
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - centre) }?.key as? String
}

@Composable
private fun Feed(
    state: DigestUiState.Content,
    landscape: Boolean,
    onLandscape: (Boolean) -> Unit,
    onLoadMore: () -> Unit,
    onSave: (FeedItemEntity) -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val colors = SkimTheme.colors
    val reducedMotion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val activity = LocalActivity.current
    // The feed is black in both themes: light status bar icons, restored when leaving.
    DisposableEffect(activity) {
        val bars = activity?.window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val wasLight = bars?.isAppearanceLightStatusBars
        bars?.isAppearanceLightStatusBars = false
        onDispose { if (wasLight != null) bars.isAppearanceLightStatusBars = wasLight }
    }
    val listState = rememberLazyListState()
    // Autoplay: the settled, centred page plays. Reduced motion: only the page the user taps.
    var active by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(listState, reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        snapshotFlow { if (listState.isScrollInProgress) null else centredKey(listState.layoutInfo) }
            .filterNotNull()
            .collect { active = it }
    }
    // Page height changes on rotation: keep the active video in place.
    LaunchedEffect(landscape) {
        val index = state.items.indexOfFirst { it.id == active }
        if (index >= 0) listState.scrollToItem(index)
    }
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

    Box(modifier.fillMaxSize().background(Color.Black)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = !landscape,
            flingBehavior = if (reducedMotion) ScrollableDefaults.flingBehavior() else rememberSnapFlingBehavior(listState),
        ) {
            items(state.items, key = { it.id }) { item ->
                VideoPage(
                    item = item,
                    active = item.id == active,
                    autoplay = !reducedMotion,
                    landscape = landscape && item.id == active,
                    isSaved = item.id in state.savedIds,
                    onActivate = { active = item.id },
                    onLandscape = onLandscape,
                    onSave = { onSave(item) },
                    modifier = Modifier.fillParentMaxSize(),
                )
            }
            if (state.isLoadingMore) {
                item {
                    Box(Modifier.fillMaxWidth().height(96.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }
        }
        if (!landscape) {
            Column(Modifier.fillMaxWidth().statusBarsPadding()) {
                if (state.isRefreshing) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = colors.accent, trackColor = colors.accentSoft)
                }
                Text(
                    "Videos",
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                )
                if (state.isOffline) {
                    val time = state.lastUpdatedMillis?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
                    }
                    Text(
                        text = if (time != null) "You're offline. Showing videos from $time." else "You're offline. Showing videos from your last visit.",
                        color = colors.onAccentSoft,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.fillMaxWidth().background(colors.accentSoft).padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoPage(
    item: FeedItemEntity,
    active: Boolean,
    autoplay: Boolean,
    landscape: Boolean,
    isSaved: Boolean,
    onActivate: () -> Unit,
    onLandscape: (Boolean) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val videoId = remember(item.url) { youTubeId(item.url) }
    var failed by remember { mutableStateOf(videoId == null) }
    var muted by remember { mutableStateOf(autoplay) }
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(active) {
        if (active) muted = autoplay
        progress = 0f
    }
    LaunchedEffect(landscape) { if (landscape) muted = false }
    val openInYouTube = { context.startActivity(Intent(Intent.ACTION_VIEW, item.url.toUri())) }

    Box(modifier.background(Color.Black)) {
        // Same node in both orientations (only the modifier changes), so the player is never recreated.
        val videoBox = if (landscape) {
            Modifier.fillMaxSize()
        } else {
            Modifier.statusBarsPadding().padding(top = 48.dp).fillMaxWidth().aspectRatio(16f / 9f)
        }
        Box(videoBox.background(Color.Black)) {
            AsyncImage(
                model = item.imageUrl ?: videoId?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" },
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
            if (active && !failed && videoId != null) {
                Player(
                    videoId = videoId,
                    muted = muted,
                    onProgress = { progress = it },
                    onError = { failed = true },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (failed) {
                Column(
                    Modifier.fillMaxSize().background(Scrim).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    Text("This video can't play here.", color = Color.White, fontSize = 16.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
                    Button(
                        onClick = openInYouTube,
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SkimTheme.colors.accent,
                            contentColor = SkimTheme.colors.onAccent,
                        ),
                    ) { Text("Open in YouTube", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                }
            } else {
                // Sits over the WebView so taps reach us and swipes reach the list.
                val label = when {
                    !active -> "Play video"
                    muted -> "Turn sound on"
                    else -> "Mute video"
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable(onClickLabel = label, role = Role.Button) {
                            if (!active) onActivate() else muted = !muted
                        }
                        .clearAndSetSemantics { contentDescription = label },
                )
                if (!active && !autoplay) {
                    Icon(
                        painterResource(R.drawable.ic_play_circle),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.align(Alignment.Center).size(64.dp).background(Scrim, CircleShape),
                    )
                }
                if (active && muted) {
                    Row(
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .background(Scrim, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .clearAndSetSemantics {
                                contentDescription = "Playing, muted"
                                liveRegion = LiveRegionMode.Polite
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(painterResource(R.drawable.ic_volume_off), contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Muted", color = Color.White, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
                if (active && autoplay) {
                    Box(
                        Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .height(2.dp)
                            .background(SkimTheme.colors.accent),
                    )
                }
            }
        }

        if (landscape) {
            IconButton(
                onClick = { onLandscape(false) },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(8.dp)
                    .background(Scrim, CircleShape),
            ) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = "Exit landscape", tint = Color.White)
            }
        } else {
            Column(
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 92.dp),
            ) {
                Rail(
                    isSaved = isSaved,
                    onSave = onSave,
                    onShare = {
                        val send = Intent(Intent.ACTION_SEND)
                            .setType("text/plain")
                            .putExtra(Intent.EXTRA_SUBJECT, item.title)
                            .putExtra(Intent.EXTRA_TEXT, item.url)
                        context.startActivity(Intent.createChooser(send, null))
                    },
                    onLandscape = {
                        onActivate()
                        onLandscape(true)
                    },
                    modifier = Modifier.align(Alignment.End).padding(end = 8.dp, bottom = 8.dp),
                )
                Panel(item, openInYouTube)
            }
        }
    }
}

@Composable
private fun Rail(isSaved: Boolean, onSave: () -> Unit, onShare: () -> Unit, onLandscape: () -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RailButton(
            if (isSaved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
            if (isSaved) "Remove from saved" else "Save video",
            onSave,
        )
        RailButton(R.drawable.ic_share, "Share video", onShare)
        RailButton(R.drawable.ic_fullscreen, "Watch in landscape", onLandscape)
    }
}

@Composable
private fun RailButton(icon: Int, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.background(Scrim, CircleShape)) {
        Icon(painterResource(icon), contentDescription = description, tint = Color.White)
    }
}

@Composable
private fun Panel(item: FeedItemEntity, onOpen: () -> Unit) {
    val colors = SkimTheme.colors
    val now = remember { System.currentTimeMillis() }
    val secondary = Color(0xFFD0D0D0)
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(colors.cardDark.copy(alpha = 0.9f))
            .padding(16.dp),
    ) {
        if (item.topic != null && item.topic != "other") {
            Text(
                text = "#${item.topic}",
                color = colors.onAccent,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.accent)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Spacer(Modifier.height(8.dp))
        }
        Text(
            item.title,
            color = Color.White,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.summary != null) {
            Spacer(Modifier.height(8.dp))
            Text("AI summary", color = secondary, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(item.summary, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${item.sourceName} · ${relativeTime(item.publishedAt, now)}",
                color = secondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onOpen, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Open in YouTube", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** One embedded player. Created only for the active page, released when the page stops being active. */
@Composable
private fun Player(videoId: String, muted: Boolean, onProgress: (Float) -> Unit, onError: () -> Unit, modifier: Modifier) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var player by remember { mutableStateOf<YouTubePlayer?>(null) }
    val progress by rememberUpdatedState(onProgress)
    val failed by rememberUpdatedState(onError)
    val startMuted by rememberUpdatedState(muted)
    AndroidView(
        factory = { ctx ->
            YouTubePlayerView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                enableAutomaticInitialization = false
                lifecycle.addObserver(this)
                val listener = object : AbstractYouTubePlayerListener() {
                    private var duration = 0f
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        if (startMuted) youTubePlayer.mute() else youTubePlayer.unMute()
                        youTubePlayer.loadVideo(videoId, 0f)
                        player = youTubePlayer
                    }
                    override fun onVideoDuration(youTubePlayer: YouTubePlayer, duration: Float) {
                        this.duration = duration
                    }
                    override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
                        if (duration > 0f) progress(second / duration)
                    }
                    override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                        failed()
                    }
                }
                initialize(listener, IFramePlayerOptions.Builder(ctx).controls(0).rel(0).ivLoadPolicy(3).build())
            }
        },
        onRelease = {
            lifecycle.removeObserver(it)
            it.release()
        },
        modifier = modifier,
    )
    LaunchedEffect(player, muted) {
        player?.let { if (muted) it.mute() else it.unMute() }
    }
}
