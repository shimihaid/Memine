package com.example.lasttime.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.lasttime.data.local.dao.ActivityDao
import com.example.lasttime.data.local.dao.CategoryDao
import com.example.lasttime.data.local.dao.KanbanTaskDao
import com.example.lasttime.data.local.entity.ActivityEntity
import com.example.lasttime.data.local.entity.ActivityHistoryEntity
import com.example.lasttime.data.local.entity.CategoryEntity
import com.example.lasttime.data.local.entity.KanbanTaskEntity

/**
 * Baú do banco de dados local com Room SQLite.
 */
@Database(
    entities = [ActivityEntity::class, ActivityHistoryEntity::class, CategoryEntity::class, KanbanTaskEntity::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class LastTimeDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    abstract fun categoryDao(): CategoryDao
    abstract fun kanbanTaskDao(): KanbanTaskDao
}
