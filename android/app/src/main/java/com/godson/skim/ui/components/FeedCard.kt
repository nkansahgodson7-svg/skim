package com.godson.skim.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.godson.skim.R
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.ui.theme.SkimTheme

enum class FeedCardType { Hero, Image, Text }

/** Cover colour per topic, shown as a solid block when an image is missing or fails to load. */
fun topicCoverColor(topic: String?): Color = when (topic) {
    "models" -> Color(0xFFCDE8E6)
    "startups" -> Color(0xFFDCE3F1)
    "security" -> Color(0xFFF1E2C8)
    "gadgets" -> Color(0xFFEBDDE4)
    "dev" -> Color(0xFFE1E8D2)
    else -> Color(0xFFE4E8E6)
}

@Composable
fun FeedCard(
    item: FeedItemEntity,
    type: FeedCardType,
    isSaved: Boolean,
    onClick: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SkimTheme.colors
    val background: Color
    val content: Color
    val secondary: Color
    when (type) {
        FeedCardType.Hero -> {
            background = colors.accent
            content = colors.onAccent
            secondary = colors.onAccent
        }
        FeedCardType.Image -> {
            background = colors.cardDark
            content = Color.White
            secondary = Color(0xFFD0D0D0)
        }
        FeedCardType.Text -> {
            background = colors.cardLight
            content = colors.onCardLight
            secondary = colors.onCardLight
        }
    }
    val now = remember { System.currentTimeMillis() }
    val showTag = item.topic != null && item.topic != "other"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (showTag) {
                // Hero is already accent, so its tag is inverted: dark fill, white text.
                val tagBg = if (type == FeedCardType.Hero) colors.onAccent else colors.accent
                val tagFg = if (type == FeedCardType.Hero) Color.White else colors.onAccent
                Text(
                    text = "#${item.topic}",
                    color = tagFg,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(tagBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            } else {
                Spacer(Modifier.height(1.dp))
            }
            IconButton(onClick = onSave) {
                Icon(
                    painter = painterResource(if (isSaved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark),
                    contentDescription = if (isSaved) "Remove from saved" else "Save story",
                    tint = content,
                )
            }
        }
        val (size, line, weight) = when (type) {
            FeedCardType.Hero -> Triple(28.sp, 34.sp, FontWeight.Bold)
            FeedCardType.Image -> Triple(20.sp, 26.sp, FontWeight.SemiBold)
            FeedCardType.Text -> Triple(22.sp, 28.sp, FontWeight.SemiBold)
        }
        Text(
            text = item.title,
            color = content,
            fontSize = size,
            lineHeight = line,
            fontWeight = weight,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.summary != null) {
            Spacer(Modifier.height(12.dp))
            Text("AI summary", color = secondary, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.summary,
                color = content,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = if (type == FeedCardType.Hero) 4 else 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${item.sourceName} · ${relativeTime(item.publishedAt, now)}",
            color = secondary,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        )
        if (type == FeedCardType.Image && item.imageUrl != null) {
            Spacer(Modifier.height(12.dp))
            // The cover colour sits behind the image, so a failed load degrades to a solid block.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(topicCoverColor(item.topic)),
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                )
            }
        }
    }
}
