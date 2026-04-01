package com.chat.app.ui.message

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chat.app.common.base.BaseViewModel
import com.chat.app.common.network.NetworkResult
import com.chat.app.data.local.entity.MessageEntity
import com.chat.app.data.repository.ConversationRepository
import com.chat.app.data.repository.MessageRepository
import com.chat.app.manager.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.*
import javax.inject.Inject

/**
 * 聊天ViewModel
 */
@HiltViewModel
class ChatViewModel @Inject constructor(
    application: Application,
    private val messageRepository: MessageRepository,
    private val conversationRepository: ConversationRepository,
    private val userManager: UserManager
) : BaseViewModel(application) {

    var uiState by mutableStateOf(ChatUiState())
        private set

    val currentUserId: Long?
        get() = userManager.userId

    val selfAvatar: String?
        get() = userManager.currentUser.value?.avatar

    /**
     * 初始化
     */
    fun init(targetId: Long, targetName: String, targetAvatar: String?, chatType: Int) {
        uiState = uiState.copy(
            targetId = targetId,
            targetName = targetName,
            targetAvatar = targetAvatar,
            chatType = chatType
        )
        loadMessages()
        clearUnread()
    }

    /**
     * 加载消息
     */
    private fun loadMessages() {
        currentUserId?.let { userId ->
            messageRepository.observePrivateMessages(userId, uiState.targetId)
                .collectIn { messages ->
                    uiState = uiState.copy(messages = messages)
                }
        }
    }

    /**
     * 清除未读
     */
    private fun clearUnread() {
        currentUserId?.let { userId ->
            launch {
                messageRepository.markAllAsRead(userId, uiState.targetId)
                conversationRepository.clearUnread(
                    getConversationId(userId, uiState.targetId)
                )
            }
        }
    }

    /**
     * 更新输入文本
     */
    fun updateInputText(text: String) {
        uiState = uiState.copy(inputText = text)
    }
    
    /**
     * 切换表情面板显示
     */
    fun toggleEmojiPanel() {
        uiState = uiState.copy(
            showEmojiPanel = !uiState.showEmojiPanel,
            showMorePanel = false
        )
    }
    
    /**
     * 切换更多面板显示
     */
    fun toggleMorePanel() {
        uiState = uiState.copy(
            showMorePanel = !uiState.showMorePanel,
            showEmojiPanel = false
        )
    }
    
    /**
     * 插入表情
     */
    fun insertEmoji(emoji: com.chat.app.ui.components.Emoji) {
        val currentText = uiState.inputText
        val newText = currentText + emoji.emoji
        uiState = uiState.copy(inputText = newText)
    }
    
    /**
     * 发送红包
     */
    fun sendRedPacket(amount: Double, message: String) {
        currentUserId?.let { userId ->
            launch {
                val redPacketMessage = MessageEntity(
                    id = generateId(),
                    seqId = 0,
                    fromId = userId,
                    toId = uiState.targetId,
                    chatType = uiState.chatType,
                    msgType = MessageEntity.MSG_TYPE_RED_PACKET,
                    content = message,
                    extra = "{\"amount\":$amount,\"status\":0}", // status: 0未领取 1已领取
                    status = 0,
                    sendStatus = MessageEntity.SEND_STATUS_SENDING,
                    isRead = false,
                    createTime = System.currentTimeMillis()
                )
                
                messageRepository.saveMessage(redPacketMessage)
                updateConversation(redPacketMessage)
                
                // TODO: 调用支付API发送红包
                messageRepository.updateSendStatus(redPacketMessage.id, MessageEntity.SEND_STATUS_SUCCESS)
            }
        }
    }

    /**
     * 发送消息
     */
    fun sendMessage() {
        val text = uiState.inputText.trim()
        if (text.isEmpty()) return

        currentUserId?.let { userId ->
            launch {
                uiState = uiState.copy(isSending = true, inputText = "")

                val message = MessageEntity(
                    id = generateId(),
                    seqId = 0,
                    fromId = userId,
                    toId = uiState.targetId,
                    chatType = uiState.chatType,
                    msgType = MessageEntity.MSG_TYPE_TEXT,
                    content = text,
                    extra = null,
                    status = 0,
                    sendStatus = MessageEntity.SEND_STATUS_SENDING,
                    isRead = false,
                    createTime = System.currentTimeMillis()
                )

                // 保存消息
                messageRepository.saveMessage(message)

                // 更新会话
                updateConversation(message)

                // TODO: 发送到服务器
                // 模拟发送成功
                messageRepository.updateSendStatus(message.id, MessageEntity.SEND_STATUS_SUCCESS)

                uiState = uiState.copy(isSending = false)
            }
        }
    }

    /**
     * 更新会话
     */
    private suspend fun updateConversation(message: MessageEntity) {
        currentUserId?.let { userId ->
            val conversation = conversationRepository.getConversationByTarget(
                userId, uiState.targetId, uiState.chatType
            )

            if (conversation != null) {
                conversationRepository.updateLastMessage(
                    id = conversation.id,
                    lastMsgId = message.id,
                    lastMsgContent = message.content,
                    lastMsgTime = message.createTime,
                    updateTime = message.createTime
                )
            } else {
                // 创建新会话
                // TODO: 实现创建会话逻辑
            }
        }
    }

    /**
     * 发送图片消息
     */
    fun sendImageMessage(imagePath: String) {
        currentUserId?.let { userId ->
            launch {
                val message = MessageEntity(
                    id = generateId(),
                    seqId = 0,
                    fromId = userId,
                    toId = uiState.targetId,
                    chatType = uiState.chatType,
                    msgType = MessageEntity.MSG_TYPE_IMAGE,
                    content = imagePath,
                    extra = null,
                    status = 0,
                    sendStatus = MessageEntity.SEND_STATUS_SENDING,
                    isRead = false,
                    createTime = System.currentTimeMillis()
                )

                messageRepository.saveMessage(message)
                updateConversation(message)
            }
        }
    }

    /**
     * 重发消息
     */
    fun resendMessage(messageId: Long) {
        launch {
            messageRepository.updateSendStatus(messageId, MessageEntity.SEND_STATUS_SENDING)
            // TODO: 重新发送到服务器
        }
    }

    /**
     * 撤回消息
     */
    fun recallMessage(messageId: Long) {
        launch {
            messageRepository.markAsRecalled(messageId)
            showToast("消息已撤回")
        }
    }

    /**
     * 生成消息ID（临时方案，实际应由服务器生成）
     */
    private fun generateId(): Long {
        return System.currentTimeMillis() + Random().nextInt(1000)
    }

    /**
     * 获取会话ID
     */
    private fun getConversationId(userId: Long, targetId: Long): Long {
        return (userId * 1000000 + targetId)
    }
}
