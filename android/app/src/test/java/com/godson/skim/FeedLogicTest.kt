package com.godson.skim

import com.godson.skim.data.FeedRepository
import com.godson.skim.data.FetchResult
import com.godson.skim.data.local.FeedItemDao
import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.data.remote.FeedApi
import com.godson.skim.data.remote.FeedItemDto
import com.godson.skim.ui.digest.DigestUiState
import com.godson.skim.ui.digest.FetchState
import com.godson.skim.ui.digest.digestState
import java.io.IOException
import java.net.UnknownHostException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class FeedLogicTest {
    private fun entity(id: String = "a") = FeedItemEntity(id, "article", "u", "t", null, null, 0, null, null, "s", null)

    private fun dto(i: Int) = FeedItemDto("id$i", "article", "u", "t", publishedAt = "2026-01-01T00:00:00Z", sourceName = "s")

    private class FakeApi(val rows: List<FeedItemDto> = emptyList(), val fail: Throwable? = null) : FeedApi {
        var last: Triple<String?, String?, String?>? = null
        override suspend fun feed(order: String, limit: Int, before: String?, topic: String?, kind: String?): List<FeedItemDto> {
            last = Triple(before, topic, kind)
            fail?.let { throw it }
            return rows
        }
    }

    private class FakeDao(val oldest: Long? = null) : FeedItemDao() {
        var saved = 0
        var deleted = 0
        var deletedKind: String? = null
        override fun observeAll(): Flow<List<FeedItemEntity>> = emptyFlow()
        override fun observe(kind: String, topic: String?): Flow<List<FeedItemEntity>> = emptyFlow()
        override suspend fun oldestPublishedAt(kind: String, topic: String?) = oldest
        override fun observeById(id: String): Flow<FeedItemEntity?> = emptyFlow()
        override suspend fun upsert(items: List<FeedItemEntity>) { saved += items.size }
        override suspend fun deleteFeed(kind: String, topic: String?) {
            deleted++
            deletedKind = kind
        }
    }

    @Test
    fun cursorIsIsoInstant() {
        assertEquals("2026-01-01T00:00:00Z", FeedRepository.cursorOf(1767225600000L))
    }

    @Test
    fun classifiesErrors() {
        assertEquals(FetchResult.Offline, FeedRepository.classify(UnknownHostException()))
        assertEquals(FetchResult.Offline, FeedRepository.classify(IOException()))
        val http = HttpException(Response.error<Any>(500, "".toResponseBody()))
        assertEquals(FetchResult.ServerError, FeedRepository.classify(http))
        assertEquals(FetchResult.ServerError, FeedRepository.classify(IllegalStateException()))
    }

    @Test
    fun loadMoreSendsPrefixedParamsAndDetectsEnd() = runBlocking {
        val api = FakeApi(rows = List(3) { dto(it) })
        val dao = FakeDao(oldest = 1767225600000L)
        val r = FeedRepository(api, dao).loadMore("dev")
        assertEquals(FetchResult.Success(endReached = true), r)
        assertEquals(Triple<String?, String?, String?>("lt.2026-01-01T00:00:00Z", "eq.dev", "eq.article"), api.last)
        assertEquals(3, dao.saved)
    }

    @Test
    fun fullPageIsNotEnd() = runBlocking {
        val r = FeedRepository(FakeApi(rows = List(20) { dto(it) }), FakeDao()).refresh(null)
        assertEquals(FetchResult.Success(endReached = false), r)
    }

    @Test
    fun refreshReplacesCacheButFailedRefreshAndLoadMoreKeepIt() = runBlocking {
        val dao = FakeDao(oldest = 1767225600000L)
        FeedRepository(FakeApi(rows = List(2) { dto(it) }), dao).refresh(null)
        assertEquals(1, dao.deleted)
        assertEquals(2, dao.saved)

        FeedRepository(FakeApi(fail = java.io.IOException()), dao).refresh(null)
        FeedRepository(FakeApi(rows = List(2) { dto(it) }), dao).loadMore(null)
        assertEquals(1, dao.deleted)
    }

    @Test
    fun videoRepositoryRequestsAndReplacesOnlyVideos() = runBlocking {
        val api = FakeApi(rows = List(2) { dto(it) })
        val dao = FakeDao()
        FeedRepository(api, dao, kind = "video").refresh(null)
        assertEquals("eq.video", api.last?.third)
        assertEquals("video", dao.deletedKind)
    }

    @Test
    fun stateMapping() {
        val none = emptyList<FeedItemEntity>()
        assertTrue(digestState(null, none, FetchState()) is DigestUiState.Loading)
        assertTrue(digestState(null, none, FetchState(attempted = true, refreshing = true)) is DigestUiState.Loading)
        assertTrue(digestState(null, none, FetchState(attempted = true)) is DigestUiState.Empty)
        assertEquals(
            DigestUiState.Error(null, offline = true),
            digestState(null, none, FetchState(attempted = true, failure = FetchResult.Offline)),
        )
        assertEquals(
            DigestUiState.Error(null, offline = false),
            digestState(null, none, FetchState(attempted = true, failure = FetchResult.ServerError)),
        )
        val offline = digestState(null, listOf(entity()), FetchState(attempted = true, failure = FetchResult.Offline, lastUpdatedMillis = 5))
        assertTrue((offline as DigestUiState.Content).isOffline && offline.lastUpdatedMillis == 5L)
        val server = digestState(null, listOf(entity()), FetchState(attempted = true, failure = FetchResult.ServerError))
        assertTrue(!(server as DigestUiState.Content).isOffline)
    }
}
