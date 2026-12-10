package com.godson.skim.data

import com.godson.skim.data.local.FeedItemDao
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.data.local.toEntity
import com.godson.skim.data.remote.FeedApi
import java.io.IOException
import java.time.Instant
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow

sealed interface FetchResult {
    data class Success(val endReached: Boolean) : FetchResult
    /** No connectivity (IOException, including UnknownHostException). */
    data object Offline : FetchResult
    /** HTTP error or anything else unexpected. */
    data object ServerError : FetchResult
}

/** [kind] is `article` (Digest) or `video` (Videos); each kind has its own cache in feed_item. */
class FeedRepository(
    private val api: FeedApi,
    private val dao: FeedItemDao,
    private val kind: String = "article",
) {
    fun observeFeed(topic: String?): Flow<List<FeedItemEntity>> = dao.observe(kind, topic)

    fun observeItem(id: String): Flow<FeedItemEntity?> = dao.observeById(id)

    suspend fun refresh(topic: String?): FetchResult = fetch(topic, before = null, replace = true)

    suspend fun loadMore(topic: String?): FetchResult {
        val oldest = dao.oldestPublishedAt(kind, topic) ?: return refresh(topic)
        return fetch(topic, before = cursorOf(oldest), replace = false)
    }

    private suspend fun fetch(topic: String?, before: String?, replace: Boolean): FetchResult = try {
        val rows = api.feed(
            before = before?.let { "lt.$it" },
            topic = topic?.let { "eq.$it" },
            kind = "eq.$kind",
            limit = PAGE_SIZE,
        )
        val entities = rows.map { it.toEntity() }
        // A successful refresh swaps the list for the newest page; a failed one (above) keeps the cache.
        if (replace) dao.replaceFeed(kind, topic, entities) else dao.upsert(entities)
        FetchResult.Success(endReached = rows.size < PAGE_SIZE)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        classify(e)
    }

    companion object {
        const val PAGE_SIZE = 20

        fun cursorOf(epochMillis: Long): String = Instant.ofEpochMilli(epochMillis).toString()

        fun classify(e: Throwable): FetchResult =
            if (e is IOException) FetchResult.Offline else FetchResult.ServerError
    }
}
