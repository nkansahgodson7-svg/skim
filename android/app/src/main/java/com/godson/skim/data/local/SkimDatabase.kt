package com.godson.skim.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// saved_item (bookmarks) arrives with M5, in a new schema version.
@Database(entities = [FeedItemEntity::class], version = 1, exportSchema = false)
abstract class SkimDatabase : RoomDatabase() {
    abstract fun feedItemDao(): FeedItemDao
}
