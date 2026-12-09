package com.godson.skim.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedItemDao {
    @Query("SELECT * FROM feed_item ORDER BY publishedAt DESC")
    fun observeAll(): Flow<List<FeedItemEntity>>

    @Query(
        "SELECT * FROM feed_item WHERE kind = :kind AND (:topic IS NULL OR topic = :topic) ORDER BY publishedAt DESC",
    )
    fun observe(kind: String, topic: String?): Flow<List<FeedItemEntity>>

    @Query("SELECT MIN(publishedAt) FROM feed_item WHERE kind = :kind AND (:topic IS NULL OR topic = :topic)")
    suspend fun oldestPublishedAt(kind: String, topic: String?): Long?

    @Query("SELECT * FROM feed_item WHERE id = :id")
    fun observeById(id: String): Flow<FeedItemEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(items: List<FeedItemEntity>)
}
