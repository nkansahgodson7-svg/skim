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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(items: List<FeedItemEntity>)
}
