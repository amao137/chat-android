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
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * 好友申请ViewModel
 */
@HiltViewModel
class FriendRequestViewModel @Inject constructor(
    application: Application,
    private val friendRepository: FriendRepository,
    private val userManager: UserManager
) : BaseViewModel(application) {

    var uiState by mutableStateOf(FriendRequestUiState())
        private set

    private val currentUserId: Long?
        get() = userManager.userId

    init {
        loadRequests()
    }

    /**
     * 加载好友申请列表
     */
    private fun loadRequests() {
        currentUserId?.let { userId ->
            launch {
                uiState = uiState.copy(isLoading = true)
                val requests = friendRepository.getPendingRequests(userId)
                uiState = uiState.copy(
                    requests = requests,
                    isLoading = false
                )
            }

            // 同时观察变化
            friendRepository.observePendingRequests(userId)
                .collectIn { requests ->
                    uiState = uiState.copy(requests = requests)
                }
        }
    }

    /**
     * 接受申请
     */
    fun acceptRequest(requestId: Long) {
        launch {
            uiState = uiState.copy(processingId = requestId)
            
            when (val result = friendRepository.handleFriendRequest(requestId, true)) {
                is NetworkResult.Success -> {
                    friendRepository.updateRequestStatus(requestId, 1, System.currentTimeMillis())
                    showToast("已添加好友")
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(error = result.message)
                }
                is NetworkResult.Exception -> {
                    uiState = uiState.copy(error = result.throwable.message ?: "网络错误")
                }
            }
            
            uiState = uiState.copy(processingId = null)
        }
    }

    /**
     * 拒绝申请
     */
    fun rejectRequest(requestId: Long) {
        launch {
            uiState = uiState.copy(processingId = requestId)
            
            when (val result = friendRepository.handleFriendRequest(requestId, false)) {
                is NetworkResult.Success -> {
                    friendRepository.updateRequestStatus(requestId, 2, System.currentTimeMillis())
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(error = result.message)
                }
                is NetworkResult.Exception -> {
                    uiState = uiState.copy(error = result.throwable.message ?: "网络错误")
                }
            }
            
            uiState = uiState.copy(processingId = null)
        }
    }

    /**
     * 清除错误
     */
    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}
