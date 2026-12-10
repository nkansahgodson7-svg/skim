package com.godson.skim.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedItemDao {
    @Query("SELECT * FROM saved_item ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<SavedItemEntity>>

    @Query("SELECT id FROM saved_item")
    fun observeIds(): Flow<List<String>>

    @Query("SELECT * FROM saved_item WHERE id = :id")
    fun observeById(id: String): Flow<SavedItemEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_item WHERE id = :id)")
    suspend fun exists(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SavedItemEntity)

    @Query("DELETE FROM saved_item WHERE id = :id")
    suspend fun delete(id: String)
}
