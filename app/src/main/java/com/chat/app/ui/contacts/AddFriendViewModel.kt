package com.chat.app.ui.contacts

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chat.app.common.base.BaseViewModel
import com.chat.app.common.network.NetworkResult
import com.chat.app.data.model.UserInfo
import com.chat.app.data.repository.FriendRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * 添加好友ViewModel
 */
@HiltViewModel
class AddFriendViewModel @Inject constructor(
    application: Application,
    private val friendRepository: FriendRepository
) : BaseViewModel(application) {

    var uiState by mutableStateOf(AddFriendUiState())
        private set

    private var searchJob: Job? = null

    /**
     * 搜索用户
     */
    fun search(keyword: String) {
        if (keyword.isBlank()) {
            uiState = uiState.copy(
                searchResults = emptyList(),
                isSearching = false
            )
            return
        }

        searchJob?.cancel()
        searchJob = launch {
            uiState = uiState.copy(isSearching = true, error = null)
            
            when (val result = friendRepository.searchUser(keyword)) {
                is NetworkResult.Success -> {
                    uiState = uiState.copy(
                        searchResults = result.data,
                        isSearching = false
                    )
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(
                        searchResults = emptyList(),
                        isSearching = false,
                        error = result.message
                    )
                }
                is NetworkResult.Exception -> {
                    uiState = uiState.copy(
                        searchResults = emptyList(),
                        isSearching = false,
                        error = result.throwable.message ?: "网络错误"
                    )
                }
            }
        }
    }

    /**
     * 发送好友申请
     */
    fun sendFriendRequest(toId: Long) {
        launch {
            uiState = uiState.copy(sendingRequestId = toId)
            
            when (val result = friendRepository.sendFriendRequest(toId, null)) {
                is NetworkResult.Success -> {
                    showToast("好友申请已发送")
                }
                is NetworkResult.Error -> {
                    uiState = uiState.copy(error = result.message)
                }
                is NetworkResult.Exception -> {
                    uiState = uiState.copy(error = result.throwable.message ?: "网络错误")
                }
            }
            
            uiState = uiState.copy(sendingRequestId = null)
        }
    }

    /**
     * 清除错误
     */
    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}
