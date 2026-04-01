package com.chat.app.ui.message

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chat.app.common.base.BaseViewModel
import com.chat.app.data.local.entity.ConversationEntity
import com.chat.app.data.repository.ConversationRepository
import com.chat.app.manager.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * 消息ViewModel
 */
@HiltViewModel
class MessageViewModel @Inject constructor(
    application: Application,
    private val conversationRepository: ConversationRepository,
    private val userManager: UserManager
) : BaseViewModel(application) {

    var uiState by mutableStateOf(MessageUiState())
        private set

    private val currentUserId: Long?
        get() = userManager.userId

    init {
        loadConversations()
        observeUnreadCount()
    }

    /**
     * 加载会话列表
     */
    private fun loadConversations() {
        currentUserId?.let { userId ->
            conversationRepository.observeConversations(userId)
                .collectIn { conversations ->
                    uiState = uiState.copy(conversations = conversations)
                }
        }
    }

    /**
     * 观察未读数
     */
    private fun observeUnreadCount() {
        currentUserId?.let { userId ->
            conversationRepository.observeTotalUnreadCount(userId)
                .collectIn { count ->
                    uiState = uiState.copy(totalUnread = count)
                }
        }
    }

    /**
     * 刷新会话列表
     */
    fun refresh() {
        launchWithLoading {
            currentUserId?.let { userId ->
                val conversations = conversationRepository.getConversations(userId)
                uiState = uiState.copy(conversations = conversations)
            }
        }
    }

    /**
     * 删除会话
     */
    fun deleteConversation(conversationId: Long) {
        launch {
            conversationRepository.deleteConversation(conversationId)
        }
    }

    /**
     * 置顶会话
     */
    fun setTop(conversationId: Long, isTop: Boolean) {
        launch {
            conversationRepository.setTop(conversationId, isTop)
        }
    }

    /**
     * 设置免打扰
     */
    fun setMute(conversationId: Long, isMute: Boolean) {
        launch {
            conversationRepository.setMute(conversationId, isMute)
        }
    }

    /**
     * 清除未读
     */
    fun clearUnread(conversationId: Long) {
        launch {
            conversationRepository.clearUnread(conversationId)
        }
    }
}
