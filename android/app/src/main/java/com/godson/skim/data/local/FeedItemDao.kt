package com.godson.skim.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class FeedItemDao {
    @Query("SELECT * FROM feed_item ORDER BY publishedAt DESC")
    abstract fun observeAll(): Flow<List<FeedItemEntity>>

    @Query(
        "SELECT * FROM feed_item WHERE kind = :kind AND (:topic IS NULL OR topic = :topic) ORDER BY publishedAt DESC",
    )
    abstract fun observe(kind: String, topic: String?): Flow<List<FeedItemEntity>>

    @Query("SELECT MIN(publishedAt) FROM feed_item WHERE kind = :kind AND (:topic IS NULL OR topic = :topic)")
    abstract suspend fun oldestPublishedAt(kind: String, topic: String?): Long?

    @Query("SELECT * FROM feed_item WHERE id = :id")
    abstract fun observeById(id: String): Flow<FeedItemEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(items: List<FeedItemEntity>)

    @Query("DELETE FROM feed_item WHERE kind = :kind AND (:topic IS NULL OR topic = :topic)")
    abstract suspend fun deleteFeed(kind: String, topic: String?)

    /** Swaps the cached list for a freshly fetched first page, atomically, so the UI never shows a gap. */
    @Transaction
    open suspend fun replaceFeed(kind: String, topic: String?, items: List<FeedItemEntity>) {
        deleteFeed(kind, topic)
        upsert(items)
    }
}
