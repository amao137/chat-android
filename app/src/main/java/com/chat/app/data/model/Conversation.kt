package com.chat.app.data.model

import kotlinx.serialization.Serializable

/**
 * 会话数据模型
 */
@Serializable
data class Conversation(
    val id: Long,
    val userId: Long,
    val targetId: Long,
    val chatType: Int,
    val lastMsgId: Long? = null,
    val unreadCount: Int,
    val isTop: Boolean,
    val updateTime: Long,
    // 扩展字段
    val targetInfo: UserInfo? = null,
    val lastMessage: Message? = null
) {
    companion object {
        const val CHAT_TYPE_PRIVATE = 1
        const val CHAT_TYPE_GROUP = 2
    }

    fun hasUnread(): Boolean = unreadCount > 0

    fun isPrivateChat(): Boolean = chatType == CHAT_TYPE_PRIVATE
}