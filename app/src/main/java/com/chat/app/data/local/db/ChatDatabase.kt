package com.chat.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.chat.app.data.local.dao.*
import com.chat.app.data.local.entity.*

/**
 * 聊天数据库
 */
@Database(
    entities = [
        UserEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        FriendEntity::class,
        FriendRequestEntity::class,
        FriendGroupEntity::class,
        GroupEntity::class,
        GroupMemberEntity::class,
        GroupRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChatDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun friendDao(): FriendDao
    abstract fun groupDao(): GroupDao
}
