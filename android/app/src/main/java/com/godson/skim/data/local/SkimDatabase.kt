package com.godson.skim.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [FeedItemEntity::class, SavedItemEntity::class], version = 2, exportSchema = false)
abstract class SkimDatabase : RoomDatabase() {
    abstract fun feedItemDao(): FeedItemDao
    abstract fun savedItemDao(): SavedItemDao
}

/** Adds saved_item. Must match the table Room generates for [SavedItemEntity] exactly. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `saved_item` (`id` TEXT NOT NULL, `kind` TEXT NOT NULL, " +
                "`url` TEXT NOT NULL, `title` TEXT NOT NULL, `imageUrl` TEXT, `durationSeconds` INTEGER, " +
                "`publishedAt` INTEGER NOT NULL, `topic` TEXT, `sourceName` TEXT NOT NULL, `summary` TEXT, " +
                "`savedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        )
    }
}
