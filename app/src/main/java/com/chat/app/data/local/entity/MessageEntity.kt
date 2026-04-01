package com.chat.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 消息实体
 */
@Entity(tableName = "t_message")
data class MessageEntity(
    @PrimaryKey
    val id: Long,
    val seqId: Long,            // 消息序号
    val fromId: Long,           // 发送者ID
    val toId: Long,             // 接收者ID/群组ID
    val chatType: Int,          // 1单聊 2群聊
    val msgType: Int,           // 消息类型
    val content: String,        // 消息内容
    val extra: String?,         // 扩展信息JSON
    val status: Int = 0,        // 消息状态 0正常 1撤回
    val sendStatus: Int = 0,    // 发送状态 0发送中 1成功 2失败
    val isRead: Boolean = false,// 是否已读
    val createTime: Long        // 创建时间
) {
    companion object {
        // 发送状态
        const val SEND_STATUS_SENDING = 0
        const val SEND_STATUS_SUCCESS = 1
        const val SEND_STATUS_FAILED = 2
        
        // 消息状态
        const val STATUS_NORMAL = 0
        const val STATUS_RECALLED = 1
        
        // 消息类型
        const val MSG_TYPE_TEXT = 1
        const val MSG_TYPE_IMAGE = 2
        const val MSG_TYPE_FILE = 3
        const val MSG_TYPE_VOICE = 4
        const val MSG_TYPE_VIDEO = 5
        const val MSG_TYPE_RED_PACKET = 6  // 红包消息
        
        // 聊天类型
        const val CHAT_TYPE_PRIVATE = 1
        const val CHAT_TYPE_GROUP = 2
    }
    
    // ========== 便捷方法 ==========
    
    fun isPrivateChat(): Boolean = chatType == CHAT_TYPE_PRIVATE
    fun isGroupChat(): Boolean = chatType == CHAT_TYPE_GROUP
    fun isText(): Boolean = msgType == MSG_TYPE_TEXT
    fun isImage(): Boolean = msgType == MSG_TYPE_IMAGE
    fun isRecalled(): Boolean = status == STATUS_RECALLED
    fun isSendSuccess(): Boolean = sendStatus == SEND_STATUS_SUCCESS
    fun isSendFailed(): Boolean = sendStatus == SEND_STATUS_FAILED
}
