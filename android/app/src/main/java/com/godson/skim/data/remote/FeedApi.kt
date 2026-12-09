package com.godson.skim.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface FeedApi {
    /** [before] is a `published_at` cursor, sent as `lt.<value>` for the next page. */
    @GET("feed")
    suspend fun feed(
        @Query("order") order: String = "published_at.desc",
        @Query("limit") limit: Int = 20,
        @Query("published_at") before: String? = null,
        @Query("topic") topic: String? = null,
        @Query("kind") kind: String? = null,
    ): List<FeedItemDto>
}
