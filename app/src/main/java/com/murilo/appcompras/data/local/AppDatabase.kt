package com.murilo.appcompras.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.murilo.appcompras.data.local.dao.*
import com.murilo.appcompras.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        GroupEntity::class,
        ShoppingListEntity::class,
        ListItemEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun groupDao(): GroupDao
    abstract fun shoppingListDao(): ShoppingListDao
    abstract fun listItemDao(): ListItemDao
    abstract fun chatMessageDao(): ChatMessageDao
}
