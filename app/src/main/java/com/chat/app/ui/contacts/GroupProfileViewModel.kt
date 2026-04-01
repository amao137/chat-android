package com.chat.app.ui.contacts

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chat.app.common.base.BaseViewModel
import com.chat.app.common.network.NetworkResult
import com.chat.app.data.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * 群组详情ViewModel
 */
@HiltViewModel
class GroupProfileViewModel @Inject constructor(
    application: Application,
    private val groupRepository: GroupRepository
) : BaseViewModel(application) {

    var uiState by mutableStateOf(GroupProfileUiState())
        private set

    /**
     * 初始化
     */
    fun init(groupId: Long, name: String, avatar: String?) {
        uiState = uiState.copy(
            groupId = groupId,
            name = name,
            avatar = avatar
        )
        loadGroupInfo(groupId)
        loadMembers(groupId)
    }

    /**
     * 加载群信息
     */
    private fun loadGroupInfo(groupId: Long) {
        launch {
            val group = groupRepository.getGroup(groupId)
            group?.let {
                uiState = uiState.copy(
                    notice = it.notice,
                    memberCount = it.memberCount
                )
            }
        }
    }

    /**
     * 加载群成员
     */
    private fun loadMembers(groupId: Long) {
        launch {
            val members = groupRepository.getMembers(groupId)
            uiState = uiState.copy(members = members)
        }

        // 观察成员变化
        groupRepository.observeMembers(groupId)
            .collectIn { members ->
                uiState = uiState.copy(members = members)
            }
    }

    /**
     * 显示退出对话框
     */
    fun showQuitDialog() {
        uiState = uiState.copy(showQuitDialog = true)
    }

    /**
     * 隐藏退出对话框
     */
    fun hideQuitDialog() {
        uiState = uiState.copy(showQuitDialog = false)
    }

    /**
     * 显示解散对话框
     */
    fun showDismissDialog() {
        uiState = uiState.copy(showDismissDialog = true)
    }

    /**
     * 隐藏解散对话框
     */
    fun hideDismissDialog() {
        uiState = uiState.copy(showDismissDialog = false)
    }

    /**
     * 退出群聊
     */
    fun quitGroup() {
        launchWithLoading {
            when (val result = groupRepository.quitGroup(uiState.groupId)) {
                is NetworkResult.Success -> {
                    groupRepository.deleteGroup(uiState.groupId)
                    showToast("已退出群聊")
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
     * 解散群聊
     */
    fun dismissGroup() {
        launchWithLoading {
            when (val result = groupRepository.dismissGroup(uiState.groupId)) {
                is NetworkResult.Success -> {
                    groupRepository.deleteGroup(uiState.groupId)
                    showToast("群聊已解散")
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
     * 清除错误
     */
    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}
