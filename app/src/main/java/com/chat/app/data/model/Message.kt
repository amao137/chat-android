package com.chat.app.data.model

import kotlinx.serialization.Serializable

/**
 * 消息数据模型
 */
@Serializable
data class Message(
    val id: Long,
    val seqId: Long,
    val fromId: Long,
    val toId: Long,
    val chatType: Int,
    val msgType: Int,
    val content: String,
    val extra: String? = null,
    val status: Int,
    val createTime: Long
) {
    companion object {
        // 聊天类型
        const val CHAT_TYPE_PRIVATE = 1  // 单聊
        const val CHAT_TYPE_GROUP = 2    // 群聊

        // 消息类型
        const val MSG_TYPE_TEXT = 1      // 文本
        const val MSG_TYPE_IMAGE = 2     // 图片
        const val MSG_TYPE_FILE = 3      // 文件
        const val MSG_TYPE_VOICE = 4     // 语音
        const val MSG_TYPE_VIDEO = 5     // 视频

        // 消息状态
        const val STATUS_NORMAL = 0      // 正常
        const val STATUS_RECALLED = 1    // 已撤回
    }

    fun isPrivateChat(): Boolean = chatType == CHAT_TYPE_PRIVATE
    fun isGroupChat(): Boolean = chatType == CHAT_TYPE_GROUP
    fun isText(): Boolean = msgType == MSG_TYPE_TEXT
    fun isImage(): Boolean = msgType == MSG_TYPE_IMAGE
    fun isRecalled(): Boolean = status == STATUS_RECALLED
}