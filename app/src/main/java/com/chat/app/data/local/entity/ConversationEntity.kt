package com.chat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 会话实体
 */
@Entity(tableName = "t_conversation")
data class ConversationEntity(
    @PrimaryKey
    val id: Long,
    val userId: Long,           // 当前用户ID
    val targetId: Long,         // 对方ID/群组ID
    val chatType: Int,          // 1单聊 2群聊
    val targetName: String?,    // 对方名称（冗余）
    val targetAvatar: String?,  // 对方头像（冗余）
    val lastMsgId: Long? = null,// 最后一条消息ID
    val lastMsgContent: String?,// 最后一条消息内容
    val lastMsgTime: Long?,     // 最后一条消息时间
    val lastMsgType: Int?,      // 最后一条消息类型
    val unreadCount: Int = 0,   // 未读数
    val isTop: Boolean = false, // 是否置顶
    val isMute: Boolean = false,// 是否免打扰
    val updateTime: Long = System.currentTimeMillis()
) {
    companion object {
        const val CHAT_TYPE_PRIVATE = 1
        const val CHAT_TYPE_GROUP = 2
    }
    
    // ========== 便捷方法 ==========
    
    fun isPrivateChat(): Boolean = chatType == CHAT_TYPE_PRIVATE
    fun isGroupChat(): Boolean = chatType == CHAT_TYPE_GROUP
    fun hasUnread(): Boolean = unreadCount > 0
    fun isPinned(): Boolean = isTop
}
