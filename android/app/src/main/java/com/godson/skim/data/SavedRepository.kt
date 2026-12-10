package com.godson.skim.data

import com.godson.skim.data.local.FeedItemEntity
import com.godson.skim.data.local.SavedItemDao
import com.godson.skim.data.local.SavedItemEntity
import com.godson.skim.data.local.toSaved
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavedRepository(private val dao: SavedItemDao) {
    fun observeAll(): Flow<List<SavedItemEntity>> = dao.observeAll()

    fun observeIds(): Flow<Set<String>> = dao.observeIds().map { it.toSet() }

    fun observeItem(id: String): Flow<SavedItemEntity?> = dao.observeById(id)

    suspend fun toggle(item: FeedItemEntity, now: Long = System.currentTimeMillis()) {
        if (dao.exists(item.id)) dao.delete(item.id) else dao.insert(item.toSaved(now))
    }
}
