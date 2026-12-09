package com.godson.skim.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One row of the read-only `feed` view (see docs/ARCHITECTURE.md). */
@Serializable
data class FeedItemDto(
    val id: String,
    val kind: String,
    val url: String,
    val title: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("duration_seconds") val durationSeconds: Int? = null,
    @SerialName("published_at") val publishedAt: String,
    val topic: String? = null,
    val importance: Int? = null,
    @SerialName("source_name") val sourceName: String,
    val summary: String? = null,
)
