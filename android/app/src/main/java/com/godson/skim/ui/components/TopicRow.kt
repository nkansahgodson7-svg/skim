package com.godson.skim.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.godson.skim.ui.digest.DigestTopics
import com.godson.skim.ui.theme.SkimTheme

/** Filter pills: All plus [DigestTopics]. [selected] null = All. */
@Composable
fun TopicRow(selected: String?, onSelect: (String?) -> Unit, modifier: Modifier = Modifier) {
    val colors = SkimTheme.colors
    val options: List<String?> = listOf(null) + DigestTopics
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(options, key = { it ?: "all" }) { topic ->
            val isSelected = topic == selected
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) colors.accent else colors.cardLight)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(topic) })
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = topicLabel(topic),
                    color = if (isSelected) colors.onAccent else colors.onCardLight,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

fun topicLabel(topic: String?): String =
    topic?.replaceFirstChar { it.uppercase() } ?: "All"
