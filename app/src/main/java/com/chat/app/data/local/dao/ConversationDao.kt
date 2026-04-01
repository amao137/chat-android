package com.chat.app.data.local.dao

import androidx.room.*
import com.chat.app.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

/**
 * 会话数据访问对象
 */
@Dao
interface ConversationDao {

    // ========== 基础查询 ==========

    @Query("SELECT * FROM t_conversation WHERE id = :id")
    suspend fun getById(id: Long): ConversationEntity?

    @Query("SELECT * FROM t_conversation WHERE userId = :userId AND targetId = :targetId AND chatType = :chatType LIMIT 1")
    suspend fun getByTarget(userId: Long, targetId: Long, chatType: Int): ConversationEntity?

    @Query("SELECT * FROM t_conversation WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<ConversationEntity>

    // ========== 会话列表 ==========

    @Query("SELECT * FROM t_conversation WHERE userId = :userId ORDER BY isTop DESC, updateTime DESC")
    suspend fun getByUserId(userId: Long): List<ConversationEntity>

    @Query("SELECT * FROM t_conversation WHERE userId = :userId ORDER BY isTop DESC, updateTime DESC")
    fun observeByUserId(userId: Long): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM t_conversation WHERE userId = :userId AND isTop = 1 ORDER BY updateTime DESC")
    suspend fun getTopConversations(userId: Long): List<ConversationEntity>

    @Query("SELECT * FROM t_conversation WHERE userId = :userId AND isTop = 1 ORDER BY updateTime DESC")
    fun observeTopConversations(userId: Long): Flow<List<ConversationEntity>>

    // ========== 未读计数 ==========

    @Query("SELECT SUM(unreadCount) FROM t_conversation WHERE userId = :userId")
    suspend fun getTotalUnreadCount(userId: Long): Int

    @Query("SELECT SUM(unreadCount) FROM t_conversation WHERE userId = :userId")
    fun observeTotalUnreadCount(userId: Long): Flow<Int>

    @Query("SELECT * FROM t_conversation WHERE userId = :userId AND unreadCount > 0 ORDER BY updateTime DESC")
    suspend fun getUnreadConversations(userId: Long): List<ConversationEntity>

    @Query("SELECT * FROM t_conversation WHERE userId = :userId AND unreadCount > 0 ORDER BY updateTime DESC")
    fun observeUnreadConversations(userId: Long): Flow<List<ConversationEntity>>

    @Query("SELECT COUNT(*) FROM t_conversation WHERE userId = :userId AND unreadCount > 0")
    suspend fun getUnreadConversationCount(userId: Long): Int

    @Query("SELECT COUNT(*) FROM t_conversation WHERE userId = :userId AND unreadCount > 0")
    fun observeUnreadConversationCount(userId: Long): Flow<Int>

    // ========== 插入操作 ==========

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conversation: ConversationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(conversations: List<ConversationEntity>)

    @Update
    suspend fun update(conversation: ConversationEntity)

    // ========== 状态更新 ==========

    @Query("UPDATE t_conversation SET unreadCount = 0 WHERE id = :id")
    suspend fun clearUnread(id: Long)

    @Query("UPDATE t_conversation SET unreadCount = 0 WHERE userId = :userId")
    suspend fun clearAllUnread(userId: Long)

    @Query("UPDATE t_conversation SET unreadCount = unreadCount + 1 WHERE id = :id")
    suspend fun increaseUnread(id: Long)

    @Query("UPDATE t_conversation SET unreadCount = :count WHERE id = :id")
    suspend fun setUnreadCount(id: Long, count: Int)

    @Query("UPDATE t_conversation SET isTop = :isTop WHERE id = :id")
    suspend fun setTop(id: Long, isTop: Boolean)

    @Query("UPDATE t_conversation SET isMute = :isMute WHERE id = :id")
    suspend fun setMute(id: Long, isMute: Boolean)

    @Query("UPDATE t_conversation SET lastMsgId = :lastMsgId, lastMsgContent = :lastMsgContent, lastMsgTime = :lastMsgTime, updateTime = :updateTime WHERE id = :id")
    suspend fun updateLastMessage(id: Long, lastMsgId: Long?, lastMsgContent: String?, lastMsgTime: Long?, updateTime: Long)

    // ========== 删除操作 ==========

    @Delete
    suspend fun delete(conversation: ConversationEntity)

    @Query("DELETE FROM t_conversation WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM t_conversation WHERE userId = :userId")
    suspend fun deleteByUserId(userId: Long)

    // ========== 事务操作 ==========

    @Transaction
    suspend fun insertOrUpdate(conversation: ConversationEntity) {
        val existing = getByTarget(conversation.userId, conversation.targetId, conversation.chatType)
        if (existing != null) {
            update(conversation.copy(id = existing.id))
        } else {
            insert(conversation)
        }
    }

    @Transaction
    suspend fun clearUnreadAndUpdateTime(id: Long, updateTime: Long) {
        clearUnread(id)
        update(ConversationEntity(id = id, updateTime = updateTime))
    }
}
