package com.godson.skim.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.godson.skim.data.remote.FeedItemDto
import java.time.Instant

@Entity(tableName = "feed_item")
data class FeedItemEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val url: String,
    val title: String,
    val imageUrl: String?,
    val durationSeconds: Int?,
    val publishedAt: Long,
    val topic: String?,
    val importance: Int?,
    val sourceName: String,
    val summary: String?,
)

fun FeedItemDto.toEntity() = FeedItemEntity(
    id = id,
    kind = kind,
    url = url,
    title = title,
    // The backend stores '' for "checked, no image"; treat it like null.
    imageUrl = imageUrl?.ifBlank { null },
    durationSeconds = durationSeconds,
    publishedAt = Instant.parse(publishedAt).toEpochMilli(),
    topic = topic,
    importance = importance,
    sourceName = sourceName,
    summary = summary?.ifBlank { null },
)
