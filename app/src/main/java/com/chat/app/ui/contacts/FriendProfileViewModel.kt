package com.chat.app.ui.contacts

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chat.app.common.base.BaseViewModel
import com.chat.app.common.network.NetworkResult
import com.chat.app.data.repository.FriendRepository
import com.chat.app.manager.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * 好友详情ViewModel
 */
@HiltViewModel
class FriendProfileViewModel @Inject constructor(
    application: Application,
    private val friendRepository: FriendRepository,
    private val userManager: UserManager
) : BaseViewModel(application) {

    var uiState by mutableStateOf(FriendProfileUiState())
        private set

    private val currentUserId: Long?
        get() = userManager.userId

    /**
     * 初始化
     */
    fun init(friendId: Long, name: String, avatar: String?) {
        uiState = uiState.copy(
            friendId = friendId,
            name = name,
            avatar = avatar
        )
        loadFriendInfo(friendId)
    }

    /**
     * 加载好友信息
     */
    private fun loadFriendInfo(friendId: Long) {
        currentUserId?.let { userId ->
            launch {
                val friend = friendRepository.getFriendByFriendId(userId, friendId)
                friend?.let {
                    uiState = uiState.copy(
                        nickname = it.nickname,
                        isStar = it.isStar,
                        isBlacklist = it.isBlacklist
                    )
                }
            }
        }
    }

    /**
     * 显示删除对话框
     */
    fun showDeleteDialog() {
        uiState = uiState.copy(showDeleteDialog = true)
    }

    /**
     * 隐藏删除对话框
     */
    fun hideDeleteDialog() {
        uiState = uiState.copy(showDeleteDialog = false)
    }

    /**
     * 删除好友
     */
    fun deleteFriend() {
        launchWithLoading {
            when (val result = friendRepository.deleteFriendFromServer(uiState.friendId)) {
                is NetworkResult.Success -> {
                    currentUserId?.let { userId ->
                        friendRepository.deleteFriend(userId, uiState.friendId)
                    }
                    showToast("好友已删除")
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(error = result.message)
                }
                is NetworkResult.Exception -> {
                    uiState = uiState.copy(error = result.throwable.message ?: "网络错误")
                }
            }
        }
    }

    /**
     * 切换星标状态
     */
    fun toggleStar() {
        currentUserId?.let { userId ->
            launch {
                val friend = friendRepository.getFriendByFriendId(userId, uiState.friendId)
                friend?.let {
                    val newStar = !it.isStar
                    friendRepository.setFriendStar(it.id, newStar)
                    uiState = uiState.copy(isStar = newStar)
                }
            }
        }
    }

    /**
     * 切换黑名单状态
     */
    fun toggleBlacklist() {
        currentUserId?.let { userId ->
            launch {
                val friend = friendRepository.getFriendByFriendId(userId, uiState.friendId)
                friend?.let {
                    val newBlacklist = !it.isBlacklist
                    friendRepository.setFriendBlacklist(it.id, newBlacklist)
                    uiState = uiState.copy(isBlacklist = newBlacklist)
                    showToast(if (newBlacklist) "已加入黑名单" else "已移出黑名单")
                }
            }
        }
    }

    /**
     * 清除错误
     */
    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}
