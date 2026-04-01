package com.chat.app.data.repository

import com.chat.app.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * 消息仓库接口
 */
interface MessageRepository {
    
    // ========== 基础操作 ==========
    
    suspend fun getMessage(id: Long): MessageEntity?
    
    suspend fun getMessagesByIds(ids: List<Long>): List<MessageEntity>
    
    // ========== 私聊消息 ==========
    
    suspend fun getPrivateMessages(
        currentUserId: Long, 
        targetId: Long, 
        limit: Int = 50, 
        offset: Int = 0
    ): List<MessageEntity>
    
    fun observePrivateMessages(currentUserId: Long, targetId: Long): Flow<List<MessageEntity>>
    
    suspend fun getLastPrivateMessage(currentUserId: Long, targetId: Long): MessageEntity?
    
    suspend fun getPrivateMessageCount(currentUserId: Long, targetId: Long): Int
    
    fun observePrivateMessageCount(currentUserId: Long, targetId: Long): Flow<Int>
    
    // ========== 群聊消息 ==========
    
    suspend fun getGroupMessages(
        groupId: Long, 
        limit: Int = 50, 
        offset: Int = 0
    ): List<MessageEntity>
    
    fun observeGroupMessages(groupId: Long): Flow<List<MessageEntity>>
    
    suspend fun getLastGroupMessage(groupId: Long): MessageEntity?
    
    // ========== 未读消息 ==========
    
    suspend fun getUnreadCount(currentUserId: Long, targetId: Long): Int
    
    fun observeUnreadCount(currentUserId: Long, targetId: Long): Flow<Int>
    
    suspend fun markAllAsRead(currentUserId: Long, targetId: Long)
    
    suspend fun markAsReadByIds(ids: List<Long>)
    
    // ========== 保存操作 ==========
    
    suspend fun saveMessage(message: MessageEntity): Long
    
    suspend fun saveMessages(messages: List<MessageEntity>)
    
    suspend fun updateMessage(message: MessageEntity)
    
    // ========== 状态更新 ==========
    
    suspend fun markAsRecalled(id: Long)
    
    suspend fun updateSendStatus(id: Long, status: Int)
    
    // ========== 删除操作 ==========
    
    suspend fun deleteMessage(id: Long)
    
    suspend fun deletePrivateMessages(currentUserId: Long, targetId: Long)
    
    suspend fun deleteGroupMessages(groupId: Long)
    
    suspend fun deleteOldMessages(beforeTimestamp: Long): Int
    
    suspend fun deleteAllMessages()
}

/**
 * 消息仓库实现
 */
class MessageRepositoryImpl(
    private val messageDao: com.chat.app.data.local.dao.MessageDao
) : MessageRepository {
    
    // ========== 基础操作 ==========
    
    override suspend fun getMessage(id: Long): MessageEntity? {
        return messageDao.getById(id)
    }
    
    override suspend fun getMessagesByIds(ids: List<Long>): List<MessageEntity> {
        return messageDao.getByIds(ids)
    }
    
    // ========== 私聊消息 ==========
    
    override suspend fun getPrivateMessages(
        currentUserId: Long, 
        targetId: Long, 
        limit: Int, 
        offset: Int
    ): List<MessageEntity> {
        return messageDao.getPrivateMessages(currentUserId, targetId, limit, offset)
    }
    
    override fun observePrivateMessages(currentUserId: Long, targetId: Long): Flow<List<MessageEntity>> {
        return messageDao.observePrivateMessages(currentUserId, targetId)
    }
    
    override suspend fun getLastPrivateMessage(currentUserId: Long, targetId: Long): MessageEntity? {
        return messageDao.getLastPrivateMessage(currentUserId, targetId)
    }
    
    override suspend fun getPrivateMessageCount(currentUserId: Long, targetId: Long): Int {
        return messageDao.getPrivateMessageCount(currentUserId, targetId)
    }
    
    override fun observePrivateMessageCount(currentUserId: Long, targetId: Long): Flow<Int> {
        return messageDao.observePrivateMessageCount(currentUserId, targetId)
    }
    
    // ========== 群聊消息 ==========
    
    override suspend fun getGroupMessages(groupId: Long, limit: Int, offset: Int): List<MessageEntity> {
        return messageDao.getGroupMessages(groupId, limit, offset)
    }
    
    override fun observeGroupMessages(groupId: Long): Flow<List<MessageEntity>> {
        return messageDao.observeGroupMessages(groupId)
    }
    
    override suspend fun getLastGroupMessage(groupId: Long): MessageEntity? {
        return messageDao.getLastGroupMessage(groupId)
    }
    
    // ========== 未读消息 ==========
    
    override suspend fun getUnreadCount(currentUserId: Long, targetId: Long): Int {
        return messageDao.getUnreadCount(currentUserId, targetId)
    }
    
    override fun observeUnreadCount(currentUserId: Long, targetId: Long): Flow<Int> {
        return messageDao.observeUnreadCount(currentUserId, targetId)
    }
    
    override suspend fun markAllAsRead(currentUserId: Long, targetId: Long) {
        messageDao.markAllAsRead(currentUserId, targetId)
    }
    
    override suspend fun markAsReadByIds(ids: List<Long>) {
        messageDao.markAsReadByIds(ids)
    }
    
    // ========== 保存操作 ==========
    
    override suspend fun saveMessage(message: MessageEntity): Long {
        return messageDao.insert(message)
    }
    
    override suspend fun saveMessages(messages: List<MessageEntity>) {
        messageDao.insertAll(messages)
    }
    
    override suspend fun updateMessage(message: MessageEntity) {
        messageDao.update(message)
    }
    
    // ========== 状态更新 ==========
    
    override suspend fun markAsRecalled(id: Long) {
        messageDao.markAsRecalled(id)
    }
    
    override suspend fun updateSendStatus(id: Long, status: Int) {
        messageDao.updateSendStatus(id, status)
    }
    
    // ========== 删除操作 ==========
    
    override suspend fun deleteMessage(id: Long) {
        messageDao.deleteById(id)
    }
    
    override suspend fun deletePrivateMessages(currentUserId: Long, targetId: Long) {
        messageDao.deletePrivateMessages(currentUserId, targetId)
    }
    
    override suspend fun deleteGroupMessages(groupId: Long) {
        messageDao.deleteGroupMessages(groupId)
    }
    
    override suspend fun deleteOldMessages(beforeTimestamp: Long): Int {
        return messageDao.deleteOldMessages(beforeTimestamp)
    }
    
    override suspend fun deleteAllMessages() {
        messageDao.deleteAll()
    }
}
