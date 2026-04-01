package com.chat.app.data.local.dao

import androidx.room.*
import com.chat.app.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * 消息数据访问对象
 */
@Dao
interface MessageDao {

    // ========== 基础查询 ==========

    @Query("SELECT * FROM t_message WHERE id = :id")
    suspend fun getById(id: Long): MessageEntity?

    @Query("SELECT * FROM t_message WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<MessageEntity>

    // ========== 私聊消息 ==========

    @Query("SELECT * FROM t_message WHERE (fromId = :targetId AND toId = :currentUserId) OR (fromId = :currentUserId AND toId = :targetId) ORDER BY createTime DESC LIMIT :limit OFFSET :offset")
    suspend fun getPrivateMessages(currentUserId: Long, targetId: Long, limit: Int, offset: Int): List<MessageEntity>

    @Query("SELECT * FROM t_message WHERE (fromId = :targetId AND toId = :currentUserId) OR (fromId = :currentUserId AND toId = :targetId) ORDER BY createTime DESC")
    fun observePrivateMessages(currentUserId: Long, targetId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM t_message WHERE (fromId = :targetId AND toId = :currentUserId) OR (fromId = :currentUserId AND toId = :targetId) ORDER BY createTime DESC LIMIT 1")
    suspend fun getLastPrivateMessage(currentUserId: Long, targetId: Long): MessageEntity?

    @Query("SELECT COUNT(*) FROM t_message WHERE (fromId = :targetId AND toId = :currentUserId) OR (fromId = :currentUserId AND toId = :targetId)")
    suspend fun getPrivateMessageCount(currentUserId: Long, targetId: Long): Int

    @Query("SELECT COUNT(*) FROM t_message WHERE (fromId = :targetId AND toId = :currentUserId) OR (fromId = :currentUserId AND toId = :targetId)")
    fun observePrivateMessageCount(currentUserId: Long, targetId: Long): Flow<Int>

    // ========== 群聊消息 ==========

    @Query("SELECT * FROM t_message WHERE toId = :groupId AND chatType = 2 ORDER BY createTime DESC LIMIT :limit OFFSET :offset")
    suspend fun getGroupMessages(groupId: Long, limit: Int, offset: Int): List<MessageEntity>

    @Query("SELECT * FROM t_message WHERE toId = :groupId AND chatType = 2 ORDER BY createTime DESC")
    fun observeGroupMessages(groupId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM t_message WHERE toId = :groupId AND chatType = 2 ORDER BY createTime DESC LIMIT 1")
    suspend fun getLastGroupMessage(groupId: Long): MessageEntity?

    // ========== 未读消息 ==========

    @Query("SELECT COUNT(*) FROM t_message WHERE toId = :currentUserId AND fromId = :targetId AND isRead = 0")
    suspend fun getUnreadCount(currentUserId: Long, targetId: Long): Int

    @Query("SELECT COUNT(*) FROM t_message WHERE toId = :currentUserId AND fromId = :targetId AND isRead = 0")
    fun observeUnreadCount(currentUserId: Long, targetId: Long): Flow<Int>

    @Query("UPDATE t_message SET isRead = 1 WHERE toId = :currentUserId AND fromId = :targetId AND isRead = 0")
    suspend fun markAllAsRead(currentUserId: Long, targetId: Long)

    // ========== 插入操作 ==========

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: MessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)

    @Update
    suspend fun update(message: MessageEntity)

    // ========== 状态更新 ==========

    @Query("UPDATE t_message SET status = 1 WHERE id = :id")
    suspend fun markAsRecalled(id: Long)

    @Query("UPDATE t_message SET sendStatus = :status WHERE id = :id")
    suspend fun updateSendStatus(id: Long, status: Int)

    @Query("UPDATE t_message SET isRead = 1 WHERE id IN (:ids)")
    suspend fun markAsReadByIds(ids: List<Long>)

    // ========== 删除操作 ==========

    @Delete
    suspend fun delete(message: MessageEntity)

    @Query("DELETE FROM t_message WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM t_message WHERE (fromId = :currentUserId AND toId = :targetId) OR (fromId = :targetId AND toId = :currentUserId)")
    suspend fun deletePrivateMessages(currentUserId: Long, targetId: Long)

    @Query("DELETE FROM t_message WHERE toId = :groupId AND chatType = 2")
    suspend fun deleteGroupMessages(groupId: Long)

    @Query("DELETE FROM t_message WHERE createTime < :timestamp")
    suspend fun deleteOldMessages(timestamp: Long): Int

    @Query("DELETE FROM t_message")
    suspend fun deleteAll()

    // ========== 事务操作 ==========

    @Transaction
    suspend fun insertWithConversationUpdate(
        message: MessageEntity,
        updateConversation: suspend () -> Unit
    ) {
        insert(message)
        updateConversation()
    }

    @Transaction
    suspend fun markRecalledAndUpdateConversation(
        messageId: Long,
        updateConversation: suspend () -> Unit
    ) {
        markAsRecalled(messageId)
        updateConversation()
    }
}
