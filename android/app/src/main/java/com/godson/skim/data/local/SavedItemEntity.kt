package com.godson.skim.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A full copy of the item, so a bookmark survives feed refreshes and opens offline. */
@Entity(tableName = "saved_item")
data class SavedItemEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val url: String,
    val title: String,
    val imageUrl: String?,
    val durationSeconds: Int?,
    val publishedAt: Long,
    val topic: String?,
    val sourceName: String,
    val summary: String?,
    val savedAt: Long,
)

fun FeedItemEntity.toSaved(savedAt: Long) =
    SavedItemEntity(id, kind, url, title, imageUrl, durationSeconds, publishedAt, topic, sourceName, summary, savedAt)

fun SavedItemEntity.toFeedItem() =
    FeedItemEntity(id, kind, url, title, imageUrl, durationSeconds, publishedAt, topic, null, sourceName, summary)
