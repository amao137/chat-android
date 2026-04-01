package com.chat.app.data.repository

import com.chat.app.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

/**
 * 会话仓库接口
 */
interface ConversationRepository {
    
    // ========== 基础查询 ==========
    
    suspend fun getConversation(id: Long): ConversationEntity?
    
    suspend fun getConversationByTarget(userId: Long, targetId: Long, chatType: Int): ConversationEntity?
    
    suspend fun getConversationsByIds(ids: List<Long>): List<ConversationEntity>
    
    // ========== 会话列表 ==========
    
    suspend fun getConversations(userId: Long): List<ConversationEntity>
    
    fun observeConversations(userId: Long): Flow<List<ConversationEntity>>
    
    suspend fun getTopConversations(userId: Long): List<ConversationEntity>
    
    fun observeTopConversations(userId: Long): Flow<List<ConversationEntity>>
    
    // ========== 未读消息管理 ==========
    
    suspend fun getTotalUnreadCount(userId: Long): Int
    
    fun observeTotalUnreadCount(userId: Long): Flow<Int>
    
    suspend fun getUnreadConversations(userId: Long): List<ConversationEntity>
    
    fun observeUnreadConversations(userId: Long): Flow<List<ConversationEntity>>
    
    suspend fun getUnreadConversationCount(userId: Long): Int
    
    fun observeUnreadConversationCount(userId: Long): Flow<Int>
    
    // ========== 保存操作 ==========
    
    suspend fun saveConversation(conversation: ConversationEntity): Long
    
    suspend fun saveConversations(conversations: List<ConversationEntity>)
    
    suspend fun updateConversation(conversation: ConversationEntity)
    
    suspend fun insertOrUpdate(conversation: ConversationEntity)
    
    // ========== 未读计数操作 ==========
    
    suspend fun clearUnread(id: Long)
    
    suspend fun clearAllUnread(userId: Long)
    
    suspend fun increaseUnread(id: Long)
    
    suspend fun setUnreadCount(id: Long, count: Int)
    
    // ========== 会话设置 ==========
    
    suspend fun setTop(id: Long, isTop: Boolean)
    
    suspend fun setMute(id: Long, isMute: Boolean)
    
    suspend fun updateLastMessage(
        id: Long, 
        lastMsgId: Long?, 
        lastMsgContent: String?, 
        lastMsgTime: Long?, 
        updateTime: Long
    )
    
    // ========== 删除操作 ==========
    
    suspend fun deleteConversation(id: Long)
    
    suspend fun deleteAllConversations(userId: Long)
}

/**
 * 会话仓库实现
 */
class ConversationRepositoryImpl(
    private val conversationDao: com.chat.app.data.local.dao.ConversationDao
) : ConversationRepository {
    
    // ========== 基础查询 ==========
    
    override suspend fun getConversation(id: Long): ConversationEntity? {
        return conversationDao.getById(id)
    }
    
    override suspend fun getConversationByTarget(userId: Long, targetId: Long, chatType: Int): ConversationEntity? {
        return conversationDao.getByTarget(userId, targetId, chatType)
    }
    
    override suspend fun getConversationsByIds(ids: List<Long>): List<ConversationEntity> {
        return conversationDao.getByIds(ids)
    }
    
    // ========== 会话列表 ==========
    
    override suspend fun getConversations(userId: Long): List<ConversationEntity> {
        return conversationDao.getByUserId(userId)
    }
    
    override fun observeConversations(userId: Long): Flow<List<ConversationEntity>> {
        return conversationDao.observeByUserId(userId)
    }
    
    override suspend fun getTopConversations(userId: Long): List<ConversationEntity> {
        return conversationDao.getTopConversations(userId)
    }
    
    override fun observeTopConversations(userId: Long): Flow<List<ConversationEntity>> {
        return conversationDao.observeTopConversations(userId)
    }
    
    // ========== 未读消息管理 ==========
    
    override suspend fun getTotalUnreadCount(userId: Long): Int {
        return conversationDao.getTotalUnreadCount(userId) ?: 0
    }
    
    override fun observeTotalUnreadCount(userId: Long): Flow<Int> {
        return conversationDao.observeTotalUnreadCount(userId)
    }
    
    override suspend fun getUnreadConversations(userId: Long): List<ConversationEntity> {
        return conversationDao.getUnreadConversations(userId)
    }
    
    override fun observeUnreadConversations(userId: Long): Flow<List<ConversationEntity>> {
        return conversationDao.observeUnreadConversations(userId)
    }
    
    override suspend fun getUnreadConversationCount(userId: Long): Int {
        return conversationDao.getUnreadConversationCount(userId)
    }
    
    override fun observeUnreadConversationCount(userId: Long): Flow<Int> {
        return conversationDao.observeUnreadConversationCount(userId)
    }
    
    // ========== 保存操作 ==========
    
    override suspend fun saveConversation(conversation: ConversationEntity): Long {
        return conversationDao.insert(conversation)
    }
    
    override suspend fun saveConversations(conversations: List<ConversationEntity>) {
        conversationDao.insertAll(conversations)
    }
    
    override suspend fun updateConversation(conversation: ConversationEntity) {
        conversationDao.update(conversation)
    }
    
    override suspend fun insertOrUpdate(conversation: ConversationEntity) {
        conversationDao.insertOrUpdate(conversation)
    }
    
    // ========== 未读计数操作 ==========
    
    override suspend fun clearUnread(id: Long) {
        conversationDao.clearUnread(id)
    }
    
    override suspend fun clearAllUnread(userId: Long) {
        conversationDao.clearAllUnread(userId)
    }
    
    override suspend fun increaseUnread(id: Long) {
        conversationDao.increaseUnread(id)
    }
    
    override suspend fun setUnreadCount(id: Long, count: Int) {
        conversationDao.setUnreadCount(id, count)
    }
    
    // ========== 会话设置 ==========
    
    override suspend fun setTop(id: Long, isTop: Boolean) {
        conversationDao.setTop(id, isTop)
    }
    
    override suspend fun setMute(id: Long, isMute: Boolean) {
        conversationDao.setMute(id, isMute)
    }
    
    override suspend fun updateLastMessage(
        id: Long, 
        lastMsgId: Long?, 
        lastMsgContent: String?, 
        lastMsgTime: Long?, 
        updateTime: Long
    ) {
        conversationDao.updateLastMessage(id, lastMsgId, lastMsgContent, lastMsgTime, updateTime)
    }
    
    // ========== 删除操作 ==========
    
    override suspend fun deleteConversation(id: Long) {
        conversationDao.deleteById(id)
    }
    
    override suspend fun deleteAllConversations(userId: Long) {
        conversationDao.deleteByUserId(userId)
    }
}
